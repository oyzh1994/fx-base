package cn.oyzh.fx.db.data.handler;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.util.DBUtil;
import cn.oyzh.fx.plus.util.FXUtil;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * 数据处理基类，提供中断控制、消息通知与进度处理等通用能力
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DataHandler implements DataAction {

    /**
     * 动态状态调度器
     */
    private static final ScheduledExecutorService STATUS_UPDATER =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "data-handler-status");
                thread.setDaemon(true);
                return thread;
            });

    /**
     * 中断标志位
     */
    protected AtomicBoolean interrupt;

    /**
     * 消息处理
     */
    private Consumer<String> messageHandler;

    /**
     * 进度处理
     */
    private volatile Consumer<Long> processedHandler;

    /**
     * 待提交成功数量
     */
    private final AtomicLong pendingSuccess = new AtomicLong();

    /**
     * 待提交失败数量
     */
    private final AtomicLong pendingFail = new AtomicLong();

    /**
     * 是否请求仅刷新状态
     */
    private final AtomicBoolean statusUpdateRequested = new AtomicBoolean();

    /**
     * 进度回调是否已提交
     */
    private final AtomicBoolean processedUpdateScheduled = new AtomicBoolean();

    /**
     * 动态状态任务
     */
    private ScheduledFuture<?> statusUpdateFuture;

    /**
     * 已计数的异常，避免同一异常在内层和外层重复计数
     */
    private final Set<Exception> countedFailures = ConcurrentHashMap.newKeySet();

    /**
     * 遇到错误时继续
     */
    protected boolean continueWithErrors = true;

    /**
     * 构造DataHandler实例
     *
     * @param dialect 参数
     */
    public DataHandler(DBDialect dialect) {
        this.dialect = dialect;
    }

    /**
     * 设置中断
     *
     * @param interrupt 中断标志位
     */
    public void interrupt(boolean interrupt) {
        if (this.interrupt == null) {
            this.interrupt = new AtomicBoolean(interrupt);
        } else {
            this.interrupt.set(interrupt);
        }
        if (interrupt) {
            this.asyncCalcFinish();
        }
    }

    /**
     * 中断
     */
    public void interrupt() {
        this.interrupt(true);
    }

    /**
     * 检查中断，如果中断则抛出中断异常
     *
     * @throws InterruptedException 中断异常
     */
    public void checkInterrupt() throws InterruptedException {
        if (this.interrupt != null && this.interrupt.get()) {
            throw new InterruptedException();
        }
    }

    /**
     * 发送异常
     *
     * @param ex 异常
     */
    protected void exception(Exception ex) throws Exception {
        if (ex instanceof InterruptedException) {
            throw ex;
        }
        ex.printStackTrace();
        JulLog.error("Exception caught", ex);
        if (this.messageHandler != null) {
            this.messageHandler.accept(ex.getMessage());
        }
    }

    /**
     * 处理数据任务失败并累计失败数量。
     *
     * @param ex                 异常
     * @param continueWithErrors 是否继续执行
     * @throws Exception 不继续时抛出异常
     */
    protected void handleFailure(Exception ex, boolean continueWithErrors) throws Exception {
        if (ex instanceof InterruptedException) {
            throw ex;
        }
        if (this.countedFailures.add(ex)) {
            this.processedDecr();
        }
        if (!continueWithErrors) {
            throw ex;
        }
        this.exception(ex);
    }

    /**
     * 发送消息
     *
     * @param message 消息
     */
    protected void message(String message) {
        if (this.messageHandler != null) {
            this.messageHandler.accept(message);
        }
    }

    /**
     * 更新进度
     *
     * @param processed 进度
     */
    public void processed(long processed) {
        if (this.processedHandler == null) {
            return;
        }
        if (processed > 0) {
            this.pendingSuccess.addAndGet(processed);
        } else if (processed < 0) {
            this.pendingFail.addAndGet(Math.abs(processed));
        } else {
            // 0 仅用于刷新动态状态，不改变成功/失败计数
            this.statusUpdateRequested.set(true);
        }
        if (this.processedUpdateScheduled.compareAndSet(false, true)) {
            FXUtil.runLater(this::flushProcessed);
        }
    }

    @Override
    public final void doAction() throws Exception {
        this.asyncCalcStart();
        try {
            this.doActionInternal();
        } finally {
            this.asyncCalcFinish();
        }
    }

    /**
     * 执行具体动作。
     *
     * @throws Exception 异常
     */
    protected abstract void doActionInternal() throws Exception;

    /**
     * 在 JavaFX 线程中合并提交进度，避免后台任务同步等待 UI。
     */
    private void flushProcessed() {
        try {
            Consumer<Long> handler = this.processedHandler;
            if (handler == null) {
                this.pendingSuccess.set(0);
                this.pendingFail.set(0);
                this.statusUpdateRequested.set(false);
                return;
            }
            long success = this.pendingSuccess.getAndSet(0);
            long fail = this.pendingFail.getAndSet(0);
            boolean status = this.statusUpdateRequested.getAndSet(false);
            if (success > 0) {
                handler.accept(success);
            }
            if (fail > 0) {
                handler.accept(-fail);
            }
            if (status && success == 0 && fail == 0) {
                handler.accept(0L);
            }
        } finally {
            this.processedUpdateScheduled.set(false);
            if (this.pendingSuccess.get() > 0
                    || this.pendingFail.get() > 0
                    || this.statusUpdateRequested.get()) {
                if (this.processedUpdateScheduled.compareAndSet(false, true)) {
                    FXUtil.runLater(this::flushProcessed);
                }
            }
        }
    }

    /**
     * 启动动态状态更新。
     */
    public synchronized void asyncCalcStart() {
        this.asyncCalcFinish();
        this.countedFailures.clear();
        this.statusUpdateFuture = STATUS_UPDATER.scheduleAtFixedRate(() -> {
            this.processed(0);
        }, 1, 1, TimeUnit.SECONDS);
    }

    /**
     * 停止动态状态更新。
     */
    public synchronized void asyncCalcFinish() {
        if (this.statusUpdateFuture != null) {
            this.statusUpdateFuture.cancel(false);
            this.statusUpdateFuture = null;
        }
    }

    /**
     * 忽略进度
     */
    protected void processedSkip() {
        this.processedSkip(0);
    }

    /**
     * 忽略进度，当跳过值不小于 0 时更新进度
     *
     * @param skip 跳过值
     */
    protected void processedSkip(int skip) {
        if (skip >= 0) {
            this.processed(skip);
        }
    }

    /**
     * 递增进度
     */
    protected void processedIncr() {
        this.processedIncr(1);
    }

    /**
     * 递增进度
     *
     * @param incr 递增数量，取绝对值
     */
    protected void processedIncr(long incr) {
        if (incr < 0) {
            incr = Math.abs(incr);
        }
        this.processed(incr);
    }

    /**
     * 递减进度
     */
    protected void processedDecr() {
        this.processedDecr(-1);
    }

    /**
     * 递减进度
     *
     * @param decr 递减数量
     */
    protected void processedDecr(int decr) {
        if (decr > 0) {
            this.processed(-decr);
        } else {
            this.processed(decr);
        }
    }

    /**
     * 获取中断。
     *
     * @return 中断
     */
    public AtomicBoolean getInterrupt() {
        return interrupt;
    }

    /**
     * 设置中断。
     *
     * @param interrupt 中断
     */
    public void setInterrupt(AtomicBoolean interrupt) {
        this.interrupt = interrupt;
    }

    /**
     * 获取消息处理器。
     *
     * @return 消息处理器
     */
    public Consumer<String> getMessageHandler() {
        return messageHandler;
    }

    /**
     * 设置消息处理器。
     *
     * @param messageHandler 消息处理器
     * @return 消息处理器
     */
    public DataHandler setMessageHandler(Consumer<String> messageHandler) {
        this.messageHandler = messageHandler;
        return this;
    }

    /**
     * 获取处理完成处理器。
     *
     * @return 处理完成处理器
     */
    public Consumer<Long> getProcessedHandler() {
        return processedHandler;
    }

    /**
     * 设置处理完成处理器。
     *
     * @param processedHandler 处理完成处理器
     */
    public void setProcessedHandler(Consumer<Long> processedHandler) {
        this.processedHandler = processedHandler;
    }

    /**
     * 是否遇到错误时继续
     *
     * @return 结果
     */
    public boolean isContinueWithErrors() {
        return continueWithErrors;
    }

    /**
     * 设置遇到错误时是否继续
     *
     * @param continueWithErrors 遇到错误时是否继续
     */
    public void setContinueWithErrors(boolean continueWithErrors) {
        this.continueWithErrors = continueWithErrors;
    }

    /**
     * 模式名称
     */
    protected String schema;

    /**
     * 库名称
     */
    protected String dbName;

    /**
     * 方言
     */
    protected DBDialect dialect;

    /**
     * 获取方言。
     *
     * @return 方言
     */
    public DBDialect getDialect() {
        return dialect;
    }

    /**
     * 设置模式
     *
     * @param schema 模式
     */
    public void setSchema(String schema) {
        this.schema = schema;
    }

    /**
     * 获取模式
     *
     * @return 结果
     */
    public String getSchema() {
        return schema;
    }

    /**
     * 设置库名称
     *
     * @param dbName 库名称
     */
    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    /**
     * 获取库名称
     *
     * @return 结果
     */
    public String getDbName() {
        return dbName;
    }

    /**
     * 获取名称
     *
     * @return 结果
     */
    public String getName() {
        if (this.dbName != null && this.schema != null) {
            return DBUtil.wrap(this.dbName, this.schema, this.dialect);
        }
        return this.dbName == null ? this.schema : this.dbName;
    }
}

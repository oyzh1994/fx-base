package cn.oyzh.fx.db.driver;

import cn.oyzh.common.log.JulLog;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * JDBC 驱动隔离类加载器池。
 *
 * <p>按「驱动 ID@来源@版本」复用 {@link ManagedDriverClassLoader}，以显式租约
 * （{@link Lease}）表示活动连接/验证持有；租约归零后按策略退役并移除强引用，使
 * 该加载器及其类元数据可在 GC 时回收：</p>
 * <ul>
 *     <li>{@link ReclaimPolicy#IMMEDIATE}：最后一个租约释放即退役；</li>
 *     <li>{@link ReclaimPolicy#DELAYED}：默认策略，宽限期后由定时任务退役，期间再次
 *         获取直接复用热类，避免频繁重连反复加载；</li>
 *     <li>{@link ReclaimPolicy#PERIODIC}：不挂单项定时任务，由周期扫描按空闲时间退役。</li>
 * </ul>
 *
 * <p>周期扫描同时作为延迟策略的兜底：扫描会补漏到期的空闲条目；显式退役（卸载/升级）
 * 通过 {@link #retire(String)} 立即生效，但仍受活动租约保护。</p>
 *
 * @author oyzh
 * @since 2026-12-16
 */
public final class JdbcDriverClassLoaderPool {

    /**
     * 空闲回收策略。
     */
    public enum ReclaimPolicy {

        /**
         * 最后一个租约释放后立即退役。
         */
        IMMEDIATE,

        /**
         * 空闲宽限期到期后退役（默认）。
         */
        DELAYED,

        /**
         * 仅由周期扫描退役。
         */
        PERIODIC
    }

    /**
     * 默认空闲宽限时间（毫秒）。
     */
    public static final long DEFAULT_IDLE_GRACE_MILLIS = 30_000L;

    /**
     * 默认周期扫描间隔（毫秒）。
     */
    public static final long DEFAULT_SWEEP_INTERVAL_MILLIS = 60_000L;

    /**
     * 非空闲状态的时间占位值。
     */
    private static final long NO_IDLE = Long.MIN_VALUE;

    /**
     * 共享回收调度器：单守护线程，避免为每个加载器创建线程。
     */
    private static final ScheduledExecutorService SCHEDULER = createScheduler();

    /**
     * 池状态互斥锁，统一保护 entries、租约计数与调度标记。
     */
    private final Object lock = new Object();

    /**
     * 当前存活的驱动加载器条目。
     */
    private final Map<String, Entry> entries = new HashMap<>();

    /**
     * 空闲回收策略。
     */
    private final ReclaimPolicy policy;

    /**
     * 空闲宽限时间（毫秒）。
     */
    private final long idleGraceMillis;

    /**
     * 周期扫描间隔（毫秒）。
     */
    private final long sweepIntervalMillis;

    /**
     * 是否已安排下一次周期扫描。
     */
    private boolean sweepScheduled;

    /**
     * 创建默认配置的加载器池（延迟回收、30 秒宽限、60 秒扫描）。
     */
    public JdbcDriverClassLoaderPool() {
        this(ReclaimPolicy.DELAYED, DEFAULT_IDLE_GRACE_MILLIS, DEFAULT_SWEEP_INTERVAL_MILLIS);
    }

    /**
     * 创建指定回收配置的加载器池。
     *
     * @param policy             空闲回收策略
     * @param idleGraceMillis    空闲宽限时间（毫秒）
     * @param sweepIntervalMillis 周期扫描间隔（毫秒）
     */
    public JdbcDriverClassLoaderPool(ReclaimPolicy policy, long idleGraceMillis,
                                     long sweepIntervalMillis) {
        if (policy == null) {
            throw new IllegalArgumentException("policy is required");
        }
        if (idleGraceMillis < 0) {
            throw new IllegalArgumentException("idleGraceMillis must be >= 0");
        }
        if (sweepIntervalMillis <= 0) {
            throw new IllegalArgumentException("sweepIntervalMillis must be > 0");
        }
        this.policy = policy;
        this.idleGraceMillis = idleGraceMillis;
        this.sweepIntervalMillis = sweepIntervalMillis;
    }

    /**
     * 创建共享调度器。
     *
     * @return 单线程守护调度器
     */
    private static ScheduledExecutorService createScheduler() {
        ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(1, runnable -> {
            Thread thread = new Thread(runnable, "jdbc-driver-classloader-reaper");
            thread.setDaemon(true);
            return thread;
        });
        executor.setRemoveOnCancelPolicy(true);
        return executor;
    }

    /**
     * 获取隔离加载器的租约；已有存活加载器时直接复用并取消待执行的关闭。
     *
     * @param key     加载器键
     * @param factory 加载器创建工厂，仅在不存在存活加载器时调用
     * @return 租约，使用完毕必须关闭
     * @throws IOException 加载器创建失败
     */
    public Lease acquire(String key, LoaderFactory factory) throws IOException {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(factory, "factory");
        synchronized (this.lock) {
            Entry entry = this.entries.get(key);
            if (entry != null) {
                entry.leases++;
                entry.epoch++;
                entry.idleSinceNanos = NO_IDLE;
                this.cancelPendingClose(entry);
                this.ensureSweepScheduledLocked();
                return new Lease(this, entry);
            }
            ManagedDriverClassLoader loader = factory.create();
            if (loader == null) {
                throw new IOException("loader factory returned null: " + key);
            }
            entry = new Entry(key, loader);
            entry.leases = 1;
            this.entries.put(key, entry);
            this.ensureSweepScheduledLocked();
            return new Lease(this, entry);
        }
    }

    /**
     * 立即退役指定键的空闲加载器；仍有活动租约时跳过。
     *
     * @param key 加载器键
     * @return 本次是否退役并关闭了加载器
     */
    public boolean retire(String key) {
        if (key == null) {
            return false;
        }
        ManagedDriverClassLoader loader;
        boolean active = false;
        synchronized (this.lock) {
            Entry entry = this.entries.get(key);
            if (entry == null || entry.loader == null) {
                return false;
            }
            if (entry.leases > 0) {
                active = true;
                loader = null;
            } else {
                loader = this.detachLocked(entry);
            }
        }
        if (active) {
            JulLog.debug("skip closing driver classloader with active connections: " + key);
            return false;
        }
        if (loader == null) {
            return false;
        }
        this.closeLoader(key, loader);
        return true;
    }

    /**
     * 执行一次周期扫描：退役空闲时间已达到宽限期的加载器。
     *
     * @return 本次退役的加载器数量
     */
    public int sweepNow() {
        long now = System.nanoTime();
        long graceNanos = TimeUnit.MILLISECONDS.toNanos(this.idleGraceMillis);
        List<Entry> due = new ArrayList<>();
        List<ManagedDriverClassLoader> loaders = new ArrayList<>();
        synchronized (this.lock) {
            for (Entry entry : this.entries.values()) {
                if (entry.loader == null || entry.leases > 0 || entry.idleSinceNanos == NO_IDLE) {
                    continue;
                }
                if (now - entry.idleSinceNanos >= graceNanos) {
                    due.add(entry);
                }
            }
            for (Entry entry : due) {
                ManagedDriverClassLoader loader = this.detachLocked(entry);
                if (loader != null) {
                    loaders.add(loader);
                }
            }
        }
        for (int i = 0; i < loaders.size(); i++) {
            this.closeLoader(due.get(i).key, loaders.get(i));
        }
        return loaders.size();
    }

    /**
     * 查询指定键的活动租约数量。
     *
     * @param key 加载器键
     * @return 活动租约数量
     */
    public int activeCount(String key) {
        if (key == null) {
            return 0;
        }
        synchronized (this.lock) {
            Entry entry = this.entries.get(key);
            return entry == null ? 0 : entry.leases;
        }
    }

    /**
     * 当前存活加载器数量（活跃 + 空闲）。
     *
     * @return 加载器数量
     */
    public int loaderCount() {
        synchronized (this.lock) {
            return this.entries.size();
        }
    }

    /**
     * 当前空闲加载器数量。
     *
     * @return 空闲加载器数量
     */
    public int idleCount() {
        synchronized (this.lock) {
            int count = 0;
            for (Entry entry : this.entries.values()) {
                if (entry.loader != null && entry.leases == 0) {
                    count++;
                }
            }
            return count;
        }
    }

    /**
     * 当前存活加载器键列表。
     *
     * @return 键列表
     */
    public List<String> keys() {
        synchronized (this.lock) {
            return List.copyOf(this.entries.keySet());
        }
    }

    /**
     * 获取空闲回收策略。
     *
     * @return 回收策略
     */
    public ReclaimPolicy policy() {
        return this.policy;
    }

    /**
     * 获取空闲宽限时间（毫秒）。
     *
     * @return 宽限时间
     */
    public long idleGraceMillis() {
        return this.idleGraceMillis;
    }

    /**
     * 获取周期扫描间隔（毫秒）。
     *
     * @return 扫描间隔
     */
    public long sweepIntervalMillis() {
        return this.sweepIntervalMillis;
    }

    /**
     * 释放一次租约；归零时按策略立即退役、安排延迟关闭或留给周期扫描。
     *
     * @param entry 租约对应条目
     */
    private void release(Entry entry) {
        ManagedDriverClassLoader retired = null;
        synchronized (this.lock) {
            if (entry.loader == null || entry.leases <= 0) {
                return;
            }
            entry.leases--;
            if (entry.leases > 0) {
                return;
            }
            entry.idleSinceNanos = System.nanoTime();
            entry.epoch++;
            long expectedEpoch = entry.epoch;
            if (this.policy == ReclaimPolicy.IMMEDIATE) {
                retired = this.detachLocked(entry);
            } else if (this.policy == ReclaimPolicy.DELAYED) {
                this.cancelPendingClose(entry);
                entry.pendingClose = SCHEDULER.schedule(
                        () -> this.closeIfIdle(entry, expectedEpoch),
                        this.idleGraceMillis, TimeUnit.MILLISECONDS);
            }
            this.ensureSweepScheduledLocked();
        }
        if (retired != null) {
            this.closeLoader(entry.key, retired);
        }
    }

    /**
     * 延迟任务入口：确认条目仍空闲且世代未变后退役。
     *
     * @param entry         条目
     * @param expectedEpoch 安排关闭时的世代
     */
    private void closeIfIdle(Entry entry, long expectedEpoch) {
        ManagedDriverClassLoader loader = null;
        synchronized (this.lock) {
            if (entry.loader == null || entry.leases > 0 || entry.epoch != expectedEpoch) {
                return;
            }
            loader = this.detachLocked(entry);
        }
        if (loader != null) {
            this.closeLoader(entry.key, loader);
        }
    }

    /**
     * 在持有锁的前提下将条目从池中移除并返回其加载器。
     *
     * @param entry 条目
     * @return 被移除的加载器
     */
    private ManagedDriverClassLoader detachLocked(Entry entry) {
        ManagedDriverClassLoader loader = entry.loader;
        if (loader == null) {
            return null;
        }
        entry.loader = null;
        entry.epoch++;
        entry.idleSinceNanos = NO_IDLE;
        this.cancelPendingClose(entry);
        this.entries.remove(entry.key, entry);
        return loader;
    }

    /**
     * 取消待执行的延迟关闭任务。
     *
     * @param entry 条目
     */
    private void cancelPendingClose(Entry entry) {
        if (entry.pendingClose != null) {
            entry.pendingClose.cancel(false);
            entry.pendingClose = null;
        }
    }

    /**
     * 在池非空时安排下一次周期扫描（仅在需要时调度，不长期占用调度队列）。
     */
    private void ensureSweepScheduledLocked() {
        if (this.sweepScheduled || this.entries.isEmpty()
                || this.policy == ReclaimPolicy.IMMEDIATE) {
            return;
        }
        this.sweepScheduled = true;
        SCHEDULER.schedule(this::onSweepTick, this.sweepIntervalMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * 周期扫描回调：执行扫描后按池状态决定是否继续安排下一次。
     */
    private void onSweepTick() {
        try {
            this.sweepNow();
        } catch (Throwable ex) {
            JulLog.debug("sweep JDBC driver classloader pool failed", ex);
        }
        synchronized (this.lock) {
            this.sweepScheduled = false;
            this.ensureSweepScheduledLocked();
        }
    }

    /**
     * 关闭并按需记录失败。
     *
     * @param key    加载器键
     * @param loader 加载器
     */
    private void closeLoader(String key, ManagedDriverClassLoader loader) {
        try {
            loader.close();
        } catch (Throwable ex) {
            JulLog.debug("close driver classloader failed: " + key, ex);
        }
    }

    /**
     * 加载器创建工厂。
     */
    @FunctionalInterface
    public interface LoaderFactory {

        /**
         * 创建加载器。
         *
         * @return 受管加载器
         * @throws IOException 创建失败
         */
        ManagedDriverClassLoader create() throws IOException;
    }

    /**
     * 加载器池条目。
     */
    private static final class Entry {

        /**
         * 加载器键。
         */
        private final String key;

        /**
         * 存活的加载器，退役后置空。
         */
        private volatile ManagedDriverClassLoader loader;

        /**
         * 活动租约数量。
         */
        private int leases;

        /**
         * 最后一个租约释放后的时间点（System.nanoTime），活跃时为 {@link #NO_IDLE}。
         */
        private long idleSinceNanos = NO_IDLE;

        /**
         * 世代编号：重新获取或释放时递增，用于使过期的延迟关闭失效。
         */
        private long epoch;

        /**
         * 待执行的延迟关闭任务。
         */
        private ScheduledFuture<?> pendingClose;

        /**
         * 构造Entry实例
         *
         * @param key    加载器键
         * @param loader 加载器
         */
        private Entry(String key, ManagedDriverClassLoader loader) {
            this.key = key;
            this.loader = loader;
        }
    }

    /**
     * 加载器租约。
     *
     * <p>关闭后主动清空对条目的引用，避免连接包装器长期持有已退役加载器。</p>
     */
    public static final class Lease implements AutoCloseable {

        /**
         * 所属加载器池。
         */
        private final JdbcDriverClassLoaderPool pool;

        /**
         * 对应池条目，关闭后置空。
         */
        private volatile Entry entry;

        /**
         * 是否已关闭。
         */
        private final AtomicBoolean closed = new AtomicBoolean();

        /**
         * 构造Lease实例
         *
         * @param pool  加载器池
         * @param entry 池条目
         */
        private Lease(JdbcDriverClassLoaderPool pool, Entry entry) {
            this.pool = pool;
            this.entry = entry;
        }

        /**
         * 获取受管加载器；租约关闭后不可再用。
         *
         * @return 受管加载器
         */
        public ManagedDriverClassLoader loader() {
            Entry current = this.entry;
            ManagedDriverClassLoader loader = current == null ? null : current.loader;
            if (loader == null) {
                throw new IllegalStateException("driver classloader lease is closed");
            }
            return loader;
        }

        /**
         * 获取加载器键；租约关闭后返回 null。
         *
         * @return 加载器键
         */
        public String key() {
            Entry current = this.entry;
            return current == null ? null : current.key;
        }

        /**
         * 租约是否已关闭。
         *
         * @return 已关闭返回 true
         */
        public boolean isClosed() {
            return this.closed.get();
        }

        @Override
        public void close() {
            if (!this.closed.compareAndSet(false, true)) {
                return;
            }
            Entry current = this.entry;
            this.entry = null;
            if (current != null) {
                this.pool.release(current);
            }
        }
    }
}

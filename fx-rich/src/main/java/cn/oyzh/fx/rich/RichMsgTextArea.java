package cn.oyzh.fx.rich;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.thread.ThreadUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.editor.incubator.Editor;
import cn.oyzh.fx.editor.incubator.EditorFormatType;
import cn.oyzh.i18n.I18nHelper;
import jfx.incubator.scene.control.richtext.LineEnding;

import java.util.Collection;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 只读日志消息文本域，支持逐行拼接文本、限制最大行数并按策略裁剪超出行数
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class RichMsgTextArea extends Editor {

    {
        this.setEditable(false);
    }

    /**
     * 单行内容最大长度，避免性能问题
     */
    private int lineMaxLength = 5 * 1024;

    /**
     * 设置行最大值长度
     *
     * @param lineMaxLength 行最大值长度
     */
    public void setLineMaxLength(int lineMaxLength) {
        this.lineMaxLength = lineMaxLength;
    }

    /**
     * 获取行最大值长度
     *
     * @return 获取到的行最大值长度
     */
    public int getLineMaxLength() {
        return lineMaxLength;
    }

    /**
     * 最大行数
     */
    private int lineLimit = 3000;

    /**
     * 限制策略
     * 1 触发限制后保留限制行
     * 2 触发限制后清除全部行
     * 3 触发限制后保留90%行内容
     * 4 触发限制后保留70%行内容
     * 5 触发限制后保留50%行内容
     * 6 触发限制后保留30%行内容
     */
    private byte limitPolicy = 1;

    /**
     * 获取行限制。
     *
     * @return 行限制
     */
    public int getLineLimit() {
        return lineLimit;
    }

    /**
     * 设置行限制。
     *
     * @param lineLimit 行限制
     */
    public void setLineLimit(int lineLimit) {
        this.lineLimit = lineLimit;
    }

    /**
     * 获取限制策略。
     *
     * @return 限制策略
     */
    public byte getLimitPolicy() {
        return limitPolicy;
    }

    /**
     * 设置限制策略。
     *
     * @param limitPolicy 限制策略
     */
    public void setLimitPolicy(byte limitPolicy) {
        this.limitPolicy = limitPolicy;
    }

    /**
     * 消息队列
     */
    private final Queue<String> queue = new LinkedBlockingQueue<>();

    /**
     * 拼接中标志位
     */
    private final AtomicBoolean appending = new AtomicBoolean(false);

    /**
     * 批量追加文本行，自动补全换行符并截断超长行
     *
     * @param lines 待追加的文本行集合
     */
    public void appendLines(Collection<String> lines) {
        if (CollectionUtil.isNotEmpty(lines)) {
            StringBuilder builder = new StringBuilder();
            for (String line : lines) {
                if (line != null) {
                    if (line.length() > this.getLineMaxLength())
                        line = I18nHelper.contentTooLarge();
                    builder.append(line);
                    if (!line.endsWith(this.lineEndingText())) {
                        builder.append(LineEnding.system().getText());
                    }
                }
            }
            this.appendContent(builder.toString());
        }
    }

    @Override
    public void appendLine(String s) {
        if (s != null) {
            if (s.length() > this.getLineMaxLength()) {
                s = I18nHelper.contentTooLarge();
            }
            if (s.endsWith(this.lineEndingText())) {
                this.appendContent(s);
            } else {
                this.appendContent(s + this.lineEndingText());
            }
        }
    }

    @Override
    public void appendContent(String s) {
        if (s != null) {
            try {
                // 检测最大行
                if (this.lineLimit > 0) {
                    long lineCount = this.lineCount();
                    // 删除超出部分行
                    if (lineCount > this.lineLimit) {
                        this.deleteLimitLine(lineCount);
                    }
                }
                //                super.appendText(s);
                this.doAppend(s);
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
    }

    /**
     * 将文本加入消息队列并异步、批量地执行拼接，减少界面刷新次数
     *
     * @param text 待拼接的文本内容
     */
    protected void doAppend(String text) {
        this.queue.add(text);
        if (this.appending.get()) {
            return;
        }
        this.appending.compareAndSet(false, true);
        // 执行拼接
        ThreadUtil.start(() -> {
            try {
                StringBuilder builder = new StringBuilder();
                do {
                    String line = this.queue.poll();
                    if (line != null) {
                        builder.append(line);
                    }
                } while (!this.queue.isEmpty());
                super.appendContent(builder.toString());
            } finally {
                this.appending.compareAndSet(true, false);
            }
        });
    }

    @Override
    public void text(String text) {
        if (this.queue != null) {
            this.queue.clear();
        }
        super.text(text);
    }

    /**
     * 删除超出部分行
     *
     * @param lineCount 行计数
     */
    protected void deleteLimitLine(long lineCount) {
        AtomicInteger endPos = new AtomicInteger(0);
        String text = this.getText();
        // 保留未超出部分
        if (this.limitPolicy == 1) {
            text.lines().limit(lineCount - this.lineLimit).forEach(s -> endPos.addAndGet(s.length() + 1));
        } else if (this.limitPolicy == 2) {// 清空
            endPos.set(this.getLength());
        } else if (this.limitPolicy == 3) {// 保留90%
            text.lines().limit((long) (this.lineLimit * 0.1)).forEach(s -> endPos.addAndGet(s.length() + 1));
        } else if (this.limitPolicy == 4) {// 保留70%
            text.lines().limit((long) (this.lineLimit * 0.3)).forEach(s -> endPos.addAndGet(s.length() + 1));
        } else if (this.limitPolicy == 5) {// 保留50%
            text.lines().limit((long) (this.lineLimit * 0.5)).forEach(s -> endPos.addAndGet(s.length() + 1));
        } else if (this.limitPolicy == 6) {// 保留30%
            text.lines().limit((long) (this.lineLimit * 0.7)).forEach(s -> endPos.addAndGet(s.length() + 1));
        }
        // 删除文本
        if (endPos.get() > 0) {
            this.deleteText(0, endPos.get());
        }
    }

    @Override
    public void initNode() {
        super.initNode();
        this.setFormatType(EditorFormatType.LOG);
    }
}

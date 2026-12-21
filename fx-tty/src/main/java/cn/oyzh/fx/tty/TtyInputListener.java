package cn.oyzh.fx.tty;

import com.jediterm.terminal.TtyConnector;

/**
 * 终端输入与生命周期监听器。
 *
 * <p>终端会话打开/关闭以及收到用户输入（键盘、粘贴、输入法等）时回调，
 * 供上层实现命令并行广播等能力，不改变终端本身的数据流。</p>
 *
 * @author oyzh
 * @since 2026-12-21
 */
public interface TtyInputListener {

    /**
     * 终端会话已打开。
     *
     * @param widget    终端组件
     * @param connector 会话使用的连接器
     */
    default void onSessionOpened(TtyTermWidget widget, TtyConnector connector) {
    }

    /**
     * 终端会话已关闭。
     *
     * @param widget 终端组件
     */
    default void onSessionClosed(TtyTermWidget widget) {
    }

    /**
     * 用户输入字节（控制序列、组合键等）。
     *
     * @param widget 来源终端组件
     * @param bytes  输入字节
     */
    default void onInputBytes(TtyTermWidget widget, byte[] bytes) {
    }

    /**
     * 用户输入文本（普通字符、粘贴、输入法提交等）。
     *
     * @param widget 来源终端组件
     * @param text   输入文本
     */
    default void onInputString(TtyTermWidget widget, String text) {
    }

    /**
     * 终端读取到输出数据。
     *
     * @param widget 终端组件
     * @param text   输出文本
     */
    default void onOutput(TtyTermWidget widget, String text) {
    }
}

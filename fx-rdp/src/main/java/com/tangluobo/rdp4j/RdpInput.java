package com.tangluobo.rdp4j;

/** Toolkit-neutral input lifecycle used by both Swing and JavaFX frontends. */
public interface RdpInput {

    /**
     * 执行gainedFocus处理
     */
    void gainedFocus();

    /**
     * 执行lostFocus处理
     */
    void lostFocus();

    /**
     * 将triggerReady转换为Send
     */
    void triggerReadyToSend();

    /**
     * 执行synchronize锁Keys处理
     */
    void synchronizeLockKeys();

    /**
     * 发送CtrlAltDel
     */
    void sendCtrlAltDel();

    /**
     * 执行dispose处理
     */
    default void dispose() {
    }
}

package com.tangluobo.rdp4j;

import com.tangluobo.rdp4j.RdesktopException;
import com.tangluobo.rdp4j.RdpRedirectionInfo;

/** Internal control-flow exception used to reconnect after a Server Redirection PDU. */
public final class RdpRedirectionException extends RdesktopException {
    private static final long serialVersionUID = 1L;

    private final RdpRedirectionInfo redirection;

    /**
     * 构造RdpRedirectionException实例
     *
     * @param redirection 参数
     */
    public RdpRedirectionException(RdpRedirectionInfo redirection) {
        super(buildMessage(redirection));
        this.redirection = redirection;
    }

    /**
     * 获取Redirection
     *
     * @return 获取到的Redirection
     */
    public RdpRedirectionInfo getRedirection() {
        return redirection;
    }

    /**
     * 构建消息
     *
     * @param value 值
     * @return 结果字符串
     */
    private static String buildMessage(RdpRedirectionInfo value) {
        String target = value.getTargetFqdn();
        if (target == null || target.isBlank()) target = value.getTargetNetAddress();
        if (target == null || target.isBlank()) target = "当前服务器（routing token）";
        return "服务端要求RDP会话重定向: target=" + target
                + ", sessionId=" + Integer.toUnsignedString(value.getSessionId())
                + ", flags=0x" + Integer.toHexString(value.getFlags())
                + ", rdstls=" + value.isPasswordPkEncrypted();
    }
}

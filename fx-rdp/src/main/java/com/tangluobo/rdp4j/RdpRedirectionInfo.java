package com.tangluobo.rdp4j;

import com.tangluobo.rdp4j.RdesktopException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Parsed MS-RDPBCGR Server Redirection Packet. */
public final class RdpRedirectionInfo {

    public static final int LB_TARGET_NET_ADDRESS = 0x00000001;
    public static final int LB_LOAD_BALANCE_INFO = 0x00000002;
    public static final int LB_USERNAME = 0x00000004;
    public static final int LB_DOMAIN = 0x00000008;
    public static final int LB_PASSWORD = 0x00000010;
    public static final int LB_NOREDIRECT = 0x00000080;
    public static final int LB_TARGET_FQDN = 0x00000100;
    public static final int LB_TARGET_NETBIOS_NAME = 0x00000200;
    public static final int LB_TARGET_NET_ADDRESSES = 0x00000800;
    public static final int LB_CLIENT_TSV_URL = 0x00001000;
    public static final int LB_PASSWORD_IS_PK_ENCRYPTED = 0x00004000;
    public static final int LB_REDIRECTION_GUID = 0x00008000;
    public static final int LB_TARGET_CERTIFICATE = 0x00010000;

    private final int sessionId;
    private final int flags;
    private String targetNetAddress;
    private byte[] loadBalanceInfo;
    private String username;
    private String domain;
    private byte[] password;
    private String targetFqdn;
    private String targetNetbiosName;
    private byte[] tsvUrl;
    private byte[] redirectionGuid;
    private byte[] targetCertificate;
    private final List<String> targetNetAddresses = new ArrayList<>();

    /**
     * 构造RdpRedirectionInfo实例
     *
     * @param sessionId 会话标识
     * @param flags 参数
     */
    public RdpRedirectionInfo(int sessionId, int flags) {
        this.sessionId = sessionId;
        this.flags = flags;
    }

    /**
     * 获取会话标识
     *
     * @return 获取到的会话标识
     */
    public int getSessionId() { return sessionId; }
    /**
     * 获取Flags
     *
     * @return 获取到的Flags
     */
    public int getFlags() { return flags; }
    /**
     * 判断是否包含标志
     *
     * @param flag 标志
     * @return 是否满足条件
     */
    public boolean hasFlag(int flag) { return (flags & flag) != 0; }
    /**
     * 判断是否为NoRedirect
     *
     * @return 是否满足条件
     */
    public boolean isNoRedirect() { return hasFlag(LB_NOREDIRECT); }
    /**
     * 判断是否为密码PkEncrypted
     *
     * @return 是否满足条件
     */
    public boolean isPasswordPkEncrypted() { return hasFlag(LB_PASSWORD_IS_PK_ENCRYPTED); }

    /**
     * 获取目标Net地址
     *
     * @return 获取到的目标Net地址
     */
    public String getTargetNetAddress() { return targetNetAddress; }
    /**
     * 设置目标Net地址
     *
     * @param value 值
     */
    public void setTargetNetAddress(String value) { targetNetAddress = value; }
    /**
     * 获取加载Balance信息
     *
     * @return 获取到的加载Balance信息
     */
    public byte[] getLoadBalanceInfo() { return copy(loadBalanceInfo); }
    /**
     * 设置加载Balance信息
     *
     * @param value 值
     */
    public void setLoadBalanceInfo(byte[] value) { loadBalanceInfo = copy(value); }
    /**
     * 获取Username
     *
     * @return 获取到的Username
     */
    public String getUsername() { return username; }
    /**
     * 设置Username
     *
     * @param value 值
     */
    public void setUsername(String value) { username = value; }
    /**
     * 获取Domain
     *
     * @return 获取到的Domain
     */
    public String getDomain() { return domain; }
    /**
     * 设置Domain
     *
     * @param value 值
     */
    public void setDomain(String value) { domain = value; }
    /**
     * 获取密码
     *
     * @return 获取到的密码
     */
    public byte[] getPassword() { return copy(password); }
    /**
     * 设置密码
     *
     * @param value 值
     */
    public void setPassword(byte[] value) { password = copy(value); }
    /**
     * 获取目标Fqdn
     *
     * @return 获取到的目标Fqdn
     */
    public String getTargetFqdn() { return targetFqdn; }
    /**
     * 设置目标Fqdn
     *
     * @param value 值
     */
    public void setTargetFqdn(String value) { targetFqdn = value; }
    /**
     * 获取目标Netbios名称
     *
     * @return 获取到的目标Netbios名称
     */
    public String getTargetNetbiosName() { return targetNetbiosName; }
    /**
     * 设置目标Netbios名称
     *
     * @param value 值
     */
    public void setTargetNetbiosName(String value) { targetNetbiosName = value; }
    /**
     * 获取TsvURL
     *
     * @return 获取到的TsvURL
     */
    public byte[] getTsvUrl() { return copy(tsvUrl); }
    /**
     * 设置TsvURL
     *
     * @param value 值
     */
    public void setTsvUrl(byte[] value) { tsvUrl = copy(value); }
    /**
     * 获取RedirectionGuid
     *
     * @return 获取到的RedirectionGuid
     */
    public byte[] getRedirectionGuid() { return copy(redirectionGuid); }
    /**
     * 设置RedirectionGuid
     *
     * @param value 值
     */
    public void setRedirectionGuid(byte[] value) { redirectionGuid = copy(value); }
    /**
     * 获取目标Certificate
     *
     * @return 获取到的目标Certificate
     */
    public byte[] getTargetCertificate() { return copy(targetCertificate); }
    /**
     * 设置目标Certificate
     *
     * @param value 值
     */
    public void setTargetCertificate(byte[] value) { targetCertificate = copy(value); }
    /**
     * 获取目标Net地址列表
     *
     * @return 获取到的目标Net地址列表
     */
    public List<String> getTargetNetAddresses() {
        return Collections.unmodifiableList(targetNetAddresses);
    }
    /**
     * 添加目标Net地址
     *
     * @param value 值
     */
    public void addTargetNetAddress(String value) { targetNetAddresses.add(value); }

    /**
     * Returns the clear-text redirect password. Encrypted RDSTLS credentials
     * deliberately remain opaque and are never converted or logged.
     */
    public char[] getClearTextPassword() throws RdesktopException {
        if (isPasswordPkEncrypted()) {
            throw new RdesktopException("重定向密码采用RDSTLS加密格式");
        }
        if (password == null || password.length == 0) {
            return new char[0];
        }
        if ((password.length & 1) != 0) {
            throw new RdesktopException("重定向密码的UTF-16LE长度无效");
        }
        String decoded = new String(password, StandardCharsets.UTF_16LE);
        int terminator = decoded.indexOf('\0');
        if (terminator >= 0) {
            decoded = decoded.substring(0, terminator);
        }
        return decoded.toCharArray();
    }

    /**
     * Selects a target only when the packet does not use an opaque routing token.
     *
     * @param currentHost 当前主机
     */
    public String selectTargetHost(String currentHost) {
        if (loadBalanceInfo != null && loadBalanceInfo.length > 0) {
            return currentHost;
        }
        if (targetFqdn != null && !targetFqdn.isBlank()) return targetFqdn;
        if (targetNetAddress != null && !targetNetAddress.isBlank()) return targetNetAddress;
        if (targetNetbiosName != null && !targetNetbiosName.isBlank()) return targetNetbiosName;
        if (!targetNetAddresses.isEmpty()) return targetNetAddresses.get(0);
        return currentHost;
    }

    /**
     * 复制
     *
     * @param value 值
     * @return 结果集合
     */
    private static byte[] copy(byte[] value) {
        return value == null ? null : value.clone();
    }
}

package com.tangluobo.rdp4j;

/**
 * Opaque one-time credentials carried by an RDSTLS Server Redirection PDU.
 *
 * <p>The password is intentionally kept as bytes: with
 * {@code LB_PASSWORD_IS_PK_ENCRYPTED} it is a target-server encrypted blob,
 * not a UTF-16 password and must never be decoded or logged.</p>
 */
public final class RdstlsCredentials {
    private final String domain;
    private final String username;
    private final byte[] redirectionGuid;
    private final byte[] encryptedPassword;

    /**
     * 构造RdstlsCredentials实例
     *
     * @param domain 参数
     * @param username 参数
     * @param redirectionGuid redirectionGuid
     * @param encryptedPassword encrypted密码
     */
    public RdstlsCredentials(String domain, String username,
                             byte[] redirectionGuid, byte[] encryptedPassword) {
        this.domain = domain == null ? "" : domain;
        this.username = username == null ? "" : username;
        this.redirectionGuid = copy(redirectionGuid);
        this.encryptedPassword = copy(encryptedPassword);
    }

    /**
     * 获取Domain
     *
     * @return 获取到的Domain
     */
    public String getDomain() {
        return domain;
    }

    /**
     * 获取Username
     *
     * @return 获取到的Username
     */
    public String getUsername() {
        return username;
    }

    /**
     * 获取RedirectionGuid
     *
     * @return 获取到的RedirectionGuid
     */
    public byte[] getRedirectionGuid() {
        return copy(redirectionGuid);
    }

    /**
     * 获取Encrypted密码
     *
     * @return 获取到的Encrypted密码
     */
    public byte[] getEncryptedPassword() {
        return copy(encryptedPassword);
    }

    /**
     * 复制
     *
     * @param value 值
     * @return 结果集合
     */
    private static byte[] copy(byte[] value) {
        return value == null ? new byte[0] : value.clone();
    }
}

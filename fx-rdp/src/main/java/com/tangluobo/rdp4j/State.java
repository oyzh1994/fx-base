package com.tangluobo.rdp4j;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.util.StringUtil;
import com.tangluobo.rdp4j.CredentialProvider.CredentialType;
import com.tangluobo.rdp4j.graphics.RdesktopCanvas;
import com.tangluobo.rdp4j.layers.Rdp;

import java.io.File;
import java.net.InetAddress;
import java.util.List;
import java.util.StringTokenizer;
import java.util.concurrent.Semaphore;

public class State {
    private String workstationName;
    private boolean colorPointer = true;
    private int colorPointerCacheSize = 20;
    private SecurityType securityType = SecurityType.STANDARD;
    private int height;
    private boolean negotiated;
    private Options options;
    private int pointerCacheSize = 20;
    private boolean rdp5;
    private int serverBpp = 24;
    private int serverRdpVersion;
    private int width;
    private boolean licenceIssued = false;
    private boolean readCert = false;
    private int serverChannelId;
    private int shareId;
    private boolean active;
    private int lastReason;
    private String clientDomain;
    private String clientIp;
    private int clientAddressFamily;
    private String clientDir;
    private String cookie;
    private byte[] routingToken;
    private CredentialProvider credentialProvider;
    private Semaphore commLock = new Semaphore(1);
    private int mcsUserId;
    private Cache cache;
    private Rdp rdp;
    private RdesktopCanvas canvas;
    private int serverStatus;
    private int sessionKeyEncryptionMethod;

    /**
     * 构造State实例
     *
     * @param options 参数
     */
    public State(Options options) {
        this.options = options;
        /*
         * Work out client IP / name to use. It may be configured, or
         * automatically detected (default)
         */
        try {
            workstationName = options.getWorkstationName();
            if (StringUtil.isBlank(workstationName))
                workstationName = new StringTokenizer(InetAddress.getLocalHost().getHostName(), ".").nextToken().trim();
        } catch (Exception e) {
        }
        try {
            clientIp = options.getClientIp();
            if (StringUtil.isBlank(clientIp))
                clientIp = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
        }
        if (workstationName == null || workstationName.length() == 0)
            workstationName = "localhost";
        if (clientIp == null || clientIp.length() == 0)
            clientIp = "127.0.0.1";
        // workstationName = workstationName.toUpperCase();
        /* Client dir */
        clientDir = options.getClientDir();
        if (StringUtil.isBlank(clientDir)) {
            if (OSUtil.isWindows())
                clientDir = System.getProperty("user.dir");
            else
                clientDir = "C:" + System.getProperty("user.dir").replace(File.separator, "\\");
        }
        /* Client address family */
        clientAddressFamily = options.getClientAddressFamily();
        if (clientAddressFamily == -1) {
            if (clientIp.matches("^(([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.){3}([01]?\\d\\d?|2[0-4]\\d|25[0-5])$")) {
                clientAddressFamily = Rdp.AF_INET;
            } else {
                clientAddressFamily = Rdp.AF_INET6;
            }
        }
        clientDomain = options.getClientDomain();
        if (StringUtil.isBlank(clientDomain)) {
            /* Maybe useful on Windows */
            clientDomain = System.getenv("USERDOMAIN"); // NTML domain
            // TODO fqdn is USERDNSDOMAIN
        }
        /* Cache */
        cache = new Cache(this);
        /* Initial state. */
        width = options.getWidth() == 0 ? 1024 : options.getWidth();
        height = options.getHeight() == 0 ? 768 : options.getHeight();
        serverBpp = options.getBpp();
        cookie = options.getCookie();
        routingToken = options.getRoutingToken();
        if (!options.getSecurityTypes().isEmpty()) {
            securityType = options.getSecurityTypes().get(options.getSecurityTypes().size() - 1);
        }
        this.rdp5 = options.isRdp5();
    }

    /**
     * 获取服务端状态
     *
     * @return 获取到的服务端状态
     */
    public int getServerStatus() {
        return serverStatus;
    }

    /**
     * 设置服务端状态
     *
     * @param serverStatus 服务端状态
     */
    public void setServerStatus(int serverStatus) {
        this.serverStatus = serverStatus;
    }

    /**
     * 获取Rdp
     *
     * @return 获取到的Rdp
     */
    public Rdp getRdp() {
        return rdp;
    }

    /**
     * 设置Rdp
     *
     * @param rdp 参数
     */
    public void setRdp(Rdp rdp) {
        this.rdp = rdp;
    }

    /**
     * 获取Canvas
     *
     * @return 获取到的Canvas
     */
    public RdesktopCanvas getCanvas() {
        return canvas;
    }

    /**
     * 设置Canvas
     *
     * @param canvas 参数
     */
    public void setCanvas(RdesktopCanvas canvas) {
        this.canvas = canvas;
    }

    /**
     * 获取缓存
     *
     * @return 获取到的缓存
     */
    public Cache getCache() {
        return cache;
    }

    /**
     * 获取Mcs用户标识
     *
     * @return 获取到的Mcs用户标识
     */
    public int getMcsUserId() {
        return mcsUserId;
    }

    /**
     * 设置Mcs用户标识
     *
     * @param mcsUserId mcs用户标识
     */
    public void setMcsUserId(int mcsUserId) {
        this.mcsUserId = mcsUserId;
    }

    /**
     * 获取Comm锁
     *
     * @return 获取到的Comm锁
     */
    public Semaphore getCommLock() {
        return commLock;
    }

    /**
     * 获取Cookie
     *
     * @return 获取到的Cookie
     */
    public String getCookie() {
        return cookie;
    }

    /**
     * 获取Routing令牌
     *
     * @return 获取到的Routing令牌
     */
    public byte[] getRoutingToken() {
        return routingToken == null ? null : routingToken.clone();
    }

    /**
     * 获取CredentialProvider
     *
     * @return 获取到的CredentialProvider
     */
    public CredentialProvider getCredentialProvider() {
        return credentialProvider;
    }

    /**
     * 设置CredentialProvider
     *
     * @param credentialProvider credentialProvider
     */
    public void setCredentialProvider(CredentialProvider credentialProvider) {
        this.credentialProvider = credentialProvider;
    }

    /**
     * 获取客户端目录
     *
     * @return 获取到的客户端目录
     */
    public String getClientDir() {
        return clientDir;
    }

    /**
     * 设置客户端目录
     *
     * @param clientDir 客户端目录
     */
    public void setClientDir(String clientDir) {
        this.clientDir = clientDir;
    }

    /**
     * 获取客户端地址Family
     *
     * @return 获取到的客户端地址Family
     */
    public int getClientAddressFamily() {
        return clientAddressFamily;
    }

    /**
     * 设置客户端地址Family
     *
     * @param clientAddressFamily 客户端地址Family
     */
    public void setClientAddressFamily(int clientAddressFamily) {
        this.clientAddressFamily = clientAddressFamily;
    }

    /**
     * 获取客户端IP 地址
     *
     * @return 获取到的客户端IP 地址
     */
    public String getClientIp() {
        return clientIp;
    }

    /**
     * 判断是否为Active
     *
     * @return 是否满足条件
     */
    public boolean isActive() {
        return active;
    }

    /**
     * 设置Active
     *
     * @param active 参数
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * 获取服务端通道标识
     *
     * @return 获取到的服务端通道标识
     */
    public int getServerChannelId() {
        return serverChannelId;
    }

    /**
     * 设置服务端通道标识
     *
     * @param serverChannelId 服务端通道标识
     */
    public void setServerChannelId(int serverChannelId) {
        this.serverChannelId = serverChannelId;
    }

    /**
     * 判断是否为读取Cert
     *
     * @return 是否满足条件
     */
    public boolean isReadCert() {
        return readCert;
    }

    /**
     * 设置读取Cert
     *
     * @param readCert 读取Cert
     */
    public void setReadCert(boolean readCert) {
        this.readCert = readCert;
    }

    /**
     * 判断是否为LicenceIssued
     *
     * @return 是否满足条件
     */
    public boolean isLicenceIssued() {
        return licenceIssued;
    }

    /**
     * 设置LicenceIssued
     *
     * @param licenceIssued licenceIssued
     */
    public void setLicenceIssued(boolean licenceIssued) {
        this.licenceIssued = licenceIssued;
    }

    /**
     * 获取字节Mask
     *
     * @return 获取到的字节Mask
     */
    public int getByteMask() {
        // public final int bpp_mask = 0xFFFFFF >> 8 * (3 - Bpp); // Correction
        // value to
        // // ensure only the
        // // relevant
        if (serverBpp == 8)
            return 0xFF;
        else
            return 0xFFFFFF;
    }

    /**
     * 获取字节数组PerPixel
     *
     * @return 获取到的字节数组PerPixel
     */
    public int getBytesPerPixel() {
        return (serverBpp + 7) / 8;
    }

    /**
     * 获取Workstation名称
     *
     * @return 获取到的Workstation名称
     */
    public String getWorkstationName() {
        return workstationName;
    }

    /**
     * 获取颜色Pointer缓存大小
     *
     * @return 获取到的颜色Pointer缓存大小
     */
    public int getColorPointerCacheSize() {
        return colorPointerCacheSize;
    }

    /**
     * 获取高度
     *
     * @return 获取到的高度
     */
    public int getHeight() {
        return height;
    }

    /**
     * 获取Options
     *
     * @return 获取到的Options
     */
    public Options getOptions() {
        return options;
    }

    /**
     * 获取Pointer缓存大小
     *
     * @return 获取到的Pointer缓存大小
     */
    public int getPointerCacheSize() {
        return pointerCacheSize;
    }

    /**
     * 获取服务端Bpp
     *
     * @return 获取到的服务端Bpp
     */
    public int getServerBpp() {
        return serverBpp;
    }

    /**
     * 获取服务端Rdp版本
     *
     * @return 获取到的服务端Rdp版本
     */
    public int getServerRdpVersion() {
        return serverRdpVersion;
    }

    /**
     * 获取宽度
     *
     * @return 获取到的宽度
     */
    public int getWidth() {
        return width;
    }

    /**
     * 判断是否为颜色Pointer
     *
     * @return 是否满足条件
     */
    public boolean isColorPointer() {
        return colorPointer;
    }

    /**
     * 获取Security类型
     *
     * @return 获取到的Security类型
     */
    public SecurityType getSecurityType() {
        return securityType;
    }

    /**
     * 判断是否为Negotiated
     *
     * @return 是否满足条件
     */
    public boolean isNegotiated() {
        return negotiated;
    }

    /**
     * 判断是否为RDP5
     *
     * @return 是否满足条件
     */
    public boolean isRDP5() {
        return rdp5;
    }

    /**
     * 设置颜色Pointer
     *
     * @param colorPointer 颜色Pointer
     */
    public void setColorPointer(boolean colorPointer) {
        this.colorPointer = colorPointer;
    }

    /**
     * 设置颜色Pointer缓存大小
     *
     * @param colorPointerCacheSize 颜色Pointer缓存大小
     */
    public void setColorPointerCacheSize(int colorPointerCacheSize) {
        this.colorPointerCacheSize = colorPointerCacheSize;
    }

    /**
     * 设置Security类型
     *
     * @param securityType security类型
     */
    public void setSecurityType(SecurityType securityType) {
        this.securityType = securityType;
    }

    /**
     * 设置高度
     *
     * @param height 高度
     */
    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * 设置Negotiated
     */
    public void setNegotiated() {
        this.negotiated = true;
    }

    /**
     * 设置Pointer缓存大小
     *
     * @param pointerCacheSize pointer缓存大小
     */
    public void setPointerCacheSize(int pointerCacheSize) {
        this.pointerCacheSize = pointerCacheSize;
    }

    /**
     * 设置RDP5
     *
     * @param rdp5 参数
     */
    public void setRDP5(boolean rdp5) {
        if (this.rdp5 != rdp5) {
            this.rdp5 = rdp5;
            if (rdp5)
                JulLog.info("Activating RDP5+");
        } else {
            JulLog.info("Activating RDP4");
        }
    }

    /**
     * 设置服务端Bpp
     *
     * @param serverBpp 服务端Bpp
     */
    public void setServerBpp(int serverBpp) {
        this.serverBpp = serverBpp;
    }

    /**
     * 设置服务端Rdp版本
     *
     * @param serverRdpVersion 服务端Rdp版本
     */
    public void setServerRdpVersion(int serverRdpVersion) {
        this.serverRdpVersion = serverRdpVersion;
        if (serverRdpVersion == 1) {
            JulLog.info("Switching to RDP4 because of server version.");
            rdp5 = false;
        }
    }

    /**
     * 设置宽度
     *
     * @param width 宽度
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * 获取Share标识
     *
     * @return 获取到的Share标识
     */
    public int getShareId() {
        return shareId;
    }

    /**
     * 设置Share标识
     *
     * @param shareId share标识
     */
    public void setShareId(int shareId) {
        this.shareId = shareId;
    }

    /**
     * 获取LastReason
     *
     * @return 获取到的LastReason
     */
    public int getLastReason() {
        return lastReason;
    }

    /**
     * 设置LastReason
     *
     * @param lastReason lastReason
     */
    public void setLastReason(int lastReason) {
        this.lastReason = lastReason;
    }

    /**
     * 获取Credential
     *
     * @param scope 作用域
     * @param attempts 参数
     * @param type 类型
     * @return 获取到的Credential
     */
    public String getCredential(String scope, int attempts, CredentialType type) {
        if (credentialProvider == null)
            return null;
        List<String> l = credentialProvider.getCredentials(scope, attempts, type);
        return l == null || l.isEmpty() ? null : l.get(0);
    }

    /**
     * 获取客户端Domain
     *
     * @return 获取到的客户端Domain
     */
    public String getClientDomain() {
        return clientDomain;
    }

    /**
     * 获取会话键Encryption方法
     *
     * @return 获取到的会话键Encryption方法
     */
    public int getSessionKeyEncryptionMethod() {
        return sessionKeyEncryptionMethod;
    }

    /**
     * 设置会话键Encryption方法
     *
     * @param sessionKeyEncryptionMethod 会话键Encryption方法
     */
    public void setSessionKeyEncryptionMethod(int sessionKeyEncryptionMethod) {
        this.sessionKeyEncryptionMethod = sessionKeyEncryptionMethod;
    }
}

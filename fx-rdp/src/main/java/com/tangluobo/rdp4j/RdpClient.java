package com.tangluobo.rdp4j;

import java.util.Locale;

import cn.oyzh.common.log.JulLog;
import com.tangluobo.rdp4j.clipboard.FixedClipChannel;
import com.tangluobo.rdp4j.frontend.RdpFrontend;
import com.tangluobo.rdp4j.graphics.RdesktopCanvas;
import com.tangluobo.rdp4j.io.DefaultIO;
import com.tangluobo.rdp4j.keymapping.KeyCode_FileBased;
import com.tangluobo.rdp4j.layers.Rdp;
import com.tangluobo.rdp4j.layers.nla.HResultException;
import com.tangluobo.rdp4j.rdp5.VChannels;

import javax.net.ssl.X509TrustManager;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URL;
import java.security.cert.X509Certificate;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;

/**
 * RDP客户端封装类，基于com.sshtools:rdp库
 * 提供连接、断开、状态查询等功能，支持NLA认证和多会话
 */
public class RdpClient {

    private volatile boolean connected = false;
    private volatile Rdp rdpLayer;
    private RdesktopCanvas canvas;
    private com.tangluobo.rdp4j.State state;
    private Options options;
    private BiConsumer<String, Throwable> onDisconnected;
    private Runnable onConnected;
    private Runnable onFirstFrame;
    //    private Thread rdpThread;
    private volatile boolean mapClipboard = true;
    private volatile boolean soundEnabled = true;
    private volatile com.tangluobo.rdp4j.RdpsndChannel rdpsndChannel;
    private volatile FixedClipChannel clipboardChannel;
    private final AtomicLong attemptSequence = new AtomicLong();
    private final AtomicLong firstFrameNotifiedAttempt = new AtomicLong();
    private final AtomicBoolean disconnectNotified = new AtomicBoolean();
    private volatile long currentAttemptId;
    private volatile com.tangluobo.rdp4j.io.IO currentIo;
    private volatile boolean connectCancelled;
    private volatile ScheduledExecutorService clipboardPollExecutor;
    private volatile ScheduledFuture<?> clipboardPollFuture;
    private final RdpFrontend frontend;

    /**
     * TLS handshake is occasionally reset by the server (observed on GNOME
     * Remote Desktop after an aborted session). A reset is transient and must
     * not be interpreted as "the server does not support TLS".
     */
    private static final int TLS_RETRY_LIMIT = Math.max(0,
            Integer.getInteger("rdp.tls.retryLimit", 2));
    private static final long TLS_RETRY_DELAY_MILLIS = Math.max(0L,
            Long.getLong("rdp.tls.retryDelayMillis", 500L));

    /**
     * 嵌入式IContext实现，不创建独立窗口
     */
    private class EmbeddedContext implements IContext {
        private final long attemptId;
        private final com.tangluobo.rdp4j.State attemptState;
        private volatile RdesktopCanvas attemptCanvas;
        private volatile boolean loggedOn = false;
        private volatile boolean ready = false;

        /**
         * 构造EmbeddedContext实例
         *
         * @param attemptId 尝试标识
         * @param attemptState 尝试状态
         */
        EmbeddedContext(long attemptId, com.tangluobo.rdp4j.State attemptState) {
            this.attemptId = attemptId;
            this.attemptState = attemptState;
        }

        /**
         * 绑定Canvas
         *
         * @param attemptCanvas 尝试Canvas
         */
        void bindCanvas(RdesktopCanvas attemptCanvas) {
            this.attemptCanvas = attemptCanvas;
        }

        /**
         * 判断是否为当前尝试
         *
         * @return 是否满足条件
         */
        private boolean isCurrentAttempt() {
            return attemptId == currentAttemptId;
        }

        @Override
        public void dispose() {
            if (isCurrentAttempt()) {
                connected = false;
                shutdownSoundChannel();
            }
        }

        @Override
        public void error(Exception e, boolean sysexit) {
            if (sysexit && !isCurrentAttempt()) {
                JulLog.error("忽略已被替换的RDP连接错误, attempt=" + attemptId);
                return;
            }
            JulLog.error("RDP错误: " + e.getMessage(), e);
            if (sysexit) {
                notifyDisconnected("连接错误: " + describeException(e), e);
            }
        }

        @Override
        public byte[] loadLicense() throws java.io.IOException {
            // 暂不支持许可证持久化
            return null;
        }

        @Override
        public void saveLicense(byte[] license) throws java.io.IOException {
            // 暂不支持许可证持久化
        }

        @Override
        public void screenResized(int width, int height, boolean clientInitiated) {
            JulLog.info("屏幕大小变更: " + width + "x" + height);
        }

        @Override
        public void setLoggedOn() {
            loggedOn = true;
            JulLog.info("RDP登录成功");
        }

        @Override
        public void toggleFullScreen() {
            // 嵌入模式不支持全屏切换
        }

        @Override
        public void ready(ReadyType readyType) {
            if (!isCurrentAttempt()) {
                JulLog.error("忽略已被替换的RDP连接ready回调, attempt=" + attemptId);
                return;
            }
            JulLog.info("RDP ready回调: " + readyType);
            // 关键：必须调用canvas.triggerReady()！
            // RdesktopFrame的标准实现会调用canvas.triggerReady(ready)，
            // 这在INPUT阶段触发input.triggerReadyToSend()→doLockKeys()，
            // 发送CapsLock/NumLock同步键事件，这是服务器开始推送画面的前提条件。
            // 不调用triggerReady(INPUT)会导致服务器不推送画面数据（黑屏）。
            RdesktopCanvas targetCanvas = attemptCanvas;
            if (targetCanvas != null) {
                targetCanvas.triggerReady(readyType);
            }
            if (readyType == ReadyType.DISPLAY) {
                ready = true;
                connected = true;
                JulLog.info("RDP桌面就绪，触发onConnected回调, rdp5=" + attemptState.isRDP5());
                if (onConnected != null) {
                    onConnected.run();
                }
            }
        }

        /**
         * 判断是否为LoggedOn
         *
         * @return 是否满足条件
         */
        public boolean isLoggedOn() {
            return loggedOn;
        }

        /**
         * 判断是否为Ready
         *
         * @return 是否满足条件
         */
        public boolean isReady() {
            return ready;
        }
    }

//    public RdpClient() {
//        this(new SwingRdpFrontend());
//    }

    /**
     * 构造RdpClient实例
     *
     * @param frontend 前端
     */
    public RdpClient(RdpFrontend frontend) {
        this.frontend = Objects.requireNonNull(frontend, "frontend");
        this.frontend.setFocusGainedListener(this::synchronizeClipboard);
    }

    /**
     * 连接到RDP服务器（异步，连接就绪后通过onConnected回调通知）
     *
     * @param host         服务器地址
     * @param port         服务器端口（通常3389）
     * @param username     用户名
     * @param password     密码
     * @param domain       域名（可为null）
     * @param width        桌面宽度
     * @param height       桌面高度
     * @param bpp          色深（16/24）
     * @param useSsl       是否使用SSL/TLS加密（无TLS服务器需设为false）
     * @param mapClipboard 是否启用剪贴板同步（本地与远程桌面互拷文本）
     * @param enableSound enableSound
     */
    public void connect(String host, int port, String username, String password,
                        String domain, int width, int height, int bpp, boolean useSsl,
                        boolean mapClipboard, boolean enableSound) {
        connect(host, port, username, password, domain, width, height, bpp, useSsl,
                mapClipboard, enableSound, true);
    }

    /**
     * 连接到RDP服务器（异步，连接就绪后通过onConnected回调通知）。
     *
     * @param enableWallpaper 是否启用远程桌面壁纸
     * @param host 主机
     * @param port 端口
     * @param username 参数
     * @param password 密码
     * @param domain 参数
     * @param width 宽度
     * @param height 高度
     * @param bpp 参数
     * @param useSsl useSsl
     * @param mapClipboard 映射Clipboard
     * @param enableSound enableSound
     */
    public void connect(String host, int port, String username, String password,
                        String domain, int width, int height, int bpp, boolean useSsl,
                        boolean mapClipboard, boolean enableSound, boolean enableWallpaper) {
        if (connected) {
            throw new IllegalStateException("RDP客户端已连接，请先断开当前连接");
        }
        connectCancelled = false;
        disconnectNotified.set(false);
        retireCurrentAttempt();
        this.mapClipboard = mapClipboard;
        this.soundEnabled = enableSound;
        // 创建配置
        options = new Options();
        options.setWidth(width);
        options.setHeight(height);
        // RDPGFX uses XRGB/ARGB 32-bit surfaces, and GNOME Remote Desktop
        // rejects a client that advertises the Graphics Pipeline with a lower
        // colour depth. The legacy setting remains an input compatibility
        // option; the wire session is promoted to 32 bpp.
        options.setBpp(bpp);
        options.setRdp5(true);
        options.setPacketEncryption(true);
        options.setBitmapCaching(true);
        options.setMapClipboard(mapClipboard);
        options.setLowLatency(true);
        if (!enableWallpaper) {
            options.setRdp5PerformanceFlags(options.getRdp5PerformanceFlags()
                    | Rdp.PERF_DISABLE_WALLPAPER);
        }

        // 绝不能在正常会话中打开：每个屏幕/音频包都会同步写完整十六进制。
        options.setDebugHexdump(false);

        // 配置安全类型。启用增强安全时在第一次X.224协商中同时声明TLS和
        // CredSSP/NLA，并把HYBRID放到最后作为首选。这样强制NLA的服务器会
        // 直接选中HYBRID，不再先建立一条必然失败的纯TLS连接再立即重连。
        // GNOME Remote Desktop 42在前一条连接尚未完全清理时可能拒绝第二次
        // 桌面会话创建，并以ERRINFO_RPC_INITIATED_DISCONNECT(0x0001)终止它。
        // 不要求NLA的服务器仍可从同一个声明中选择SSL；只支持Standard的
        // 老服务器则沿用ISO层的无协商降级路径。
        options.getSecurityTypes().clear();
        options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.STANDARD);
        if (useSsl) {
            options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.SSL);
            options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.HYBRID);
        }

        // 设置宽松的TrustManager：接受RDP服务器自签名证书
        X509TrustManager permissiveTrustManager = new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) {
            }

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }
        };
        options.setTrustManager(permissiveTrustManager);

        // 应用RDP TLS兼容性修复（替换Transport.CIPHERS + 设置SSLContext + 移除安全限制）
        com.tangluobo.rdp4j.RdpTlsFix.apply(permissiveTrustManager);

        // 创建凭证
        com.tangluobo.rdp4j.DefaultCredentialsProvider dcp = new com.tangluobo.rdp4j.DefaultCredentialsProvider();
        if (username != null)
            dcp.setUsername(username);
        if (password != null)
            dcp.setPassword(password.toCharArray());
        if (domain != null && !domain.isEmpty())
            dcp.setDomain(domain);

        // 创建状态（使用RdpState阻止processGeneralCaps错误禁用RDP5）
        RdpState rdpState = new RdpState(options);
        rdpState.lockRdp5(); // 在连接前锁定RDP5状态
        state = rdpState;

        // 加载键盘映射（keymaps在rdp JAR的根目录下）
        String keyMapPath = "keymaps/";
        String mapFile = "en-us";
        try {
            // 尝试从rdp JAR的classpath加载
            URL resource = KeyCode_FileBased.class.getResource("/" + keyMapPath + mapFile);
            if (resource == null) {
                // 备选：用ClassLoader加载
                resource = ClassLoader.getSystemResource(keyMapPath + mapFile);
            }
            if (resource != null) {
                InputStream istr = resource.openStream();
                if (istr != null) {
                    KeyCode_FileBased keyMap = new KeyCode_FileBased(options, resource, istr);
                    options.setKeymap(keyMap);
                    istr.close();
                    JulLog.info("键盘映射加载成功: " + mapFile);
                }
            } else {
                JulLog.warn("未找到键盘映射文件: " + keyMapPath + mapFile + "，使用默认映射");
            }
        } catch (Exception e) {
            JulLog.error("加载键盘映射失败: " + e.getMessage());
        }

        // 创建虚拟通道（FixedVChannels修复库分片重组NPE：大消息分片即断连）
        VChannels channels = new com.tangluobo.rdp4j.FixedVChannels(state);

        // 创建嵌入式Context
        long attemptId = beginAttempt();
        EmbeddedContext context = new EmbeddedContext(attemptId, state);

        // 创建画布（不在SwingNode中显示，直到ready回调触发）
        canvas = createFrontendCanvas(context, state);
        context.bindCanvas(canvas);
        state.setCanvas(canvas);
        configureDisplayFrameCallback(canvas, attemptId);

        // Windows只在客户端声明RDPDR时启动RDPSND服务端。
        registerRdpdrChannel(channels);

        // 注册剪贴板同步通道（含焦点监听，焦点切换时同步本地/远程剪贴板内容）
        registerClipboardChannel(state, canvas, channels);

        // 注册音频重定向通道（保持MSTSC典型静态通道顺序）
        registerSoundChannel(channels);
        registerGraphicsChannel(channels, attemptId);

        // 创建RDP层（使用RdpPatch修复rdp5_process加密bug）
        rdpLayer = new RdpPatch(context, state, channels);
        configureFrameCallback((RdpPatch) rdpLayer, attemptId);

        // 核心修复1：通过反射替换Transport为RdpTransport
        // RdpTransport覆盖negotiateSSL()方法，强制使用TLS 1.2协议
        // 这解决了Transport.negotiateSSL()未调用setEnabledProtocols()
        // 导致SSLSocket尝试TLS 1.3而被Windows RDP服务器Connection Reset的问题
        // 同时传入hostname用于SNI（Server Name Indication），避免Windows Server 2012 R2+
        // 因缺少SNI扩展而重置TLS连接
        com.tangluobo.rdp4j.RdpTlsFix.injectRdpTransport(rdpLayer, host);

        // javardp 3.0.0 把带 FASTPATH_OUTPUT_ENCRYPTED 标志（0x02）的包误判为 slow-path。
        // 替换接收器，使其按 action 位而不是完整低两位识别 fast-path。
        RdpIsoFix.injectRdpIso(rdpLayer);

        // 在新线程中执行RDP连接（connect+mainLoop是阻塞调用）
        //        rdpThread = new Thread(() -> {
        try {
            JulLog.info("开始RDP连接: " + host + ":" + port + " useSsl=" + useSsl);
            connectLayer(new DefaultIO(InetAddress.getByName(host), port), dcp);
            // TLS/HYBRID仍会在Demand Active之前通过Basic Security Header
            // 发送服务器许可PDU。必须由Licence.process()在收到有效许可
            // 结果后更新licenceIssued，不能在connect()返回时提前跳过。
            JulLog.info("RDP协议握手完成，进入主循环: " + host + ":" + port);
            rdpLayer.mainLoop();
            JulLog.info("RDP主循环正常退出");
            notifyDisconnected("服务器已关闭连接", null);
        } catch (com.tangluobo.rdp4j.RdpRedirectionException e) {
            // HYBRID is now negotiated on the first transport, so GNOME's
            // RDSTLS handover can arrive here instead of in the historical
            // HYBRID fallback method. Continue with the same bounded
            // redirection state machine rather than exposing this internal
            // control-flow packet as a connection error.
            JulLog.info("首次HYBRID连接收到服务端会话重定向，进入重定向兼容流程: "
                    + e.getMessage());
            retryWithHybridSecurity(host, port, dcp, e);
        } catch (com.tangluobo.rdp4j.RdesktopDisconnectException e) {
            JulLog.info("RDP连接断开: " + e.getMessage());
            notifyDisconnected(describeDisconnect(e), e);
        } catch (RdesktopLicenseException e) {
            JulLog.error("RDP许可证错误: " + e.getMessage());
            notifyDisconnected("许可证错误: " + e.getMessage(), e);
        } catch (com.tangluobo.rdp4j.RdesktopException e) {
            if (useSsl && isTlsNegotiationFailure(e)) {
                JulLog.warn("SSL协商失败，完整异常: " + describeException(e), e);
                if (connectCancelled) {
                    return;
                }
                // A reset/alert during the handshake is transient. STANDARD
                // cannot satisfy servers that select HYBRID/NLA (for example
                // gnome-remote-desktop); retry the negotiated security type
                // with a brand-new socket instead.
                if (state != null && state.getSecurityType() == com.tangluobo.rdp4j.SecurityType.HYBRID) {
                    JulLog.warn("HYBRID TLS握手瞬态失败，使用全新连接重试HYBRID（不回退STANDARD）...");
                    retryWithHybridSecurity(host, port, dcp);
                } else {
                    JulLog.warn("TLS握手瞬态失败，使用全新连接重试SSL...");
                    retryWithSslSecurity(host, port, dcp);
                }
                return;
            }
            JulLog.error("RDP异常: " + e.getMessage(), e);
            notifyDisconnected("连接异常: " + e.getMessage(), e);
        } catch (java.net.UnknownHostException e) {
            JulLog.error("无法解析主机: " + host);
            notifyDisconnected("无法解析主机: " + host, e);
        } catch (java.net.ConnectException e) {
            JulLog.error("连接被拒绝: " + e.getMessage());
            notifyDisconnected("连接被拒绝: " + host + ":" + port + " - " + e.getMessage(), e);
        } catch (java.net.SocketException e) {
            if (connected) {
                JulLog.error("连接中断: " + e.getMessage());
                notifyDisconnected("连接中断: " + e.getMessage(), e);
            }
        } catch (java.io.IOException e) {
            String msg = e.getMessage();
            // SSL_NOT_ALLOWED_BY_SERVER错误：服务器不支持SSL，回退到Standard RDP Security
            if (useSsl && msg != null && msg.contains("SSL_NOT_ALLOWED_BY_SERVER")) {
                JulLog.warn("服务器不支持SSL，回退到Standard RDP Security重连...");
                retryWithStandardSecurity(host, port, dcp);
                return;
            }
            if (useSsl && msg != null && msg.contains("HYBRID_REQUIRED_BY_SERVER")) {
                JulLog.warn("服务器强制NLA，使用HYBRID（CredSSP）重连...");
                retryWithHybridSecurity(host, port, dcp);
                return;
            }
            // SSL_REQUIRED_BY_SERVER错误：服务器要求SSL/TLS，回退到SSL/TLS加密重连
            if (!useSsl && msg != null && msg.contains("SSL_REQUIRED_BY_SERVER")) {
                JulLog.warn("服务器要求Enhanced RDP Security（TLS），回退到SSL/TLS加密重连...");
                retryWithSslSecurity(host, port, dcp);
                return;
            }
            String detail = describeException(e);
            JulLog.error("IO错误: " + detail, e);
            notifyDisconnected("IO错误: " + detail, e);
        } catch (Exception e) {
            JulLog.error("RDP连接错误: " + e.getMessage(), e);
            notifyDisconnected("连接错误: " + e.getMessage(), e);
        } finally {
            currentIo = null;
            connected = false;
        }
        //        }, "RDP-" + host);
        //        rdpThread.setDaemon(true);
        //        rdpThread.start();

        if (RdpPatch.isDiagnosticsEnabled()) {
            // 诊断：定期报告RDP状态（持续30秒，每5秒一次）
            java.util.Timer diagTimer = new java.util.Timer("RDP-Diag", true);
            final int[] count = {0};
            diagTimer.scheduleAtFixedRate(new java.util.TimerTask() {
                @Override
                public void run() {
                    count[0]++;
                    if (count[0] > 6 || !connected) {
                        cancel();
                        return;
                    }
                    if (rdpLayer instanceof RdpPatch patch) {
                        JulLog.info(String.format(Locale.ROOT, "[DIAG #%d] totalPDUs=%d, bitmapUpdates=%d, rdp5Packets=%d, sent=%d, recv=%d, connected=%b, active=%b, rdp5=%b, licenceIssued=%b, securityType=%s",
                                count[0], patch.getTotalPduCount(), patch.getBitmapUpdateCount(), patch.getRdp5PacketCount(),
                                com.tangluobo.rdp4j.RdpTlsFix.RdpTransport.getSendPktCount(), com.tangluobo.rdp4j.RdpTlsFix.RdpTransport.getRecvPktCount(),
                                rdpLayer.isConnected(), state.isActive(), state.isRDP5(), state.isLicenceIssued(),
                                state.getSecurityType()));
                    }
                }
            }, 5000, 5000);
        }
    }

    /**
     * 注册剪贴板同步虚拟通道（启用时）。
     * 注意：回退重连路径会重建VChannels/Canvas，必须重新注册，否则回退后剪贴板同步失效。
     *
     * @param state 状态
     * @param canvas 参数
     * @param channels 参数
     */
    private void registerClipboardChannel(com.tangluobo.rdp4j.State state, RdesktopCanvas canvas, VChannels channels) {
        if (!mapClipboard || !state.isRDP5()) {
            return;
        }
        try {
            // FixedClipChannel：修复库内clipboard未初始化（远程粘贴不可用）及
            // UnicodeHandler编码bug（中文乱码）、远程→本地格式选择问题
            FixedClipChannel clipChannel = new FixedClipChannel();
            channels.register(clipChannel);
            clipboardChannel = clipChannel;
            startClipboardPolling();
            // Focus-driven clipboard re-announcement is wired through
            // RdpFrontend.setFocusGainedListener -> synchronizeClipboard().
            JulLog.info("剪贴板同步通道已注册");
        } catch (com.tangluobo.rdp4j.RdesktopException e) {
            JulLog.error("注册剪贴板通道失败: " + e.getMessage());
        }
    }

    /**
     * 注册RDPDR声明通道。Windows以该通道的存在作为启动RDPSND的前提。
     *
     * @param channels 参数
     */
    private void registerRdpdrChannel(VChannels channels) {
        if (!soundEnabled) {
            JulLog.info("远程音频未启用，跳过设备重定向声明通道(rdpdr)");
            return;
        }
        try {
            channels.register(new com.tangluobo.rdp4j.RdpdrChannel());
            JulLog.info("设备重定向声明通道(rdpdr)已注册");
        } catch (com.tangluobo.rdp4j.RdesktopException e) {
            JulLog.error("注册rdpdr通道失败: " + e.getMessage());
        }
    }

    /**
     * 注册音频重定向虚拟通道（rdpsnd，MS-RDPEA）。
     * javardp库本身无rdpsnd实现，由{@link com.tangluobo.rdp4j.RdpsndChannel}完整实现
     * 格式协商、训练应答、两段式音频接收与WAVECONFIRM流控。
     * 注意：回退重连路径会重建VChannels，必须重新注册。
     *
     * @param channels 参数
     */
    private void registerSoundChannel(VChannels channels) {
        shutdownSoundChannel(); // 重连路径：先释放旧通道的播放线程
        if (!soundEnabled) {
            JulLog.info("远程音频通道(rdpsnd)未启用");
            return;
        }
        try {
            rdpsndChannel = new com.tangluobo.rdp4j.RdpsndChannel();
            channels.register(rdpsndChannel);
            JulLog.info("音频重定向通道(rdpsnd)已注册");
        } catch (com.tangluobo.rdp4j.RdesktopException e) {
            JulLog.error("注册音频通道失败: " + e.getMessage());
        }
    }

    /**
     * Registers MS-RDPEDYC for the graphics pipeline and high-resolution cursors.
     *
     * @param channels 参数
     * @param attemptId 尝试标识
     */
    private void registerGraphicsChannel(VChannels channels, long attemptId) {
        try {
            channels.register(new com.tangluobo.rdp4j.DrdynvcChannel(() -> notifyFirstFrame(attemptId)));
            JulLog.info("动态图形通道(drdynvc/rdpgfx)已注册");
        } catch (com.tangluobo.rdp4j.RdesktopException e) {
            JulLog.error("注册动态图形通道失败: " + e.getMessage());
        }
    }

    /**
     * 停止音频通道播放并释放资源（断开/重连时调用）
     */
    private void shutdownSoundChannel() {
        RdpsndChannel ch = rdpsndChannel;
        rdpsndChannel = null;
        if (ch != null) {
            ch.shutdown();
        }
    }

    /**
     * 通知Disconnected
     *
     * @param reason 参数
     * @param ex 异常
     */
    private void notifyDisconnected(String reason, Exception ex) {
        connected = false;
        clearClipboardChannel();
        shutdownSoundChannel();
        frontend.disposeCanvas(canvas);
        if (disconnectNotified.compareAndSet(false, true) && onDisconnected != null) {
            onDisconnected.accept(reason, ex);
        }
    }

    /**
     * 获取begin尝试
     *
     * @return 处理结果
     */
    private long beginAttempt() {
        connected = false;
        clearClipboardChannel();
        shutdownSoundChannel();
        long attemptId = attemptSequence.incrementAndGet();
        currentAttemptId = attemptId;
        return attemptId;
    }

    /**
     * 执行retire当前尝试处理
     */
    private void retireCurrentAttempt() {
        connected = false;
        clearClipboardChannel();
        currentAttemptId = attemptSequence.incrementAndGet();
    }

    /**
     * 清空Clipboard通道
     */
    private void clearClipboardChannel() {
        stopClipboardPolling();
        FixedClipChannel current = clipboardChannel;
        clipboardChannel = null;
        if (current != null) {
            current.close();
        }
    }

    /**
     * 启动ClipboardPolling
     */
    private synchronized void startClipboardPolling() {
        if (!mapClipboard || clipboardPollFuture != null && !clipboardPollFuture.isDone()) {
            return;
        }
        ScheduledExecutorService executor = clipboardPollExecutor;
        if (executor == null || executor.isShutdown()) {
            executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "rdp-clipboard-poll");
                thread.setDaemon(true);
                return thread;
            });
            clipboardPollExecutor = executor;
        }
        clipboardPollFuture = executor.scheduleWithFixedDelay(this::pollLocalClipboard,
                500, 500, TimeUnit.MILLISECONDS);
    }

    /**
     * 停止ClipboardPolling
     */
    private synchronized void stopClipboardPolling() {
        ScheduledFuture<?> current = clipboardPollFuture;
        clipboardPollFuture = null;
        if (current != null) {
            current.cancel(false);
        }
    }

    /**
     * 轮询LocalClipboard
     */
    private void pollLocalClipboard() {
        FixedClipChannel current = clipboardChannel;
        if (connected && mapClipboard && current != null) {
            try {
                current.synchronizeLocalClipboardIfChanged();
            } catch (RuntimeException ex) {
                JulLog.debug("轮询本地剪贴板失败: " + ex.getMessage());
            }
        }
    }

    /**
     * 断开RDP连接
     */
    public void disconnect() {
        connectCancelled = true;
        shutdownSoundChannel();
        disconnectNotified.set(true);
        retireCurrentAttempt();
        connected = false;
        // Closing the pending IO also interrupts a connect or TLS handshake
        // that is still blocked before the transport is attached to Rdp.
        com.tangluobo.rdp4j.io.IO io = currentIo;
        if (io != null) {
            try {
                io.closeIO();
            } catch (Exception e) {
                JulLog.debug("关闭待建立连接失败: " + e.getMessage());
            }
        }
        try {
            if (rdpLayer != null && rdpLayer.isConnected()) {
                rdpLayer.disconnect();
                JulLog.info("RDP已断开");
            }
        } catch (Exception e) {
            JulLog.error("断开RDP连接时出错: " + e.getMessage());
        }
        currentIo = null;
    }

    /**
     * Connects one transport attempt and tracks the pending IO so disconnect()
     * can cancel a blocking TCP connect / TLS handshake.
     *
     * @param io 参数
     * @param dcp 参数
     */
    private void connectLayer(com.tangluobo.rdp4j.io.IO io, CredentialProvider dcp) throws Exception {
        if (connectCancelled) {
            throw new com.tangluobo.rdp4j.RdesktopDisconnectException(
                    com.tangluobo.rdp4j.RdesktopDisconnectException.exDiscReasonNoInfo,
                    new java.io.IOException("RDP connection cancelled"));
        }
        currentIo = io;
        try {
            rdpLayer.connect(io, dcp, options.getCommand(), options.getDirectory());
            if (connectCancelled) {
                throw new com.tangluobo.rdp4j.RdesktopDisconnectException(
                        com.tangluobo.rdp4j.RdesktopDisconnectException.exDiscReasonNoInfo,
                        new java.io.IOException("RDP connection cancelled"));
            }
        } finally {
            if (currentIo == io) {
                currentIo = null;
            }
        }
    }

    /**
     * 判断是否为TlsNegotiationFailure
     *
     * @param error 异常
     * @return 是否满足条件
     */
    private boolean isTlsNegotiationFailure(Throwable error) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < 12; depth++) {
            String message = current.getMessage();
            if (message != null && message.contains("SSL negotiation failed")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    /**
     * 休眠BeforeTls重试
     *
     * @param host 主机
     * @param retry 重试
     * @throws InterruptedException 异常
     */
    private void sleepBeforeTlsRetry(String host, int retry) throws InterruptedException {
        long delay = TLS_RETRY_DELAY_MILLIS * retry;
        JulLog.warn("TLS握手失败，准备第" + retry + "次重试: " + host
                + "，等待" + delay + "ms后使用全新连接");
        if (delay > 0) {
            Thread.sleep(delay);
        }
    }

    /**
     * SSL协商失败后，回退到Standard RDP Security（无TLS）重试连接。
     * 重新创建所有RDP层对象，仅使用STANDARD安全类型。
     *
     * @param host 主机
     * @param port 端口
     * @param dcp 参数
     */
    private void retryWithStandardSecurity(String host, int port, CredentialProvider dcp) {
        try {
            // 断开之前的连接
            if (rdpLayer != null && rdpLayer.isConnected()) {
                try {
                    rdpLayer.disconnect();
                } catch (Exception ignored) {
                }
            }

            // 重新配置：仅STANDARD安全类型
            options.getSecurityTypes().clear();
            options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.SSL);
            // 注意：STANDARD放在最后，这样State构造函数会选择STANDARD
            options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.STANDARD);

            // 重新创建状态
            RdpState rdpState = new RdpState(options);
            rdpState.lockRdp5();
            state = rdpState;

            // 重新创建画布
            long attemptId = beginAttempt();
            EmbeddedContext context = new EmbeddedContext(attemptId, state);
            canvas = createFrontendCanvas(context, state);
            context.bindCanvas(canvas);
            state.setCanvas(canvas);
            configureDisplayFrameCallback(canvas, attemptId);

            // 重新创建RDP层（FixedVChannels修复库分片重组NPE）
            VChannels channels = new com.tangluobo.rdp4j.FixedVChannels(state);
            registerRdpdrChannel(channels);
            // 回退重连后重新注册剪贴板通道（重建VChannels/Canvas后原注册已丢失）
            registerClipboardChannel(state, canvas, channels);
            registerSoundChannel(channels);
            registerGraphicsChannel(channels, attemptId);
            rdpLayer = new RdpPatch(context, state, channels);
            configureFrameCallback((RdpPatch) rdpLayer, attemptId);

            // 注入RdpTransport（仅当服务器支持SSL时才需要）
            com.tangluobo.rdp4j.RdpTlsFix.injectRdpTransport(rdpLayer, host);

            RdpIsoFix.injectRdpIso(rdpLayer);


            JulLog.info("回退重连: " + host + ":" + port + " securityType=STANDARD");
            connectLayer(new DefaultIO(InetAddress.getByName(host), port), dcp);
            JulLog.info("Standard RDP Security连接成功，进入主循环");
            rdpLayer.mainLoop();
            JulLog.info("RDP主循环正常退出");
            notifyDisconnected("服务器已关闭连接", null);
        } catch (com.tangluobo.rdp4j.RdesktopDisconnectException e) {
            JulLog.info("RDP连接断开: " + e.getMessage());
            notifyDisconnected(describeDisconnect(e), e);
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null && message.contains("HYBRID_REQUIRED_BY_SERVER")) {
                JulLog.warn("STANDARD被服务端拒绝（服务端强制NLA），重新使用HYBRID连接...");
                retryWithHybridSecurity(host, port, dcp);
                return;
            }
            JulLog.error("Standard RDP Security重连也失败: " + e.getMessage(), e);
            notifyDisconnected("连接失败（SSL和Standard均不可用）: " + e.getMessage(), e);
        } finally {
            connected = false;
        }
    }

    /**
     * 服务器要求SSL/TLS（SSL_REQUIRED_BY_SERVER）时，回退到SSL/TLS加密重试连接。
     * 重新创建所有RDP层对象，使用SSL作为优先安全类型。
     *
     * @param host 主机
     * @param port 端口
     * @param dcp 参数
     */
    private void retryWithSslSecurity(String host, int port, CredentialProvider dcp) {
        retryWithSslSecurity(host, port, dcp, 0);
    }

    /**
     * 执行重试SslSecurity处理
     *
     * @param host 主机
     * @param port 端口
     * @param dcp 参数
     * @param tlsRetry tls重试
     */
    private void retryWithSslSecurity(String host, int port, CredentialProvider dcp, int tlsRetry) {
        try {
            // 断开之前的连接
            if (rdpLayer != null && rdpLayer.isConnected()) {
                try {
                    rdpLayer.disconnect();
                } catch (Exception ignored) {
                }
            }

            // 重新配置：STANDARD在前，SSL在末尾（State构造函数取最后一个元素作为初始securityType）
            options.getSecurityTypes().clear();
            options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.STANDARD);
            options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.SSL);

            // 重新创建状态
            RdpState rdpState = new RdpState(options);
            rdpState.lockRdp5();
            state = rdpState;

            // 重新创建画布
            long attemptId = beginAttempt();
            EmbeddedContext context = new EmbeddedContext(attemptId, state);
            canvas = createFrontendCanvas(context, state);
            context.bindCanvas(canvas);
            state.setCanvas(canvas);
            configureDisplayFrameCallback(canvas, attemptId);

            // 重新创建RDP层（FixedVChannels修复库分片重组NPE）
            VChannels channels = new com.tangluobo.rdp4j.FixedVChannels(state);
            registerRdpdrChannel(channels);
            // 回退重连后重新注册剪贴板通道（重建VChannels/Canvas后原注册已丢失）
            registerClipboardChannel(state, canvas, channels);
            registerSoundChannel(channels);
            registerGraphicsChannel(channels, attemptId);
            rdpLayer = new RdpPatch(context, state, channels);
            configureFrameCallback((RdpPatch) rdpLayer, attemptId);

            // 注入RdpTransport（强制TLS 1.2 + SNI，修复SSLSocket默认TLS 1.3被服务器Reset的问题）
            com.tangluobo.rdp4j.RdpTlsFix.injectRdpTransport(rdpLayer, host);

            RdpIsoFix.injectRdpIso(rdpLayer);


            JulLog.info("回退重连: " + host + ":" + port + " securityType=SSL");
            connectLayer(new DefaultIO(InetAddress.getByName(host), port), dcp);

            JulLog.info("SSL/TLS连接成功，进入主循环");
            rdpLayer.mainLoop();
            JulLog.info("RDP主循环正常退出");
            notifyDisconnected("服务器已关闭连接", null);
        } catch (com.tangluobo.rdp4j.RdesktopDisconnectException e) {
            JulLog.info("RDP连接断开: " + e.getMessage());
            notifyDisconnected(describeDisconnect(e), e);
        } catch (Exception e) {
            // SSL/TLS握手失败时，尝试使用HYBRID（CredSSP/NLA）重连
            // 很多Windows服务器要求NLA（网络级别认证），不支持纯TLS连接
            if (isTlsNegotiationFailure(e) && !connectCancelled && tlsRetry < TLS_RETRY_LIMIT) {
                try {
                    sleepBeforeTlsRetry(host, tlsRetry + 1);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    notifyDisconnected("连接已取消", interrupted);
                    return;
                }
                retryWithSslSecurity(host, port, dcp, tlsRetry + 1);
                return;
            }
            if (isTlsNegotiationFailure(e)) {
                JulLog.warn("SSL/TLS握手失败，尝试使用HYBRID（CredSSP/NLA）重连...");
                retryWithHybridSecurity(host, port, dcp);
                return;
            }
            JulLog.error("SSL/TLS重连也失败: " + e.getMessage(), e);
            notifyDisconnected("连接失败（Standard和SSL均不可用）: " + e.getMessage(), e);
        } finally {
            connected = false;
        }
    }

    /**
     * 使用HYBRID（CredSSP/NLA）安全类型重试连接。
     * 当SSL/TLS握手失败时，服务器可能要求NLA（网络级别认证）而非纯TLS。
     * HYBRID在TLS握手后进行CredSSP（NTLM/Kerberos）认证。
     *
     * @param host 主机
     * @param port 端口
     * @param dcp 参数
     */
    private void retryWithHybridSecurity(String host, int port, CredentialProvider dcp) {
        retryWithHybridSecurity(host, port, dcp, null);
    }

    /**
     * Runs the HYBRID main loop and follows Server Redirection PDUs. When
     * {@code initialRedirection} is non-null, the first HYBRID connection was
     * already established by the normal connection path and only its handover
     * packet remains to be processed.
     *
     * @param host 主机
     * @param port 端口
     * @param dcp 参数
     * @param initialRedirection initialRedirection
     */
    private void retryWithHybridSecurity(String host, int port, CredentialProvider dcp,
                                         com.tangluobo.rdp4j.RdpRedirectionException initialRedirection) {
        if (connectCancelled) {
            return;
        }
        Exception rawNtlmFailure = null;
        int redirectCount = 0;
        String currentHost = host;
        int currentPort = port;
        CredentialProvider currentCredentials = dcp;
        try {
            com.tangluobo.rdp4j.RdpRedirectionException pendingRedirection = initialRedirection;
            if (pendingRedirection == null) {
                rawNtlmFailure = connectHybridWithTokenFallback(
                        currentHost, currentPort, currentCredentials);
            }

            while (true) {
                if (pendingRedirection == null) {
                    try {
                        JulLog.info("HYBRID (CredSSP/NLA) 连接成功，进入主循环");
                        rdpLayer.mainLoop();
                        JulLog.info("RDP主循环正常退出");
                        notifyDisconnected("服务器已关闭连接", null);
                        return;
                    } catch (com.tangluobo.rdp4j.RdpRedirectionException redirectException) {
                        pendingRedirection = redirectException;
                    }
                }

                RdpRedirectionException redirectException = pendingRedirection;
                pendingRedirection = null;
                // The redirect PDU terminates this transport. Invalidate its
                // callbacks immediately, before parsing credentials or opening
                // the replacement connection, so queued AWT input cannot report
                // the old TLS stream as a new disconnect.
                retireCurrentAttempt();
                com.tangluobo.rdp4j.RdpRedirectionInfo redirect = redirectException.getRedirection();
                if (++redirectCount > 6) {
                    throw new com.tangluobo.rdp4j.RdesktopException("服务端重定向次数过多（超过6次）");
                }

                if (redirect.isPasswordPkEncrypted()) {
                    if (!redirect.hasFlag(com.tangluobo.rdp4j.RdpRedirectionInfo.LB_USERNAME)
                            || !redirect.hasFlag(com.tangluobo.rdp4j.RdpRedirectionInfo.LB_PASSWORD)
                            || !redirect.hasFlag(com.tangluobo.rdp4j.RdpRedirectionInfo.LB_REDIRECTION_GUID)) {
                        throw new com.tangluobo.rdp4j.RdesktopException(
                                "RDSTLS重定向缺少一次性用户名、加密密码或Redirection GUID");
                    }

                    // Keep the encrypted password opaque. The source GNOME
                    // service produced it for the destination certificate;
                    // RDSTLS replays it together with the redirection GUID.
                    com.tangluobo.rdp4j.RdstlsCredentials rdstlsCredentials = new com.tangluobo.rdp4j.RdstlsCredentials(
                            redirect.getDomain(), redirect.getUsername(),
                            redirect.getRedirectionGuid(), redirect.getPassword());
                    currentHost = redirect.selectTargetHost(currentHost);
                    options.setRoutingToken(redirect.getLoadBalanceInfo());
                    JulLog.info("跟随RDSTLS服务端重定向: target=" + currentHost + ":" + currentPort
                            + ", routingToken="
                            + (redirect.getLoadBalanceInfo() == null
                            ? 0 : redirect.getLoadBalanceInfo().length)
                            + " bytes, hop=" + redirectCount);
                    connectRdstlsAttempt(currentHost, currentPort, rdstlsCredentials);
                    continue;
                } else {
                    if (!redirect.hasFlag(com.tangluobo.rdp4j.RdpRedirectionInfo.LB_USERNAME)
                            || !redirect.hasFlag(RdpRedirectionInfo.LB_PASSWORD)) {
                        throw new RdesktopException("Server Redirection缺少一次性用户名或密码");
                    }

                    char[] redirectPassword = redirect.getClearTextPassword();
                    com.tangluobo.rdp4j.DefaultCredentialsProvider redirectedCredentials =
                            new com.tangluobo.rdp4j.DefaultCredentialsProvider(
                                    redirect.getDomain(), redirect.getUsername(), redirectPassword);
                    currentHost = redirect.selectTargetHost(currentHost);
                    currentCredentials = redirectedCredentials;
                    options.setRoutingToken(redirect.getLoadBalanceInfo());
                    JulLog.info("跟随RDP服务端重定向: target=" + currentHost + ":" + currentPort
                            + ", routingToken="
                            + (redirect.getLoadBalanceInfo() == null
                            ? 0 : redirect.getLoadBalanceInfo().length)
                            + " bytes, hop=" + redirectCount);
                }

                rawNtlmFailure = connectHybridWithTokenFallback(
                        currentHost, currentPort, currentCredentials);
            }
        } catch (com.tangluobo.rdp4j.RdesktopDisconnectException e) {
            JulLog.info("RDP连接断开: " + e.getMessage());
            notifyDisconnected(describeDisconnect(e), e);
        } catch (Exception e) {
            JulLog.error("RDP安全会话重定向/重连失败: " + e.getMessage(), e);
            String detail;
            if (options.getRdstlsCredentials() != null) {
                // Do not mislabel a second-hop RDSTLS protocol failure as an
                // NTLM/SPNEGO authentication failure from the first hop.
                detail = "RDSTLS=" + describeException(e);
            } else if (rawNtlmFailure == null) {
                detail = describeHybridFailure(e, dcp);
            } else {
                detail = "首选NTLM封装=" + describeHybridFailure(rawNtlmFailure, dcp)
                        + "；回退NTLM封装=" + describeHybridFailure(e, dcp);
            }
            notifyDisconnected("连接失败（Standard、SSL、HYBRID和RDSTLS均不可用）: " + detail,e);
        } finally {
            // Redirection credentials and routing data are one-shot. Do not let them
            // leak into the next user-initiated connection on this RdpClient.
            options.setRoutingToken(null);
            options.setRdstlsCredentials(null);
            connected = false;
        }
    }

    /**
     * Connect once with the configured NTLM token format, falling back to the
     * other wrapper only for an actual token-format failure.
     *
     * @param host 主机
     * @param port 端口
     * @param credentials 参数
     */
    private Exception connectHybridWithTokenFallback(String host, int port,
                                                     CredentialProvider credentials)
            throws Exception {
        com.tangluobo.rdp4j.CredSspTokenMode primaryMode = Boolean.getBoolean("tomata.rdp.preferSpnego")
                ? com.tangluobo.rdp4j.CredSspTokenMode.SPNEGO_NTLM
                : com.tangluobo.rdp4j.CredSspTokenMode.RAW_NTLM;
        com.tangluobo.rdp4j.CredSspTokenMode fallbackMode = primaryMode == com.tangluobo.rdp4j.CredSspTokenMode.RAW_NTLM
                ? com.tangluobo.rdp4j.CredSspTokenMode.SPNEGO_NTLM
                : com.tangluobo.rdp4j.CredSspTokenMode.RAW_NTLM;
        try {
            connectHybridAttempt(host, port, credentials, primaryMode);
            return null;
        } catch (Exception primaryFailure) {
            if (!isCredSspTokenFormatFailure(primaryFailure)) {
                throw primaryFailure;
            }
            JulLog.error(
                    "HYBRID " + primaryMode + "被服务器拒绝，使用全新连接回退到"
                            + fallbackMode + ": " + primaryFailure.getMessage());
            try {
                connectHybridAttempt(host, port, credentials, fallbackMode);
                return primaryFailure;
            } catch (Exception fallbackFailure) {
                fallbackFailure.addSuppressed(primaryFailure);
                throw fallbackFailure;
            }
        }
    }

    /**
     * 创建一套全新的HYBRID协议对象并执行一次连接。NTLM的RC4状态和消息序号
     * 不能跨尝试复用，所以令牌格式回退必须走这里重新初始化整条连接。
     *
     * @param host 主机
     * @param port 端口
     * @param dcp 参数
     * @param tokenMode 令牌模式
     */
    private void connectHybridAttempt(String host, int port, CredentialProvider dcp,
                                      CredSspTokenMode tokenMode) throws Exception {
        for (int retry = 0; retry <= TLS_RETRY_LIMIT; retry++) {
            if (connectCancelled) {
                throw new com.tangluobo.rdp4j.RdesktopDisconnectException(
                        com.tangluobo.rdp4j.RdesktopDisconnectException.exDiscReasonNoInfo,
                        new java.io.IOException("RDP connection cancelled"));
            }
            if (retry > 0) {
                try {
                    sleepBeforeTlsRetry(host, retry);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new com.tangluobo.rdp4j.RdesktopDisconnectException(
                            com.tangluobo.rdp4j.RdesktopDisconnectException.exDiscReasonNoInfo,
                            interrupted);
                }
            }
            try {
                connectHybridAttemptOnce(host, port, dcp, tokenMode);
                return;
            } catch (Exception e) {
                if (connectCancelled || !isTlsNegotiationFailure(e) || retry >= TLS_RETRY_LIMIT) {
                    throw e;
                }
                JulLog.warn("HYBRID TLS握手瞬态失败（第" + (retry + 1) + "次），"
                        + "丢弃当前连接后重建: " + describeException(e));
            }
        }
    }

    /**
     * 连接Hybrid尝试Once
     *
     * @param host 主机
     * @param port 端口
     * @param dcp 参数
     * @param tokenMode 令牌模式
     * @throws Exception 异常
     */
    private void connectHybridAttemptOnce(String host, int port, CredentialProvider dcp,
                                          CredSspTokenMode tokenMode) throws Exception {
        if (rdpLayer != null) {
            try {
                rdpLayer.disconnect();
            } catch (Exception ignored) {
            }
        }

        options.setCredSspTokenMode(tokenMode);
        options.setRdstlsCredentials(null);
        options.getSecurityTypes().clear();
        options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.STANDARD);
        options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.HYBRID);

        RdpState rdpState = new RdpState(options);
        rdpState.lockRdp5();
        state = rdpState;

        long attemptId = beginAttempt();
        EmbeddedContext context = new EmbeddedContext(attemptId, state);
        canvas = createFrontendCanvas(context, state);
        context.bindCanvas(canvas);
        state.setCanvas(canvas);
        configureDisplayFrameCallback(canvas, attemptId);

        VChannels channels = new com.tangluobo.rdp4j.FixedVChannels(state);
        registerRdpdrChannel(channels);
        registerClipboardChannel(state, canvas, channels);
        registerSoundChannel(channels);
        registerGraphicsChannel(channels, attemptId);
        rdpLayer = new RdpPatch(context, state, channels);
        configureFrameCallback((RdpPatch) rdpLayer, attemptId);

        com.tangluobo.rdp4j.RdpTlsFix.injectRdpTransport(rdpLayer, host);
        RdpIsoFix.injectRdpIso(rdpLayer);

        JulLog.info("回退重连: " + host + ":" + port
                + " securityType=HYBRID (CredSSP/NLA), tokenFormat=" + tokenMode);
        connectLayer(new DefaultIO(InetAddress.getByName(host), port), dcp);
    }

    /**
     * Creates a fresh redirected connection and performs native RDSTLS v1.
     *
     * @param host 主机
     * @param port 端口
     * @param credentials 参数
     */
    private void connectRdstlsAttempt(String host, int port,
                                      RdstlsCredentials credentials) throws Exception {
        if (rdpLayer != null) {
            try {
                rdpLayer.disconnect();
            } catch (Exception ignored) {
            }
        }

        options.setRdstlsCredentials(credentials);
        options.getSecurityTypes().clear();
        options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.STANDARD);
        // Match the RDSTLS negotiation defined by MS-RDPBCGR/FreeRDP: offer
        // PROTOCOL_SSL as the compatible fallback and prefer PROTOCOL_RDSTLS.
        // The redirected opaque password is still sent in TS_INFO_PACKET when
        // the destination selects SSL.
        options.getSecurityTypes().add(com.tangluobo.rdp4j.SecurityType.SSL);
        options.getSecurityTypes().add(SecurityType.RDSTLS);

        RdpState rdpState = new RdpState(options);
        rdpState.lockRdp5();
        state = rdpState;

        long attemptId = beginAttempt();
        EmbeddedContext context = new EmbeddedContext(attemptId, state);
        canvas = createFrontendCanvas(context, state);
        context.bindCanvas(canvas);
        state.setCanvas(canvas);
        configureDisplayFrameCallback(canvas, attemptId);

        VChannels channels = new FixedVChannels(state);
        registerRdpdrChannel(channels);
        registerClipboardChannel(state, canvas, channels);
        registerSoundChannel(channels);
        registerGraphicsChannel(channels, attemptId);
        rdpLayer = new RdpPatch(context, state, channels);
        configureFrameCallback((RdpPatch) rdpLayer, attemptId);

        RdpTlsFix.injectRdpTransport(rdpLayer, host);
        RdpIsoFix.injectRdpIso(rdpLayer);

        com.tangluobo.rdp4j.DefaultCredentialsProvider redirectedIdentity = new DefaultCredentialsProvider(
                credentials.getDomain(), credentials.getUsername(), new char[0]);
        JulLog.info("重定向连接: " + host + ":" + port
                + " securityType=RDSTLS, account="
                + (credentials.getDomain().isBlank()
                ? credentials.getUsername()
                : credentials.getDomain() + "\\" + credentials.getUsername()));
        connectLayer(new DefaultIO(InetAddress.getByName(host), port), redirectedIdentity);
    }

    /**
     * 只对令牌格式/封装不兼容进行第二次认证，避免密码错误时重复尝试。
     *
     * @param error 错误
     */
    private boolean isCredSspTokenFormatFailure(Throwable error) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < 12; depth++) {
            if (current instanceof HResultException hresult
                    && hresult.getFacility() == 9 && hresult.getCode() == 0x0308) {
                return true; // SEC_E_INVALID_TOKEN
            }
            String message = current.getMessage();
            if (message != null) {
                String normalized = message.toLowerCase(java.util.Locale.ROOT);
                if (normalized.contains("internal_error")
                        || normalized.contains("internal error")
                        || normalized.contains("invalid token")
                        || normalized.contains("unsupported spnego token")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }

    /**
     * 将CredSSP服务端错误翻译为可操作的信息。WinPR/FreeRDP在NTLM服务端
     * 校验失败时可能把线程中遗留的ERROR_MORE_DATA (234)放入TSRequest，
     * 它不是SPNEGO继续交换指令，不能据此重复认证。
     *
     * @param error 错误
     * @param credentials 参数
     */
    private String describeHybridFailure(Throwable error, CredentialProvider credentials) {
        HResultException hresult = findCause(error, HResultException.class);
        if (hresult != null && hresult.getFacility() == 7 && hresult.getCode() == 0x00ea) {
            String domain = "";
            String username = "";
            try {
                java.util.List<String> identity = credentials.getCredentials("nla-diagnostic", 0,
                        CredentialProvider.CredentialType.DOMAIN,
                        CredentialProvider.CredentialType.USERNAME);
                if (identity != null) {
                    domain = identity.size() > 0 && identity.get(0) != null ? identity.get(0) : "";
                    username = identity.size() > 1 && identity.get(1) != null ? identity.get(1) : "";
                }
            } catch (RuntimeException ignored) {
                // 诊断文本不能覆盖原始连接异常。
            }
            String account = domain.isBlank() ? username : domain + "\\" + username;
            if (account.isBlank()) {
                account = "(空)";
            }
            return "NLA身份验证被服务端拒绝（Win32 234，当前用户=" + account
                    + "）。GNOME/FreeRDP通常在RDP凭据未配置、凭据库不可用，"
                    + "或用户名/密码与‘远程登录’凭据不一致时返回此码；"
                    + "它不会自动使用Linux系统登录密码。原始错误: " + hresult.getMessage();
        }
        return describeException(error);
    }

    /**
     * 查找Cause
     *
     * @param <T> 泛型类型
     * @param error 异常
     * @param type 类型
     * @return 处理结果
     */
    private <T extends Throwable> T findCause(Throwable error, Class<T> type) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < 12; depth++) {
            if (type.isInstance(current)) {
                return type.cast(current);
            }
            current = current.getCause();
        }
        return null;
    }

    /**
     * 将无原因码的断开补充为服务端关闭，并保留底层网络异常。
     *
     * @param error 错误
     */
    private String describeDisconnect(com.tangluobo.rdp4j.RdesktopDisconnectException error) {
        if (error.getReason() == com.tangluobo.rdp4j.RdesktopDisconnectException.exDiscReasonAPIInitiatedDisconnect) {
            return "服务端在NLA认证和RDP激活完成后主动终止桌面会话（错误码0x0001）；"
                    + "本次RDP凭据已通过验证，与SSH账号/密码无关。若服务端为GNOME Remote Desktop，"
                    + "这通常是本地图形会话已锁屏或已有会话，服务端返回 Session creation inhibited。"
                    + "请在服务端解锁图形会话后重试（例如 loginctl unlock-session <会话ID>），并查看"
                    + "gnome-remote-desktop日志确认";
        }
        if (error.getReason() == RdesktopDisconnectException.exDiscReasonNoInfo) {
            Throwable cause = error.getCause();
            if (connected) {
                return "服务端在NLA认证和RDP激活完成后关闭桌面会话；本次RDP凭据已通过验证，"
                        + "与SSH账号/密码无关。若服务端为Ubuntu 22/GNOME，请检查图形桌面是否已登录"
                        + "且未锁屏、是否已有远程会话，并查看图形桌面用户的gnome-remote-desktop日志"
                        + (cause == null ? "" : "（底层异常: " + describeException(cause) + "）");
            }
            return cause == null
                    ? "服务端关闭了RDP连接"
                    : "服务端关闭了RDP连接（" + describeException(cause) + "）";
        }
        return describeException(error);
    }

    /**
     * 返回可复制、不会退化成null的异常摘要，并保留最底层异常类型。
     *
     * @param error 错误
     */
    private String describeException(Throwable error) {
        if (error == null) {
            return "未知错误";
        }
        Throwable root = error;
        for (int depth = 0; root.getCause() != null && root.getCause() != root && depth < 12; depth++) {
            root = root.getCause();
        }
        String rootMessage = root.getMessage();
        String rootDescription = root.getClass().getSimpleName()
                + (rootMessage == null || rootMessage.isBlank() ? "" : ": " + rootMessage);
        String message = error.getMessage();
        if (error == root || message == null || message.isBlank()
                || message.equals(rootMessage)) {
            return rootDescription;
        }
        return message + "（根因: " + rootDescription + "）";
    }

    /**
     * 查询连接状态
     */
    public boolean isConnected() {
        return connected && rdpLayer != null && rdpLayer.isConnected();
    }

    /**
     * SwingNode跨窗口前主动复位远端修饰键，弥补偶发缺失的AWT失焦事件。
     */
    public void releaseRemoteModifierKeys() {
        RdesktopCanvas currentCanvas = canvas;
        if (currentCanvas != null) {
            frontend.executeOnUiThread(currentCanvas::lostFocus);
        }
    }

    /**
     * 设置断开连接回调
     *
     * @param callback 回调
     */
    public void setOnDisconnected(BiConsumer<String, Throwable> callback) {
        this.onDisconnected = callback;
    }

    /**
     * 设置连接就绪回调
     *
     * @param callback 回调
     */
    public void setOnConnected(Runnable callback) {
        this.onConnected = callback;
    }

    /**
     * Sets a callback that runs only after the first desktop bitmap is rendered.
     *
     * @param callback 回调
     */
    public void setOnFirstFrame(Runnable callback) {
        this.onFirstFrame = callback;
    }

    /**
     * 执行configure帧回调处理
     *
     * @param patch 参数
     * @param attemptId 尝试标识
     */
    private void configureFrameCallback(RdpPatch patch, long attemptId) {
        patch.setOnFirstFrame(v -> notifyFirstFrame(attemptId));
    }

    /**
     * 执行configureDisplay帧回调处理
     *
     * @param targetCanvas 目标Canvas
     * @param attemptId 尝试标识
     */
    private void configureDisplayFrameCallback(RdesktopCanvas targetCanvas, long attemptId) {
        // Drawing orders, legacy bitmap updates and RDPGFX all repaint after
        // pixels have been committed, independently of the chosen UI toolkit.
        targetCanvas.getDisplay().setFirstRemoteUpdateListener(() -> notifyFirstFrame(attemptId));
    }

    /**
     * 通知First帧
     *
     * @param attemptId 尝试标识
     */
    private void notifyFirstFrame(long attemptId) {
        if (attemptId != currentAttemptId
                || firstFrameNotifiedAttempt.getAndSet(attemptId) == attemptId
                || attemptId != currentAttemptId) {
            return;
        }
        if (this.onFirstFrame != null) {
            this.onFirstFrame.run();
        }
    }

    /**
     * Re-send the host toggle-key state after the desktop/focus is usable.
     */
    public void synchronizeKeyboardState() {
        if (!connected) {
            return;
        }
        RdesktopCanvas targetCanvas = canvas;
        if (targetCanvas == null) {
            return;
        }
        Runnable synchronize = () -> {
            if (connected && canvas == targetCanvas && targetCanvas.getInput() != null) {
                targetCanvas.getInput().synchronizeLockKeys();
            }
        };
        frontend.executeOnUiThread(synchronize);
    }

    /**
     * Re-advertises local clipboard contents after the RDP view regains focus.
     */
    public void synchronizeClipboard() {
        FixedClipChannel current = clipboardChannel;
        if (connected && mapClipboard && current != null) {
            current.synchronizeLocalClipboard();
        }
    }

    /**
     * 创建前端Canvas
     *
     * @param context 上下文
     * @param state 状态
     * @return 处理结果
     */
    private RdesktopCanvas createFrontendCanvas(IContext context, State state) {
        frontend.disposeCanvas(canvas);
        return frontend.createCanvas(context, state);
    }

    /**
     * 获取RdesktopCanvas
     */
    public RdesktopCanvas getCanvas() {
        return canvas;
    }
}

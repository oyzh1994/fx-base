/*
 * Options.java Component: ProperJavaRDP Revision: $Revision: 1.1 $ Author:
 * $Author: brett $ Date: $Date: 2011/11/28 14:13:42 $ Copyright (c) 2005
 * Propero Limited Purpose: Global storage of user-definable options
 */
package com.tangluobo.rdp4j;

import java.util.Locale;

import cn.oyzh.common.system.OSUtil;
import com.tangluobo.rdp4j.CacheBackend;
import com.tangluobo.rdp4j.CredSspTokenMode;
import com.tangluobo.rdp4j.RdstlsCredentials;
import com.tangluobo.rdp4j.SecurityType;
import com.tangluobo.rdp4j.keymapping.KeyCode_FileBased;
import com.tangluobo.rdp4j.layers.Rdp;
import com.tangluobo.rdp4j.layers.Secure;

import javax.net.ssl.X509TrustManager;
import javax.security.auth.login.Configuration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TimeZone;

public class Options {
	public final static int BUFFEREDIMAGE_BITMAP_DECOMPRESSION = 1;
	public final static int DIRECT_BITMAP_DECOMPRESSION = 0;
	public final static int INTEGER_BITMAP_DECOMPRESSION = 2;
	// public boolean paste_hack = true;
	private boolean altkeyQuiet = false;
	private boolean bitmapCaching = false;
	private int bitmapDecompressionStore = INTEGER_BITMAP_DECOMPRESSION;
	private int bpp = 16;
	private boolean builtInLicence = false;
	private boolean capsSendsUpAndDown = true;
	private String workstationName = ""; // -n hostname
	private String command = ""; // -s command
	private int connectionType = Rdp.CONNECTION_TYPE_WAN;
	private boolean consoleSession = false;
	private boolean debugHexdump = false;
	private String directory = ""; // -d directory
	private boolean fullscreen = false;
	private int height = 0; // -g widthxheight
	private boolean hideDecorations = false;
	// packets
	private boolean loadLicence = false;
	private boolean lowLatency = true; // disables bandwidth saving tcp
	private boolean mapClipboard = true;
	private boolean orders = true;
	private boolean owncolmap = false;
	private boolean packetEncryption = true;
	private boolean polygonEllipseOrders = false;
	private boolean precacheBitmaps = false;
	private boolean rdp5 = true;
	// Keep full-window dragging enabled. Advertising
	// PERF_DISABLE_FULLWINDOW_DRAG makes Windows draw only a thick black outline
	// while a remote window is moved or resized. mstsc keeps the actual window
	// visible on suitable connections, which also avoids that distracting frame.
	// Keep the remote desktop background enabled to match the Windows Remote
	// Desktop client. Advertising PERF_DISABLE_WALLPAPER makes the server paint
	// a solid desktop background even when the user has configured wallpaper.
	private int rdp5PerformanceFlags = Rdp.PERF_DISABLE_CURSOR_SHADOW | Rdp.PERF_DISABLE_CURSORSETTINGS
			| Rdp.PERF_DISABLE_MENU_ANIMATIONS | Rdp.PERF_DISABLE_THEMING;
	private boolean remapHash = true;
	private boolean saveLicence = false;
	private boolean sendmotion = true;
	private int width = 0; // -g widthxheight
	// number of bytes are used for a pixel
	private int winButtonSize = 0; /* If zero, disable single app mode */
	private String windowTitle = "SSHTools RDP"; // -T windowTitle
	private int osMinor = -1;
	private int osMajor = -1;
	private boolean desktopSave;
	private String clientDomain;
	private String clientIp = "";
	private int clientAddressFamily = -1;
	private String clientDir;
	private TimeZone timeZone = TimeZone.getDefault();
	private Configuration jaasConfiguration;
	private String cookie;
	private byte[] routingToken;
	private com.tangluobo.rdp4j.RdstlsCredentials rdstlsCredentials;
	private List<com.tangluobo.rdp4j.SecurityType> securityTypes = new ArrayList<>(Arrays.asList(com.tangluobo.rdp4j.SecurityType.supported()));
	private int lmCompatibility = 3;
	private com.tangluobo.rdp4j.CredSspTokenMode credSspTokenMode = com.tangluobo.rdp4j.CredSspTokenMode.RAW_NTLM;
	private CacheBackend persistentCacheBackend;
	private KeyCode_FileBased keymap;
	private X509TrustManager trustManager;
	private int sessionKeyEncryptionMethod = Secure.SEC_40BIT_ENCRYPTION | Secure.SEC_128BIT_ENCRYPTION | Secure.SEC_56BIT_ENCRYPTION;

	/**
	 * 构造Options实例
	 */
	public Options() {
		if (OSUtil.isWindows()) {
			setBuiltInLicence(true);
		}
		if (OSUtil.isMacOS()) {
			setCapsSendsUpAndDown(false);
		}
	}

	/**
	 * 获取TrustManager
	 *
	 * @return 获取到的TrustManager
	 */
	public X509TrustManager getTrustManager() {
		return trustManager;
	}

	/**
	 * 设置TrustManager
	 *
	 * @param trustManager trustManager
	 */
	public void setTrustManager(X509TrustManager trustManager) {
		this.trustManager = trustManager;
	}

	/**
	 * 获取Keymap
	 *
	 * @return 获取到的Keymap
	 */
	public KeyCode_FileBased getKeymap() {
		return keymap;
	}

	/**
	 * 设置Keymap
	 *
	 * @param keymap 参数
	 */
	public void setKeymap(KeyCode_FileBased keymap) {
		this.keymap = keymap;
	}

	/**
	 * 获取Persistent缓存后端
	 *
	 * @return 获取到的Persistent缓存后端
	 */
	public CacheBackend getPersistentCacheBackend() {
		return persistentCacheBackend;
	}

	/**
	 * 设置Persistent缓存后端
	 *
	 * @param persistentCacheBackend persistent缓存后端
	 */
	public void setPersistentCacheBackend(CacheBackend persistentCacheBackend) {
		this.persistentCacheBackend = persistentCacheBackend;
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
	 * 设置客户端Domain
	 *
	 * @param clientDomain 客户端Domain
	 */
	public void setClientDomain(String clientDomain) {
		this.clientDomain = clientDomain;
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
	 * Raw LoadBalanceInfo inserted into the X.224 Connection Request.
	 */
	public byte[] getRoutingToken() {
		return routingToken == null ? null : routingToken.clone();
	}

	/**
	 * 获取SecurityTypes
	 *
	 * @return 获取到的SecurityTypes
	 */
	public List<com.tangluobo.rdp4j.SecurityType> getSecurityTypes() {
		return securityTypes;
	}

	/**
	 * 设置Cookie
	 *
	 * @param cookie 参数
	 */
	public void setCookie(String cookie) {
		this.cookie = cookie;
	}

	/**
	 * 设置Routing令牌
	 *
	 * @param routingToken routing令牌
	 */
	public void setRoutingToken(byte[] routingToken) {
		this.routingToken = routingToken == null ? null : routingToken.clone();
	}

	/**
	 * One-time opaque credentials used only by a redirected RDSTLS hop.
	 */
	public com.tangluobo.rdp4j.RdstlsCredentials getRdstlsCredentials() {
		return rdstlsCredentials;
	}

	/**
	 * 设置RdstlsCredentials
	 *
	 * @param rdstlsCredentials rdstlsCredentials
	 */
	public void setRdstlsCredentials(RdstlsCredentials rdstlsCredentials) {
		this.rdstlsCredentials = rdstlsCredentials;
	}

	/**
	 * 获取Jaas配置
	 *
	 * @return 获取到的Jaas配置
	 */
	public Configuration getJaasConfiguration() {
		return jaasConfiguration;
	}

	/**
	 * 设置Jaas配置
	 *
	 * @param jaasConfiguration jaas配置
	 */
	public void setJaasConfiguration(Configuration jaasConfiguration) {
		this.jaasConfiguration = jaasConfiguration;
	}

	/**
	 * 获取时间Zone
	 *
	 * @return 获取到的时间Zone
	 */
	public TimeZone getTimeZone() {
		return timeZone;
	}

	/**
	 * 设置时间Zone
	 *
	 * @param timeZone 时间Zone
	 */
	public void setTimeZone(TimeZone timeZone) {
		this.timeZone = timeZone;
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
	 * 获取客户端IP 地址
	 *
	 * @return 获取到的客户端IP 地址
	 */
	public String getClientIp() {
		return clientIp;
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
		switch (clientAddressFamily) {
		case -1:
		case Rdp.AF_INET:
		case Rdp.AF_INET6:
			this.clientAddressFamily = clientAddressFamily;
		default:
			throw new IllegalArgumentException(
					String.format(Locale.ROOT, "Must be one of AF_INET(0x%x), AF_INET6(0x%x) or AUTO(-1)", Rdp.AF_INET, Rdp.AF_INET6));
		}
	}

	/**
	 * 设置客户端IP 地址
	 *
	 * @param clientIp 客户端IP 地址
	 */
	public void setClientIp(String clientIp) {
		this.clientIp = clientIp;
	}

	/**
	 * 获取BitmapDecompressionStore
	 *
	 * @return 获取到的BitmapDecompressionStore
	 */
	public int getBitmapDecompressionStore() {
		return bitmapDecompressionStore;
	}

	/**
	 * 获取Bpp
	 *
	 * @return 获取到的Bpp
	 */
	public int getBpp() {
		return bpp;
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
	 * 获取命令
	 *
	 * @return 获取到的命令
	 */
	public String getCommand() {
		return command;
	}

	/**
	 * 获取连接类型
	 *
	 * @return 获取到的连接类型
	 */
	public int getConnectionType() {
		return connectionType;
	}

	/**
	 * 获取目录
	 *
	 * @return 获取到的目录
	 */
	public String getDirectory() {
		return directory;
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
	 * 获取Rdp5PerformanceFlags
	 *
	 * @return 获取到的Rdp5PerformanceFlags
	 */
	public int getRdp5PerformanceFlags() {
		return rdp5PerformanceFlags;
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
	 * 获取WinButton大小
	 *
	 * @return 获取到的WinButton大小
	 */
	public int getWinButtonSize() {
		return winButtonSize;
	}

	/**
	 * 获取窗口Title
	 *
	 * @return 获取到的窗口Title
	 */
	public String getWindowTitle() {
		return windowTitle;
	}

	/**
	 * 判断是否为AltkeyQuiet
	 *
	 * @return 是否满足条件
	 */
	public boolean isAltkeyQuiet() {
		return altkeyQuiet;
	}

	/**
	 * 判断是否为BitmapCaching
	 *
	 * @return 是否满足条件
	 */
	public boolean isBitmapCaching() {
		return bitmapCaching;
	}

	/**
	 * 判断是否为BuiltInLicence
	 *
	 * @return 是否满足条件
	 */
	public boolean isBuiltInLicence() {
		return builtInLicence;
	}

	/**
	 * 判断是否为CapsSendsUpDown
	 *
	 * @return 是否满足条件
	 */
	public boolean isCapsSendsUpAndDown() {
		return capsSendsUpAndDown;
	}

	/**
	 * 判断是否为Console会话
	 *
	 * @return 是否满足条件
	 */
	public boolean isConsoleSession() {
		return consoleSession;
	}

	/**
	 * 判断是否为调试Hexdump
	 *
	 * @return 是否满足条件
	 */
	public boolean isDebugHexdump() {
		return debugHexdump;
	}

	/**
	 * 判断是否为Fullscreen
	 *
	 * @return 是否满足条件
	 */
	public boolean isFullscreen() {
		return fullscreen;
	}

	/**
	 * 判断是否为HideDecorations
	 *
	 * @return 是否满足条件
	 */
	public boolean isHideDecorations() {
		return hideDecorations;
	}

	/**
	 * 判断是否为加载Licence
	 *
	 * @return 是否满足条件
	 */
	public boolean isLoadLicence() {
		return loadLicence;
	}

	/**
	 * 判断是否为LowLatency
	 *
	 * @return 是否满足条件
	 */
	public boolean isLowLatency() {
		return lowLatency;
	}

	/**
	 * 判断是否为映射Clipboard
	 *
	 * @return 是否满足条件
	 */
	public boolean isMapClipboard() {
		return mapClipboard;
	}

	/**
	 * 判断是否为Orders
	 *
	 * @return 是否满足条件
	 */
	public boolean isOrders() {
		return orders;
	}

	/**
	 * 判断是否为Owncolmap
	 *
	 * @return 是否满足条件
	 */
	public boolean isOwncolmap() {
		return owncolmap;
	}

	/**
	 * 判断是否为数据包Encryption
	 *
	 * @return 是否满足条件
	 */
	public boolean isPacketEncryption() {
		return packetEncryption;
	}

	/**
	 * 判断是否为PolygonEllipseOrders
	 *
	 * @return 是否满足条件
	 */
	public boolean isPolygonEllipseOrders() {
		return polygonEllipseOrders;
	}

	/**
	 * 判断是否为PrecacheBitmaps
	 *
	 * @return 是否满足条件
	 */
	public boolean isPrecacheBitmaps() {
		return precacheBitmaps;
	}

	/**
	 * 判断是否为Rdp5
	 *
	 * @return 是否满足条件
	 */
	public boolean isRdp5() {
		return rdp5;
	}

	/**
	 * 判断是否为RemapHash
	 *
	 * @return 是否满足条件
	 */
	public boolean isRemapHash() {
		return remapHash;
	}

	/**
	 * 判断是否为保存Licence
	 *
	 * @return 是否满足条件
	 */
	public boolean isSaveLicence() {
		return saveLicence;
	}

	/**
	 * 判断是否为Sendmotion
	 *
	 * @return 是否满足条件
	 */
	public boolean isSendmotion() {
		return sendmotion;
	}

	/**
	 * 设置AltkeyQuiet
	 *
	 * @param altkeyQuiet altkeyQuiet
	 */
	public void setAltkeyQuiet(boolean altkeyQuiet) {
		this.altkeyQuiet = altkeyQuiet;
	}

	/**
	 * 设置BitmapCaching
	 *
	 * @param bitmapCaching bitmapCaching
	 */
	public void setBitmapCaching(boolean bitmapCaching) {
		this.bitmapCaching = bitmapCaching;
	}

	/**
	 * 设置BitmapDecompressionStore
	 *
	 * @param bitmapDecompressionStore bitmapDecompressionStore
	 */
	public void setBitmapDecompressionStore(int bitmapDecompressionStore) {
		this.bitmapDecompressionStore = bitmapDecompressionStore;
	}

	/**
	 * 设置Bpp
	 *
	 * @param bpp 参数
	 */
	public void setBpp(int bpp) {
		this.bpp = bpp;
	}

	/**
	 * 设置BuiltInLicence
	 *
	 * @param builtInLicence builtInLicence
	 */
	public void setBuiltInLicence(boolean builtInLicence) {
		this.builtInLicence = builtInLicence;
	}

	/**
	 * 设置CapsSendsUpDown
	 *
	 * @param capsSendsUpAndDown capsSendsUpDown
	 */
	public void setCapsSendsUpAndDown(boolean capsSendsUpAndDown) {
		this.capsSendsUpAndDown = capsSendsUpAndDown;
	}

	/**
	 * 设置Workstation名称
	 *
	 * @param clientName 客户端名称
	 */
	public void setWorkstationName(String clientName) {
		this.workstationName = clientName;
	}

	/**
	 * 设置命令
	 *
	 * @param command 命令
	 */
	public void setCommand(String command) {
		this.command = command;
	}

	/**
	 * 设置连接类型
	 *
	 * @param connectionType 连接类型
	 */
	public void setConnectionType(int connectionType) {
		this.connectionType = connectionType;
	}

	/**
	 * 设置Console会话
	 *
	 * @param consoleSession console会话
	 */
	public void setConsoleSession(boolean consoleSession) {
		this.consoleSession = consoleSession;
	}

	/**
	 * 设置调试Hexdump
	 *
	 * @param debugHexdump 调试Hexdump
	 */
	public void setDebugHexdump(boolean debugHexdump) {
		this.debugHexdump = debugHexdump;
	}

	/**
	 * 设置目录
	 *
	 * @param directory 目录
	 */
	public void setDirectory(String directory) {
		this.directory = directory;
	}

	/**
	 * 设置Fullscreen
	 *
	 * @param fullscreen 参数
	 */
	public void setFullscreen(boolean fullscreen) {
		this.fullscreen = fullscreen;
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
	 * 设置HideDecorations
	 *
	 * @param hideDecorations hideDecorations
	 */
	public void setHideDecorations(boolean hideDecorations) {
		this.hideDecorations = hideDecorations;
	}

	/**
	 * 设置加载Licence
	 *
	 * @param loadLicence 加载Licence
	 */
	public void setLoadLicence(boolean loadLicence) {
		this.loadLicence = loadLicence;
	}

	/**
	 * 设置LowLatency
	 *
	 * @param lowLatency lowLatency
	 */
	public void setLowLatency(boolean lowLatency) {
		this.lowLatency = lowLatency;
	}

	/**
	 * 设置映射Clipboard
	 *
	 * @param mapClipboard 映射Clipboard
	 */
	public void setMapClipboard(boolean mapClipboard) {
		this.mapClipboard = mapClipboard;
	}

	/**
	 * 设置Orders
	 *
	 * @param orders 参数
	 */
	public void setOrders(boolean orders) {
		this.orders = orders;
	}

	/**
	 * 设置Owncolmap
	 *
	 * @param owncolmap 参数
	 */
	public void setOwncolmap(boolean owncolmap) {
		this.owncolmap = owncolmap;
	}

	/**
	 * 设置数据包Encryption
	 *
	 * @param packetEncryption 数据包Encryption
	 */
	public void setPacketEncryption(boolean packetEncryption) {
		this.packetEncryption = packetEncryption;
	}

	/**
	 * 设置PolygonEllipseOrders
	 *
	 * @param polygonEllipseOrders polygonEllipseOrders
	 */
	public void setPolygonEllipseOrders(boolean polygonEllipseOrders) {
		this.polygonEllipseOrders = polygonEllipseOrders;
	}

	/**
	 * 设置PrecacheBitmaps
	 *
	 * @param precacheBitmaps precacheBitmaps
	 */
	public void setPrecacheBitmaps(boolean precacheBitmaps) {
		this.precacheBitmaps = precacheBitmaps;
	}

	/**
	 * 设置Rdp5
	 *
	 * @param rdp5 参数
	 */
	public void setRdp5(boolean rdp5) {
		this.rdp5 = rdp5;
		if (!rdp5)
			bpp = 8;
	}

	/**
	 * 设置Rdp5PerformanceFlags
	 *
	 * @param rdp5PerformanceFlags rdp5PerformanceFlags
	 */
	public void setRdp5PerformanceFlags(int rdp5PerformanceFlags) {
		this.rdp5PerformanceFlags = rdp5PerformanceFlags;
	}

	/**
	 * 设置RemapHash
	 *
	 * @param remapHash remapHash
	 */
	public void setRemapHash(boolean remapHash) {
		this.remapHash = remapHash;
	}

	/**
	 * 设置保存Licence
	 *
	 * @param saveLicence 保存Licence
	 */
	public void setSaveLicence(boolean saveLicence) {
		this.saveLicence = saveLicence;
	}

	/**
	 * 设置Sendmotion
	 *
	 * @param sendmotion 参数
	 */
	public void setSendmotion(boolean sendmotion) {
		this.sendmotion = sendmotion;
	}

	/**
	 * 设置宽度
	 *
	 * @param width 宽度
	 */
	public void setWidth(int width) {
		this.width = width & ~3;
	}

	/**
	 * 设置WinButton大小
	 *
	 * @param winButtonSize winButton大小
	 */
	public void setWinButtonSize(int winButtonSize) {
		this.winButtonSize = winButtonSize;
	}

	/**
	 * 设置窗口Title
	 *
	 * @param windowTitle 窗口Title
	 */
	public void setWindowTitle(String windowTitle) {
		this.windowTitle = windowTitle;
	}

	/**
	 * 获取OsMinor
	 *
	 * @return 获取到的OsMinor
	 */
	public int getOsMinor() {
		if (osMinor == -1) {
			if (OSUtil.isWindows95())
				return 0x0002;
			else if (OSUtil.isWindowsNT())
				return 0x0003;
			else if (System.getenv("DISPLAY") != null)
				return 0x0007;
			return 0;
		}
		return osMinor;
	}

	/**
	 * 获取OsMajor
	 *
	 * @return 获取到的OsMajor
	 */
	public int getOsMajor() {
		if (osMajor == -1) {
			if (OSUtil.isWindows())
				return 0x0001;
			else if (OSUtil.isOS2())
				return 0x0002;
			else if (OSUtil.isMacOSX())
				return 0x0006;
			else if (OSUtil.isMacOS())
				return 0x0003;
			else if (OSUtil.isUnix())
				return 0x0008;
			return 0;
		}
		return osMajor;
	}

	/**
	 * 设置OsMinor
	 *
	 * @param osMinor osMinor
	 */
	public void setOsMinor(int osMinor) {
		this.osMinor = osMinor;
	}

	/**
	 * 设置OsMajor
	 *
	 * @param osMajor osMajor
	 */
	public void setOsMajor(int osMajor) {
		this.osMajor = osMajor;
	}

	/**
	 * 判断是否为Desktop保存
	 *
	 * @return 是否满足条件
	 */
	public boolean isDesktopSave() {
		return desktopSave;
	}

	/**
	 * 设置Desktop保存
	 *
	 * @param desktopSave desktop保存
	 */
	public void setDesktopSave(boolean desktopSave) {
		this.desktopSave = desktopSave;
	}

	/**
	 * 获取SecurityTypesMask
	 *
	 * @return 获取到的SecurityTypesMask
	 */
	public int getSecurityTypesMask() {
		int i = 0;
		for (SecurityType t : getSecurityTypes())
			i |= t.getMask();
		return i;
	}

	/**
	 * 获取LMCompatibility
	 *
	 * @return 获取到的LMCompatibility
	 */
	public int getLMCompatibility() {
		return lmCompatibility;
	}

	/**
	 * 设置LMCompatibility
	 *
	 * @param lmCompatibility lmCompatibility
	 */
	public void setLMCompatibility(int lmCompatibility) {
		this.lmCompatibility = lmCompatibility;
	}

	/**
	 * 获取CredSsp令牌模式
	 *
	 * @return 获取到的CredSsp令牌模式
	 */
	public com.tangluobo.rdp4j.CredSspTokenMode getCredSspTokenMode() {
		return credSspTokenMode;
	}

	/**
	 * 设置CredSsp令牌模式
	 *
	 * @param credSspTokenMode credSsp令牌模式
	 */
	public void setCredSspTokenMode(CredSspTokenMode credSspTokenMode) {
		if (credSspTokenMode == null) {
			throw new IllegalArgumentException("CredSSP token mode must not be null.");
		}
		this.credSspTokenMode = credSspTokenMode;
	}

	/**
	 * 设置会话键Encryption方法
	 *
	 * @param sessionKeyEncryptionMethod 会话键Encryption方法
	 */
	public void setSessionKeyEncryptionMethod(int sessionKeyEncryptionMethod) {
		this.sessionKeyEncryptionMethod = sessionKeyEncryptionMethod;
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
	 * 获取Best会话键Encryption方法
	 *
	 * @return 获取到的Best会话键Encryption方法
	 */
	public int getBestSessionKeyEncryptionMethod() {
		if((sessionKeyEncryptionMethod & Secure.SEC_FIPS_ENCRYPTION) != 0)
			return Secure.SEC_FIPS_ENCRYPTION;
		if((sessionKeyEncryptionMethod & Secure.SEC_128BIT_ENCRYPTION) != 0)
			return Secure.SEC_128BIT_ENCRYPTION;
		if((sessionKeyEncryptionMethod & Secure.SEC_56BIT_ENCRYPTION) != 0)
			return Secure.SEC_56BIT_ENCRYPTION;
		if((sessionKeyEncryptionMethod & Secure.SEC_40BIT_ENCRYPTION) != 0)
			return Secure.SEC_40BIT_ENCRYPTION;
		return 0;
	}
}

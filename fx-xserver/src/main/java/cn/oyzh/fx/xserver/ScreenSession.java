package cn.oyzh.fx.xserver;

import cn.oyzh.fx.xserver.client.ClientConnection;
import cn.oyzh.fx.xserver.display.CursorSprite;
import cn.oyzh.fx.xserver.display.DisplayBackend;
import cn.oyzh.fx.xserver.display.Screen;
import cn.oyzh.fx.xserver.input.InputState;
import cn.oyzh.fx.xserver.resource.XCursor;
import cn.oyzh.fx.xserver.resource.XWindow;

import java.awt.Rectangle;

/**
 * One X screen together with the host window that shows it: the master screen shared by every
 * client, or the private screen of a single connection.
 *
 * <p>A client's own screen is what makes "one window per forwarded application" work. Its windows
 * live on that screen, so they cannot be drawn over by another client's, and its input goes to that
 * screen's own pointer and focus. The window is opened when the client first maps something, shows
 * the part of the screen the client's windows occupy, and goes away with the connection.
 *
 * @author oyzh
 * @since 2026-10-16
 */
public final class ScreenSession {

    private final Screen screen;
    private final InputState input;
    /** The connection this screen belongs to, or null for the master screen. */
    private final ClientConnection client;

    /** Set once the connection is gone: the window is closed and the screen freed by the display tick. */
    private volatile boolean closed;

    // Everything below is only touched from the display tick, which is the only thread that opens
    // windows or presents to them. Reading it outside is how a request thread asks for a repaint,
    // which is why the fields are volatile rather than locked.
    private volatile DisplayBackend backend;
    /** True while the session has no window on purpose (see {@link #detached()}). */
    private volatile boolean detached;
    /** True when the next frame has to be the whole viewport rather than the damage. */
    private volatile boolean fullFrame;
    /** The rectangle of the screen the window shows: the area the client's windows occupy. */
    private volatile Rectangle viewport;
    private volatile CursorSprite lastCursor;
    private volatile boolean idle;
    /** What the backend was last told about idleness, so it is told once rather than every frame. */
    private volatile boolean idleApplied;
    /** When the host window was closed and the client was asked to quit, or 0 before that. */
    private volatile long closeDeadline;
    /** A rectangle the client's windows have moved to, waiting to hold still before it is applied. */
    private Rectangle pendingViewport;
    private long pendingSince;
    /**
     * The title and icon the client publishes for its own window, waiting to be put on the host
     * window, and the one it was last told about. Compared by identity: a new value is only built
     * when a property actually changed, so an equal-looking one is the same object.
     */
    private volatile WindowIdentity identity = WindowIdentity.NONE;
    private WindowIdentity appliedIdentity = WindowIdentity.NONE;
    /** The client window the identity above was read from, or null before one is mapped. */
    private XWindow identitySource;
    /**
     * Whether the host window still owes a raise, because the client's first top level window has
     * appeared (C2).
     *
     * <p>Set when that window is mapped and cleared once the raise has been made, which is one raise
     * per session however many windows the client goes on to map. A client that maps a popup per
     * keystroke is not asking to be brought to the front, and one that is already in front does not
     * need to be.
     */
    private volatile boolean raisePending;
    /**
     * Whether a frame has been put on the screen at all.
     *
     * <p>The raise waits for this: bringing the window forward the moment a client's first window is
     * mapped would show the user an empty frame, and what they are being told is that their
     * application has arrived.
     */
    private volatile boolean framePresented;
    /** The largest client area the window was last told it may be, or null before it was told. */
    private java.awt.Dimension maxClientArea;
    /**
     * The cursor the XFixes subscribers were last told about, and whether they have been told
     * anything at all yet. Only the display tick touches either.
     *
     * <p>The first value is adopted silently rather than announced: the pointer's position is not
     * known until the first mouse event, so the first cursor the server can name is the baseline the
     * subscription started at, not a change. A reference server sends nothing until the cursor moves
     * off what was displayed when the client subscribed, and this is what makes the two the same.
     */
    private XCursor notifiedCursor;
    private boolean cursorBaselineTaken;
    /**
     * What this client is remembered by between runs (its {@code WM_CLASS}), and where its window was
     * left. Only the display tick touches these.
     */
    private String clientKey;
    /**
     * Set when the tick has grown this screen and the backend has not been told yet. It happens
     * under the server lock - the pixels are replaced there - and the backend is reached from the
     * tick's unlocked half, like every other call into the toolkit.
     */
    private boolean screenResized;

    private java.awt.Point windowPosition;
    private java.awt.Point persistedWindowPosition;
    private long positionHeldSince;

    /**
     * 构造ScreenSession实例
     *
     * @param screen 参数
     * @param input 输入
     * @param client 客户端
     */
    public ScreenSession(Screen screen, InputState input, ClientConnection client) {
        this.screen = screen;
        this.input = input;
        this.client = client;
    }

    /**
     * 获取screen
     *
     * @return 处理结果
     */
    public Screen screen() {
        return screen;
    }

    /**
     * 获取输入
     *
     * @return 处理结果
     */
    public InputState input() {
        return input;
    }

    /**
     * 获取客户端
     *
     * @return 处理结果
     */
    public ClientConnection client() {
        return client;
    }

    /**
     * 判断是否closed
     *
     * @return 是否满足条件
     */
    public boolean closed() {
        return closed;
    }

    /**
     * 执行markClosed处理
     */
    public void markClosed() {
        this.closed = true;
    }

    /**
     * 获取后端
     *
     * @return 处理结果
     */
    public DisplayBackend backend() {
        return backend;
    }

    /**
     * 设置后端
     *
     * @param backend 后端
     */
    public void setBackend(DisplayBackend backend) {
        this.backend = backend;
    }

    /**
     * True while this session has no window and none may be opened (backlog D1).
     *
     * <p>It is a state of its own rather than "the backend is null", because null is also what a
     * session looks like before its first window has opened: the display tick opens one as soon as
     * the client maps something, which is exactly what must not happen while detached.
     */
    public boolean detached() {
        return detached;
    }

    /**
     * 设置Detached
     *
     * @param detached 参数
     */
    public void setDetached(boolean detached) {
        this.detached = detached;
    }

    /**
     * A frame the whole viewport has to be presented for, whatever the damage says.
     *
     * <p>Set when a window attaches to a screen that has been drawing with nobody to show it: the
     * pixels are all still in the framebuffer, but the damage they were drawn with was consumed
     * frame by frame while there was no window to present it to, so a new window that waited for
     * damage would show the client's background until the client next drew something.
     */
    public boolean takeFullFrame() {
        boolean wanted = fullFrame;
        fullFrame = false;
        return wanted;
    }

    /**
     * 设置Full帧
     *
     * @param fullFrame full帧
     */
    public void setFullFrame(boolean fullFrame) {
        this.fullFrame = fullFrame;
    }

    /**
     * 获取viewport
     *
     * @return 处理结果
     */
    public Rectangle viewport() {
        return viewport;
    }

    /**
     * 设置Viewport
     *
     * @param viewport 参数
     */
    public void setViewport(Rectangle viewport) {
        this.viewport = viewport;
    }

    /**
     * 获取lastCursor
     *
     * @return 处理结果
     */
    public CursorSprite lastCursor() {
        return lastCursor;
    }

    /**
     * 设置LastCursor
     *
     * @param lastCursor lastCursor
     */
    public void setLastCursor(CursorSprite lastCursor) {
        this.lastCursor = lastCursor;
    }

    /**
     * 判断是否idle
     *
     * @return 是否满足条件
     */
    public boolean idle() {
        return idle;
    }

    /**
     * 设置Idle
     *
     * @param idle 参数
     */
    public void setIdle(boolean idle) {
        if (idle && !this.idle) {
            idleSince = System.currentTimeMillis();
        }
        this.idle = idle;
    }

    /**
     * When this session last went idle, or zero if it is not.
     *
     * <p>The window is not taken away the moment there is nothing to show: a toolkit that unmaps one
     * window and maps another - which is what several do while they are starting up - would take the
     * window away and put it back, and that reads as a flicker rather than as an application. The
     * window goes once the session has had nothing to show for long enough that it is a client that
     * has *gone* rather than one that is between windows.
     */
    public long idleSince() {
        return idleSince;
    }

    private long idleSince;

    /**
     * 判断是否idleApplied
     *
     * @return 是否满足条件
     */
    public boolean idleApplied() {
        return idleApplied;
    }

    /**
     * 设置IdleApplied
     *
     * @param idleApplied idleApplied
     */
    public void setIdleApplied(boolean idleApplied) {
        this.idleApplied = idleApplied;
    }

    /**
     * 获取pendingViewport
     *
     * @return 处理结果
     */
    public Rectangle pendingViewport() {
        return pendingViewport;
    }

    /**
     * 设置PendingViewport
     *
     * @param pendingViewport pendingViewport
     */
    public void setPendingViewport(Rectangle pendingViewport) {
        this.pendingViewport = pendingViewport;
    }

    /**
     * 获取pendingSince
     *
     * @return 处理结果
     */
    public long pendingSince() {
        return pendingSince;
    }

    /**
     * 设置PendingSince
     *
     * @param pendingSince pendingSince
     */
    public void setPendingSince(long pendingSince) {
        this.pendingSince = pendingSince;
    }

    /**
     * 获取identity
     *
     * @return 处理结果
     */
    public WindowIdentity identity() {
        return identity;
    }

    /**
     * 设置Identity
     *
     * @param identity 参数
     */
    public void setIdentity(WindowIdentity identity) {
        this.identity = identity;
    }

    /**
     * 获取identity来源
     *
     * @return 处理结果
     */
    public XWindow identitySource() {
        return identitySource;
    }

    /**
     * 设置Identity来源
     *
     * @param identitySource identity来源
     */
    public void setIdentitySource(XWindow identitySource) {
        this.identitySource = identitySource;
    }

    /**
     * True while the host window still owes a raise - see {@link #raisePending}.
     */
    public boolean raisePending() {
        return raisePending;
    }

    /**
     * 设置RaisePending
     *
     * @param raisePending raisePending
     */
    public void setRaisePending(boolean raisePending) {
        this.raisePending = raisePending;
    }

    /**
     * True once the frame has been put on the screen, which is what a raise waits for.
     */
    public boolean framePresented() {
        return framePresented;
    }

    /**
     * 设置帧Presented
     *
     * @param framePresented 帧Presented
     */
    public void setFramePresented(boolean framePresented) {
        this.framePresented = framePresented;
    }

    /**
     * 获取最大值客户端区域
     *
     * @return 处理结果
     */
    public java.awt.Dimension maxClientArea() {
        return maxClientArea;
    }

    /**
     * 设置最大值客户端区域
     *
     * @param maxClientArea 最大值客户端区域
     */
    public void setMaxClientArea(java.awt.Dimension maxClientArea) {
        this.maxClientArea = maxClientArea;
    }

    /**
     * 判断是否appliedFullScreen
     *
     * @return 是否满足条件
     */
    public boolean appliedFullScreen() {
        return appliedFullScreen;
    }

    /**
     * 设置AppliedFullScreen
     *
     * @param appliedFullScreen appliedFullScreen
     */
    public void setAppliedFullScreen(boolean appliedFullScreen) {
        this.appliedFullScreen = appliedFullScreen;
    }

    /**
     * True once the frame has been raised for the client's urgency hint.
     */
    public boolean appliedUrgent() {
        return appliedUrgent;
    }

    /**
     * 设置AppliedUrgent
     *
     * @param appliedUrgent appliedUrgent
     */
    public void setAppliedUrgent(boolean appliedUrgent) {
        this.appliedUrgent = appliedUrgent;
    }

    /**
     * Whether this screen has grown and the backend has still to be told.
     */
    public boolean takeScreenResized() {
        boolean resized = screenResized;
        screenResized = false;
        return resized;
    }

    /**
     * 设置ScreenResized
     */
    public void setScreenResized() {
        this.screenResized = true;
    }

    /**
     * 获取客户端键
     *
     * @return 结果字符串
     */
    public String clientKey() {
        return clientKey;
    }

    /**
     * 设置客户端键
     *
     * @param clientKey 客户端键
     */
    public void setClientKey(String clientKey) {
        this.clientKey = clientKey;
    }

    /**
     * Where the user has left the window, waiting to hold still long enough to be written out.
     */
    public java.awt.Point windowPosition() {
        return windowPosition;
    }

    /**
     * 设置窗口位置
     *
     * @param windowPosition 窗口位置
     */
    public void setWindowPosition(java.awt.Point windowPosition) {
        this.windowPosition = windowPosition;
    }

    /** Whether the host window is showing full screen, and whether it was raised for an urgency. */
    private boolean appliedFullScreen;
    private boolean appliedUrgent;

    /**
     * Where the window was when it was last written to the store.
     */
    public java.awt.Point persistedWindowPosition() {
        return persistedWindowPosition;
    }

    /**
     * 设置Persisted窗口位置
     *
     * @param persistedWindowPosition persisted窗口位置
     */
    public void setPersistedWindowPosition(java.awt.Point persistedWindowPosition) {
        this.persistedWindowPosition = persistedWindowPosition;
    }

    /**
     * When the position it is holding was first seen, for the settle.
     */
    public long positionHeldSince() {
        return positionHeldSince;
    }

    /**
     * 设置位置HeldSince
     *
     * @param positionHeldSince 位置HeldSince
     */
    public void setPositionHeldSince(long positionHeldSince) {
        this.positionHeldSince = positionHeldSince;
    }

    /**
     * 获取notifiedCursor
     *
     * @return 处理结果
     */
    public XCursor notifiedCursor() {
        return notifiedCursor;
    }

    /**
     * 设置NotifiedCursor
     *
     * @param notifiedCursor notifiedCursor
     */
    public void setNotifiedCursor(XCursor notifiedCursor) {
        this.notifiedCursor = notifiedCursor;
    }

    /**
     * 判断是否cursorBaselineTaken
     *
     * @return 是否满足条件
     */
    public boolean cursorBaselineTaken() {
        return cursorBaselineTaken;
    }

    /**
     * 设置CursorBaselineTaken
     *
     * @param cursorBaselineTaken cursorBaselineTaken
     */
    public void setCursorBaselineTaken(boolean cursorBaselineTaken) {
        this.cursorBaselineTaken = cursorBaselineTaken;
    }

    /**
     * 获取appliedIdentity
     *
     * @return 处理结果
     */
    public WindowIdentity appliedIdentity() {
        return appliedIdentity;
    }

    /**
     * 设置AppliedIdentity
     *
     * @param appliedIdentity appliedIdentity
     */
    public void setAppliedIdentity(WindowIdentity appliedIdentity) {
        this.appliedIdentity = appliedIdentity;
    }

    /**
     * 关闭Deadline
     *
     * @return 处理结果
     */
    public long closeDeadline() {
        return closeDeadline;
    }

    /**
     * 设置CloseDeadline
     *
     * @param closeDeadline closeDeadline
     */
    public void setCloseDeadline(long closeDeadline) {
        this.closeDeadline = closeDeadline;
    }
}

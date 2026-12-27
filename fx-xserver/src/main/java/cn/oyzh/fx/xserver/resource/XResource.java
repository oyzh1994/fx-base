package cn.oyzh.fx.xserver.resource;

import cn.oyzh.fx.xserver.client.ClientConnection;
import cn.oyzh.fx.xserver.resource.ResourceTable;

/**
 * Base class for everything a client can name with a resource id: windows, pixmaps, graphics
 * contexts, fonts, cursors, colormaps and the extension defined resource types.
 *
 * @author oyzh
 * @since 2026-10-16
 */
public abstract class XResource {

    /** Resource classes, used for the {@code BadMatch}/{@code Bad* error} checks. */
    public static final int CLASS_WINDOW = 1;
    public static final int CLASS_PIXMAP = 2;
    public static final int CLASS_GC = 3;
    public static final int CLASS_FONT = 4;
    public static final int CLASS_CURSOR = 5;
    public static final int CLASS_COLORMAP = 6;
    public static final int CLASS_OTHER = 7;

    /** Extension resource classes start here so they never collide with the core classes. */
    private static final int CLASS_EXTENSION_BASE = 100;
    private static int nextExtensionClass = CLASS_EXTENSION_BASE;

    private final int id;
    private final int resourceClass;
    private final ClientConnection owner;

    /** Set when the resource has been destroyed but not yet reaped, so double frees are no-ops. */
    private boolean destroyed;

    /**
     * 构造XResource实例
     *
     * @param id 标识
     * @param resourceClass resource类
     * @param owner 参数
     */
    protected XResource(int id, int resourceClass, ClientConnection owner) {
        this.id = id;
        this.resourceClass = resourceClass;
        this.owner = owner;
    }

    /**
     * Allocates a fresh resource class for an extension.
     */
    public static synchronized int newExtensionClass() {
        return nextExtensionClass++;
    }

    /**
     * 获取标识
     *
     * @return 处理结果
     */
    public final int id() {
        return id;
    }

    /**
     * 获取resource类
     *
     * @return 处理结果
     */
    public final int resourceClass() {
        return resourceClass;
    }

    /**
     * 获取owner
     *
     * @return 处理结果
     */
    public final ClientConnection owner() {
        return owner;
    }

    /**
     * 判断是否为Destroyed
     *
     * @return 是否满足条件
     */
    public final boolean isDestroyed() {
        return destroyed;
    }

    /**
     * Releases everything this resource holds. Called exactly once by {@link ResourceTable#free}.
     */
    protected void onDestroy() {
    }

    /**
     * 执行markDestroyed处理
     */
    final void markDestroyed() {
        destroyed = true;
    }

    /**
     * Name used in error messages and diagnostics.
     */
    public String typeName() {
        return getClass().getSimpleName();
    }

    @Override
    public String toString() {
        return typeName() + "(0x" + Integer.toHexString(id) + ")";
    }
}

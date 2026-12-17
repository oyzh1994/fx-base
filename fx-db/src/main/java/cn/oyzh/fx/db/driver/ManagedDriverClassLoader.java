package cn.oyzh.fx.db.driver;

import cn.oyzh.common.driver.DriverClassLoader;
import cn.oyzh.common.log.JulLog;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 受管 JDBC 驱动类加载器。
 *
 * <p>在 {@link DriverClassLoader} 的父/子优先规则之上，负责关闭前清理：
 * 执行关闭钩子、注销由本加载器定义的 JDBC 驱动（如驱动静态块向
 * {@code DriverManager} 注册的实例），再关闭 {@code URLClassLoader} 释放 jar 句柄。
 * 关闭后由池移除强引用，等 GC 回收该加载器定义的类元数据。</p>
 *
 * @author oyzh
 * @since 2026-12-16
 */
public final class ManagedDriverClassLoader extends DriverClassLoader {

    /**
     * 注销桥接类名：该类的副本由本加载器定义，使 DriverManager 的调用方类加载器为驱动隔离加载器。
     */
    private static final String DEREGISTRAR_CLASS = "cn.oyzh.fx.db.driver.bridge.JdbcDriverDeregistrar";

    /**
     * 注销桥接类字节码资源路径。
     */
    private static final String DEREGISTRAR_RESOURCE =
            "cn/oyzh/fx/db/driver/bridge/JdbcDriverDeregistrar.class";

    /**
     * 加载器池中的键。
     */
    private final String key;

    /**
     * 关闭前执行的清理动作。
     */
    private final List<Runnable> closeActions = new CopyOnWriteArrayList<>();

    /**
     * 是否已关闭。
     */
    private final AtomicBoolean closed = new AtomicBoolean();

    /**
     * 构造ManagedDriverClassLoader实例
     *
     * @param key                    加载器键
     * @param urls                   驱动 jar URL
     * @param childFirstClasses      子优先类名
     * @param sharedWithParentClasses 父加载器优先的共享类名
     */
    public ManagedDriverClassLoader(String key, URL[] urls, Set<String> childFirstClasses,
                                    Set<String> sharedWithParentClasses) {
        super(urls, childFirstClasses, sharedWithParentClasses);
        this.key = key == null ? "" : key;
    }

    /**
     * 获取加载器键。
     *
     * @return 加载器键
     */
    public String key() {
        return this.key;
    }

    /**
     * 注册关闭前清理动作。
     *
     * @param action 清理动作
     */
    public void addCloseAction(Runnable action) {
        if (action == null) {
            return;
        }
        if (this.closed.get()) {
            this.runCloseAction(action);
            return;
        }
        this.closeActions.add(action);
        if (this.closed.get() && this.closeActions.remove(action)) {
            this.runCloseAction(action);
        }
    }

    /**
     * 是否已关闭。
     *
     * @return 已关闭返回 true
     */
    public boolean isClosed() {
        return this.closed.get();
    }

    @Override
    public void close() throws IOException {
        if (!this.closed.compareAndSet(false, true)) {
            return;
        }
        for (Runnable action : this.closeActions) {
            this.runCloseAction(action);
        }
        this.closeActions.clear();
        this.deregisterJdbcDrivers();
        super.close();
    }

    /**
     * 执行单个清理动作，失败不影响后续清理与关闭。
     *
     * @param action 清理动作
     */
    private void runCloseAction(Runnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            JulLog.debug("driver classloader close action failed: " + this.key, ex);
        }
    }

    /**
     * 注销由本加载器定义的 JDBC 驱动，避免 DriverManager 的静态注册表锚住类加载器。
     */
    private void deregisterJdbcDrivers() {
        try {
            Class<?> registrar = this.defineDeregistrar();
            // TODO(reflect): 注销类由驱动隔离加载器定义，主类加载器不可直接引用，只能反射调用其入口。
            Method method = registrar.getDeclaredMethod("deregisterAll");
            method.setAccessible(true);
            Object count = method.invoke(null);
            if (count instanceof Integer value && value > 0) {
                JulLog.debug("deregistered JDBC driver(s) from classloader: " + this.key
                        + ", count=" + value);
            }
        } catch (Throwable ex) {
            JulLog.debug("deregister JDBC drivers for classloader failed: " + this.key, ex);
        }
    }

    /**
     * 在本加载器内定义注销桥接类副本，使 DriverManager 的调用方类加载器为当前加载器。
     *
     * @return 注销桥接类
     * @throws IOException 资源缺失或读取失败
     */
    private Class<?> defineDeregistrar() throws IOException {
        ClassLoader loader = ManagedDriverClassLoader.class.getClassLoader();
        try (InputStream stream = loader == null
                ? ClassLoader.getSystemResourceAsStream(DEREGISTRAR_RESOURCE)
                : loader.getResourceAsStream(DEREGISTRAR_RESOURCE)) {
            if (stream == null) {
                throw new IOException("missing deregistrar class resource: " + DEREGISTRAR_RESOURCE);
            }
            byte[] bytes = stream.readAllBytes();
            return this.defineClass(DEREGISTRAR_CLASS, bytes, 0, bytes.length);
        }
    }
}

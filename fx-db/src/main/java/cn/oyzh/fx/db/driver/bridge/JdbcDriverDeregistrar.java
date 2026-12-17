package cn.oyzh.fx.db.driver.bridge;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

/**
 * 驱动隔离加载器内的 DriverManager 注销桥接。
 *
 * <p>由 {@code ManagedDriverClassLoader#defineClass} 在驱动隔离加载器内定义副本，
 * 因此调用 {@link DriverManager#getDrivers()} 时的访问判定落在该加载器上，
 * 可以取出并注销驱动静态初始化时自行注册到 {@code DriverManager} 的驱动实例。</p>
 *
 * @author oyzh
 * @since 2026-12-16
 */
public final class JdbcDriverDeregistrar {

    /**
     * 构造JdbcDriverDeregistrar实例
     */
    private JdbcDriverDeregistrar() {
    }

    /**
     * 注销当前类加载器可见的、由同一加载器定义的 JDBC 驱动。
     *
     * @return 注销数量
     */
    public static int deregisterAll() {
        ClassLoader own = JdbcDriverDeregistrar.class.getClassLoader();
        if (own == null) {
            return 0;
        }
        int count = 0;
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() != own) {
                continue;
            }
            try {
                DriverManager.deregisterDriver(driver);
                count++;
            } catch (SQLException ignored) {
                // 单个驱动注销失败不阻塞其余驱动的清理
            }
        }
        return count;
    }
}

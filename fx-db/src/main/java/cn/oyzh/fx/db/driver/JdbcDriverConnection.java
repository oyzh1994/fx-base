package cn.oyzh.fx.db.driver;

import java.sql.Connection;

/**
 * 由驱动管理器创建并跟踪生命周期的 JDBC 连接。
 *
 * @author oyzh
 * @since 2026-11-29
 */
public interface JdbcDriverConnection extends Connection {

    /**
     * 获取驱动和数据库服务端诊断信息。
     *
     * @return 连接信息
     */
    JdbcConnectionInfo getConnectionInfo();
}

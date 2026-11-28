package cn.oyzh.fx.db;

import java.sql.SQLException;

/**
 * 当前连接所需的 JDBC Provider 未安装。
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class DBDriverNotFoundException extends SQLException {

    private final String driverId;

    private final String dbType;

    private final String url;

    public DBDriverNotFoundException(String driverId, String dbType, String url) {
        super("JDBC provider not installed: "
                + (driverId == null || driverId.isBlank() ? dbType : driverId));
        this.driverId = driverId;
        this.dbType = dbType;
        this.url = url;
    }

    public String getDriverId() {
        return driverId;
    }

    public String getDbType() {
        return dbType;
    }

    public String getUrl() {
        return url;
    }
}

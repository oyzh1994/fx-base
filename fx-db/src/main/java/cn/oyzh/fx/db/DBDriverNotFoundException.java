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

    private final String type;

    private final String url;

    public DBDriverNotFoundException(String driverId, String type, String url) {
        super("JDBC provider not installed: "
                + (driverId == null || driverId.isBlank() ? type : driverId));
        this.driverId = driverId;
        this.type = type;
        this.url = url;
    }

    public String getDriverId() {
        return driverId;
    }

    public String getType() {
        return type;
    }

    public String getUrl() {
        return url;
    }
}

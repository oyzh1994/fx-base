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

    /**
     * 构造DBDriverNotFoundException实例
     *
     * @param driverId driver标识
     * @param type 类型
     * @param url URL
     */
    public DBDriverNotFoundException(String driverId, String type, String url) {
        super("JDBC provider not installed: "
                + (driverId == null || driverId.isBlank() ? type : driverId));
        this.driverId = driverId;
        this.type = type;
        this.url = url;
    }

    /**
     * 获取Driver标识
     *
     * @return 获取到的Driver标识
     */
    public String getDriverId() {
        return driverId;
    }

    /**
     * 获取类型
     *
     * @return 获取到的类型
     */
    public String getType() {
        return type;
    }

    /**
     * 获取URL
     *
     * @return 获取到的URL
     */
    public String getUrl() {
        return url;
    }
}

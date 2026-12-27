package cn.oyzh.fx.db.driver;

/**
 * JDBC 连接及数据库服务端诊断信息。
 *
 * @param driverId                 驱动 ID
 * @param driverVersion            驱动版本
 * @param productName              数据库产品名称
 * @param productVersion           数据库服务端版本
 * @param serverVersionMin         驱动声明的最低服务端版本
 * @param serverVersionMaxExclusive 驱动声明的最高服务端版本（不包含）
 * @param serverVersionCompatible  服务端版本是否在声明范围内
 * @param warning                  诊断或兼容性警告
 *
 * @author oyzh
 * @since 2026-11-29
 */
public record JdbcConnectionInfo(String driverId,
                                 String driverVersion,
                                 String productName,
                                 String productVersion,
                                 String serverVersionMin,
                                 String serverVersionMaxExclusive,
                                 boolean serverVersionCompatible,
                                 String warning) {
}

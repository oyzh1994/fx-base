package cn.oyzh.fx.db.driver;

/**
 * Maven 仓库镜像描述。
 *
 * @param name     镜像标识
 * @param baseUrl  HTTPS 仓库根地址
 * @param domestic 是否中国大陆镜像
 * @author oyzh
 * @since 2026-11-29
 */
public record JdbcDriverMirror(String name, String baseUrl, boolean domestic) {
}

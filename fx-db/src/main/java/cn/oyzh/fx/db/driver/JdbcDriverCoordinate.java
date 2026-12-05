package cn.oyzh.fx.db.driver;

import cn.oyzh.common.util.StringUtil;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Maven 坐标解析与仓库直链拼装。
 *
 * @author oyzh
 * @since 2026-11-29
 */
public final class JdbcDriverCoordinate {

    /**
     * 默认中央仓库地址，只允许 HTTPS。
     */
    public static final String DEFAULT_REGISTRY_BASE = "https://repo1.maven.org/maven2";

    private static final Pattern SAFE = Pattern.compile("[A-Za-z0-9_.+\\-]+");

    /**
     * 构造JdbcDriverCoordinate实例
     */
    private JdbcDriverCoordinate() {
    }

    /**
     * 解析 groupId:artifactId:version[@classifier]。
     *
     * @param coordinate Maven 坐标
     * @return 解析结果，非法时返回 null
     */
    public static Parsed parse(String coordinate) {
        if (StringUtil.isBlank(coordinate)) {
            return null;
        }
        String value = coordinate.trim();
        String classifier = null;
        int at = value.indexOf('@');
        if (at > 0) {
            classifier = value.substring(at + 1).trim();
            value = value.substring(0, at).trim();
        }
        String[] parts = value.split(":");
        if (parts.length != 3) {
            return null;
        }
        String groupId = parts[0].trim();
        String artifactId = parts[1].trim();
        String version = parts[2].trim();
        if (!safe(groupId) || !safe(artifactId) || !safe(version)
                || (classifier != null && !safe(classifier))) {
            return null;
        }
        return new Parsed(groupId, artifactId, version, classifier);
    }

    /**
     * 判断是否safe
     *
     * @param value 值
     * @return 是否满足条件
     */
    private static boolean safe(String value) {
        return !StringUtil.isBlank(value) && SAFE.matcher(value).matches();
    }

    /**
     * 由坐标推导落地 jar 文件名。
     *
     * @param coordinate Maven 坐标
     * @return jar 文件名，非法时返回 null
     */
    public static String jarFileName(String coordinate) {
        Parsed parsed = parse(coordinate);
        return parsed == null ? null : parsed.jarFileName();
    }

    /**
     * 替换坐标中的版本号，保留 classifier。
     *
     * @param coordinate 原始坐标
     * @param version    新版本号
     * @return 新坐标，非法时返回 null
     */
    public static String withVersion(String coordinate, String version) {
        Parsed parsed = parse(coordinate);
        if (parsed == null || !safe(version)) {
            return null;
        }
        String result = parsed.groupId() + ":" + parsed.artifactId() + ":" + version.trim();
        if (parsed.classifier() != null && !parsed.classifier().isEmpty()) {
            result += "@" + parsed.classifier();
        }
        return result;
    }

    /**
     * 仓库 jar 直链。
     *
     * @param registryBase 仓库根地址
     * @param coordinate   Maven 坐标
     * @return HTTPS 直链，非法时返回 null
     */
    public static String downloadUrl(String registryBase, String coordinate) {
        Parsed parsed = parse(coordinate);
        if (parsed == null) {
            return null;
        }
        String base = normalizeBase(registryBase);
        if (base == null) {
            return null;
        }
        return base + "/" + parsed.groupId.replace('.', '/')
                + "/" + parsed.artifactId
                + "/" + parsed.version
                + "/" + parsed.jarFileName();
    }

    /**
     * 仓库元数据地址。
     *
     * @param registryBase 仓库根地址
     * @param groupId      groupId
     * @param artifactId   artifactId
     * @return HTTPS 地址，非法时返回 null
     */
    public static String metadataUrl(String registryBase, String groupId, String artifactId) {
        if (!safe(groupId) || !safe(artifactId)) {
            return null;
        }
        String base = normalizeBase(registryBase);
        if (base == null) {
            return null;
        }
        return base + "/" + groupId.replace('.', '/') + "/" + artifactId + "/maven-metadata.xml";
    }

    /**
     * 规整仓库根地址，非 HTTPS 返回 null。
     *
     * @param registryBase 仓库根地址
     * @return 规整后的地址
     */
    public static String normalizeBase(String registryBase) {
        String base = StringUtil.isBlank(registryBase)
                ? DEFAULT_REGISTRY_BASE : registryBase.trim();
        if (!base.startsWith("https://")) {
            return null;
        }
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }

    /**
     * 根据 jar 名或驱动类名推断数据库类型。
     *
     * @param jarName      jar 文件名
     * @param driverClass  驱动类名
     * @return 数据库类型，无法识别时返回 CUSTOM
     */
    public static String inferType(String jarName, String driverClass) {
        String text = ((jarName == null ? "" : jarName) + " " + (driverClass == null ? "" : driverClass))
                .toLowerCase(Locale.ROOT);
        if (text.contains("mysql") && !text.contains("mariadb")) {
            return "MYSQL";
        }
        if (text.contains("mariadb")) {
            return "MARIADB";
        }
        if (text.contains("postgres")) {
            return "POSTGRESQL";
        }
        if (text.contains("db2jcc") || text.contains("com.ibm.db2") || text.contains("jcc-")) {
            return "DB2";
        }
        if (text.contains("oracle") || text.contains("ojdbc")) {
            return "ORACLE";
        }
        if (text.contains("dmjdbc") || text.contains("dameng") || text.contains("jdbc.driver.dmdriver")) {
            return "DM";
        }
        if (text.contains("sqlserver") || text.contains("mssql")) {
            return "SQLSERVER";
        }
        if (text.contains("sqlite")) {
            return "SQLITE";
        }
        if (text.contains("h2") && (text.contains("org.h2.driver") || text.contains("-h2-") || text.startsWith("h2-"))) {
            return "H2";
        }
        return "CUSTOM";
    }

    /**
     * 解析后的坐标。
     *
     * @param groupId    groupId
     * @param artifactId artifactId
     * @param version    版本号
     * @param classifier 分类器，可为 null
     */
    public record Parsed(String groupId, String artifactId, String version, String classifier) {

        /**
         * 落地 jar 文件名。
         *
         * @return 文件名
         */
        public String jarFileName() {
            String name = artifactId + "-" + version;
            if (classifier != null && !classifier.isEmpty()) {
                name += "-" + classifier;
            }
            return name + ".jar";
        }
    }
}

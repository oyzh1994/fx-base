package cn.oyzh.fx.db.driver;

import cn.oyzh.common.util.StringUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import cn.oyzh.common.driver.DriverJars;
import cn.oyzh.common.driver.DriverVersions;

/**
 * 驱动探测与版本比较工具。
 *
 * @author oyzh
 * @since 2026-11-29
 */
public final class JdbcDriverUtil {

    private static final String SERVICE_RESOURCE = "META-INF/services/java.sql.Driver";

    /**
     * 构造JdbcDriverUtil实例
     */
    private JdbcDriverUtil() {
    }

    /**
     * 读取 jar 内 META-INF/services/java.sql.Driver。
     *
     * @param jar jar 路径
     * @return 驱动类名列表
     * @throws IOException 读取失败
     */
    public static List<String> probeDriverClasses(Path jar) throws IOException {
        List<String> classes = new ArrayList<>();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry entry = zip.getEntry(SERVICE_RESOURCE);
            if (entry == null) {
                return classes;
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String value = line.trim();
                    int comment = value.indexOf('#');
                    if (comment >= 0) {
                        value = value.substring(0, comment).trim();
                    }
                    if (!value.isEmpty() && !classes.contains(value)) {
                        classes.add(value);
                    }
                }
            }
        }
        return classes;
    }

    /**
     * 扫描 jar 内名称以 Driver 结尾的类，作为服务声明缺失时的兜底。
     *
     * @param jar jar 路径
     * @return 类名列表
     * @throws IOException 读取失败
     */
    public static List<String> scanDriverClasses(Path jar) throws IOException {
        List<String> classes = new ArrayList<>();
        try (JarFile jarFile = new JarFile(jar.toFile())) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!entry.isDirectory() && name.endsWith("Driver.class") && !name.startsWith("META-INF/")) {
                    String className = name.substring(0, name.length() - ".class".length()).replace('/', '.');
                    if (!classes.contains(className)) {
                        classes.add(className);
                    }
                }
            }
        }
        return classes;
    }

    /**
     * 从 jar 清单或文件名读取版本。
     *
     * @param jar jar 路径
     * @return 版本号，无法识别返回空串
     */
    public static String readVersion(Path jar) {
        return DriverJars.readVersion(jar);
    }

    /**
     * 版本号自然排序比较器（2.5.10 &gt; 2.5.9）。
     *
     * @return 比较器
     */
    public static Comparator<String> versionComparator() {
        return DriverVersions.comparator();
    }

    /**
     * 推测数据库类型对应的 JDBC URL 模板。
     *
     * @param type 数据库类型
     * @return URL 模板
     */
    public static List<String> guessUrlPatterns(String type) {
        if (type == null) {
            return List.of();
        }
        String pattern = switch (type) {
            case "PHOENIX" -> "jdbc:phoenix:thin:url=http://{host}:{port};serialization=PROTOBUF";
            case "MYSQL", "TIDB", "GREATSQL", "DOLT" -> "jdbc:mysql://{host}:{port}/{database}";
            case "MARIADB" -> "jdbc:mariadb://{host}:{port}/{database}";
            case "POLARDBX" -> "jdbc:mysql://{host}:{port}/{database}";
            case "OCEANBASE" -> "jdbc:oceanbase://{host}:{port}/{database}";
            case "CLICKHOUSE" -> "jdbc:clickhouse://{host}:{port}/{database}?compress=0";
            case "TDENGINE" -> "jdbc:TAOS-WS://{host}:{port}/{database}";
            case "POSTGRESQL", "COCKROACHDB" -> "jdbc:postgresql://{host}:{port}/{database}";
            case "OPENGAUSS" -> "jdbc:opengauss://{host}:{port}/{database}";
            case "ORACLE" -> "jdbc:oracle:thin:@";
            case "DB2" -> "jdbc:db2://{host}:{port}/{database}";
            case "SQLSERVER" -> "jdbc:sqlserver://{host}:{port};databaseName={database}";
            case "DM" -> "jdbc:dm://{host}:{port}/{database}";
            case "SQLITE" -> "jdbc:sqlite:{path}";
            case "H2" -> "jdbc:h2:{path}";
            case "HSQLDB" -> "jdbc:hsqldb:hsql://{host}:{port}/{database}";
            case "DERBY" -> "jdbc:derby://{host}:{port}/{database}";
            case "HIVE" -> "jdbc:hive2://{host}:{port}/{database}";
            case "TRINO" -> "jdbc:trino://{host}:{port}/{database}";
            case "PRESTO" -> "jdbc:presto://{host}:{port}/{database}";
            case "CASSANDRA" -> "jdbc:cassandra://{host}:{port}/{database}";
            default -> "";
        };
        return pattern.isEmpty() ? List.of() : List.of(pattern);
    }

    /**
     * 判断 JDBC URL 是否属于指定驱动。
     *
     * @param driver 驱动
     * @param url    JDBC URL
     * @return 结果
     */
    public static boolean matchesUrl(JdbcDriver driver, String url) {
        if (driver == null || StringUtil.isBlank(url)) {
            return false;
        }
        for (String pattern : driver.getUrlPatterns()) {
            if (matchesPattern(pattern, url)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根据文件名、驱动类和清单别名推断数据库类型。
     *
     * @param jarName     jar 文件名
     * @param driverClass 驱动类名
     * @param drivers     驱动清单
     * @return 数据库类型，无法识别时返回 CUSTOM
     */
    public static String inferType(String jarName, String driverClass, List<JdbcDriver> drivers) {
        String text = ((jarName == null ? "" : jarName) + " "
                + (driverClass == null ? "" : driverClass)).toLowerCase(java.util.Locale.ROOT);
        if (drivers != null) {
            for (JdbcDriver driver : drivers) {
                if (driver == null || StringUtil.isBlank(driver.getType())) {
                    continue;
                }
                List<String> names = new ArrayList<>();
                names.add(driver.getType());
                names.addAll(driver.getAliases());
                for (String name : names) {
                    String alias = name == null ? "" : name.trim().toLowerCase(java.util.Locale.ROOT);
                    if (alias.length() >= 3 && text.contains(alias)) {
                        return driver.getType().toUpperCase(java.util.Locale.ROOT);
                    }
                }
            }
        }
        return inferType(jarName, driverClass);
    }

    /**
     * 根据 jar 名或驱动类名推断数据库类型。
     *
     * <p>纯 JDBC 语义（数据库类型是大写下划线标识），因此留在本模块，
     * 与协议无关的坐标解析不需要知道数据库类型。</p>
     *
     * @param jarName     jar 文件名
     * @param driverClass 驱动类名
     * @return 数据库类型，无法识别时返回 CUSTOM
     */
    public static String inferType(String jarName, String driverClass) {
        String text = ((jarName == null ? "" : jarName) + " " + (driverClass == null ? "" : driverClass))
                .toLowerCase(java.util.Locale.ROOT);
        if (text.contains("polardb")) {
            return "POLARDBX";
        }
        if (text.contains("mysql") && !text.contains("mariadb")) {
            return "MYSQL";
        }
        if (text.contains("mariadb")) {
            return "MARIADB";
        }
        if (text.contains("oceanbase")) {
            return "OCEANBASE";
        }
        if (text.contains("opengauss") || text.contains("org.opengauss")) {
            return "OPENGAUSS";
        }
        if (text.contains("cockroach") || text.contains("crdb")) {
            return "COCKROACHDB";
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
        if (text.contains("intersystems") || text.contains("iris-jdbc")) {
            return "IRIS";
        }
        if (text.contains("crate")) {
            return "CRATEDB";
        }
        if (text.contains("questdb") || text.contains("postgresql") && text.contains("qdb")) {
            return "QUESTDB";
        }
        if (text.contains("hive")) {
            return "HIVE";
        }
        if (text.contains("trino")) {
            return "TRINO";
        }
        if (text.contains("presto")) {
            return "PRESTO";
        }
        if (text.contains("cassandra")) {
            return "CASSANDRA";
        }
        if (text.contains("phoenix")) {
            return "PHOENIX";
        }
        if (text.contains("sqlite")) {
            return "SQLITE";
        }
        if (text.contains("derby")) {
            return "DERBY";
        }
        if (text.contains("h2") && (text.contains("org.h2.driver") || text.contains("-h2-") || text.startsWith("h2-"))) {
            return "H2";
        }
        if (text.contains("hsqldb") || text.contains("hsql")) {
            return "HSQLDB";
        }
        return "CUSTOM";
    }

    /**
     * 当前运行时是否满足驱动的 JDK 目标版本。
     *
     * @param driver 驱动
     * @return 未声明或满足时返回 true
     */
    public static boolean isJdkCompatible(JdbcDriver driver) {
        return jdkCompatibilityError(driver) == null;
    }

    /**
     * 获取 JDK 目标不兼容说明。
     *
     * @param driver 驱动
     * @return 不兼容说明，兼容时返回 null
     */
    public static String jdkCompatibilityError(JdbcDriver driver) {
        if (driver == null || StringUtil.isBlank(driver.getJdkTarget())) {
            return null;
        }
        String value = driver.getJdkTarget().trim();
        if (value.startsWith("1.")) {
            value = value.substring(2);
        }
        Matcher matcher = Pattern.compile("\\d+").matcher(value);
        if (!matcher.find()) {
            return null;
        }
        try {
            int required = Integer.parseInt(matcher.group());
            int current = Runtime.version().feature();
            return required <= current ? null
                    : "driver " + driver.getId() + " requires JDK " + required
                    + "; current JDK is " + current;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /**
     * 判断是否matches模式
     *
     * @param pattern 模式
     * @param url URL
     * @return 是否满足条件
     */
    private static boolean matchesPattern(String pattern, String url) {
        if (StringUtil.isBlank(pattern)) {
            return false;
        }
        String prefix = pattern.split("\\{", 2)[0];
        return !prefix.isEmpty() && url.startsWith(prefix);
    }

    /**
     * 提取异常链摘要。
     *
     * @param ex 异常
     * @return 摘要
     */
    public static String describe(Throwable ex) {
        if (ex == null) {
            return "";
        }
        StringBuilder message = new StringBuilder();
        Throwable current = ex;
        while (current != null && message.length() < 400) {
            String text = current.getMessage();
            if (!StringUtil.isBlank(text)) {
                if (StringUtil.isNotEmpty(message)) {
                    message.append(" <- ");
                }
                message.append(text);
            }
            current = current.getCause();
        }
        return StringUtil.isEmpty(message) ? ex.getClass().getSimpleName() : message.toString();
    }
}

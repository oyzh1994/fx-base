package cn.oyzh.fx.db.driver;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * JDBC 驱动目录与安装状态维护。
 *
 * <p>内置驱动清单每次直接从项目资源读取，不再复制到用户目录。每个已安装
 * 版本使用独立目录 {@code 数据库类型-版本号}，目录内可包含主 jar、依赖 jar
 * 以及本地导入驱动所需的 {@value #METADATA_FILE}。安装状态由目录内容扫描
 * 得出，不再维护运行期驱动清单文件。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverRegistry {

    /**
     * 本地导入驱动元数据文件名。
     */
    public static final String METADATA_FILE = "driver-meta.json";

    /**
     * 从任意版本文本中提取可落目录的版本号。
     */
    private static final Pattern VERSION_VALUE =
            Pattern.compile("(\\d+(?:\\.\\d+){1,5}(?:[._-][A-Za-z0-9]+)*)");

    /**
     * 驱动存放目录。
     */
    private final Path driversDir;

    /**
     * 内置清单资源路径。
     */
    private final String seedResource;

    /**
     * 用户指定的仓库根地址；为空时自动探测镜像。
     */
    private volatile String registryBase;

    /**
     * 由内置清单配置的 Maven 镜像。
     */
    private volatile List<JdbcDriverMirror> mirrors = List.of();

    public JdbcDriverRegistry(Path driversDir, String seedResource) {
        if (driversDir == null || seedResource == null || seedResource.isBlank()) {
            throw new IllegalArgumentException("driversDir and seedResource are required");
        }
        this.driversDir = driversDir;
        this.seedResource = seedResource;
    }

    /**
     * 驱动存放目录。
     *
     * @return 目录
     */
    public Path driversDir() {
        return this.driversDir;
    }

    /**
     * 旧版运行期清单文件。仅用于一次性迁移，不再作为数据来源。
     *
     * @return 旧文件路径
     */
    public Path registryFile() {
        return this.driversDir.resolve("drivers.json");
    }

    /**
     * 用户指定的仓库根地址。
     *
     * @return HTTPS 地址，可能为空
     */
    public String registryBase() {
        return this.registryBase;
    }

    /**
     * 设置仓库根地址，null 或空表示恢复自动镜像探测。
     *
     * @param registryBase 仓库根地址
     */
    public void setRegistryBase(String registryBase) {
        this.registryBase = JdbcDriverCoordinate.normalizeBase(registryBase);
    }

    /**
     * 当前清单配置的 Maven 镜像。
     *
     * @return 镜像列表
     */
    public List<JdbcDriverMirror> mirrors() {
        List<JdbcDriverMirror> current = this.mirrors;
        if (current != null && !current.isEmpty()) {
            return current;
        }
        List<JdbcDriver> drivers = this.readSeed();
        return this.mirrors == null ? List.of() : this.mirrors;
    }

    /**
     * 读取项目内最新内置清单，并叠加目录中的已安装版本。
     *
     * @return 驱动列表
     */
    public List<JdbcDriver> load() {
        this.ensureDir();
        List<JdbcDriver> drivers = new ArrayList<>(this.readSeed());
        this.migrateLegacyLayout(drivers);
        this.readInstalledVersions(drivers);
        for (JdbcDriver driver : drivers) {
            this.deduplicateVersions(driver);
            for (JdbcDriverVersion version : driver.getVersions()) {
                version.setInstalled(this.isVersionInstalled(driver, version));
            }
            JdbcDriverVersion active = driver.activeVersion();
            driver.setInstalled(active != null);
            driver.setCurrentVersion(active == null ? "" : active.getVersion());
            if (!driver.isCustom() && StringUtil.isBlank(driver.getLatestVersion())) {
                driver.setLatestVersion(driver.version());
            }
        }
        return drivers;
    }

    /**
     * 兼容旧 API。安装清单纯由目录扫描得出，因此不再写运行期文件。
     *
     * @param drivers 忽略
     */
    public void save(List<JdbcDriver> drivers) {
        this.ensureDir();
        this.deleteLegacyRegistry();
    }

    /**
     * 按 id 查找驱动。
     *
     * @param drivers 驱动列表
     * @param id      驱动 id
     * @return 驱动，未找到返回 null
     */
    public static JdbcDriver findById(List<JdbcDriver> drivers, String id) {
        if (drivers == null || id == null) {
            return null;
        }
        for (JdbcDriver driver : drivers) {
            if (id.equals(driver.getId())) {
                return driver;
            }
        }
        return null;
    }

    /**
     * 版本目录名，格式为 {@code 数据库类型-版本号}。
     *
     * @param dbType  数据库类型
     * @param version 版本号
     * @return 目录名
     */
    public static String versionDirName(String dbType, String version) {
        String type = StringUtil.isBlank(dbType) ? "CUSTOM" : dbType.trim().toUpperCase(Locale.ROOT);
        String value = StringUtil.isBlank(version) ? "local" : normalizeVersion(version);
        if (StringUtil.isBlank(value)) {
            value = "local";
        }
        return safeSegment(type) + "-" + safeSegment(value);
    }

    /**
     * 指定数据库类型与版本的安装目录。
     *
     * @param dbType  数据库类型
     * @param version 版本号
     * @return 目录
     */
    public Path versionDir(String dbType, String version) {
        Path dir = this.driversDir.resolve(versionDirName(dbType, version)).normalize();
        if (!dir.startsWith(this.driversDir)) {
            throw new IllegalArgumentException("invalid driver version directory");
        }
        return dir;
    }

    /**
     * 指定驱动版本对应的目录。
     *
     * @param driver  驱动
     * @param version 版本条目
     * @return 目录
     */
    public Path versionDir(JdbcDriver driver, JdbcDriverVersion version) {
        if (version != null && !StringUtil.isBlank(version.getJarDir())) {
            return this.customDir(version.getJarDir());
        }
        return driver == null ? null : this.versionDir(driver.getDbType(), version == null
                ? driver.getLatestVersion() : version.getVersion());
    }

    /**
     * 版本元数据文件。
     *
     * @param versionDir 版本目录
     * @return 文件
     */
    public Path metadataFile(Path versionDir) {
        return versionDir == null ? null : versionDir.resolve(METADATA_FILE);
    }

    /**
     * 写入本地导入驱动的元数据。
     *
     * @param versionDir 版本目录
     * @param driver     驱动
     * @param version    版本
     */
    public void writeCustomMetadata(Path versionDir, JdbcDriver driver, JdbcDriverVersion version) {
        JSONObject root = new JSONObject();
        root.put("id", driver.getId());
        root.put("name", driver.getName());
        root.put("dbType", driver.getDbType());
        root.put("driverClass", version.getDriverClass());
        root.put("source", JdbcDriverVersion.SOURCE_LOCAL);
        root.put("notes", version.getNotes());
        try {
            Files.createDirectories(versionDir);
            Files.writeString(this.metadataFile(versionDir),
                    JSON.toJSONString(root, JSONWriter.Feature.PrettyFormat), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("write driver metadata failed: " + ex.getMessage(), ex);
        }
    }

    /**
     * 删除版本目录中的本地导入元数据，远程安装时避免沿用本地身份。
     *
     * @param versionDir 版本目录
     */
    public void clearCustomMetadata(Path versionDir) {
        try {
            Files.deleteIfExists(this.metadataFile(versionDir));
        } catch (IOException ex) {
            throw new IllegalStateException("delete driver metadata failed: " + ex.getMessage(), ex);
        }
    }

    /**
     * 当前驱动主 jar 路径（兼容旧调用）。
     *
     * @param driver 驱动
     * @return 路径，文件名非法时返回 null
     */
    public Path jarPath(JdbcDriver driver) {
        if (driver == null) {
            return null;
        }
        JdbcDriverVersion active = driver.activeVersion();
        if (active != null) {
            List<Path> paths = this.jarPaths(active);
            return paths.isEmpty() ? null : paths.get(0);
        }
        return this.resolveJar(driver.getJarFile());
    }

    /**
     * 驱动全部 jar，使用当前激活版本目录。
     *
     * @param driver 驱动
     * @return 路径列表
     */
    public List<Path> jarPaths(JdbcDriver driver) {
        if (driver == null) {
            return List.of();
        }
        JdbcDriverVersion active = driver.activeVersion();
        if (active != null) {
            return this.jarPaths(active);
        }
        return this.legacyJarPaths(driver);
    }

    /**
     * 指定版本目录内的全部 jar。
     *
     * @param version 版本条目
     * @return 路径列表
     */
    public List<Path> jarPaths(JdbcDriverVersion version) {
        if (version == null) {
            return List.of();
        }
        Path dir = this.versionDir(version);
        List<Path> paths = this.jarFiles(dir);
        if (!paths.isEmpty()) {
            return paths;
        }
        return this.legacyVersionJarPaths(version);
    }

    private Path versionDir(JdbcDriverVersion version) {
        if (version == null || StringUtil.isBlank(version.getJarDir())) {
            return null;
        }
        return this.customDir(version.getJarDir());
    }

    private List<Path> legacyJarPaths(JdbcDriver driver) {
        List<Path> paths = new ArrayList<>();
        Path main = this.resolveJar(driver.getJarFile());
        if (main != null) {
            paths.add(main);
        }
        for (String dep : driver.dependencyCoordinates(driver.version())) {
            Path path = this.resolveJar(JdbcDriverCoordinate.jarFileName(dep));
            if (path != null) {
                paths.add(path);
            }
        }
        return paths;
    }

    private List<Path> legacyVersionJarPaths(JdbcDriverVersion version) {
        List<Path> paths = new ArrayList<>();
        Path main = this.resolveJar(version.getJarFile());
        if (main != null) {
            paths.add(main);
        }
        for (String dep : version.getDepFiles()) {
            Path path = this.resolveJar(dep);
            if (path != null) {
                paths.add(path);
            }
        }
        return paths;
    }

    /**
     * 驱动版本目录。
     *
     * @param driver 驱动
     * @return 目录，非导入驱动且无版本时返回 null
     */
    public Path customDir(JdbcDriver driver) {
        if (driver == null) {
            return null;
        }
        JdbcDriverVersion active = driver.activeVersion();
        if (active != null && !StringUtil.isBlank(active.getJarDir())) {
            return this.customDir(active.getJarDir());
        }
        return StringUtil.isBlank(driver.getJarDir()) ? null : this.customDir(driver.getJarDir());
    }

    /**
     * 根据相对目录名取得安全的版本目录。
     *
     * @param jarDir 目录名
     * @return 目录
     */
    public Path customDir(String jarDir) {
        if (StringUtil.isBlank(jarDir)) {
            return null;
        }
        Path dir = this.driversDir.resolve(jarDir).normalize();
        return dir.startsWith(this.driversDir) ? dir : null;
    }

    /**
     * 主 jar 与依赖是否全部就位。
     *
     * @param driver 驱动
     * @return 是否已安装
     */
    public boolean isInstalled(JdbcDriver driver) {
        if (driver == null) {
            return false;
        }
        for (JdbcDriverVersion version : driver.getVersions()) {
            if (this.isVersionInstalled(driver, version)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 指定版本目录内是否至少包含一个可读 jar。
     *
     * @param version 版本条目
     * @return 是否已安装
     */
    public boolean isVersionInstalled(JdbcDriverVersion version) {
        if (version == null) {
            return false;
        }
        return !this.jarPaths(version).isEmpty();
    }

    /**
     * 指定驱动版本的主包和清单依赖是否全部存在。
     *
     * @param driver  驱动
     * @param version 版本条目
     * @return 是否完整安装
     */
    public boolean isVersionInstalled(JdbcDriver driver, JdbcDriverVersion version) {
        if (driver == null || version == null) {
            return false;
        }
        Path dir = this.versionDir(version);
        if (dir == null || this.jarFiles(dir).isEmpty()) {
            return false;
        }
        for (String dependency : driver.dependencyCoordinates(version.getVersion())) {
            String fileName = JdbcDriverCoordinate.jarFileName(dependency);
            if (StringUtil.isBlank(fileName) || !Files.isRegularFile(dir.resolve(fileName))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 将版本文本规整为纯版本号。
     *
     * @param version 原始版本文本
     * @return 规整版本，无法识别返回空串
     */
    public static String normalizeVersion(String version) {
        if (StringUtil.isBlank(version)) {
            return "";
        }
        Matcher matcher = VERSION_VALUE.matcher(version.trim());
        return matcher.find() ? matcher.group(1) : "";
    }

    private void readInstalledVersions(List<JdbcDriver> drivers) {
        Map<String, JdbcDriver> customDrivers = new HashMap<>();
        try (Stream<Path> stream = Files.list(this.driversDir)) {
            List<Path> dirs = stream.filter(Files::isDirectory)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
            for (Path dir : dirs) {
                this.readVersionDirectory(drivers, customDrivers, dir);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("scan driver directories failed: " + ex.getMessage(), ex);
        }
    }

    private void readVersionDirectory(List<JdbcDriver> drivers, Map<String, JdbcDriver> customDrivers, Path dir) {
        String dirName = dir.getFileName().toString();
        int separator = dirName.indexOf('-');
        if (separator <= 0 || separator == dirName.length() - 1) {
            return;
        }
        String dbType = dirName.substring(0, separator).toUpperCase(Locale.ROOT);
        String versionValue = dirName.substring(separator + 1);
        List<Path> jars = this.jarFiles(dir);
        if (jars.isEmpty()) {
            return;
        }
        JSONObject metadata = this.readMetadata(dir);
        JdbcDriver driver;
        JdbcDriverVersion version = new JdbcDriverVersion();
        version.setVersion(versionValue);
        version.setJarDir(dirName);
        version.setInstalledAt(this.lastModified(dir));
        if (metadata != null && JdbcDriverVersion.SOURCE_LOCAL.equals(metadata.getString("source"))) {
            String id = metadata.getString("id");
            if (StringUtil.isBlank(id)) {
                id = "custom-" + dbType.toLowerCase(Locale.ROOT) + "-" + safeSegment(versionValue);
            }
            driver = customDrivers.get(id);
            if (driver == null) {
                driver = JdbcDriverRegistry.findById(drivers, id);
            }
            if (driver == null) {
                driver = new JdbcDriver();
                driver.setId(id);
                driver.setName(StringUtil.isBlank(metadata.getString("name"))
                        ? dbType + " " + versionValue : metadata.getString("name"));
                driver.setDbType(dbType);
                driver.setDriverClass(metadata.getString("driverClass"));
                driver.setUrlPattern(JdbcDriverUtil.guessUrlPattern(dbType));
                driver.setAutoDownload(false);
                driver.setVersionVerified(true);
                driver.setCustom(true);
                driver.setJarDir(dirName);
                driver.setNotes(metadata.getString("notes"));
                drivers.add(driver);
                customDrivers.put(id, driver);
            }
            version.setDriverClass(StringUtil.isBlank(metadata.getString("driverClass"))
                    ? driver.getDriverClass() : metadata.getString("driverClass"));
            version.setSource(JdbcDriverVersion.SOURCE_LOCAL);
            version.setNotes(metadata.getString("notes"));
            version.setJarFile(jars.get(0).getFileName().toString());
            version.setDepFiles(jars.stream().skip(1)
                    .map(path -> path.getFileName().toString()).toList());
        } else {
            driver = this.matchBuiltIn(drivers, dbType, versionValue);
            if (driver == null) {
                driver = this.createDiscoveredDriver(dbType, versionValue, dirName, jars);
                drivers.add(driver);
                customDrivers.put(driver.getId(), driver);
            }
            String coordinate = StringUtil.isBlank(driver.getMaven()) ? null
                    : JdbcDriverCoordinate.withVersion(driver.getMaven(), versionValue);
            String expectedMain = coordinate == null ? null : JdbcDriverCoordinate.jarFileName(coordinate);
            String main = expectedMain;
            if (StringUtil.isBlank(main)) {
                main = jars.get(0).getFileName().toString();
            }
            version.setCoordinate(coordinate);
            version.setDriverClass(driver.getDriverClass());
            version.setSource(JdbcDriverVersion.SOURCE_REMOTE);
            version.setJarFile(main);
            String mainName = main;
            version.setDepFiles(jars.stream()
                    .map(path -> path.getFileName().toString())
                    .filter(name -> !name.equals(mainName))
                    .toList());
        }
        version.setInstalled(true);
        if (driver.findVersion(versionValue) == null) {
            driver.getVersions().add(version);
        }
    }

    private JdbcDriver matchBuiltIn(List<JdbcDriver> drivers, String dbType, String version) {
        JdbcDriver matched = null;
        int prefixLength = -1;
        for (JdbcDriver driver : drivers) {
            if (driver.isCustom() || !dbType.equalsIgnoreCase(driver.getDbType())) {
                continue;
            }
            String prefix = driver.getVersionPrefix();
            if (StringUtil.isBlank(prefix) || version.startsWith(prefix)) {
                int length = prefix == null ? 0 : prefix.length();
                if (matched == null || length > prefixLength) {
                    matched = driver;
                    prefixLength = length;
                }
            }
        }
        return matched;
    }

    private JdbcDriver createDiscoveredDriver(String dbType, String version, String dirName, List<Path> jars) {
        JdbcDriver driver = new JdbcDriver();
        driver.setId("custom-" + dbType.toLowerCase(Locale.ROOT) + "-" + safeSegment(version));
        driver.setName(dbType + " " + version);
        driver.setDbType(dbType);
        driver.setDriverClass(this.probeDriverClass(jars));
        driver.setUrlPattern(JdbcDriverUtil.guessUrlPattern(dbType));
        driver.setAutoDownload(false);
        driver.setVersionVerified(true);
        driver.setCustom(true);
        driver.setJarDir(dirName);
        return driver;
    }

    private String probeDriverClass(List<Path> jars) {
        for (Path jar : jars) {
            try {
                List<String> classes = JdbcDriverUtil.probeDriverClasses(jar);
                if (!classes.isEmpty()) {
                    return classes.get(0);
                }
            } catch (IOException ignored) {
                // 继续探测后续 jar
            }
        }
        return "";
    }

    private void deduplicateVersions(JdbcDriver driver) {
        Map<String, JdbcDriverVersion> versions = new LinkedHashMap<>();
        for (JdbcDriverVersion version : driver.getVersions()) {
            String key = normalizeVersion(version.getVersion());
            if (StringUtil.isBlank(key)) {
                key = version.getVersion();
            }
            versions.putIfAbsent(key, version);
        }
        driver.setVersions(new ArrayList<>(versions.values()));
    }

    private JSONObject readMetadata(Path dir) {
        Path file = this.metadataFile(dir);
        if (file == null || !Files.isRegularFile(file)) {
            return null;
        }
        try {
            return JSON.parseObject(Files.readString(file, StandardCharsets.UTF_8));
        } catch (Exception ex) {
            JulLog.debug("read driver metadata failed: " + file, ex);
            return null;
        }
    }

    private long lastModified(Path dir) {
        try {
            return Files.getLastModifiedTime(dir).toMillis();
        } catch (IOException ignored) {
            return System.currentTimeMillis();
        }
    }

    private List<Path> jarFiles(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        } catch (IOException ex) {
            return List.of();
        }
    }

    private Path resolveJar(String fileName) {
        if (StringUtil.isBlank(fileName) || !fileName.endsWith(".jar")) {
            return null;
        }
        Path path = this.driversDir.resolve(fileName).normalize();
        return path.startsWith(this.driversDir) ? path : null;
    }

    private void ensureDir() {
        try {
            Files.createDirectories(this.driversDir);
        } catch (IOException ex) {
            throw new IllegalStateException("create drivers directory failed: " + ex.getMessage(), ex);
        }
    }

    private List<JdbcDriver> readSeed() {
        try (InputStream stream = this.seedStream()) {
            if (stream == null) {
                throw new IllegalStateException("missing resource: " + this.seedResource);
            }
            JSONObject root = JSON.parseObject(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            String base = root.getString("registryBase");
            if (this.registryBase == null && base != null) {
                this.registryBase = JdbcDriverCoordinate.normalizeBase(base);
            }
            this.mirrors = this.readMirrors(root.getJSONArray("mirrors"));
            JSONArray array = root.getJSONArray("drivers");
            return array == null ? new ArrayList<>() : new ArrayList<>(array.toJavaList(JdbcDriver.class));
        } catch (IOException ex) {
            throw new IllegalStateException("read built-in drivers failed: " + ex.getMessage(), ex);
        }
    }

    private List<JdbcDriverMirror> readMirrors(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return List.of();
        }
        List<JdbcDriverMirror> result = new ArrayList<>();
        Set<String> bases = new LinkedHashSet<>();
        for (int i = 0; i < array.size(); i++) {
            try {
                JdbcDriverMirror mirror = array.getObject(i, JdbcDriverMirror.class);
                if (mirror == null) {
                    continue;
                }
                String base = JdbcDriverCoordinate.normalizeBase(mirror.baseUrl());
                if (StringUtil.isBlank(base) || !bases.add(base)) {
                    continue;
                }
                String name = StringUtil.isBlank(mirror.name()) ? "mirror-" + (i + 1) : mirror.name().trim();
                result.add(new JdbcDriverMirror(name, base, mirror.domestic()));
            } catch (Exception ex) {
                JulLog.debug("invalid driver mirror configuration", ex);
            }
        }
        return List.copyOf(result);
    }

    private InputStream seedStream() {
        InputStream stream = this.getClass().getResourceAsStream(this.seedResource);
        if (stream != null) {
            return stream;
        }
        String resource = this.seedResource.startsWith("/")
                ? this.seedResource.substring(1) : this.seedResource;
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) {
            stream = contextLoader.getResourceAsStream(resource);
        }
        if (stream == null) {
            stream = ClassLoader.getSystemResourceAsStream(resource);
        }
        return stream;
    }

    private List<JdbcDriver> readLegacyRegistry() {
        Path file = this.registryFile();
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try {
            JSONObject root = JSON.parseObject(Files.readString(file, StandardCharsets.UTF_8));
            JSONArray array = root == null ? null : root.getJSONArray("drivers");
            return array == null ? null : new ArrayList<>(array.toJavaList(JdbcDriver.class));
        } catch (Exception ex) {
            JulLog.debug("read legacy driver registry failed", ex);
            return null;
        }
    }

    private void migrateLegacyLayout(List<JdbcDriver> seeds) {
        List<JdbcDriver> legacy = this.readLegacyRegistry();
        Set<String> moved = new HashSet<>();
        if (legacy != null) {
            for (JdbcDriver driver : legacy) {
                for (JdbcDriverVersion version : driver.getVersions()) {
                    String versionValue = normalizeVersion(this.coordinateVersion(version.getCoordinate()));
                    if (StringUtil.isBlank(versionValue)) {
                        versionValue = normalizeVersion(version.getVersion());
                    }
                    if (StringUtil.isBlank(versionValue) && !StringUtil.isBlank(version.getJarFile())) {
                        Path source = this.resolveJar(version.getJarFile());
                        if (source != null) {
                            versionValue = normalizeVersion(JdbcDriverUtil.readVersion(source));
                        }
                    }
                    if (StringUtil.isBlank(versionValue)) {
                        versionValue = normalizeVersion(driver.getLatestVersion());
                    }
                    if (StringUtil.isBlank(versionValue)) {
                        continue;
                    }
                    Path targetDir = this.versionDir(driver.getDbType(), versionValue);
                    try {
                        Files.createDirectories(targetDir);
                        this.moveLegacyFile(version.getJarFile(), targetDir, moved);
                        for (String dep : version.getDepFiles()) {
                            this.moveLegacyFile(dep, targetDir, moved);
                        }
                        Path oldCustomDir = this.customDir(version.getJarDir());
                        if (oldCustomDir != null && Files.isDirectory(oldCustomDir)
                                && !oldCustomDir.equals(targetDir)) {
                            this.moveDirectoryJars(oldCustomDir, targetDir);
                            this.deleteDirectory(oldCustomDir);
                        }
                        if (driver.isCustom()) {
                            JdbcDriverVersion customVersion = new JdbcDriverVersion();
                            customVersion.setDriverClass(version.getDriverClass());
                            customVersion.setNotes(version.getNotes());
                            driver.setJarDir(targetDir.getFileName().toString());
                            this.writeCustomMetadata(targetDir, driver, customVersion);
                        }
                    } catch (Exception ex) {
                        JulLog.debug("migrate legacy driver failed: " + versionValue, ex);
                    }
                }
            }
        }
        this.migrateRemainingFlatJars(seeds, moved);
        this.deleteLegacyRegistry();
    }

    private void migrateRemainingFlatJars(List<JdbcDriver> seeds, Set<String> moved) {
        List<Path> files;
        try (Stream<Path> stream = Files.list(this.driversDir)) {
            files = stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                    .toList();
        } catch (IOException ex) {
            return;
        }
        for (Path file : files) {
            String name = file.getFileName().toString();
            if (moved.contains(name)) {
                continue;
            }
            String version = normalizeVersion(JdbcDriverUtil.readVersion(file));
            String dbType = JdbcDriverCoordinate.inferDbType(name, "");
            JdbcDriver driver = null;
            for (JdbcDriver seed : seeds) {
                if (!dbType.equalsIgnoreCase(seed.getDbType())) {
                    continue;
                }
                if (StringUtil.isBlank(version) || seed.getVersionPrefix() == null
                        || version.startsWith(seed.getVersionPrefix())) {
                    driver = seed;
                    break;
                }
            }
            if (driver == null) {
                continue;
            }
            if (StringUtil.isBlank(version)) {
                version = normalizeVersion(driver.getLatestVersion());
            }
            Path targetDir = this.versionDir(driver.getDbType(), version);
            try {
                Files.createDirectories(targetDir);
                this.moveLegacyFile(name, targetDir, moved);
            } catch (IOException ex) {
                JulLog.debug("migrate flat driver jar failed: " + file, ex);
            }
        }
    }

    private void moveLegacyFile(String fileName, Path targetDir, Set<String> moved) throws IOException {
        if (StringUtil.isBlank(fileName) || moved.contains(fileName)) {
            return;
        }
        Path source = this.resolveJar(fileName);
        if (source == null || !Files.isRegularFile(source)) {
            return;
        }
        moved.add(fileName);
        Path target = targetDir.resolve(fileName).normalize();
        if (!target.startsWith(targetDir)) {
            throw new IOException("invalid driver jar path: " + fileName);
        }
        if (!source.equals(target)) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void moveDirectoryJars(Path sourceDir, Path targetDir) throws IOException {
        for (Path jar : this.jarFiles(sourceDir)) {
            Files.move(jar, targetDir.resolve(jar.getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private String coordinateVersion(String coordinate) {
        JdbcDriverCoordinate.Parsed parsed = JdbcDriverCoordinate.parse(coordinate);
        return parsed == null ? "" : parsed.version();
    }

    private void deleteLegacyRegistry() {
        try {
            Files.deleteIfExists(this.registryFile());
            Files.deleteIfExists(this.registryFile().resolveSibling("drivers.json.tmp"));
        } catch (IOException ex) {
            JulLog.debug("delete legacy driver registry failed", ex);
        }
    }

    private static String safeSegment(String value) {
        return value.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private void deleteDirectory(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            for (Path path : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ex) {
            JulLog.debug("delete old driver directory failed: " + dir, ex);
        }
    }
}

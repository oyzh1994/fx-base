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
 * JDBC 驱动清单与安装目录维护。
 *
 * <p>内置清单始终读取项目资源。每个已安装版本位于
 * {@code 驱动标识-来源-版本号[-jdk版本]} 目录中，来源为 {@code local} 或 {@code remote}，
 * 目录内使用统一的 {@value #METADATA_FILE} 描述驱动身份。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverRegistry {

    /**
     * 驱动版本元数据文件名。
     */
    public static final String METADATA_FILE = "meta.json";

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

    /**
     * 构造JdbcDriverRegistry实例
     *
     * @param driversDir drivers目录
     * @param seedResource seedResource
     */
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
        this.readSeed();
        return this.mirrors == null ? List.of() : this.mirrors;
    }

    /**
     * 读取最新内置清单并扫描已安装版本目录。
     *
     * @return 驱动列表
     */
    public List<JdbcDriver> load() {
        this.ensureDir();
        List<JdbcDriver> drivers = new ArrayList<>(this.readSeed());
        this.readInstalledVersions(drivers);
        for (JdbcDriver driver : drivers) {
            this.deduplicateVersions(driver);
            for (JdbcDriverVersion version : driver.getVersions()) {
                version.setInstalled(this.isVersionInstalled(driver, version));
            }
            JdbcDriverVersion active = driver.activeVersion();
            driver.setInstalled(active != null);
            driver.setCurrentVersion(active == null ? "" : active.getVersion());
        }
        return drivers;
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
     * 版本目录名：{@code 驱动标识-来源-版本号[-jdk版本]}。
     *
     * <p>远程驱动使用驱动 ID 作为标识，避免同一数据库存在多个制品时互相覆盖，
     * 例如达梦 JRE 8 与 JRE 11 驱动。</p>
     *
     * @param identifier 参数
     * @param source 来源
     * @param version 版本
     */
    public static String versionDirName(String identifier, String source, String version) {
        return versionDirName(identifier, source, version, null);
    }

    /**
     * 版本目录名，存在固定 JDK 目标版本时追加 {@code -jdk版本}。
     *
     * @param identifier 驱动标识
     * @param source     来源
     * @param version    驱动版本
     * @param jdkTarget  JDK 目标版本，可为空
     * @return 目录名
     */
    public static String versionDirName(String identifier, String source,
                                        String version, String jdkTarget) {
        String identifierValue = StringUtil.isBlank(identifier)
                ? "CUSTOM" : identifier.trim();
        String origin = JdbcDriverVersion.SOURCE_LOCAL.equals(source)
                ? JdbcDriverVersion.SOURCE_LOCAL : JdbcDriverVersion.SOURCE_REMOTE;
        String value = normalizeVersion(version);
        if (StringUtil.isBlank(value)) {
            value = JdbcDriverVersion.UNKNOWN_VERSION;
        }
        String name = safeSegment(identifierValue) + "-" + origin + "-" + safeSegment(value);
        if (StringUtil.isNotBlank(jdkTarget)) {
            name += "-jdk" + safeSegment(jdkTarget.trim());
        }
        return name;
    }

    /**
     * 获取版本目录
     *
     * @param identifier 参数
     * @param source 来源
     * @param version 版本
     * @return 处理结果
     */
    public Path versionDir(String identifier, String source, String version) {
        return this.versionDir(identifier, source, version, null);
    }

    /**
     * 获取版本目录
     *
     * @param identifier 参数
     * @param source 来源
     * @param version 版本
     * @param jdkTarget jdk目标
     * @return 处理结果
     */
    public Path versionDir(String identifier, String source, String version, String jdkTarget) {
        Path dir = this.driversDir.resolve(
                versionDirName(identifier, source, version, jdkTarget)).normalize();
        if (!dir.startsWith(this.driversDir)) {
            throw new IllegalArgumentException("invalid driver version directory");
        }
        return dir;
    }

    /**
     * 内置驱动版本对应的目录。
     *
     * @param driver  驱动
     * @param source  来源
     * @param version 版本号
     * @return 目录
     */
    public Path versionDir(JdbcDriver driver, String source, String version) {
        if (driver == null) {
            throw new IllegalArgumentException("driver is required");
        }
        return this.versionDir(driver.getId(), source, version, driver.getJdkTarget());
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
        if (driver == null || version == null) {
            return null;
        }
        return this.versionDir(driver, version.getSource(), version.getVersion());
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
     * 写入本地或远程驱动版本的统一元数据。
     *
     * @param versionDir 版本目录
     * @param driver 参数
     * @param version 版本
     */
    public void writeMetadata(Path versionDir, JdbcDriver driver, JdbcDriverVersion version) {
        JSONObject root = new JSONObject();
        root.put("id", driver.getId());
        root.put("name", driver.getName());
        root.put("type", driver.getType());
        root.put("protocol", driver.getProtocol());
        if (StringUtil.isNotBlank(driver.getJdkTarget())) {
            root.put("jdkTarget", driver.getJdkTarget());
        }
        root.put("version", version.getVersion());
        root.put("coordinate", version.getCoordinate());
        root.put("driverClass", version.getDriverClass());
        root.put("source", version.getSource());
        root.put("jarFile", version.getJarFile());
        root.put("depFiles", version.getDepFiles());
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
     * 获取jar路径
     *
     * @param driver 参数
     * @return 处理结果
     */
    public Path jarPath(JdbcDriver driver) {
        if (driver == null) {
            return null;
        }
        JdbcDriverVersion active = driver.activeVersion();
        if (active == null) {
            return null;
        }
        List<Path> paths = this.jarPaths(active);
        return paths.isEmpty() ? null : paths.get(0);
    }

    /**
     * 获取jarPaths
     *
     * @param driver 参数
     * @return 结果集合
     */
    public List<Path> jarPaths(JdbcDriver driver) {
        if (driver == null) {
            return List.of();
        }
        JdbcDriverVersion active = driver.activeVersion();
        return active == null ? List.of() : this.jarPaths(active);
    }

    /**
     * 获取jarPaths
     *
     * @param version 版本
     * @return 结果集合
     */
    public List<Path> jarPaths(JdbcDriverVersion version) {
        if (version == null) {
            return List.of();
        }
        return this.jarFiles(this.customDir(version.getJarDir()));
    }

    /**
     * 获取custom目录
     *
     * @param driver 参数
     * @return 处理结果
     */
    public Path customDir(JdbcDriver driver) {
        if (driver == null) {
            return null;
        }
        JdbcDriverVersion active = driver.activeVersion();
        if (active != null) {
            return this.customDir(active.getJarDir());
        }
        return this.customDir(driver.getJarDir());
    }

    /**
     * 获取custom目录
     *
     * @param jarDir jar目录
     * @return 处理结果
     */
    public Path customDir(String jarDir) {
        if (StringUtil.isBlank(jarDir)) {
            return null;
        }
        Path dir = this.driversDir.resolve(jarDir).normalize();
        return dir.startsWith(this.driversDir) ? dir : null;
    }

    /**
     * 判断是否为Installed
     *
     * @param driver 参数
     * @return 是否满足条件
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
     * 主包和清单依赖是否全部完成。
     *
     * @param driver 参数
     * @param version 版本
     */
    public boolean isVersionInstalled(JdbcDriver driver, JdbcDriverVersion version) {
        if (driver == null || version == null) {
            return false;
        }
        Path dir = this.customDir(version.getJarDir());
        if (dir == null || this.jarFiles(dir).isEmpty()) {
            return false;
        }
        for (String fileName : version.getDepFiles()) {
            if (StringUtil.isBlank(fileName) || !Files.isRegularFile(dir.resolve(fileName))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 规范化版本
     *
     * @param version 版本
     * @return 结果字符串
     */
    public static String normalizeVersion(String version) {
        if (StringUtil.isBlank(version)) {
            return "";
        }
        Matcher matcher = VERSION_VALUE.matcher(version.trim());
        return matcher.find() ? matcher.group(1) : "";
    }

    /**
     * 读取InstalledVersions
     *
     * @param drivers 参数
     */
    private void readInstalledVersions(List<JdbcDriver> drivers) {
        Map<String, JdbcDriver> customDrivers = new HashMap<>();
        List<Path> dirs;
        try (Stream<Path> stream = Files.list(this.driversDir)) {
            dirs = stream.filter(Files::isDirectory)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("scan driver directories failed: " + ex.getMessage(), ex);
        }
        for (Path dir : dirs) {
            this.readVersionDirectory(drivers, customDrivers, dir);
        }
    }

    /**
     * 读取版本目录
     *
     * @param drivers 参数
     * @param customDrivers customDrivers
     * @param dir 目录
     */
    private void readVersionDirectory(List<JdbcDriver> drivers,
                                      Map<String, JdbcDriver> customDrivers, Path dir) {
        DirectoryIdentity identity = parseDirectoryName(dir.getFileName().toString());
        if (identity == null) {
            return;
        }
        JSONObject metadata = this.readMetadata(dir);
        if (metadata == null) {
            return;
        }
        List<Path> jars = this.jarFiles(dir);
        if (jars.isEmpty()) {
            return;
        }
        String source = metadata.getString("source");
        if (!JdbcDriverVersion.SOURCE_LOCAL.equals(source)
                && !JdbcDriverVersion.SOURCE_REMOTE.equals(source)) {
            source = identity.source();
        }
        String versionValue = normalizeVersion(metadata.getString("version"));
        if (StringUtil.isBlank(versionValue)) {
            versionValue = normalizeVersion(identity.version().replaceFirst("-jdk[^-]+$", ""));
        }
        if (StringUtil.isBlank(versionValue)) {
            versionValue = JdbcDriverVersion.UNKNOWN_VERSION;
        }
        String type = metadata.getString("type");
        if (StringUtil.isBlank(type)) {
            type = identity.identifier();
        }
        JdbcDriver driver;
        JdbcDriverVersion version = new JdbcDriverVersion();
        version.setVersion(versionValue);
        version.setJarDir(dir.getFileName().toString());
        version.setInstalledAt(this.lastModified(dir));
        version.setSource(source);
        if (JdbcDriverVersion.SOURCE_LOCAL.equals(source)) {
            String id = metadata.getString("id");
            if (StringUtil.isBlank(id)) {
                id = identity.identifier().startsWith("custom-")
                        ? identity.identifier()
                        : "custom-" + identity.identifier().toLowerCase(Locale.ROOT)
                        + "-" + safeSegment(versionValue);
            }
            driver = customDrivers.get(id);
            if (driver == null) {
                driver = JdbcDriverRegistry.findById(drivers, id);
            }
            if (driver == null) {
                driver = new JdbcDriver();
                driver.setId(id);
                driver.setName(StringUtil.isBlank(metadata.getString("name"))
                        ? type + " " + versionValue : metadata.getString("name"));
                driver.setType(type);
                driver.setProtocol(readProtocol(metadata));
                driver.setJdkTarget(metadata.getString("jdkTarget"));
                driver.setDriverClass(metadata.getString("driverClass"));
                driver.setUrlPatterns(JdbcDriverUtil.guessUrlPatterns(type));
                driver.setAutoDownload(false);
                driver.setVersionVerified(true);
                driver.setCustom(true);
                driver.setJarDir(dir.getFileName().toString());
                driver.setNotes(metadata.getString("notes"));
                drivers.add(driver);
                customDrivers.put(id, driver);
            }
            version.setDriverClass(StringUtil.isBlank(metadata.getString("driverClass"))
                    ? driver.getDriverClass() : metadata.getString("driverClass"));
            version.setNotes(metadata.getString("notes"));
        } else {
            String id = metadata.getString("id");
            if (StringUtil.isBlank(id)) {
                id = identity.identifier();
            }
            driver = JdbcDriverRegistry.findById(drivers, id);
            if (driver == null) {
                driver = this.matchBuiltIn(drivers, type, versionValue);
            }
            if (driver == null) {
                return;
            }
            version.setCoordinate(metadata.getString("coordinate"));
            version.setDriverClass(StringUtil.isBlank(metadata.getString("driverClass"))
                    ? driver.getDriverClass() : metadata.getString("driverClass"));
        }
        String main = metadata.getString("jarFile");
        if (StringUtil.isBlank(main)) {
            main = jars.get(0).getFileName().toString();
        }
        version.setJarFile(main);
        String mainName = main;
        JSONArray depFiles = metadata.getJSONArray("depFiles");
        if (depFiles != null && !depFiles.isEmpty()) {
            version.setDepFiles(depFiles.toList(String.class));
        } else {
            version.setDepFiles(jars.stream()
                    .map(path -> path.getFileName().toString())
                    .filter(name -> !name.equals(mainName))
                    .toList());
        }
        version.setInstalled(true);
        if (driver.findVersion(versionValue, source) == null) {
            driver.getVersions().add(version);
        }
    }

    /**
     * 匹配BuiltIn
     *
     * @param drivers 参数
     * @param type 类型
     * @param version 版本
     * @return 处理结果
     */
    private JdbcDriver matchBuiltIn(List<JdbcDriver> drivers, String type, String version) {
        JdbcDriver matched = null;
        int prefixLength = -1;
        for (JdbcDriver driver : drivers) {
            if (driver.isCustom() || !type.equalsIgnoreCase(driver.getType())) {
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

    /**
     * 执行deduplicateVersions处理
     *
     * @param driver 参数
     */
    private void deduplicateVersions(JdbcDriver driver) {
        Map<String, JdbcDriverVersion> versions = new LinkedHashMap<>();
        for (JdbcDriverVersion version : driver.getVersions()) {
            String key = version.getSource() + "@" + normalizeVersion(version.getVersion());
            versions.putIfAbsent(key, version);
        }
        driver.setVersions(new ArrayList<>(versions.values()));
    }

    /**
     * 读取Metadata
     *
     * @param dir 目录
     * @return 处理结果
     */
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

    /**
     * 读取Protocol
     *
     * @param metadata 参数
     * @return 结果字符串
     */
    private static String readProtocol(JSONObject metadata) {
        String protocol = metadata.getString("protocol");
        return StringUtil.isBlank(protocol) ? JdbcDriver.PROTOCOL_JDBC : protocol.trim();
    }

    /**
     * 获取lastModified
     *
     * @param dir 目录
     * @return 处理结果
     */
    private long lastModified(Path dir) {
        try {
            return Files.getLastModifiedTime(dir).toMillis();
        } catch (IOException ignored) {
            return System.currentTimeMillis();
        }
    }

    /**
     * 获取jarFiles
     *
     * @param dir 目录
     * @return 结果集合
     */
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

    /**
     * 确保目录
     */
    private void ensureDir() {
        try {
            Files.createDirectories(this.driversDir);
        } catch (IOException ex) {
            throw new IllegalStateException("create drivers directory failed: " + ex.getMessage(), ex);
        }
    }

    /**
     * 读取Seed
     *
     * @return 结果集合
     */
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

    /**
     * 读取Mirrors
     *
     * @param array 数组
     * @return 结果集合
     */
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
                result.add(new JdbcDriverMirror(
                        StringUtil.isBlank(mirror.name()) ? "mirror-" + (i + 1) : mirror.name(),
                        base, mirror.domestic()));
            } catch (Exception ex) {
                JulLog.debug("invalid driver mirror configuration", ex);
            }
        }
        return List.copyOf(result);
    }

    /**
     * 获取seed流
     *
     * @return 处理结果
     */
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

    /**
     * 解析目录名称
     *
     * @param dirName 目录名称
     * @return 处理结果
     */
    private static DirectoryIdentity parseDirectoryName(String dirName) {
        int local = dirName.lastIndexOf("-" + JdbcDriverVersion.SOURCE_LOCAL + "-");
        int remote = dirName.lastIndexOf("-" + JdbcDriverVersion.SOURCE_REMOTE + "-");
        int marker = Math.max(local, remote);
        if (marker <= 0) {
            return null;
        }
        String identifier = dirName.substring(0, marker);
        String source = local > remote ? JdbcDriverVersion.SOURCE_LOCAL : JdbcDriverVersion.SOURCE_REMOTE;
        String version = dirName.substring(marker + source.length() + 2);
        if (StringUtil.isBlank(identifier) || StringUtil.isBlank(version)) {
            return null;
        }
        return new DirectoryIdentity(identifier, source, version);
    }

    /**
     * 获取safe片段
     *
     * @param value 值
     * @return 结果字符串
     */
    private static String safeSegment(String value) {
        return value.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private record DirectoryIdentity(String identifier, String source, String version) {
    }
}

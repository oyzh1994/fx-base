package cn.oyzh.fx.db.driver;

import cn.oyzh.common.driver.DriverArtifactResolver;
import cn.oyzh.common.driver.DriverFiles;
import cn.oyzh.common.driver.DriverClassLoader;
import cn.oyzh.common.driver.DriverCoordinate;
import cn.oyzh.common.driver.DriverDownloader;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.ReflectUtil;
import cn.oyzh.common.util.StringUtil;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Driver;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * JDBC 驱动管理：按版本下载安装/卸载、本地导入、验证与隔离加载。
 *
 * <p>每个「驱动 ID + 版本」拥有独立 ClassLoader，同一协议的不同版本（含
 * 驱动类不同的 mysql5.x / mysql8.x）可同时存在并各自建立连接，互不干扰。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverManager {

    private static final Pattern SERVER_VERSION =
            Pattern.compile("\\d+(?:\\.\\d+)*");

    private final JdbcDriverRegistry registry;

    /**
     * 隔离加载器池：按「驱动 ID@来源@版本」复用，并按租约执行即时/延迟/定期回收。
     */
    private final JdbcDriverClassLoaderPool loaderPool;

    // 2026-12-16 类加载器回收策略改造：由 JdbcDriverClassLoaderPool 统一管理加载器缓存与租约计数，
    // 旧字段保留注释，不再参与运行时路径。
    // /**
    //  * 隔离加载器，按「驱动 ID@版本」缓存。
    //  */
    // private final Map<String, DriverClassLoader> loaders = new ConcurrentHashMap<>();

    // /**
    //  * 驱动版本的活动连接租约，与其他协议共用同一套计数规则。
    //  */
    // private final DriverLeaseTracker leases = new DriverLeaseTracker();

    /**
     * 驱动加载、租约和卸载互斥锁。
     */
    private final Object lifecycleLock = new Object();

    /**
     * 驱动桥接类需要随驱动一起加载的附加类路径。
     */
    private final List<URL> additionalClassPath = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * 必须由驱动 ClassLoader 先加载的应用桥接类。
     */
    private final Set<String> childFirstClasses = ConcurrentHashMap.newKeySet();

    /**
     * 父加载器有则优先父加载器的驱动 API 类（运行时编译源码时需与编译期同一份类）。
     */
    private final Set<String> sharedWithParentClasses = ConcurrentHashMap.newKeySet();

    /**
     * 构造JdbcDriverManager实例
     *
     * @param registry 参数
     */
    public JdbcDriverManager(JdbcDriverRegistry registry) {
        this(registry, new JdbcDriverClassLoaderPool());
    }

    /**
     * 使用指定隔离加载器池构造JdbcDriverManager实例。
     *
     * @param registry   驱动注册表
     * @param loaderPool 隔离加载器池，为 null 时使用默认配置
     */
    public JdbcDriverManager(JdbcDriverRegistry registry, JdbcDriverClassLoaderPool loaderPool) {
        if (registry == null) {
            throw new IllegalArgumentException("registry is required");
        }
        this.registry = registry;
        this.loaderPool = loaderPool == null ? new JdbcDriverClassLoaderPool() : loaderPool;
        Runtime.getRuntime().addShutdownHook(new Thread(this::closeAll, "jdbc-driver-cleanup"));
    }

    /**
     * 获取隔离加载器池。
     *
     * @return 隔离加载器池
     */
    public JdbcDriverClassLoaderPool loaderPool() {
        return this.loaderPool;
    }

    /**
     * 添加仅供驱动桥接类使用的类路径。
     *
     * @param url 类路径
     */
    public void addClassPath(URL url) {
        if (url != null && !this.additionalClassPath.contains(url)) {
            this.additionalClassPath.add(url);
        }
    }

    /**
     * 指定必须由驱动 ClassLoader 子优先加载的桥接类。
     *
     * @param className 类名
     */
    public void addChildFirstClass(String className) {
        if (StringUtil.isNotBlank(className)) {
            this.childFirstClasses.add(className);
        }
    }

    /**
     * 指定「父加载器有则优先父加载器」的驱动 API 类。
     *
     * <p>用于驱动在运行时编译用户 Java 源码的场景：编译期由系统 ClassLoader
     * 解析这些接口，运行时必须拿到同一份类，否则会抛 ClassCastException。
     * 父加载器没有对应类时仍回退到驱动自带的副本。</p>
     *
     * @param className 类名
     */
    public void addSharedWithParentClass(String className) {
        if (StringUtil.isNotBlank(className)) {
            this.sharedWithParentClasses.add(className);
        }
    }

    /**
     * 驱动列表（含安装状态与已安装版本）。
     *
     * @return 驱动列表
     */
    public List<JdbcDriver> list() {
        return this.registry.load();
    }

    /**
     * 根据文件名、驱动类和清单别名推断数据库类型。
     *
     * @param jarName     jar 文件名
     * @param driverClass 驱动类名
     * @return 数据库类型，无法识别时返回 CUSTOM
     */
    public String inferType(String jarName, String driverClass) {
        return JdbcDriverUtil.inferType(jarName, driverClass, this.list());
    }

    /**
     * 查询仓库中该版本线的全部可用版本（按版本号降序）。
     *
     * @param driver 驱动
     * @return 可用版本列表
     * @throws Exception 网络异常
     */
    public List<String> availableVersions(JdbcDriver driver) throws Exception {
        if (driver == null || StringUtil.isBlank(driver.getMaven())) {
            return List.of();
        }
        DriverCoordinate.Parsed parsed = DriverCoordinate.parse(driver.getMaven());
        if (parsed == null) {
            return List.of();
        }
        List<String> versions = new ArrayList<>(DriverDownloader.versions(
                this.registry.registryBase(), parsed.groupId(), parsed.artifactId(),
                this.registry.mirrors()));
        String prefix = driver.getVersionPrefix() == null ? "" : driver.getVersionPrefix().trim();
        if (!prefix.isEmpty()) {
            versions.removeIf(version -> !version.startsWith(prefix));
        }
        String minVersion = driver.getMinVersion();
        if (StringUtil.isNotBlank(minVersion)) {
            versions.removeIf(version -> JdbcDriverUtil.versionComparator()
                    .compare(version, minVersion) < 0);
        }
        String maxVersionExclusive = driver.getMaxVersionExclusive();
        if (StringUtil.isNotBlank(maxVersionExclusive)) {
            versions.removeIf(version -> JdbcDriverUtil.versionComparator()
                    .compare(version, maxVersionExclusive) >= 0);
        }
        versions.sort(JdbcDriverUtil.versionComparator().reversed());
        return versions;
    }

    /**
     * 下载安装驱动到最新版本（兼容旧调用）。
     *
     * @param driver   驱动
     * @param progress 进度回调，可为 null
     * @return 更新后的驱动
     * @throws Exception 下载、校验或加载失败
     */
    public JdbcDriver install(JdbcDriver driver, Consumer<String> progress) throws Exception {
        String version = this.resolveTargetVersion(driver);
        this.install(driver, version, progress);
        return JdbcDriverRegistry.findById(this.registry.load(), driver.getId());
    }

    /**
     * 下载安装指定版本；同协议已安装的其他版本保持不变。
     *
     * @param driver   驱动
     * @param version  版本号
     * @param progress 进度回调，可为 null
     * @return 已安装版本条目
     * @throws Exception 下载、校验或加载失败
     */
    public JdbcDriverVersion install(JdbcDriver driver, String version, Consumer<String> progress) throws Exception {
        if (driver == null || driver.isCustom() || !driver.isAutoDownload()
                || StringUtil.isBlank(driver.getMaven())) {
            throw new IllegalStateException("driver does not support auto download: "
                    + (driver == null ? "null" : driver.getId()));
        }
        if (StringUtil.isBlank(version)) {
            version = this.resolveTargetVersion(driver);
        }
        DriverCoordinate.Parsed parsed = DriverCoordinate.parse(driver.getMaven());
        if (parsed == null) {
            throw new IllegalArgumentException("invalid maven coordinate: " + driver.getMaven());
        }
        String coordinate = DriverCoordinate.withVersion(driver.getMaven(), version);
        if (StringUtil.isBlank(coordinate)) {
            throw new IllegalArgumentException("invalid target version: " + version);
        }
        String fileName = DriverCoordinate.jarFileName(coordinate);
        if (StringUtil.isBlank(fileName)) {
            throw new IllegalArgumentException("invalid jar file name: " + coordinate);
        }
        Path versionDir = this.registry.versionDir(
                driver, JdbcDriverVersion.SOURCE_REMOTE, version);
        Path parent = versionDir.getParent();
        if (parent == null) {
            throw new IOException("invalid driver version directory: " + versionDir);
        }
        this.ensureNoActiveConnections(driver.getId(), JdbcDriverVersion.SOURCE_REMOTE, version);
        Files.createDirectories(parent);
        Path staging = Files.createTempDirectory(parent, versionDir.getFileName() + ".install-");
        try {
            List<DriverArtifactResolver.ResolvedArtifact> dependencies =
                    DriverArtifactResolver.resolve(this.registry.registryBase(),
                            driver, version, coordinate, fileName, this.registry.mirrors());
            if (progress != null) {
                progress.accept("0%");
            }
            List<DriverArtifactResolver.ResolvedArtifact> artifacts = new ArrayList<>();
            artifacts.add(new DriverArtifactResolver.ResolvedArtifact(coordinate, true));
            artifacts.addAll(dependencies);
            List<String> installedDependencies = new ArrayList<>();
            for (int i = 0; i < artifacts.size(); i++) {
                DriverArtifactResolver.ResolvedArtifact artifact = artifacts.get(i);
                String artifactFile = DriverCoordinate.jarFileName(artifact.coordinate());
                Path stagedJar = DriverFiles.ensureUnder(staging, staging.resolve(artifactFile));
                int fileIndex = i;
                try {
                    DriverDownloader.download(this.registry.registryBase(), artifact.coordinate(),
                            stagedJar, this.registry.mirrors(), text ->
                                    reportOverallProgress(progress, fileIndex, artifacts.size(), text));
                    if (i > 0) {
                        installedDependencies.add(artifactFile);
                    }
                } catch (Exception ex) {
                    if (artifact.required()) {
                        throw ex;
                    }
                    JulLog.debug("optional driver artifact unavailable: "
                            + artifact.coordinate() + ", " + ex.getMessage());
                }
            }
            JdbcDriverVersion metadataVersion = new JdbcDriverVersion();
            metadataVersion.setVersion(version);
            metadataVersion.setCoordinate(coordinate);
            metadataVersion.setDriverClass(driver.getDriverClass());
            metadataVersion.setSource(JdbcDriverVersion.SOURCE_REMOTE);
            metadataVersion.setJarFile(fileName);
            metadataVersion.setDepFiles(installedDependencies);
            metadataVersion.setInstalledAt(System.currentTimeMillis());
            this.registry.writeMetadata(staging, driver, metadataVersion);
            synchronized (this.lifecycleLock) {
                // 下载过程中可能有新连接占住旧 loader，提交前再校验一次。
                this.ensureNoActiveConnections(driver.getId(), JdbcDriverVersion.SOURCE_REMOTE, version);
                this.closeLoaderByKey(this.loaderKey(
                        driver.getId(), JdbcDriverVersion.SOURCE_REMOTE, version));
                replaceDirectory(staging, versionDir);
                staging = null;
            }
        } finally {
            if (staging != null) {
                DriverFiles.deleteRecursively(staging);
            }
        }
        JdbcDriver stored = JdbcDriverRegistry.findById(this.registry.load(), driver.getId());
        if (stored == null) {
            throw new IllegalStateException("driver disappeared from registry: " + driver.getId());
        }
        JdbcDriverVersion installed = stored.findVersion(version, JdbcDriverVersion.SOURCE_REMOTE);
        if (installed == null) {
            throw new IllegalStateException("driver version was not detected after install: "
                    + driver.getId() + "@" + version);
        }
        if (progress != null) {
            progress.accept("100%");
        }
        return installed;
    }

    /**
     * 探测文件/目录中的 jar、驱动类与版本。
     *
     * @param path jar 文件或包含 jar 的目录
     * @return 探测结果
     * @throws Exception 路径不合法
     */
    public ProbeResult probe(Path path) throws Exception {
        return this.probe(path, null);
    }

    /**
     * 探测文件/目录，并优先使用指定驱动类所在的 jar 作为主驱动。
     *
     * @param path        jar 文件或包含 jar 的目录
     * @param driverClass 用户选择的驱动类，可为空
     * @return 探测结果
     * @throws Exception 路径不合法
     */
    public ProbeResult probe(Path path, String driverClass) throws Exception {
        if (path == null) {
            throw new IllegalArgumentException("path is required");
        }
        List<Path> jars = new ArrayList<>();
        if (Files.isDirectory(path)) {
            try (Stream<Path> stream = Files.list(path)) {
                stream.filter(item -> Files.isRegularFile(item)
                                && item.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                        .sorted(Comparator.comparing(item -> item.getFileName().toString()))
                        .forEach(jars::add);
            }
        } else if (Files.isRegularFile(path)
                && path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")) {
            jars.add(path);
        }
        if (jars.isEmpty()) {
            throw new IOException("no jar found in selected path");
        }
        Map<Path, List<String>> classesByJar = new LinkedHashMap<>();
        Set<Path> serviceJars = new LinkedHashSet<>();
        Set<String> classes = new LinkedHashSet<>();
        for (Path jar : jars) {
            List<String> found = JdbcDriverUtil.probeDriverClasses(jar);
            classesByJar.put(jar, found);
            if (!found.isEmpty()) {
                serviceJars.add(jar);
                classes.addAll(found);
            }
        }
        if (classes.isEmpty()) {
            for (Path jar : jars) {
                List<String> found = JdbcDriverUtil.scanDriverClasses(jar);
                classesByJar.put(jar, found);
                classes.addAll(found);
            }
        }
        Path mainJar = this.selectMainJar(jars, classesByJar, serviceJars, driverClass);
        return new ProbeResult(List.copyOf(jars), List.copyOf(classes),
                JdbcDriverUtil.readVersion(mainJar), mainJar);
    }

    /**
     * 查询MainJar
     *
     * @param jars 参数
     * @param classesByJar classesByJar
     * @param serviceJars serviceJars
     * @param driverClass driver类
     * @return 处理结果
     */
    private Path selectMainJar(List<Path> jars, Map<Path, List<String>> classesByJar,
                               Set<Path> serviceJars, String driverClass) {
        if (StringUtil.isNotBlank(driverClass)) {
            String target = driverClass.trim();
            for (Path jar : jars) {
                if (classesByJar.getOrDefault(jar, List.of()).contains(target)) {
                    return jar;
                }
            }
        }
        for (Path jar : jars) {
            if (serviceJars.contains(jar)) {
                return jar;
            }
        }
        for (Path jar : jars) {
            if (!classesByJar.getOrDefault(jar, List.of()).isEmpty()) {
                return jar;
            }
        }
        return jars.getFirst();
    }

    /**
     * 导入本地驱动（兼容旧调用，备注为空）。
     *
     * @param name        显示名称
     * @param path        jar 文件或目录
     * @param driverClass 实际驱动类
     * @param type      数据库类型
     * @return 导入后的驱动
     * @throws Exception 导入失败
     */
    public JdbcDriver importCustom(String name, Path path, String driverClass, String type) throws Exception {
        return this.importCustom(name, path, driverClass, type, "");
    }

    /**
     * 导入本地驱动（jar 文件或包含多个 jar 的目录）。
     *
     * @param name        用户填写的显示名称
     * @param path        jar 文件或目录
     * @param driverClass 实际驱动类
     * @param type      数据库类型
     * @param notes       用户备注
     * @return 导入后的驱动
     * @throws Exception 导入失败
     */
    public JdbcDriver importCustom(String name, Path path, String driverClass, String type, String notes) throws Exception {
        if (StringUtil.isBlank(driverClass)) {
            throw new IllegalArgumentException("driver class is required");
        }
        if (StringUtil.isBlank(type)) {
            throw new IllegalArgumentException("database type is required");
        }
        ProbeResult result = this.probe(path, driverClass);
        String typeValue = type.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        String versionValue = JdbcDriverRegistry.normalizeVersion(result.version());
        if (StringUtil.isBlank(versionValue)) {
            versionValue = JdbcDriverVersion.UNKNOWN_VERSION;
        }
        String id = "custom-" + typeValue.toLowerCase(Locale.ROOT) + "-"
                + versionValue.replaceAll("[^A-Za-z0-9._-]", "-");
        String jarDir = JdbcDriverRegistry.versionDirName(
                typeValue, JdbcDriverVersion.SOURCE_LOCAL, versionValue);
        Path targetDir = this.registry.versionDir(
                typeValue, JdbcDriverVersion.SOURCE_LOCAL, versionValue);
        Path parent = targetDir.getParent();
        if (parent == null) {
            throw new IOException("invalid driver version directory: " + targetDir);
        }
        this.ensureNoActiveConnections(id, JdbcDriverVersion.SOURCE_LOCAL, versionValue);
        Files.createDirectories(parent);
        JdbcDriver driver = new JdbcDriver();
        Path staging = Files.createTempDirectory(parent, targetDir.getFileName() + ".install-");
        try {
            for (Path jar : result.jars()) {
                Path target = DriverFiles.ensureUnder(
                        staging, staging.resolve(jar.getFileName().toString()));
                Files.copy(jar, target, StandardCopyOption.REPLACE_EXISTING);
            }
            String remark = notes == null ? "" : notes.trim();
            driver.setId(id);
            driver.setName(StringUtil.isBlank(name) ? typeValue : name.trim());
            driver.setType(typeValue);
            driver.setProtocols(List.of(JdbcDriver.PROTOCOL_JDBC));
            driver.setJarDir(jarDir);
            driver.setDriverClass(driverClass.trim());
            driver.setUrlPatterns(JdbcDriverUtil.guessUrlPatterns(typeValue));
            driver.setAutoDownload(false);
            driver.setVersionVerified(true);
            driver.setCustom(true);
            driver.setNotes(remark);
            JdbcDriverVersion version = new JdbcDriverVersion();
            version.setVersion(versionValue);
            version.setJarDir(jarDir);
            version.setDriverClass(driverClass.trim());
            version.setSource(JdbcDriverVersion.SOURCE_LOCAL);
            version.setNotes(remark);
            version.setJarFile(result.mainJar().getFileName().toString());
            version.setDepFiles(result.jars().stream()
                    .filter(jar -> !jar.equals(result.mainJar()))
                    .map(jar -> jar.getFileName().toString()).toList());
            version.setInstalledAt(System.currentTimeMillis());
            version.setInstalled(true);
            driver.getVersions().add(version);
            driver.setInstalled(true);
            driver.setCurrentVersion(versionValue);
            this.registry.writeMetadata(staging, driver, version);
            synchronized (this.lifecycleLock) {
                this.ensureNoActiveConnections(id, JdbcDriverVersion.SOURCE_LOCAL, versionValue);
                this.closeLoaderByKey(this.loaderKey(
                        id, JdbcDriverVersion.SOURCE_LOCAL, versionValue));
                replaceDirectory(staging, targetDir);
                staging = null;
            }
        } finally {
            if (staging != null) {
                DriverFiles.deleteRecursively(staging);
            }
        }
        JdbcDriver stored = JdbcDriverRegistry.findById(this.registry.load(), id);
        return stored == null ? driver : stored;
    }

    /**
     * 移除驱动的全部版本（兼容旧调用）。
     *
     * @param driver 驱动
     * @return 是否成功
     */
    public boolean remove(JdbcDriver driver) {
        if (driver == null) {
            return false;
        }
        String id = driver.getId();
        for (JdbcDriverVersion version : new ArrayList<>(driver.getVersions())) {
            if (this.activeConnectionCount(
                    id, version.getSource(), version.getVersion()) > 0) {
                return false;
            }
            if (!this.removeVersion(driver, version.getVersion(), version.getSource())) {
                return false;
            }
        }
        this.closeLoader(id);
        return true;
    }

    /**
     * 卸载指定版本，不影响同协议的其他版本。
     *
     * @param driver  驱动
     * @param version 版本号
     * @return 是否成功
     */
    public boolean removeVersion(JdbcDriver driver, String version) {
        JdbcDriverVersion current = driver == null ? null : driver.findVersion(version);
        return this.removeVersion(driver, version, current == null ? null : current.getSource());
    }

    /**
     * 按版本和来源卸载。
     *
     * @param driver  驱动
     * @param version 版本号
     * @param source  来源
     * @return 是否成功
     */
    public boolean removeVersion(JdbcDriver driver, String version, String source) {
        if (driver == null) {
            return false;
        }
        synchronized (this.lifecycleLock) {
            String id = driver.getId();
            JdbcDriver stored = JdbcDriverRegistry.findById(this.registry.load(), id);
            if (stored == null) {
                return false;
            }
            JdbcDriverVersion target = stored.findVersion(version, source);
            if (target == null || this.activeConnectionCount(id, source, version) > 0) {
                return false;
            }
            Path versionDir = this.registry.versionDir(stored, target);
            if (versionDir == null) {
                return false;
            }
            this.closeLoader(id, source, version);
            try {
                deleteDirectory(versionDir);
            } catch (IOException ex) {
                JulLog.debug("delete driver version directory failed: " + versionDir, ex);
                return false;
            }
            return true;
        }
    }

    /**
     * 查询驱动版本当前的活动连接数量。
     *
     * @param driverId 驱动 ID
     * @param source   来源
     * @param version  版本
     * @return 活动连接数量
     */
    public int activeConnectionCount(String driverId, String source, String version) {
        // 2026-12-16 改为查询加载器池租约计数，连接与验证租约统一由池管理。
        // return this.leases.count(this.loaderKey(driverId, source, version));
        return this.loaderPool.activeCount(this.loaderKey(driverId, source, version));
    }

    /**
     * 确认目标版本没有活动连接，避免覆盖时关闭仍被使用的 ClassLoader。
     *
     * @param driverId 驱动 ID
     * @param source   来源
     * @param version  版本号
     * @throws IOException 仍有活动连接
     */
    private void ensureNoActiveConnections(String driverId, String source, String version)
            throws IOException {
        int active = this.activeConnectionCount(driverId, source, version);
        if (active > 0) {
            throw new IOException("driver version has " + active + " active connection(s), "
                    + "close them before reinstall: " + driverId + "@" + version);
        }
    }

    /**
     * 用暂存目录整体替换版本目录，失败时恢复旧目录。
     *
     * @param source 暂存目录
     * @param target 目标版本目录
     * @throws IOException 替换失败
     */
    private static void replaceDirectory(Path source, Path target) throws IOException {
        Path parent = target.toAbsolutePath().normalize().getParent();
        if (parent == null) {
            throw new IOException("invalid driver version directory: " + target);
        }
        Files.createDirectories(parent);
        Path backup = null;
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            Path reserved = Files.createTempDirectory(parent, target.getFileName() + ".backup-");
            Files.delete(reserved);
            backup = reserved;
            DriverFiles.moveAtomic(target, backup);
        }
        try {
            DriverFiles.moveAtomic(source, target);
        } catch (IOException ex) {
            if (backup != null) {
                DriverFiles.moveAtomic(backup, target);
            }
            throw ex;
        }
        if (backup != null) {
            try {
                DriverFiles.deleteRecursively(backup);
            } catch (IOException ex) {
                JulLog.warn("clean replaced driver directory failed: " + backup, ex);
            }
        }
    }

    /**
     * 验证驱动类能否在隔离 ClassLoader 中加载（兼容旧调用）。
     *
     * @param driver 驱动
     * @return 验证结果
     */
    public VerifyResult verify(JdbcDriver driver) {
        return this.verify(driver, null);
    }

    /**
     * 验证指定版本的驱动类能否在隔离 ClassLoader 中加载。
     *
     * @param driver  驱动
     * @param version 版本号，为 null 时使用当前激活版本
     * @return 验证结果
     */
    public VerifyResult verify(JdbcDriver driver, String version) {
        return this.verify(driver, version, null);
    }

    /**
     * 验证指定来源的驱动版本。
     *
     * @param driver  驱动
     * @param version 版本号
     * @param source  来源
     * @return 验证结果
     */
    public VerifyResult verify(JdbcDriver driver, String version, String source) {
        if (driver == null) {
            return new VerifyResult(false, "driver is null");
        }
        JdbcDriverVersion target;
        try {
            target = this.requireVersion(driver, version, source);
        } catch (Exception ex) {
            return new VerifyResult(false, ex.getMessage());
        }
        String jdkError = JdbcDriverUtil.jdkCompatibilityError(driver);
        if (jdkError != null) {
            return new VerifyResult(false, jdkError);
        }
        if (!this.registry.isVersionInstalled(driver, target)) {
            return new VerifyResult(false, "jar missing: " + this.missingJars(driver, target));
        }
        JdbcDriverClassLoaderPool.Lease lease = null;
        DriverClassLoader loader = null;
        Thread thread = Thread.currentThread();
        ClassLoader previousContext = null;
        try {
            String key = this.loaderKey(driver.getId(), target.getSource(), target.getVersion());
            // 2026-12-16 验证也走加载器池租约：释放后按策略复用或延迟回收，避免每次验证新建加载器。
            // loader = this.newLoader(target);
            lease = this.loaderPool.acquire(key, () -> this.newLoader(target, key));
            loader = lease.loader();
            String driverClass = StringUtil.isBlank(target.getDriverClass())
                    ? driver.getDriverClass() : target.getDriverClass();
            previousContext = thread.getContextClassLoader();
            thread.setContextClassLoader(loader);
            Class<?> clazz = ReflectUtil.loadClass(driverClass, loader, true);
            Object instance = ReflectUtil.newInstance(clazz, new Class<?>[0]);
            if (!(instance instanceof Driver)) {
                return new VerifyResult(false, "not a java.sql.Driver: " + driverClass);
            }
            return new VerifyResult(true, clazz.getName());
        } catch (Throwable ex) {
            return new VerifyResult(false, JdbcDriverUtil.describe(ex));
        } finally {
            if (previousContext != null || loader != null) {
                thread.setContextClassLoader(previousContext);
            }
            // 2026-12-16 不再直接关闭加载器，归还池租约由回收策略决定关闭时机。
            // if (loader != null) {
            //     try {
            //         loader.close();
            //     } catch (IOException ignored) {
            //         // 关闭失败不影响验证结论
            //     }
            // }
            if (lease != null) {
                lease.close();
            }
        }
    }

    /**
     * 用隔离驱动创建连接，不经过 DriverManager（兼容旧调用）。
     *
     * @param driver 驱动
     * @param url    JDBC URL
     * @param props  连接属性
     * @return 连接
     * @throws Exception 加载或连接失败
     */
    public Connection connect(JdbcDriver driver, String url, Properties props) throws Exception {
        return this.connect(driver, null, url, props);
    }

    /**
     * 用指定版本的隔离驱动创建连接，不经过 DriverManager。
     * 不同版本使用不同 ClassLoader，保证 mysql5.x 与 mysql8.x 等驱动共存。
     *
     * @param driver  驱动
     * @param version 版本号，为 null 时使用当前激活版本
     * @param url     JDBC URL
     * @param props   连接属性
     * @return 连接
     * @throws Exception 加载或连接失败
     */
    public Connection connect(JdbcDriver driver, String version, String url, Properties props) throws Exception {
        return this.connect(driver, version, null, url, props);
    }

    /**
     * 使用指定版本与来源的隔离驱动创建连接。
     *
     * @param driver  驱动
     * @param version 版本号
     * @param source  来源
     * @param url     JDBC URL
     * @param props   连接属性
     * @return 连接
     * @throws Exception 加载或连接失败
     */
    public Connection connect(JdbcDriver driver, String version, String source,
                              String url, Properties props) throws Exception {
        JdbcDriverVersion target = this.requireVersion(driver, version, source);
        String key = this.loaderKey(driver.getId(), target.getSource(), target.getVersion());
        JdbcDriverClassLoaderPool.Lease lease;
        synchronized (this.lifecycleLock) {
            String jdkError = JdbcDriverUtil.jdkCompatibilityError(driver);
            if (jdkError != null) {
                throw new IOException(jdkError);
            }
            if (!this.registry.isVersionInstalled(driver, target)) {
                throw new IOException("driver version is not installed: "
                        + driver.getId() + "@" + target.getVersion());
            }
            // 2026-12-16 改由加载器池统一复用/创建并持有租约，替换旧的显式缓存与租约计数。
            // loader = this.loaders.get(key);
            // if (loader == null) {
            //     loader = this.loaders.get(key);
            //     if (loader == null) {
            //         loader = this.newLoader(target);
            //         this.loaders.put(key, loader);
            //     }
            // }
            // this.acquireLease(key);
            lease = this.loaderPool.acquire(key, () -> this.newLoader(target, key));
        }
        String driverClass = StringUtil.isBlank(target.getDriverClass())
                ? driver.getDriverClass() : target.getDriverClass();
        Thread thread = Thread.currentThread();
        ClassLoader previousContext = thread.getContextClassLoader();
        Connection connection = null;
        boolean handedOff = false;
        try {
            DriverClassLoader loader = lease.loader();
            thread.setContextClassLoader(loader);
            Class<?> clazz = ReflectUtil.loadClass(driverClass, loader, true);
            Object instance = ReflectUtil.newInstance(clazz, new Class<?>[0]);
            if (!(instance instanceof Driver jdbcDriver)) {
                throw new IOException("not a java.sql.Driver: " + driverClass);
            }
            if (!jdbcDriver.acceptsURL(url)) {
                throw new IOException("driver does not accept URL: " + url);
            }
            connection = jdbcDriver.connect(url, props == null ? new Properties() : props);
            if (connection == null) {
                return null;
            }
            JdbcConnectionInfo connectionInfo =
                    this.inspectConnection(connection, driver, target);
            JdbcDriverConnection managed = JdbcDriverConnectionProxy.wrap(
                    connection, connectionInfo, lease::close);
            handedOff = true;
            return managed;
        } catch (Exception | Error ex) {
            closeConnectionQuietly(connection);
            throw ex;
        } finally {
            thread.setContextClassLoader(previousContext);
            if (!handedOff) {
                // 2026-12-16 释放连接改为关闭租约，由加载器池计数并触发回收策略。
                // this.releaseLease(key);
                lease.close();
            }
        }
    }

    /**
     * 按驱动 ID 与版本建立连接，便于连接层按实际驱动条目选择版本。
     *
     * @param driverId 驱动 ID
     * @param version  版本号，为 null 时使用当前激活版本
     * @param url      JDBC URL
     * @param props    连接属性
     * @return 连接
     * @throws Exception 驱动不存在或连接失败
     */
    public Connection connect(String driverId, String version, String url, Properties props) throws Exception {
        return this.connect(driverId, version, null, url, props);
    }

    /**
     * 按驱动 ID、版本和来源建立连接。
     *
     * @param driverId 驱动 ID
     * @param version  版本号
     * @param source   来源
     * @param url      JDBC URL
     * @param props    连接属性
     * @return 连接
     * @throws Exception 驱动不存在或连接失败
     */
    public Connection connect(String driverId, String version, String source,
                              String url, Properties props) throws Exception {
        JdbcDriver driver = JdbcDriverRegistry.findById(this.list(), driverId);
        if (driver == null) {
            throw new IOException("driver not found: " + driverId);
        }
        return this.connect(driver, version, source, url, props);
    }

    /**
     * 查询仓库中该驱动版本线的最新版本。
     *
     * @param driver 驱动
     * @return 最新版本，无法获取返回 null
     * @throws Exception 网络异常
     */
    public String latestVersion(JdbcDriver driver) throws Exception {
        if (driver == null || StringUtil.isBlank(driver.getMaven())) {
            return null;
        }
        DriverCoordinate.Parsed parsed = DriverCoordinate.parse(driver.getMaven());
        if (parsed == null) {
            return null;
        }
        return DriverDownloader.latestVersion(this.registry.registryBase(),
                parsed.groupId(), parsed.artifactId(), this.registry.mirrors(),
                driver.getVersionPrefix());
    }

    /**
     * 按 JDBC URL 查找可用驱动（同一协议可能返回 mysql5.x / mysql8.x 等多个条目）。
     *
     * @param url JDBC URL
     * @return 匹配的驱动列表
     */
    public List<JdbcDriver> matchDrivers(String url) {
        List<JdbcDriver> matched = new ArrayList<>();
        if (StringUtil.isBlank(url)) {
            return matched;
        }
        for (JdbcDriver driver : this.list()) {
            if (JdbcDriverUtil.matchesUrl(driver, url)) {
                matched.add(driver);
            }
        }
        return matched;
    }

    /**
     * 获取托管连接的驱动和服务端诊断信息。
     *
     * @param connection 连接
     * @return 诊断信息，非托管连接返回 null
     */
    public static JdbcConnectionInfo connectionInfo(Connection connection) {
        if (connection instanceof JdbcDriverConnection managed) {
            return managed.getConnectionInfo();
        }
        if (connection == null) {
            return null;
        }
        try {
            return connection.unwrap(JdbcDriverConnection.class).getConnectionInfo();
        } catch (Exception ignored) {
            // 非托管或包装器不支持时返回 null
        }
        return null;
    }

    /**
     * 关闭所有驱动 ClassLoader。
     */
    public void closeAll() {
        synchronized (this.lifecycleLock) {
            // 2026-12-16 改为遍历加载器池键，退役并关闭空闲加载器。
            // for (String key : List.copyOf(this.loaders.keySet())) {
            for (String key : this.loaderPool.keys()) {
                this.closeLoaderByKey(key);
            }
        }
    }

    /**
     * 校验版本
     *
     * @param driver 参数
     * @param version 版本
     * @param source 来源
     * @return 处理结果
     * @throws IOException 异常
     */
    private JdbcDriverVersion requireVersion(JdbcDriver driver, String version, String source) throws IOException {
        if (driver == null) {
            throw new IOException("driver is null");
        }
        JdbcDriverVersion target;
        if (StringUtil.isBlank(version)) {
            target = StringUtil.isBlank(source)
                    ? driver.activeVersion() : driver.findVersion(null, source);
        } else {
            target = StringUtil.isBlank(source)
                    ? driver.findVersion(version) : driver.findVersion(version, source);
            if (target == null) {
                throw new IOException("driver version is not installed: " + driver.getId() + "@" + version);
            }
        }
        if (target == null) {
            throw new IOException("driver has no installed version: " + driver.getId());
        }
        return target;
    }

    /**
     * 获取inspect连接
     *
     * @param connection 连接
     * @param driver 参数
     * @param version 版本
     * @return 处理结果
     */
    private JdbcConnectionInfo inspectConnection(Connection connection,
                                                  JdbcDriver driver,
                                                  JdbcDriverVersion version) {
        String productName = "";
        String productVersion = "";
        String warning = "";
        boolean compatible = true;
        try {
            DatabaseMetaData metadata = connection.getMetaData();
            productName = StringUtil.blankToDefault(metadata.getDatabaseProductName(), "");
            productVersion = StringUtil.blankToDefault(metadata.getDatabaseProductVersion(), "");
            String comparableVersion = comparableServerVersion(productVersion);
            String min = driver.getServerVersionMin();
            String max = driver.getServerVersionMaxExclusive();
            if (StringUtil.isNotBlank(min) || StringUtil.isNotBlank(max)) {
                if (StringUtil.isBlank(comparableVersion)) {
                    compatible = false;
                    warning = "unable to determine database server version";
                } else if (StringUtil.isNotBlank(min)
                        && JdbcDriverUtil.versionComparator().compare(comparableVersion, min) < 0) {
                    compatible = false;
                    warning = "database server version " + productVersion
                            + " is below required minimum " + min;
                } else if (StringUtil.isNotBlank(max)
                        && JdbcDriverUtil.versionComparator().compare(comparableVersion, max) >= 0) {
                    compatible = false;
                    warning = "database server version " + productVersion
                            + " is not below exclusive maximum " + max;
                }
            }
        } catch (Exception ex) {
            compatible = StringUtil.isBlank(driver.getServerVersionMin())
                    && StringUtil.isBlank(driver.getServerVersionMaxExclusive());
            warning = "unable to read database server version: "
                    + JdbcDriverUtil.describe(ex);
        }
        if (StringUtil.isNotBlank(warning)) {
            JulLog.warn("JDBC connection diagnostic: driver={}@{} product={} version={} warning={}",
                    driver.getId(), version.getVersion(), productName, productVersion, warning);
        } else {
            JulLog.info("JDBC connection: driver={}@{} product={} version={}",
                    driver.getId(), version.getVersion(), productName, productVersion);
        }
        return new JdbcConnectionInfo(driver.getId(), version.getVersion(),
                productName, productVersion,
                driver.getServerVersionMin(), driver.getServerVersionMaxExclusive(),
                compatible, warning);
    }

    /**
     * 获取comparable服务端版本
     *
     * @param version 版本
     * @return 结果字符串
     */
    private static String comparableServerVersion(String version) {
        if (StringUtil.isBlank(version)) {
            return "";
        }
        Matcher matcher = SERVER_VERSION.matcher(version);
        return matcher.find() ? matcher.group() : "";
    }

    // 2026-12-16 类加载器回收策略改造：租约获取/释放已内聚到 JdbcDriverClassLoaderPool，
    // 旧独立计数方法保留注释，不再参与运行时路径。
    // /**
    //  * 执行acquireLease处理
    //  *
    //  * @param key 键
    //  */
    // private void acquireLease(String key) {
    //     this.leases.acquire(key);
    // }

    // /**
    //  * 释放Lease
    //  *
    //  * @param key 键
    //  */
    // private void releaseLease(String key) {
    //     this.leases.release(key);
    // }

    /**
     * 关闭连接Quietly
     *
     * @param connection 连接
     */
    private static void closeConnectionQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (Exception ignored) {
            // 连接创建失败后的清理不再覆盖原始异常
        }
    }

    /**
     * 解析目标版本
     *
     * @param driver 参数
     * @return 结果字符串
     * @throws Exception 异常
     */
    private String resolveTargetVersion(JdbcDriver driver) throws Exception {
        String target = driver.getLatestVersion();
        DriverCoordinate.Parsed parsed = DriverCoordinate.parse(driver.getMaven());
        if (parsed != null) {
            try {
                String remote = DriverDownloader.latestVersion(this.registry.registryBase(),
                        parsed.groupId(), parsed.artifactId(), this.registry.mirrors(),
                        driver.getVersionPrefix());
                if (!StringUtil.isBlank(remote)
                        && (StringUtil.isBlank(target)
                        || JdbcDriverUtil.versionComparator().compare(remote, target) > 0)) {
                    target = remote;
                }
            } catch (Exception ex) {
                JulLog.debug("latest driver version unavailable: " + ex.getMessage());
            }
            if (StringUtil.isBlank(target)) {
                target = parsed.version();
            }
        }
        return target;
    }

    /**
     * 关闭Loader
     *
     * @param driverId driver标识
     */
    private void closeLoader(String driverId) {
        if (driverId == null) {
            return;
        }
        synchronized (this.lifecycleLock) {
            String prefix = driverId + "@";
            // 2026-12-16 改为遍历加载器池键，退役该驱动的全部版本加载器。
            // for (String key : List.copyOf(this.loaders.keySet())) {
            for (String key : this.loaderPool.keys()) {
                if (key.equals(driverId) || key.startsWith(prefix)) {
                    this.closeLoaderByKey(key);
                }
            }
        }
    }

    /**
     * 关闭Loader
     *
     * @param driverId driver标识
     * @param source 来源
     * @param version 版本
     */
    private void closeLoader(String driverId, String source, String version) {
        synchronized (this.lifecycleLock) {
            this.closeLoaderByKey(this.loaderKey(driverId, source, version));
        }
    }

    /**
     * 获取loader键
     *
     * @param driverId driver标识
     * @param source 来源
     * @param version 版本
     * @return 结果字符串
     */
    private String loaderKey(String driverId, String source, String version) {
        if (StringUtil.isBlank(driverId)) {
            return "unknown@" + source + "@" + (version == null ? "" : version);
        }
        return driverId + "@" + source + "@" + (version == null ? "" : version);
    }

    /**
     * 关闭LoaderBy键
     *
     * @param key 键
     */
    private void closeLoaderByKey(String key) {
        if (key == null) {
            return;
        }
        // 2026-12-16 改由加载器池统一即时退役：有活动租约时跳过，空闲时关闭并移除强引用。
        // if (this.leases.count(key) > 0) {
        //     JulLog.debug("skip closing driver classloader with active connections: " + key);
        //     return;
        // }
        // DriverClassLoader loader = this.loaders.remove(key);
        // if (loader == null) {
        //     return;
        // }
        // try {
        //     loader.close();
        // } catch (IOException ex) {
        //     JulLog.debug("close driver classloader failed: " + key, ex);
        // }
        this.loaderPool.retire(key);
    }

    /**
     * 创建Loader
     *
     * @param version 版本
     * @param key     加载器键
     * @return 受管加载器
     * @throws IOException 异常
     */
    private ManagedDriverClassLoader newLoader(JdbcDriverVersion version, String key) throws IOException {
        List<Path> paths = this.registry.jarPaths(version);
        if (paths.isEmpty()) {
            throw new IOException("no jar configured for driver version: " + version.displayVersion());
        }
        URL[] urls = new URL[paths.size() + this.additionalClassPath.size()];
        for (int i = 0; i < paths.size(); i++) {
            Path path = paths.get(i);
            if (!Files.isRegularFile(path)) {
                throw new IOException("missing jar: " + path.getFileName());
            }
            urls[i] = path.toUri().toURL();
        }
        for (int i = 0; i < this.additionalClassPath.size(); i++) {
            urls[paths.size() + i] = this.additionalClassPath.get(i);
        }
        // 2026-12-16 改为受管加载器：关闭前注销 DriverManager 驱动并执行清理钩子，由池统一回收。
        // return new DriverClassLoader(urls, this.childFirstClasses, this.sharedWithParentClasses);
        return new ManagedDriverClassLoader(key, urls,
                this.childFirstClasses, this.sharedWithParentClasses);
    }

    /**
     * 获取missingJars
     *
     * @param driver 参数
     * @param version 版本
     * @return 结果字符串
     */
    private String missingJars(JdbcDriver driver, JdbcDriverVersion version) {
        List<String> missing = new ArrayList<>();
        Path dir = this.registry.versionDir(driver, version);
        if (dir != null) {
            for (String fileName : version.getDepFiles()) {
                if (!StringUtil.isBlank(fileName) && !Files.isRegularFile(dir.resolve(fileName))) {
                    missing.add(fileName);
                }
            }
        }
        if (missing.isEmpty()) {
            missing.add("main or companion jars");
        }
        return String.join(", ", missing);
    }

    /**
     * 报告OverallProgress
     *
     * @param progress 参数
     * @param fileIndex 文件索引
     * @param fileCount 文件数量
     * @param fileProgressText 文件Progress文本
     */
    private static void reportOverallProgress(Consumer<String> progress, int fileIndex,
                                              int fileCount, String fileProgressText) {
        if (progress == null) {
            return;
        }
        double fileProgress = parseProgress(fileProgressText);
        double overall = fileCount <= 0 ? 0
                : (fileIndex + fileProgress) / fileCount;
        int percent = Math.min(99, (int) Math.round(overall * 100));
        progress.accept(percent + "%");
    }

    /**
     * 解析Progress
     *
     * @param text 文本
     * @return 处理结果
     */
    private static double parseProgress(String text) {
        if (StringUtil.isBlank(text)) {
            return 0;
        }
        String value = text.trim();
        if (value.endsWith("%")) {
            value = value.substring(0, value.length() - 1);
        }
        try {
            return Math.max(0, Math.min(100, Double.parseDouble(value))) / 100;
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * 删除目录
     *
     * @param dir 目录
     * @throws IOException 异常
     */
    private static void deleteDirectory(Path dir) throws IOException {
        try (Stream<Path> walk = Files.walk(dir)) {
            List<Path> paths = walk.sorted(Comparator.reverseOrder()).toList();
            for (Path path : paths) {
                Files.deleteIfExists(path);
            }
        }
    }

    /**
     * 探测结果。
     *
     * @param jars          jar 路径列表
     * @param driverClasses 驱动类列表
     * @param version       版本
     * @param mainJar       主驱动 jar
     */
    public record ProbeResult(List<Path> jars, List<String> driverClasses,
                              String version, Path mainJar) {
    }

    /**
     * 验证结果。
     *
     * @param success 是否成功
     * @param message 说明
     */
    public record VerifyResult(boolean success, String message) {
    }

}

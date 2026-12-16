package cn.oyzh.fx.db.driver;

import cn.oyzh.common.driver.DriverArtifact;
import cn.oyzh.common.driver.DriverDefinition;
import cn.oyzh.common.driver.DriverProtocol;

import java.util.ArrayList;
import java.util.List;

/**
 * JDBC 驱动描述（同一数据库协议的一个版本线）。
 *
 * <p>{@code versions} 保存该版本线下已安装的多个版本，每个版本拥有独立 jar
 * 与 ClassLoader。{@code latestVersion} 是清单声明的默认版本，安装时可选择
 * 仓库中的任意可用版本。{@code transient} 字段为运行时状态，不写入元数据文件。</p>
 *
 * <p>通用的「解析依赖、下载制品、写元数据」流程在 base-common 的
 * {@link cn.oyzh.common.driver.DriverDefinition} 中声明，本类只补充 JDBC 专有字段
 * （数据库类型、URL 模板、驱动类、服务端版本区间等）。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriver implements DriverDefinition {

    /**
     * JDBC 驱动协议。
     */
    public static final String PROTOCOL_JDBC = DriverProtocol.JDBC.id();

    /**
     * 驱动唯一标识，形如 mysql-9。
     */
    private String id;

    /**
     * 用户显示名称，内置驱动可为空（由数据库类型与版本推导）。
     */
    private String name;

    /**
     * 数据库类型，大写下划线。
     */
    private String type;

    /**
     * 驱动服务的协议列表，JDBC 驱动固定为 {@code jdbc}。
     */
    private List<String> protocols = new ArrayList<>(List.of(PROTOCOL_JDBC));

    /**
     * 驱动标签列表，用于标识驱动声明上的附加属性（例如 compat 表示兼容驱动）；
     * 为空表示标准（专属）驱动。
     */
    private List<String> tags = new ArrayList<>();

    /**
     * 驱动要求的 JDK 主版本；为空表示跟随驱动制品默认目标版本。
     */
    private String jdkTarget;

    /**
     * Maven 坐标 groupId:artifactId:version，可带 @classifier；本地驱动为 null。
     */
    private String maven;

    /**
     * 可选依赖描述 POM 坐标；为空时使用 {@link #maven} 对应 POM。
     */
    private String dependencyPom;

    /**
     * 附加依赖解析模式，默认 {@link #DEPENDENCY_MODE_POM}。
     */
    private String dependencyMode = DEPENDENCY_MODE_POM;

    /**
     * declared 模式下显式声明的附加驱动制品。
     */
    private List<DriverArtifact> artifacts = new ArrayList<>();

    /**
     * 落到 drivers 目录的文件名。
     */
    private String jarFile;

    /**
     * 本地驱动 jar 所在子目录（相对 drivers 目录），可包含多个 jar。
     */
    private String jarDir;

    /**
     * java.sql.Driver 实现类全限定名。
     */
    private String driverClass;

    /**
     * JDBC URL 模板或 URL 前缀，同一驱动可有多个匹配规则。
     */
    private List<String> urlPatterns = new ArrayList<>();

    /**
     * 类型别名，用于导入识别和搜索。
     */
    private List<String> aliases = new ArrayList<>();

    /**
     * 是否为当前数据库类型的默认驱动。
     */
    private boolean defaultDriver;

    /**
     * 支持的最低数据库服务端版本。
     */
    private String serverVersionMin;

    /**
     * 支持的最高数据库服务端版本，不包含该版本。
     */
    private String serverVersionMaxExclusive;

    /**
     * 默认端口，文件型库为 null。
     */
    private Integer defaultPort;

    /**
     * 许可证标识。
     */
    private String license;

    /**
     * 是否允许客户端从仓库下载。
     */
    private boolean autoDownload;

    /**
     * 标注待核验的版本，下载时会先联网确认坐标可用。
     */
    private boolean versionVerified = true;

    /**
     * 是否为用户手动导入的驱动。
     */
    private boolean custom;

    /**
     * 该版本线已安装的版本列表，允许多版本共存。
     */
    private List<JdbcDriverVersion> versions = new ArrayList<>();

    /**
     * 目标版本（最新版本）。
     */
    private String latestVersion;

    /**
     * 允许升级的版本线前缀，例如 h2 2.5.x 固定为 2.5.。
     */
    private String versionPrefix;

    /**
     * 允许的最低版本，用于表示连续的新版本线，例如 MySQL 6 或更高版本。
     */
    private String minVersion;

    /**
     * 允许的最高版本（不包含），用于兼容性分裂前的旧版本线。
     */
    private String maxVersionExclusive;

    /**
     * 备注。
     */
    private String notes;

    /**
     * 主 jar 与全部依赖是否均已就位。
     */
    private transient boolean installed;

    /**
     * 已安装 jar 中读取到的实际版本。
     */
    private transient String currentVersion;

    /**
     * 验证或安装时的错误提示。
     */
    private transient String error;

    /**
     * 获取标识
     *
     * @return 获取到的标识
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * 设置标识
     *
     * @param id 标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取名称
     *
     * @return 获取到的名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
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
     * 设置类型
     *
     * @param type 类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 获取协议列表
     *
     * @return 获取到的协议列表
     */
    @Override
    public List<String> getProtocols() {
        if (this.protocols == null) {
            this.protocols = new ArrayList<>();
        }
        return this.protocols;
    }

    /**
     * 设置协议列表
     *
     * @param protocols 协议列表
     */
    public void setProtocols(List<String> protocols) {
        this.protocols = protocols == null ? new ArrayList<>() : new ArrayList<>(protocols);
    }

    /**
     * 获取标签列表。
     *
     * @return 标签列表
     */
    public List<String> getTags() {
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        return this.tags;
    }

    /**
     * 设置标签列表。
     *
     * @param tags 标签列表
     */
    public void setTags(List<String> tags) {
        this.tags = tags == null ? new ArrayList<>() : new ArrayList<>(tags);
    }

    /**
     * 是否包含指定标签。
     *
     * @param tag 标签
     * @return 包含返回 true
     */
    public boolean hasTag(String tag) {
        if (tag == null) {
            return false;
        }
        for (String value : this.getTags()) {
            if (tag.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取Jdk目标
     *
     * @return 获取到的Jdk目标
     */
    @Override
    public String getJdkTarget() {
        return jdkTarget;
    }

    /**
     * 设置Jdk目标
     *
     * @param jdkTarget jdk目标
     */
    public void setJdkTarget(String jdkTarget) {
        this.jdkTarget = jdkTarget;
    }

    /**
     * 获取Maven
     *
     * @return 获取到的Maven
     */
    @Override
    public String getMaven() {
        return maven;
    }

    /**
     * 设置Maven
     *
     * @param maven 参数
     */
    public void setMaven(String maven) {
        this.maven = maven;
    }

    /**
     * 获取DependencyPom
     *
     * @return 获取到的DependencyPom
     */
    @Override
    public String getDependencyPom() {
        return dependencyPom;
    }

    /**
     * 设置DependencyPom
     *
     * @param dependencyPom dependencyPom
     */
    public void setDependencyPom(String dependencyPom) {
        this.dependencyPom = dependencyPom;
    }

    /**
     * 获取Dependency模式
     *
     * @return 获取到的Dependency模式
     */
    @Override
    public String getDependencyMode() {
        return dependencyMode;
    }

    /**
     * 设置Dependency模式
     *
     * @param dependencyMode dependency模式
     */
    public void setDependencyMode(String dependencyMode) {
        this.dependencyMode = dependencyMode;
    }

    /**
     * 获取Artifacts
     *
     * @return 获取到的Artifacts
     */
    @Override
    public List<DriverArtifact> getArtifacts() {
        if (this.artifacts == null) {
            this.artifacts = new ArrayList<>();
        }
        return this.artifacts;
    }

    /**
     * 设置Artifacts
     *
     * @param artifacts 参数
     */
    public void setArtifacts(List<DriverArtifact> artifacts) {
        this.artifacts = artifacts == null
                ? new ArrayList<>() : new ArrayList<>(artifacts);
    }

    /**
     * 获取Jar文件
     *
     * @return 获取到的Jar文件
     */
    public String getJarFile() {
        return jarFile;
    }

    /**
     * 设置Jar文件
     *
     * @param jarFile jar文件
     */
    public void setJarFile(String jarFile) {
        this.jarFile = jarFile;
    }

    /**
     * 获取Jar目录
     *
     * @return 获取到的Jar目录
     */
    public String getJarDir() {
        return jarDir;
    }

    /**
     * 设置Jar目录
     *
     * @param jarDir jar目录
     */
    public void setJarDir(String jarDir) {
        this.jarDir = jarDir;
    }

    /**
     * 获取Driver类
     *
     * @return 获取到的Driver类
     */
    public String getDriverClass() {
        return driverClass;
    }

    /**
     * 设置Driver类
     *
     * @param driverClass driver类
     */
    public void setDriverClass(String driverClass) {
        this.driverClass = driverClass;
    }

    /**
     * 获取URLPatterns
     *
     * @return 获取到的URLPatterns
     */
    public List<String> getUrlPatterns() {
        if (this.urlPatterns == null) {
            this.urlPatterns = new ArrayList<>();
        }
        return this.urlPatterns;
    }

    /**
     * 设置URLPatterns
     *
     * @param urlPatterns URLPatterns
     */
    public void setUrlPatterns(List<String> urlPatterns) {
        this.urlPatterns = urlPatterns == null ? new ArrayList<>() : new ArrayList<>(urlPatterns);
    }

    /**
     * 获取Aliases
     *
     * @return 获取到的Aliases
     */
    public List<String> getAliases() {
        if (this.aliases == null) {
            this.aliases = new ArrayList<>();
        }
        return this.aliases;
    }

    /**
     * 设置Aliases
     *
     * @param aliases 参数
     */
    public void setAliases(List<String> aliases) {
        this.aliases = aliases == null ? new ArrayList<>() : new ArrayList<>(aliases);
    }

    /**
     * 判断是否为默认值
     *
     * @return 是否满足条件
     */
    public boolean isDefault() {
        return defaultDriver;
    }

    /**
     * 设置默认值
     *
     * @param defaultDriver 默认值Driver
     */
    public void setDefault(boolean defaultDriver) {
        this.defaultDriver = defaultDriver;
    }

    /**
     * 获取服务端版本最小值
     *
     * @return 获取到的服务端版本最小值
     */
    public String getServerVersionMin() {
        return serverVersionMin;
    }

    /**
     * 设置服务端版本最小值
     *
     * @param serverVersionMin 服务端版本最小值
     */
    public void setServerVersionMin(String serverVersionMin) {
        this.serverVersionMin = serverVersionMin;
    }

    /**
     * 获取服务端版本最大值Exclusive
     *
     * @return 获取到的服务端版本最大值Exclusive
     */
    public String getServerVersionMaxExclusive() {
        return serverVersionMaxExclusive;
    }

    /**
     * 设置服务端版本最大值Exclusive
     *
     * @param serverVersionMaxExclusive 服务端版本最大值Exclusive
     */
    public void setServerVersionMaxExclusive(String serverVersionMaxExclusive) {
        this.serverVersionMaxExclusive = serverVersionMaxExclusive;
    }

    /**
     * 获取默认值端口
     *
     * @return 获取到的默认值端口
     */
    public Integer getDefaultPort() {
        return defaultPort;
    }

    /**
     * 设置默认值端口
     *
     * @param defaultPort 默认值端口
     */
    public void setDefaultPort(Integer defaultPort) {
        this.defaultPort = defaultPort;
    }

    /**
     * 获取License
     *
     * @return 获取到的License
     */
    public String getLicense() {
        return license;
    }

    /**
     * 设置License
     *
     * @param license 参数
     */
    public void setLicense(String license) {
        this.license = license;
    }

    /**
     * 判断是否为Auto下载
     *
     * @return 是否满足条件
     */
    public boolean isAutoDownload() {
        return autoDownload;
    }

    /**
     * 设置Auto下载
     *
     * @param autoDownload auto下载
     */
    public void setAutoDownload(boolean autoDownload) {
        this.autoDownload = autoDownload;
    }

    /**
     * 判断是否为版本Verified
     *
     * @return 是否满足条件
     */
    public boolean isVersionVerified() {
        return versionVerified;
    }

    /**
     * 设置版本Verified
     *
     * @param versionVerified 版本Verified
     */
    public void setVersionVerified(boolean versionVerified) {
        this.versionVerified = versionVerified;
    }

    /**
     * 判断是否为Custom
     *
     * @return 是否满足条件
     */
    public boolean isCustom() {
        return custom;
    }

    /**
     * 设置Custom
     *
     * @param custom 参数
     */
    public void setCustom(boolean custom) {
        this.custom = custom;
    }

    /**
     * 获取Versions
     *
     * @return 获取到的Versions
     */
    public List<JdbcDriverVersion> getVersions() {
        if (this.versions == null) {
            this.versions = new ArrayList<>();
        }
        return this.versions;
    }

    /**
     * 设置Versions
     *
     * @param versions 参数
     */
    public void setVersions(List<JdbcDriverVersion> versions) {
        this.versions = versions == null ? new ArrayList<>() : new ArrayList<>(versions);
    }

    /**
     * 查找已安装的指定版本。
     *
     * @param version 版本号
     * @return 版本条目，未找到返回 null
     */
    public JdbcDriverVersion findVersion(String version) {
        for (JdbcDriverVersion item : this.getVersions()) {
            if (version == null || version.isBlank()) {
                if (item.getVersion() == null || item.getVersion().isBlank()) {
                    return item;
                }
            } else if (version.equals(item.getVersion())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按版本与来源查找已安装版本。
     *
     * @param version 版本号
     * @param source  来源，local 或 remote
     * @return 版本条目，未找到返回 null
     */
    public JdbcDriverVersion findVersion(String version, String source) {
        for (JdbcDriverVersion item : this.getVersions()) {
            if (!java.util.Objects.equals(source, item.getSource())) {
                continue;
            }
            if (version == null || version.isBlank()) {
                if (item.getVersion() == null || item.getVersion().isBlank()) {
                    return item;
                }
            } else if (version.equals(item.getVersion())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 获取Latest版本
     *
     * @return 获取到的Latest版本
     */
    public String getLatestVersion() {
        return latestVersion;
    }

    /**
     * 设置Latest版本
     *
     * @param latestVersion latest版本
     */
    public void setLatestVersion(String latestVersion) {
        this.latestVersion = latestVersion;
    }

    /**
     * 获取版本前缀
     *
     * @return 获取到的版本前缀
     */
    public String getVersionPrefix() {
        return versionPrefix;
    }

    /**
     * 设置版本前缀
     *
     * @param versionPrefix 版本前缀
     */
    public void setVersionPrefix(String versionPrefix) {
        this.versionPrefix = versionPrefix;
    }

    /**
     * 获取最小值版本
     *
     * @return 获取到的最小值版本
     */
    public String getMinVersion() {
        return minVersion;
    }

    /**
     * 设置最小值版本
     *
     * @param minVersion 最小值版本
     */
    public void setMinVersion(String minVersion) {
        this.minVersion = minVersion;
    }

    /**
     * 获取最大值版本Exclusive
     *
     * @return 获取到的最大值版本Exclusive
     */
    public String getMaxVersionExclusive() {
        return maxVersionExclusive;
    }

    /**
     * 设置最大值版本Exclusive
     *
     * @param maxVersionExclusive 最大值版本Exclusive
     */
    public void setMaxVersionExclusive(String maxVersionExclusive) {
        this.maxVersionExclusive = maxVersionExclusive;
    }

    /**
     * 获取Notes
     *
     * @return 获取到的Notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * 设置Notes
     *
     * @param notes 参数
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * 判断是否为Installed
     *
     * @return 是否满足条件
     */
    public boolean isInstalled() {
        return installed;
    }

    /**
     * 设置Installed
     *
     * @param installed 参数
     */
    public void setInstalled(boolean installed) {
        this.installed = installed;
    }

    /**
     * 获取当前版本
     *
     * @return 获取到的当前版本
     */
    public String getCurrentVersion() {
        return currentVersion;
    }

    /**
     * 设置当前版本
     *
     * @param currentVersion 当前版本
     */
    public void setCurrentVersion(String currentVersion) {
        this.currentVersion = currentVersion;
    }

    /**
     * 获取错误
     *
     * @return 获取到的错误
     */
    public String getError() {
        return error;
    }

    /**
     * 设置错误
     *
     * @param error 错误
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * 表格显示名称。
     *
     * @return 名称
     */
    public String displayName() {
        if (this.name != null && !this.name.isBlank()) {
            return this.name;
        }
        String version = this.getLatestVersion();
        if (version == null || version.isEmpty()) {
            return this.type;
        }
        return this.type + " · " + version;
    }

    /**
     * 目标版本（最新版本）；清单未显式声明时从坐标或文件名解析。
     *
     * @return 版本号，可能为空
     */
    public String version() {
        if (this.latestVersion != null && !this.latestVersion.isBlank()) {
            return this.latestVersion;
        }
        String source = this.maven;
        if (source == null || source.isEmpty()) {
            source = this.jarFile;
        }
        if (source == null || source.isEmpty()) {
            return "";
        }
        int at = source.indexOf('@');
        if (at > 0) {
            source = source.substring(0, at);
        }
        String[] parts = source.split(":");
        String last = parts[parts.length - 1];
        if (source.equals(this.jarFile)) {
            last = last.replaceFirst("\\.jar$", "");
            int dash = last.lastIndexOf('-');
            if (dash > 0) {
                return last.substring(dash + 1);
            }
        }
        return last;
    }

    /**
     * 表格备注列文本：内置驱动显示许可证摘要，本地驱动显示用户自定义备注。
     *
     * @return 备注
     */
    public String remark() {
        if (this.custom) {
            return this.notes == null ? "" : this.notes;
        }
        if (this.license != null && !this.license.isBlank()) {
            return this.license;
        }
        return this.notes == null ? "" : this.notes;
    }

    /**
     * 当前使用的已安装版本（版本号最大的可用版本）。
     *
     * @return 版本条目，无已安装版本时返回 null
     */
    public JdbcDriverVersion activeVersion() {
        JdbcDriverVersion active = null;
        for (JdbcDriverVersion version : this.getVersions()) {
            if (!version.isInstalled()) {
                continue;
            }
            if (active == null || JdbcDriverUtil.versionComparator()
                    .compare(version.displayVersion(), active.displayVersion()) > 0) {
                active = version;
            }
        }
        return active;
    }

    /**
     * 表格状态列文本。
     *
     * @return 状态文本
     */
    public String getStatusText() {
        if (this.custom) {
            return "";
        }
        return this.installed ? "INSTALLED" : "MISSING";
    }

    @Override
    public String toString() {
        return this.displayName();
    }
}

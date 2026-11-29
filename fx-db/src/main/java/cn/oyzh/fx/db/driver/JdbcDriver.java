package cn.oyzh.fx.db.driver;

import java.util.ArrayList;
import java.util.List;

/**
 * JDBC 驱动描述（同一数据库协议的一个版本线）。
 *
 * <p>{@code versions} 保存该版本线下已安装的多个版本，每个版本拥有独立 jar
 * 与 ClassLoader。{@code latestVersion} 是清单声明的默认版本，安装时可选择
 * 仓库中的任意可用版本。{@code transient} 字段为运行时状态，不写入元数据文件。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriver {

    /**
     * JDBC 驱动协议。
     */
    public static final String PROTOCOL_JDBC = "jdbc";

    /**
     * 依赖模式：从真实 POM 解析。
     */
    public static final String DEPENDENCY_MODE_POM = "pom";

    /**
     * 依赖模式：仅使用清单显式声明的附加制品。
     */
    public static final String DEPENDENCY_MODE_DECLARED = "declared";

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
     * 驱动协议，为后续扩展非 JDBC 驱动预留。
     */
    private String protocol = PROTOCOL_JDBC;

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
    private List<JdbcDriverArtifact> artifacts = new ArrayList<>();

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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getJdkTarget() {
        return jdkTarget;
    }

    public void setJdkTarget(String jdkTarget) {
        this.jdkTarget = jdkTarget;
    }

    public String getMaven() {
        return maven;
    }

    public void setMaven(String maven) {
        this.maven = maven;
    }

    public String getDependencyPom() {
        return dependencyPom;
    }

    public void setDependencyPom(String dependencyPom) {
        this.dependencyPom = dependencyPom;
    }

    public String getDependencyMode() {
        return dependencyMode;
    }

    public void setDependencyMode(String dependencyMode) {
        this.dependencyMode = dependencyMode;
    }

    public List<JdbcDriverArtifact> getArtifacts() {
        if (this.artifacts == null) {
            this.artifacts = new ArrayList<>();
        }
        return this.artifacts;
    }

    public void setArtifacts(List<JdbcDriverArtifact> artifacts) {
        this.artifacts = artifacts == null
                ? new ArrayList<>() : new ArrayList<>(artifacts);
    }

    public String getJarFile() {
        return jarFile;
    }

    public void setJarFile(String jarFile) {
        this.jarFile = jarFile;
    }

    public String getJarDir() {
        return jarDir;
    }

    public void setJarDir(String jarDir) {
        this.jarDir = jarDir;
    }

    public String getDriverClass() {
        return driverClass;
    }

    public void setDriverClass(String driverClass) {
        this.driverClass = driverClass;
    }

    public List<String> getUrlPatterns() {
        if (this.urlPatterns == null) {
            this.urlPatterns = new ArrayList<>();
        }
        return this.urlPatterns;
    }

    public void setUrlPatterns(List<String> urlPatterns) {
        this.urlPatterns = urlPatterns == null ? new ArrayList<>() : new ArrayList<>(urlPatterns);
    }

    public List<String> getAliases() {
        if (this.aliases == null) {
            this.aliases = new ArrayList<>();
        }
        return this.aliases;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases == null ? new ArrayList<>() : new ArrayList<>(aliases);
    }

    public boolean isDefault() {
        return defaultDriver;
    }

    public void setDefault(boolean defaultDriver) {
        this.defaultDriver = defaultDriver;
    }

    public String getServerVersionMin() {
        return serverVersionMin;
    }

    public void setServerVersionMin(String serverVersionMin) {
        this.serverVersionMin = serverVersionMin;
    }

    public String getServerVersionMaxExclusive() {
        return serverVersionMaxExclusive;
    }

    public void setServerVersionMaxExclusive(String serverVersionMaxExclusive) {
        this.serverVersionMaxExclusive = serverVersionMaxExclusive;
    }

    public Integer getDefaultPort() {
        return defaultPort;
    }

    public void setDefaultPort(Integer defaultPort) {
        this.defaultPort = defaultPort;
    }

    public String getLicense() {
        return license;
    }

    public void setLicense(String license) {
        this.license = license;
    }

    public boolean isAutoDownload() {
        return autoDownload;
    }

    public void setAutoDownload(boolean autoDownload) {
        this.autoDownload = autoDownload;
    }

    public boolean isVersionVerified() {
        return versionVerified;
    }

    public void setVersionVerified(boolean versionVerified) {
        this.versionVerified = versionVerified;
    }

    public boolean isCustom() {
        return custom;
    }

    public void setCustom(boolean custom) {
        this.custom = custom;
    }

    public List<JdbcDriverVersion> getVersions() {
        if (this.versions == null) {
            this.versions = new ArrayList<>();
        }
        return this.versions;
    }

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

    public String getLatestVersion() {
        return latestVersion;
    }

    public void setLatestVersion(String latestVersion) {
        this.latestVersion = latestVersion;
    }

    public String getVersionPrefix() {
        return versionPrefix;
    }

    public void setVersionPrefix(String versionPrefix) {
        this.versionPrefix = versionPrefix;
    }

    public String getMinVersion() {
        return minVersion;
    }

    public void setMinVersion(String minVersion) {
        this.minVersion = minVersion;
    }

    public String getMaxVersionExclusive() {
        return maxVersionExclusive;
    }

    public void setMaxVersionExclusive(String maxVersionExclusive) {
        this.maxVersionExclusive = maxVersionExclusive;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isInstalled() {
        return installed;
    }

    public void setInstalled(boolean installed) {
        this.installed = installed;
    }

    public String getCurrentVersion() {
        return currentVersion;
    }

    public void setCurrentVersion(String currentVersion) {
        this.currentVersion = currentVersion;
    }

    public String getError() {
        return error;
    }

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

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
    private String dbType;

    /**
     * Maven 坐标 groupId:artifactId:version，可带 @classifier；本地驱动为 null。
     */
    private String maven;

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
     * JDBC URL 模板。
     */
    private String urlPattern;

    /**
     * Oracle SID 形态的 JDBC URL 模板。
     */
    private String urlPatternSid;

    /**
     * 默认端口，文件型库为 null。
     */
    private Integer defaultPort;

    /**
     * 主 jar 之外的传递依赖坐标。
     * 可包含 {@code {version}} 占位符，安装时替换为当前目标版本。
     */
    private List<String> deps = new ArrayList<>();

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

    public String getDbType() {
        return dbType;
    }

    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    public String getMaven() {
        return maven;
    }

    public void setMaven(String maven) {
        this.maven = maven;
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

    public String getUrlPattern() {
        return urlPattern;
    }

    public void setUrlPattern(String urlPattern) {
        this.urlPattern = urlPattern;
    }

    public String getUrlPatternSid() {
        return urlPatternSid;
    }

    public void setUrlPatternSid(String urlPatternSid) {
        this.urlPatternSid = urlPatternSid;
    }

    public Integer getDefaultPort() {
        return defaultPort;
    }

    public void setDefaultPort(Integer defaultPort) {
        this.defaultPort = defaultPort;
    }

    public List<String> getDeps() {
        if (this.deps == null) {
            this.deps = new ArrayList<>();
        }
        return deps;
    }

    public void setDeps(List<String> deps) {
        this.deps = deps;
    }

    /**
     * 解析当前目标版本对应的依赖坐标。
     *
     * @param version 目标版本
     * @return 依赖坐标列表
     */
    public List<String> dependencyCoordinates(String version) {
        List<String> coordinates = new ArrayList<>();
        String target = version == null ? "" : version.trim();
        for (String dependency : this.getDeps()) {
            if (dependency == null) {
                continue;
            }
            coordinates.add(dependency.replace("{version}", target));
        }
        return coordinates;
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
            return this.dbType;
        }
        return this.dbType + " · " + version;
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

    /**
     * 表格依赖列文本。
     *
     * @return 依赖文本
     */
    public String getDepsText() {
        List<String> list = this.getDeps();
        return list.isEmpty() ? "" : String.join(", ", list);
    }

    @Override
    public String toString() {
        return this.displayName();
    }
}

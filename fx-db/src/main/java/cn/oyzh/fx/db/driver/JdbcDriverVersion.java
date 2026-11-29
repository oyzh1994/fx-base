package cn.oyzh.fx.db.driver;

import java.util.ArrayList;
import java.util.List;

/**
 * JDBC 驱动的一个已安装版本。
 *
 * <p>同一数据库协议允许同时安装多个版本，每个版本拥有独立的 jar 与驱动类、
 * 独立的 ClassLoader。远程版本由 Maven 坐标下载，本地版本由用户导入到
 * drivers 目录下的独立子目录。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverVersion {

    /**
     * 来源：仓库下载。
     */
    public static final String SOURCE_REMOTE = "remote";

    /**
     * 来源：本地导入。
     */
    public static final String SOURCE_LOCAL = "local";

    /**
     * 无法从 jar 识别版本时使用的默认版本。
     */
    public static final String UNKNOWN_VERSION = "unknown";

    /**
     * 版本号，例如 9.7.0 或 2.5.252；本地驱动可能为空。
     */
    private String version;

    /**
     * 完整 Maven 坐标，本地导入为 null。
     */
    private String coordinate;

    /**
     * 主 jar 文件名，相对 drivers 目录。
     */
    private String jarFile;

    /**
     * 依赖 jar 文件名，相对 drivers 目录。
     */
    private List<String> depFiles = new ArrayList<>();

    /**
     * 本地驱动 jar 子目录名，相对 drivers 目录。
     */
    private String jarDir;

    /**
     * 实际驱动类；不同版本可以不同（例如 mysql5.x 为 com.mysql.jdbc.Driver）。
     */
    private String driverClass;

    /**
     * 来源，{@link #SOURCE_REMOTE} 或 {@link #SOURCE_LOCAL}。
     */
    private String source;

    /**
     * 用户备注（本地导入时填写）。
     */
    private String notes;

    /**
     * 安装时间戳。
     */
    private long installedAt;

    /**
     * jar 是否全部就位（运行时计算，不持久化）。
     */
    private transient boolean installed;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getCoordinate() {
        return coordinate;
    }

    public void setCoordinate(String coordinate) {
        this.coordinate = coordinate;
    }

    public String getJarFile() {
        return jarFile;
    }

    public void setJarFile(String jarFile) {
        this.jarFile = jarFile;
    }

    public List<String> getDepFiles() {
        if (this.depFiles == null) {
            this.depFiles = new ArrayList<>();
        }
        return this.depFiles;
    }

    public void setDepFiles(List<String> depFiles) {
        this.depFiles = depFiles == null ? new ArrayList<>() : new ArrayList<>(depFiles);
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

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getInstalledAt() {
        return installedAt;
    }

    public void setInstalledAt(long installedAt) {
        this.installedAt = installedAt;
    }

    public boolean isInstalled() {
        return installed;
    }

    public void setInstalled(boolean installed) {
        this.installed = installed;
    }

    public boolean isLocal() {
        return SOURCE_LOCAL.equals(this.source);
    }

    /**
     * 版本显示文本。
     *
     * @return 版本号，空版本显示为 local
     */
    public String displayVersion() {
        return this.version == null || this.version.isBlank()
                ? UNKNOWN_VERSION : this.version;
    }

    @Override
    public String toString() {
        return this.displayVersion();
    }
}

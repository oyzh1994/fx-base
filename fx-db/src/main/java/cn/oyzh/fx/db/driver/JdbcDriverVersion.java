package cn.oyzh.fx.db.driver;

import cn.oyzh.common.driver.DriverVersionEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * JDBC 驱动的一个已安装版本。
 *
 * <p>同一数据库协议允许同时安装多个版本，每个版本拥有独立的 jar 与驱动类、
 * 独立的 ClassLoader。远程版本由 Maven 坐标下载，本地版本由用户导入到
 * drivers 目录下的独立子目录。</p>
 *
 * <p>与协议无关的版本字段由 base-common 的
 * {@link cn.oyzh.common.driver.DriverVersionEntry} 声明，本类补充
 * {@code coordinate}（远程下载来源）与 {@code driverClass}（JDBC 入口类）。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverVersion implements DriverVersionEntry {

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

    /**
     * 获取版本
     *
     * @return 获取到的版本
     */
    @Override
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本
     *
     * @param version 版本
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 获取Coordinate
     *
     * @return 获取到的Coordinate
     */
    public String getCoordinate() {
        return coordinate;
    }

    /**
     * 设置Coordinate
     *
     * @param coordinate 参数
     */
    public void setCoordinate(String coordinate) {
        this.coordinate = coordinate;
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
     * 获取DepFiles
     *
     * @return 获取到的DepFiles
     */
    @Override
    public List<String> getDepFiles() {
        if (this.depFiles == null) {
            this.depFiles = new ArrayList<>();
        }
        return this.depFiles;
    }

    /**
     * 设置DepFiles
     *
     * @param depFiles depFiles
     */
    public void setDepFiles(List<String> depFiles) {
        this.depFiles = depFiles == null ? new ArrayList<>() : new ArrayList<>(depFiles);
    }

    /**
     * 获取Jar目录
     *
     * @return 获取到的Jar目录
     */
    @Override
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
     * 获取来源
     *
     * @return 获取到的来源
     */
    @Override
    public String getSource() {
        return source;
    }

    /**
     * 设置来源
     *
     * @param source 来源
     */
    public void setSource(String source) {
        this.source = source;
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
     * 获取Installed位置
     *
     * @return 获取到的Installed位置
     */
    public long getInstalledAt() {
        return installedAt;
    }

    /**
     * 设置Installed位置
     *
     * @param installedAt installed位置
     */
    public void setInstalledAt(long installedAt) {
        this.installedAt = installedAt;
    }

    /**
     * 判断是否为Installed
     *
     * @return 是否满足条件
     */
    @Override
    public boolean isInstalled() {
        return installed;
    }

    /**
     * 协议入口类，JDBC 为 {@code java.sql.Driver} 实现类。
     *
     * @return 入口类名，可为空
     */
    @Override
    public String getEntryClass() {
        return this.driverClass;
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
     * 判断是否为Local
     *
     * @return 是否满足条件
     */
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

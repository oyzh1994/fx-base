package cn.oyzh.fx.db;


import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.fx.db.driver.JdbcConnectionInfo;
import cn.oyzh.fx.db.driver.JdbcDriver;
import cn.oyzh.fx.db.driver.JdbcDriverManager;
import cn.oyzh.fx.db.driver.JdbcDriverRegistry;
import cn.oyzh.fx.db.driver.JdbcDriverUtil;
import cn.oyzh.fx.db.driver.JdbcDriverVersion;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;


/**
 * 数据库连接管理器，负责维护与获取各类数据库连接
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DBConnManager implements AutoCloseable {

    private static volatile JdbcDriverManager providerManager;

    private static volatile Consumer<DBDriverNotFoundException> missingDriverHandler;

    private static final Map<String, Long> MISSING_NOTIFIED = new ConcurrentHashMap<>();

    /**
     * 配置 JDBC Provider 管理器及缺失驱动回调。
     *
     * @param manager Provider 管理器
     * @param handler 缺失驱动回调
     */
    public static void configureProvider(JdbcDriverManager manager,
                                         Consumer<DBDriverNotFoundException> handler) {
        providerManager = manager;
        missingDriverHandler = handler;
    }

    /**
     * 连接配置
     */
    protected DBConnConfig config;

    /**
     * 库连接
     */
    private final Map<String, Connection> connections = new ConcurrentHashMap<>();

    /**
     * 添加连接
     *
     * @param name       名称
     * @param connection 连接
     */
    public synchronized void addConnection(String name, Connection connection) {
        Connection old = this.connections.put("connection_" + name, connection);
        this.closeQuietly(old, connection);
    }

    /**
     * 移除连接
     *
     * @param name 名称
     */
    public synchronized void removeConnection(String name) {
        Connection old = this.connections.remove("connection_" + name);
        this.closeQuietly(old, null);
    }

    //    /**
    //     * 添加函数连接
    //     *
    //     * @param dbName     数据库
    //     * @param connection 连接
    //     */
    //    @Deprecated
    //    public void addFunctionConnection(String dbName, Connection connection) {
    //        this.connections.put("function_connection_" + dbName, connection);
    //    }

    //    /**
    //     * 添加过程连接
    //     *
    //     * @param dbName     数据库
    //     * @param connection 连接
    //     */
    //    @Deprecated
    //    public void addProcedureConnection(String dbName, Connection connection) {
    //        this.connections.put("procedure_connection_" + dbName, connection);
    //    }

    /**
     * 获取连接
     *
     * @param name 名称
     * @return 结果
     */
    public Connection getConnection(String name) {
        return this.connections.get("connection_" + name);
    }

    //    /**
    //     * 获取函数连接
    //     *
    //     * @param dbName 数据库
    //     * @return 结果
    //     */
    //    @Deprecated
    //    public Connection getFunctionConnection(String dbName) {
    //        return this.connections.get("function_connection_" + dbName);
    //    }

    //    /**
    //     * 获取过程连接
    //     *
    //     * @param dbName 数据库
    //     * @return 结果
    //     */
    //    @Deprecated
    //    public Connection getProcedureConnection(String dbName) {
    //        return this.connections.get("procedure_connection_" + dbName);
    //    }

    @Override
    public synchronized void close() {
        for (Connection connection : this.connections.values()) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
        this.connections.clear();
    }

    /**
     * 获取服务连接
     *
     * @return 服务连接
     */
    public Connection getServerConnection() {
        return this.connections.get("server_connection");
    }

    /**
     * 设置服务连接
     *
     * @param serverConnection 服务连接
     */
    public synchronized void setServerConnection(Connection serverConnection) {
        Connection old = this.connections.put("server_connection", serverConnection);
        this.closeQuietly(old, serverConnection);
    }

    /**
     * 移除服务连接
     */
    public synchronized void removeServerConnection() {
        Connection old = this.connections.remove("server_connection");
        this.closeQuietly(old, null);
    }

    /**
     * 获取当前服务连接的 JDBC 驱动诊断信息。
     *
     * @return 诊断信息，非托管连接返回 null
     */
    public JdbcConnectionInfo getJdbcConnectionInfo() {
        return JdbcDriverManager.connectionInfo(this.getServerConnection());
    }

    /**
     * 获取连接列表
     *
     * @return 连接列表
     */
    public Map<String, Connection> getConnections() {
        return connections;
    }

    /**
     * 是否有效
     *
     * @param connection 连接
     * @return 结果
     * @throws SQLException 异常
     */
    public boolean isValid(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            return false;
        }
        return connection.isValid(Math.max(1, this.getConnectTimeout()));
    }

    /**
     * 执行连接
     *
     * @return 结果
     * @throws SQLException           异常
     * @throws ClassNotFoundException 异常
     */
    public synchronized Connection connection() throws Exception {
        if (this.config == null) {
            return null;
        }
        Connection connection = this.getServerConnection();
        if (!this.isValid(connection)) {
            this.closeQuietly(connection, null);
            connection = this.initConnection(null, this.config.getUser(), this.config.getPassword());
            this.setServerConnection(connection);
        }
        return connection;
    }

    /**
     * 执行连接
     *
     * @param name 名称
     * @return 结果
     * @throws SQLException           异常
     * @throws ClassNotFoundException 异常
     */
    public synchronized Connection connection(String name) throws Exception {
        Connection connection = this.getConnection(name);
        if (!this.isValid(connection)) {
            this.closeQuietly(connection, null);
            connection = this.initConnection(name, this.config.getUser(), this.config.getPassword());
            this.addConnection(name, connection);
            JulLog.info("initConnection for {}", name);
        }
        connection.setAutoCommit(true);
        return connection;
    }

    //    /**
    //     * 执行函数连接
    //     *
    //     * @param dbName 数据库
    //     * @return 结果
    //     * @throws Exception 异常
    //     */
    //    @Deprecated
    //    public Connection functionConnection(String dbName) throws Exception {
    //        Connection connection = this.getFunctionConnection(dbName);
    //        if (!this.isValid(connection)) {
    //            connection = this.initConnection(dbName, this.config.getUser(), this.config.getPassword());
    //            this.addFunctionConnection(dbName, connection);
    //        }
    //        connection.setAutoCommit(true);
    //        return connection;
    //    }
    //
    //    /**
    //     * 执行过程连接
    //     *
    //     * @param name 名称
    //     * @return 结果
    //     * @throws Exception 异常
    //     */
    //    @Deprecated
    //    public Connection procedureConnection(String name) throws Exception {
    //        Connection connection = this.getProcedureConnection(name);
    //        if (!this.isValid(connection)) {
    //            connection = this.initConnection(name, this.config.getUser(), this.config.getPassword());
    //            this.addProcedureConnection(name, connection);
    //        }
    //        connection.setAutoCommit(true);
    //        return connection;
    //    }

    /**
     * 执行新连接
     *
     * @param name 名称
     * @return 结果
     * @throws Exception 异常
     */
    public Connection newConnection(String name) throws Exception {
        Connection connection = this.initConnection(name, this.config.getUser(), this.config.getPassword());
        connection.setAutoCommit(true);
        return connection;
    }

    /**
     * 使用动态加载的 JDBC Provider 创建连接。
     *
     * @param url   JDBC URL
     * @param props 连接属性
     * @return 连接
     * @throws Exception Provider 缺失或连接失败
     */
    protected Connection openConnection(String url, Properties props) throws Exception {
        JdbcDriverManager manager = providerManager;
        if (manager == null) {
            throw new SQLException("JDBC provider manager is not configured");
        }
        ProviderTarget target = this.resolveProvider(manager, url);
        if (target == null || target.version() == null) {
            JdbcDriver failedDriver = target == null ? null : target.driver();
            DBDriverNotFoundException exception = new DBDriverNotFoundException(
                    failedDriver == null
                            ? this.config == null ? null : this.config.getDriverId()
                            : failedDriver.getId(),
                    failedDriver == null
                            ? this.config == null ? null : this.config.getType()
                            : failedDriver.getType(),
                    url);
            this.notifyMissingDriver(exception);
            throw exception;
        }
        return manager.connect(target.driver(), target.version().getVersion(),
                target.version().getSource(), url, props);
    }

    /**
     * 初始化连接
     *
     * @param name     名称
     * @param user     用户名
     * @param password 密码
     * @return 结果
     * @throws Exception 异常
     */
    public abstract Connection initConnection(String name, String user, String password) throws Exception;

    /**
     * 获取连接字符串
     *
     * @return 结果
     */
    public abstract String getConnectionString();

    /**
     * 关闭不再使用的连接
     *
     * @param connection 旧连接
     * @param current    当前连接
     */
    private void closeQuietly(Connection connection, Connection current) {
        if (connection == null || connection == current) {
            return;
        }
        IOUtil.closeQuietly(connection);
    }

    /**
     * 获取配置。
     *
     * @return 配置
     */
    public DBConnConfig getConfig() {
        return config;
    }

    /**
     * 设置配置。
     *
     * @param config 配置
     */
    public void setConfig(DBConnConfig config) {
        this.config = config;
    }

    /**
     * 获取连接超时。
     *
     * @return 连接超时
     */
    public int getConnectTimeout() {
        return this.config.getConnectTimeout();
    }

    /**
     * 设置连接超时。
     *
     * @param connectTimeout 连接超时
     */
    public void setConnectTimeout(int connectTimeout) {
        this.config.setConnectTimeout(connectTimeout);
    }

    private ProviderTarget resolveProvider(JdbcDriverManager manager, String url) {
        List<JdbcDriver> drivers = manager.list();
        String configuredId = this.config == null ? null : this.config.getDriverId();
        JdbcDriver required = null;
        if (configuredId != null && !configuredId.isBlank()) {
            required = JdbcDriverRegistry.findById(drivers, configuredId);
            JdbcDriverVersion version = required == null ? null : this.selectVersion(required);
            return new ProviderTarget(required, version);
        }
        String type = this.config == null ? null : this.config.getType();
        List<ProviderTarget> compatible = new ArrayList<>();
        List<ProviderTarget> incompatible = new ArrayList<>();
        for (JdbcDriver driver : drivers) {
            boolean matched = type != null && !type.isBlank()
                    ? type.equalsIgnoreCase(driver.getType())
                    : matchesUrl(driver, url);
            if (!matched) {
                continue;
            }
            if (required == null || isPreferredDriver(driver, required)) {
                required = driver;
            }
            for (JdbcDriverVersion version : driver.getVersions()) {
                if (version.isInstalled()) {
                    ProviderTarget target = new ProviderTarget(driver, version);
                    (JdbcDriverUtil.isJdkCompatible(driver)
                            ? compatible : incompatible).add(target);
                }
            }
        }
        List<ProviderTarget> candidates =
                compatible.isEmpty() ? incompatible : compatible;
        candidates.sort(Comparator
                .comparingInt((ProviderTarget target) -> target.driver().isDefault() ? 0 : 1)
                .thenComparing(Comparator.comparingLong(
                        (ProviderTarget target) -> target.version().getInstalledAt()).reversed())
                .thenComparing(target -> target.version().getVersion(),
                        JdbcDriverUtil.versionComparator().reversed())
                .thenComparingInt(target ->
                        JdbcDriverVersion.SOURCE_REMOTE.equals(target.version().getSource()) ? 0 : 1));
        return candidates.isEmpty() ? new ProviderTarget(required, null) : candidates.get(0);
    }

    private static boolean isPreferredDriver(JdbcDriver candidate, JdbcDriver current) {
        boolean candidateJdk = JdbcDriverUtil.isJdkCompatible(candidate);
        boolean currentJdk = JdbcDriverUtil.isJdkCompatible(current);
        if (candidateJdk != currentJdk) {
            return candidateJdk;
        }
        if (candidate.isDefault() != current.isDefault()) {
            return candidate.isDefault();
        }
        return candidate.getId() != null && candidate.getId().compareTo(current.getId()) < 0;
    }

    private JdbcDriverVersion selectVersion(JdbcDriver driver) {
        String version = this.config.getDriverVersion();
        String source = this.config.getDriverSource();
        JdbcDriverVersion selected;
        if (version == null || version.isBlank()) {
            selected = this.activeVersion(driver, source);
        } else {
            selected = source == null || source.isBlank()
                    ? driver.findVersion(version) : driver.findVersion(version, source);
        }
        return selected != null && selected.isInstalled() ? selected : null;
    }

    private JdbcDriverVersion activeVersion(JdbcDriver driver, String source) {
        if (source == null || source.isBlank()) {
            return driver.activeVersion();
        }
        JdbcDriverVersion active = null;
        for (JdbcDriverVersion version : driver.getVersions()) {
            if (!version.isInstalled() || !source.equals(version.getSource())) {
                continue;
            }
            if (active == null || JdbcDriverUtil.versionComparator()
                    .compare(version.displayVersion(), active.displayVersion()) > 0) {
                active = version;
            }
        }
        return active;
    }

    private static boolean matchesUrl(JdbcDriver driver, String url) {
        return JdbcDriverUtil.matchesUrl(driver, url);
    }

    private void notifyMissingDriver(DBDriverNotFoundException exception) {
        String key = exception.getDriverId() + "|" + exception.getType() + "|" + exception.getUrl();
        long now = System.currentTimeMillis();
        Long previous = MISSING_NOTIFIED.put(key, now);
        if (previous != null && now - previous < 5000) {
            return;
        }
        Consumer<DBDriverNotFoundException> handler = missingDriverHandler;
        if (handler != null) {
            handler.accept(exception);
        }
    }

    private record ProviderTarget(JdbcDriver driver, JdbcDriverVersion version) {
    }

}

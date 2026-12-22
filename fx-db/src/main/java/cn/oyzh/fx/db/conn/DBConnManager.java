package cn.oyzh.fx.db.conn;


import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDriverNotFoundException;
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
import java.util.function.Supplier;


/**
 * 数据库连接管理器，负责维护与获取各类数据库连接
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DBConnManager implements AutoCloseable {

    private static volatile JdbcDriverManager providerManager;

    /**
     * Provider 管理器的延迟提供者，首次创建 JDBC 连接时才解析实际管理器，
     * 避免应用启动阶段提前加载驱动注册表与隔离类加载器池相关类。
     */
    private static volatile Supplier<JdbcDriverManager> providerSupplier;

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
        providerSupplier = null;
        missingDriverHandler = handler;
    }

    /**
     * 配置 JDBC Provider 管理器的延迟提供者。
     *
     * <p>应用启动阶段只登记提供者，不构造驱动注册表与隔离加载器池；
     * 首次创建 JDBC 连接时再解析并缓存实际管理器。</p>
     *
     * @param supplier Provider 管理器提供者
     */
    public static void configureProvider(Supplier<JdbcDriverManager> supplier) {
        providerManager = null;
        providerSupplier = supplier;
    }

    /**
     * 获取 JDBC Provider 管理器，延迟提供者已登记时在首次访问时初始化。
     *
     * @return Provider 管理器，未配置返回 null
     */
    private static JdbcDriverManager resolveProviderManager() {
        JdbcDriverManager manager = providerManager;
        if (manager != null) {
            return manager;
        }
        Supplier<JdbcDriverManager> supplier = providerSupplier;
        if (supplier == null) {
            return null;
        }
        synchronized (DBConnManager.class) {
            manager = providerManager;
            if (manager == null) {
                manager = supplier.get();
                if (manager != null) {
                    providerManager = manager;
                    providerSupplier = null;
                }
            }
            return manager;
        }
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
     * 库+模式作用域连接，键由 {@link #scopeKey(String, String)} 生成
     * <p>
     * 部分数据库（如 PostgreSQL）一个连接只能对应一个库，模式只是连接上的
     * search_path，因此库与模式需要作为联合键维护连接。
     */
    private final Map<String, Connection> scopeConnections = new ConcurrentHashMap<>();

    /**
     * 作用域连接键分隔符，避免库名与模式名拼接产生歧义
     */
    private static final String SCOPE_KEY_SEPARATOR = "\u0001";

    /**
     * 作用域连接键占位符
     * <p>
     * 库或模式未指定时用空串占位：{@link ConcurrentHashMap} 不接受空键，而「库与模式都未指定」
     * 是合法调用（连接使用配置中的默认库）。
     */
    private static final String SCOPE_KEY_EMPTY = "";

    /**
     * 最近一次使用的库名称
     */
    private volatile String currentDatabase;

    /**
     * 最近一次使用的模式名称
     */
    private volatile String currentSchema;

    /**
     * 记录最近一次使用的作用域
     * <p>
     * 由连接获取或工具执行等实际使用作用域的入口调用；只更新非空部分，
     * 未指定的一侧沿用上一次的值（例如 PostgreSQL 只传模式时库保持默认库）。
     *
     * @param database 库名称，可为空
     * @param schema   模式名称，可为空
     */
    public void recordScope(String database, String schema) {
        if (StringUtil.isNotBlank(database)) {
            this.currentDatabase = database.trim();
        }
        if (StringUtil.isNotBlank(schema)) {
            this.currentSchema = schema.trim();
        }
    }

    /**
     * 获取最近一次记录的库名称
     *
     * @return 库名称，未记录返回 null
     */
    public String recordedDatabase() {
        return this.currentDatabase;
    }

    /**
     * 获取最近一次记录的模式名称
     *
     * @return 模式名称，未记录返回 null
     */
    public String recordedSchema() {
        return this.currentSchema;
    }

    /**
     * 获取当前（最近一次使用）的库名称
     * <p>
     * 优先级：最近一次记录 → 已建立连接的实际 catalog → 连接配置中的默认库。
     * 全过程不主动建立新连接，未连接时也能返回配置默认库。
     *
     * @return 库名称，无法确定返回 null
     */
    public String currentDatabase() {
        if (StringUtil.isNotBlank(this.currentDatabase)) {
            return this.currentDatabase;
        }
        String database = this.catalogOf(this.getServerConnection());
        if (StringUtil.isNotBlank(database)) {
            return database;
        }
        for (Connection connection : this.scopeConnections.values()) {
            database = this.catalogOf(connection);
            if (StringUtil.isNotBlank(database)) {
                return database;
            }
        }
        for (Connection connection : this.connections.values()) {
            database = this.catalogOf(connection);
            if (StringUtil.isNotBlank(database)) {
                return database;
            }
        }
        if (this.config != null && StringUtil.isNotBlank(this.config.getDatabase())) {
            return this.config.getDatabase().trim();
        }
        return null;
    }

    /**
     * 获取当前（最近一次使用）的模式名称
     * <p>
     * 优先级：最近一次记录 → 已建立连接的实际会话模式；不主动建立新连接。
     *
     * @return 模式名称，无法确定返回 null
     */
    public String currentSchema() {
        if (StringUtil.isNotBlank(this.currentSchema)) {
            return this.currentSchema;
        }
        String schema = this.schemaOf(this.getServerConnection());
        if (StringUtil.isNotBlank(schema)) {
            return schema;
        }
        for (Connection connection : this.scopeConnections.values()) {
            schema = this.schemaOf(connection);
            if (StringUtil.isNotBlank(schema)) {
                return schema;
            }
        }
        for (Connection connection : this.connections.values()) {
            schema = this.schemaOf(connection);
            if (StringUtil.isNotBlank(schema)) {
                return schema;
            }
        }
        return null;
    }

    /**
     * 获取当前作用域：库与模式均存在时为「库.模式」，只有一侧时返回该侧名称
     *
     * @return 当前作用域，无法确定返回 null
     */
    public String currentScope() {
        String database = this.currentDatabase();
        String schema = this.currentSchema();
        if (StringUtil.isNotBlank(database) && StringUtil.isNotBlank(schema)) {
            return database + "." + schema;
        }
        return StringUtil.isNotBlank(database) ? database : StringUtil.isNotBlank(schema) ? schema : null;
    }

    /**
     * 清空最近一次记录的作用域
     */
    public void clearCurrentScope() {
        this.currentDatabase = null;
        this.currentSchema = null;
    }

    /**
     * 读取连接的实际 catalog，不主动建连，失败返回 null
     *
     * @param connection 连接
     * @return catalog
     */
    private String catalogOf(Connection connection) {
        if (connection == null) {
            return null;
        }
        try {
            if (!connection.isClosed()) {
                String catalog = connection.getCatalog();
                return StringUtil.isBlank(catalog) ? null : catalog;
            }
        } catch (Throwable ignored) {
            // 部分驱动未实现 catalog，忽略
        }
        return null;
    }

    /**
     * 读取连接的实际会话模式，不主动建连，失败返回 null
     *
     * @param connection 连接
     * @return 模式名称
     */
    private String schemaOf(Connection connection) {
        if (connection == null) {
            return null;
        }
        try {
            if (!connection.isClosed()) {
                String schema = connection.getSchema();
                return StringUtil.isBlank(schema) ? null : schema;
            }
        } catch (Throwable ignored) {
            // 部分驱动未实现 schema，忽略
        }
        return null;
    }

    /**
     * 获取作用域连接键
     * <p>
     * 分隔符必须始终保留，即使库或模式只有一边为空：
     * 「库 + 模式」与「只有模式」是两种不同的作用域——前者按该库建连接，后者按配置库建连接
     * 再切换模式。若单边为空时直接拿名称做键，`(db, null)` 与 `(null, db)` 会命中同一项，
     * 拿到的是另一侧的连接（例如把模式名误填进库名位置时，会静默复用配置库的连接）。
     *
     * @param database 库名称，可为空
     * @param schema   模式名称，可为空
     * @return 作用域连接键
     */
    protected String scopeKey(String database, String schema) {
        return StringUtil.blankToDefault(database, SCOPE_KEY_EMPTY) + SCOPE_KEY_SEPARATOR
                + StringUtil.blankToDefault(schema, SCOPE_KEY_EMPTY);
    }

    /**
     * 获取作用域连接
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 连接
     */
    public Connection getConnection(String database, String schema) {
        return this.scopeConnections.get(this.scopeKey(database, schema));
    }

    /**
     * 添加作用域连接
     *
     * @param database   库名称
     * @param schema     模式名称
     * @param connection 连接
     */
    public synchronized void addConnection(String database, String schema, Connection connection) {
        Connection old = this.scopeConnections.put(this.scopeKey(database, schema), connection);
        this.closeQuietly(old, connection);
    }

    /**
     * 移除作用域连接
     *
     * @param database 库名称
     * @param schema   模式名称
     */
    public synchronized void removeConnection(String database, String schema) {
        Connection old = this.scopeConnections.remove(this.scopeKey(database, schema));
        this.closeQuietly(old, null);
    }

    /**
     * 移除指定库的全部作用域连接
     *
     * @param database 库名称
     */
    public synchronized void removeConnections(String database) {
        String prefix = (database == null ? "" : database) + SCOPE_KEY_SEPARATOR;
        for (String key : new ArrayList<>(this.scopeConnections.keySet())) {
            if (key.startsWith(prefix)) {
                this.closeQuietly(this.scopeConnections.remove(key), null);
            }
        }
    }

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
        for (Connection connection : this.scopeConnections.values()) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
        this.scopeConnections.clear();
        this.clearCurrentScope();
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
     * 执行作用域连接（库+模式）
     * <p>
     * 部分数据库一个连接只能对应一个库，模式通过连接上的 search_path 生效，
     * 因此库与模式需要一起作为连接的标识。
     *
     * @param database 库名称，为空时使用配置中的库
     * @param schema   模式名称，可为空
     * @return 结果
     * @throws Exception 异常
     */
    public synchronized Connection connection(String database, String schema) throws Exception {
        if (this.config == null) {
            return null;
        }
        Connection connection = this.getConnection(database, schema);
        if (!this.isValid(connection)) {
            this.closeQuietly(connection, null);
            connection = this.initConnection(database, schema, this.config.getUser(), this.config.getPassword());
            if (connection != null) {
                this.addConnection(database, schema, connection);
                JulLog.info("initConnection for database {} schema {}", database, schema);
            }
        }
        if (connection != null) {
            connection.setAutoCommit(true);
        }
        return connection;
    }

    /**
     * 执行新的作用域连接（库+模式），不缓存。
     *
     * @param database 库名称，为空时使用配置中的库
     * @param schema   模式名称，可为空
     * @return 结果
     * @throws Exception 异常
     */
    public Connection newConnection(String database, String schema) throws Exception {
        Connection connection = this.initConnection(database, schema, this.config.getUser(), this.config.getPassword());
        if (connection != null) {
            connection.setAutoCommit(true);
        }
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
        JdbcDriverManager manager = resolveProviderManager();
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
     * 初始化作用域连接（库+模式）
     * <p>
     * 默认实现先按库创建连接，再设置模式；模式仅部分数据库（如 PostgreSQL）支持，
     * 不支持模式的数据库可在子类中覆盖。
     * <p>
     * 注意 {@link Connection#setSchema(String)} 不保证生效：SQL Server 驱动该方法是空实现，
     * 只加一条警告就返回，连接仍是登录主体的默认模式（通常 dbo）。因此方言若不能真正切换
     * 会话模式，就不应声明按模式（或库 + 模式）划分连接，见 {@code DBDialect#SQLSERVER}。
     *
     * @param database 库名称，为空时使用配置中的库
     * @param schema   模式名称，可为空
     * @param user     用户名
     * @param password 密码
     * @return 连接
     * @throws Exception 异常
     */
    protected Connection initConnection(String database, String schema, String user, String password) throws Exception {
        Connection connection = this.initConnection(database, user, password);
        if (connection != null && StringUtil.isNotBlank(schema)) {
            connection.setSchema(schema);
        }
        return connection;
    }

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

    /**
     * 解析Provider
     *
     * @param manager 参数
     * @param url URL
     * @return 处理结果
     */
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
                // 自动选择时优先用清单声明的版本：连接页的「自动选择」就是「跟清单走」
                .comparingInt((ProviderTarget target) -> isManifestVersion(target) ? 0 : 1)
                .thenComparingInt((ProviderTarget target) -> target.driver().isDefault() ? 0 : 1)
                .thenComparing(Comparator.comparingLong(
                        (ProviderTarget target) -> target.version().getInstalledAt()).reversed())
                .thenComparing(target -> target.version().getVersion(),
                        JdbcDriverUtil.versionComparator().reversed())
                .thenComparingInt(target ->
                        JdbcDriverVersion.SOURCE_REMOTE.equals(target.version().getSource()) ? 0 : 1));
        return candidates.isEmpty() ? new ProviderTarget(required, null) : candidates.get(0);
    }

    /**
     * 已安装版本是否就是清单声明的默认版本。
     *
     * @param target 候选
     * @return 与清单版本一致返回 true
     */
    private static boolean isManifestVersion(ProviderTarget target) {
        String required = target.driver().version();
        String installed = target.version().getVersion();
        return required != null && installed != null
                && JdbcDriverUtil.versionComparator().compare(installed, required) == 0;
    }

    /**
     * 判断是否为PreferredDriver
     *
     * @param candidate 参数
     * @param current 当前
     * @return 是否满足条件
     */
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

    /**
     * 查询版本
     *
     * @param driver 参数
     * @return 处理结果
     */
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

    /**
     * 获取active版本
     *
     * @param driver 参数
     * @param source 来源
     * @return 处理结果
     */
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

    /**
     * 判断是否matchesURL
     *
     * @param driver 参数
     * @param url URL
     * @return 是否满足条件
     */
    private static boolean matchesUrl(JdbcDriver driver, String url) {
        return JdbcDriverUtil.matchesUrl(driver, url);
    }

    /**
     * 通知MissingDriver
     *
     * @param exception 异常
     */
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

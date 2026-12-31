package cn.oyzh.fx.db;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.check.DBCheck;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.conn.DBConnManager;
import cn.oyzh.fx.db.event.DBEvent;
import cn.oyzh.fx.db.event.DBEventBase;
import cn.oyzh.fx.db.foreignKey.DBForeignKey;
import cn.oyzh.fx.db.index.DBIndex;
import cn.oyzh.fx.db.index.DBIndexBase;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.param.DBCheckSelectParam;
import cn.oyzh.fx.db.param.DBCloneParam;
import cn.oyzh.fx.db.param.DBColumnSelectParam;
import cn.oyzh.fx.db.param.DBEventAlertParam;
import cn.oyzh.fx.db.param.DBEventCreateParam;
import cn.oyzh.fx.db.param.DBEventSelectParam;
import cn.oyzh.fx.db.param.DBForeignKeySelectParam;
import cn.oyzh.fx.db.param.DBFunctionAlertParam;
import cn.oyzh.fx.db.param.DBFunctionCreateParam;
import cn.oyzh.fx.db.param.DBFunctionSelectParam;
import cn.oyzh.fx.db.param.DBIndexSelectParam;
import cn.oyzh.fx.db.param.DBObjectParam;
import cn.oyzh.fx.db.param.DBProcedureAlertParam;
import cn.oyzh.fx.db.param.DBProcedureCreateParam;
import cn.oyzh.fx.db.param.DBProcedureSelectParam;
import cn.oyzh.fx.db.param.DBRecordDeleteParam;
import cn.oyzh.fx.db.param.DBRecordInsertParam;
import cn.oyzh.fx.db.param.DBRecordSelectParam;
import cn.oyzh.fx.db.param.DBRecordUpdateParam;
import cn.oyzh.fx.db.param.DBRenameParam;
import cn.oyzh.fx.db.param.DBRoutineParamSelectParam;
import cn.oyzh.fx.db.param.DBSequenceAlertParam;
import cn.oyzh.fx.db.param.DBSequenceCreateParam;
import cn.oyzh.fx.db.param.DBSequenceRestartParam;
import cn.oyzh.fx.db.param.DBSequenceSelectParam;
import cn.oyzh.fx.db.param.DBTableAlertParam;
import cn.oyzh.fx.db.param.DBTableCreateParam;
import cn.oyzh.fx.db.param.DBTableIdentityParam;
import cn.oyzh.fx.db.param.DBTableSelectParam;
import cn.oyzh.fx.db.param.DBTriggerSelectParam;
import cn.oyzh.fx.db.param.DBTypeSelectParam;
import cn.oyzh.fx.db.param.DBViewAlertParam;
import cn.oyzh.fx.db.param.DBViewCreateParam;
import cn.oyzh.fx.db.param.DBViewSelectParam;
import cn.oyzh.fx.db.query.DBExecuteResult;
import cn.oyzh.fx.db.query.DBQueryResult;
import cn.oyzh.fx.db.query.DBQueryResults;
import cn.oyzh.fx.db.record.DBRecord;
import cn.oyzh.fx.db.routine.DBFunction;
import cn.oyzh.fx.db.routine.DBFunctionBase;
import cn.oyzh.fx.db.routine.DBProcedure;
import cn.oyzh.fx.db.routine.DBProcedureBase;
import cn.oyzh.fx.db.routine.DBRoutineParam;
import cn.oyzh.fx.db.sequence.DBSequence;
import cn.oyzh.fx.db.sequence.DBSequenceBase;
import cn.oyzh.fx.db.sql.DBSqlParser;
import cn.oyzh.fx.db.table.DBTable;
import cn.oyzh.fx.db.table.DBTableBase;
import cn.oyzh.fx.db.trigger.DBTrigger;
import cn.oyzh.fx.db.trigger.DBTriggerBase;
import cn.oyzh.fx.db.type.DBType;
import cn.oyzh.fx.db.type.DBTypeBase;
import cn.oyzh.fx.db.util.DBUtil;
import cn.oyzh.fx.db.view.DBView;
import cn.oyzh.fx.db.view.DBViewBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 数据库客户端接口
 * <p>
 * 对象查询与结构变更统一采用「库 + 模式」三级模型：
 * <ul>
 *     <li>双入参（{@code database, schema}）为规范入口；</li>
 *     <li>单入参（{@code scope}）为兼容入口，按方言的 {@link DBScopeLevel} 落到库或模式；</li>
 *     <li>连接的获取由 {@link #getDialect()} 的 {@link DBConnectionScope} 决定，客户端无需各自判断。</li>
 * </ul>
 * <p>
 * 分层约定：
 * <ol>
 *     <li>方言层（各客户端实现）：按「库 + 模式」拼 SQL 或构造查询参数，是唯一需要关心方言的地方；</li>
 *     <li>模板层（本接口 default 方法）：只做作用域折算、参数组装、循环与事务，不再关心方言；</li>
 *     <li>单参层（本接口 default 方法）：把单作用域折算成「库 + 模式」后转调模板层。</li>
 * </ol>
 * 因此客户端不再需要书写任何「单参转双参」或「组装查询参数」的重复代码。
 * <p>
 * 返回值使用 {@code <T extends 基类型>} 形式的泛型方法，
 * 既保证接口层统一，又让子类调用点能推断出具体类型（如 {@code List<MysqlTable>}）。
 *
 * @author oyzh
 * @since 2026-09-04
 */
public interface DBClient extends DBDialectObject {

    // ===== 连接与属性 =====

    /**
     * 把「库 + 模式」写入查询参数
     * <p>
     * 双层级方言（如 PostgreSQL、SQL Server）分别写入库与模式；
     * 单层级方言把作用域折算后写入对应字段。客户端若以库字段承载模式
     * （如 H2 以 dbName 表示模式），可覆盖此方法。
     *
     * @param param    查询参数
     * @param database 库名称
     * @param schema   模式名称
     */
    default void applyScope(DBScope param, String database, String schema) {
        DBDialect dialect = this.getDialect();
        if (dialect.supportDatabase() && dialect.supportSchema()) {
            param.setDbName(database);
            param.setSchema(schema);
        } else if (dialect.supportDatabase()) {
            param.setDbName(this.scopeOf(database, schema));
        } else {
            param.setSchema(this.scopeOf(database, schema));
        }
    }

    /**
     * 把单作用域写入查询参数
     *
     * @param param 查询参数
     * @param scope 库名称或者模式名称
     */
    default void applyScope(DBScope param, String scope) {
        DBScopeLevel level = this.getDialect().scopeLevel();
        this.applyScope(param, level.database(scope), level.schema(scope));
    }

    /**
     * 将「库 + 模式」折算为当前方言的主作用域名称
     * <p>
     * 供单作用域重载向双入参重载转调时使用：库级方言取库，模式级方言取模式，
     * 缺失时回退到另一个参数。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 主作用域名称
     */
    default String scopeOf(String database, String schema) {
        if (this.getDialect().scopeLevel() == DBScopeLevel.DATABASE) {
            return StringUtil.blankToDefault(database, schema);
        }
        return StringUtil.blankToDefault(schema, database);
    }

    /**
     * 将「库 + 模式」折算为当前方言的主作用域名称
     * <p>
     * 供单作用域重载向双入参重载转调时使用：库级方言取库，模式级方言取模式，
     * 缺失时回退到另一个参数。
     *
     * @param scope 作用域
     * @return 主作用域名称
     */
    default String scopeOf(DBScope scope) {
        return this.scopeOf(scope.getDbName(), scope.getSchema());
    }

    /**
     * 获取指定库上的会话默认模式
     * <p>
     * 供终端 {@code use <database>} 使用：切库之后会话实际生效的模式变了，提示符与后续语句
     * 都要跟着走，而「默认模式」只有服务端知道。连接层能切模式的方言直接由连接属性决定，
     * 无需实现；只有「按库建连接、会话模式由登录主体决定」的方言（SQL Server 的
     * {@code DEFAULT_SCHEMA}）需要回答，其余方言返回 {@code null} 表示无此维度。
     *
     * @param database 库名称，可为空，空时取配置库
     * @return 会话默认模式，无法确定时返回 {@code null}
     */
    default String defaultSchema(String database) {
        return null;
    }

    /**
     * 获取当前（最近一次使用）的数据库名称
     * <p>
     * 仅当方言存在库（database/catalog）层级时返回，否则返回 {@code null}。
     * 取值由连接管理器维护：最近一次记录优先，其次已建立连接的实际 catalog 或配置默认库。
     *
     * @return 数据库名称，无法确定时返回 {@code null}
     */
    default String currentDatabase() {
        if (this.getDialect() == null || !this.getDialect().supportDatabase()) {
            return null;
        }
        return this.getConnManager().currentDatabase();
    }

    /**
     * 获取当前（最近一次使用）的模式名称
     * <p>
     * 仅当方言存在模式（schema）层级时返回，否则返回 {@code null}。
     * 取值由连接管理器维护：最近一次记录优先，其次已建立连接的实际会话模式。
     *
     * @return 模式名称，无法确定时返回 {@code null}
     */
    default String currentSchema() {
        if (this.getDialect() == null || !this.getDialect().supportSchema()) {
            return null;
        }
        return this.getConnManager().currentSchema();
    }

    /**
     * 获取当前作用域
     * <p>
     * 按方言层级组合：同时存在库与模式时为「库.模式」，只有库时为库名，
     * 只有模式时为模式名，均不存在时为 {@code null}。
     *
     * @return 当前作用域，无法确定时返回 {@code null}
     */
    default String currentScope() {
        DBDialect dialect = this.getDialect();
        if (dialect == null) {
            return null;
        }
        String database = this.currentDatabase();
        String schema = this.currentSchema();
        if (dialect.supportDatabase() && dialect.supportSchema()) {
            if (StringUtil.isNotBlank(database) && StringUtil.isNotBlank(schema)) {
                return database + "." + schema;
            }
            return StringUtil.isNotBlank(database) ? database : schema;
        }
        if (dialect.supportDatabase()) {
            return StringUtil.isNotBlank(database) ? database : null;
        }
        return StringUtil.isNotBlank(schema) ? schema : null;
    }

    /**
     * 获取默认连接
     *
     * @return 连接
     * @throws Exception 异常
     */
    default Connection connection() throws Exception {
        return this.getConnManager().connection();
    }

    /**
     * 按单作用域获取连接
     * <p>
     * 单作用域参数的归属由方言的 {@link DBScopeLevel} 决定。
     *
     * @param scope 库名称或者模式名称
     * @return 连接
     * @throws Exception 异常
     */
    default Connection connection(String scope) throws Exception {
        DBScopeLevel level = this.getDialect().scopeLevel();
        return this.connection(level.database(scope), level.schema(scope));
    }

    /**
     * 按库 + 模式获取连接
     * <p>
     * 不同数据库的连接划分方式不同，统一在此按方言分流，
     * 客户端实现方法体时只需传入两个层级名称即可。
     *
     * @param database 库名称，可为空
     * @param schema   模式名称，可为空
     * @return 连接
     * @throws Exception 异常
     */
    default Connection connection(String database, String schema) throws Exception {
        DBConnectionScope scope = this.getDialect().connectionScope();
        Connection connection = switch (scope) {
            case SINGLE -> this.getConnManager().connection();
            case SCHEMA -> this.getConnManager().connection(schema);
            case DATABASE -> this.getConnManager().connection(database);
            case DATABASE_SCHEMA -> this.getConnManager().connection(database, schema);
        };
        this.getConnManager().recordScope(database, schema);
        return connection;
    }

    /**
     * 获取连接（按作用域）
     *
     * @param scope 作用域
     * @return 连接
     * @throws Exception 异常
     */
    default Connection connection(DBScope scope) throws Exception {
        return this.connection(scope.getDbName(), scope.getSchema());
    }

    /**
     * 新建连接
     * <p>
     * 按方言的连接作用域（单连接/模式/库/库+模式）解析实际作用域后创建连接。
     * 这里每个分支都必须走 {@code newConnection}：作用域只决定把哪个名称交给连接管理器，
     * 不能复用作用域缓存中的既有连接，否则「新建」会拿到别人正在改 autoCommit 的连接
     * （按库划分的方言尤其容易踩：库级缓存是全局共用的）。
     *
     * @param database 库名称，可为空
     * @param schema   模式名称，可为空
     * @return 连接
     * @throws Exception 异常
     */
    default Connection newConnection(String database, String schema) throws Exception {
        DBConnectionScope scope = this.getDialect().connectionScope();
        return switch (scope) {
            case SINGLE -> this.getConnManager().newConnection(null);
            case SCHEMA -> this.getConnManager().newConnection(schema);
            case DATABASE -> this.getConnManager().newConnection(database);
            case DATABASE_SCHEMA -> this.getConnManager().newConnection(database, schema);
        };
    }

    /**
     * 获取连接管理器
     *
     * @return 连接管理器
     */
    DBConnManager getConnManager();

    /**
     * 获取属性列表
     *
     * @return 结果
     */
    Map<String, Object> getProperties();

    /**
     * 获取属性
     *
     * @param key 键
     * @param <T> 属性类型
     * @return 属性
     */
    default <T> T getProperty(String key) {
        return this.getProperties() == null || key == null ? null : (T) this.getProperties().get(key);
    }

    /**
     * 是否有此属性
     *
     * @param key 键
     * @return 结果
     */
    default boolean hasProperty(String key) {
        return this.getProperties() != null && this.getProperties().containsKey(key);
    }

    /**
     * 添加属性
     *
     * @param key   键
     * @param value 值
     */
    default void putProperty(String key, Object value) {
        if (key != null && value != null) {
            this.getProperties().put(key, value);
        }
    }

    /**
     * 构造表对象，便于调用对象化入口时不必手写方言与基础字段。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     表名称
     * @return 表对象
     */
    default DBTable table(String database, String schema, String name) {
        DBTable object = new DBTableBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造视图对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     视图名称
     * @return 视图对象
     */
    default DBView view(String database, String schema, String name) {
        DBView object = new DBViewBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造索引对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     索引名称
     * @return 索引对象
     */
    default DBIndex index(String database, String schema, String name) {
        DBIndex object = new DBIndexBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造触发器对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     触发器名称
     * @return 触发器对象
     */
    default DBTrigger trigger(String database, String schema, String name) {
        DBTrigger object = new DBTriggerBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造类型对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     类型名称
     * @return 类型对象
     */
    default DBType type(String database, String schema, String name) {
        DBType object = new DBTypeBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    // 已停用：对象类型与级联标志直接设置在 DBType 对象上，原文按项目约定保留待清理。
//    /**
//     * 构造类型对象，并指定对象类型。
//     *
//     * @param database   库名称
//     * @param schema     模式名称
//     * @param name       类型名称
//     * @param objectType 对象类型
//     * @return 类型对象
//     */
//    default DBType type(String database, String schema, String name, String objectType) {
//        return this.type(database, schema, name, objectType, false);
//    }
//
//    /**
//     * 构造类型对象，并指定对象类型与级联标志。
//     *
//     * @param database   库名称
//     * @param schema     模式名称
//     * @param name       类型名称
//     * @param objectType 对象类型
//     * @param cascade    是否级联删除依赖对象
//     * @return 类型对象
//     */
//    default DBType type(String database, String schema, String name, String objectType, boolean cascade) {
//        DBType object = new DBTypeBase(this.getDialect());
//        object.setDbName(database);
//        object.setSchema(schema);
//        object.setName(name);
//        object.setObjectType(objectType);
//        object.setCascade(cascade);
//        return object;
//    }

    /**
     * 构造序列对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     序列名称
     * @return 序列对象
     */
    default DBSequence sequence(String database, String schema, String name) {
        DBSequence object = new DBSequenceBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造函数对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     函数名称
     * @return 函数对象
     */
    default DBFunction function(String database, String schema, String name) {
        DBFunction object = new DBFunctionBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造过程对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     过程名称
     * @return 过程对象
     */
    default DBProcedure procedure(String database, String schema, String name) {
        DBProcedure object = new DBProcedureBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造事件对象。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param name     事件名称
     * @return 事件对象
     */
    default DBEvent event(String database, String schema, String name) {
        DBEvent object = new DBEventBase(this.getDialect());
        object.setDbName(database);
        object.setSchema(schema);
        object.setName(name);
        return object;
    }

    /**
     * 构造索引查询参数（按表查询）。
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param tableName 表名称
     * @return 查询参数
     */
    default DBIndexSelectParam indexesParam(String database, String schema, String tableName) {
        DBIndexSelectParam param = new DBIndexSelectParam(database, schema, null);
        param.setTableName(tableName);
        this.applyScope(param, database, schema);
        return param;
    }

    /**
     * 构造表查询参数（完整信息）。
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param tableName 表名称
     * @return 查询参数
     */
    default DBTableSelectParam tableParam(String database, String schema, String tableName) {
        return this.tableParam(database, schema, tableName, true);
    }

    /**
     * 构造表查询参数。
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param tableName 表名称
     * @param full      是否查询完整信息
     * @return 查询参数
     */
    default DBTableSelectParam tableParam(String database, String schema, String tableName, boolean full) {
        DBTableSelectParam param = new DBTableSelectParam(database, schema);
        param.setTableName(tableName);
        param.setFull(full);
        this.applyScope(param, database, schema);
        return param;
    }

    /**
     * 构造视图查询参数。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param viewName 视图名称
     * @return 查询参数
     */
    default DBViewSelectParam viewParam(String database, String schema, String viewName) {
        DBViewSelectParam param = new DBViewSelectParam(database, schema, viewName);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return param;
    }

    /**
     * 构造函数查询参数。
     *
     * @param database    库名称
     * @param schema      模式名称
     * @param functionName 函数名称
     * @return 查询参数
     */
    default DBFunctionSelectParam functionParam(String database, String schema, String functionName) {
        DBFunctionSelectParam param = new DBFunctionSelectParam(database, schema, functionName);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return param;
    }

    /**
     * 构造过程查询参数。
     *
     * @param database     库名称
     * @param schema       模式名称
     * @param procedureName 过程名称
     * @return 查询参数
     */
    default DBProcedureSelectParam procedureParam(String database, String schema, String procedureName) {
        DBProcedureSelectParam param = new DBProcedureSelectParam(database, schema, procedureName);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return param;
    }

    /**
     * 构造事件查询参数。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param eventName 事件名称
     * @return 查询参数
     */
    default DBEventSelectParam eventParam(String database, String schema, String eventName) {
        DBEventSelectParam param = new DBEventSelectParam(database, schema, eventName);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return param;
    }

    /**
     * 开启/关闭外键约束检查（会话级）
     * <p>
     * 仅 MySQL、MariaDB 等支持会话开关的方言覆写；不支持的方言保持空实现，
     * 由数据库自身约束策略决定。
     *
     * @param database 库名称，可为空
     * @param enabled  是否启用
     */
    default void setForeignKeyChecks(String database, boolean enabled) {

    }

    /**
     * 开启/关闭自增列显式插入（会话级）
     * <p>
     * SQL Server、达梦等需要 {@code SET IDENTITY_INSERT} 的方言覆写。
     *
     * @param param 库名称，可为空；模式名称，可为空；表名称；是否启用
     */
    default void setIdentityInsert(DBTableIdentityParam param) {

    }

    /**
     * 是否只读模式
     *
     * @return 结果
     */
    boolean isReadonly();

    /**
     * 查询表空间列表
     * <p>
     * 仅 PostgreSQL、Oracle、DB2、SQL Server 等有独立表空间概念的方言需要实现；
     * MySQL、SQLite 等无此概念时保持空列表，不要为对齐接口而硬造结果。
     *
     * @return 表空间列表
     */
    default List<String> tableSpaces() {
        return List.of();
    }

    // ===== 库与模式 =====

    /**
     * 创建数据库对象
     * <p>统一库编辑页面通过此入口获取方言对应的数据库对象，避免页面依赖具体方言实现类。</p>
     *
     * @return 数据库对象
     */
    default DBDatabase newDatabase() {
        return null;
    }

    /**
     * 创建模式对象
     * <p>统一模式编辑页面通过此入口获取方言对应的模式对象，避免页面依赖具体方言实现类。</p>
     *
     * @return 模式对象
     */
    default DBSchema newSchema() {
        return null;
    }

    /**
     * 是否支持数据库字符集属性
     *
     * @return 结果
     */
    default boolean supportDatabaseCharset() {
        return false;
    }

    /**
     * 是否支持数据库排序规则属性
     *
     * @return 结果
     */
    default boolean supportDatabaseCollation() {
        return false;
    }

    /**
     * 是否支持数据库所有者属性
     *
     * @return 结果
     */
    default boolean supportDatabaseOwner() {
        return false;
    }

    /**
     * 是否支持数据库编码属性
     *
     * @return 结果
     */
    default boolean supportDatabaseEncoding() {
        return false;
    }

    /**
     * 是否支持数据库注释属性
     *
     * @return 结果
     */
    default boolean supportDatabaseComment() {
        return false;
    }

    /**
     * 是否支持编辑数据库注释
     * <p>部分数据库只支持创建时指定注释、不支持后续修改，此时编辑页仅展示不可编辑。</p>
     *
     * @return 结果
     */
    default boolean supportDatabaseCommentUpdate() {
        return false;
    }

    /**
     * 查询指定字符集的排序规则列表
     * <p>返回非空列表时，排序规则使用下拉选择；空列表时由页面按文本输入处理。</p>
     *
     * @param charset 字符集
     * @return 排序规则列表
     */
    default List<String> collations(String charset) {
        return List.of();
    }

    /**
     * 是否支持模式用户密码属性
     *
     * @return 结果
     */
    default boolean supportSchemaPassword() {
        return false;
    }

    /**
     * 是否支持模式所有者属性
     *
     * @return 结果
     */
    default boolean supportSchemaOwner() {
        return false;
    }

    /**
     * 是否支持模式重命名
     *
     * @return 结果
     */
    default boolean supportSchemaRename() {
        return false;
    }

    /**
     * 获取模式默认所有者
     *
     * @return 默认所有者
     */
    default String schemaDefaultOwner() {
        return null;
    }

    /**
     * 判断模式是否存在
     *
     * @param database 数据库名称
     * @param schema   模式名称
     * @return 结果
     */
    default boolean existSchema(String database, String schema) {
        return false;
    }

    /**
     * 查询库列表
     *
     * @param <T> 泛型类型
     * @return 库列表
     */
    default <T extends DBDatabase> List<T> selectDatabases() {
        return List.of();
    }

    /**
     * 查询库名称列表
     * <p>
     * 默认返回空列表；支持库的方言可覆写此方法以返回真实名称。
     *
     * @return 库名称列表
     */
    default List<String> databaseNames() {
        return List.of();
    }

    /**
     * 查询模式列表
     *
     * @param <T> 泛型类型
     * @return 模式列表
     */
    default <T extends DBSchema> List<T> selectSchemas() {
        return this.selectSchemas(null);
    }

    /**
     * 查询指定库下的模式列表
     *
     * @param database 库名称，为空时使用当前库
     * @param <T> 泛型类型
     * @return 模式列表
     */
    default <T extends DBSchema> List<T> selectSchemas(String database) {
        return List.of();
    }

    /**
     * 查询数据库信息
     * <p>
     * 通用实现：从 {@link #selectDatabases()} 中按名称匹配，方言无需重复实现。
     *
     * @param name 数据库名称
     * @param <T> 泛型类型
     * @return 数据库对象
     */
    default <T extends DBDatabase> T database(String name) {
        if (StringUtil.isBlank(name)) {
            return null;
        }
        return this.<T>selectDatabases().stream()
                .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), name))
                .findFirst()
                .orElse(null);
    }

    //    /**
    //     * 查询单个表
    //     *
    //     * @param schema    库名称或者模式名称
    //     * @param tableName 表名称
    //     * @param <T>       表类型
    //     * @return 表
    //     */
    //    default <T extends DBTable> T selectTable(String schema, String tableName) {
    //        return this.selectTable(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema), tableName);
    //    }

    //    /**
    //     * 查询模式信息
    //     *
    //     * @param schema 模式名称
    //     * @return 模式对象
    //     */
    //    @Deprecated
    //    default <T extends DBSchema> T schema(String schema) {
    //        return null;
    //    }

    /**
     * 查询模式信息
     * <p>
     * 通用实现：从 {@link #selectSchemas(String)} 中按名称匹配，方言无需重复实现。
     *
     * @param schema 模式名称
     * @param <T> 泛型类型
     * @param dbName 数据库名称
     * @return 模式对象
     */
    default <T extends DBSchema> T schema(String dbName, String schema) {
        if (StringUtil.isBlank(schema)) {
            return null;
        }
        return this.<T>selectSchemas(dbName).stream()
                .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), schema))
                .findFirst()
                .orElse(null);
    }

    /**
     * 库是否存在
     *
     * @param name 库名称
     * @return 是否存在
     */
    default boolean existDatabase(String name) {
        return this.database(name) != null;
    }

    /**
     * 创建库
     * <p>
     * DB2 的 CREATE DATABASE 是实例级命令，只能通过命令行（或在实例附件状态下）执行，
     * JDBC 连接没有该能力，此处保留方法以维持三级入口的完整性。
     *
     * @param database 库对象
     */
    default void createDatabase(DBDatabase database) {

    }

    /**
     * 创建模式
     *
     * @param schema 模式
     */
    default void createSchema(DBSchema schema) {

    }

    /**
     * 修改库
     * <p>
     * DB2 的库属性（页大小、排序规则、字符集等）在创建后不可修改，重命名与删除同样属于实例级操作，
     * JDBC 连接无法完成，此处保留方法以维持三级入口的完整性。
     *
     * @param database 库对象
     * @return 是否成功
     */
    default boolean alterDatabase(DBDatabase database) {
        return false;
    }

    /**
     * 修改模式
     *
     * @param schema 模式
     * @return 修改成功返回true，否则返回false
     */
    default boolean alterSchema(DBSchema schema) {
        return false;
    }

    /**
     * 删除库
     * <p>
     * DB2 的 DROP DATABASE 是实例级命令，JDBC 连接无法完成，此处保留方法以维持三级入口的完整性。
     *
     * @param database 库名称
     * @return 是否成功
     */
    default boolean dropDatabase(String database) {
        return false;
    }

    /**
     * 删除模式
     * <p>
     * 默认不支持；方言按自身模式语义覆写。
     *
     * @param database 库名称，可为空
     * @param schema   模式名称
     * @return 是否删除成功
     */
    default boolean dropSchema(String database, String schema) {
        return false;
    }

    // ===== 表 =====

    // 已下线：查询父表统一由 selectParentTables(database, schema, table) 提供

    /**
     * 查询父表
     * <p>
     * 通用实现：从 {@link #selectForeignKeys(DBForeignKeySelectParam)} 的结果中取引用表名称，
     * 方言只需保证外键查询正确回填 {@link DBForeignKey#getReferencedTable()}。
     *
     * @param object 库名称，可为空；模式名称；表名称
     * @return 父表名称列表
     */
    default List<String> selectParentTables(DBTable object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String table = object.getName();
        DBForeignKeySelectParam param = new DBForeignKeySelectParam(database, schema, table);
        this.applyScope(param, database, schema);
        return this.<DBForeignKey>selectForeignKeys(param).stream()
                .map(DBForeignKey::getReferencedTable)
                .filter(StringUtil::isNotBlank)
                .distinct()
                .toList();
    }

    //    /**
    //     * 查询表列表（简要信息）
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 表列表
    //     */
    //    default <T extends DBTable> List<T> selectTablesSimple(String schema) {
    //        return this.selectTablesSimple(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema));
    //    }

    /**
     * 查询单个表（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 表
     */
    default <T extends DBTable> T selectTable(DBTableSelectParam param) {
        return null;
    }

    /**
     * 查询单个表
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param tableName 表名称
     * @param <T>       表类型
     * @return 表
     */
//    /**
//     * 查询单个表
//     *
//     * @param database  库名称
//     * @param schema    模式名称
//     * @param tableName 表名称
//     * @param <T>       表类型
//     * @return 表
//     */
//    default <T extends DBTable> T selectTable(String database, String schema, String tableName) {
//        DBTableSelectParam param = new DBTableSelectParam(database, schema);
//        param.setFull(true);
//        param.setTableName(tableName);
//        this.applyScope(param, database, schema);
//        return this.selectTable(param);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 查询单个表（简要信息）
     *
     * @param param 库名称；模式名称；表名称
     * @param <T> 泛型类型
     * @return 表
     */
    default <T extends DBTable> T selectTableSimple(DBTableSelectParam param) {
        param.setFull(false);
        this.applyScope(param, param.getDbName(), param.getSchema());
        return this.selectTable(param);
    }

    /**
     * 查询表列表（方言实现）
     * <p>
     * 参数语义约定：{@code dbName + schema} 是通用作用域；{@code tableName} 非空时
     * 只查该表（表设计页签按名称取单表），为空时查作用域下全部表；
     * {@code full} 决定是否补建表语句等重量级信息。
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 表列表
     */
    default <T extends DBTable> List<T> selectTables(DBTableSelectParam param) {
        return List.of();
    }

    /**
     * 查询表列表
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 表列表
     */
    default <T extends DBTable> List<T> selectTables(String database, String schema) {
        DBTableSelectParam param = new DBTableSelectParam(database, schema);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return this.selectTables(param);
    }

    //    /**
    //     * 查询表列表
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 表列表
    //     */
    //    default <T extends DBTable> List<T> selectTables(String schema) {
    //        return this.selectTables(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema));
    //    }

    /**
     * 查询表列表（简要信息）
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 表列表
     */
    default <T extends DBTable> List<T> selectTablesSimple(String database, String schema) {
        DBTableSelectParam param = new DBTableSelectParam(database, schema);
        param.setFull(false);
        this.applyScope(param, database, schema);
        return this.selectTables(param);
    }

    /**
     * 创建表
     *
     * @param param 创建参数
     */
    default void createTable(DBTableCreateParam<?> param) {

    }

    /**
     * 修改表
     *
     * @param param 修改参数
     */
    default void alertTable(DBTableAlertParam<?> param) {

    }

    /**
     * 重命名表
     *
     * @param param 库名称；模式名称；表原名；表新名
     */
    default void renameTable(DBRenameParam param) {
    }

    /**
     * 克隆表
     *
     * @param param 数据库；表名称；新表名称；是否包含数据；数据库名称
     * @return 克隆表名称
     */
    default String cloneTable(DBCloneParam param) {
        return null;
    }

    /**
     * 清空表
     * <p>
     * 通用实现：{@code DELETE FROM 限定名}，可回滚、不重置自增。
     * 需要重置自增请使用 {@link #truncateTable(String, String, String)}。
     *
     * @param object 库名称；模式名称；表名称
     */
    default void clearTable(DBTable object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String table = object.getName();
        if (StringUtil.isBlank(table)) {
            return;
        }
        String sql = "DELETE FROM " + DBUtil.wrap(database, schema, table, this.getDialect());
        this.executeSqlSimple(database, schema, sql);
    }

    //    /**
    //     * 清空表并重置自增
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @param table  表名称
    //     */
    //    default void truncateTable(String schema, String table) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.truncateTable(level.database(schema), level.schema(schema), table);
    //    }

    /**
     * 清空表并重置自增
     * <p>
     * 通用实现：{@code TRUNCATE TABLE 限定名}。
     * 方言若有差异（如 SQLite 用 {@code DELETE FROM} 替代）可覆写。
     *
     * @param object 库名称；模式名称；表名称
     */
    default void truncateTable(DBTable object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String table = object.getName();
        if (StringUtil.isBlank(table)) {
            return;
        }
        String sql = "TRUNCATE TABLE " + DBUtil.wrap(database, schema, table, this.getDialect());
        this.executeSqlSimple(database, schema, sql);
    }

    //    /**
    //     * 删除表
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @param table  表名称
    //     */
    //    default void dropTable(String schema, String table) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.dropTable(level.database(schema), level.schema(schema), table);
    //    }

    /**
     * 删除表
     * <p>
     * 通用实现：{@code DROP TABLE 限定名}。方言若有附加子句
     * （如 Oracle 的 {@code CASCADE CONSTRAINTS}、DB2 的 {@code DROP TABLE ... }）。
     *
     * @param object 库名称；模式名称；表名称
     */
    default void dropTable(DBTable object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String table = object.getName();
        if (StringUtil.isBlank(table)) {
            return;
        }
        String sql = "DROP TABLE " + DBUtil.wrap(database, schema, table, this.getDialect());
        this.executeSqlSimple(database, schema, sql);
    }

    /**
     * 表是否存在
     *
     * @param object 库名称；模式名称；表名称
     * @return 是否存在
     */
    default boolean existTable(DBTable object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String tableName = object.getName();
        DBTableSelectParam selectParam = new DBTableSelectParam(database, schema);
        selectParam.setTableName(tableName);
        selectParam.setFull(false);
        return this.selectTableSimple(selectParam) != null;
    }

    /**
     * 删除表（不存在时跳过）
     * <p>
     * 通用实现：先查简要表信息，存在才删除。方言若有原生
     * {@code DROP TABLE IF EXISTS}，可覆写以避免一次元数据查询。
     *
     * @param object 库名称；模式名称；表名称
     */
    default void dropTableIfExists(DBTable object) {
        String table = object.getName();
        if (StringUtil.isBlank(table)) {
            return;
        }
        if (this.existTable(object)) {
            this.dropTable(object);
        }
    }

    /**
     * 通过 {@code DBMS_METADATA.GET_DDL} 查询对象定义
     * <p>
     * 适用于 Oracle 系（Oracle、达梦）数据库，供各对象 {@code showCreate*} 复用。
     *
     * @param param 库名称；模式名称；对象类型，如 TABLE、VIEW、FUNCTION、PROCEDURE、TRIGGER、SEQUENCE；对象名称
     * @return 对象定义
     */
    default String showCreateDdl(DBObjectParam param) {
        String database = param.getDbName();
        String schema = param.getSchema();
        String objectType = param.getObjectType();
        String objectName = param.getName();
        String sql = "SELECT DBMS_METADATA.GET_DDL('" + objectType + "', ?) FROM DUAL";
        return this.queryString(database, schema, sql, objectName);
    }

    /**
     * 查询建表语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。默认从完整表定义取建表语句。
     *
     * @param table 表
     * @return 建表语句
     */
    default String showCreateTable(DBTable table) {
        if (table == null) {
            return null;
        }
        DBTableSelectParam selectParam = new DBTableSelectParam(table.getDbName(), table.getSchema());
        selectParam.setTableName(table.getName());
        selectParam.setFull(true);
        DBTable full = this.selectTable(selectParam);
        return full == null ? table.getCreateDefinition() : full.getCreateDefinition();
    }

    /**
     * 查询建表语句
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param tableName 表名称
     * @return 建表语句
     * @deprecated 零散参数不可控，改用 {@link #showCreateTable(DBTable)}
     */
    /**
     * 查询建表语句（过渡入口）
     *
     * @param database  库名称，可为空
     * @param schema    模式名称
     * @param tableName 表名称
     * @return 建表语句
     * @deprecated 改用对象入口 {@link #showCreateTable(DBTable)}
     */
//    @Deprecated

//    default String showCreateTable(String database, String schema, String tableName) {
//        DBTable table = new DBTableBase(this.getDialect());
//        table.setDbName(database);
//        table.setSchema(schema);
//        table.setName(tableName);
//        return this.showCreateTable(table);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 获取表数量
    //     *
    //     * @param dbName 库名称或者模式名称
    //     * @return 表数量
    //     */
    //    default int tableSize(String dbName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.tableSize(level.database(dbName), level.schema(dbName));
    //    }

    /**
     * 获取表数量
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 表数量
     */
    default int tableSize(String database, String schema) {
        return this.selectTables(database, schema).size();
    }

    // ===== 视图 =====

    //    /**
    //     * 查询视图列表（简要信息）
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 视图列表
    //     */
    //    default <T extends DBView> List<T> selectViewsSimple(String schema) {
    //        return this.selectViewsSimple(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema));
    //    }

    /**
     * 查询单个视图（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 视图
     */
    default <T extends DBView> T selectView(DBViewSelectParam param) {
        return null;
    }

    /**
     * 查询单个视图
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param viewName 视图名称
     * @param <T>      视图类型
     * @return 视图
     */
    /**
     * 查询视图（完整定义）
     *
     * @param database 库名称，可为空
     * @param schema   模式名称
     * @param viewName 视图名称
     * @param <T>      视图类型
     * @return 视图，不存在时返回 {@code null}
     */
//    @SuppressWarnings("unchecked")

//    default <T extends DBView> T selectView(String database, String schema, String viewName) {
//        DBViewSelectParam param = new DBViewSelectParam(database, schema, null);
//        param.setFull(true);
//        param.setViewName(viewName);
//        this.applyScope(param, database, schema);
//        return this.selectView(param);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 查询单个视图
    //     *
    //     * @param schema   库名称或者模式名称
    //     * @param viewName 视图名称
    //     * @param <T>      视图类型
    //     * @return 视图
    //     */
    //    default <T extends DBView> T selectView(String schema, String viewName) {
    //        return this.selectView(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema), viewName);
    //    }

    /**
     * 查询单个视图（简要信息）
     *
     * @param param 库名称；模式名称；视图名称
     * @param <T> 泛型类型
     * @return 视图
     */
    default <T extends DBView> T selectViewSimple(DBViewSelectParam param) {
        param.setFull(false);
        this.applyScope(param, param.getDbName(), param.getSchema());
        return this.selectView(param);
    }

    // 已停用：改用 DBViewSelectParam 入参，原文按项目约定保留待清理。
//    default <T extends DBView> T selectViewSimple(String database, String schema, String viewName) {
//        DBViewSelectParam param = new DBViewSelectParam(database, schema, null);
//        param.setFull(false);
//        param.setViewName(viewName);
//        this.applyScope(param, database, schema);
//        return this.selectView(param);
//    }

    /**
     * 查询视图列表（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 视图列表
     */
    default <T extends DBView> List<T> selectViews(DBViewSelectParam param) {
        return List.of();
    }

    /**
     * 查询视图列表
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 视图列表
     */
    default <T extends DBView> List<T> selectViews(String database, String schema) {
        DBViewSelectParam param = new DBViewSelectParam(database, schema, null);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return this.selectViews(param);
    }

    //    /**
    //     * 查询视图列表
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 视图列表
    //     */
    //    default <T extends DBView> List<T> selectViews(String schema) {
    //        return this.selectViews(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema));
    //    }

    /**
     * 查询视图列表（简要信息）
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 视图列表
     */
    default <T extends DBView> List<T> selectViewsSimple(String database, String schema) {
        DBViewSelectParam param = new DBViewSelectParam(database, schema, null);
        param.setFull(false);
        this.applyScope(param, database, schema);
        return this.selectViews(param);
    }

    //    /**
    //     * 查询建表语句
    //     *
    //     * @param schema    库名称或者模式名称
    //     * @param tableName 表名称
    //     * @return 建表语句
    //     */
    //    default String showCreateTable(String schema, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.showCreateTable(level.database(schema), level.schema(schema), tableName);
    //    }

    //    /**
    //     * 查询视图字段
    //     *
    //     * @param database 库名称
    //     * @param schema   模式名称
    //     * @param viewName 视图名称
    //     * @return 字段列表
    //     */
    //    default List<? extends DBColumn> viewColumns(String database, String schema, String viewName) {
    //        return this.viewColumns(new DBColumnSelectParam(database, schema, viewName));
    //    }

    /**
     * 查询视图字段（方言实现）
     *
     * @param param 参数
     * @return 字段列表
     */
    default List<? extends DBColumn> viewColumns(DBColumnSelectParam param) {
        return List.of();
    }

    /**
     * 查询视图记录列表
     *
     * @param param 参数
     * @return 记录列表
     */
    default List<? extends DBRecord> viewRecords(DBRecordSelectParam<?, ?> param) {
        return List.of();
    }

    /**
     * 视图是否存在
     *
     * @param object 库名称；模式名称；视图名称
     * @return 是否存在
     */
    default boolean existView(DBView object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String viewName = object.getName();
        DBViewSelectParam selectParam = new DBViewSelectParam(database, schema, viewName);
        selectParam.setFull(true);
        return this.selectView(selectParam) != null;
    }

    //    /**
    //     * 查询作用域下的索引列表
    //     *
    //     * @param scope 库名称或者模式名称
    //     * @return 索引列表
    //     */
    //    default <T extends DBIndex> List<T> selectIndexes(String scope) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        DBIndexSelectParam param = new DBIndexSelectParam(level.database(scope), level.schema(scope), null);
    //        this.applyScope(param, scope);
    //        return this.selectIndexes(param);
    //    }

    /**
     * 创建视图
     *
     * @param param 参数
     */
    default void createView(DBViewCreateParam<?> param) {

    }

    /**
     * 修改视图
     *
     * @param param 参数
     */
    default void alertView(DBViewAlertParam<?> param) {

    }

    //    /**
    //     * 清空表
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @param table  表名称
    //     */
    //    default void clearTable(String schema, String table) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.clearTable(level.database(schema), level.schema(schema), table);
    //    }

    /**
     * 重命名视图
     *
     * @param param 库名称；模式名称；原视图名称；新视图名称
     */
    default void renameView(DBRenameParam param) {

    }

    /**
     * 克隆视图
     *
     * @param param 库名称；模式名称；原视图名称；新视图名称
     */
    default void cloneView(DBCloneParam param) {

    }

    //    /**
    //     * 查询单个视图（简要信息）
    //     *
    //     * @param schema   库名称或者模式名称
    //     * @param viewName 视图名称
    //     * @return 视图
    //     */
    //    default <T extends DBView> T selectViewSimple(String schema, String viewName) {
    //        return this.selectViewSimple(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema), viewName);
    //    }

    //    /**
    //     * 视图是否存在
    //     *
    //     * @param schema   库名称或者模式名称
    //     * @param viewName 视图名称
    //     * @return 是否存在
    //     */
    //    default boolean existView(String schema, String viewName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.existView(level.database(schema), level.schema(schema), viewName);
    //    }

    /**
     * 删除视图
     * <p>
     * 通用实现：{@code DROP VIEW 限定名}。方言若有附加子句（如 CASCADE）可覆写。
     *
     * @param view 视图
     */
    default void dropView(DBView view) {
        if (view == null || StringUtil.isBlank(view.getName())) {
            return;
        }
        String sql = "DROP VIEW " + DBUtil.wrap(view.getDbName(), view.getSchema(), view.getName(), this.getDialect());
        this.executeSqlSimple(view.getDbName(), view.getSchema(), sql);
    }

    /**
     * 删除视图（不存在时跳过）
     * <p>
     * 先按名称查出真实的视图对象再删除：部分方言的 `dropView` 依赖具体视图实现类型
     * （如 MySQL/MariaDB/H2 会读取视图自身的库名），传入临时构造的基类对象会类型转换失败。
     *
     * @param object 库名称；模式名称；视图名称
     */
    default void dropViewIfExists(DBView object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String viewName = object.getName();
        if (StringUtil.isBlank(viewName)) {
            return;
        }
        DBViewSelectParam param = new DBViewSelectParam(database, schema, viewName);
        this.applyScope(param, database, schema);
        DBView view = this.<DBView>selectViews(param).stream()
                .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), viewName))
                .findFirst()
                .orElse(null);
        if (view != null) {
            this.dropView(view);
        }
    }

    //    /**
    //     * 查询建视图语句
    //     *
    //     * @param schema   库名称或者模式名称
    //     * @param viewName 视图名称
    //     * @return 建视图语句
    //     */
    //    default String showCreateView(String schema, String viewName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.showCreateView(level.database(schema), level.schema(schema), viewName);
    //    }

    /**
     * 查询建视图语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。
     *
     * @param view 视图
     * @return 建视图语句
     */
    default String showCreateView(DBView view) {
        if (view == null) {
            return null;
        }
        DBViewSelectParam selectParam = new DBViewSelectParam(view.getDbName(), view.getSchema(), view.getName());
        selectParam.setFull(true);
        DBView full = this.selectView(selectParam);
        return full == null ? view.getDefinition() : full.getDefinition();
    }

    /**
     * 查询建视图语句
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param viewName 视图名称
     * @return 建视图语句
     * @deprecated 零散参数不可控，改用 {@link #showCreateView(DBView)}
     */
    /**
     * 查询建视图语句（过渡入口）
     *
     * @param database 库名称，可为空
     * @param schema   模式名称
     * @param viewName 视图名称
     * @return 建视图语句
     * @deprecated 改用对象入口 {@link #showCreateView(DBView)}
     */
//    @Deprecated

//    default String showCreateView(String database, String schema, String viewName) {
//        DBView view = new DBViewBase(this.getDialect());
//        view.setDbName(database);
//        view.setSchema(schema);
//        view.setName(viewName);
//        return this.showCreateView(view);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 获取视图数量
    //     *
    //     * @param dbName 库名称或者模式名称
    //     * @return 视图数量
    //     */
    //    default int viewSize(String dbName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.viewSize(level.database(dbName), level.schema(dbName));
    //    }

    /**
     * 获取视图数量
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 视图数量
     */
    default int viewSize(String database, String schema) {
        return this.selectViews(database, schema).size();
    }

    // ===== 字段 =====

    /**
     * 查询表或视图的字段（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 字段列表
     */
    default <T extends DBColumn> List<T> selectColumns(DBColumnSelectParam param) {
        return null;
    }

    // ===== 约束与键 =====

    //    /**
    //     * 查询单个表（简要信息）
    //     *
    //     * @param schema    库名称或者模式名称
    //     * @param tableName 表名称
    //     * @param <T>       表类型
    //     * @return 表
    //     */
    //    default <T extends DBTable> T selectTableSimple(String schema, String tableName) {
    //        return this.selectTableSimple(this.getDialect().scopeLevel().database(schema),
    //                this.getDialect().scopeLevel().schema(schema), tableName);
    //    }

    //    /**
    //     * 重命名表
    //     *
    //     * @param schema  库名称或者模式名称
    //     * @param oldName 表原名
    //     * @param newName 表新名
    //     */
    //    default void renameTable(String schema, String oldName, String newName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.renameTable(level.database(schema), level.schema(schema), oldName, newName);
    //    }

    //    /**
    //     * 查询有外键的表
    //     *
    //     * @param schema 模式
    //     * @return 结果
    //     */
    //    default List<String> selectForeignKeyTables(String schema) {
    //        return this.selectForeignKeyTables(null, schema);
    //    }

    //    /**
    //     * 单作用域入口，按方言归属到库或模式。
    //     * 查询检查约束列表
    //     *
    //     * @param schema 模式名称
    //     * @return 检查约束列表
    //     */
    //    default <T extends DBCheck> List<T> selectChecks(String scope, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectChecks(level.database(scope), level.schema(scope), tableName);
    //    }

    /**
     * 单作用域入口，按方言归属到库或模式。
     * 查询检查约束列表
     *
     * @param schema    模式名称
     * @param tableName 表名称
     * @param <T> 泛型类型
     * @param database 数据库
     * @return 检查约束列表
     */
//    /**
//     * 单作用域入口，按方言归属到库或模式。
//     * 查询检查约束列表
//     *
//     * @param schema    模式名称
//     * @param tableName 表名称
//     * @param <T> 泛型类型
//     * @param database 数据库
//     * @return 检查约束列表
//     */
//    default <T extends DBCheck> List<T> selectChecks(String database, String schema, String tableName) {
//        return this.selectChecks(new DBCheckSelectParam(database, schema, tableName));
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 查询检查约束列表（方言实现）
     * <p>
     * 参数语义约定：{@code dbName + schema} 是通用作用域，直接用于 SQL 条件；
     * {@code tableName} 非空时收窄到该表，为空时查询作用域下全部检查约束；
     * {@code checkName} 非空时进一步收窄到指定约束。
     * 方言实现不得把可空条件写成固定的 {@code TABLE_NAME = ?}，否则空参数会静默查出 0 行。
     *
     * @param param 参数
     * @param <T> 泛型类型
     * @return 检查约束列表
     */
    default <T extends DBCheck> List<T> selectChecks(DBCheckSelectParam param) {
        return List.of();
    }

    /**
     * 查询有外键的表
     * <p>
     * 通用实现：遍历作用域下的简表列表，对每个表查询外键后筛选。
     * 方言若能用一条元数据 SQL 完成（如 PostgreSQL 的 information_schema），
     * 可覆写以提升性能。
     *
     * @param schema   模式
     * @param database 库名称
     * @return 结果
     */
    default List<String> selectForeignKeyTables(String database, String schema) {
        return this.<DBTable>selectTablesSimple(database, schema).stream()
                .map(DBTable::getName)
                .filter(name -> CollectionUtil.isNotEmpty(
                        this.<DBForeignKey>selectForeignKeys(new DBForeignKeySelectParam(database, schema, name))))
                .toList();
    }

    //    /**
    //     * 查询表的外键列表
    //     *
    //     * @param schema    库名称或者模式名称
    //     * @param tableName 表名称
    //     * @param <T>       外键类型
    //     * @return 外键列表
    //     */
    //    default <T extends DBForeignKey> List<T> selectForeignKeys(String schema, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectForeignKeys(level.database(schema), level.schema(schema), tableName);
    //    }

    /**
     * 查询表的外键列表
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param tableName 表名称
     * @param <T>       外键类型
     * @return 外键列表
     */
//    /**
//     * 查询表的外键列表
//     *
//     * @param database  库名称
//     * @param schema    模式名称
//     * @param tableName 表名称
//     * @param <T>       外键类型
//     * @return 外键列表
//     */
//    default <T extends DBForeignKey> List<T> selectForeignKeys(String database, String schema, String tableName) {
//        return this.selectForeignKeys(new DBForeignKeySelectParam(database, schema, tableName));
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 查询外键列表（方言实现）
     *
     * @param param 查询参数
     * @param <T>   外键类型
     * @return 外键列表
     */
    default <T extends DBForeignKey> List<T> selectForeignKeys(DBForeignKeySelectParam param) {
        return List.of();
    }

    //    /**
    //     * 查询指定模式中对象的字段。
    //     *
    //     * @param schema     模式名称
    //     * @param objectName 表或视图名称
    //     * @return 字段列表
    //     */
    //    default <T extends DBColumn> List<T> selectColumns(String schema, String objectName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectColumns(level.database(schema), level.schema(schema), objectName);
    //    }

    //    /**
    //     * 查询指定模式中对象的字段。
    //     *
    //     * @param dbName     数据库名称
    //     * @param schema     模式名称
    //     * @param objectName 表或视图名称
    //     * @return 字段列表
    //     */
    //    @SuppressWarnings("unchecked")
    //    default <T extends DBColumn> List<T> selectColumns(String dbName, String schema, String objectName) {
    //        DBColumnSelectParam param = new DBColumnSelectParam(dbName, schema, null);
    //        param.setTableName(objectName);
    //        this.applyScope(param, dbName, schema);
    //        return this.selectColumns(param);
    //    }

    //    /**
    //     * 查询主键字段名称
    //     *
    //     * @param schema    模式名称
    //     * @param tableName 表名称
    //     * @return 主键字段名称
    //     */
    //    default List<String> selectPrimaryKeys(String schema, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectPrimaryKeys(level.database(schema), level.schema(schema), tableName);
    //    }

    /**
     * 查询主键字段名称
     * <p>
     * 通用实现：从 {@link #selectColumns(DBColumnSelectParam)} 的结果中筛选主键列，
     * 方言只需保证列查询正确回填 {@link DBColumn#isPrimaryKey()}。
     *
     * @param object 数据库名称；模式名称；表名称
     * @return 主键字段名称
     */
    default List<String> selectPrimaryKeys(DBTable object) {
        String schema = object.getSchema();
        String dbName = object.getDbName();
        String tableName = object.getName();
        DBColumnSelectParam param = new DBColumnSelectParam(dbName, schema, tableName);
        this.applyScope(param, dbName, schema);
        return this.<DBColumn>selectColumns(param).stream()
                .filter(DBColumn::isPrimaryKey)
                .map(DBColumn::getName)
                .toList();
    }

    //    /**
    //     * 判断表是否存在主键
    //     *
    //     * @param schema    模式名称
    //     * @param tableName 表名称
    //     * @return 是否存在主键
    //     */
    //    default boolean existPrimaryKey(String schema, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.existPrimaryKey(level.database(schema), level.schema(schema), tableName);
    //    }

    /**
     * 判断表是否存在主键
     *
     * @param object 数据库名称；模式名称；表名称
     * @return 是否存在主键
     */
    default boolean existPrimaryKey(DBTable object) {
        return CollectionUtil.isNotEmpty(this.selectPrimaryKeys(object));
    }

    // ===== 索引 =====

    /**
     * 查询作用域下的索引列表（方言实现）
     * <p>
     * 参数语义约定：{@code tableName} 非空时只查该表的索引，为空时查作用域下全部索引；
     * {@code indexName} 非空时收窄到指定索引。
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 索引列表
     */
    default <T extends DBIndex> List<T> selectIndexes(DBIndexSelectParam param) {
        return List.of();
    }

    //    /**
    //     * 查询指定库、指定模式下的索引列表
    //     *
    //     * @param database 库名称，可为空
    //     * @param schema   模式名称
    //     * @return 索引列表
    //     */
    //    default <T extends DBIndex> List<T> selectIndexes(String scope, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectIndexes(level.database(scope), level.schema(scope), tableName);
    //    }

    /**
     * 查询指定表中的索引列表
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param tableName 表名称
     * @param <T> 泛型类型
     * @return 索引列表
     */
//    /**
//     * 查询指定表中的索引列表
//     *
//     * @param database  库名称
//     * @param schema    模式名称
//     * @param tableName 表名称
//     * @param <T> 泛型类型
//     * @return 索引列表
//     */
//    default <T extends DBIndex> List<T> selectIndexes(String database, String schema, String tableName) {
//        DBIndexSelectParam param = new DBIndexSelectParam(null, null, null);
//        param.setTableName(tableName);
//        this.applyScope(param, database, schema);
//        return this.<T>selectIndexes(param).stream()
//                .filter(item -> StringUtil.isBlank(tableName)
//                        || StringUtil.equalsIgnoreCase(item.getTableName(), tableName))
//                .sorted(Comparator.comparing(DBName::getName,
//                        String.CASE_INSENSITIVE_ORDER))
//                .toList();
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 查询索引定义
    //     *
    //     * @param scope     库名称或者模式名称
    //     * @param indexName 索引名称
    //     * @return 索引定义
    //     */
    //    default String selectIndexDefinition(String scope, String indexName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectIndexDefinition(level.database(scope), level.schema(scope), indexName);
    //    }

    /**
     * 查询索引定义
     *
     * @param object 库名称，可为空；模式名称；索引名称
     * @return 索引定义
     */
    default String selectIndexDefinition(DBIndex object) {
        return null;
    }

    //    /**
    //     * 索引是否存在
    //     *
    //     * @param scope     库名称或者模式名称
    //     * @param indexName 索引名称
    //     * @return 是否存在
    //     */
    //    default boolean existIndex(String scope, String indexName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.existIndex(level.database(scope), level.schema(scope), indexName);
    //    }

    /**
     * 索引是否存在
     * <p>
     * 统一入口：对象参数优先。
     *
     * @param index 索引
     * @return 是否存在
     */
    default boolean existIndex(DBIndex index) {
        if (index == null || StringUtil.isBlank(index.getName())) {
            return false;
        }
        DBIndexSelectParam param = new DBIndexSelectParam(index.getDbName(), index.getSchema(), index.getName());
        this.applyScope(param, index.getDbName(), index.getSchema());
        return CollectionUtil.isNotEmpty(this.selectIndexes(param));
    }

    /**
     * 索引是否存在（过渡入口）
     *
     * @param database  库名称，可为空
     * @param schema     模式名称
     * @param indexName 索引名称
     * @return 是否存在
     * @deprecated 改用对象入口 {@link #existIndex(DBIndex)}
     */
//    @Deprecated

//    default boolean existIndex(String database, String schema, String indexName) {
//        DBIndex index = new DBIndexBase(this.getDialect());
//        index.setDbName(database);
//        index.setSchema(schema);
//        index.setName(indexName);
//        return this.existIndex(index);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 删除索引
     * <p>
     * 两种方言语法：{@link DBDialect#indexDropOnTable()} 为真时索引名不可限定、
     * 所属表用 {@code ON} 指定（MySQL、MariaDB、SQL Server），否则把索引限定到
     * 模式（或库）（H2、SQLite、PostgreSQL、Oracle、DB2、达梦）。
     * 前者的索引对象允许不带表名，缺失时按作用域回查索引所属表。
     *
     * @param index 索引
     */
    default void dropIndex(DBIndex index) {
        if (index == null || StringUtil.isBlank(index.getName())) {
            return;
        }
        DBDialect dialect = this.getDialect();
        String indexName = index.getName();
        String tableName = index.getTableName();
        if (dialect.indexDropOnTable()) {
            if (StringUtil.isBlank(tableName)) {
                DBIndexSelectParam param = new DBIndexSelectParam(index.getDbName(), index.getSchema(), indexName);
                this.applyScope(param, index.getDbName(), index.getSchema());
                tableName = this.<DBIndex>selectIndexes(param).stream()
                        .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), indexName))
                        .map(DBIndex::getTableName)
                        .findFirst()
                        .orElse(null);
            }
            if (StringUtil.isBlank(tableName)) {
                return;
            }
            String sql = "DROP INDEX " + DBUtil.wrap(indexName, dialect)
                    + " ON " + DBUtil.wrap(index.getDbName(), index.getSchema(), tableName, dialect);
            this.executeIndexSql(index.getDbName(), index.getSchema(), List.of(sql));
            return;
        }
        String sql = "DROP INDEX " + DBUtil.wrap(index.getDbName(), index.getSchema(), indexName, dialect);
        this.executeIndexSql(index.getDbName(), index.getSchema(), List.of(sql));
    }

    /**
     * 删除索引（不存在时跳过）
     *
     * @param object 库名称，可为空；模式名称；索引名称
     */
    default void dropIndexIfExists(DBIndex object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String indexName = object.getName();
        if (StringUtil.isBlank(indexName)) {
            return;
        }
        DBIndex index = new DBIndexBase(this.getDialect());
        index.setDbName(database);
        index.setSchema(schema);
        index.setName(indexName);
        if (this.existIndex(index)) {
            this.dropIndex(index);
        }
    }

    //    /**
    //     * 查询指定库、指定模式下的触发器列表
    //     *
    //     * @return 触发器列表
    //     */
    //    default <T extends DBTrigger> List<T> selectTriggers(String scope, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectTriggers(level.database(scope), level.schema(scope), tableName);
    //    }

    //    /**
    //     * 查询指定表的触发器列表
    //     *
    //     * @param database  库名称
    //     * @param schema    模式名称
    //     * @param tableName 表名称
    //     * @param <T>       触发器类型
    //     * @return 触发器列表
    //     */
    //    default <T extends DBTrigger> List<T> selectTriggers(String database, String schema, String tableName) {
    //        DBTriggerSelectParam param = new DBTriggerSelectParam(database, schema, null);
    //        param.setFull(true);
    //        param.setTableName(tableName);
    //        this.applyScope(param, database, schema);
    //        return this.selectTriggers(param);
    //    }

    //    /**
    //     * 查询作用域下的全部触发器
    //     *
    //     * @param scope 库名称或者模式名称
    //     * @return 触发器列表
    //     */
    //    default <T extends DBTrigger> List<T> selectTriggers(String scope) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        DBTriggerSelectParam param = new DBTriggerSelectParam(level.database(scope), level.schema(scope), null);
    //        param.setFull(true);
    //        this.applyScope(param, scope);
    //        return this.selectTriggers(param);
    //    }

    //    /**
    //     * 查询触发器定义
    //     *
    //     * @param scope       库名称或者模式名称
    //     * @param triggerName 触发器名称
    //     * @return 触发器定义
    //     */
    //    default String selectTriggerDefinition(String scope, String triggerName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectTriggerDefinition(level.database(scope), level.schema(scope), triggerName);
    //    }

    // 已停用：零散参数不可控，删除索引统一使用 dropIndex(DBIndex)
    //    default void dropIndex(String database, String schema, String indexName, String tableName) {
    //        DBIndex index = new DBIndexBase();
    //        index.setSchema(schema);
    //        index.setName(indexName);
    //        index.setDbName(database);
    //        index.setTableName(tableName);
    //        this.dropIndex(index);
    //    }

    /**
     * 查询建索引语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。默认取索引对象自带的创建定义。
     *
     * @param index 索引
     * @return 建索引语句
     */
    default String showCreateIndex(DBIndex index) {
        return index == null ? null : index.getCreateDefinition();
    }

    /**
     * 执行索引相关 SQL（指定库）
     *
     * @param database 库名称，可为空
     * @param schema    模式名称
     * @param sqlList  SQL 列表
     */
    default void executeIndexSql(String database, String schema, List<String> sqlList) {
        this.executeSqlList(database, schema, sqlList);
    }

    // ===== 触发器 =====

    /**
     * 查询作用域下的触发器列表（方言实现）
     * <p>
     * 参数语义约定：{@code tableName} 非空时只查该表的触发器，
     * {@code triggerName} 非空时收窄到指定触发器。
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 触发器列表
     */
    default <T extends DBTrigger> List<T> selectTriggers(DBTriggerSelectParam param) {
        return List.of();
    }

    //    /**
    //     * 触发器是否存在
    //     *
    //     * @param scope       库名称或者模式名称
    //     * @param triggerName 触发器名称
    //     * @return 是否存在
    //     */
    //    default boolean existTrigger(String scope, String triggerName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.existTrigger(level.database(scope), level.schema(scope), triggerName);
    //    }

    /**
     * 触发器是否存在
     * <p>
     * 统一入口：对象参数优先。
     *
     * @param trigger 触发器
     * @return 是否存在
     */
    default boolean existTrigger(DBTrigger trigger) {
        if (trigger == null || StringUtil.isBlank(trigger.getName())) {
            return false;
        }
        DBTriggerSelectParam param = new DBTriggerSelectParam(
                trigger.getDbName(), trigger.getSchema(), trigger.getName());
        this.applyScope(param, trigger.getDbName(), trigger.getSchema());
        return CollectionUtil.isNotEmpty(this.selectTriggers(param));
    }

    /**
     * 触发器是否存在（过渡入口）
     *
     * @param database    库名称，可为空
     * @param schema       模式名称
     * @param triggerName 触发器名称
     * @return 是否存在
     * @deprecated 改用对象入口 {@link #existTrigger(DBTrigger)}
     */
//    @Deprecated

//    default boolean existTrigger(String database, String schema, String triggerName) {
//        DBTrigger trigger = new DBTriggerBase(this.getDialect());
//        trigger.setDbName(database);
//        trigger.setSchema(schema);
//        trigger.setName(triggerName);
//        return this.existTrigger(trigger);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 删除触发器
     *
     * @param trigger 触发器
     */
    default void dropTrigger(DBTrigger trigger) {

    }

    /**
     * 删除触发器（不存在时跳过）
     *
     * @param trigger 触发器
     */
    default void dropTriggerIfExists(DBTrigger trigger) {
        if (trigger == null || StringUtil.isBlank(trigger.getName())) {
            return;
        }
        if (this.existTrigger(trigger)) {
            this.dropTrigger(trigger);
        }
    }

//    /**
//     * 删除触发器（不存在时跳过）
//     *
//     * @param database    库名称
//     * @param schema      模式名称
//     * @param triggerName 触发器名称
//     */
//    default void dropTriggerIfExists(DBTrigger object) {
//        String database = object.getDbName();
//        String schema = object.getSchema();
//        String dbName = object.getDbName();
//        String triggerName = object.getName();
//        DBTrigger trigger = new DBTriggerBase(this.getDialect());
//        trigger.setDbName(database);
//        trigger.setSchema(schema);
//        trigger.setName(triggerName);
//        this.dropTriggerIfExists(trigger);
//    }
    // 已停用：统一由 dropTriggerIfExists(DBTrigger) 提供，原文按项目约定保留。

    //    /**
    //     * 删除触发器
    //     *
    //     * @param scope       库名称或者模式名称
    //     * @param triggerName 触发器名称
    //     * @param tableName   表名称
    //     */
    //    default void dropTrigger(String scope, String triggerName, String tableName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.dropTrigger(level.database(scope), level.schema(scope), triggerName, tableName);
    //    }

    // 已停用：零散参数不可控，删除触发器统一使用 dropTrigger(DBTrigger)
    //    default void dropTrigger(String database, String scope, String triggerName, String tableName) {
    //    }

    //    /**
    //     * 查询建触发器语句
    //     *
    //     * @param schema      库名称或者模式名称
    //     * @param triggerName 触发器名称
    //     * @return 建触发器语句
    //     */
    //    default String showCreateTrigger(String schema, String triggerName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.showCreateTrigger(level.database(schema), level.schema(schema), triggerName);
    //    }

    /**
     * 查询建触发器语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。默认从
     * {@link #selectTriggers(DBTriggerSelectParam)} 的结果中按名称匹配。
     *
     * @param trigger 触发器
     * @return 建触发器语句
     */
    default String showCreateTrigger(DBTrigger trigger) {
        if (trigger == null) {
            return null;
        }
        DBTriggerSelectParam param = new DBTriggerSelectParam(
                trigger.getDbName(), trigger.getSchema(), trigger.getName());
        this.applyScope(param, trigger.getDbName(), trigger.getSchema());
        DBTrigger found = this.<DBTrigger>selectTriggers(param).stream()
                .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), trigger.getName()))
                .findFirst()
                .orElse(null);
        if (found == null) {
            return StringUtil.blankToDefault(trigger.getCreateDefinition(), trigger.getDefinition());
        }
        return StringUtil.blankToDefault(found.getCreateDefinition(), found.getDefinition());
    }

    /**
     * 查询建触发器语句
     *
     * @param database    库名称
     * @param schema      模式名称
     * @param triggerName 触发器名称
     * @return 建触发器语句
     * @deprecated 零散参数不可控，改用 {@link #showCreateTrigger(DBTrigger)}
     */
    /**
     * 查询建触发器语句（过渡入口）
     *
     * @param database    库名称，可为空
     * @param schema      模式名称
     * @param triggerName 触发器名称
     * @return 建触发器语句
     * @deprecated 改用对象入口 {@link #showCreateTrigger(DBTrigger)}
     */
//    @Deprecated

//    default String showCreateTrigger(String database, String schema, String triggerName) {
//        DBTrigger trigger = new DBTriggerBase(this.getDialect());
//        trigger.setDbName(database);
//        trigger.setSchema(schema);
//        trigger.setName(triggerName);
//        return this.showCreateTrigger(trigger);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 查询触发器定义
    //     * <p>
    //     * 通用实现：从 {@link #selectTriggers(DBTriggerSelectParam)} 的结果中按名称匹配，
    //     * 优先取完整创建语句（{@link DBTrigger#getCreateDefinition()}），缺失时退回动作主体。
    //     *
    //     * @param database    库名称，可为空
    //     * @param scope       模式名称
    //     * @param triggerName 触发器名称
    //     * @return 触发器定义
    //     */
    //    default String selectTriggerDefinition(String database, String scope, String triggerName) {
    //        DBTriggerSelectParam param = new DBTriggerSelectParam(database, scope, triggerName);
    //        this.applyScope(param, database, scope);
    //        DBTrigger trigger = this.selectTriggers(param).stream()
    //                .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), triggerName))
    //                .findFirst()
    //                .orElse(null);
    //        if (trigger == null) {
    //            return null;
    //        }
    //        return StringUtil.blankToDefault(trigger.getCreateDefinition(), trigger.getDefinition());
    //    }

    //    /**
    //     * 执行触发器相关 SQL
    //     *
    //     * @param scope   库名称或者模式名称
    //     * @param sqlList SQL 列表
    //     */
    //    default void executeTriggerSql(String scope, List<String> sqlList) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.executeTriggerSql(level.database(scope), level.schema(scope), sqlList);
    //    }

    /**
     * 执行触发器相关 SQL（指定库）
     *
     * @param database 库名称，可为空
     * @param schema    模式名称
     * @param sqlList  SQL 列表
     */
    default void executeTriggerSql(String database, String schema, List<String> sqlList) {
        this.executeSqlList(database, schema, sqlList);
    }

    // ===== 类型 =====

    /**
     * 查询作用域下的自定义类型列表（方言实现）
     * <p>
     * 仅 Oracle、DB2（以及达梦等兼容方言语义）支持用户自定义类型；
     * MySQL、PostgreSQL、SQL Server、H2、SQLite 保持默认空列表。
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 类型列表
     */
    default <T extends DBType> List<T> selectTypes(DBTypeSelectParam param) {
        return List.of();
    }

    //    /**
    //     * 类型是否存在
    //     *
    //     * @param scope    库名称或者模式名称
    //     * @param typeName 类型名称
    //     * @return 是否存在
    //     */
    //    default boolean existType(String scope, String typeName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.existType(level.database(scope), level.schema(scope), typeName);
    //    }

    /**
     * 类型是否存在
     * <p>
     * 通用实现：基于 {@link #selectTypes(DBTypeSelectParam)} 按名称匹配。
     *
     * @param object 库名称，可为空；模式名称；类型名称
     * @return 是否存在
     */
    default boolean existType(DBType object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String typeName = object.getName();
        DBTypeSelectParam param = new DBTypeSelectParam(database, schema, typeName);
        this.applyScope(param, database, schema);
        return CollectionUtil.isNotEmpty(this.<DBType>selectTypes(param));
    }

    /**
     * 创建类型
     *
     * @param type 类型
     */
    default void createType(DBType type) {

    }

    /**
     * 修改类型
     *
     * @param type 类型定义
     */
    default void alertType(DBType type) {

    }

    /**
     * 重命名类型
     *
     * @param param 参数（库、模式、旧名称、新名称）
     */
    default void renameType(DBRenameParam param) {

    }

    /**
     * 克隆类型
     *
     * @param param 参数（库、模式、原名称、新名称）
     */
    default void cloneType(DBCloneParam param) {

    }

    //    /**
    //     * 执行索引相关 SQL
    //     *
    //     * @param scope   库名称或者模式名称
    //     * @param sqlList SQL 列表
    //     */
    //    default void executeIndexSql(String scope, List<String> sqlList) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.executeIndexSql(level.database(scope), level.schema(scope), sqlList);
    //    }

    /**
     * 删除类型
     *
     * @param type 类型
     */
    default void dropType(DBType type) {

    }

    //    /**
    //     * 删除类型
    //     *
    //     * @param scope      库名称或者模式名称
    //     * @param typeName   类型名称
    //     * @param objectType 对象类型
    //     */
    //    default void dropType(String scope, String typeName, String objectType) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.dropType(level.database(scope), level.schema(scope), typeName, objectType);
    //    }

    /**
     * 删除类型（指定库）
     *
     * @param database   库名称，可为空
     * @param schema      模式名称
     * @param typeName   类型名称
     * @param objectType 对象类型
     */
//    /**
//     * 删除类型（指定库）
//     *
//     * @param database   库名称，可为空
//     * @param schema      模式名称
//     * @param typeName   类型名称
//     * @param objectType 对象类型
//     */
//    default void dropType(String database, String schema, String typeName, String objectType) {
//        DBType definition = new DBTypeBase(this.getDialect());
//        definition.setName(typeName);
//        definition.setSchema(schema);
//        definition.setDbName(database);
//        definition.setObjectType(objectType);
//        this.dropType(definition);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 删除类型（不存在时跳过）
     *
     * @param object 库名称，可为空；模式名称；类型名称；对象类型
     */
    default void dropTypeIfExists(DBType object) {
        if (object == null || StringUtil.isBlank(object.getName())) {
            return;
        }
        if (!this.existType(object)) {
            return;
        }
        this.dropType(object);
    }

    /**
     * 删除类型（不存在时跳过，可要求级联删除依赖对象）
     * <p>
     * 数据迁移会在重建类型前清理目标端，此时目标端可能仍有表引用该类型，
     * 需要方言按 {@code cascade} 追加 {@code CASCADE}（PostgreSQL）等子句；
     * 不支持级联的方言忽略该参数，按其自身语义删除（如 Oracle 的 {@code FORCE}）。
     *
     * @param database   库名称，可为空
     * @param schema     模式名称
     * @param typeName   类型名称
     * @param objectType 对象类型
     * @param cascade    是否删除依赖对象
     */
//    /**
//     * 删除类型（不存在时跳过，可要求级联删除依赖对象）
//     * <p>
//     * 数据迁移会在重建类型前清理目标端，此时目标端可能仍有表引用该类型，
//     * 需要方言按 {@code cascade} 追加 {@code CASCADE}（PostgreSQL）等子句；
//     * 不支持级联的方言忽略该参数，按其自身语义删除（如 Oracle 的 {@code FORCE}）。
//     *
//     * @param database   库名称，可为空
//     * @param schema     模式名称
//     * @param typeName   类型名称
//     * @param objectType 对象类型
//     * @param cascade    是否删除依赖对象
//     */
//    default void dropTypeIfExists(String database, String schema, String typeName, String objectType, boolean cascade) {
//        this.dropTypeIfExists(database, schema, typeName, objectType);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 查询用户自定义类型，并按依赖顺序排列。
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 类型定义列表
    //     */
    //    default <T extends DBTypeDefinition> List<T> selectTypes(String schema) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectTypes(level.database(schema), level.schema(schema));
    //    }

    //    /**
    //     * 查询用户自定义类型，并按依赖顺序排列。
    //     *
    //     * @param database 库名称
    //     * @param schema   模式名称
    //     * @return 类型定义列表
    //     */
    //    default <T extends DBTypeDefinition> List<T> selectTypes(String database, String schema) {
    //        return this.selectTypes(new DBTypeSelectParam(database, schema));
    //    }

    // 已下线：类型定义统一由 showCreateType(database, schema, typeName) 提供

    /**
     * 查询建类型语句
     * <p>
     * 通用实现：从 {@link #selectTypes(DBTypeSelectParam)} 的结果中按名称匹配并取创建语句。
     * 仅有 Oracle、DB2 系支持类型，方言若能拼出更完整的 DDL（如对象类型的 BODY 部分）可覆写。
     *
     * @param object 库名称，可为空；模式名称；类型名称
     * @return 建类型语句
     */
    default String showCreateType(DBType object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String typeName = object.getName();
        DBTypeSelectParam param = new DBTypeSelectParam(database, schema, typeName);
        this.applyScope(param, database, schema);
        DBType definition = this.<DBType>selectTypes(param).stream()
                .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), typeName))
                .findFirst()
                .orElse(null);
        return definition == null ? null : definition.getCreateDefinition();
    }

    //    /**
    //     * 执行类型相关 SQL
    //     *
    //     * @param scope   库名称或者模式名称
    //     * @param sqlList SQL 列表
    //     */
    //    default void executeTypeSql(String scope, List<String> sqlList) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.executeTypeSql(level.database(scope), level.schema(scope), sqlList);
    //    }

    /**
     * 执行类型相关 SQL（指定库）
     *
     * @param database 库名称，可为空
     * @param schema    模式名称
     * @param sqlList  SQL 列表
     */
    default void executeTypeSql(String database, String schema, List<String> sqlList) {
        this.executeSqlList(database, schema, sqlList);
    }

    // ===== 安全重建 =====

    /**
     * 可抛出受检异常的 DDL 动作
     */
    @FunctionalInterface
    interface DdlAction {
        void run() throws Exception;
    }

    /**
     * 把建对象语句文本解析为可逐条执行的 SQL 列表（剔除空语句）
     *
     * @param definition 建对象语句
     * @return SQL 列表；定义为空时返回空列表
     */
    default List<String> parseDdlList(String definition) {
        if (StringUtil.isBlank(definition)) {
            return List.of();
        }
        return DBSqlParser.parseSql(definition, this.getDialect()).stream()
                .filter(StringUtil::isNotBlank)
                .toList();
    }

    /**
     * 先建后删地重建对象（改名场景）。
     * <p>
     * 顺序必须是「先按新名称创建，成功后再删除旧对象」：新名称创建失败（例如重名）
     * 时直接抛出，旧对象完全没有被触碰，不会像「先删后建」那样丢失。
     * 删除旧对象失败时回滚：删除刚创建的新对象，避免新旧两个对象同时残留；
     * 回滚动作自身失败时作为 suppressed 异常附带，仍抛出原始的删除异常。
     * <p>
     * 说明：MySQL/Oracle/SQL Server 等方言的 DDL 隐式提交，无法靠 JDBC 事务回滚，
     * 因此这里用「先建 + 失败补偿」在应用层面保证与事务等价的最终一致性。
     * 支持 DDL 事务的方言（如 DB2）可在子类覆写为单事务实现。
     *
     * @param objectDesc         对象描述，用于异常信息
     * @param createNew          按新名称创建对象的动作
     * @param dropOld            删除旧对象的动作
     * @param dropNewCompensation 删除新建对象的补偿动作，可为 null
     */
    default void rebuildCreateFirst(String objectDesc, DdlAction createNew,
                                    DdlAction dropOld, DdlAction dropNewCompensation) {
        try {
            createNew.run();
        } catch (Exception ex) {
            throw new DBException("Create new " + objectDesc + " failed; original object is untouched: "
                    + ex.getMessage(), ex);
        }
        try {
            dropOld.run();
        } catch (Exception ex) {
            if (dropNewCompensation != null) {
                try {
                    dropNewCompensation.run();
                } catch (Exception compEx) {
                    ex.addSuppressed(compEx);
                }
            }
            throw new DBException("Drop old " + objectDesc + " failed after new object was created: "
                    + ex.getMessage(), ex);
        }
    }

    /**
     * 先删后建地重建对象（同名重建场景，例如原样改定义时新旧同名、无法共存）。
     * <p>
     * 删除成功后新对象创建失败时，用旧定义恢复旧对象，避免对象丢失。
     *
     * @param objectDesc 对象描述，用于异常信息
     * @param dropOld    删除旧对象的动作
     * @param createNew  创建新对象的动作
     * @param restoreOld 用旧定义恢复旧对象的动作，可为 null
     */
    default void rebuildDropFirst(String objectDesc, DdlAction dropOld,
                                  DdlAction createNew, DdlAction restoreOld) {
        try {
            dropOld.run();
        } catch (Exception ex) {
            throw new DBException("Drop old " + objectDesc + " failed: " + ex.getMessage(), ex);
        }
        try {
            createNew.run();
        } catch (Exception ex) {
            if (restoreOld != null) {
                try {
                    restoreOld.run();
                } catch (Exception restoreEx) {
                    ex.addSuppressed(restoreEx);
                }
            }
            throw new DBException("Create new " + objectDesc + " failed; original object restore attempted: "
                    + ex.getMessage(), ex);
        }
    }

    /**
     * 安全重建索引（设计页保存入口）。
     * <p>
     * 调用方只传原对象、新名称与新定义文本，是否改名、删建顺序与失败补偿全部由本方法统一编排。
     * 新名称与原名不同（改名）时先建后删；相同（同名重建）时先删后建并在失败时用旧定义恢复。
     *
     * @param index      原索引对象（含库名、模式名、表名）
     * @param newName    新索引名称
     * @param definition 新定义文本
     */
    default void rebuildIndex(DBIndex index, String newName, String definition) {
        List<String> newSqlList = this.parseDdlList(definition);
        if (newSqlList.isEmpty()) {
            throw new DBException("Invalid index definition: " + index.getName());
        }
        String oldName = index.getName();
        String database = index.getDbName();
        String schema = index.getSchema();
        if (!StringUtil.equalsIgnoreCase(oldName, newName)) {
            // 改名：先按新名建、成功后再删旧；删旧失败则补偿删新
            DBIndex created = new DBIndexBase(this.getDialect());
            created.setDbName(database);
            created.setSchema(schema);
            created.setTableName(index.getTableName());
            created.setName(newName);
            this.rebuildCreateFirst("index " + oldName,
                    () -> this.executeIndexSql(database, schema, newSqlList),
                    () -> this.dropIndex(index),
                    () -> this.dropIndex(created));
        } else {
            // 同名重建：先删后建，建失败用旧定义恢复
            String oldDefinition = this.selectIndexDefinition(index);
            this.rebuildDropFirst("index " + oldName,
                    () -> this.dropIndex(index),
                    () -> this.executeIndexSql(database, schema, newSqlList),
                    StringUtil.isBlank(oldDefinition) ? null
                            : () -> this.executeIndexSql(database, schema, this.parseDdlList(oldDefinition)));
        }
    }

    /**
     * 安全重建触发器（设计页保存与树节点改名入口）
     *
     * @param trigger    原触发器对象
     * @param newName    新触发器名称
     * @param definition 新定义文本
     */
    default void rebuildTrigger(DBTrigger trigger, String newName, String definition) {
        List<String> newSqlList = this.parseDdlList(definition);
        if (newSqlList.isEmpty()) {
            throw new DBException("Invalid trigger definition: " + trigger.getName());
        }
        String oldName = trigger.getName();
        String database = trigger.getDbName();
        String schema = trigger.getSchema();
        if (!StringUtil.equalsIgnoreCase(oldName, newName)) {
            DBTrigger created = new DBTriggerBase(this.getDialect());
            created.setDbName(database);
            created.setSchema(schema);
            created.setTableName(trigger.getTableName());
            created.setName(newName);
            this.rebuildCreateFirst("trigger " + oldName,
                    () -> this.executeTriggerSql(database, schema, newSqlList),
                    () -> this.dropTrigger(trigger),
                    () -> this.dropTrigger(created));
        } else {
            String oldDefinition = this.showCreateTrigger(trigger);
            this.rebuildDropFirst("trigger " + oldName,
                    () -> this.dropTrigger(trigger),
                    () -> this.executeTriggerSql(database, schema, newSqlList),
                    StringUtil.isBlank(oldDefinition) ? null
                            : () -> this.executeTriggerSql(database, schema, this.parseDdlList(oldDefinition)));
        }
    }

    /**
     * 安全重建类型（设计页保存与树节点改名入口）
     *
     * @param type       原类型对象
     * @param newName    新类型名称
     * @param definition 新定义文本
     */
    default void rebuildType(DBType type, String newName, String definition) {
        List<String> newSqlList = this.parseDdlList(definition);
        if (newSqlList.isEmpty()) {
            throw new DBException("Invalid type definition: " + type.getName());
        }
        String oldName = type.getName();
        String database = type.getDbName();
        String schema = type.getSchema();
        if (!StringUtil.equalsIgnoreCase(oldName, newName)) {
            DBType created = new DBTypeBase(this.getDialect());
            created.setDbName(database);
            created.setSchema(schema);
            created.setName(newName);
            created.setObjectType(type.getObjectType());
            this.rebuildCreateFirst("type " + oldName,
                    () -> this.executeTypeSql(database, schema, newSqlList),
                    () -> this.dropType(type),
                    () -> this.dropType(created));
        } else {
            String oldDefinition = this.showCreateType(type);
            this.rebuildDropFirst("type " + oldName,
                    () -> this.dropType(type),
                    () -> this.executeTypeSql(database, schema, newSqlList),
                    StringUtil.isBlank(oldDefinition) ? null
                            : () -> this.executeTypeSql(database, schema, this.parseDdlList(oldDefinition)));
        }
    }

    // ===== 序列 =====

    //    /**
    //     * 查询单个序列
    //     *
    //     * @param database     库名称
    //     * @param schema       模式名称
    //     * @param sequenceName 序列名称
    //     * @return 序列
    //     */
    //    default DBSequence selectSequence(String database, String schema, String sequenceName) {
    //        return this.selectSequence(new DBSequenceSelectParam(database, schema, sequenceName));
    //    }

    /**
     * 查询单个序列
     * <p>
     * 通用实现：从 {@link #selectSequences(DBSequenceSelectParam)} 的结果中按名称匹配，
     * 参数未指定名称时返回第一个。
     *
     * @param param 查询参数
     * @return 序列
     */
    default DBSequence selectSequence(DBSequenceSelectParam param) {
        if (param == null) {
            return null;
        }
        List<DBSequence> sequences = this.selectSequences(param);
        if (StringUtil.isBlank(param.getSequenceName())) {
            return sequences.stream().findFirst().orElse(null);
        }
        return sequences.stream()
                .filter(item -> StringUtil.equalsIgnoreCase(item.getName(), param.getSequenceName()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 查询序列（方言实现）
     * <p>
     * MySQL 8.0 及 SQLite 没有序列对象，保持默认空列表；
     * Oracle、PostgreSQL、SQL Server、DB2、H2、达梦按需实现。
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 序列列表
     */
    default <T extends DBSequence> List<T> selectSequences(DBSequenceSelectParam param) {
        return List.of();
    }

    /**
     * 查询序列
     *
     * @param database 数据库
     * @param schema   模式
     * @param <T> 泛型类型
     * @return 结果
     */
    default <T extends DBSequence> List<T> selectSequencesSimple(String database, String schema) {
        DBSequenceSelectParam param = new DBSequenceSelectParam(database, schema, null);
        param.setFull(false);
        this.applyScope(param, database, schema);
        return this.selectSequences(param);
    }

    //    /**
    //     * 查询序列
    //     *
    //     * @param schema 模式
    //     * @return 结果
    //     */
    //    default <T extends DBSequence> List<T> selectSequencesSimple(String schema) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectSequencesSimple(level.database(schema), level.schema(schema));
    //    }

    /**
     * 判断表是否存在自增列
     *
     * @param object 库名称；模式名称；表名称
     * @return 存在返回true，否则返回false
     */
    default boolean existAutoIncrement(DBTable object) {
        return false;
    }

    // 已停用：改用表对象入口，原文按项目约定保留待清理。
//    default boolean existAutoIncrement(String dbName, String schema, String tableName) {
//        return false;
//    }

    /**
     * 创建序列
     *
     * @param param 参数
     */
    default void createSequence(DBSequenceCreateParam<?> param) {

    }

    /**
     * 修改序列
     *
     * @param param 修改参数
     */
    default void alertSequence(DBSequenceAlertParam<?> param) {

    }

    /**
     * 重命名序列
     *
     * @param param 库名称，可为空；模式名称；原序列名称；新序列名称
     */
    default void renameSequence(DBRenameParam param) {

    }

    // 已停用：改用 DBRenameParam 入参，原文按项目约定保留待清理。
//    default void renameSequence(String dbName, String schema, String oldSequenceName, String newSequenceName) {
//    }

    //    /**
    //     * 克隆序列
    //     *
    //     * @param schema          模式
    //     * @param sequenceName    序列名称
    //     * @param newSequenceName 新序列名称
    //     */
    //    default void cloneSequence(String schema, String sequenceName, String newSequenceName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.cloneSequence(level.database(schema), level.schema(schema), sequenceName, newSequenceName);
    //    }

    /**
     * 克隆序列
     *
     * @param param 数据库；模式；序列名称；新序列名称
     */
    default void cloneSequence(DBCloneParam param) {
    }

    // 已停用：改用 DBCloneParam 入参，原文按项目约定保留待清理。
//    default void cloneSequence(String database, String schema, String sequenceName, String newSequenceName) {
//    }

    /**
     * 删除序列
     *
     * @param sequence 序列
     * @throws SQLException SQL 异常
     */
    default void dropSequence(DBSequence sequence) throws SQLException {
        String sql = "DROP Sequence IF EXISTS " + DBUtil.wrap(sequence.getSchema(), sequence.getName(), this.getDialect());
        this.printSql(sql);
        Statement statement = this.getConnManager().getConnection(sequence.getSchema()).createStatement();
        statement.executeUpdate(sql);
        IOUtil.close(statement);
    }

    /**
     * 删除序列（不存在时跳过）
     *
     * @param object 库名称，可为空；模式名称；序列名称
     * @throws SQLException 异常
     */
    default void dropSequenceIfExists(DBSequence object) throws SQLException {
        String database = object.getDbName();
        String schema = object.getSchema();
        String sequenceName = object.getName();
        if (StringUtil.isBlank(sequenceName)) {
            return;
        }
        DBSequence sequence = new DBSequenceBase(this.getDialect());
        sequence.setDbName(database);
        sequence.setSchema(schema);
        sequence.setName(sequenceName);
        if (this.selectSequence(new DBSequenceSelectParam(database, schema, sequenceName)) != null) {
            this.dropSequence(sequence);
        }
    }

    //    /**
    //     * 查询建序列语句
    //     *
    //     * @param schema       模式名称
    //     * @param sequenceName 序列名称
    //     * @return 建序列语句
    //     */
    //    default String showCreateSequence(String schema, String sequenceName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.showCreateSequence(level.database(schema), level.schema(schema), sequenceName);
    //    }

    /**
     * 查询建序列语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。
     *
     * @param sequence 序列
     * @return 建序列语句
     */
    default String showCreateSequence(DBSequence sequence) {
        if (sequence == null) {
            return null;
        }
        DBSequence full = this.selectSequence(new DBSequenceSelectParam(
                sequence.getDbName(), sequence.getSchema(), sequence.getName()));
        return full == null ? sequence.getCreateDefinition() : full.getCreateDefinition();
    }

    /**
     * 查询建序列语句
     *
     * @param database     库名称
     * @param schema       模式名称
     * @param sequenceName 序列名称
     * @return 建序列语句
     * @deprecated 零散参数不可控，改用 {@link #showCreateSequence(DBSequence)}
     */
    /**
     * 查询建序列语句（过渡入口）
     *
     * @param database     库名称，可为空
     * @param schema       模式名称
     * @param sequenceName 序列名称
     * @return 建序列语句
     * @deprecated 改用对象入口 {@link #showCreateSequence(DBSequence)}
     */
//    @Deprecated

//    default String showCreateSequence(String database, String schema, String sequenceName) {
//        DBSequence sequence = new DBSequenceBase(this.getDialect());
//        sequence.setDbName(database);
//        sequence.setSchema(schema);
//        sequence.setName(sequenceName);
//        return this.showCreateSequence(sequence);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 获取序列数量
     * <p>
     * 通用实现：复用简表查询，方言无需重复统计 SQL。
     *
     * @param dbName 库名称
     * @param schema 模式名称
     * @return 数量
     */
    default long sequenceSize(String dbName, String schema) {
        return this.<DBSequence>selectSequencesSimple(dbName, schema).size();
    }

    /**
     * 重置序列的下一个取值
     * <p>
     * 数据迁移在导入带序列默认值的数据后，需要把目标端序列推进到与来源端一致的位置，
     * 避免后续插入与已有主键冲突。不支持序列的方言保持空实现。
     *
     * @param param 库名称，可为空；模式名称；序列名称；下一个取值
     */
    default void restartSequence(DBSequenceRestartParam param) {

    }

    // ===== 例程（函数/过程） =====

    /**
     * 查询单个函数（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 函数
     */
    default <T extends DBFunction> T selectFunction(DBFunctionSelectParam param) {
        return null;
    }

    /**
     * 查询单个函数
     *
     * @param database     库名称
     * @param schema       模式名称
     * @param functionName 函数名称
     * @param <T> 泛型类型
     * @return 函数
     */
//    /**
//     * 查询单个函数
//     *
//     * @param database     库名称
//     * @param schema       模式名称
//     * @param functionName 函数名称
//     * @param <T> 泛型类型
//     * @return 函数
//     */
//    default <T extends DBFunction> T selectFunction(String database, String schema, String functionName) {
//        DBFunctionSelectParam param = new DBFunctionSelectParam(database, schema, null);
//        param.setFull(true);
//        param.setFunctionName(functionName);
//        this.applyScope(param, database, schema);
//        return this.selectFunction(param);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 查询单个函数
    //     *
    //     * @param schema       库名称或者模式名称
    //     * @param functionName 函数名称
    //     * @return 函数
    //     */
    //    default <T extends DBFunction> T selectFunction(String schema, String functionName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectFunction(level.database(schema), level.schema(schema), functionName);
    //    }

    /**
     * 查询单个函数（简要信息）
     *
     * @param param 库名称；模式名称；函数名称
     * @param <T> 泛型类型
     * @return 函数
     */
    default <T extends DBFunction> T selectFunctionSimple(DBFunctionSelectParam param) {
        param.setFull(false);
        this.applyScope(param, param.getDbName(), param.getSchema());
        return this.selectFunction(param);
    }

    /**
     * 查询函数列表（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 函数列表
     */
    default <T extends DBFunction> List<T> selectFunctions(DBFunctionSelectParam param) {
        return List.of();
    }

    /**
     * 查询函数列表
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 函数列表
     */
    default <T extends DBFunction> List<T> selectFunctions(String database, String schema) {
        DBFunctionSelectParam param = new DBFunctionSelectParam(database, schema, null);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return this.selectFunctions(param);
    }

    //    /**
    //     * 查询函数列表
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 函数列表
    //     */
    //    default <T extends DBFunction> List<T> selectFunctions(String schema) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectFunctions(level.database(schema), level.schema(schema));
    //    }

    /**
     * 查询函数列表（简要信息）
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 函数列表
     */
    default <T extends DBFunction> List<T> selectFunctionsSimple(String database, String schema) {
        DBFunctionSelectParam param = new DBFunctionSelectParam(database, schema, null);
        param.setFull(false);
        this.applyScope(param, database, schema);
        return this.selectFunctions(param);
    }

    //    /**
    //     * 查询存储过程列表（简要信息）
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 存储过程列表
    //     */
    //    default <T extends DBProcedure> List<T> selectProceduresSimple(String schema) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectProceduresSimple(level.database(schema), level.schema(schema));
    //    }

    /**
     * 查询单个存储过程（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 存储过程
     */
    default <T extends DBProcedure> T selectProcedure(DBProcedureSelectParam param) {
        return null;
    }

    /**
     * 查询单个存储过程
     *
     * @param database      库名称
     * @param schema        模式名称
     * @param procedureName 存储过程名称
     * @param <T> 泛型类型
     * @return 存储过程
     */
//    /**
//     * 查询单个存储过程
//     *
//     * @param database      库名称
//     * @param schema        模式名称
//     * @param procedureName 存储过程名称
//     * @param <T> 泛型类型
//     * @return 存储过程
//     */
//    default <T extends DBProcedure> T selectProcedure(String database, String schema, String procedureName) {
//        DBProcedureSelectParam param = new DBProcedureSelectParam(database, schema, null);
//        param.setFull(true);
//        param.setProcedureName(procedureName);
//        this.applyScope(param, database, schema);
//        return this.selectProcedure(param);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 查询单个存储过程
    //     *
    //     * @param schema        库名称或者模式名称
    //     * @param procedureName 存储过程名称
    //     * @return 存储过程
    //     */
    //    default <T extends DBProcedure> T selectProcedure(String schema, String procedureName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectProcedure(level.database(schema), level.schema(schema), procedureName);
    //    }

    /**
     * 查询单个存储过程（简要信息）
     *
     * @param param 库名称；模式名称；存储过程名称
     * @param <T> 泛型类型
     * @return 存储过程
     */
    default <T extends DBProcedure> T selectProcedureSimple(DBProcedureSelectParam param) {
        param.setFull(false);
        this.applyScope(param, param.getDbName(), param.getSchema());
        return this.selectProcedure(param);
    }

    // 已停用：改用 DBProcedureSelectParam 入参，原文按项目约定保留待清理。
//    default <T extends DBProcedure> T selectProcedureSimple(String database, String schema, String procedureName) {
//        DBProcedureSelectParam param = new DBProcedureSelectParam(database, schema, null);
//        param.setFull(false);
//        param.setProcedureName(procedureName);
//        this.applyScope(param, database, schema);
//        return this.selectProcedure(param);
//    }

    //    /**
    //     * 查询单个函数（简要信息）
    //     *
    //     * @param schema       库名称或者模式名称
    //     * @param functionName 函数名称
    //     * @return 函数
    //     */
    //    default <T extends DBFunction> T selectFunctionSimple(String schema, String functionName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectFunctionSimple(level.database(schema), level.schema(schema), functionName);
    //    }

    /**
     * 查询存储过程列表（方言实现）
     *
     * @param param 查询参数
     * @param <T> 泛型类型
     * @return 存储过程列表
     */
    default <T extends DBProcedure> List<T> selectProcedures(DBProcedureSelectParam param) {
        return List.of();
    }

    /**
     * 查询存储过程列表
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 存储过程列表
     */
    default <T extends DBProcedure> List<T> selectProcedures(String database, String schema) {
        DBProcedureSelectParam param = new DBProcedureSelectParam(database, schema, null);
        param.setFull(true);
        this.applyScope(param, database, schema);
        return this.selectProcedures(param);
    }

    //    /**
    //     * 查询存储过程列表
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 存储过程列表
    //     */
    //    default <T extends DBProcedure> List<T> selectProcedures(String schema) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectProcedures(level.database(schema), level.schema(schema));
    //    }

    /**
     * 查询存储过程列表（简要信息）
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T> 泛型类型
     * @return 存储过程列表
     */
    default <T extends DBProcedure> List<T> selectProceduresSimple(String database, String schema) {
        DBProcedureSelectParam param = new DBProcedureSelectParam(database, schema, null);
        param.setFull(false);
        this.applyScope(param, database, schema);
        return this.selectProcedures(param);
    }

    /**
     * 查询例程参数列表
     *
     * @param param 查询参数（库、模式、例程名称、例程类型）
     * @return 例程参数列表
     * @throws Exception 异常
     */
    default List<? extends DBRoutineParam> listRoutineParam(DBRoutineParamSelectParam param) throws Exception {
        return List.of();
    }

    /**
     * 查询函数参数列表
     *
     * @param param 查询参数（库、模式、函数名称）
     * @return 参数列表
     * @throws Exception 异常
     */
    default List<? extends DBRoutineParam> listFunctionParam(DBRoutineParamSelectParam param) throws Exception {
        String dbName = param.getDbName();
        String schema = param.getSchema();
        String functionName = param.getRoutineName();
        return this.listRoutineParam(new DBRoutineParamSelectParam(dbName, schema, functionName, "FUNCTION"));
    }

    /**
     * 查询过程参数列表
     *
     * @param param 查询参数（库、模式、过程名称）
     * @return 参数列表
     * @throws Exception 异常
     */
    default List<? extends DBRoutineParam> listProcedureParam(DBRoutineParamSelectParam param) throws Exception {
        String dbName = param.getDbName();
        String schema = param.getSchema();
        String procedureName = param.getRoutineName();
        return this.listRoutineParam(new DBRoutineParamSelectParam(dbName, schema, procedureName, "PROCEDURE"));
    }

    /**
     * 创建函数
     *
     * @param param 参数
     */
    default void createFunction(DBFunctionCreateParam<?> param) {

    }

    /**
     * 创建过程
     *
     * @param param 参数
     */
    default void createProcedure(DBProcedureCreateParam<?> param) {

    }

    // 已停用：零散参数不可控，删除索引统一使用 dropIndex(DBIndex)
    //    default void dropIndex(String database, String schema, String indexName) {
    //        DBIndex index = new DBIndexBase();
    //        index.setSchema(schema);
    //        index.setName(indexName);
    //        index.setDbName(database);
    //        this.dropIndex(index);
    //    }

    /**
     * 修改函数
     *
     * @param param 参数
     */
    default void alertFunction(DBFunctionAlertParam<?> param) {

    }

    /**
     * 修改过程
     *
     * @param param 参数
     */
    default void alertProcedure(DBProcedureAlertParam<?> param) {

    }

    /**
     * 重命名函数
     *
     * @param param 库名称；模式名称；函数名称；新函数名称
     */
    default void renameFunction(DBRenameParam param) {

    }

    /**
     * 重命名过程
     *
     * @param param 库名称；模式名称；过程名称；新过程名称
     */
    default void renameProcedure(DBRenameParam param) {

    }

    /**
     * 克隆函数
     *
     * @param param 数据库；函数名称；新函数名称；数据库名称
     */
    default void cloneFunction(DBRenameParam param) {

    }

    /**
     * 克隆过程
     *
     * @param param 库名称；模式名称；原过程名称；新过程名称
     */
    default void cloneProcedure(DBRenameParam param) {

    }

    /**
     * 删除函数
     *
     * @param function 函数
     */
    default void dropFunction(DBFunction function) throws Exception {
        String sql = "DROP FUNCTION IF EXISTS " + DBUtil.wrap(function.getDbName(), function.getSchema(), function.getName(), this.getDialect());
        this.printSql(sql);
        Statement statement = this.connection(function.getDbName(), function.getSchema()).createStatement();
        statement.executeUpdate(sql);
        IOUtil.close(statement);
    }

    /**
     * 删除函数（不存在时跳过）
     *
     * @param object 库名称，可为空；模式名称；函数名称
     * @throws Exception 异常
     */
    default void dropFunctionIfExists(DBFunction object) throws Exception {
        String database = object.getDbName();
        String schema = object.getSchema();
        String functionName = object.getName();
        if (StringUtil.isBlank(functionName)) {
            return;
        }
        DBFunctionSelectParam param = new DBFunctionSelectParam(database, schema, functionName);
        this.applyScope(param, database, schema);
        if (this.<DBFunction>selectFunction(param) != null) {
            DBFunction function = new DBFunctionBase(this.getDialect());
            function.setDbName(database);
            function.setSchema(schema);
            function.setName(functionName);
            this.dropFunction(function);
        }
    }

    //
    //    /**
    //     * 查询函数列表（简要信息）
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @return 函数列表
    //     */
    //    default <T extends DBFunction> List<T> selectFunctionsSimple(String schema) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectFunctionsSimple(level.database(schema), level.schema(schema));
    //    }

    /**
     * 删除存储过程
     *
     * @param procedure 存储过程
     */
    default void dropProcedure(DBProcedure procedure) throws Exception {
        String sql = "DROP PROCEDURE IF EXISTS " + DBUtil.wrap(procedure.getDbName(), procedure.getSchema(), procedure.getName(), this.getDialect());
        this.printSql(sql);
        Statement statement = this.connection(procedure.getDbName(), procedure.getSchema()).createStatement();
        statement.executeUpdate(sql);
        IOUtil.close(statement);
    }

    /**
     * 删除存储过程（不存在时跳过）
     *
     * @param object 库名称，可为空；模式名称；过程名称
     * @throws Exception 异常
     */
    default void dropProcedureIfExists(DBProcedure object) throws Exception {
        String database = object.getDbName();
        String schema = object.getSchema();
        String procedureName = object.getName();
        if (StringUtil.isBlank(procedureName)) {
            return;
        }
        DBProcedureSelectParam param = new DBProcedureSelectParam(database, schema, procedureName);
        this.applyScope(param, database, schema);
        if (this.<DBProcedure>selectProcedure(param) != null) {
            DBProcedure procedure = new DBProcedureBase(this.getDialect());
            procedure.setDbName(database);
            procedure.setSchema(schema);
            procedure.setName(procedureName);
            this.dropProcedure(procedure);
        }
    }

    //    /**
    //     * 查询单个存储过程（简要信息）
    //     *
    //     * @param schema        库名称或者模式名称
    //     * @param procedureName 存储过程名称
    //     * @return 存储过程
    //     */
    //    default <T extends DBProcedure> T selectProcedureSimple(String schema, String procedureName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.selectProcedureSimple(level.database(schema), level.schema(schema), procedureName);
    //    }

    //    /**
    //     * 查询建函数语句
    //     *
    //     * @param schema       库名称或者模式名称
    //     * @param functionName 函数名称
    //     * @return 建函数语句
    //     */
    //    default String showCreateFunction(String schema, String functionName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.showCreateFunction(level.database(schema), level.schema(schema), functionName);
    //    }

    /**
     * 查询建函数语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。
     *
     * @param function 函数
     * @return 建函数语句
     */
    default String showCreateFunction(DBFunction function) {
        return null;
    }

    /**
     * 查询建函数语句
     *
     * @param database     库名称
     * @param schema       模式名称
     * @param functionName 函数名称
     * @return 建函数语句
     * @deprecated 零散参数不可控，改用 {@link #showCreateFunction(DBFunction)}
     */
    /**
     * 查询建函数语句（过渡入口）
     *
     * @param database     库名称，可为空
     * @param schema       模式名称
     * @param functionName 函数名称
     * @return 建函数语句
     * @deprecated 改用对象入口 {@link #showCreateFunction(DBFunction)}
     */
//    @Deprecated

//    default String showCreateFunction(String database, String schema, String functionName) {
//        DBFunction function = new DBFunctionBase(this.getDialect());
//        function.setDbName(database);
//        function.setSchema(schema);
//        function.setName(functionName);
//        return this.showCreateFunction(function);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 查询建存储过程语句
    //     *
    //     * @param schema        库名称或者模式名称
    //     * @param procedureName 存储过程名称
    //     * @return 建存储过程语句
    //     */
    //    default String showCreateProcedure(String schema, String procedureName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.showCreateProcedure(level.database(schema), level.schema(schema), procedureName);
    //    }

    /**
     * 查询建存储过程语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。
     *
     * @param procedure 存储过程
     * @return 建存储过程语句
     */
    default String showCreateProcedure(DBProcedure procedure) {
        return null;
    }

    /**
     * 查询建存储过程语句
     *
     * @param database      库名称
     * @param schema        模式名称
     * @param procedureName 存储过程名称
     * @return 建存储过程语句
     * @deprecated 零散参数不可控，改用 {@link #showCreateProcedure(DBProcedure)}
     */
    /**
     * 查询建存储过程语句（过渡入口）
     *
     * @param database      库名称，可为空
     * @param schema        模式名称
     * @param procedureName 存储过程名称
     * @return 建存储过程语句
     * @deprecated 改用对象入口 {@link #showCreateProcedure(DBProcedure)}
     */
//    @Deprecated

//    default String showCreateProcedure(String database, String schema, String procedureName) {
//        DBProcedure procedure = new DBProcedureBase(this.getDialect());
//        procedure.setDbName(database);
//        procedure.setSchema(schema);
//        procedure.setName(procedureName);
//        return this.showCreateProcedure(procedure);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    //    /**
    //     * 获取函数数量
    //     *
    //     * @param dbName 库名称或者模式名称
    //     * @return 函数数量
    //     */
    //    default int functionSize(String dbName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.functionSize(level.database(dbName), level.schema(dbName));
    //    }

    /**
     * 获取函数数量
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 函数数量
     */
    default int functionSize(String database, String schema) {
        return this.selectFunctions(database, schema).size();
    }

    //    /**
    //     * 获取存储过程数量
    //     *
    //     * @param dbName 库名称或者模式名称
    //     * @return 存储过程数量
    //     */
    //    default int procedureSize(String dbName) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        return this.procedureSize(level.database(dbName), level.schema(dbName));
    //    }

    /**
     * 获取存储过程数量
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 存储过程数量
     */
    default int procedureSize(String database, String schema) {
        return this.selectProcedures(database, schema).size();
    }

    // ===== 记录 =====

    /**
     * 查询单条记录
     *
     * @param param 查询参数
     * @return 记录对象
     */
    default DBRecord selectRecord(DBRecordSelectParam<?, ?> param) {
        return null;
    }

    /**
     * 查询记录总数
     *
     * @param param 查询参数
     * @return 记录总数
     */
    default long selectRecordCount(DBRecordSelectParam<?, ?> param) {
        return 0;
    }

    /**
     * 查询记录列表
     *
     * @param param 查询参数
     * @return 记录列表
     */
    default List<? extends DBRecord> selectRecords(DBRecordSelectParam<?, ?> param) {
        return List.of();
    }

    /**
     * 新增记录
     *
     * @param param 新增参数
     * @return 受影响的行数
     */
    default long insertRecord(DBRecordInsertParam<?> param) {
        return 0;
    }

    /**
     * 修改记录
     *
     * @param param 修改参数
     * @return 受影响的行数
     */
    default long updateRecord(DBRecordUpdateParam<?> param) {
        return 0;
    }

    /**
     * 删除记录
     *
     * @param param 删除参数
     * @return 受影响的行数
     */
    default long deleteRecord(DBRecordDeleteParam<?> param) {
        return 0;
    }

    // ===== SQL 执行 =====

    // 已下线：单作用域入口，统一使用 insertBatch(database, schema, sqlList)

    //    /**
    //     * 批量插入SQL
    //     *
    //     * @param dbName  库名称
    //     * @param sqlList SQL列表
    //     * @return 插入行数
    //     */
    //    @Deprecated
    //    default int insertBatch(String dbName, List<String> sqlList) {
    //        return this.insertBatch(null, dbName, sqlList, false);
    //    }

    /**
     * 批量插入SQL
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sqlList  SQL列表
     * @return 插入行数
     */
    default int insertBatch(String database, String schema, List<String> sqlList) {
        return this.insertBatch(database, schema, sqlList, false);
    }

    /**
     * 批量插入
     * <p>
     * 通用实现：按事务批量执行，返回执行的语句数。方言若支持 JDBC batch 或
     * {@code INSERT ... VALUES (...),(...)} 可覆写以提升吞吐。
     *
     * @param schema        模式名称
     * @param sqlList       SQL列表
     * @param newConnection 是否使用新连接
     * @param database 数据库
     * @return 受影响的行数
     */
    default int insertBatch(String database, String schema, List<String> sqlList, boolean newConnection) {
        if (CollectionUtil.isEmpty(sqlList)) {
            return 0;
        }
        this.executeSqlList(database, schema, sqlList);
        return sqlList.size();
    }

    /**
     * 执行单条SQL
     *
     * @param schema 模式名称
     * @param sql    SQL语句
     * @param dbName 数据库名称
     * @return 执行结果
     */
    default DBExecuteResult<?, ?> executeSingleSql(String dbName, String schema, String sql) {
        return null;
    }

    /**
     * 执行SQL语句
     *
     * @param sql SQL语句
     * @return 执行结果
     */
    default DBQueryResults<? extends DBQueryResult> executeSql(String sql) {
        return this.executeSql(null, null, sql);
    }

    // 已下线：单作用域入口，统一使用 executeSql(database, schema, sql)

    //    /**
    //     * 执行sql
    //     *
    //     * @param schema 模式/库
    //     * @param sql    sql
    //     * @return 结果
    //     */
    //    @Deprecated
    //    default DBQueryResults<? extends DBQueryResult> executeSql(String schema, String sql) {
    //        return this.executeSql(null, schema, sql);
    //    }

    /**
     * 执行sql
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sql      sql
     * @return 结果
     */
    default DBQueryResults<? extends DBQueryResult> executeSql(String database, String schema, String sql) {
        return null;
    }

    /**
     * 执行一组 SQL，全部成功才提交
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sqlList  SQL 列表
     */
    default void executeSqlList(String database, String schema, List<String> sqlList) {
        if (CollectionUtil.isEmpty(sqlList)) {
            return;
        }
        Connection connection = null;
        // 只在调用方处于自动提交时自己开启事务，结束后必须还原，
        // 否则连接池里的连接会一直停留在手动提交状态：后续 DDL/DML 未提交，
        // 同一库的其它连接也看不到这些变更。
        boolean manageTransaction = true;
        try {
            connection = this.connection(database, schema);
            manageTransaction = connection.getAutoCommit();
            if (manageTransaction) {
                connection.setAutoCommit(false);
            }
            try (Statement statement = connection.createStatement()) {
                for (String sql : sqlList) {
                    if (StringUtil.isBlank(sql)) {
                        continue;
                    }
                    this.printSql(sql);
                    statement.execute(sql);
                }
            }
            if (manageTransaction) {
                connection.commit();
            }
        } catch (Exception ex) {
            if (manageTransaction) {
                DBUtil.rollback(connection);
            }
            throw new DBException(ex);
        } finally {
            if (manageTransaction) {
                this.restoreAutoCommitQuietly(connection);
            }
        }
    }

    /**
     * 静默还原连接的自动提交模式
     *
     * @param connection 连接
     */
    private void restoreAutoCommitQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            if (!connection.getAutoCommit()) {
                connection.setAutoCommit(true);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Execute SQL and return raw JDBC result sets.
     *
     * @param name schema/database name
     * @param sql  SQL statement
     * @return raw result sets
     * @throws Exception execution error
     */
    default DBRawQueryResults executeSqlRaw(String name, String sql) throws Exception {
        DBRawQueryResults results = new DBRawQueryResults();
        Connection connection;
        try {
            this.printSql(sql);
            List<String> sqlList = DBSqlParser.getParser(sql, this.getDialect()).parseSql();
            if (StringUtil.isNotBlank(name)) {
                connection = this.connection(name);
            } else {
                connection = this.connection();
            }
            connection.setAutoCommit(false);
            for (String execSql : sqlList) {
                Statement statement = connection.createStatement();
                try {
                    boolean hasResult = statement.execute(execSql);
                    while (true) {
                        if (hasResult) {
                            results.add(statement, statement.getResultSet());
                        }
                        if (!statement.getMoreResults(Statement.KEEP_CURRENT_RESULT) && statement.getUpdateCount() == -1) {
                            break;
                        }
                        hasResult = statement.getResultSet() != null;
                    }
                } catch (Exception ex) {
                    try {
                        statement.close();
                    } catch (Exception ignored) {
                    }
                    throw ex;
                }
            }
            return results;
        } catch (Exception ex) {
            results.close();
            throw ex;
        }
    }

    /**
     * Execute SQL and return raw JDBC result sets.
     *
     * @param sql SQL statement
     * @return raw result sets
     * @throws Exception execution error
     */
    default DBRawQueryResults executeSqlRaw(String sql) throws Exception {
        return this.executeSqlRaw(null, sql);
    }

    // 已下线：单作用域入口，统一使用 executeSqlSimple(database, schema, sql)

    //    /**
    //     * 简单执行单条 SQL
    //     * <p>
    //     * 统一负责打印、关闭自动提交、提交与回滚，客户端只需关注 SQL 本身。
    //     *
    //     * @param schema 库名称或者模式名称
    //     * @param sql    SQL
    //     */
    //    @Deprecated
    //    default void executeSqlSimple(String schema, String sql) {
    //        DBScopeLevel level = this.getDialect().scopeLevel();
    //        this.executeSqlSimple(level.database(schema), level.schema(schema), sql);
    //    }

    /**
     * 简单执行单条 SQL
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sql      SQL
     */
    default void executeSqlSimple(String database, String schema, String sql) {
        Connection connection = null;
        try {
            this.printSql(sql);
            connection = this.connection(database, schema);
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.execute(sql);
            }
            connection.commit();
        } catch (Exception ex) {
            JulLog.warn("execute sql failed:\n{}", sql);
            DBUtil.rollback(connection);
            throw new DBException(ex);
        }
    }

    /**
     * 解释SQL
     *
     * @param schema 模式名称
     * @param sql    SQL语句
     * @param dbName 数据库名称
     * @return 执行计划结果
     */
    default DBQueryResults<? extends DBQueryResult> explainSql(String dbName, String schema, String sql) {
        return null;
    }

    /**
     * 统计数量
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sql      统计 SQL，首列为数量
     * @param params   参数
     * @return 数量
     */
    default int count(String database, String schema, String sql, Object... params) {
        String value = this.queryString(database, schema, sql, params);
        if (StringUtil.isBlank(value)) {
            return 0;
        }
        return Integer.parseInt(value.trim());
    }

    /**
     * 查询单值（第一行第一列）
     * <p>
     * 供计数、存在性判断、定义查询等模版场景复用。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sql      SQL
     * @param params   参数
     * @return 结果，无数据返回 null
     */
    default String queryString(String database, String schema, String sql, Object... params) {
        try {
            this.printSql(sql);
            Connection connection = this.connection(database, schema);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                fillParams(statement, params);
                try (ResultSet resultSet = statement.executeQuery()) {
                    DBUtil.printMetaData(resultSet);
                    return resultSet.next() ? resultSet.getString(1) : null;
                }
            }
        } catch (Exception ex) {
            throw new DBException(ex);
        }
    }

    /**
     * 查询单值并转为长整型
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sql      SQL
     * @param params   参数
     * @return 结果，无数据返回 0
     */
    default long queryLong(String database, String schema, String sql, Object... params) {
        String value = this.queryString(database, schema, sql, params);
        if (StringUtil.isBlank(value)) {
            return 0L;
        }
        return Long.parseLong(value.trim());
    }

    /**
     * 绑定参数
     *
     * @param statement 语句
     * @param params    参数
     * @throws Exception 异常
     */
    private static void fillParams(PreparedStatement statement, Object... params) throws Exception {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            DBUtil.setVal(statement, params[i], i + 1);
        }
    }

    /**
     * 获取自增列
     * <p>
     * 通用实现：读取 JDBC 生成键的第一列。方言只需以
     * {@code RETURN_GENERATED_KEYS}（或 {@code Statement.RETURN_GENERATED_KEYS}）执行插入即可复用。
     *
     * @param statement 语句块
     * @return 结果
     * @throws Exception 异常
     */
    default Long getGeneratedKeys(Statement statement) throws Exception {
        if (statement == null) {
            return null;
        }
        try (ResultSet resultSet = statement.getGeneratedKeys()) {
            return resultSet != null && resultSet.next() ? resultSet.getLong(1) : null;
        }
    }

    /**
     * 打印sql
     *
     * @param sql sql
     */
    void printSql(String sql);

    // ===== 事件 =====

    /**
     * 查询事件
     *
     * @param param 查询参数
     * @param <T>   事件类型
     * @return 事件
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default <T extends DBEvent> T selectEvent(DBEventSelectParam param) {
//        try {
//            String dbName = param.getDbName();
//            String eventName = param.getEventName();
//            String sql = """
//                    SELECT
//                        *
//                    FROM
//                        `INFORMATION_SCHEMA`.`EVENTS`
//                    WHERE
//                        `EVENT_SCHEMA` = ?
//                    AND
//                        `EVENT_NAME` = ?
//                    """;
//            this.printSql(sql);
//            PreparedStatement statement = this.connection(param.getDbName(), param.getSchema()).prepareStatement(sql);
//            statement.setString(1, dbName);
//            statement.setString(2, eventName);
//            ResultSet resultSet = statement.executeQuery();
//            DBUtil.printMetaData(resultSet);
//            // 未命中时必须返回 null：预建空对象会让改名/克隆/删除流程误判「事件仍存在」
//            if (!resultSet.next()) {
//                IOUtil.close(resultSet);
//                IOUtil.close(statement);
//                return null;
//            }
//            T event = this.newEventInstance();
//            event.setDbName(dbName);
//            event.setName(eventName);
//            {
//                event.setType(resultSet.getString("EVENT_TYPE"));
//                event.setStarts(resultSet.getDate("STARTS"));
//                event.setEnds(resultSet.getDate("ENDS"));
//                event.setExecuteAt(resultSet.getDate("EXECUTE_AT"));
//                event.setIntervalValue(resultSet.getInt("INTERVAL_VALUE"));
//                event.setIntervalField(resultSet.getString("INTERVAL_FIELD"));
//                event.setEventStatus(resultSet.getString("STATUS"));
//                event.setOnCompletion(resultSet.getString("ON_COMPLETION"));
//                event.setComment(resultSet.getString("EVENT_COMMENT"));
//                event.setDefinition(resultSet.getString("EVENT_DEFINITION"));
//                if (param.isFull()) {
//                    event.setCreateDefinition(this.showCreateEvent(event));
//                }
//            }
//            IOUtil.close(resultSet);
//            IOUtil.close(statement);
//            return event;
//        } catch (Exception ex) {
//            throw new DBException(ex);
//        }
//    }
    default <T extends DBEvent> T selectEvent(DBEventSelectParam param) {
        return null;
    }

    /**
     * 查询事件（完整信息）
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param eventName 事件名称
     * @param <T>       事件类型
     * @return 事件
     */
//    /**
//     * 查询事件（完整信息）
//     *
//     * @param database  库名称
//     * @param schema    模式名称
//     * @param eventName 事件名称
//     * @param <T>       事件类型
//     * @return 事件
//     */
//    default <T extends DBEvent> T selectEvent(String database, String schema, String eventName) {
//        return this.selectEvent(database, schema, eventName, true);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 查询事件
     *
     * @param database  库名称
     * @param schema    模式名称
     * @param eventName 事件名称
     * @param full      是否查询完整信息
     * @param <T>       事件类型
     * @return 事件
     */
//    /**
//     * 查询事件
//     *
//     * @param database  库名称
//     * @param schema    模式名称
//     * @param eventName 事件名称
//     * @param full      是否查询完整信息
//     * @param <T>       事件类型
//     * @return 事件
//     */
//    default <T extends DBEvent> T selectEvent(String database, String schema, String eventName, boolean full) {
//        DBEventSelectParam param = new DBEventSelectParam(database, schema, eventName);
//        param.setFull(full);
//        this.applyScope(param, database, schema);
//        return this.selectEvent(param);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 查询事件（简要信息）
     *
     * @param param 库名称；模式名称；事件名称
     * @param <T>       事件类型
     * @return 事件
     */
    default <T extends DBEvent> T selectEventSimple(DBEventSelectParam param) {
        param.setFull(false);
        this.applyScope(param, param.getDbName(), param.getSchema());
        return this.selectEvent(param);
    }

    /**
     * 查询事件列表
     * <p>
     * 方言实现：仅 MySQL/MariaDB 支持；未支持方言返回空列表。
     *
     * @param param 查询参数
     * @param <T>   事件类型
     * @return 事件列表
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default <T extends DBEvent> List<T> selectEvents(DBEventSelectParam param) {
//        List<T> list = new ArrayList<>();
//        try {
//            String dbName = param.getDbName();
//            String sql = """
//                    SELECT
//                        *
//                    FROM
//                        `INFORMATION_SCHEMA`.`EVENTS`
//                    WHERE
//                        `EVENT_SCHEMA` = ?
//                    """;
//            this.printSql(sql);
//            PreparedStatement statement = this.connection(param.getDbName(), param.getSchema()).prepareStatement(sql);
//            statement.setString(1, dbName);
//            ResultSet resultSet = statement.executeQuery();
//            DBUtil.printMetaData(resultSet);
//            while (resultSet.next()) {
//                T event = this.newEventInstance();
//                event.setDbName(dbName);
//                event.setName(resultSet.getString("EVENT_NAME"));
//                event.setType(resultSet.getString("EVENT_TYPE"));
//                event.setStarts(resultSet.getDate("STARTS"));
//                event.setEnds(resultSet.getDate("ENDS"));
//                event.setExecuteAt(resultSet.getDate("EXECUTE_AT"));
//                event.setIntervalValue(resultSet.getInt("INTERVAL_VALUE"));
//                event.setIntervalField(resultSet.getString("INTERVAL_FIELD"));
//                event.setEventStatus(resultSet.getString("STATUS"));
//                event.setOnCompletion(resultSet.getString("ON_COMPLETION"));
//                event.setComment(resultSet.getString("EVENT_COMMENT"));
//                event.setDefinition(resultSet.getString("EVENT_DEFINITION"));
//                if (param.isFull()) {
//                    event.setCreateDefinition(this.showCreateEvent(event));
//                }
//                list.add(event);
//            }
//            IOUtil.close(resultSet);
//            IOUtil.close(statement);
//            DBName.sortItems(list);
//            return list;
//        } catch (Exception ex) {
//            throw new DBException(ex);
//        }
//    }
    default <T extends DBEvent> List<T> selectEvents(DBEventSelectParam param) {
        return List.of();
    }

    /**
     * 查询事件列表（完整信息）
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T>      事件类型
     * @return 事件列表
     */
    default <T extends DBEvent> List<T> selectEvents(String database, String schema) {
        DBEventSelectParam selectParam = new DBEventSelectParam(database, schema, null);
        selectParam.setFull(true);
        return this.selectEvents(selectParam);
    }

    /**
     * 查询事件列表
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param full     是否查询完整信息
     * @param <T>      事件类型
     * @return 事件列表
     */
//    /**
//     * 查询事件列表
//     *
//     * @param database 库名称
//     * @param schema   模式名称
//     * @param full     是否查询完整信息
//     * @param <T>      事件类型
//     * @return 事件列表
//     */
//    default <T extends DBEvent> List<T> selectEvents(String database, String schema, boolean full) {
//        DBEventSelectParam param = new DBEventSelectParam(database, schema, null);
//        param.setFull(full);
//        this.applyScope(param, database, schema);
//        return this.selectEvents(param);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 查询事件列表（简要信息）
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param <T>      事件类型
     * @return 事件列表
     */
    default <T extends DBEvent> List<T> selectEventsSimple(String database, String schema) {
        DBEventSelectParam selectParam = new DBEventSelectParam(database, schema, null);
        selectParam.setFull(false);
        return this.selectEvents(selectParam);
    }

    /*
     * 事件（调度器事件）
     */

    /**
     * 创建方言的事件模型
     *
     * @return 事件实例
     */
    default DBEvent newEvent() {
        throw new UnsupportedOperationException("Event model is not supported by the current dialect");
    }

    /**
     * 创建方言的事件模型
     *
     * @param <T> 事件类型
     * @return 事件实例
     */
    /**
     * 创建方言事件实例
     *
     * @param <T> 事件类型
     * @return 事件实例
     */
    @SuppressWarnings("unchecked")

    default <T extends DBEvent> T newEventInstance() {
        return (T) this.newEvent();
    }

    /**
     * 创建事件
     *
     * @param param 创建参数
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default void createEvent(DBEventCreateParam<?> param) {
//        this.executeSqlSimple(param.getDbName(), param.getSchema(), this.eventCreateSql(param));
//    }
    default void createEvent(DBEventCreateParam<?> param) {
        throw new UnsupportedOperationException("Events are not supported by the current dialect");
    }

    /**
     * 修改事件
     *
     * @param param 修改参数
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default void alertEvent(DBEventAlertParam<?> param) {
//        this.executeSqlSimple(param.getDbName(), param.getSchema(), this.eventAlertSql(param));
//    }
    default void alertEvent(DBEventAlertParam<?> param) {
        throw new UnsupportedOperationException("Events are not supported by the current dialect");
    }

    /**
     * 重命名事件
     *
     * @param param 库名称；模式名称；原事件名称；新事件名称
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default void renameEvent(DBRenameParam param) {
//        String database = param.getDbName();
//        String schema = param.getSchema();
//        String oldEventName = param.getName();
//        String newEventName = param.getNewName();
//        String dbName = this.scopeOf(database, schema);
//        StringBuilder sql = new StringBuilder("ALTER EVENT ");
//        sql.append(DBUtil.wrap(dbName, oldEventName, this.getDialect()))
//                .append(" RENAME TO ")
//                .append(DBUtil.wrap(dbName, newEventName, this.getDialect()));
//        this.executeSqlSimple(database, schema, sql.toString());
//    }
    default void renameEvent(DBRenameParam param) {
        throw new UnsupportedOperationException("Events are not supported by the current dialect");
    }

    /**
     * 克隆事件
     *
     * @param param 库名称；模式名称；事件名称；新事件名称
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default void cloneEvent(DBCloneParam param) {
//        String database = param.getDbName();
//        String schema = param.getSchema();
//        String eventName = param.getName();
//        String newEventName = param.getNewName();
//        DBEvent sourceEvent = new DBEventBase(this.getDialect());
//        sourceEvent.setDbName(database);
//        sourceEvent.setSchema(schema);
//        sourceEvent.setName(eventName);
//        String sql = this.showCreateEvent(sourceEvent);
//        String dbName = this.scopeOf(database, schema);
//        sql = sql.replace("EVENT " + DBUtil.wrap(eventName, this.getDialect()),
//                "EVENT " + DBUtil.wrap(newEventName, this.getDialect()));
//        sql = sql.replace("EVENT " + DBUtil.wrap(dbName, eventName, this.getDialect()),
//                "EVENT " + DBUtil.wrap(dbName, newEventName, this.getDialect()));
//        this.executeSqlSimple(database, schema, sql);
//    }
    default void cloneEvent(DBCloneParam param) {
        throw new UnsupportedOperationException("Events are not supported by the current dialect");
    }

    /**
     * 删除事件
     *
     * @param event 事件
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default void dropEvent(DBEvent event) {
//        String sql = "DROP EVENT " + DBUtil.wrap(event.getDbName(), event.getName(), this.getDialect());
//        this.executeSqlSimple(event.getDbName(), event.getSchema(), sql);
//    }
    default void dropEvent(DBEvent event) {
        throw new UnsupportedOperationException("Events are not supported by the current dialect");
    }

    /**
     * 删除事件（不存在时跳过）
     *
     * @param object 库名称，可为空；模式名称；事件名称
     */
    default void dropEventIfExists(DBEvent object) {
        String database = object.getDbName();
        String schema = object.getSchema();
        String eventName = object.getName();
        if (StringUtil.isBlank(eventName)) {
            return;
        }
        DBEventSelectParam param = new DBEventSelectParam(database, schema, eventName);
        this.applyScope(param, database, schema);
        // 复用查询到的真实事件对象，避免传入临时构造的基类对象
        DBEvent event = this.<DBEvent>selectEvent(param);
        if (event != null) {
            this.dropEvent(event);
        }
    }

    /**
     * 删除对象（不存在时跳过，按对象类型分派）
     * <p>
     * 供数据迁移等「按对象类型批量清理目标端」的场景使用：调用方只持有对象类型
     * 与名称，无需自行拼装 {@code DROP xxx} 语句。
     * 支持的对象类型：TABLE、VIEW、FUNCTION、PROCEDURE、TRIGGER、SEQUENCE、EVENT、TYPE。
     *
     * @param param 库名称，可为空；模式名称；对象名称；对象类型
     * @throws Exception 异常
     */
    default void dropObjectIfExists(DBObjectParam param) throws Exception {
        String database = param.getDbName();
        String schema = param.getSchema();
        String objectName = param.getName();
        String objectType = param.getObjectType();
        boolean cascade = param.isCascade();
        if (StringUtil.isBlank(objectName) || StringUtil.isBlank(objectType)) {
            return;
        }
        switch (objectType.toUpperCase(Locale.ROOT)) {
            case "TABLE" -> {
                DBTable table = new DBTableBase(this.getDialect());
                table.setDbName(database);
                table.setSchema(schema);
                table.setName(objectName);
                this.dropTableIfExists(table);
            }
            case "VIEW" -> {
                DBView view = new DBViewBase(this.getDialect());
                view.setDbName(database);
                view.setSchema(schema);
                view.setName(objectName);
                this.dropViewIfExists(view);
            }
            case "INDEX" -> {
                DBIndex index = new DBIndexBase(this.getDialect());
                index.setDbName(database);
                index.setSchema(schema);
                index.setName(objectName);
                this.dropIndexIfExists(index);
            }
            case "FUNCTION" -> {
                DBFunction function = new DBFunctionBase(this.getDialect());
                function.setDbName(database);
                function.setSchema(schema);
                function.setName(objectName);
                this.dropFunctionIfExists(function);
            }
            case "PROCEDURE" -> {
                DBProcedure procedure = new DBProcedureBase(this.getDialect());
                procedure.setDbName(database);
                procedure.setSchema(schema);
                procedure.setName(objectName);
                this.dropProcedureIfExists(procedure);
            }
            case "TRIGGER" -> {
                DBTrigger trigger = new DBTriggerBase(this.getDialect());
                trigger.setDbName(database);
                trigger.setSchema(schema);
                trigger.setName(objectName);
                this.dropTriggerIfExists(trigger);
            }
            case "SEQUENCE" -> {
                DBSequence sequence = new DBSequenceBase(this.getDialect());
                sequence.setDbName(database);
                sequence.setSchema(schema);
                sequence.setName(objectName);
                this.dropSequenceIfExists(sequence);
            }
            case "EVENT" -> {
                DBEvent event = new DBEventBase(this.getDialect());
                event.setDbName(database);
                event.setSchema(schema);
                event.setName(objectName);
                this.dropEventIfExists(event);
            }
            case "TYPE", "DOMAIN", "CLASS" -> {
                DBType type = new DBTypeBase(this.getDialect());
                type.setDbName(database);
                type.setSchema(schema);
                type.setName(objectName);
                type.setObjectType(objectType);
                type.setCascade(cascade);
                this.dropTypeIfExists(type);
            }
            default -> {
            }
        }
    }

//    /**
//     * 删除对象（不存在时跳过，可要求级联删除依赖对象）
//     * <p>
//     * 默认实现忽略 {@code cascade}，方言按自身语义删除；需要额外子句的方言覆写本方法。
//     *
//     * @param database   库名称，可为空
//     * @param schema     模式名称
//     * @param objectName 对象名称
//     * @param objectType 对象类型
//     * @param cascade    是否删除依赖对象
//     * @throws Exception 异常
//     */
//    default void dropObjectIfExists(DBObjectParam param) throws Exception {
//        String database = param.getDbName();
//        String schema = param.getSchema();
//        String objectName = param.getName();
//        String objectType = param.getObjectType();
//        boolean cascade = param.isCascade();
//        this.dropObjectIfExists(database, schema, objectName, objectType);
//    }
    // 已停用：统一由对象入口提供，原文按项目约定保留。

    /**
     * 查询建事件语句（过渡入口）
     *
     * @param database  库名称，可为空
     * @param schema    模式名称
     * @param eventName 事件名称
     * @return 建事件语句
     * @deprecated 改用对象入口 {@link #showCreateEvent(DBEvent)}
     */
//    /**
//     * 查询建事件语句（过渡入口）
//     *
//     * @param database  库名称，可为空
//     * @param schema    模式名称
//     * @param eventName 事件名称
//     * @return 建事件语句
//     * @deprecated 改用对象入口 {@link #showCreateEvent(DBEvent)}
//     */
//    default String showCreateEvent(String database, String schema, String eventName) {
//        DBEvent event = new DBEventBase(this.getDialect());
//        event.setDbName(database);
//        event.setSchema(schema);
//        event.setName(eventName);
//        return this.showCreateEvent(event);
//    }
    // 已停用：改用对象/Param 入口，原文按项目约定保留待清理。

    /**
     * 查询建事件语句
     * <p>
     * 统一入口：对象参数优先，方言覆写本方法。
     *
     * @param event 事件
     * @return 建事件语句
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default String showCreateEvent(DBEvent event) {
//        if (event == null) {
//            return null;
//        }
//        try {
//            String sql = "SHOW CREATE EVENT " + DBUtil.wrap(event.getName(), this.getDialect());
//            this.printSql(sql);
//            try (Statement statement = this.connection(event.getDbName(), event.getSchema()).createStatement();
//                 ResultSet resultSet = statement.executeQuery(sql)) {
//                if (resultSet.next()) {
//                    return resultSet.getString("Create Event");
//                }
//                return StringUtil.blankToDefault(event.getCreateDefinition(), event.getDefinition());
//            }
//        } catch (Exception ex) {
//            throw new DBException(ex);
//        }
//    }
    default String showCreateEvent(DBEvent event) {
        return null;
    }

    /**
     * 生成建事件语句
     *
     * @param param 创建参数
     * @return 建事件语句
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default String eventCreateSql(DBEventCreateParam<?> param) {
//        return this.eventDefinitionSql("CREATE", param);
//    }
//    default String eventCreateSql(DBEventCreateParam<?> param) {
//        throw new UnsupportedOperationException("Events are not supported by the current dialect");
//    }

    /**
     * 生成改事件语句
     *
     * @param param 修改参数
     * @return 改事件语句
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default String eventAlertSql(DBEventAlertParam<?> param) {
//        return this.eventDefinitionSql("ALTER", param);
//    }
//    default String eventAlertSql(DBEventAlertParam<?> param) {
//        throw new UnsupportedOperationException("Events are not supported by the current dialect");
//    }

    /**
     * 生成事件定义语句
     *
     * @param action 动作，{@code CREATE} 或 {@code ALTER}
     * @param param  事件参数
     * @return 事件定义语句
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default String eventDefinitionSql(String action, DBEventCreateParam<?> param) {
//        DBDialect dialect = this.getDialect();
//        DBEvent event = param.event();
//        String dbName = param.getDbName() == null ? event.getDbName() : param.getDbName();
//        StringBuilder sql = new StringBuilder(action);
//        if (StringUtil.isNotBlank(event.getDefiner())) {
//            sql.append(" DEFINER = ").append(event.getDefiner());
//        }
//        sql.append(" EVENT ").append(DBUtil.wrap(dbName, event.getName(), dialect));
//        sql.append("\nON SCHEDULE ");
//        if (event.isOnTimeType()) {
//            sql.append("AT ").append(event.executeAt(dialect));
//            sql.append(this.eventIntervalClause(event.getIntervalValue(), event.getIntervalField()));
//        } else {
//            sql.append("\nEVERY '").append(event.getIntervalValue()).append("' ").append(event.getIntervalField());
//            if (event.getStarts() != null) {
//                sql.append(" STARTS ").append(event.starts(dialect));
//                sql.append(this.eventIntervalClause(event.getStartIntervalValue(), event.getStartIntervalField()));
//            }
//            if (event.getEnds() != null) {
//                sql.append(" ENDS ").append(event.ends(dialect));
//                sql.append(this.eventIntervalClause(event.getEndIntervalValue(), event.getEndIntervalField()));
//            }
//        }
//        if (event.getOnCompletion() != null) {
//            sql.append(" \nON COMPLETION ").append(event.getOnCompletion());
//        }
//        String status = this.eventStatusClause(event);
//        if (status != null) {
//            sql.append(" \n").append(status);
//        }
//        if (event.getComment() != null) {
//            sql.append(" \nCOMMENT ").append(DBUtil.wrapData(event.getComment(), dialect));
//        }
//        if (event.getDefinition() != null) {
//            sql.append(" \nDO ").append(event.getDefinition());
//        }
//        return sql.toString();
//    }
//    default String eventDefinitionSql(String action, DBEventCreateParam<?> param) {
//        throw new UnsupportedOperationException("Events are not supported by the current dialect");
//    }

    /**
     * 生成事件间隔子句
     * <p>
     * 间隔值与间隔单位必须同时有效才可输出：从 {@code INFORMATION_SCHEMA.EVENTS}
     * 读回单次事件时 {@code INTERVAL_VALUE} 可能为 {@code 0}，而
     * {@code INTERVAL_FIELD} 为空，直接拼接会得到 {@code + INTERVAL '0' null}。
     *
     * @param value 间隔值
     * @param field 间隔单位
     * @return 间隔子句，无有效间隔时返回空串
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default String eventIntervalClause(Integer value, String field) {
//        if (value == null || value <= 0 || StringUtil.isBlank(field)) {
//            return "";
//        }
//        return " + INTERVAL '" + value + "' " + field;
//    }
//    default String eventIntervalClause(Integer value, String field) {
//        return "";
//    }

    /**
     * 获取事件状态子句
     * <p>
     * 事件状态来自 {@code INFORMATION_SCHEMA.EVENTS.STATUS} 时是
     * {@code ENABLED}/{@code DISABLED}/{@code SLAVESIDE_DISABLED}，写入语句时需要转成
     * {@code ENABLE}/{@code DISABLE}/{@code DISABLE ON SLAVE}。
     *
     * @param event 事件
     * @return 状态子句，无状态时返回 {@code null}
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default String eventStatusClause(DBEvent event) {
//        String status = event.getEventStatus();
//        if (StringUtil.isBlank(status)) {
//            return null;
//        }
//        if (StringUtil.equalsIgnoreCase(status, "ENABLED")) {
//            return "ENABLE";
//        }
//        if (StringUtil.equalsIgnoreCase(status, "DISABLED")) {
//            return "DISABLE";
//        }
//        if (StringUtil.containsIgnoreCase(status, "SLAVE")) {
//            return "DISABLE ON SLAVE";
//        }
//        return status.toUpperCase(Locale.ROOT);
//    }
//    default String eventStatusClause(DBEvent event) {
//        return null;
//    }

    /**
     * 查询事件数量
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 事件数量
     */
    // 仅 MySQL/MariaDB 支持，SQL 生成已移至 MysqlEventSqlGenerator / MariadbEventSqlGenerator；原文按项目约定保留待清理。
//    default int eventSize(String database, String schema) {
//        try {
//            String dbName = this.scopeOf(database, schema);
//            String sql = """
//                    SELECT
//                        COUNT(*)
//                    FROM
//                        `INFORMATION_SCHEMA`.`EVENTS`
//                    WHERE
//                        `EVENT_SCHEMA` = ?
//                    """;
//            this.printSql(sql);
//            try (PreparedStatement statement = this.connection(database, schema).prepareStatement(sql)) {
//                statement.setString(1, dbName);
//                try (ResultSet resultSet = statement.executeQuery()) {
//                    DBUtil.printMetaData(resultSet);
//                    return resultSet.next() ? resultSet.getInt(1) : 0;
//                }
//            }
//        } catch (Exception ex) {
//            throw new DBException(ex);
//        }
//    }
    default int eventSize(String database, String schema) {
        return 0;
    }

    /**
     * 查询建事件语句
     *
     * @return 建事件语句
     * @deprecated 零散参数不可控，改用 {@link #showCreateEvent(DBEvent)}
     */
    //@Deprecated

    // ===== 元信息 =====

    /**
     * 查询客户端字符集
     *
     * @return 字符集
     */
    default String selectClientCharacter() {
        return "utf-8";
    }

    /**
     * 获取数据库产品信息
     *
     * @return 产品信息
     */
    String selectProduct();

    /**
     * 获取数据库版本
     *
     * @return 版本
     */
    String selectVersion();

    /**
     * 查询支持的字符集列表
     *
     * @return 字符集列表
     */
    default List<String> charsets() {
        return List.of();
    }

    // ===== 特性 =====

    /**
     * 是否支持指定特性
     *
     * @param feature 特性
     * @return 结果
     */
    default boolean isSupportFeature(DBFeature feature) {
        return false;
    }

    /**
     * 是否支持检查约束特性
     *
     * @return 结果
     */
    default boolean isSupportCheckFeature() {
        return this.isSupportFeature(DBFeature.CHECK);
    }

    /**
     * 是否支持事件/调度器特性
     *
     * @return 结果
     */
    default boolean isSupportEventFeature() {
        return this.isSupportFeature(DBFeature.EVENT);
    }

    /**
     * 是否支持触发器特性。
     * <p>
     * 触发器是多数关系型数据库的基础能力；按版本决定能力的数据库可覆盖本方法，
     * 不应强制所有客户端在 {@link #isSupportFeature(DBFeature)} 中重复声明。
     *
     * @return 结果
     */
    default boolean isSupportTriggerFeature() {
        return this.getDialect() != DBDialect.ACCESS;
    }

    /**
     * 获取数据库连接管理器
     *
     * @return 结果
     */

}

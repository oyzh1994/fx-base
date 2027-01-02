package cn.oyzh.fx.db;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 数据库类型(方言)
 * <p>
 * 除标识数据库类型外，方言还声明三级层级的支持情况与连接的划分方式，
 * 客户端因此可以统一以「库 + 模式」两个入参调用，由方言决定实际使用哪一级：
 * <ul>
 *     <li>{@link #supportDatabase()}：是否存在库（database/catalog）层级</li>
 *     <li>{@link #supportSchema()}：是否存在模式（schema）层级</li>
 *     <li>{@link #connectionScope()}：连接按哪一级划分</li>
 * </ul>
 * <p>
 * 注意「层级存在」与「连接能切换层级」是两件事：{@link #connectionScope()} 只描述连接的
 * 复用粒度，不代表会话能切换模式。能否切换取决于驱动与服务端是否提供会话级默认模式，
 * 二者都没有的方言（SQL Server）只能按库划分连接，模式限定交给语句（见 {@link #SQLSERVER}）。
 *
 * @author oyzh
 * @since 2026-09-01
 */
public enum DBDialect {

    /**
     * SQLite，库为 main/temp/附加库，无模式层级，单连接
     */
    SQLITE(true, false, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE, false),

    /**
     * H2，单库单连接，模式层级存在
     */
    H2(false, true, DBConnectionScope.SINGLE, DBScopeLevel.SCHEMA, false),

    /**
     * HSQLDB，单库单连接，模式层级存在
     */
    HSQLDB(false, true, DBConnectionScope.SINGLE, DBScopeLevel.SCHEMA, false),

    /**
     * Apache Derby，单库单连接，模式层级存在；无库切换，连接为嵌入式或网络库
     */
    DERBY(false, true, DBConnectionScope.SINGLE, DBScopeLevel.SCHEMA, false),

    /**
     * DuckDB，单库（单文件）单连接，模式层级存在
     */
    DUCKDB(false, true, DBConnectionScope.SINGLE, DBScopeLevel.SCHEMA, false),

    /**
     * CrateDB，单目录（crate）、多模式（默认 doc），单连接并通过会话 search_path 切换当前模式
     */
    CRATEDB(false, true, DBConnectionScope.SINGLE, DBScopeLevel.SCHEMA, false),

    /**
     * ClickHouse，库层级存在，无独立模式层级，连接按库划分
     */
    CLICKHOUSE(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, false),

    /**
     * TDengine，库层级存在，无独立模式层级，连接按库划分
     */
    TDENGINE(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, false),

    /**
     * MySQL，库层级存在，无独立模式层级
     */
    MYSQL(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * TDSQL（Tencent Distributed SQL，MySQL 兼容形态），库层级存在，无独立模式层级
     */
    TDSQL(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * MariaDB，库层级存在，无独立模式层级
     */
    MARIADB(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * PolarDB-X（MySQL 协议兼容），库层级存在，无独立模式层级
     */
    POLARDBX(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * TiDB，MySQL 协议兼容，库层级存在，无独立模式层级
     */
    TIDB(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * Dolt，MySQL 协议兼容的版本控制数据库，库层级存在，无独立模式层级
     */
    DOLT(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * GreatSQL，基于 MySQL 8.4 LTS 的兼容分支、协议兼容，库层级存在，无独立模式层级
     */
    GREATSQL(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * OceanBase（MySQL 兼容模式），库层级存在，无独立模式层级；与 MySQL 一样按库划分连接、
     * 索引删除需用 ON 指定所属表。此处仅覆盖 MySQL 兼容模式，Oracle 兼容模式暂未接入。
     */
    OCEANBASE(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, true),

    /**
     * MongoDB，无库/模式层级，单连接
     */
    MONGODB(false, false, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE, false),

    /**
     * 达梦，按模式划分连接
     */
    DAMENG(false, true, DBConnectionScope.SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * PostgreSQL，库 + 模式分层，连接按库 + 模式划分
     */
    POSTGRESQL(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * KingbaseES，库 + 模式分层，连接按库 + 模式划分（兼容 PostgreSQL 形态）
     */
    KINGBASE(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * CockroachDB，库 + 模式分层，连接按库 + 模式划分（兼容 PostgreSQL 形态）
     */
    COCKROACHDB(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * openGauss，库 + 模式分层，连接按库 + 模式划分（兼容 PostgreSQL 形态）
     */
    OPENGAUSS(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * SQL Server，库 + 模式分层，连接按库划分
     * <p>
     * 这里之所以不是按「库 + 模式」划分，是因为 SQL Server 无法在连接层指定模式：
     * <ul>
     *     <li>驱动：mssql-jdbc 的 {@code SQLServerConnection#setSchema} 是空实现，只
     *     {@code addWarning("在此驱动程序版本中，setSchema 无操作")} 后直接返回；{@code getSchema()}
     *     执行的是 {@code SELECT SCHEMA_NAME()}，即登录主体的默认模式，恒为 {@code dbo}
     *     （或该账号的 {@code DEFAULT_SCHEMA}）</li>
     *     <li>服务端：对象名解析顺序为 {@code sys} → 调用者的 {@code DEFAULT_SCHEMA} → {@code dbo}，
     *     而 {@code DEFAULT_SCHEMA} 是数据库主体的属性、不是会话状态；T-SQL 没有 {@code SET SCHEMA}
     *     （DB2 有 {@code SET SCHEMA}、Oracle 有 {@code ALTER SESSION SET CURRENT_SCHEMA}、
     *     PostgreSQL 有连接属性 {@code currentSchema}，所以它们能在连接层生效）</li>
     * </ul>
     * 按「库 + 模式」划分的后果是「假作用域」：每个模式多开一条物理连接，而该连接的会话
     * 仍然是登录默认模式，即「缓存键写着某模式、会话实际是 dbo」。因此这里按库划分，
     * 一个库共用一条连接，模式限定由 SQL 自身承担（执行前为未限定对象补 {@code [模式].}）。
     * <p>
     * {@link #scopeLevel()} 仍为 {@link DBScopeLevel#SCHEMA}：对象是按模式划分的，
     * 单参数 API 传入的依旧是模式名，客户端也仍按「库 + 模式」两个入参调用。
     */
    SQLSERVER(true, true, DBConnectionScope.DATABASE, DBScopeLevel.SCHEMA, true),

    /**
     * Oracle，按模式划分连接
     */
    ORACLE(false, true, DBConnectionScope.SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * DB2，库 + 模式分层，连接按模式划分
     */
    DB2(true, true, DBConnectionScope.SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * Microsoft Access（UCanAccess），单文件、无模式层级，单连接
     */
    ACCESS(true, false, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE, false),

    /**
     * Firebird，单库单文件、无模式层级，单连接；对象名不加模式/库限定
     */
    FIREBIRD(false, false, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE, false),

    /**
     * InterSystems IRIS：命名空间对应库层级（连接 URL / USE DATABASE 切换），
     * SQL 模式对应模式层级；DEFAULT_SCHEMA 为系统级设置而非会话级设置，
     * 因此连接按命名空间划分，对象 SQL 显式携带模式限定。
     */
    IRIS(true, true, DBConnectionScope.DATABASE, DBScopeLevel.SCHEMA, true),

    /**
     * QuestDB，单库单连接、无模式层级（表与视图均位于隐式 public 模式，对象名不带模式限定）
     */
    QUESTDB(true, false, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE, false),

    /**
     * Apache Hive：库层级存在（database 即 schema），无独立模式层级，连接按库划分
     */
    HIVE(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, false),

    /**
     * Trino：catalog（库）与 schema 分层，连接按 catalog + schema 划分（JDBC URL 指定 catalog/schema）
     */
    TRINO(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * Presto：catalog（库）与 schema 分层，连接按 catalog + schema 划分（JDBC URL 指定 catalog/schema）
     */
    PRESTO(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA, false),

    /**
     * Apache Cassandra：keyspace（键空间，即库）层级存在，无独立模式层级，连接按 keyspace 划分（JDBC URL 指定 keyspace）
     */
    CASSANDRA(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, false),

    /**
     * Apache Phoenix，单目录多模式（HBase namespace），单连接并通过 Connection.setSchema 切换当前模式；
     * 默认模式没有名称，界面以 DEFAULT 表示并生成不带模式限定的 SQL。
     */
    PHOENIX(false, true, DBConnectionScope.SINGLE, DBScopeLevel.SCHEMA, false),

    /**
     * InfluxDB（InfluxQL）：库层级存在，无独立模式层级，HTTP 协议按库传参
     */
    INFLUXDB(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE, false),

    /**
     * 通用 JDBC 兼容模式
     * <p>
     * 不代表某一种具体的数据库产品，而是按标准 JDBC API（{@code java.sql.DatabaseMetaData}、
     * {@code Statement}）驱动任意 JDBC 驱动。提供元数据浏览、SQL 查询与执行、表/视图记录增删改、
     * 终端以及索引/触发器/例程/类型的只读信息展示等通用能力，不做任何方言级 SQL 加工，
     * 因此不存在表设计、视图设计、例程设计等对象编辑能力。
     * <p>
     * 作用域模型遵循标准 JDBC：库（catalog）与模式（schema）均按驱动实际元数据能力探测，
     * 界面树据此自动降级展示，不依赖某种数据库方言。
     */
    JDBC(true, true, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE, false),
    ;

    /**
     * 是否支持库层级
     */
    private final boolean database;

    /**
     * 是否支持模式层级
     */
    private final boolean schema;

    /**
     * 连接划分方式
     */
    private final DBConnectionScope connectionScope;

    /**
     * 单作用域入参的归属层级
     */
    private final DBScopeLevel scopeLevel;

    /**
     * 删除索引时索引名是否不可限定、需用 {@code ON} 指定所属表
     */
    private final boolean indexDropOnTable;

    /**
     * 构造DBDialect实例
     *
     * @param database 数据库
     * @param schema 参数
     * @param connectionScope 连接作用域
     * @param scopeLevel 作用域级别
     * @param indexDropOnTable 索引DropOn表
     */
    DBDialect(boolean database, boolean schema,
              DBConnectionScope connectionScope, DBScopeLevel scopeLevel,
              boolean indexDropOnTable) {
        this.database = database;
        this.schema = schema;
        this.connectionScope = connectionScope;
        this.scopeLevel = scopeLevel;
        this.indexDropOnTable = indexDropOnTable;
    }

    /**
     * 是否存在库层级
     *
     * @return 结果
     */
    public boolean supportDatabase() {
        return this.database;
    }

    /**
     * 是否存在模式层级
     *
     * @return 结果
     */
    public boolean supportSchema() {
        return this.schema;
    }

    /**
     * 获取连接划分方式
     * <p>
     * 只描述连接的复用粒度，不代表会话能切换模式；能切换成按模式划分的前提是该方言
     * 存在会话级默认模式（PostgreSQL 的连接属性、Oracle / DB2 的会话语句）。
     *
     * @return 连接划分方式
     */
    public DBConnectionScope connectionScope() {
        return this.connectionScope;
    }

    /**
     * 获取单作用域入参的归属层级
     *
     * @return 归属层级
     */
    public DBScopeLevel scopeLevel() {
        return this.scopeLevel;
    }

    /**
     * 是否按库划分连接
     *
     * @return 结果
     */
    public boolean connectByDatabase() {
        return this.connectionScope == DBConnectionScope.DATABASE;
    }

    /**
     * 是否按模式划分连接
     *
     * @return 结果
     */
    public boolean connectBySchema() {
        return this.connectionScope == DBConnectionScope.SCHEMA;
    }

    /**
     * 是否按库 + 模式划分连接
     *
     * @return 结果
     */
    public boolean connectByDatabaseSchema() {
        return this.connectionScope == DBConnectionScope.DATABASE_SCHEMA;
    }

    /**
     * 是否单一连接
     *
     * @return 结果
     */
    public boolean connectSingle() {
        return this.connectionScope == DBConnectionScope.SINGLE;
    }

    /**
     * 删除索引时索引名是否不可限定、需用 {@code ON} 指定所属表
     * <p>
     * MySQL、MariaDB、SQL Server 的 {@code DROP INDEX} 只接受未限定的索引名，
     * 所属表单独用 {@code ON} 指定；其余方言把索引限定到模式（或库）即可。
     *
     * @return 结果为 {@code true} 时按「DROP INDEX 索引名 ON 表名」拼装
     */
    public boolean indexDropOnTable() {
        return this.indexDropOnTable;
    }

    /**
     * 获取所有方言列表
     *
     * @return 方言列表
     */
    public static List<DBDialect> valueList() {
        List<DBDialect> list = new ArrayList<>();
        Collections.addAll(list, values());
        return list;
    }

}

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
 *
 * @author oyzh
 * @since 2026-09-01
 */
public enum DBDialect {

    /**
     * SQLite，库为 main/temp/附加库，无模式层级，单连接
     */
    SQLITE(true, false, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE),

    /**
     * H2，单库单连接，模式层级存在
     */
    H2(false, true, DBConnectionScope.SINGLE, DBScopeLevel.SCHEMA),

    /**
     * MySQL，库层级存在，无独立模式层级
     */
    MYSQL(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE),

    /**
     * MariaDB，库层级存在，无独立模式层级
     */
    MARIADB(true, false, DBConnectionScope.DATABASE, DBScopeLevel.DATABASE),

    /**
     * MongoDB，无库/模式层级，单连接
     */
    MONGODB(false, false, DBConnectionScope.SINGLE, DBScopeLevel.DATABASE),

    /**
     * 达梦，按模式划分连接
     */
    DAMENG(false, true, DBConnectionScope.SCHEMA, DBScopeLevel.SCHEMA),

    /**
     * PostgreSQL，库 + 模式分层，连接按库 + 模式划分
     */
    POSTGRESQL(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA),

    /**
     * SQL Server，库 + 模式分层，连接按库 + 模式划分
     */
    SQLSERVER(true, true, DBConnectionScope.DATABASE_SCHEMA, DBScopeLevel.SCHEMA),

    /**
     * Oracle，按模式划分连接
     */
    ORACLE(false, true, DBConnectionScope.SCHEMA, DBScopeLevel.SCHEMA),

    /**
     * DB2，库 + 模式分层，连接按模式划分
     */
    DB2(true, true, DBConnectionScope.SCHEMA, DBScopeLevel.SCHEMA),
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

    DBDialect(boolean database, boolean schema,
              DBConnectionScope connectionScope, DBScopeLevel scopeLevel) {
        this.database = database;
        this.schema = schema;
        this.connectionScope = connectionScope;
        this.scopeLevel = scopeLevel;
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

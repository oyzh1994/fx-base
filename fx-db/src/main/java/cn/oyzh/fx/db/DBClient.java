package cn.oyzh.fx.db;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.conn.DBConnManager;
import cn.oyzh.fx.db.query.DBQueryResult;
import cn.oyzh.fx.db.query.DBQueryResults;
import cn.oyzh.fx.db.sql.DBSqlParser;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

/**
 * 数据库客户端接口
 *
 * @author oyzh
 * @since 2026-09-04
 */
public interface DBClient {

    /**
     * 获取数据库连接管理器
     *
     * @return 结果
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

    // ===== JDBC 通用方法 =====

    /**
     * 是否只读模式
     *
     * @return 结果
     */
    boolean isReadonly();

    /**
     * 查询表空间列表
     *
     * @return 表空间列表
     */
    default List<String> tableSpaces() {
        return List.of();
    }

    /**
     * 查询模式列表
     *
     * @return 模式列表
     */
    default List<? extends DBSchema> selectSchemas() {
        return List.of();
    }

    /**
     * 查询指定库下的模式列表
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectSchemas()}；库与模式分层的数据库
     * （如 PostgreSQL）需要覆盖该方法。
     *
     * @param database 库名称，为空时使用当前库
     * @return 模式列表
     */
    default List<? extends DBSchema> selectSchemas(String database) {
        return this.selectSchemas();
    }

    /**
     * 查询模式列表
     *
     * @return 模式列表
     */
    default List<? extends DBDatabase> selectDatabases() {
        return List.of();
    }

    /**
     * 查询视图列表
     *
     * @param scope 库名称或者模式名称
     * @return 视图列表
     */
    default List<? extends DBView> selectViews(String scope) {
        return List.of();
    }

    /**
     * 查询视图列表（简单模式）
     *
     * @param scope 库名称或者模式名称
     * @return 视图列表
     */
    default List<? extends DBView> selectViewsSimple(String scope) {
        return List.of();
    }

    /**
     * 查询作用域下的索引列表
     *
     * @param scope 库名称或者模式名称
     * @return 索引列表
     */
    default List<? extends DBIndex> selectSchemaIndexes(String scope) {
        return List.of();
    }

    /**
     * 查询指定库、指定模式下的索引列表
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectSchemaIndexes(String)}；库与模式分层的数据库
     * （如 PostgreSQL）需要覆盖该方法。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @return 索引列表
     */
    default List<? extends DBIndex> selectSchemaIndexes(String database, String scope) {
        return this.selectSchemaIndexes(scope);
    }

    /**
     * 查询作用域下的触发器列表
     *
     * @param scope 库名称或者模式名称
     * @return 触发器列表
     */
    default List<? extends DBTrigger> selectSchemaTriggers(String scope) {
        return List.of();
    }

    /**
     * 查询指定库、指定模式下的触发器列表
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectSchemaTriggers(String)}。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @return 触发器列表
     */
    default List<? extends DBTrigger> selectSchemaTriggers(String database, String scope) {
        return this.selectSchemaTriggers(scope);
    }

    /**
     * 查询作用域下的自定义类型列表
     *
     * @param scope 库名称或者模式名称
     * @return 类型列表
     */
    default List<? extends DBTypeDefinition> selectSchemaTypes(String scope) {
        return List.of();
    }

    /**
     * 查询指定库、指定模式下的自定义类型列表
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectSchemaTypes(String)}。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @return 类型列表
     */
    default List<? extends DBTypeDefinition> selectSchemaTypes(String database, String scope) {
        return this.selectSchemaTypes(scope);
    }

    /**
     * 查询索引定义
     *
     * @param scope     库名称或者模式名称
     * @param indexName 索引名称
     * @return 索引定义
     */
    default String selectIndexDefinition(String scope, String indexName) {
        return null;
    }

    /**
     * 查询索引定义（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectIndexDefinition(String, String)}。
     *
     * @param database  库名称，可为空
     * @param scope     模式名称
     * @param indexName 索引名称
     * @return 索引定义
     */
    default String selectIndexDefinition(String database, String scope, String indexName) {
        return this.selectIndexDefinition(scope, indexName);
    }

    /**
     * 查询触发器定义
     *
     * @param scope       库名称或者模式名称
     * @param triggerName 触发器名称
     * @return 触发器定义
     */
    default String selectTriggerDefinition(String scope, String triggerName) {
        return null;
    }

    /**
     * 查询触发器定义（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectTriggerDefinition(String, String)}。
     *
     * @param database    库名称，可为空
     * @param scope       模式名称
     * @param triggerName 触发器名称
     * @return 触发器定义
     */
    default String selectTriggerDefinition(String database, String scope, String triggerName) {
        return this.selectTriggerDefinition(scope, triggerName);
    }

    /**
     * 查询类型定义
     *
     * @param scope    库名称或者模式名称
     * @param typeName 类型名称
     * @return 类型定义
     */
    default String selectTypeDefinition(String scope, String typeName) {
        return null;
    }

    /**
     * 查询类型定义（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectTypeDefinition(String, String)}。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @param typeName 类型名称
     * @return 类型定义
     */
    default String selectTypeDefinition(String database, String scope, String typeName) {
        return this.selectTypeDefinition(scope, typeName);
    }

    /**
     * 执行索引相关 SQL
     *
     * @param scope   库名称或者模式名称
     * @param sqlList SQL 列表
     */
    default void executeIndexSql(String scope, List<String> sqlList) {
    }

    /**
     * 执行索引相关 SQL（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #executeIndexSql(String, List)}。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @param sqlList  SQL 列表
     */
    default void executeIndexSql(String database, String scope, List<String> sqlList) {
        this.executeIndexSql(scope, sqlList);
    }

    /**
     * 执行触发器相关 SQL
     *
     * @param scope   库名称或者模式名称
     * @param sqlList SQL 列表
     */
    default void executeTriggerSql(String scope, List<String> sqlList) {
    }

    /**
     * 执行触发器相关 SQL（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #executeTriggerSql(String, List)}。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @param sqlList  SQL 列表
     */
    default void executeTriggerSql(String database, String scope, List<String> sqlList) {
        this.executeTriggerSql(scope, sqlList);
    }

    /**
     * 执行类型相关 SQL
     *
     * @param scope   库名称或者模式名称
     * @param sqlList SQL 列表
     */
    default void executeTypeSql(String scope, List<String> sqlList) {
    }

    /**
     * 执行类型相关 SQL（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #executeTypeSql(String, List)}。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @param sqlList  SQL 列表
     */
    default void executeTypeSql(String database, String scope, List<String> sqlList) {
        this.executeTypeSql(scope, sqlList);
    }

    /**
     * 索引是否存在
     *
     * @param scope     库名称或者模式名称
     * @param indexName 索引名称
     * @return 是否存在
     */
    default boolean existIndex(String scope, String indexName) {
        return false;
    }

    /**
     * 索引是否存在（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #existIndex(String, String)}。
     *
     * @param database  库名称，可为空
     * @param scope     模式名称
     * @param indexName 索引名称
     * @return 是否存在
     */
    default boolean existIndex(String database, String scope, String indexName) {
        return this.existIndex(scope, indexName);
    }

    /**
     * 触发器是否存在
     *
     * @param scope       库名称或者模式名称
     * @param triggerName 触发器名称
     * @return 是否存在
     */
    default boolean existTrigger(String scope, String triggerName) {
        return false;
    }

    /**
     * 触发器是否存在（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #existTrigger(String, String)}。
     *
     * @param database    库名称，可为空
     * @param scope       模式名称
     * @param triggerName 触发器名称
     * @return 是否存在
     */
    default boolean existTrigger(String database, String scope, String triggerName) {
        return this.existTrigger(scope, triggerName);
    }

    /**
     * 类型是否存在
     *
     * @param scope    库名称或者模式名称
     * @param typeName 类型名称
     * @return 是否存在
     */
    default boolean existType(String scope, String typeName) {
        return false;
    }

    /**
     * 类型是否存在（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #existType(String, String)}。
     *
     * @param database 库名称，可为空
     * @param scope    模式名称
     * @param typeName 类型名称
     * @return 是否存在
     */
    default boolean existType(String database, String scope, String typeName) {
        return this.existType(scope, typeName);
    }

    /**
     * 删除触发器
     *
     * @param scope       库名称或者模式名称
     * @param triggerName 触发器名称
     * @param tableName   表名称
     */
    default void dropTrigger(String scope, String triggerName, String tableName) {
    }

    /**
     * 删除触发器（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #dropTrigger(String, String, String)}。
     *
     * @param database    库名称，可为空
     * @param scope       模式名称
     * @param triggerName 触发器名称
     * @param tableName   表名称
     */
    default void dropTrigger(String database, String scope, String triggerName, String tableName) {
        this.dropTrigger(scope, triggerName, tableName);
    }

    /**
     * 删除类型
     *
     * @param scope      库名称或者模式名称
     * @param typeName   类型名称
     * @param objectType 对象类型
     */
    default void dropType(String scope, String typeName, String objectType) {
    }

    /**
     * 删除类型（指定库）
     * <p>
     * 默认忽略库参数，直接复用 {@link #dropType(String, String, String)}。
     *
     * @param database   库名称，可为空
     * @param scope      模式名称
     * @param typeName   类型名称
     * @param objectType 对象类型
     */
    default void dropType(String database, String scope, String typeName, String objectType) {
        this.dropType(scope, typeName, objectType);
    }

    /**
     * 重命名表
     *
     * @param scope   库名称或者模式名称
     * @param oldName 表原名
     * @param newName 表新名
     */
    default void renameTable(String scope, String oldName, String newName) {
    }

    /**
     * 清空表
     *
     * @param scope 库名称或者模式名称
     * @param table 表名称
     */
    default void clearTable(String scope, String table) {
    }

    /**
     * 清空表并重置自增
     *
     * @param scope 库名称或者模式名称
     * @param table 表名称
     */
    default void truncateTable(String scope, String table) {
    }

    /**
     * 删除表
     *
     * @param scope 库名称或者模式名称
     * @param table 表名称
     */
    default void dropTable(String scope, String table) {
    }

    /**
     * 查询支持的字符集列表
     *
     * @return 字符集列表
     */
    default List<String> charsets() {
        return List.of();
    }

    /**
     * 获取数据库方言
     *
     * @return 方言
     */
    DBDialect dialect();

    /**
     * 获取表数量
     *
     * @param dbName 库名称或者模式名称
     * @return 表数量
     */
    int tableSize(String dbName);

    /**
     * 获取视图数量
     *
     * @param dbName 库名称或者模式名称
     * @return 视图数量
     */
    int viewSize(String dbName);

    /**
     * 获取存储过程数量
     *
     * @param dbName 库名称或者模式名称
     * @return 存储过程数量
     */
    int procedureSize(String dbName);

    /**
     * 获取函数数量
     *
     * @param dbName 库名称或者模式名称
     * @return 函数数量
     */
    int functionSize(String dbName);

    /**
     * 获取数据库版本
     *
     * @return 版本
     */
    String selectVersion();

    /**
     * 获取数据库产品信息
     *
     * @return 产品信息
     */
    String selectProduct();

    /**
     * Execute SQL and return raw JDBC result sets.
     *
     * @param name schema/databse name
     * @param sql  SQL statement
     * @return raw result sets
     * @throws Exception execution error
     */
    default DBRawQueryResults executeSqlRaw(String name, String sql) throws Exception {
        DBRawQueryResults results = new DBRawQueryResults();
        Connection connection;
        try {
            this.printSql(sql);
            List<String> sqlList = DBSqlParser.getParser(sql, this.dialect()).parseSql();
            if (StringUtil.isNotBlank(name)) {
                connection = this.getConnManager().connection(name);
            } else {
                connection = this.getConnManager().connection();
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
     * 查询客户端字符集
     *
     * @return 字符集
     */
    default String selectClientCharacter() {
        return "utf-8";
    }

    /**
     * 查询建序列语句
     *
     * @param schema       模式名称
     * @param sequenceName 序列名称
     * @return 建函数语句
     */
    default String showCreateSequence(String schema, String sequenceName) {
        return this.showCreateSequence(null, schema, sequenceName);
    }

    /**
     * 查询建序列语句
     *
     * @param schema       模式名称
     * @param sequenceName 序列名称
     * @param database     库名称
     * @return 建函数语句
     */
    default String showCreateSequence(String database, String schema, String sequenceName) {
        return null;
    }

    /**
     * 查询序列
     *
     * @param schema 模式
     * @return 结果
     */
    default List<? extends DBSequence> selectSequencesSimple(String schema) {
        return this.selectSequencesSimple(null, schema);
    }

    /**
     * 查询序列
     *
     * @param database 数据库
     * @param schema   模式
     * @return 结果
     */
    default List<? extends DBSequence> selectSequencesSimple(String database, String schema) {
        return List.of();
    }

    /**
     * 克隆序列
     *
     * @param schema          模式
     * @param sequenceName    序列名称
     * @param newSequenceName 新序列名称
     */
    default void cloneSequence(String schema, String sequenceName, String newSequenceName) {
        this.cloneSequence(null, schema, sequenceName, newSequenceName);
    }

    /**
     * 克隆序列
     *
     * @param database        数据库
     * @param schema          模式
     * @param sequenceName    序列名称
     * @param newSequenceName 新序列名称
     */
    default void cloneSequence(String database, String schema, String sequenceName, String newSequenceName) {
    }

    /**
     * 查询主键字段名称
     *
     * @param schema    模式名称
     * @param tableName 表名称
     * @return 主键字段名称
     */
    default List<String> selectPrimaryKeys(String schema, String tableName) {
        return this.selectPrimaryKeys(null, schema, tableName);
    }


    /**
     * 查询主键字段名称
     *
     * @param dbName    数据库名称
     * @param tableName 表名称
     * @return 主键字段名称
     */
    default List<String> selectPrimaryKeys(String dbName, String schema, String tableName) {
        return List.of();
    }

    /**
     * 判断表是否存在主键
     *
     * @param schema    模式名称
     * @param tableName 表名称
     * @return 是否存在主键
     */
    default boolean existPrimaryKey(String schema, String tableName) {
        return this.existPrimaryKey(null, schema, tableName);
    }

    /**
     * 判断表是否存在主键
     *
     * @param dbName    数据库名称
     * @param tableName 表名称
     * @return 是否存在主键
     */
    default boolean existPrimaryKey(String dbName, String schema, String tableName) {
        return CollectionUtil.isNotEmpty(this.selectPrimaryKeys(dbName, schema, tableName));
    }

    /**
     * 打印sql
     *
     * @param sql sql
     */
    void printSql(String sql);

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

    /**
     * 批量插入SQL
     *
     * @param dbName  库名称
     * @param sqlList SQL列表
     * @return 插入行数
     */
    int insertBatch(String dbName, List<String> sqlList);

    /**
     * 是否支持指定特性
     *
     * @param feature 特性
     * @return 结果
     */
    boolean isSupportFeature(DBFeature feature);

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
     * 获取自增列
     *
     * @param statement 语句块
     * @return 结果
     * @throws Exception 异常
     */
    Long getGeneratedKeys(Statement statement) throws Exception;

    /**
     * 查询用户自定义类型，并按依赖顺序排列。
     *
     * @param name 名称
     * @return 类型定义列表
     */
    default List<? extends DBTypeDefinition> selectTypes(String name) {
        return List.of();
    }

    /**
     * 执行sql
     *
     * @param schema 模式/库
     * @param sql    sql
     * @return 结果
     */
    DBQueryResults<? extends DBQueryResult> executeSql(String schema, String sql);

    /**
     * 查询简单，简单模式
     *
     * @param schema 模式
     * @return 结果
     */
    default List<? extends DBTable> selectTablesSimple(String schema) {
        return List.of();
    }

    /**
     * 查询表列表（简要信息）
     * <p>
     * 默认忽略库参数，直接复用 {@link #selectTablesSimple(String)}；
     * 库与模式分层的数据库（如 PostgreSQL）可覆写以限定所属库。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @return 表列表
     */
    default List<? extends DBTable> selectTablesSimple(String database, String schema) {
        return this.selectTablesSimple(schema);
    }

    /**
     * 执行sql
     * <p>
     * 默认忽略库参数，直接复用 {@link #executeSql(String, String)}；
     * 一个连接对应一个库的数据库（如 PostgreSQL）可覆写以切换库。
     *
     * @param database 库名称
     * @param schema   模式名称
     * @param sql      sql
     * @return 结果
     */
    default DBQueryResults<? extends DBQueryResult> executeSql(String database, String schema, String sql) {
        return this.executeSql(schema, sql);
    }

    /**
     * 查询指定模式中对象的字段。
     *
     * @param schema     模式名称
     * @param objectName 表或视图名称
     * @return 字段列表
     */
    default List<? extends DBColumn> selectColumns(String schema, String objectName) {
        return this.selectColumns(null, schema, objectName);
    }

    /**
     * 查询指定模式中对象的字段。
     *
     * @param dbName     数据库名称
     * @param schema     模式名称
     * @param objectName 表或视图名称
     * @return 字段列表
     */
    default List<? extends DBColumn> selectColumns(String dbName, String schema, String objectName) {
        return List.of();
    }
}

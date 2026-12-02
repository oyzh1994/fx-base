package cn.oyzh.fx.db;

import cn.oyzh.common.util.StringUtil;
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
     * 查询作用域下的触发器列表
     *
     * @param scope 库名称或者模式名称
     * @return 触发器列表
     */
    default List<? extends DBTrigger> selectSchemaTriggers(String scope) {
        return List.of();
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
     * 执行索引相关 SQL
     *
     * @param scope   库名称或者模式名称
     * @param sqlList SQL 列表
     */
    default void executeIndexSql(String scope, List<String> sqlList) {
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
     * 执行类型相关 SQL
     *
     * @param scope   库名称或者模式名称
     * @param sqlList SQL 列表
     */
    default void executeTypeSql(String scope, List<String> sqlList) {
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
     * 删除触发器
     *
     * @param scope       库名称或者模式名称
     * @param triggerName 触发器名称
     * @param tableName   表名称
     */
    default void dropTrigger(String scope, String triggerName, String tableName) {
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
}

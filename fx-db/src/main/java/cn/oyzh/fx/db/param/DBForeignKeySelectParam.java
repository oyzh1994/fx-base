package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 函数查询参数
 *
 * @author oyzh
 * @since 2026-12-04
 */
public class DBForeignKeySelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 表名称
     */
    private String tableName;

    /**
     * 构造函数查询参数
     *
     * @param schema ('作用域名称（库名称或模式名称）', '函数名称')
     * @param dbName 数据库名称
     */
    public DBForeignKeySelectParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 构造函数查询参数
     *
     * @param schema ('作用域名称（库名称或模式名称）', '函数名称')
     * @param dbName 数据库名称
     * @param tableName 表名称
     */
    public DBForeignKeySelectParam(String dbName, String schema, String tableName) {
        super(dbName, schema);
        this.tableName = tableName;
    }

    /**
     * 获取是否查询完整信息
     *
     * @return 是否查询完整信息
     */
    public boolean isFull() {
        return this.full;
    }

    /**
     * 设置是否查询完整信息
     *
     * @param full 是否查询完整信息
     */
    public void setFull(boolean full) {
        this.full = full;
    }

    /**
     * 获取表名称
     *
     * @return 获取到的表名称
     */
    public String getTableName() {
        return tableName;
    }

    /**
     * 设置表名称
     *
     * @param tableName 表名称
     */
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }
}

package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 表查询参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBTableSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 表名称
     */
    private String tableName;

    /**
     * 构造DBTableSelectParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBTableSelectParam(String dbName, String schema) {
        super(dbName, schema);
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
     * @return 表名称
     */
    public String getTableName() {
        return this.tableName;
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

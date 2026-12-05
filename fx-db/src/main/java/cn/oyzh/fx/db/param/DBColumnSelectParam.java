package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 字段查询参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBColumnSelectParam extends DBScopeBase {

    /**
     * 表或视图名称
     */
    private String tableName;

    /**
     * 构造字段查询参数
     *
     * @param dbName ('库名称', '模式名称', '表或视图名称')
     * @param schema 参数
     * @param tableName 表名称
     */
    public DBColumnSelectParam(String dbName, String schema, String tableName) {
        super(dbName,schema);
        this.tableName = tableName;
    }

    /**
     * 获取表或视图名称
     *
     * @return 表或视图名称
     */
    public String getTableName() {
        return this.tableName;
    }

    /**
     * 设置表或视图名称
     *
     * @param tableName 表或视图名称
     */
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }
}

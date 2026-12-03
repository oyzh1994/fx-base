package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 函数查询参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBCheckSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 检查名称
     */
    private String checkName;

    /**
     * 表名称
     */
    private String tableName;

    /**
     * 构造函数查询参数
     *
     * @param schema ('作用域名称（库名称或模式名称）', '函数名称')
     */
    public DBCheckSelectParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 构造函数查询参数
     *
     * @param schema ('作用域名称（库名称或模式名称）', '函数名称')
     */
    public DBCheckSelectParam(String dbName, String schema, String tableName) {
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

    public String getCheckName() {
        return checkName;
    }

    public void setCheckName(String checkName) {
        this.checkName = checkName;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }
}

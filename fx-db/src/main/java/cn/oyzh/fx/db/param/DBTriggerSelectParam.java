package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 触发器查询参数
 * <p>各数据库统一使用此参数查询触发器列表，库名称与模式名称同时保留，由各数据库按需取用。
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBTriggerSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 表名称
     */
    private String tableName;

    /**
     * 触发器名称，为空表示查询全部
     */
    private String triggerName;

    /**
     * 构造触发器查询参数
     *
     * @param triggerName 触发器名称，为空表示查询全部
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBTriggerSelectParam(String dbName, String schema, String triggerName) {
        super(dbName, schema);
        this.triggerName = triggerName;
    }

    /**
     * 构造「查询完整信息、限定表名」的触发器查询参数
     *
     * @param dbName    库名称
     * @param schema    模式名称
     * @param tableName 表名称，为空表示查询作用域下全部触发器
     * @return 触发器查询参数
     */
    public static DBTriggerSelectParam of(String dbName, String schema, String tableName) {
        DBTriggerSelectParam param = new DBTriggerSelectParam(dbName, schema, null);
        param.setFull(true);
        param.setTableName(tableName);
        return param;
    }


    /**
     * 是否查询完整信息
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

    /**
     * 获取触发器名称
     *
     * @return 触发器名称
     */
    public String getTriggerName() {
        return this.triggerName;
    }

    /**
     * 设置触发器名称
     *
     * @param triggerName 触发器名称
     */
    public void setTriggerName(String triggerName) {
        this.triggerName = triggerName;
    }
}

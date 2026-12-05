package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;
import cn.oyzh.fx.db.record.DBRecordData;
import cn.oyzh.fx.db.record.DBRecordPrimaryKey;

/**
 * 记录更新参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBRecordUpdateParam<K extends DBRecordPrimaryKey<?>> extends DBScopeBase {

    /**
     * 表名称
     */
    private String tableName;

    /**
     * 记录数据
     */
    private DBRecordData record;

    /**
     * 更新的记录数据
     */
    private DBRecordData updateRecord;

    /**
     * 记录主键
     */
    private K primaryKey;

    /**
     * 构造DBRecordUpdateParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBRecordUpdateParam(String dbName, String schema) {
        super(dbName, schema);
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
     * 获取记录数据
     *
     * @return 记录数据
     */
    public DBRecordData getRecord() {
        return this.record;
    }

    /**
     * 设置记录数据
     *
     * @param record 记录数据
     */
    public void setRecord(DBRecordData record) {
        this.record = record;
    }

    /**
     * 获取更新的记录数据
     *
     * @return 更新的记录数据
     */
    public DBRecordData getUpdateRecord() {
        return this.updateRecord;
    }

    /**
     * 设置更新的记录数据
     *
     * @param updateRecord 更新的记录数据
     */
    public void setUpdateRecord(DBRecordData updateRecord) {
        this.updateRecord = updateRecord;
    }

    /**
     * 获取记录主键
     *
     * @return 记录主键
     */
    public K getPrimaryKey() {
        return this.primaryKey;
    }

    /**
     * 获取记录主键
     *
     * @param <T> 泛型类型
     * @return 记录主键
     */
    public <T extends DBRecordPrimaryKey<?>>T primaryKey() {
        return (T) this.primaryKey;
    }

    /**
     * 设置记录主键
     *
     * @param primaryKey 记录主键
     */
    public void setPrimaryKey(K primaryKey) {
        this.primaryKey = primaryKey;
    }
}

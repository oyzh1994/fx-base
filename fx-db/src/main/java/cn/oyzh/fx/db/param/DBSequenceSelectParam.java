package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 序列查询参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBSequenceSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 序列名称
     */
    private String sequenceName;

    /**
     * 构造DBSequenceSelectParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     * @param sequenceName sequence名称
     */
    public DBSequenceSelectParam(String dbName, String schema, String sequenceName) {
        super(dbName, schema);
        this.sequenceName = sequenceName;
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
     * 获取序列名称
     *
     * @return 序列名称
     */
    public String getSequenceName() {
        return this.sequenceName;
    }

    /**
     * 设置序列名称
     *
     * @param sequenceName 序列名称
     */
    public void setSequenceName(String sequenceName) {
        this.sequenceName = sequenceName;
    }
}

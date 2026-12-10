package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 过程查询参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBProcedureSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 过程名称
     */
    private String procedureName;

    /**
     * 具体名称（DB2 SPECIFICNAME，用于同名重载精确定位）
     */
    private String specificName;

    /**
     * 构造过程查询参数
     *
     * @param dbName 数据库名称
     * @param schema 参数
     * @param procedureName procedure名称
     */
    public DBProcedureSelectParam(String dbName, String schema, String procedureName) {
        super(dbName, schema);
        this.procedureName = procedureName;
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
     * 获取过程名称
     *
     * @return 过程名称
     */
    public String getProcedureName() {
        return this.procedureName;
    }

    /**
     * 设置过程名称
     *
     * @param procedureName 过程名称
     */
    public void setProcedureName(String procedureName) {
        this.procedureName = procedureName;
    }

    /**
     * 获取具体名称。
     *
     * @return 具体名称
     */
    public String getSpecificName() {
        return this.specificName;
    }

    /**
     * 设置具体名称。
     *
     * @param specificName 具体名称
     */
    public void setSpecificName(String specificName) {
        this.specificName = specificName;
    }
}

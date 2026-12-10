package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 函数查询参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBFunctionSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 函数名称
     */
    private String functionName;

    /**
     * 具体名称（DB2 SPECIFICNAME，用于同名重载精确定位）
     */
    private String specificName;

    /**
     * 构造函数查询参数
     *
     * @param dbName 数据库名称
     * @param schema 参数
     * @param functionName function名称
     */
    public DBFunctionSelectParam(String dbName, String schema, String functionName) {
        super(dbName, schema);
        this.functionName = functionName;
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
     * 获取函数名称
     *
     * @return 函数名称
     */
    public String getFunctionName() {
        return this.functionName;
    }

    /**
     * 设置函数名称
     *
     * @param functionName 函数名称
     */
    public void setFunctionName(String functionName) {
        this.functionName = functionName;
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

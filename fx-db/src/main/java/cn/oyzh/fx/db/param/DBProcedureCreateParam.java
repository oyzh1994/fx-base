package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.routine.DBProcedure;
import cn.oyzh.fx.db.DBScopeBase;

/**
 * 过程创建参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBProcedureCreateParam<T extends DBProcedure> extends DBScopeBase {

    /**
     * 过程
     */
    private T procedure;

    /**
     * 具体名称，方言创建后回写的重载定位标识
     */
    private String specificName;

    /**
     * 构造DBProcedureCreateParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBProcedureCreateParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 获取过程
     *
     * @return 过程
     */
    public T getProcedure() {
        return this.procedure;
    }

    /**
     * 设置过程
     *
     * @param procedure 过程
     */
    public void setProcedure(T procedure) {
        this.procedure = procedure;
    }

    /**
     * 获取过程名称
     *
     * @return 过程名称
     */
    public String getProcedureName() {
        return this.procedure.getName();
    }

    /**
     * 设置过程名称
     *
     * @param procedureName 过程名称
     */
    public void setProcedureName(String procedureName) {
        this.procedure.setName(procedureName);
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

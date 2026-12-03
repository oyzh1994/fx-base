package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBName;
import cn.oyzh.fx.db.DBProcedure;
import cn.oyzh.fx.db.DBScope;
import cn.oyzh.fx.db.DBScopeBase;

/**
 * 过程创建参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class ShellProcedureCreateParam<T extends DBProcedure> extends DBScopeBase {

    /**
     * 过程
     */
    private T procedure;

    public ShellProcedureCreateParam(String dbName, String schema) {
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
}

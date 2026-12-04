package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBProcedure;

/**
 * 过程修改参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBProcedureAlertParam<T extends DBProcedure> extends DBProcedureCreateParam<T> {

    public DBProcedureAlertParam(String dbName, String schema) {
        super(dbName, schema);
    }
}

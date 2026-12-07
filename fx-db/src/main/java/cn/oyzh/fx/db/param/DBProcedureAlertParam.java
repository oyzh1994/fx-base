package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.routine.DBProcedure;

/**
 * 过程修改参数
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBProcedureAlertParam<T extends DBProcedure> extends DBProcedureCreateParam<T> {

    /**
     * 构造DBProcedureAlertParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBProcedureAlertParam(String dbName, String schema) {
        super(dbName, schema);
    }
}

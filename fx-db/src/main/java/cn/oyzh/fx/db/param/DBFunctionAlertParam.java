package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBFunction;

/**
 * 函数修改参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBFunctionAlertParam<T extends DBFunction> extends DBFunctionCreateParam<T> {

    public DBFunctionAlertParam(String dbName, String schema) {
        super(dbName, schema);
    }
}

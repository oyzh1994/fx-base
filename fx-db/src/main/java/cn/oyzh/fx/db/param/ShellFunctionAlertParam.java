package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBFunction;
import cn.oyzh.fx.db.DBName;

/**
 * 函数修改参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class ShellFunctionAlertParam<T extends DBFunction> extends ShellFunctionCreateParam<T> {

    public ShellFunctionAlertParam(String dbName, String schema) {
        super(dbName, schema);
    }
}

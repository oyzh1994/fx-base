package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.routine.DBFunction;

/**
 * 函数修改参数
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBFunctionAlertParam<T extends DBFunction> extends DBFunctionCreateParam<T> {

    /**
     * 构造DBFunctionAlertParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBFunctionAlertParam(String dbName, String schema) {
        super(dbName, schema);
    }
}

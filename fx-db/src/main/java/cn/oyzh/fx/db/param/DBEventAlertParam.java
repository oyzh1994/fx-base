package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.event.DBEvent;

/**
 * 事件修改参数
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBEventAlertParam<T extends DBEvent> extends DBEventCreateParam<T> {

    /**
     * 构造事件修改参数
     *
     * @param dbName 库名称
     * @param schema 模式名称
     */
    public DBEventAlertParam(String dbName, String schema) {
        super(dbName, schema);
    }
}

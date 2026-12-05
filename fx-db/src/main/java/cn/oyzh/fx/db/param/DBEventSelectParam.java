package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 事件查询参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBEventSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 事件名称
     */
    private String eventName;

    /**
     * 构造事件查询参数
     *
     * @param dbName 数据库名称
     * @param schema 参数
     * @param eventName 事件名称
     */
    public DBEventSelectParam(String dbName, String schema, String eventName) {
        super(dbName, schema);
        this.eventName = eventName;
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
     * 获取事件名称
     *
     * @return 事件名称
     */
    public String getEventName() {
        return this.eventName;
    }

    /**
     * 设置事件名称
     *
     * @param eventName 事件名称
     */
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
}

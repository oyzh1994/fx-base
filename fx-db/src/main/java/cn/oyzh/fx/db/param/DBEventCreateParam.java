package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.event.DBEvent;
import cn.oyzh.fx.db.DBScopeBase;

/**
 * 事件创建参数
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBEventCreateParam<T extends DBEvent> extends DBScopeBase {

    /**
     * 事件
     */
    private T event;

    /**
     * 构造事件创建参数
     *
     * @param dbName 库名称
     * @param schema 模式名称
     */
    public DBEventCreateParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 获取事件
     *
     * @return 事件
     */
    public T getEvent() {
        return this.event;
    }

    /**
     * 获取事件
     *
     * @param <E> 事件类型
     * @return 事件
     */
    public <E extends DBEvent> E event() {
        return (E) this.event;
    }

    /**
     * 设置事件
     *
     * @param event 事件
     */
    public void setEvent(T event) {
        this.event = event;
    }

    /**
     * 获取事件名称
     *
     * @return 事件名称
     */
    public String getEventName() {
        return this.event.getName();
    }

    /**
     * 设置事件名称
     *
     * @param eventName 事件名称
     */
    public void setEventName(String eventName) {
        this.event.setName(eventName);
    }
}

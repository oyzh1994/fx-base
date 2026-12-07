package cn.oyzh.fx.db.trigger;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;

/**
 * 触发器基础实现，提供可写的数据容器。
 *
 * <p>{@link DBTrigger} 是接口，其默认方法依赖 {@link #currentData()} 等可写数据，
 * 契约层需要按名称临时构造触发器对象时使用本类。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBTriggerBase extends DBObject implements DBTrigger {

    private final DBDialect dialect;

    public DBTriggerBase(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }
}

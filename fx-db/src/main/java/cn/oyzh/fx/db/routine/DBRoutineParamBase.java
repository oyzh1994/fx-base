package cn.oyzh.fx.db.routine;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;

/**
 * 函数基础实现，提供可写的数据容器。
 *
 * <p>{@link DBFunction} 是接口，其默认方法依赖 {@link #currentData()} 等可写数据，
 * 契约层需要按名称临时构造函数对象时使用本类。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBRoutineParamBase extends DBObject implements DBRoutineParam {

    private final DBDialect dialect;

    public DBRoutineParamBase(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }
}

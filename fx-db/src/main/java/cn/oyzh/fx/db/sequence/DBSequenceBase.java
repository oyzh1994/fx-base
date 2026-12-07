package cn.oyzh.fx.db.sequence;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;

/**
 * 序列基础实现，提供可写的数据容器。
 *
 * <p>{@link DBSequence} 是接口，其默认方法依赖 {@link #currentData()} 等可写数据，
 * 契约层需要按名称临时构造序列对象时使用本类。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBSequenceBase extends DBObject implements DBSequence {

    private final DBDialect dialect;

    public DBSequenceBase(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }
}

package cn.oyzh.fx.db.table;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;

/**
 * 表基础实现，提供可写的数据容器。
 *
 * <p>{@link DBTable} 是接口，其默认方法依赖 {@link #currentData()} 等可写数据，
 * 契约层需要按名称临时构造表对象时使用本类。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBTableBase extends DBObject implements DBTable {

    private final DBDialect dialect;

    public DBTableBase(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }
}

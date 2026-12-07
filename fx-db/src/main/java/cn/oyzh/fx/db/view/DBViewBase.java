package cn.oyzh.fx.db.view;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.column.DBColumns;
import cn.oyzh.fx.db.object.DBObject;

/**
 * 视图基础实现，提供可写的数据容器。
 *
 * <p>{@link DBView} 是接口，其默认方法依赖 {@link #currentData()} 等可写数据，
 * 契约层需要按名称临时构造视图对象时使用本类。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBViewBase extends DBObject implements DBView {

    @Override
    public DBColumns<?> newColumns() {
        return new DBColumns<>();
    }

    private final DBDialect dialect;

    public DBViewBase(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }
}

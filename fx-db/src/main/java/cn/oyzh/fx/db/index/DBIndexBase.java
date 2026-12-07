package cn.oyzh.fx.db.index;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;

/**
 * 索引基础实现，提供可写的数据容器。
 *
 * <p>{@link DBIndex} 是接口，其默认方法依赖 {@link #currentData()} 等可写数据；
 * 直接以匿名接口方式构造时数据容器不可写，任何设值都会失败。
 * 契约层需要临时构造索引对象（如按名称删除索引）时使用本类。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBIndexBase extends DBObject implements DBIndex {

    private final DBDialect dialect;

    public DBIndexBase(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }
}

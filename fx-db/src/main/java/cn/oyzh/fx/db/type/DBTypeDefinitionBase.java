package cn.oyzh.fx.db.type;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;

/**
 * 用户自定义类型基础实现，提供可写的数据容器。
 *
 * <p>{@link DBTypeDefinition} 是接口，其默认方法依赖 {@link #currentData()} 等可写数据；
 * 直接以匿名接口方式构造时数据容器不可写，任何设值都会失败。
 * 契约层需要临时构造类型对象（如按名称删除类型）时使用本类。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class DBTypeDefinitionBase extends DBObject implements DBTypeDefinition {

    private final DBDialect dialect;

    public DBTypeDefinitionBase(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }
}

package cn.oyzh.fx.db.object;

import cn.oyzh.fx.db.DBDialect;

/**
 * 数据库对象方言公共模型。
 *
 * <p>表、视图、索引、字段、外键、检查、触发器、事件、序列、函数、过程等对象在
 * 生成 SQL、构造方言相关控件、解析方言专有定义时，都需要知道自身所属的数据库方言。
 * 此前只有字段声明了该方法，其余对象族各自在实现类中重复定义，接口层面无法统一获取。</p>
 *
 * <p>此接口把方言作为独立契约抽出来，供各数据库对象接口继承；实现类只需给出
 * 自身方言，调用方即可通过 {@link DBDialectObject} 引用统一取值，无需强转到具体方言类型。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public interface DBDialectObject {

    /**
     * 获取对象所属的数据库方言。
     *
     * @return 数据库方言
     */
    DBDialect getDialect();
}

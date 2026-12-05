package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 在列表条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBInListCondition extends DBCondition {

    /**
     * 构造在列表条件
     */
    public DBInListCondition() {
        super(I18nHelper.inList(), "IN");
    }

    /**
     * 构造DBInListCondition实例
     *
     * @param name 名称
     * @param value 值
     */
    public DBInListCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        return this.getValue() + " " +super.wrapListCondition(condition);
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 结果集合
     */
    public static DBInListCondition of(DBDialect dialect) {
        return new DBInListCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 以指定值结尾条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBEndWithCondition extends DBCondition {

    /**
     * 构造以指定值结尾条件
     */
    public DBEndWithCondition() {
        super(I18nHelper.endWith(), "LIKE");
    }

    public DBEndWithCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        if (condition != null) {
            return this.getValue() + " " + super.wrapValue("%" + condition);
        }
        return null;
    }

    public static DBEndWithCondition of(DBDialect dialect) {
        return new DBEndWithCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

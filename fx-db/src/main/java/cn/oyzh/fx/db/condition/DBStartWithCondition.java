package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 以指定值开头条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBStartWithCondition extends DBCondition {

    /**
     * 构造以指定值开头条件
     */
    public DBStartWithCondition() {
        super(I18nHelper.startWith(), "LIKE");
    }

    public DBStartWithCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        if (condition != null) {
            return this.getValue() + " " + super.wrapValue(condition + "%");
        }
        return null;
    }

    public static DBStartWithCondition of(DBDialect dialect) {
        return new DBStartWithCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 包含条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBContainsCondition extends DBCondition {

    /**
     * 构造包含条件
     */
    public DBContainsCondition() {
        super(I18nHelper.contains(), "LIKE");
    }

    public DBContainsCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        if (condition != null) {
            return this.getValue() + " " + super.wrapValue("%" + condition + "%");
        }
        return null;
    }

    public static DBContainsCondition of(DBDialect dialect) {
        return new DBContainsCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

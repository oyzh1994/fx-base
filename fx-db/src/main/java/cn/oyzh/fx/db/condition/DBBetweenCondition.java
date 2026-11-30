package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 介于条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBBetweenCondition extends DBCondition {

    /**
     * 构造介于条件
     */
    public DBBetweenCondition() {
        super(I18nHelper.between(), "BETWEEN");
    }

    public DBBetweenCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        return this.getValue() + " " + super.wrapBetweenCondition(condition);
    }

    public static DBBetweenCondition of(DBDialect dialect) {
        return new DBBetweenCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

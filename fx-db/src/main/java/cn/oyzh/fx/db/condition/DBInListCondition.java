package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 在列表条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBInListCondition extends DBCondition {

    /**
     * 构造在列表条件
     */
    public DBInListCondition() {
        super(I18nHelper.inList(), "IN");
    }

    public DBInListCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        return this.getValue() + " " +super.wrapListCondition(condition);
    }

    public static DBInListCondition of(DBDialect dialect) {
        return new DBInListCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

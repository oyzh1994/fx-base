package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不等于条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBNotEqCondition extends DBCondition {

    /**
     * 构造不等于条件
     */
    public DBNotEqCondition() {
        super(I18nHelper.notEq(), "!=");
    }

    public static DBNotEqCondition of(DBDialect dialect) {
        return new DBNotEqCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

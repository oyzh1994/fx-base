package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 大于等于条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBGtEqCondition extends DBCondition {

    /**
     * 构造大于等于条件
     */
    public DBGtEqCondition() {
        super(I18nHelper.gtEq(), ">=");
    }

    public static DBGtEqCondition of(DBDialect dialect) {
        return new DBGtEqCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

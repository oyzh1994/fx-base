package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不以指定值结尾条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBNotEndWithCondition extends DBEndWithCondition {

    /**
     * 构造不以指定值结尾条件
     */
    public DBNotEndWithCondition() {
        super(I18nHelper.notEndWith(), "NOT LIKE");
    }

    public static DBNotEndWithCondition of(DBDialect dialect) {
        return new DBNotEndWithCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }

}

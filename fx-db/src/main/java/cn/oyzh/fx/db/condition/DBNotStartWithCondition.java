package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不以指定值开头条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBNotStartWithCondition extends DBStartWithCondition {

    /**
     * 构造不以指定值开头条件
     */
    public DBNotStartWithCondition() {
        super(I18nHelper.notStartWith(), "NOT LIKE");
    }

    public static DBNotStartWithCondition of(DBDialect dialect) {
        return new DBNotStartWithCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

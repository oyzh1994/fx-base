package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不在列表条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBNotInListCondition extends DBInListCondition {

    /**
     * 构造不在列表条件
     */
    public DBNotInListCondition() {
        super(I18nHelper.notInList(), "NOT IN");
    }

    public static DBNotInListCondition of(DBDialect dialect) {
        return new DBNotInListCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 非空条件
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBNotNullCondition extends DBCondition {

    /**
     * 构造非空条件
     */
    public DBNotNullCondition() {
        super(I18nHelper.notIsNull(), "IS NOT NULL", false);
    }

    public static DBNotNullCondition of(DBDialect dialect) {
        return new DBNotNullCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

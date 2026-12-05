package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不在列表条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBNotInListCondition extends DBInListCondition {

    /**
     * 构造不在列表条件
     */
    public DBNotInListCondition() {
        super(I18nHelper.notInList(), "NOT IN");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 结果集合
     */
    public static DBNotInListCondition of(DBDialect dialect) {
        return new DBNotInListCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

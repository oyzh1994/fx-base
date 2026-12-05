package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不包含条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBNotContainsCondition extends DBContainsCondition {

    /**
     * 构造不包含条件
     */
    public DBNotContainsCondition() {
        super(I18nHelper.notContains(), "NOT LIKE");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBNotContainsCondition of(DBDialect dialect) {
        return new DBNotContainsCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

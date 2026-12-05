package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 等于条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBEqCondition extends DBCondition {

    /**
     * 构造等于条件
     */
    public DBEqCondition() {
        super(I18nHelper.eq(), "=");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBEqCondition of(DBDialect dialect) {
        return new DBEqCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

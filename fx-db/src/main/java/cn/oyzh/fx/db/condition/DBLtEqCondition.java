package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 小于等于条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBLtEqCondition extends DBCondition {

    /**
     * 构造小于等于条件
     */
    public DBLtEqCondition() {
        super(I18nHelper.ltEq(), "<=");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBLtEqCondition of(DBDialect dialect) {
        return new DBLtEqCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

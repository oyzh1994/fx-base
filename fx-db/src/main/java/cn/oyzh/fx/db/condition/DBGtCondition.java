package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 大于条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBGtCondition extends DBCondition {

    /**
     * 构造大于条件
     */
    public DBGtCondition() {
        super(I18nHelper.gt(), ">");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBGtCondition of(DBDialect dialect) {
        return new DBGtCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

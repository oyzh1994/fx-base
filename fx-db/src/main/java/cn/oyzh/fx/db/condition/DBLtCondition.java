package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 小于条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBLtCondition extends DBCondition {

    /**
     * 构造小于条件
     */
    public DBLtCondition() {
        super(I18nHelper.lt(), "<");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBLtCondition of(DBDialect dialect) {
        return new DBLtCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

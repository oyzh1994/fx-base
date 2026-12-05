package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 为空条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBNullCondition extends DBCondition {

    /**
     * 构造为空条件
     */
    public DBNullCondition() {
        super(I18nHelper.isNull(), "IS NULL", false);
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBNullCondition of(DBDialect dialect) {
        return new DBNullCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不介于区间条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBNotBetweenCondition extends DBBetweenCondition {

    /**
     * 构造不介于区间条件
     */
    public DBNotBetweenCondition() {
        super(I18nHelper.notBetween(), "NOT BETWEEN");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBNotBetweenCondition of(DBDialect dialect) {
        return new DBNotBetweenCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }

}

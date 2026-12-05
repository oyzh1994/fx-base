package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不为空条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBNotEmptyCondition extends DBEmptyCondition {

    /**
     * 构造不为空条件
     */
    public DBNotEmptyCondition() {
        super(I18nHelper.notIsEmpty(), "!=''");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBNotEmptyCondition of(DBDialect dialect) {
        return new DBNotEmptyCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

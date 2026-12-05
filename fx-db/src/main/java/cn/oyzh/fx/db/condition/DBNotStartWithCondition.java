package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 不以指定值开头条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBNotStartWithCondition extends DBStartWithCondition {

    /**
     * 构造不以指定值开头条件
     */
    public DBNotStartWithCondition() {
        super(I18nHelper.notStartWith(), "NOT LIKE");
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBNotStartWithCondition of(DBDialect dialect) {
        return new DBNotStartWithCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

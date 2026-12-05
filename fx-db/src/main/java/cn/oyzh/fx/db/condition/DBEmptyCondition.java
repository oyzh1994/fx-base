package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 为空条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBEmptyCondition extends DBCondition {

    /**
     * 构造为空条件
     */
    public DBEmptyCondition() {
        this(I18nHelper.isEmpty(), "=''");
    }

    /**
     * 构造为空条件
     *
     * @param name  条件名称
     * @param value 条件值
     */
    public DBEmptyCondition(String name, String value) {
        super(name, value, false);
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBEmptyCondition of(DBDialect dialect) {
        return new DBEmptyCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

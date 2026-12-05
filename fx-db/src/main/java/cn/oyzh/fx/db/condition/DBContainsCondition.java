package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 包含条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBContainsCondition extends DBCondition {

    /**
     * 构造包含条件
     */
    public DBContainsCondition() {
        super(I18nHelper.contains(), "LIKE");
    }

    /**
     * 构造DBContainsCondition实例
     *
     * @param name 名称
     * @param value 值
     */
    public DBContainsCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        if (condition != null) {
            return this.getValue() + " " + super.wrapValue("%" + condition + "%");
        }
        return null;
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBContainsCondition of(DBDialect dialect) {
        return new DBContainsCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

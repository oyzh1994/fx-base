package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 以指定值结尾条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBEndWithCondition extends DBCondition {

    /**
     * 构造以指定值结尾条件
     */
    public DBEndWithCondition() {
        super(I18nHelper.endWith(), "LIKE");
    }

    /**
     * 构造DBEndWithCondition实例
     *
     * @param name 名称
     * @param value 值
     */
    public DBEndWithCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        if (condition != null) {
            return this.getValue() + " " + super.wrapValue("%" + condition);
        }
        return null;
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBEndWithCondition of(DBDialect dialect) {
        return new DBEndWithCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

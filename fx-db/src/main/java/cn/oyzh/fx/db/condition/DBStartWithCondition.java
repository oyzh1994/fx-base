package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 以指定值开头条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBStartWithCondition extends DBCondition {

    /**
     * 构造以指定值开头条件
     */
    public DBStartWithCondition() {
        super(I18nHelper.startWith(), "LIKE");
    }

    /**
     * 构造DBStartWithCondition实例
     *
     * @param name 名称
     * @param value 值
     */
    public DBStartWithCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        if (condition != null) {
            return this.getValue() + " " + super.wrapValue(condition + "%");
        }
        return null;
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBStartWithCondition of(DBDialect dialect) {
        return new DBStartWithCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

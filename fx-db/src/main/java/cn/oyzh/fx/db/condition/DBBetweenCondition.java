package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.i18n.I18nHelper;

/**
 * 介于条件
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBBetweenCondition extends DBCondition {

    /**
     * 构造介于条件
     */
    public DBBetweenCondition() {
        super(I18nHelper.between(), "BETWEEN");
    }

    /**
     * 构造DBBetweenCondition实例
     *
     * @param name 名称
     * @param value 值
     */
    public DBBetweenCondition(String name, String value) {
        super(name, value);
    }

    @Override
    public String wrapCondition(Object condition) {
        return this.getValue() + " " + super.wrapBetweenCondition(condition);
    }

    /**
     * 获取
     *
     * @param dialect 参数
     * @return 处理结果
     */
    public static DBBetweenCondition of(DBDialect dialect) {
        return new DBBetweenCondition() {
            @Override
            public DBDialect getDialect() {
                return dialect;
            }
        };
    }
}

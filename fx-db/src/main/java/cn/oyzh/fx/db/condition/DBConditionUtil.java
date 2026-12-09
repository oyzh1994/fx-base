package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;

/**
 * 条件工具类
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DBConditionUtil {
    /**
     * 私有构造，禁止实例化
     */
    private DBConditionUtil() {
    }

    /**
     * 初始化
     */
    public static void init(DBDialect dialect) {
        DBConditionManager.putCondition(dialect, DBContainsCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotContainsCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBEqCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBGtCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBLtCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotEqCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNullCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotNullCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBEmptyCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotEmptyCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBLtEqCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBGtEqCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBInListCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotInListCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBBetweenCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotBetweenCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBStartWithCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotStartWithCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBEndWithCondition.of(dialect));
        DBConditionManager.putCondition(dialect, DBNotEndWithCondition.of(dialect));
    }

    /**
     * 是否in条件
     *
     * @param condition 条件
     * @return 结果
     */
    public static boolean isInCondition(DBCondition condition) {
        return condition instanceof DBInListCondition;
    }

    /**
     * 是否介于条件
     *
     * @param condition 条件
     * @return 结果
     */
    public static boolean isBetweenCondition(DBCondition condition) {
        return condition instanceof DBBetweenCondition;
    }
}

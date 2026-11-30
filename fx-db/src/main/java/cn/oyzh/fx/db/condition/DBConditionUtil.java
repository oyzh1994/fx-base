package cn.oyzh.fx.db.condition;

/**
 * 条件工具类
 *
 * @author oyzh
 * @since 2026-09-02
 */
public class DBConditionUtil {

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

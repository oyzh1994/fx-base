package cn.oyzh.fx.db.condition;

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

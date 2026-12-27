package cn.oyzh.fx.db.condition;

import cn.oyzh.fx.db.DBDialect;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * 通用数据库条件测试。
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DBConditionTest {

    /**
     * 执行createsDialectBoundConditions处理
     */
    @Test
    public void createsDialectBoundConditions() {
        for (DBDialect dialect : List.of(DBDialect.DB2, DBDialect.H2)) {
            List<DBCondition> conditions = List.of(
                    DBEqCondition.of(dialect),
                    DBNotEqCondition.of(dialect),
                    DBGtCondition.of(dialect),
                    DBGtEqCondition.of(dialect),
                    DBLtCondition.of(dialect),
                    DBLtEqCondition.of(dialect),
                    DBContainsCondition.of(dialect),
                    DBNotContainsCondition.of(dialect),
                    DBStartWithCondition.of(dialect),
                    DBNotStartWithCondition.of(dialect),
                    DBEndWithCondition.of(dialect),
                    DBNotEndWithCondition.of(dialect),
                    DBBetweenCondition.of(dialect),
                    DBNotBetweenCondition.of(dialect),
                    DBInListCondition.of(dialect),
                    DBNotInListCondition.of(dialect),
                    DBNullCondition.of(dialect),
                    DBNotNullCondition.of(dialect),
                    DBEmptyCondition.of(dialect),
                    DBNotEmptyCondition.of(dialect));
            for (DBCondition condition : conditions) {
                assertEquals(condition.getClass().getSimpleName(), dialect, condition.getDialect());
            }
        }
    }

    /**
     * 执行preservesOperatorBehavior处理
     */
    @Test
    public void preservesOperatorBehavior() {
        DBDialect dialect = DBDialect.DB2;

        assertEquals("= 'alpha'", DBEqCondition.of(dialect).wrapCondition("alpha"));
        assertEquals("!= 'alpha'", DBNotEqCondition.of(dialect).wrapCondition("alpha"));
        assertEquals("> 10", DBGtCondition.of(dialect).wrapCondition(10));
        assertEquals(">= 10", DBGtEqCondition.of(dialect).wrapCondition(10));
        assertEquals("< 10", DBLtCondition.of(dialect).wrapCondition(10));
        assertEquals("<= 10", DBLtEqCondition.of(dialect).wrapCondition(10));

        assertEquals("LIKE '%alpha%'", DBContainsCondition.of(dialect).wrapCondition("alpha"));
        assertEquals("NOT LIKE '%alpha%'", DBNotContainsCondition.of(dialect).wrapCondition("alpha"));
        assertEquals("LIKE 'alpha%'", DBStartWithCondition.of(dialect).wrapCondition("alpha"));
        assertEquals("NOT LIKE 'alpha%'", DBNotStartWithCondition.of(dialect).wrapCondition("alpha"));
        assertEquals("LIKE '%alpha'", DBEndWithCondition.of(dialect).wrapCondition("alpha"));
        assertEquals("NOT LIKE '%alpha'", DBNotEndWithCondition.of(dialect).wrapCondition("alpha"));

        assertEquals("BETWEEN 1 AND 9", DBBetweenCondition.of(dialect).wrapCondition(new Object[]{1, 9}));
        assertEquals("NOT BETWEEN 1 AND 9", DBNotBetweenCondition.of(dialect).wrapCondition(new Object[]{1, 9}));
        assertEquals("IN ('a', 'b')", DBInListCondition.of(dialect).wrapCondition("a,b"));
        assertEquals("NOT IN ('a', 'b')", DBNotInListCondition.of(dialect).wrapCondition("a,b"));

        assertEquals("IS NULL", DBNullCondition.of(dialect).wrapCondition());
        assertEquals("IS NOT NULL", DBNotNullCondition.of(dialect).wrapCondition());
        assertEquals("=''", DBEmptyCondition.of(dialect).wrapCondition());
        assertEquals("!=''", DBNotEmptyCondition.of(dialect).wrapCondition());
    }
}

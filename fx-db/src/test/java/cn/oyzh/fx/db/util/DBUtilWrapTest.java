package cn.oyzh.fx.db.util;

import cn.oyzh.fx.db.DBDialect;
import org.junit.Assert;
import org.junit.Test;

/**
 * 标识符包装测试。
 * <p>
 * 作用域缺失时不能把 Java 的 null 拼成 SQL 里的 null 标识符，
 * 否则会生成 DROP INDEX ... ON null.表名 这类必然语法错误的语句。
 *
 * @author oyzh
 * @since 2026-12-09
 */
public class DBUtilWrapTest {

    /**
     * 缺失的作用域应当跳过多级拼接
     */
    @Test
    public void wrapSkipsMissingScope() {
        Assert.assertEquals("`db`.`t1`", DBUtil.wrap("db", null, "t1", DBDialect.MYSQL));
        Assert.assertEquals("`t1`", DBUtil.wrap(null, null, "t1", DBDialect.MYSQL));
        Assert.assertEquals("`db`.`t1`", DBUtil.wrap(null, "db", "t1", DBDialect.MYSQL));
        Assert.assertEquals("\"scott\".\"idx\"", DBUtil.wrap(null, "scott", "idx", DBDialect.POSTGRESQL));
        Assert.assertEquals("\"idx\"", DBUtil.wrap(null, null, "idx", DBDialect.POSTGRESQL));
        Assert.assertNull(DBUtil.wrap(null, null, DBDialect.MYSQL));
    }

    /**
     * 完整作用域保持原有多级拼接
     */
    @Test
    public void wrapKeepsFullScope() {
        Assert.assertEquals("`db`.`s`.`t1`", DBUtil.wrap("db", "s", "t1", DBDialect.MYSQL));
        Assert.assertEquals("[db].[dbo].[t1]", DBUtil.wrap("db", "dbo", "t1", DBDialect.SQLSERVER));
        Assert.assertNull(DBUtil.wrap(null, DBDialect.MYSQL));
    }
}

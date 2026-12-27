package cn.oyzh.fx.db.test;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.sql.DBBaseSqlParser;
import cn.oyzh.fx.db.sql.DBSqlParser;
import cn.oyzh.fx.db.util.DBDataUtil;
import cn.oyzh.fx.db.util.DBUtil;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * H2 通用方言测试。
 *
 * @since 2026-11-03
 *
 * @author oyzh
 */
public class H2DialectTest {

    /**
     * 测试DialectSQL
     */
    @Test
    public void testDialectAndSql() {
        assertTrue(DBDialect.valueList().contains(DBDialect.H2));
        assertEquals("\"order\"", DBUtil.wrap("order", DBDialect.H2));
        assertEquals("\"a\"\"b\"", DBUtil.wrap("a\"b", DBDialect.H2));
        assertEquals("a''b", DBDataUtil.escapeQuotes("a'b", DBDialect.H2));
        assertEquals("'a''b'", DBUtil.wrapData("a'b", DBDialect.H2));

        List<String> sqlList = DBSqlParser.parseSql("SELECT 1; SELECT 2", DBDialect.H2);
        assertEquals(2, sqlList.size());
        assertEquals(3, DBSqlParser.parseSql("BEGIN; INSERT INTO item VALUES('a;b'); COMMIT;", DBDialect.H2).size());
        String multiline = "INSERT INTO item(value) VALUES('first\nsecond');\nSELECT\n  1;";
        List<String> multilineSql = DBSqlParser.parseSql(multiline, DBDialect.H2);
        assertEquals(2, multilineSql.size());
        assertTrue(multilineSql.getFirst().contains("first\nsecond"));
        assertEquals("SELECT   1", multilineSql.get(1));
        assertTrue(new DBBaseSqlParser("SELECT * FROM item", DBDialect.H2).isSelect("SELECT * FROM item"));
    }

}

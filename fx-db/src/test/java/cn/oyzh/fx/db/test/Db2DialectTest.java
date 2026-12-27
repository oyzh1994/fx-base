package cn.oyzh.fx.db.test;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.sql.DBSqlParser;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Db2 通用方言测试。
 *
 * @since 2026-12-15
 *
 * @author oyzh
 */
public class Db2DialectTest {

    /**
     * 测试解析含 CLP TERMINATOR 指令的脚本
     */
    @Test
    public void testParseClpTerminatorScript() {
        String script = """
                -- -------------------------------------------
                -- Db2 初始化脚本
                -- -------------------------------------------
                --#SET TERMINATOR @

                -- 演示模式（已存在时跳过）
                BEGIN
                    DECLARE CONTINUE HANDLER FOR SQLSTATE '42710' BEGIN END;
                    EXECUTE IMMEDIATE 'CREATE SCHEMA DEMO AUTHORIZATION DB2INST1';
                END@

                -- 对象测试表
                CREATE TABLE DEMO.OBJECT_TEST (
                    ID INTEGER NOT NULL,
                    CONSTRAINT PK_OBJECT_TEST PRIMARY KEY (ID)
                )@

                INSERT INTO DEMO.OBJECT_TEST (ID) VALUES (1)@
                --#SET TERMINATOR ;
                SELECT * FROM DEMO.OBJECT_TEST;
                """;
        List<String> sqlList = DBSqlParser.parseSql(script, DBDialect.DB2);
        assertEquals(4, sqlList.size());
        assertTrue(sqlList.get(0).startsWith("BEGIN"));
        assertTrue(sqlList.get(0).contains("EXECUTE IMMEDIATE"));
        assertTrue(sqlList.get(1).startsWith("CREATE TABLE DEMO.OBJECT_TEST"));
        assertTrue(sqlList.get(2).startsWith("INSERT INTO DEMO.OBJECT_TEST"));
        assertTrue(sqlList.get(3).startsWith("SELECT * FROM DEMO.OBJECT_TEST"));
        // --#SET TERMINATOR 指令是行注释，不能因先去注释而被抹掉导致复合语句串到后续 CREATE TABLE
        for (String sql : sqlList) {
            assertFalse(sql.contains("END@"));
            assertFalse(sql.contains("--"));
            assertFalse(sql.isBlank());
        }
    }

    /**
     * 测试解析单条语句
     */
    @Test
    public void testParseSingleSql() {
        assertEquals("SELECT 1 FROM SYSIBM.SYSDUMMY1",
                DBSqlParser.parseSingleSql("-- 查询\nSELECT 1 FROM SYSIBM.SYSDUMMY1", DBDialect.DB2));
        assertNull(DBSqlParser.parseSingleSql("SELECT 1 FROM SYSIBM.SYSDUMMY1; SELECT 2 FROM SYSIBM.SYSDUMMY1", DBDialect.DB2));
    }
}

package cn.oyzh.fx.db.test;

import cn.oyzh.fx.db.DBScopeLevel;
import cn.oyzh.fx.db.util.DBTerminalUtil;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * 终端 use 命令作用域解析测试
 * <p>
 * 库与模式是两个维度，{@code use <name>} 必须只落到命中的那个维度。曾经把同一个名称同时
 * 写进库名与模式名，模式级方言（SQL Server）随后会拿模式名去打开同名数据库，报
 * «Cannot open database»。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class DBTerminalUtilTest {

    /**
     * 命中库列表解析为库维度
     */
    @Test
    public void databaseNameResolvesToDatabase() {
        List<String> databases = List.of("EASYSHELL_SQLSERVER", "master");
        List<String> schemas = List.of("dbo", "EASYSHELL_DST");
        assertEquals(DBScopeLevel.DATABASE,
                DBTerminalUtil.resolveScope("EASYSHELL_SQLSERVER", databases, schemas, DBScopeLevel.SCHEMA));
    }

    /**
     * 命中模式列表解析为模式维度（不能落到库维度）
     */
    @Test
    public void schemaNameResolvesToSchema() {
        List<String> databases = List.of("EASYSHELL_SQLSERVER", "master");
        List<String> schemas = List.of("dbo", "EASYSHELL_DST");
        assertEquals(DBScopeLevel.SCHEMA,
                DBTerminalUtil.resolveScope("EASYSHELL_DST", databases, schemas, DBScopeLevel.DATABASE));
    }

    /**
     * 两个列表都命中时库优先（库可切换，模式是库内维度）
     */
    @Test
    public void databaseWinsWhenBothMatch() {
        assertEquals(DBScopeLevel.DATABASE,
                DBTerminalUtil.resolveScope("SALES", List.of("SALES"), List.of("SALES"), DBScopeLevel.SCHEMA));
    }

    /**
     * 名称不在任何列表时视为无效，不得写入任何维度
     */
    @Test
    public void unknownNameIsInvalid() {
        assertNull(DBTerminalUtil.resolveScope("nope", List.of("db1"), List.of("s1"), DBScopeLevel.SCHEMA));
        assertNull(DBTerminalUtil.resolveScope(null, List.of("db1"), List.of("s1"), DBScopeLevel.SCHEMA));
        assertNull(DBTerminalUtil.resolveScope("  ", List.of("db1"), List.of("s1"), DBScopeLevel.SCHEMA));
    }

    /**
     * 名称匹配不区分大小写
     */
    @Test
    public void nameMatchIgnoresCase() {
        List<String> databases = List.of("EASYSHELL_SQLSERVER");
        List<String> schemas = List.of("dbo", "EASYSHELL_DST");
        assertEquals(DBScopeLevel.SCHEMA,
                DBTerminalUtil.resolveScope("easyshell_dst", databases, schemas, DBScopeLevel.DATABASE));
        assertEquals(DBScopeLevel.DATABASE,
                DBTerminalUtil.resolveScope("easyshell_sqlserver", databases, schemas, DBScopeLevel.SCHEMA));
        assertEquals(DBScopeLevel.SCHEMA,
                DBTerminalUtil.resolveScope("DBO", databases, schemas, DBScopeLevel.DATABASE));
    }

    /**
     * 元数据取不到时退回方言声明的单参层级
     */
    @Test
    public void emptyMetadataFallsBackToDialectLevel() {
        List<String> empty = new ArrayList<>();
        assertEquals(DBScopeLevel.SCHEMA,
                DBTerminalUtil.resolveScope("ANY", empty, empty, DBScopeLevel.SCHEMA));
        assertEquals(DBScopeLevel.DATABASE,
                DBTerminalUtil.resolveScope("ANY", empty, empty, DBScopeLevel.DATABASE));
        assertNull(DBTerminalUtil.resolveScope("ANY", empty, empty, null));
    }

    /**
     * 只有一侧有元数据时不猜测：未命中的名称一律无效
     */
    @Test
    public void partialMetadataDoesNotGuess() {
        List<String> databases = new ArrayList<>();
        List<String> schemas = List.of("dbo");
        assertNull(DBTerminalUtil.resolveScope("OTHER", databases, schemas, DBScopeLevel.DATABASE));
    }
}

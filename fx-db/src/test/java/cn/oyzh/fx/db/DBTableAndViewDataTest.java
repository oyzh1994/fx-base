package cn.oyzh.fx.db;

import cn.oyzh.fx.db.column.DBColumns;
import cn.oyzh.fx.db.object.DBObject;
import cn.oyzh.fx.db.table.DBTable;
import cn.oyzh.fx.db.view.DBView;
import org.junit.Assert;
import org.junit.Test;

/**
 * 公共表与视图数据测试。
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBTableAndViewDataTest {

    /**
     * 判断是否应当更新当前原始值表Space
     */
    @Test
    public void shouldUpdateCurrentAndOriginalTableSpace() {
        TestTable table = new TestTable();
        table.setTableSpace("userspace");

        Assert.assertEquals("userspace", table.getTableSpace());
        Assert.assertEquals("userspace", table.originalData().get("tableSpace"));
        Assert.assertFalse(table.isTableSpaceChanged());

        table.setTableSpace("newspace");

        Assert.assertEquals("newspace", table.getTableSpace());
        Assert.assertTrue(table.isTableSpaceChanged());
    }

    /**
     * 判断是否应当复制Common视图Properties
     */
    @Test
    public void shouldCopyCommonViewProperties() {
        TestView source = new TestView();
        source.setName("source_view");
        source.setSchema("public");
        source.setDbName("app");
        source.setComment("comment");
        source.setDefinition("SELECT 1");
        source.setCreateDefinition("CREATE VIEW source_view AS SELECT 1");
        source.setUpdatable(true);
        source.setSecurityType("DEFINER");

        TestView target = new TestView();
        target.copyView(source);

        Assert.assertEquals(source.getName(), target.getName());
        Assert.assertEquals(source.getSchema(), target.getSchema());
        Assert.assertEquals(source.getDbName(), target.getDbName());
        Assert.assertEquals(source.getComment(), target.getComment());
        Assert.assertEquals(source.getDefinition(), target.getDefinition());
        Assert.assertEquals(source.getCreateDefinition(), target.getCreateDefinition());
        Assert.assertEquals(source.isUpdatable(), target.isUpdatable());
        Assert.assertEquals(source.getSecurityType(), target.getSecurityType());
    }

    private static final class TestTable extends DBObject implements DBTable {
        @Override
        public DBDialect getDialect() {
            return null;
        }
    }

    private static final class TestView extends DBObject implements DBView {

        @Override
        public DBColumns<?> newColumns() {
            return new DBColumns<>();
        }

        @Override
        public DBDialect getDialect() {
            return null;
        }
    }
}

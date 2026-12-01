package cn.oyzh.fx.db.column;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * 公共列数据与变更状态测试。
 */
public class DBColumnDataTest {

    @Test
    public void shouldKeepCurrentAndOriginalValuesSeparately() {
        TestColumn column = new TestColumn();
        column.setName("age");
        column.setType("INT");
        column.setSize(10);
        column.setNullable(false);

        Assert.assertFalse(column.isChanged());
        Assert.assertEquals("age", column.originalName());
        Assert.assertEquals("INT", column.originalType());
        Assert.assertEquals(Integer.valueOf(10), column.originalSize());
        Assert.assertFalse(column.originalNullable());

        column.setName("user_age");
        column.setType("BIGINT");
        column.setSize(20);
        column.setNullable(true);

        Assert.assertEquals("user_age", column.getName());
        Assert.assertEquals("age", column.originalName());
        Assert.assertEquals("BIGINT", column.getType());
        Assert.assertEquals("INT", column.originalType());
        Assert.assertEquals(Integer.valueOf(20), column.getSize());
        Assert.assertEquals(Integer.valueOf(10), column.originalSize());
        Assert.assertTrue(column.isNullable());
        Assert.assertFalse(column.originalNullable());
        Assert.assertTrue(column.isNameChanged());
        Assert.assertTrue(column.isTypeChanged());
        Assert.assertTrue(column.isSizeChanged());
        Assert.assertTrue(column.isNullableChanged());
        Assert.assertTrue(column.isColumnChanged());
        Assert.assertTrue(column.isChanged());

        column.setName("age");
        column.setType("INT");
        column.setSize(10);
        column.setNullable(false);

        Assert.assertFalse(column.isColumnChanged());
        Assert.assertFalse(column.isChanged());
    }

    @Test
    public void shouldExcludePrimaryKeyFromColumnStructureChanged() {
        TestColumn column = new TestColumn();
        column.setName("id");
        column.setType("INT");
        column.initStatus();

        column.setPrimaryKey(true);

        Assert.assertTrue(column.isPrimaryKey());
        Assert.assertTrue(column.isChanged());
        Assert.assertFalse(column.isColumnChanged());
    }

    @Test
    public void shouldInitializeMissingValuesForLaterChangeDetection() {
        TestColumn column = new TestColumn();
        column.setName("enabled");
        column.setType("BOOLEAN");
        column.initStatus();

        column.setNullable(true);
        column.setDefaultValue(false);

        Assert.assertTrue(column.isNullableChanged());
        Assert.assertTrue(column.isDefaultValueChanged());
    }

    @Test
    public void shouldCopyCurrentValuesAsNewOriginalSnapshot() {
        TestColumn source = new TestColumn();
        source.setName("amount");
        source.setType("DECIMAL");
        source.setSize(18);
        source.setDigits(2);
        source.setDefaultValue("0");
        source.setSize(20);
        source.setComment("updated");

        TestColumn target = new TestColumn();
        target.copyColumn(source);

        Assert.assertEquals(source.getName(), target.getName());
        Assert.assertEquals(source.getType(), target.getType());
        Assert.assertEquals(Integer.valueOf(20), target.getSize());
        Assert.assertEquals(Integer.valueOf(2), target.getDigits());
        Assert.assertEquals("0", target.getDefaultValue());
        Assert.assertEquals("updated", target.originalComment());
        Assert.assertFalse(target.isColumnChanged());
        Assert.assertFalse(target.isChanged());
    }

    @Test
    public void shouldProvideCommonValueListAndPrimaryKeyParsing() {
        TestColumn column = new TestColumn();
        column.setValue("'one', two, 'three'");

        Assert.assertEquals(List.of("one", "two", "three"), column.getValueList());

        column.parseKey("pri");
        Assert.assertTrue(column.isPrimaryKey());
        column.parseKey("other");
        Assert.assertFalse(column.isPrimaryKey());
    }

    private static final class TestColumn extends DBObject implements DBColumn {

        @Override
        public DBDialect getDialect() {
            return DBDialect.H2;
        }
    }
}

package cn.oyzh.fx.db.column;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.StringProperty;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * 公共列数据与变更状态测试。
 *
 * @author oyzh
 * @since 2026-12-01
 */
public class DBColumnDataTest {

    /**
     * 判断是否应当Keep当前原始值值列表Separately
     */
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

    /**
     * 判断是否应当ExcludePrimary键From列StructureChanged
     */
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

    /**
     * 判断是否应当InitializeMissing值列表ForLaterChangeDetection
     */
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

    /**
     * 判断是否应当复制当前值列表AsNew原始值快照
     */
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

    /**
     * 判断是否应当ProvideCommon值列表Primary键Parsing
     */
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

    /**
     * 判断是否应当缓存LiftedPropertiesSynchronize列数据
     */
    @Test
    public void shouldCacheLiftedPropertiesAndSynchronizeColumnData() {
        TestColumn column = new TestColumn();
        column.setName("amount");
        column.setType("INTEGER");
        column.initStatus();

        StringProperty typeProperty = column.typeProperty();
        StringProperty valueProperty = column.valueProperty();
        SimpleBooleanProperty primaryKeyProperty = column.primaryKeyProperty();

        Assert.assertSame(typeProperty, column.typeProperty());
        Assert.assertSame(valueProperty, column.valueProperty());
        Assert.assertSame(primaryKeyProperty, column.primaryKeyProperty());

        typeProperty.set("BIGINT");
        valueProperty.set("'one', two");
        primaryKeyProperty.set(true);

        Assert.assertEquals("BIGINT", column.getType());
        Assert.assertEquals("'one', two", column.getValue());
        Assert.assertTrue(column.isPrimaryKey());
        Assert.assertTrue(column.isTypeChanged());
        Assert.assertTrue(column.isValueChanged());
        Assert.assertTrue(column.isPrimaryKeyChanged());
        Assert.assertTrue(column.currentData().containsKey(DBObjectUtil.PROPERTY_DATA_PREFIX + "type"));

        column.commitCurrentData();
        Assert.assertFalse(column.originalData().containsKey(DBObjectUtil.PROPERTY_DATA_PREFIX + "type"));
        Assert.assertEquals("BIGINT", column.getType());
    }

    private static final class TestColumn extends DBObject implements DBColumn {

        @Override
        public DBDialect getDialect() {
            return DBDialect.H2;
        }
    }
}

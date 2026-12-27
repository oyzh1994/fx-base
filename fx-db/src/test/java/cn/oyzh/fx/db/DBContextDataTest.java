package cn.oyzh.fx.db;

import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObject;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBTableNameObject;
import org.junit.Assert;
import org.junit.Test;

/**
 * 归属上下文数据不参与变更判定。
 *
 * <p>库名、模式名、所属表名由外部环境注入，设计页在加载后补全它们
 * 不能把对象标记成已变更。</p>
 *
 * @author oyzh
 * @since 2026-12-09
 */
public class DBContextDataTest {

    /**
     * 归属信息从空补齐不应标记变更
     */
    @Test
    public void contextDataDoesNotMarkChanged() {
        TestObject object = new TestObject();
        object.setName("fk_test");
        // 模拟从数据库读出：归属信息缺失
        Assert.assertNull(object.getDbName());
        Assert.assertFalse(object.isChanged());

        object.setDbName("demo2");
        object.setSchema("demo2");
        object.setTableName("t3");

        Assert.assertEquals("demo2", object.getDbName());
        Assert.assertEquals("demo2", object.getSchema());
        Assert.assertEquals("t3", object.getTableName());
        Assert.assertFalse(object.isChanged());
        Assert.assertFalse(object.isDbNameChanged());
        Assert.assertFalse(object.isSchemaChanged());
        Assert.assertFalse(object.isTableNameChanged());
    }

    /**
     * 快照里是 null 时补归属信息同样不应标记变更
     */
    @Test
    public void contextDataOverridesNullSnapshot() {
        TestObject object = new TestObject();
        object.setName("fk_test");
        // 模拟复制模型时先写入 null 归属
        object.setDbName(null);
        object.setSchema(null);
        object.setTableName(null);

        object.setDbName("demo2");
        object.setSchema("demo2");
        object.setTableName("t3");

        Assert.assertFalse(object.isChanged());
    }

    /**
     * 归属上下文写入不清除其它字段的真实变更
     */
    @Test
    public void contextDataKeepsOtherChanges() {
        TestObject object = new TestObject();
        object.setName("fk_test");
        object.setDbName(null);

        object.setName("fk_renamed");
        Assert.assertTrue(object.isChanged());

        object.setDbName("demo2");

        Assert.assertTrue(object.isChanged());
        Assert.assertTrue(object.isNameChanged());
        Assert.assertFalse(object.isDbNameChanged());
    }

    /**
     * 测试对象
     */
    private static final class TestObject extends DBObject
            implements DBDatabaseObject, DBSchemaObject, DBTableNameObject, DBNameObject {
    }
}

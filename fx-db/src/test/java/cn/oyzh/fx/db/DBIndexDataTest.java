package cn.oyzh.fx.db;

import cn.oyzh.fx.db.index.DBIndex;
import cn.oyzh.fx.db.index.DBIndexColumn;
import cn.oyzh.fx.db.object.DBObject;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * 公共索引数据与变更状态测试。
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBIndexDataTest {

    /**
     * 判断是否应当Preserve原始值ColumnsMarkLaterChanges
     */
    @Test
    public void shouldPreserveOriginalColumnsAndMarkLaterChanges() {
        TestIndex index = new TestIndex();
        index.setName("idx_name");
        index.setType(DBIndex.TYPE_NORMAL);
        index.setColumns(new ArrayList<>(List.of(new DBIndexColumn("name"))));
        index.initStatus();

        index.setColumns(new ArrayList<>(List.of(new DBIndexColumn("name", 16))));

        Assert.assertEquals(List.of(new DBIndexColumn("name")), index.originalColumns());
        Assert.assertEquals(List.of(new DBIndexColumn("name", 16)), index.getColumns());
        Assert.assertTrue(index.isColumnsChanged());
        Assert.assertTrue(index.isChanged());
    }

    /**
     * 判断是否应当SynchronizeSettersCachedProperties
     */
    @Test
    public void shouldSynchronizeSettersWithCachedProperties() {
        TestIndex index = new TestIndex();
        SimpleBooleanProperty uniqueProperty = index.uniqueProperty();
        SimpleStringProperty typeProperty = index.typeProperty();

        index.setUnique(true);
        index.setType("FULLTEXT");

        Assert.assertTrue(uniqueProperty.get());
        Assert.assertEquals("FULLTEXT", typeProperty.get());

        index.setType(DBIndex.TYPE_UNIQUE);

        Assert.assertTrue(uniqueProperty.get());
        Assert.assertEquals(DBIndex.TYPE_NORMAL, typeProperty.get());
    }

    private static final class TestIndex extends DBObject implements DBIndex {
        @Override
        public DBDialect getDialect() {
            return null;
        }
    }
}

package cn.oyzh.fx.db;

import cn.oyzh.fx.db.object.DBObject;
import cn.oyzh.fx.db.sequence.DBSequence;
import javafx.beans.property.SimpleObjectProperty;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigInteger;

/**
 * 公共序列数据与属性同步测试。
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBSequenceDataTest {

    /**
     * 判断是否应当Synchronize对象PropertiesSetters
     */
    @Test
    public void shouldSynchronizeObjectPropertiesWithSetters() {
        TestSequence sequence = new TestSequence();
        SimpleObjectProperty<BigInteger> minProperty = sequence.minValProperty();
        SimpleObjectProperty<BigInteger> maxProperty = sequence.maxValProperty();
        SimpleObjectProperty<BigInteger> currentProperty = sequence.currentValProperty();
        SimpleObjectProperty<BigInteger> cacheProperty = sequence.cacheSizeProperty();
        SimpleObjectProperty<BigInteger> incrementProperty = sequence.incrementByProperty();

        sequence.setMinVal(BigInteger.ONE);
        sequence.setMaxVal(BigInteger.TEN);
        sequence.setCurrentVal(BigInteger.valueOf(5));
        sequence.setCacheSize(BigInteger.TWO);
        sequence.setIncrementBy(BigInteger.TWO);

        Assert.assertEquals(BigInteger.ONE, minProperty.get());
        Assert.assertEquals(BigInteger.TEN, maxProperty.get());
        Assert.assertEquals(BigInteger.valueOf(5), currentProperty.get());
        Assert.assertEquals(BigInteger.TWO, cacheProperty.get());
        Assert.assertEquals(BigInteger.TWO, incrementProperty.get());
    }

    private static final class TestSequence extends DBObject implements DBSequence {
        @Override
        public DBDialect getDialect() {
            return null;
        }
    }
}

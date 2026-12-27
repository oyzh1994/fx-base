package cn.oyzh.fx.plus.format;

import org.junit.Test;

import java.math.BigInteger;

import static org.junit.Assert.assertEquals;

/**
 * DigitalFormatBigIntegerTest 测试类。
 *
 * @author oyzh
 * @since 2026-11-18
 */
public class DigitalFormatBigIntegerTest {

    private static final String LARGE_INTEGER = "9999999999999999999999999999";

    /**
     * 执行formatsBig整数WithoutDoubleRounding处理
     */
    @Test
    public void formatsBigIntegerWithoutDoubleRounding() {
        assertEquals(LARGE_INTEGER, new DigitalFormat().format(new BigInteger(LARGE_INTEGER)));
    }

    /**
     * 执行formats整数字符串WithoutDoubleRounding处理
     */
    @Test
    public void formatsIntegerStringWithoutDoubleRounding() {
        assertEquals(LARGE_INTEGER, new DigitalFormat().format(LARGE_INTEGER));
    }
}

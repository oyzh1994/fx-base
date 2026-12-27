package cn.oyzh.fx.xserver;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * XAuthorityCookieTest 测试类。
 *
 * @author oyzh
 * @since 2026-10-16
 */
class XAuthorityCookieTest {

    /**
     * 执行generatesStandardCookie处理
     */
    @Test
    void generatesAStandardCookie() {
        byte[] cookie = XAuthorityCookie.generate();
        assertEquals(XAuthorityCookie.LENGTH, cookie.length);

        String hex = XAuthorityCookie.generateHex();
        assertEquals(XAuthorityCookie.LENGTH * 2, hex.length());
        assertTrue(hex.matches("[0-9a-f]+"), hex);
    }

    /**
     * 将converts转换为FromXauthorityHexForm
     */
    @Test
    void convertsToAndFromTheXauthorityHexForm() {
        byte[] cookie = XAuthorityCookie.generate();
        String hex = XAuthorityCookie.toHex(cookie);
        assertArrayEquals(cookie, XAuthorityCookie.parseHex(hex));
        assertArrayEquals(cookie, XAuthorityCookie.parseHex("0X" + hex.toUpperCase(Locale.ROOT)));
    }

    /**
     * 执行refusesMalformedCookie值列表处理
     */
    @Test
    void refusesMalformedCookieValues() {
        assertThrows(IllegalArgumentException.class, () -> XAuthorityCookie.parseHex(""));
        assertThrows(IllegalArgumentException.class, () -> XAuthorityCookie.parseHex("abc"));
        assertThrows(IllegalArgumentException.class, () -> XAuthorityCookie.parseHex("aabb"));
        assertThrows(IllegalArgumentException.class, () -> XAuthorityCookie.parseHex("not-hex"));
    }
}

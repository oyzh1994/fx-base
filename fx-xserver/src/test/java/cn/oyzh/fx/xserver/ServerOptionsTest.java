package cn.oyzh.fx.xserver;

import cn.oyzh.fx.xserver.ServerOptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What {@code --scale} means.
 *
 * <p>It is the one option whose value the host machine has an opinion about: on a Retina panel the
 * screen has twice the pixels for the same hand-span, and {@code auto} is the answer "this display's
 * own scale". Everything else about it is a whole number between 1 and a display that can actually
 * be lined up pixel for pixel.
 *
 * @author oyzh
 * @since 2026-10-16
 */
class ServerOptionsTest {

    /**
     * 解析
     *
     * @param args 参数
     * @return 处理结果
     */
    private static ServerOptions parse(String... args) {
        return ServerOptions.parse(args);
    }

    /**
     * 将scaleDefaults转换为One
     */
    @Test
    void scaleDefaultsToOne() {
        assertEquals(1, parse().scale(), "a display that says nothing is a 1x display");
    }

    /**
     * 执行ExplicitScaleIsTakenAsGiven处理
     */
    @Test
    void anExplicitScaleIsTakenAsGiven() {
        assertEquals(2, parse("--scale", "2").scale());
        assertEquals(1, parse("--scale", "1").scale(), "and 1 is how a user turns scaling off");
    }

    /**
     * 执行autoMeansWhatever主机Says处理
     */
    @Test
    void autoMeansWhateverTheHostSays() {
        // The value the test machine would report, which is 1 on anything without a HiDPI panel -
        // the point is that it is asked for rather than assumed, and that it is a usable number
        // either way rather than a value that has to be resolved later by somebody else.
        assertEquals(ServerOptions.hostScale(), parse("--scale", "auto").scale());
        assertTrue(ServerOptions.hostScale() >= 1);

        ServerOptions scaled = parse("--scale", "auto");
        assertEquals(scaled.width() * scaled.scale(), scaled.pixelWidth(),
                "the screen is the host's scale times the logical size");
    }

    /**
     * 执行ScaleNoDisplayCan行UpIsRefused处理
     */
    @Test
    void aScaleNoDisplayCanLineUpWithIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> parse("--scale", "0"));
        assertThrows(IllegalArgumentException.class, () -> parse("--scale", "5"));
        assertThrows(IllegalArgumentException.class, () -> parse("--scale", "1.5"));
        assertThrows(IllegalArgumentException.class, () -> parse("--scale", "two"));
    }

    /**
     * 执行最大值ScreenIsParsedCapped处理
     */
    @Test
    void maxScreenIsParsedAndCapped() {
        ServerOptions options = parse("--max-screen", "1024x768");
        assertEquals(1024, options.maxScreenWidth());
        assertEquals(768, options.maxScreenHeight());

        // The setup reply describes a screen in sixteen bit fields, so a larger one could not be
        // described to a client at all.
        assertEquals(65535, parse("--max-screen", "100000x100000").maxScreenWidth());
    }

    /**
     * The VNC password has two forms, and they are the same password: a value for a program that
     * starts this server as a library, and a file for a shell (where an argument is visible in
     * {@code ps}). Giving both is refused rather than silently preferring one - "which of these did
     * it use" is a question a configuration should never raise.
     */
    @Test
    void theVncPasswordCanBeAValueOrAFile() throws java.io.IOException {
        assertEquals("secret", parse("--vnc-password", "secret").vncPassword(),
                "the value is the password");
        assertEquals(null, parse().vncPassword(), "and no password means none is asked for");

        java.nio.file.Path file = java.nio.file.Files.createTempFile("options-pass", ".txt");
        file.toFile().deleteOnExit();
        java.nio.file.Files.writeString(file, "from-a-file\n");
        assertEquals("from-a-file", parse("--vnc-password-file", file.toString()).vncPassword(),
                "the file form still works, and its trailing newline is not part of the password");

        IllegalArgumentException both = assertThrows(IllegalArgumentException.class,
                () -> parse("--vnc-password", "one", "--vnc-password-file", file.toString()));
        assertTrue(both.getMessage().contains("--vnc-password"), both.getMessage());
        assertThrows(IllegalArgumentException.class, () -> parse("--vnc-password", "").vncPassword());
    }

    /**
     * The direct X server credential is the standard MIT-MAGIC-COOKIE-1 value, as hexadecimal.
     */
    @Test
    void theXserverCookieIsConfiguredAsAValue() {
        String hex = "00112233445566778899aabbccddeeff";
        ServerOptions options = parse("--xserver-cookie", hex);
        assertEquals(hex, java.util.HexFormat.of().formatHex(options.xserverCookie()),
                "the hexadecimal value is decoded to the standard cookie bytes");
        assertTrue(options.xserverCookieRequired());
        assertTrue(options.authRequired(), "a configured cookie turns access control on");
        assertEquals(null, parse().xserverCookie(), "and no cookie means no direct cookie authentication");

        assertEquals(hex, java.util.HexFormat.of().formatHex(
                parse("--xserver-cookie", "0x" + hex).xserverCookie()),
                "a 0x prefix is accepted");
        assertThrows(IllegalArgumentException.class,
                () -> parse("--xserver-cookie", "not-hex"));
        assertThrows(IllegalArgumentException.class,
                () -> parse("--xserver-cookie", "abc"));
    }
}

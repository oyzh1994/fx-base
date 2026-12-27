package cn.oyzh.fx.tty.ghostty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * ShellTest 测试类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class ShellTest {
    /**
     * 执行rejectsEmpty命令处理
     */
    @Test
    void rejectsEmptyCommand() {
        assertThrows(IllegalArgumentException.class, () -> Shell.integrate(List.of(), Map.of()));
    }

    /**
     * 执行prepares终端EnvironmentForUnknownShell处理
     */
    @Test
    void preparesTerminalEnvironmentForUnknownShell() {
        var command = List.of("nu");
        var environment = Map.of(
                "A", "B",
                "TERM", "dumb",
                "COLORTERM", "false",
                "VTE_VERSION", "12345");

        var launcher = Shell.integrate(command, environment);

        assertSame(command, launcher.command());
        assertEquals("B", launcher.environment().get("A"));
        assertEquals("dumb", launcher.environment().get("TERM"));
        assertEquals("false", launcher.environment().get("COLORTERM"));
        assertFalse(launcher.environment().containsKey("VTE_VERSION"));
        assertEquals("dumb", environment.get("TERM"));
        assertEquals("false", environment.get("COLORTERM"));
        assertEquals("12345", environment.get("VTE_VERSION"));
    }

    /**
     * 执行supplies终端EnvironmentWhenMissing处理
     */
    @Test
    void suppliesTerminalEnvironmentWhenMissing() {
        var launcher = Shell.integrate(List.of("nu"), Map.of());

        assertEquals("xterm-256color", launcher.environment().get("TERM"));
        assertEquals("truecolor", launcher.environment().get("COLORTERM"));
    }

    /**
     * 执行integratesBash处理
     */
    @Test
    void integratesBash() {
        var environment = Map.of("A", "B");

        var launcher = Shell.integrate(List.of("bash"), environment);

        assertEquals(List.of("bash", "--posix"), launcher.command());
        assertEquals("B", launcher.environment().get("A"));
        assertTrue(launcher.environment().containsKey("GHOSTTY_BASH_INJECT"));
        assertTrue(launcher.environment().containsKey("ENV"));
        assertTrue(Files.isRegularFile(Path.of(launcher.environment().get("ENV"))));
    }

    /**
     * 执行bashPreservesExistingEnvRcfile处理
     */
    @Test
    void bashPreservesExistingEnvAndRcfile() {
        var launcher = Shell.integrate(
                List.of("bash", "--norc", "--rcfile", "custom.bash"),
                Map.of("ENV", "existing.env"));

        assertEquals(List.of("bash", "--posix"), launcher.command());
        assertEquals("existing.env", launcher.environment().get("GHOSTTY_BASH_ENV"));
        assertEquals("1 --norc", launcher.environment().get("GHOSTTY_BASH_INJECT"));
        assertEquals("custom.bash", launcher.environment().get("GHOSTTY_BASH_RCFILE"));
    }

    /**
     * 执行bashUnsupported命令模式SkipsShellIntegration处理
     */
    @Test
    void bashUnsupportedCommandModeSkipsShellIntegration() {
        var command = List.of("bash", "-ic", "echo hi");
        var environment = Map.of("A", "B");

        var launcher = Shell.integrate(command, environment);

        assertSame(command, launcher.command());
        assertEquals("B", launcher.environment().get("A"));
        assertEquals("xterm-256color", launcher.environment().get("TERM"));
        assertFalse(launcher.environment().containsKey("GHOSTTY_BASH_INJECT"));
    }

    /**
     * 执行integrates命令Prompt处理
     */
    @Test
    void integratesCmdPrompt() {
        var launcher = Shell.integrate(List.of("cmd.exe"), Map.of("PROMPT", "$P$G"));

        assertEquals(List.of("cmd.exe"), launcher.command());
        assertEquals("$e]133;D$e\\$e]133;A;redraw=last;cl=line$e\\$e]9;9;$P$e\\$P$G$e]133;B$e\\",
                launcher.environment().get("PROMPT"));
    }

    /**
     * 执行integratesFish处理
     */
    @Test
    void integratesFish() {
        var launcher = Shell.integrate(List.of("fish"), Map.of("XDG_DATA_DIRS", "/opt/share"));

        assertEquals(List.of("fish"), launcher.command());
        assertTrue(launcher.environment().containsKey("GHOSTTY_SHELL_INTEGRATION_XDG_DIR"));
        assertTrue(launcher.environment().get("XDG_DATA_DIRS").endsWith("/opt/share"));
        var integration = Path.of(launcher.environment().get("GHOSTTY_SHELL_INTEGRATION_XDG_DIR"));
        assertTrue(Files.isRegularFile(integration.resolve("fish/vendor_conf.d/ghostty-shell-integration.fish")));
    }

    /**
     * 执行integratesPwsh处理
     *
     * @throws Exception 异常
     */
    @Test
    void integratesPwsh() throws Exception {
        var environment = Map.of("A", "B");

        var launcher = Shell.integrate(List.of("pwsh"), environment);

        assertEquals(List.of("pwsh", "-NoExit", "-EncodedCommand"), launcher.command().subList(0, 3));
        assertEquals("B", launcher.environment().get("A"));
        assertEquals("xterm-256color", launcher.environment().get("TERM"));
        var script = new String(Base64.getDecoder().decode(launcher.command().getLast()), StandardCharsets.UTF_16LE);
        try (var input = Shell.class.getResourceAsStream("/ghostty/shell/pwsh/ghosttyfx.ps1")) {
            assertEquals(new String(input.readAllBytes(), StandardCharsets.UTF_8), script);
        }
    }

    /**
     * 执行integratesPwshExeByBasename处理
     */
    @Test
    void integratesPwshExeByBasename() {
        var launcher = Shell.integrate(
                List.of("C:\\Program Files\\PowerShell\\7\\pwsh.exe", "-NoLogo"),
                Map.of());

        assertEquals(List.of(
                "C:\\Program Files\\PowerShell\\7\\pwsh.exe",
                "-NoLogo",
                "-NoExit",
                "-EncodedCommand"), launcher.command().subList(0, 4));
        assertEquals(5, launcher.command().size());
    }

    /**
     * 执行integratesPowershellExeByBasename处理
     */
    @Test
    void integratesPowershellExeByBasename() {
        var launcher = Shell.integrate(
                List.of("C:\\Windows\\System32\\WindowsPowerShell\\v1.0\\powershell.exe", "-NoLogo"),
                Map.of());

        assertEquals(List.of(
                "C:\\Windows\\System32\\WindowsPowerShell\\v1.0\\powershell.exe",
                "-NoLogo",
                "-NoExit",
                "-EncodedCommand"), launcher.command().subList(0, 4));
        assertEquals(5, launcher.command().size());
        assertFalse(launcher.environment().containsKey("GHOSTTYFX_PWSH_INTEGRATION"));
    }

    /**
     * 执行integratesZsh处理
     */
    @Test
    void integratesZsh() {
        var launcher = Shell.integrate(List.of("zsh"), Map.of("ZDOTDIR", "/home/me/.zsh"));

        assertEquals(List.of("zsh"), launcher.command());
        assertEquals("/home/me/.zsh", launcher.environment().get("GHOSTTY_ZSH_ZDOTDIR"));
        var zdotdir = Path.of(launcher.environment().get("ZDOTDIR"));
        assertTrue(Files.isRegularFile(zdotdir.resolve(".zshenv")));
        assertTrue(Files.isRegularFile(zdotdir.resolve("ghostty-integration")));
    }

    /**
     * 执行shipsOnlyExtractedShellIntegrationsAsZips处理
     *
     * @throws Exception 异常
     */
    @Test
    void shipsOnlyExtractedShellIntegrationsAsZips() throws Exception {
        assertTrue(Shell.class.getResource("/ghostty/shell/bash.zip") != null);
        assertTrue(Shell.class.getResource("/ghostty/shell/fish.zip") != null);
        assertTrue(Shell.class.getResource("/ghostty/shell/pwsh.zip") == null);
        assertTrue(Shell.class.getResource("/ghostty/shell/zsh.zip") != null);
        assertTrue(Shell.class.getResource("/ghostty/shell/bash/ghostty.bash") == null);
        assertTrue(Shell.class.getResource("/ghostty/shell/fish/fish/vendor_conf.d/ghostty-shell-integration.fish") == null);
        assertTrue(Shell.class.getResource("/ghostty/shell/pwsh/ghosttyfx.ps1") != null);
        assertTrue(Shell.class.getResource("/ghostty/shell/zsh/ghostty-integration") == null);

        try (var input = Shell.class.getResourceAsStream("/ghostty/shell/pwsh/ghosttyfx.ps1")) {
            var text = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(text.contains("[char]27"));
            assertFalse(text.contains("`e]133"));
            assertTrue(text.contains("133;A"));
            assertTrue(text.contains("redraw=0"));
            assertTrue(text.contains("133;B"));
            assertTrue(text.contains("133;C"));
            assertTrue(text.contains("133;D"));
        }
    }
}

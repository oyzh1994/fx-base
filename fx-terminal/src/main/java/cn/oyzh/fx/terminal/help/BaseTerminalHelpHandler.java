package cn.oyzh.fx.terminal.help;

import cn.oyzh.fx.terminal.Terminal;
import cn.oyzh.fx.terminal.command.TerminalCommandHandler;
import cn.oyzh.fx.terminal.mouse.TerminalMouseHandler;
import cn.oyzh.fx.terminal.util.TerminalManager;

/**
 * 基础终端帮助实现
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class BaseTerminalHelpHandler<T extends Terminal> implements TerminalHelpHandler<T> {

    @Override
    public void help(String input, T terminal) {
        String command = input.split(" -?")[0];
        TerminalCommandHandler handler = TerminalManager.findHandler(terminal.terminalName(), command);
        if (handler != null) {
            String help = handler.commandHelp(terminal);
            if (help != null) {
                terminal.outputLine(help);
                terminal.outputPrompt();
            }
        }
    }

    /**
     * 创建处理器
     *
     * @param <T> 类型
     * @return 结果
     */
    public static <T extends Terminal> TerminalHelpHandler<T> of() {
        return new BaseTerminalHelpHandler<>() {
        };
    }
}

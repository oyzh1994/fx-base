package cn.oyzh.fx.terminal.complete;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.util.TextUtil;
import cn.oyzh.fx.terminal.Terminal;
import cn.oyzh.fx.terminal.command.TerminalCommandHandler;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;
import cn.oyzh.fx.terminal.help.BaseTerminalHelpHandler;
import cn.oyzh.fx.terminal.help.TerminalHelpHandler;
import cn.oyzh.fx.terminal.standard.HelpTerminalCommandHandler;
import cn.oyzh.fx.terminal.util.TerminalManager;

import java.util.List;

/**
 * 基础补全实现
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class BaseTerminalCompleteHandler<T extends Terminal> implements TerminalCompleteHandler<T> {

    /**
     * 查找命令处理器
     *
     * @param terminal 终端
     * @param line     行
     * @return 命令处理器列表
     */
    protected List<TerminalCommandHandler<?, ?>> findCommandHandlers(T terminal, String line) {
        List<TerminalCommandHandler<?, ?>> handlers;
        if (line.contains(" ")) {
            handlers = TerminalManager.findHandlers(terminal.terminalName(), line, 3);
        } else {
            handlers = TerminalManager.findHandlers(terminal.terminalName(), line, 1);
        }
        return handlers;
    }

    @Override
    public boolean completion(String line, T terminal) {
        boolean bool = false;
        try {
            if (StringUtil.isEmpty(line)) {
                HelpTerminalCommandHandler commandHandler = TerminalManager.findHelpTerminalHandler(terminal.terminalName());
                if (commandHandler != null) {
                    TerminalExecuteResult result = commandHandler.execute(null, terminal);
                    terminal.outputLine((String) result.getResult());
                    terminal.outputPrompt();
                    terminal.moveCaretEnd();
                    bool = true;
                } else if (terminal.helpHandler() != null) {
                    terminal.helpHandler().help("", terminal);
                    bool = true;
                }
            } else {
                List<TerminalCommandHandler<?, ?>> handlers = this.findCommandHandlers(terminal, line);
                if (handlers.isEmpty()) {
                    bool = true;
                    this.noMatch(line, terminal);
                } else if (handlers.size() == 1) {
                    this.oneMatch(line, terminal, handlers.getFirst());
                    bool = true;
                } else {
                    this.multiMatch(line, terminal, handlers);
                    bool = true;
                }
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("completion error", ex);
        }
        return bool;
    }

    /**
     * 无匹配结果
     *
     * @param input    输入
     * @param terminal 终端
     */
    protected void noMatch(String input, T terminal) {

    }

    /**
     * 单个匹配结果
     *
     * @param input    输入
     * @param terminal 终端
     * @param handler  处理器
     */
    protected void oneMatch(String input, T terminal, TerminalCommandHandler handler) {
        try {
            if (!StringUtil.startWithIgnoreCase(input, handler.commandFullName())) {
                terminal.coverInput(handler.commandFullName());
                terminal.moveCaretEnd();
            } else {
                handler.completion(input, terminal);
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("oneMatch error", ex);
        }
    }

    /**
     * 多个匹配结果
     *
     * @param input    输入
     * @param terminal 终端
     * @param handlers 处理器列表
     */
    protected void multiMatch(String input, T terminal, List<TerminalCommandHandler<?, ?>> handlers) {
        try {
            List<String> commands = handlers.parallelStream().map(TerminalCommandHandler::commandFullName).toList();
            //            String formatText = TextUtil.beautifyFormat(commands, 4, 0);
            String formatText = TextUtil.format(commands);
            String _input = StringUtil.commonPrefix(commands);
            terminal.outputByPrompt(formatText);
            terminal.outputPrompt();
            terminal.coverInput(_input);
            terminal.moveCaretEnd();
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("oneMatch error", ex);
        }
    }

    /**
     * 创建处理器
     *
     * @param <T> 类型
     * @return 结果
     */
    public static <T extends Terminal> TerminalCompleteHandler<T> of() {
        return new BaseTerminalCompleteHandler<>() {
        };
    }
}

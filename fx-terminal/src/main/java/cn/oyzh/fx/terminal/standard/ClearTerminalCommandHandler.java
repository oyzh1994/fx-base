package cn.oyzh.fx.terminal.standard;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.terminal.Terminal;
import cn.oyzh.fx.terminal.command.BaseTerminalCommandHandler;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;
import cn.oyzh.i18n.I18nHelper;

/**
 * 清除终端命令处理器
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class ClearTerminalCommandHandler extends BaseTerminalCommandHandler<ClearTerminalCommand, Terminal> {

    @Override
    public String commandName() {
        return "clear";
    }

    @Override
    public String commandArg() {
        return "[-his]";
    }

    @Override
    public String commandDesc() {
        return I18nHelper.clearWindow();
    }

    @Override
    public String commandHelp(Terminal terminal) {
        return super.commandHelp(terminal) + terminal.lineEndingText() + "-his " + I18nHelper.history();
    }

    @Override
    public TerminalExecuteResult execute(ClearTerminalCommand command, Terminal terminal) {
        TerminalExecuteResult result = new TerminalExecuteResult();
        try {
            terminal.clearAll();
            if (command != null && command.isClearHis()) {
                terminal.clearHistory();
            }
            result.setResult("");
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return result;
    }

    @Override
    protected boolean checkArgs(String[] words) throws RuntimeException {
        return words.length == 1 || words.length == 2;
    }

    @Override
    protected ClearTerminalCommand parseCommand(String line, String[] words) throws RuntimeException {
        ClearTerminalCommand command = new ClearTerminalCommand();
        String arg = words.length == 2 ? words[1].trim() : null;
        if (arg != null && arg.endsWith(";")) {
            arg = arg.substring(0, arg.length() - 1).trim();
        }
        if (StringUtil.equalsIgnoreCase(arg, "-his")) {
            command.setClearHis(true);
        }
        return command;
    }
}

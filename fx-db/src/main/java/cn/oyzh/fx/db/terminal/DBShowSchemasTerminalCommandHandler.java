package cn.oyzh.fx.db.terminal;

import cn.oyzh.fx.db.DBSchema;
import cn.oyzh.fx.terminal.command.TerminalCommand;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 显示模式命令处理器
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DBShowSchemasTerminalCommandHandler extends DBTerminalCommandHandler<TerminalCommand> {

    @Override
    protected TerminalCommand parseCommand(String line, String[] args) {
        TerminalCommand terminalCommand = new TerminalCommand();
        terminalCommand.setArgs(args);
        terminalCommand.setCommand(line);
        return terminalCommand;
    }

    @Override
    protected boolean checkArgs(String[] args) throws RuntimeException {
        return args != null && args.length == 2;
    }

    @Override
    public String commandName() {
        return "show";
    }

    @Override
    public String commandSubName() {
        return "schemas;";
    }

    @Override
    public TerminalExecuteResult execute(TerminalCommand command, DBTerminalPane terminal) {
        TerminalExecuteResult result = TerminalExecuteResult.ok();
        try {
            List<? extends DBSchema> schemas = terminal.getClient().selectSchemas(terminal.getDbName());
            String output = schemas.stream()
                    .map(DBSchema::getName)
                    .collect(Collectors.joining(terminal.lineEndingText()));
            result.setResult(output);
        } catch (Exception ex) {
            result.setException(ex);
        }
        return result;
    }
}

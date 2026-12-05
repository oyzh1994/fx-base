package cn.oyzh.fx.db.terminal;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.db.DBDatabase;
import cn.oyzh.fx.db.DBSchema;
import cn.oyzh.fx.db.util.DBTerminalUtil;
import cn.oyzh.fx.terminal.command.TerminalCommand;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;

import java.util.List;

/**
 * 达梦切换数据库命令处理器
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DBUseTerminalCommandHandler extends DBTerminalCommandHandler<TerminalCommand> {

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
        return "use";
    }

    @Override
    public String commandSubName() {
        return "<schema/database>;";
    }

    @Override
    public TerminalExecuteResult execute(TerminalCommand command, DBTerminalPane terminal) {
        String database = DBTerminalUtil.fixArg(command.getArgs()[1]);
        terminal.setSchema(database);
        terminal.setDbName(database);
        TerminalExecuteResult result = TerminalExecuteResult.ok();
        try {
            List<? extends DBDatabase> databases = terminal.getClient().selectDatabases();
            List<? extends DBSchema> schemas = terminal.getClient().selectSchemas();
            List<String> dbs1 = databases.stream().map(DBDatabase::getName).toList();
            List<String> dbs2 = schemas.stream().map(DBSchema::getName).toList();
            if (terminal.getDbName() != null && CollectionUtil.contains(dbs1, terminal.getDbName())) {
                result.setResult("Database changed");
            } else if (terminal.getSchema() != null && CollectionUtil.contains(dbs2, terminal.getSchema())) {
                result.setResult("Schema changed");
            } else {
                result.setResult("Schema/Database invalid");
            }
        } catch (Exception ex) {
            result.setException(ex);
        }
        return result;
    }
}

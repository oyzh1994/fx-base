package cn.oyzh.fx.db.terminal;

import cn.oyzh.fx.db.DBDatabase;
import cn.oyzh.fx.db.DBScopeLevel;
import cn.oyzh.fx.db.DBSchema;
import cn.oyzh.fx.db.util.DBTerminalUtil;
import cn.oyzh.fx.terminal.command.TerminalCommand;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;

import java.util.List;

/**
 * use 切换作用域命令处理器
 * <p>
 * {@code use <database>} 切库，{@code use <schema>} 切模式。库与模式必须分开写：
 * 曾出现过把同一个名称同时写入库名与模式名的实现，模式级方言（SQL Server、PostgreSQL）
 * 会因此拿模式名去打开同名数据库，报「Cannot open database」。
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
        String name = DBTerminalUtil.fixArg(command.getArgs()[1]);
        TerminalExecuteResult result = TerminalExecuteResult.ok();
        try {
            List<String> databases = terminal.getClient().selectDatabases().stream()
                    .map(DBDatabase::getName).toList();
            List<String> schemas = terminal.getClient().selectSchemas().stream()
                    .map(DBSchema::getName).toList();
            DBScopeLevel level = DBTerminalUtil.resolveScope(name, databases, schemas,
                    terminal.getClient().getDialect().scopeLevel());
            if (level == DBScopeLevel.DATABASE) {
                terminal.setDbName(name);
                // 换库后原模式可能在该库不存在，改问服务端该库的会话默认模式
                // （SQL Server 的登录主体默认模式），方言没有该维度时得到 null
                terminal.setSchema(terminal.getClient().defaultSchema(name));
                result.setResult("Database changed");
            } else if (level == DBScopeLevel.SCHEMA) {
                terminal.setSchema(name);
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

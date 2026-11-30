package cn.oyzh.fx.db.terminal;

/**
 * 显示数据库命令处理器
 *
 * @author oyzh
 * @since 2026-09-02
 */
public class DBShowDbsTerminalCommandHandler extends DBShowDatabasesTerminalCommandHandler {

    @Override
    public String commandSubName() {
        return "dbs;";
    }
}

package cn.oyzh.fx.db.terminal;

import cn.oyzh.fx.db.DBClient;
import cn.oyzh.fx.db.DBScope;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.query.DBQueryResult;
import cn.oyzh.fx.db.query.DBQueryResults;
import cn.oyzh.fx.db.record.DBRecord;
import cn.oyzh.fx.db.util.DBUtil;
import cn.oyzh.fx.terminal.TerminalPane;
import cn.oyzh.fx.terminal.command.TerminalCommand;
import cn.oyzh.fx.terminal.command.TerminalCommandHandler;
import cn.oyzh.fx.terminal.complete.BaseTerminalCompleteHandler;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;
import cn.oyzh.fx.terminal.help.BaseTerminalHelpHandler;
import cn.oyzh.fx.terminal.key.BaseTerminalKeyHandler;
import cn.oyzh.fx.terminal.mouse.BaseTerminalMouseHandler;
import cn.oyzh.fx.terminal.util.TerminalManager;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 达梦终端文本域
 *
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBTerminalPane extends TerminalPane implements DBScope {

    /**
     * 获取客户端
     *
     * @return 客户端
     */
    public abstract DBClient getClient();

    /**
     * 数据库名称
     */
    private String schema;

    /**
     * 获取数据库名称
     *
     * @return 数据库名称
     */
    public String getSchema() {
        return schema;
    }

    /**
     * 设置数据库名称并刷新提示符
     *
     * @param schema 数据库名称
     */
    public void setSchema(String schema) {
        this.schema = schema;
        this.flushPrompt();
    }

    /**
     * 数据库名称
     */
    private String dbName;

    /**
     * 获取数据库名称
     *
     * @return 数据库名称
     */
    public String getDbName() {
        return dbName;
    }

    /**
     * 设置数据库名称并刷新提示符
     *
     * @param dbName 数据库名称
     */
    public void setDbName(String dbName) {
        this.dbName = dbName;
        this.flushPrompt();
    }

    /**
     * 获取当前数据库或模式上下文。
     *
     * @return 当前上下文
     */
    public String getDatabaseContext() {
        return this.getSchema() != null ? this.getSchema() : this.getDbName();
    }

    /**
     * 执行终端输入的 SQL
     * <p>
     * 库与模式分层的数据库可覆写该方法，把库上下文一并传给客户端。
     *
     * @param database 库名称，可为空
     * @param schema   模式名称
     * @param sql      SQL 语句
     * @return 执行结果
     */
    protected DBQueryResults<? extends DBQueryResult> executeSql(String database, String schema, String sql) {
        return this.getClient().executeSql(database, schema, sql);
    }

    /**
     * 临时连接处理
     */
    protected void initByTemporary() {
        this.outputLine("Please enter connection info or SQL.");
        this.appendByPrompt("");
        this.enableInput();
        this.flushAndMoveCaretEnd();
    }

    /**
     * 常驻连接处理
     */
    protected void initByPermanent() {
        this.flushPrompt();
        this.appendByPrompt("");
        this.enableInput();
        this.flushAndMoveCaretEnd();
    }

    @Override
    public void fontSizeIncr() {
        super.fontSizeIncr();
        this.saveFontSize();
    }

    @Override
    public void fontSizeDecr() {
        super.fontSizeDecr();
        this.saveFontSize();
    }

    /**
     * 保存字体大小
     */
    protected abstract void saveFontSize();

    /**
     * 执行输入的终端命令
     *
     * @param input 输入内容
     * @return 执行结果
     */
    public TerminalExecuteResult eval(String input) {
        TerminalExecuteResult terminalResult = new TerminalExecuteResult();
        try {
            String databaseContext = this.getDatabaseContext();
            if (databaseContext == null) {
                terminalResult.setResult("No schema or database selected. Use 'use <schema>' to select one.");
                return terminalResult;
            }
            DBQueryResults<? extends DBQueryResult> results = this.executeSql(this.getDbName(), databaseContext, input);
            if (!results.isSuccess()) {
                terminalResult.setException(new RuntimeException(results.getErrMsg()));
            } else if (results.isEmpty()) {
                terminalResult.setResult("OK");
            } else {
                StringBuilder sb = new StringBuilder();
                for (DBQueryResult result : results.getResults()) {
                    if (result.isSuccess()) {
                        if (result.getUpdateCount() > 0) {
                            sb.append("Query OK, ").append(result.getUpdateCount()).append(" rows affected");
                            long ms = result.getUsedMs();
                            if (this.showTiming(ms)) {
                                sb.append(" (").append(ms).append(" ms)");
                            }
                            sb.append(this.lineEndingText());
                        } else if (result.getRecords() != null && !result.getRecords().isEmpty()) {
                            sb.append(this.formatResultSet(result));
                        } else {
                            sb.append("OK").append(this.lineEndingText());
                        }
                    } else {
                        sb.append("ERROR: ").append(result.getMsg()).append(this.lineEndingText());
                    }
                }
                terminalResult.setResult(sb.toString().trim());
            }
        } catch (Exception ex) {
            terminalResult.setException(ex);
        }
        return terminalResult;
    }

    /**
     * 格式化结果集
     *
     * @param result 结果集
     * @return 结果
     */
    protected String formatResultSet(DBQueryResult result) {
        StringBuilder sb = new StringBuilder();
        List<DBColumn> columns = result.columnList();
        List<? extends DBRecord> records = result.getRecords();
        if (columns == null || records == null) {
            return "";
        }

        int colCount = columns.size();
        int[] colWidths = new int[colCount];
        for (int i = 0; i < colCount; i++) {
            colWidths[i] = Math.max(colWidths[i], columns.get(i).getName().length());
        }
        for (DBRecord record : records) {
            for (int i = 0; i < colCount; i++) {
                Object val = record.getValue(columns.get(i).getName());
                String str = val == null ? "NULL" : val.toString();
                colWidths[i] = Math.max(colWidths[i], str.length());
            }
        }

        // header
        for (int i = 0; i < colCount; i++) {
            sb.append(String.format(Locale.ROOT, "%-" + (colWidths[i] + 2) + "s", columns.get(i).getName()));
        }
        sb.append(this.lineEndingText());

        // separator
        for (int i = 0; i < colCount; i++) {
            sb.repeat("-", colWidths[i]);
            sb.append("  ");
        }
        sb.append(this.lineEndingText());

        // data rows
        for (DBRecord record : records) {
            for (int i = 0; i < colCount; i++) {
                Object val = record.getValue(columns.get(i).getName());
                String str = val == null ? "NULL" : val.toString();
                sb.append(String.format(Locale.ROOT, "%-" + (colWidths[i] + 2) + "s", str));
            }
            sb.append(this.lineEndingText());
        }

        sb.append("#").append(records.size()).append(" row(s) in set");

        long ms = result.getUsedMs();
        if (ms > 0) {
            sb.append(" (").append(ms).append(" ms)");
        }
        return sb.toString();
    }

    /**
     * 是否显示执行耗时
     *
     * @param usedMs 耗时，单位毫秒
     * @return 结果
     */
    protected boolean showTiming(long usedMs) {
        return usedMs > 0;
    }

    @Override
    protected TerminalCommandHandler findHandler(String input) {
        TerminalCommandHandler<?, ?> handler = TerminalManager.findHandler(this.terminalName(), input);
        if (handler == null) {
            handler = new DBTerminalCommandHandler<>() {

                @Override
                public String commandName() {
                    return "";
                }

                @Override
                public TerminalExecuteResult execute(TerminalCommand command, DBTerminalPane terminal) {
                    String input = command.getContent();
                    return terminal.eval(input);
                }
            };
        }
        return handler;
    }

    @Override
    public void initNode() {
        this.keyHandler(BaseTerminalKeyHandler.of());
        this.helpHandler(BaseTerminalHelpHandler.of());
        this.mouseHandler(BaseTerminalMouseHandler.of());
        this.completeHandler(BaseTerminalCompleteHandler.of());
        super.initNode();
    }

    /**
     * 是否已初始化提示词
     */
    private boolean initPrompts;

    @Override
    public Set<String> getPrompts() {
        if (!this.initPrompts) {
            this.initPrompts = true;
            Set<String> prompts = super.getPrompts();
            if (prompts == null) {
                prompts = new HashSet<>();
            } else {
                prompts = new HashSet<>(prompts);
            }
            // 设置内容提示符
            prompts.addAll(DBUtil.SQL_KEYWORDS);
            this.setPrompts(prompts);
        }
        return super.getPrompts();
    }
}

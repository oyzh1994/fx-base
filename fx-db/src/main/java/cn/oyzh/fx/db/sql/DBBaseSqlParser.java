package cn.oyzh.fx.db.sql;

import cn.oyzh.common.db.SqlDatabase;
import cn.oyzh.common.db.SqlUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;

import java.util.ArrayList;
import java.util.List;

/**
 * 默认 SQL 解析器，基于通用 SqlUtil 实现 SQL 的解析、美化、压缩及注释移除
 *
 * @author oyzh
 * @since 2026-10-06
 */
public class DBBaseSqlParser extends DBSqlParser {

    /**
     * 数据库类型
     */
    private final SqlDatabase database;

    /**
     * 构造数据库基础SQL解析器对象。
     *
     * @param sqlContent SQL内容
     * @param dialect 方言
     */
    public DBBaseSqlParser(String sqlContent, DBDialect dialect) {
        super(sqlContent, dialect);
        this.database = switch (dialect) {
            case MYSQL, TDSQL, TIDB, GREATSQL, DOLT -> SqlDatabase.MYSQL;
            case MARIADB -> SqlDatabase.MARIADB;
            case POLARDBX -> SqlDatabase.POLARDBX;
            case OCEANBASE -> SqlDatabase.OCEANBASE;
            case DAMENG -> SqlDatabase.DM;
            case POSTGRESQL, KINGBASE, OPENGAUSS -> SqlDatabase.POSTGRESQL;
            case COCKROACHDB -> SqlDatabase.COCKROACHDB;
            case ORACLE -> SqlDatabase.ORACLE;
            case DB2 -> SqlDatabase.DB2;
            case FIREBIRD -> SqlDatabase.FIREBIRD;
            case IRIS -> SqlDatabase.IRIS;
            case SQLITE -> SqlDatabase.SQLITE;
            case H2 -> SqlDatabase.H2;
            case HSQLDB -> SqlDatabase.HSQLDB;
            case DERBY -> SqlDatabase.DERBY;
            case ACCESS -> SqlDatabase.ACCESS;
            case DUCKDB -> SqlDatabase.DUCKDB;
            case CLICKHOUSE -> SqlDatabase.CLICKHOUSE;
            case TDENGINE -> SqlDatabase.TDENGINE;
            case CRATEDB -> SqlDatabase.CRATEDB;
            case QUESTDB -> SqlDatabase.QUESTDB;
            case HIVE -> SqlDatabase.HIVE;
            case TRINO -> SqlDatabase.TRINO;
            case PRESTO -> SqlDatabase.PRESTO;
            case CASSANDRA -> SqlDatabase.CASSANDRA;
            case PHOENIX -> SqlDatabase.PHOENIX;
            default -> SqlDatabase.ANSI;
        };
    }

    @Override
    public String removeComment(String sql) {
        return SqlUtil.removeComments(sql, this.database);
    }

    /**
     * 解析后的sql列表
     */
    private List<String> sqlList;

    @Override
    public boolean isSingle() {
        return this.sqlList != null && this.sqlList.size() == 1;
    }

    @Override
    public boolean isSelect(String sql) {
        return SqlUtil.isQuery(sql, this.database);
    }

    @Override
    public boolean isFullColumn(String sql) {
        return SqlUtil.isAllFieldsQuery(sql, this.database);
    }

    @Override
    public List<String> parseSql() {
        List<String> sqlList = new ArrayList<>();
        boolean success = false;
        try {
            // 先拆分再逐条去注释：DB2 的 --#SET TERMINATOR 指令本身是行注释，
            // 若先整体去注释会抹掉指令，导致复合语句被默认分号提前切断。
            // 未去注释的纯注释片段会在逐条去注释后变空并被丢弃。
            for (String rawSql : SqlUtil.split(this.sqlContent, this.database)) {
                String sql = this.removeComment(rawSql);
                if (StringUtil.isNotBlank(sql)) {
                    sqlList.add(normalizeLineBreaks(sql));
                }
            }
            this.sqlList = new ArrayList<>(sqlList);
            success = true;
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        if (!success) {
            sqlList.clear();
            sqlList.add(this.removeComment(this.sqlContent));
        }
        return sqlList;
    }

    @Override
    public String parseSingleSql() {
        String sql = null;
        try {
            List<String> rawList = SqlUtil.split(this.sqlContent, this.database);
            if (rawList.size() == 1) {
                String cleaned = this.removeComment(rawList.getFirst());
                if (StringUtil.isNotBlank(cleaned)) {
                    sql = normalizeLineBreaks(cleaned);
                    this.sqlList = new ArrayList<>();
                    this.sqlList.add(sql);
                }
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return sql;
    }

    /**
     * 将 SQL 字面量外的换行压缩为空格，保留字符串和引用标识符中的原始内容。
     *
     * @param sql SQL
     */
    private String normalizeLineBreaks(String sql) {
        StringBuilder result = new StringBuilder(sql.length());
        char quote = 0;
        for (int index = 0; index < sql.length(); index++) {
            char value = sql.charAt(index);
            if (quote != 0) {
                result.append(value);
                if ((this.dialect == DBDialect.MYSQL || this.dialect == DBDialect.TDSQL || this.dialect == DBDialect.MARIADB
                        || this.dialect == DBDialect.POLARDBX || this.dialect == DBDialect.TIDB || this.dialect == DBDialect.GREATSQL || this.dialect == DBDialect.OCEANBASE || this.dialect == DBDialect.DOLT)
                        && value == '\\' && index + 1 < sql.length()) {
                    result.append(sql.charAt(++index));
                } else if (value == quote) {
                    if (quote != ']' && index + 1 < sql.length()
                            && sql.charAt(index + 1) == quote) {
                        result.append(sql.charAt(++index));
                    } else {
                        quote = 0;
                    }
                }
                continue;
            }
            if (value == '\'' || value == '"' || value == '`' || value == '[') {
                quote = value == '[' ? ']' : value;
                result.append(value);
            } else if (value == '\r' || value == '\n') {
                result.append(' ');
                if (value == '\r' && index + 1 < sql.length()
                        && sql.charAt(index + 1) == '\n') {
                    index++;
                }
            } else {
                result.append(value);
            }
        }
        return result.toString();
    }

    @Override
    public String prettySql(String sql) {
        try {
            return SqlUtil.format(sql, this.database);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return sql;
    }

    @Override
    public String compressSql(String sql) {
        try {
            return SqlUtil.compressSql(sql, this.database);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return sql;
    }
}

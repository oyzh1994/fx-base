package cn.oyzh.fx.db.util;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.util.UUIDUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.DBScope;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.record.DBRecordData;
import cn.oyzh.fx.db.record.DBRecordFilter;
import cn.oyzh.fx.plus.font.FontManager;
import cn.oyzh.fx.plus.font.FontUtil;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.Temporal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 数据库工具类，提供 SQL 语句与数据的打印、参数设置、数据包装、名称包装等通用方法
 *
 * @author oyzh
 * @since 2026-09-01
 */
public class DBUtil {
    /**
     * 私有构造，禁止实例化
     */
    private DBUtil() {
    }

    /**
     * 是否开启打印元数据功能
     */
    public static boolean ENABLE_PRINT_METADATA = false;

    /**
     * sql关键字
     */
    public static final Set<String> SQL_KEYWORDS = Set.copyOf(List.of(
            "SELECT", "UPDATE", "DELETE", "FROM", "WHERE", "WHEN", "INSERT INTO", "DATABASE",
            "DATABASES", "SHOW", "ALTER TABLE", "CREATE TABLE", "DROP TABLE", "CHANGE", "COLUMN", "CHARACTER SET",
            "COMMENT", "FIRST", "COLLATE", "AS", "LIKE", "IN", "BETWEEN", "AND",
            "OR", "NOT", "NULL", "IS", "CASE", "THEN", "ELSE", "END",
            "GROUP BY", "ORDER BY", "LIMIT", "HAVING", "ON", "JOIN", "LEFT JOIN", "RIGHT JOIN",
            "CROSS JOIN", "FULL JOIN", "INNER JOIN", "INTERSECT", "UNION", "UNION ALL", "EXCEPT", "COUNT",
            "SUM", "MAX", "MIN", "AVG", "DISTINCT", "ASC", "DESC", "EXISTS",
            "ANY", "ALL", "CONCAT", "LENGTH", "SUBSTRING", "UPPER", "LOWER", "TRIM",
            "ROUND", "CREATE VIEW", "CREATE SEQUENCE", "CREATE TRIGGER", "CREATE PROCEDURE", "CREATE FUNCTION",
            "TABLESPACE", "OFFSET", "FETCH", "ROWS", "ONLY", "NEXT", "WITH", "RECURSIVE",
            "SUBSTR", "ROWNUM", "CONNECT BY", "START WITH", "PRIOR", "MINUS", "MERGE INTO", "RETURNING",
            "VALUES", "DEFAULT VALUES", "ON CONFLICT", "DO NOTHING", "DO UPDATE SET", "CREATE", "ALTER", "DROP",
            "TRUNCATE", "TRUNCATE TABLE", "CREATE INDEX", "DROP INDEX", "ALTER VIEW", "DROP VIEW",
            "CREATE MATERIALIZED VIEW", "REFRESH MATERIALIZED VIEW", "CREATE SCHEMA", "DROP SCHEMA", "CREATE DATABASE",
            "DROP DATABASE", "ALTER SEQUENCE", "DROP SEQUENCE", "DROP FUNCTION", "DROP PROCEDURE", "DROP TRIGGER",
            "CREATE EXTENSION", "CREATE ROLE", "CREATE USER", "GRANT", "REVOKE", "COMMENT ON", "VACUUM", "ANALYZE",
            "EXPLAIN", "EXPLAIN ANALYZE", "COPY", "SET", "RESET", "BEGIN", "START TRANSACTION", "COMMIT",
            "ROLLBACK", "SAVEPOINT", "RELEASE SAVEPOINT", "DECLARE", "CLOSE", "CALL", "DO",
            "LISTEN", "NOTIFY", "UNLISTEN", "LOCK TABLE", "DISTINCT ON", "ILIKE", "SIMILAR TO", "IS NULL",
            "IS NOT NULL", "FETCH FIRST", "USING", "NATURAL JOIN", "LATERAL", "SOME", "OVER", "PARTITION BY",
            "WINDOW", "FILTER", "FOR UPDATE", "FOR SHARE", "NULLS FIRST", "NULLS LAST", "COALESCE", "NULLIF",
            "GREATEST", "LEAST", "NOW", "CURRENT_DATE", "CURRENT_TIME", "CURRENT_TIMESTAMP", "EXTRACT", "DATE_TRUNC",
            "TO_CHAR", "TO_DATE", "TO_TIMESTAMP", "GENERATE_SERIES", "ARRAY_AGG", "STRING_AGG", "JSONB_BUILD_OBJECT",
            "JSONB_AGG", "ROW_NUMBER", "RANK", "DENSE_RANK", "LAG", "LEAD", "INTEGER", "BIGINT",
            "SMALLINT", "SERIAL", "BIGSERIAL", "NUMERIC", "DECIMAL", "REAL", "DOUBLE PRECISION", "TEXT",
            "VARCHAR", "CHAR", "BOOLEAN", "DATE", "TIMESTAMP", "TIMESTAMPTZ", "TIME", "INTERVAL",
            "UUID", "JSON", "JSONB", "BYTEA", "ARRAY", "PRIMARY KEY", "FOREIGN KEY", "REFERENCES",
            "UNIQUE", "CHECK", "NOT NULL", "DEFAULT", "GENERATED ALWAYS AS IDENTITY", "CASCADE", "RESTRICT", "IF EXISTS",
            "IF NOT EXISTS", "CREATE OR ALTER", "EXEC", "GO", "TOP", "FETCH NEXT", "CROSS APPLY", "OUTER APPLY",
            "PIVOT", "UNPIVOT", "LEN", "CHARINDEX", "PATINDEX", "IIF", "ISNULL", "CONVERT",
            "TRY_CONVERT", "CAST", "GETDATE", "SYSDATETIME", "SYSUTCDATETIME", "DATEADD", "DATEDIFF", "FORMAT",
            "JSON_VALUE", "OPENJSON", "TINYINT", "BIT", "DATETIME", "DATETIME2", "DATETIMEOFFSET", "SMALLDATETIME",
            "NVARCHAR", "NCHAR", "VARBINARY", "BINARY", "UNIQUEIDENTIFIER", "XML", "SQL_VARIANT", "MONEY",
            "SMALLMONEY", "IDENTITY", "ON DELETE CASCADE", "ON UPDATE CASCADE", "INSERT", "INTO", "TABLE", "INDEX",
            "VIEW", "TABLES", "COLUMNS", "USE", "LEFT", "RIGHT", "INNER", "OUTER",
            "ORDER", "BY", "GROUP", "PRIMARY", "KEY", "FOREIGN", "AUTO_INCREMENT", "INT",
            "FLOAT", "DOUBLE", "ENUM"
    ));

    /**
     * 打印元数据
     *
     * @param resultSet 结果集
     * @throws SQLException 异常
     */
    public static void printMetaData(ResultSet resultSet) throws SQLException {
        if (ENABLE_PRINT_METADATA) {
            // 获取结果集元数据
            ResultSetMetaData metaData = resultSet.getMetaData();
            // 获取列数
            int columnCount = metaData.getColumnCount();
            // 遍历结果集并输出列名
            for (int i = 1; i <= columnCount; i++) {
                // 获取列名
                String columnName = metaData.getColumnName(i);
                JulLog.info("Column Name: {}", columnName);
            }
            JulLog.info("printMetaData======================>");
        }
    }

    /**
     * 打印sql
     *
     * @param sql sql语句
     */
    public static void printSql(String sql) {
        if (!SystemUtil.isProd() && JulLog.isInfoEnabled()) {
            JulLog.info("\n" + sql);
        }
    }

    /**
     * 打印信息
     *
     * @param sql  sql
     * @param data 数据
     */
    public static void printInfo(String sql, DBRecordData data) {
        DBUtil.printSql(sql);
        printData(data);
    }

    /**
     * 打印数据
     *
     * @param data 数据
     */
    public static void printData(DBRecordData data) {
        if (data != null) {
            for (Map.Entry<DBColumn, Object> entry : data.entries()) {
                JulLog.info(entry.getKey().getName() + "=" + entry.getValue());
            }
            JulLog.info("printData======================>");
        }
    }

    /**
     * 设置预处理语句参数值
     *
     * @param statement 预处理语句
     * @param val       值
     * @param index     索引
     * @throws SQLException 异常
     */
    public static void setVal(PreparedStatement statement, Object val, int index) throws SQLException {
        if (val == null) {
            statement.setNull(index, Types.NULL);
        } else if (val instanceof byte[] x) {
            statement.setBytes(index, x);
        } else if (val instanceof Boolean x) {
            statement.setBoolean(index, x);
        } else if (val instanceof Byte x) {
            statement.setByte(index, x);
        } else if (val instanceof Short x) {
            statement.setShort(index, x);
        } else if (val instanceof Integer x) {
            statement.setInt(index, x);
        } else if (val instanceof Long x) {
            statement.setLong(index, x);
        } else if (val instanceof Float x) {
            statement.setFloat(index, x);
        } else if (val instanceof Double x) {
            statement.setDouble(index, x);
        } else if (val instanceof BigDecimal x) {
            statement.setBigDecimal(index, x);
        } else if (val instanceof BigInteger x) {
            statement.setBigDecimal(index, new BigDecimal(x));
        } else if (val instanceof CharSequence x) {
            statement.setString(index, x.toString());
        } else if (val instanceof Timestamp x) {
            statement.setTimestamp(index, x);
        } else if (val instanceof java.sql.Time x) {
            statement.setTime(index, x);
        } else if (val instanceof Date x) {
            statement.setDate(index, x);
        } else if (val instanceof java.util.Date x) {
            statement.setDate(index, new Date(x.getTime()));
        } else if (val instanceof LocalDate x) {
            statement.setDate(index, Date.valueOf(x));
        } else if (val instanceof LocalDateTime x) {
            statement.setTimestamp(index, Timestamp.valueOf(x));
        } else if (val instanceof LocalTime x) {
            statement.setTime(index, java.sql.Time.valueOf(x));
        } else if (val instanceof Object x) {
            statement.setObject(index, x);
        }
    }

    /**
     * 判断两个值是否相同
     *
     * @param val  值
     * @param nVal 新值
     * @return 结果
     */
    public static boolean isSameVal(Object val, Object nVal) {
        if (val == nVal) {
            return true;
        }
        if (Objects.equals(val, nVal)) {
            return true;
        }
        if (val instanceof Number n1 && nVal instanceof Number n2) {
            if (n1.doubleValue() == n2.doubleValue()) {
                return true;
            }
        }
        if (val instanceof byte[] b1 && nVal instanceof byte[] b2) {
            if (StringUtil.equals(new String(b1), new String(b2))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 回滚
     *
     * @param connection 连接
     */
    public static void rollback(Connection connection) {
        try {
            if (connection != null && !connection.getAutoCommit()) {
                connection.rollback();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * 执行更改
     *
     * @param statement 语句
     * @return 结果
     * @throws SQLException 异常
     */
    public static int executeUpdate(PreparedStatement statement) throws SQLException {
        int result = statement.executeUpdate();
        statement.close();
        return result;
    }

    //    /**
    //     * 关闭
    //     *
    //     * @param o 对象
    //     * @throws SQLException 异常
    //     */
    //    public static void close(AutoCloseable o) throws Exception {
    //        if (o instanceof ResultSet resultSet) {
    //            resultSet.close();
    //        } else if (o instanceof Statement statement) {
    //            statement.close();
    //        } else if (o instanceof Connection connection) {
    //            connection.close();
    //        } else if (o != null) {
    //            o.close();
    //        }
    //    }

    /**
     * 包装
     *
     * @param name    名称
     * @param dialect 方言
     * @return 结果
     */
    public static String wrap(String name, DBDialect dialect) {
        if (name == null) {
            return null;
        }
        String value = name;
        if (dialect == DBDialect.MYSQL
                || dialect == DBDialect.TDSQL
                || dialect == DBDialect.MARIADB
                || dialect == DBDialect.POLARDBX
                || dialect == DBDialect.TIDB
                || dialect == DBDialect.DOLT
                || dialect == DBDialect.GREATSQL
                || dialect == DBDialect.OCEANBASE
                || dialect == DBDialect.TDENGINE
                || dialect == DBDialect.HIVE
                || dialect == DBDialect.ACCESS) {
            if (value.length() > 1 && value.startsWith("`") && value.endsWith("`")) {
                value = value.substring(1, value.length() - 1);
            }
            return "`" + value.replace("`", "``") + "`";
        } else if (dialect == DBDialect.DAMENG
                || dialect == DBDialect.POSTGRESQL
                || dialect == DBDialect.KINGBASE
                || dialect == DBDialect.COCKROACHDB
                || dialect == DBDialect.OPENGAUSS
                || dialect == DBDialect.ORACLE
                || dialect == DBDialect.DB2
                || dialect == DBDialect.FIREBIRD
                || dialect == DBDialect.IRIS
                || dialect == DBDialect.QUESTDB
                || dialect == DBDialect.H2
                || dialect == DBDialect.HSQLDB
                || dialect == DBDialect.DERBY
                || dialect == DBDialect.DUCKDB
                || dialect == DBDialect.CLICKHOUSE
                || dialect == DBDialect.CRATEDB
                || dialect == DBDialect.PHOENIX
                || dialect == DBDialect.TRINO
                || dialect == DBDialect.PRESTO
                || dialect == DBDialect.CASSANDRA) {
            if (value.length() > 1 && value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            return "\"" + value.replace("\"", "\"\"") + "\"";
        } else if (dialect == DBDialect.SQLSERVER) {
            if (value.length() > 1 && value.startsWith("[") && value.endsWith("]")) {
                value = value.substring(1, value.length() - 1);
            }
            return "[" + value.replace("]", "]]") + "]";
        } else if (dialect == DBDialect.SQLITE
                || dialect == DBDialect.JDBC) {
            // 通用 JDBC 兼容模式采用 ANSI 标识符引号，不对底层方言做特殊判断
            if (value.length() > 1 && value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return name;
    }

    /**
     * 包装
     * <p>
     * 任一侧为空时按单级处理：字符串直接拼接会把 Java 的 {@code null} 变成 SQL 里的
     * {@code null} 标识符（例如 {@code ON null.`t1`}），这类语句必然语法错误，
     * 而且报错信息完全看不出真正缺的是哪个作用域。
     *
     * @param mainName 主名称
     * @param subName  子名称
     * @param dialect  方言
     * @return 结果
     */
    public static String wrap(String mainName, String subName, DBDialect dialect) {
        if (mainName == null) {
            return wrap(subName, dialect);
        }
        if (subName == null) {
            return wrap(mainName, dialect);
        }
        return wrap(mainName, dialect) + "." + wrap(subName, dialect);
    }

    /**
     * 包装
     *
     * @param dbName   数据库
     * @param schema   模式
     * @param mainName 子名称
     * @param dialect  方言
     * @return 结果
     */
    public static String wrap(String dbName, String schema, String mainName, DBDialect dialect) {
        if (dbName == null) {
            return wrap(schema, mainName, dialect);
        }
        if (schema == null) {
            return wrap(dbName, mainName, dialect);
        }
        return wrap(dbName, dialect) + "." + wrap(schema, dialect) + "." + wrap(mainName, dialect);
    }

    /**
     * 包装数据
     *
     * @param val     数据
     * @param dialect 方言
     * @return 结果
     */
    public static Object wrapData(Object val, DBDialect dialect) {
        if (val == null) {
            return null;
        }
        if (isSqlDialect(dialect)) {
            if (val instanceof CharSequence v) {
                String text = v.toString();
                // 兼容调用方传入已带引号的 SQL 字面量，例如数据库列默认值 'N/A'
                if (text.length() >= 2 && text.startsWith("'") && text.endsWith("'")) {
                    return DBDataUtil.escapeQuotes(text, dialect);
                }
                return wrapString(text, dialect);
            }
            if (val instanceof java.util.Date || val instanceof Temporal) {
                return "'" + val + "'";
            }
        }
        return val;
    }

    /**
     * 将原始字符串包装为 SQL 字符串字面量。
     *
     * <p>与 {@link #wrapData(Object, DBDialect)} 不同，本方法始终把入参当作原始数据，
     * 不会把首尾单引号识别为已有的 SQL 引号。</p>
     *
     * @param val     原始字符串
     * @param dialect 方言
     * @return SQL 字符串字面量
     */
    public static String wrapString(String val, DBDialect dialect) {
        if (val == null) {
            return null;
        }
        if (!isSqlDialect(dialect)) {
            return val;
        }
        if (dialect == DBDialect.HIVE) {
            // Hive 只识别反斜杠转义（'a\'b'），相邻单引号会被当成字符串拼接，不能双写单引号
            return "'" + escapeMySqlString(val).replace("'", "\\'") + "'";
        }
        String escaped = (dialect == DBDialect.MYSQL || dialect == DBDialect.TDSQL || dialect == DBDialect.MARIADB
                || dialect == DBDialect.POLARDBX || dialect == DBDialect.TIDB || dialect == DBDialect.GREATSQL || dialect == DBDialect.OCEANBASE || dialect == DBDialect.CLICKHOUSE || dialect == DBDialect.TDENGINE || dialect == DBDialect.DOLT)
                ? escapeMySqlString(val)
                : val;
        return "'" + escaped.replace("'", "''") + "'";
    }

    /**
     * 转义MySQL字符串
     *
     * @param value 字符串
     * @return 转义结果
     */
    private static String escapeMySqlString(String value) {
        StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\0' -> result.append("\\0");
                case '\u001A' -> result.append("\\Z");
                default -> result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * 判断是否为SQLDialect
     *
     * @param dialect 参数
     * @return 是否满足条件
     */
    private static boolean isSqlDialect(DBDialect dialect) {
        return dialect == DBDialect.MYSQL
                || dialect == DBDialect.TDSQL
                || dialect == DBDialect.MARIADB
                || dialect == DBDialect.POLARDBX
                || dialect == DBDialect.TIDB
                || dialect == DBDialect.DOLT
                || dialect == DBDialect.GREATSQL
                || dialect == DBDialect.OCEANBASE
                || dialect == DBDialect.DAMENG
                || dialect == DBDialect.POSTGRESQL
                || dialect == DBDialect.KINGBASE
                || dialect == DBDialect.COCKROACHDB
                || dialect == DBDialect.OPENGAUSS
                || dialect == DBDialect.SQLSERVER
                || dialect == DBDialect.ORACLE
                || dialect == DBDialect.DB2
                || dialect == DBDialect.FIREBIRD
                || dialect == DBDialect.IRIS
                || dialect == DBDialect.QUESTDB
                || dialect == DBDialect.SQLITE
                || dialect == DBDialect.H2
                || dialect == DBDialect.DERBY
                || dialect == DBDialect.HSQLDB
                || dialect == DBDialect.ACCESS
                || dialect == DBDialect.DUCKDB
                || dialect == DBDialect.CLICKHOUSE
                || dialect == DBDialect.TDENGINE
                || dialect == DBDialect.CRATEDB
                || dialect == DBDialect.HIVE
                || dialect == DBDialect.PHOENIX
                || dialect == DBDialect.TRINO
                || dialect == DBDialect.PRESTO
                || dialect == DBDialect.CASSANDRA
                || dialect == DBDialect.JDBC;
    }

    /**
     * 取消包装数据
     *
     * @param val     数据
     * @param dialect 方言
     * @return 结果
     */
    public static Object unwrapData(Object val, DBDialect dialect) {
        if (val == null) {
            return null;
        }
        if (dialect == DBDialect.MYSQL
                || dialect == DBDialect.TDSQL
                || dialect == DBDialect.MARIADB
                || dialect == DBDialect.POLARDBX
                || dialect == DBDialect.TIDB
                || dialect == DBDialect.DOLT
                || dialect == DBDialect.GREATSQL
                || dialect == DBDialect.OCEANBASE
                || dialect == DBDialect.DAMENG
                || dialect == DBDialect.POSTGRESQL
                || dialect == DBDialect.KINGBASE
                || dialect == DBDialect.COCKROACHDB
                || dialect == DBDialect.OPENGAUSS
                || dialect == DBDialect.SQLSERVER
                || dialect == DBDialect.ORACLE
                || dialect == DBDialect.DB2
                || dialect == DBDialect.FIREBIRD
                || dialect == DBDialect.IRIS
                || dialect == DBDialect.QUESTDB
                || dialect == DBDialect.SQLITE
                || dialect == DBDialect.ACCESS
                || dialect == DBDialect.DUCKDB
                || dialect == DBDialect.CLICKHOUSE
                || dialect == DBDialect.DERBY
                || dialect == DBDialect.TDENGINE
                || dialect == DBDialect.HIVE
                || dialect == DBDialect.CRATEDB
                || dialect == DBDialect.PHOENIX
                || dialect == DBDialect.TRINO
                || dialect == DBDialect.PRESTO
                || dialect == DBDialect.CASSANDRA
                || dialect == DBDialect.H2
                || dialect == DBDialect.HSQLDB) {
            if (val instanceof CharSequence v) {
                String v1 = v.toString();
                if (v1.isEmpty()) {
                    return null;
                }
                // 只有首尾引号成对出现时才视为外部包装，避免破坏JSONPath等合法值
                if (v1.length() >= 2
                        && ((v1.startsWith("'") && v1.endsWith("'"))
                        || (v1.startsWith("\"") && v1.endsWith("\""))
                        || (dialect == DBDialect.SQLSERVER
                        && v1.startsWith("[") && v1.endsWith("]")))) {
                    v1 = v1.substring(1, v1.length() - 1);
                }
                return v1;
            }
        }
        return val;
    }

    /**
     * 计算合适的字段宽
     *
     * @param column 字段
     * @return 结果
     */
    public static double suitableColumnWidth(DBColumn column) {
        String str1 = column.getName();
        String str2 = column.getType();
        if (column.supportSize() && column.getSize() != null) {
            str2 = column.getType() + "(" + column.getSize() + ")";
        }
        double w1 = FontUtil.textWidth(str1, FontManager.currentFont());
        double w2 = FontUtil.textWidth(str2, FontManager.currentFont());
        double w3 = Math.max(w1, w2);
        return w3 + 50;
    }

    /**
     * null背景内容
     *
     * @return 结果
     */
    public static String nullPromptText() {
        return "(Null)";
    }

    /**
     * 生成索引名称
     *
     * @return 索引名称
     */
    public static String genIndexName() {
        return "index_" + UUIDUtil.uuidSimple().substring(0, 5);
    }

    /**
     * 生成检查名称
     *
     * @return 检查名称
     */
    public static String genCheckName() {
        return "check_" + UUIDUtil.uuidSimple().substring(0, 5);
    }

    /**
     * 生成触发器名称
     *
     * @return 触发器名称
     */
    public static String genTriggerName() {
        return "trigger_" + UUIDUtil.uuidSimple().substring(0, 5);
    }

    /**
     * 生成外键名称
     *
     * @return 外键名称
     */
    public static String genForeignKeyName() {
        return "fk_" + UUIDUtil.uuidSimple().substring(0, 5);
    }

    /**
     * 生成复制名称
     *
     * @return 复制名称
     */
    public static String genCopyName() {
        return "_copy_" + UUIDUtil.uuidSimple().substring(0, 5);
    }

    /**
     * 生成克隆名称
     *
     * @return 克隆名称
     */
    public static String genCloneName() {
        return "_clone_" + UUIDUtil.uuidSimple().substring(0, 5);
    }

    /**
     * 移除注释
     *
     * @param sql sql
     * @return 结果
     */
    public static String removeComment(String sql) {
        StringBuilder builder = new StringBuilder();
        AtomicBoolean commentFlag = new AtomicBoolean(false);
        sql.lines().forEach(line -> {
            // 单行注释1
            if (line.stripLeading().startsWith("-- ")) {
                return;
            }
            // 单行注释2
            if (line.stripLeading().startsWith("#")) {
                return;
            }
            // 多行注释开始
            if (line.stripLeading().startsWith("/*")) {
                commentFlag.set(true);
            }
            // 多行注释结束
            if (line.stripTrailing().endsWith("*/")) {
                commentFlag.set(false);
                return;
            }
            // 正常行
            if (!commentFlag.get() && StringUtil.isNotBlank(line)) {
                builder.append(line).append("\n");
            }
        });
        return builder.toString();
    }

    //    /**
    //     * 是否查询全部字段
    //     *
    //     * @param sql sql
    //     * @return 结果
    //     */
    //    public static boolean isFullColumn(DBDialect dialect, String sql) {
    //        //        try {
    //        //            sql = removeComment(sql);
    //        //            DbType dbType = dialect.dbType();
    //        //            List<SQLStatement> sqlStatements = SQLUtils.parseStatements(sql, dbType, SQLParserFeature.SkipComments);
    //        //            SQLStatement statement = sqlStatements.getFirst();
    //        //            SchemaStatVisitor visitor = new SchemaStatVisitor(dbType);
    //        //            statement.accept(visitor);
    //        //            Collection<TableStat.Column> columns = visitor.getColumns();
    //        //            if (CollectionUtil.isNotEmpty(columns)) {
    //        //                for (TableStat.Column column : columns) {
    //        //                    if (StringUtil.equals("*", column.getName())) {
    //        //                        return true;
    //        //                    }
    //        //                }
    //        //            }
    //        //        } catch (Exception ex) {
    //        //            ex.printStackTrace();
    //        //        }
    //        return DBSqlParser.getParser(sql, dialect).isFullColumn();
    //    }

    /**
     * 构建条件
     *
     * @param filters 过滤条件
     * @return 条件
     * @throws Exception 异常
     */
    public static String buildCondition(List<? extends DBRecordFilter> filters) throws Exception {
        if (filters == null || filters.isEmpty()) {
            return "";
        }
        StringBuilder conditions = new StringBuilder();
        String nextJoin = null;
        for (DBRecordFilter filter : filters) {
            Object condition = filter.condition();
            if (condition != null) {
                if (StringUtil.isNotEmpty(conditions)) {
                    conditions.append(StringUtil.blankToDefault(nextJoin, "AND")).append(" ");
                }
                conditions.append(DBUtil.wrap(filter.columnName(), filter.getDialect()))
                        .append(" ")
                        .append(condition)
                        .append(" ");
                nextJoin = filter.getJoinSymbol();
            }
        }
        return conditions.toString();
    }

    /**
     * 解析作用域
     *
     * @param scope 作用域
     * @return 处理结果
     */
    public static DBScope parseScope(String scope) {
        String[] arr = scope.split("\\.");
        if (arr.length == 0) {
            return DBScope.EMPTY;
        }
        String schema;
        String dbName;
        if (arr.length == 1) {
            dbName = schema = arr[0].trim();
        } else {
            dbName = arr[0].trim();
            schema = arr[1].trim();
        }
        return new DBScope() {

            @Override
            public String getSchema() {
                return schema;
            }

            @Override
            public void setSchema(String schema) {

            }

            @Override
            public String getDbName() {
                return dbName;
            }

            @Override
            public void setDbName(String dbName) {

            }
        };
    }

    /**
     * 获取作用域名称
     *
     * @param dbName 数据库名称
     * @param schema 参数
     * @return 结果字符串
     */
    public static String scopeName(String dbName, String schema) {
        if (StringUtil.isBlank(dbName)) {
            return schema;
        }
        if (StringUtil.isBlank(schema)) {
            return dbName;
        }
        return dbName + "." + schema;
    }
}

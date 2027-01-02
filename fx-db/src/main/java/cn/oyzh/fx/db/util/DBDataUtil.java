package cn.oyzh.fx.db.util;

import cn.oyzh.common.util.ArrayUtil;
import cn.oyzh.common.json.JSONUtil;
import cn.oyzh.common.util.HexUtil;
import cn.oyzh.common.util.TextUtil;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.DBDialect;

import java.util.Objects;

/**
 * 数据库数据工具类，负责数据值的转义及 SQL 参数化处理
 *
 * @author oyzh
 * @since 2026-09-06
 */
public class DBDataUtil {
    /**
     * 私有构造，禁止实例化
     */
    private DBDataUtil() {
    }

    /**
     * 转义引号，兼容 MySQL、MariaDB、达梦等方言
     *
     * @param str     内容
     * @param dialect 方言
     * @return 转义后的内容
     */
    public static String escapeQuotes(String str, DBDialect dialect) {
        if (dialect == DBDialect.HIVE) {
            // Hive 只识别反斜杠转义，相邻单引号是字符串拼接而非转义
            boolean f1 = str.length() >= 2 && str.startsWith("'") && str.endsWith("'");
            if (f1) {
                str = str.substring(1, str.length() - 1);
            }
            str = escapeHive(str);
            if (f1) {
                str = "'" + str + "'";
            }
            return str;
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
                || dialect == DBDialect.ORACLE
                || dialect == DBDialect.DB2
                || dialect == DBDialect.FIREBIRD
                || dialect == DBDialect.IRIS
                || dialect == DBDialect.QUESTDB
                || dialect == DBDialect.SQLITE
                || dialect == DBDialect.ACCESS
                || dialect == DBDialect.H2
                || dialect == DBDialect.DERBY
                || dialect == DBDialect.HSQLDB
                || dialect == DBDialect.DUCKDB
                || dialect == DBDialect.CLICKHOUSE
                || dialect == DBDialect.CRATEDB || dialect == DBDialect.TDENGINE
                || dialect == DBDialect.PHOENIX || dialect == DBDialect.TRINO || dialect == DBDialect.PRESTO || dialect == DBDialect.CASSANDRA) {
            boolean f1 = str.length() >= 2 && str.startsWith("'") && str.endsWith("'");
            if (f1) {
                str = str.substring(1, str.length() - 1);
            }
            str = str.replace("''", "0x_oyzh_x0");
            str = TextUtil.escape(str, c -> {
                // 如果是'字符，则返回''字符
                if (Objects.equals(c, '\'')) {
                    return "''";
                }
                return null;
            });
            str = str.replace("0x_oyzh_x0", "''");
            if (f1) {
                str = "'" + str + "'";
            }
            return str;
        }
        return TextUtil.escape(str);
    }

    /**
     * 按 Hive 字面量规则转义字符串内容（反斜杠、单引号、换行、回车）。
     *
     * @param value 原始内容
     * @return 转义后的内容
     */
    public static String escapeHive(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> result.append("\\\\");
                case '\'' -> result.append("\\'");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                default -> result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * 规范化 JSON 字符串。
     *
     * <p>去除首尾空白；如果内容中包含反斜杠转义，则先反转义，
     * 仅当反转义结果仍是合法 JSON 时采用反转义结果。</p>
     *
     * @param value JSON 字符串
     * @return 规范化后的 JSON 字符串
     */
    public static String normalizeJson(String value) {
        if (value == null) {
            return null;
        }
        String text = value.trim();
        if (text.indexOf('\\') >= 0) {
            String unescaped = TextUtil.unescape(text).trim();
            if (!unescaped.equals(text) && JSONUtil.isJson(unescaped)) {
                return unescaped;
            }
        }
        return text;
    }

    //    /**
    //     * 参数化，json
    //     *
    //     * @param column 字段
    //     * @param value  值
    //     * @return 参数化后的值
    //     */
    //    public static Object parameterizedForJson(DBColumn column, Object value) {
    //        if (value == null) {
    //            return null;
    //        }
    //        if (column.supportGeometry()) {
    //            return "ST_GeomFromText('" + value + "')";
    //        }
    //        if (column.isDateType()) {
    //            Date date = (Date) value;
    //            return DateHelper.formatDate(date);
    //        }
    //        if (column.supportTimestamp()) {
    //            if (value instanceof LocalDateTime date) {
    //                return DateUtil.format(date, "d/M/yyyy HH:mm:ss");
    //            }
    //            if (value instanceof Date date) {
    //                return DateUtil.format(date, "d/M/yyyy HH:mm:ss");
    //            }
    //        }
    //        if (column.supportJson()) {
    //            return value.toString();
    //        }
    //        if (column.supportBinary()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "0x" + HexUtil.encodeHexStr(bytes, false);
    //        }
    //        if (column.supportBit()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "b'" + TextUtil.byteToBitStr(bytes) + "'";
    //        }
    //        if (column.supportEnum()) {
    //            return value.toString();
    //        }
    //        if (column.supportString()) {
    //            return TextUtil.escape((String) value);
    //        }
    //        if (column.supportInteger() || column.supportDigits()) {
    //            return value;
    //        }
    //        return value.toString();
    //    }

    //    /**
    //     * 参数化，xml
    //     *
    //     * @param column 字段
    //     * @param value  值
    //     * @return 参数化后的值
    //     */
    //    public static Object parameterizedForXml(DBColumn column, Object value) {
    //        if (value == null) {
    //            return null;
    //        }
    //        if (column.supportGeometry()) {
    //            return "ST_GeomFromText('" + value + "')";
    //        }
    //        if (column.isDateType()) {
    //            Date date = (Date) value;
    //            return DateHelper.formatDate(date);
    //        }
    //        if (column.supportTimestamp()) {
    //            if (value instanceof LocalDateTime date) {
    //                return DateUtil.format(date, "d/M/yyyy HH:mm:ss");
    //            }
    //            if (value instanceof Date date) {
    //                return DateUtil.format(date, "d/M/yyyy HH:mm:ss");
    //            }
    //        }
    //        if (column.supportJson()) {
    //            return value.toString();
    //        }
    //        if (column.supportBinary()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "0x" + HexUtil.encodeHexStr(bytes, false);
    //        }
    //        if (column.supportBit()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "b'" + TextUtil.byteToBitStr(bytes) + "'";
    //        }
    //        if (column.supportEnum()) {
    //            return value.toString();
    //        }
    //        if (column.supportString()) {
    //            return TextUtil.escape((String) value);
    //        }
    //        if (column.supportInteger() || column.supportDigits()) {
    //            return value;
    //        }
    //        return value.toString();
    //    }
    //
    //    /**
    //     * 参数化，csv
    //     *
    //     * @param column 字段
    //     * @param value  值
    //     * @return 参数化后的值
    //     */
    //    public static Object parameterizedForCsv(DBColumn column, Object value) {
    //        if (value == null) {
    //            return "";
    //        }
    //        if (column.supportGeometry()) {
    //            return "\"ST_GeomFromText('" + value + "')\"";
    //        }
    //        if (column.isDateType()) {
    //            Date date = (Date) value;
    //            return "\"" + DateHelper.formatDate(date) + "\"";
    //        }
    //        if (column.supportTimestamp()) {
    //            if (value instanceof LocalDateTime date) {
    //                return "\"" + DateUtil.format(date, "yyyy-MM-dd HH:mm:ss") + "\"";
    //            }
    //            if (value instanceof Date date) {
    //                return "\"" + DateUtil.format(date, "yyyy-MM-dd HH:mm:ss") + "\"";
    //            }
    //        }
    //        if (column.supportBinary()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "0x" + HexUtil.encodeHexStr(bytes, false);
    //        }
    //        if (column.supportBit()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "\"b'" + TextUtil.byteToBitStr(bytes) + "'\"";
    //        }
    //        if (column.supportString()) {
    //            return "\"" + TextUtil.escape((String) value) + "\"";
    //        }
    //        return "\"" + value + "\"";
    //    }

    //    /**
    //     * 参数化，sql
    //     *
    //     * @param column 字段
    //     * @param value  值
    //     * @return 参数化后的值
    //     */
    //    public static Object parameterizedForSql(DBColumn column, Object value, DBDialect dialect) {
    //        //        if (value == null) {
    //        //            return "NULL";
    //        //        }
    //        //        if (column.supportGeometry()) {
    //        //            return "ST_GeomFromText('" + value + "')";
    //        //        }
    //        //        if (column.isDateType()) {
    //        //            Date date = (Date) value;
    //        //            return "'" + DateHelper.formatDate(date) + "'";
    //        //        }
    //        //        if (column.supportTimestamp()) {
    //        //            return "'" + value + "'";
    //        //        }
    //        //        if (column.supportJson()) {
    //        //            return "'" + value + "'";
    //        //        }
    //        //        if (column.supportBinary()) {
    //        //            byte[] bytes = (byte[]) value;
    //        //            if (bytes.length == 0) {
    //        //                return "NULL";
    //        //            }
    //        //            return "0x" + HexUtil.encodeHexStr(bytes, false);
    //        //        }
    //        //        if (column.supportBoolean()) {
    //        //            if (value instanceof Boolean b) {
    //        //                return b ? "1" : "0";
    //        //            }
    //        //        }
    //        //        if (column.supportBit()) {
    //        //            if (value instanceof Boolean b) {
    //        //                return b ? "1" : "0";
    //        //            }
    //        //            byte[] bytes = (byte[]) value;
    //        //            if (bytes.length == 0) {
    //        //                return "NULL";
    //        //            }
    //        //            return "b'" + TextUtil.byteToBitStr(bytes) + "'";
    //        //        }
    //        //        if (column.supportEnum()) {
    //        //            return "'" + value + "'";
    //        //        }
    //        //        if (column.supportString()) {
    //        //            String str = TextUtil.escape((String) value);
    //        //            return "\"" + str + "\"";
    //        //        }
    //        //        return value;
    //        if (column.supportGeometry()) {
    //            return "ST_GeomFromText('" + value + "')";
    //        }
    //        return DBUtil.wrapData(value, dialect);
    //    }

    /**
     * 参数化，sql
     *
     * @param column 字段
     * @param value  值
     * @param dialect 参数
     * @return 参数化后的值
     */
    public static Object parameterizedForSql(DBColumn column, Object value, DBDialect dialect) {
        if (value == null) {
            return "NULL";
        }
        if (column.supportGeometry()) {
            return "ST_GeomFromText('" + value + "')";
        }
        if (column.isYearType()) {
            String text = value.toString();
            if (text.matches("\\d{4}.*")) {
                return DBUtil.wrapData(text.substring(0, 4), dialect);
            }
        }
        //        if (column.supportTimestamp() || column.isDateTimeType() || column.isDateType() || column.isTimeType()) {
        //            Date date = (Date) value;
        //            value = DateHelper.formatDate(date);
        //        }
        if (column.supportBinary()) {
            byte[] bytes = (byte[]) value;
            if (ArrayUtil.isEmpty(bytes)) {
                return "NULL";
            }
            // InterSystems IRIS 不支持 X'hex'/0x 字面量，单引号字面量按 Latin-1 映射精确承载 0..255 全部字节（含 NUL）
            if (dialect == DBDialect.IRIS) {
                StringBuilder bin = new StringBuilder("'");
                for (byte b : bytes) {
                    int v = b & 0xFF;
                    if (v == '\'') {
                        bin.append("''");
                    } else {
                        bin.append((char) v);
                    }
                }
                return bin.append("'").toString();
            }
            // Firebird、DB2 与 Phoenix 使用 X'hex' 表示二进制字面量
            if (dialect == DBDialect.DB2 || dialect == DBDialect.FIREBIRD || dialect == DBDialect.PHOENIX
                    || dialect == DBDialect.TRINO || dialect == DBDialect.PRESTO) {
                return "X'" + HexUtil.encodeHexStr(bytes, false) + "'";
            }
            // Hive 没有 0x/X'..' 二进制字面量，用 unhex('hex') 精确还原字节
            if (dialect == DBDialect.HIVE) {
                return "unhex('" + HexUtil.encodeHexStr(bytes, false) + "')";
            }
            return "0x" + HexUtil.encodeHexStr(bytes, false);
        }
        if (column.supportBoolean()) {
            if (value instanceof Boolean b) {
                // Firebird、QuestDB、CockroachDB、Phoenix 与 Hive 布尔列不接受数字字面量 1/0，必须使用 TRUE/FALSE
                if (dialect == DBDialect.FIREBIRD
                        || dialect == DBDialect.QUESTDB
                        || dialect == DBDialect.COCKROACHDB
                        || dialect == DBDialect.PHOENIX
                        || dialect == DBDialect.HIVE
                        || dialect == DBDialect.TRINO
                        || dialect == DBDialect.PRESTO
                        || dialect == DBDialect.CASSANDRA) {
                    return b ? "TRUE" : "FALSE";
                }
                return b ? "1" : "0";
            }
        }
        if (column.supportBit()) {
            if (dialect == DBDialect.IRIS) {
                if (value instanceof Boolean bool) {
                    return bool ? "1" : "0";
                }
                String text = String.valueOf(value).trim();
                return "true".equalsIgnoreCase(text) || "1".equals(text) ? "1" : "0";
            }
            if (value instanceof Boolean bool) {
                return bool ? "b'1'" : "b'0'";
            }
            byte[] bytes = (byte[]) value;
            if (ArrayUtil.isEmpty(bytes)) {
                return "NULL";
            }
            return "b'" + TextUtil.byteToBitStr(bytes) + "'";
        }
        //        if (column.supportString()) {
        //            value = DBDataUtil.escapeQuotes((String) value, dialect);
        //        }
        return DBUtil.wrapData(value, dialect);
    }

    //    /**
    //     * 参数化，html
    //     *
    //     * @param column 字段
    //     * @param value  值
    //     * @return 参数化后的值
    //     */
    //    public static Object parameterizedForHtml(DBColumn column, Object value) {
    //        if (value == null) {
    //            return "";
    //        }
    //        if (column.supportGeometry()) {
    //            return "ST_GeomFromText('" + value + "')";
    //        }
    //        if (column.isDateType()) {
    //            Date date = (Date) value;
    //            return DateHelper.formatDate(date);
    //        }
    //        if (column.supportTimestamp()) {
    //            if (value instanceof LocalDateTime date) {
    //                return DateUtil.format(date, "d/M/yyyy HH:mm:ss");
    //            }
    //            if (value instanceof Date date) {
    //                return DateUtil.format(date, "d/M/yyyy HH:mm:ss");
    //            }
    //        }
    //        if (column.supportJson()) {
    //            return value.toString();
    //        }
    //        if (column.supportBinary()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "0x" + HexUtil.encodeHexStr(bytes, false);
    //        }
    //        if (column.supportBit()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "b'" + TextUtil.byteToBitStr(bytes) + "'";
    //        }
    //        if (column.supportEnum()) {
    //            return value.toString();
    //        }
    //        if (column.supportString()) {
    //            return TextUtil.escape((String) value);
    //        }
    //        if (column.supportInteger() || column.supportDigits()) {
    //            return value;
    //        }
    //        return value.toString();
    //    }
    //
    //    /**
    //     * 参数化，xls
    //     *
    //     * @param column 字段
    //     * @param value  值
    //     * @return 参数化后的值
    //     */
    //    public static Object parameterizedForXls(DBColumn column, Object value) {
    //        if (value == null) {
    //            return null;
    //        }
    //        if (column.supportGeometry()) {
    //            return "ST_GeomFromText('" + value + "')";
    //        }
    //        if (column.isDateType()) {
    //            if (value instanceof Date date) {
    //                return DateHelper.formatDate(date);
    //            }
    //        }
    //        if (column.supportTimestamp()) {
    //            if (value instanceof LocalDateTime date) {
    //                return DateUtil.format(date, "yyyy/M/dd HH:mm:ss");
    //            }
    //            if (value instanceof Date date) {
    //                return DateUtil.format(date, "yyyy/M/dd HH:mm:ss");
    //            }
    //        }
    //        if (column.supportJson()) {
    //            return value.toString();
    //        }
    //        if (column.supportBinary()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "0x" + HexUtil.encodeHexStr(bytes, false);
    //        }
    //        if (column.supportBit()) {
    //            byte[] bytes = (byte[]) value;
    //            if (bytes.length == 0) {
    //                return "";
    //            }
    //            return "b'" + TextUtil.byteToBitStr(bytes) + "'";
    //        }
    //        if (column.supportEnum()) {
    //            return value.toString();
    //        }
    //        if (column.supportString()) {
    //            return TextUtil.escape((String) value);
    //        }
    //        return value;
    //    }
}

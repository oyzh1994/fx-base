package cn.oyzh.fx.db.util;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.column.DBColumnFieldManager;
import cn.oyzh.fx.db.column.DBColumns;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * 数据库列类型公共判断工具。
 *
 * @author oyzh
 * @since 2026-12-01
 */
public final class DBColumnUtil {

    private static final Set<String> H2_DATE_TIME_TYPES = Set.of(
            "TIMESTAMP", "DATETIME", "TIMESTAMP WITHOUT TIME ZONE", "TIMESTAMP WITH TIME ZONE");

    private static final Set<String> H2_TIME_TYPES = Set.of(
            "TIME", "TIME WITHOUT TIME ZONE", "TIME WITH TIME ZONE");

    private static final Set<String> POSTGRESQL_DATE_TIME_TYPES = Set.of(
            "TIMESTAMP", "TIMESTAMP WITHOUT TIME ZONE", "TIMESTAMP WITH TIME ZONE");

    private static final Set<String> POSTGRESQL_TIME_TYPES = Set.of(
            "TIME", "TIME WITHOUT TIME ZONE", "TIME WITH TIME ZONE");

    private static final Set<String> SQL_SERVER_DATE_TIME_TYPES = Set.of(
            "DATETIME", "DATETIME2", "DATETIMEOFFSET", "SMALLDATETIME");

    private static final Set<String> POSTGRESQL_IDENTITY_TYPES = Set.of(
            "IDENTITY", "SERIAL", "BIGSERIAL", "SMALLSERIAL", "GENERATED");

    /**
     * 构造DBColumnUtil实例
     */
    private DBColumnUtil() {
    }

    /**
     * 规范化类型名称，移除长度/精度参数并统一大小写。
     *
     * @param type 类型名称
     * @return 规范化类型
     */
    public static String normalizeType(String type) {
        if (StringUtil.isBlank(type)) {
            return null;
        }
        String value = type.trim();
        int index = value.indexOf('(');
        if (index >= 0) {
            value = value.substring(0, index);
        }
        return value.replaceAll("\\s+", " ").trim().toUpperCase(Locale.ROOT);
    }

    /**
     * 判断字段是否为年份类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return 年份类型返回 {@code true}
     */
    public static boolean isYearType(DBDialect dialect, String type) {
        if (dialect == null || type == null) {
            return false;
        }
        return switch (dialect) {
            case H2, DERBY, HSQLDB, SQLITE, POSTGRESQL, KINGBASE, COCKROACHDB, OPENGAUSS, SQLSERVER, MONGODB, DUCKDB, CLICKHOUSE, IRIS, CRATEDB, QUESTDB, TDENGINE, HIVE, PHOENIX, TRINO, PRESTO, CASSANDRA -> false;
            default -> "YEAR".equals(normalizeType(type));
        };
    }

    /**
     * 判断字段是否为日期类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return 日期类型返回 {@code true}
     */
    public static boolean isDateType(DBDialect dialect, String type) {
        if (dialect == null || type == null || dialect == DBDialect.MONGODB) {
            return false;
        }
        if (dialect == DBDialect.SQLITE) {
            return contains(type, "DATE") && !isDateTimeType(dialect, type);
        }
        return "DATE".equals(normalizeType(type));
    }

    /**
     * 判断字段是否为日期时间类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return 日期时间类型返回 {@code true}
     */
    public static boolean isDateTimeType(DBDialect dialect, String type) {
        String normalized = normalizeType(type);
        if (dialect == null || normalized == null || dialect == DBDialect.MONGODB) {
            return false;
        }
        if (dialect == DBDialect.SQLITE) {
            return normalized.contains("DATETIME") || normalized.contains("TIMESTAMP");
        }
        return switch (dialect) {
            case H2, HSQLDB -> H2_DATE_TIME_TYPES.contains(normalized);
            case POSTGRESQL, KINGBASE, OPENGAUSS, COCKROACHDB -> POSTGRESQL_DATE_TIME_TYPES.contains(normalized);
            case SQLSERVER -> SQL_SERVER_DATE_TIME_TYPES.contains(normalized);
            case DB2, ORACLE -> normalized.startsWith("TIMESTAMP") || "DATETIME".equals(normalized);
            case FIREBIRD -> normalized.startsWith("TIMESTAMP") || "DATETIME".equals(normalized);
            case IRIS, DERBY, QUESTDB, HIVE -> normalized.startsWith("TIMESTAMP") || "DATETIME".equals(normalized);
            case TRINO, PRESTO -> normalized.startsWith("TIMESTAMP");
            case CASSANDRA -> normalized.startsWith("TIMESTAMP") || "DATE".equals(normalized);
            case ACCESS -> "TIMESTAMP".equals(normalized) || "DATETIME".equals(normalized);
            case DUCKDB -> normalized.startsWith("TIMESTAMP") || "DATETIME".equals(normalized);
            case CRATEDB -> normalized.startsWith("TIMESTAMP") || "DATETIME".equals(normalized);
            case PHOENIX -> normalized.startsWith("TIMESTAMP");
            case CLICKHOUSE -> normalized.startsWith("DATETIME") || normalized.startsWith("DATE");
            case TDENGINE -> "TIMESTAMP".equals(normalized);
            default -> "DATETIME".equals(normalized);
        };
    }

    /**
     * 判断字段是否为时间类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return 时间类型返回 {@code true}
     */
    public static boolean isTimeType(DBDialect dialect, String type) {
        String normalized = normalizeType(type);
        if (dialect == null || normalized == null || dialect == DBDialect.MONGODB) {
            return false;
        }
        if (dialect == DBDialect.SQLITE) {
            return normalized.contains("TIME") && !isDateTimeType(dialect, type);
        }
        return switch (dialect) {
            case H2, HSQLDB -> H2_TIME_TYPES.contains(normalized);
            case POSTGRESQL, KINGBASE, OPENGAUSS, COCKROACHDB -> POSTGRESQL_TIME_TYPES.contains(normalized);
            case DUCKDB, FIREBIRD, IRIS, DERBY -> normalized.startsWith("TIME") && !normalized.startsWith("TIMESTAMP");
            case CLICKHOUSE -> normalized.startsWith("TIME");
            case TDENGINE, HIVE -> false;
            default -> "TIME".equals(normalized);
        };
    }

    /**
     * 判断字段是否为几何类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return 几何类型返回 {@code true}
     */
    public static boolean isGeometryType(DBDialect dialect, String type) {
        return (dialect == DBDialect.H2
                || dialect == DBDialect.MYSQL
                || dialect == DBDialect.TDSQL
                || dialect == DBDialect.MARIADB
                || dialect == DBDialect.POLARDBX
                || dialect == DBDialect.TIDB
                || dialect == DBDialect.DOLT
                || dialect == DBDialect.GREATSQL
                || dialect == DBDialect.OCEANBASE)
                && "GEOMETRY".equals(normalizeType(type));
    }

    /**
     * 判断字段是否可为空。
     *
     * @param dialect  数据库方言
     * @param nullable 可为空状态
     * @return 可为空返回 {@code true}
     */
    public static boolean isNullable(DBDialect dialect, Boolean nullable) {
        if ((dialect == DBDialect.H2
                || dialect == DBDialect.SQLITE
                || dialect == DBDialect.DUCKDB
                || dialect == DBDialect.CLICKHOUSE
                || dialect == DBDialect.DERBY
                || dialect == DBDialect.HSQLDB
                || dialect == DBDialect.TDENGINE
                || dialect == DBDialect.HIVE
                || dialect == DBDialect.TRINO
                || dialect == DBDialect.PRESTO
                || dialect == DBDialect.CASSANDRA

        ) && nullable == null) {
            return true;
        }
        return BooleanUtil.isTrue(nullable);
    }

    /**
     * 判断字段是否为只读虚拟列。
     *
     * @param dialect          数据库方言
     * @param generated        是否生成列
     * @param generatedStorage 生成列存储方式
     * @param metadataVirtual  元数据虚拟列状态
     * @return 虚拟列返回 {@code true}
     */
    public static boolean isVirtual(DBDialect dialect, Boolean generated,
                                    String generatedStorage, Boolean metadataVirtual) {
        return switch (dialect) {
            case DAMENG -> BooleanUtil.isTrue(generated);
            case MYSQL, TDSQL, MARIADB, POLARDBX, TIDB, GREATSQL, OCEANBASE, DOLT -> BooleanUtil.isTrue(generated)
                    && "VIRTUAL".equalsIgnoreCase(StringUtil.blankToDefault(generatedStorage, "VIRTUAL"));
            default -> BooleanUtil.isTrue(metadataVirtual);
        };
    }

    /**
     * 判断字段类型是否按布尔值处理。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @param size    字段长度
     * @return 布尔类型返回 {@code true}
     */
    public static boolean supportBoolean(DBDialect dialect, String type, Integer size) {
        return DBColumnFieldManager.supportBoolean(dialect, type)
                || ((dialect == DBDialect.MYSQL || dialect == DBDialect.TDSQL || dialect == DBDialect.MARIADB || dialect == DBDialect.POLARDBX || dialect == DBDialect.TIDB || dialect == DBDialect.GREATSQL || dialect == DBDialect.OCEANBASE || dialect == DBDialect.DOLT)
                && "TINYINT".equals(normalizeType(type))
                && Objects.equals(Integer.valueOf(1), size));
    }

    /**
     * 判断字段是否为枚举类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return 枚举类型返回 {@code true}
     */
    public static boolean isEnumType(DBDialect dialect, String type) {
        return (dialect == DBDialect.MYSQL || dialect == DBDialect.TDSQL || dialect == DBDialect.MARIADB || dialect == DBDialect.POLARDBX || dialect == DBDialect.TIDB || dialect == DBDialect.GREATSQL || dialect == DBDialect.OCEANBASE || dialect == DBDialect.DOLT)
                && "ENUM".equals(normalizeType(type));
    }

    /**
     * 判断字段是否为集合类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return SET 类型返回 {@code true}
     */
    public static boolean isSetType(DBDialect dialect, String type) {
        return (dialect == DBDialect.MYSQL || dialect == DBDialect.TDSQL || dialect == DBDialect.MARIADB || dialect == DBDialect.POLARDBX || dialect == DBDialect.TIDB || dialect == DBDialect.GREATSQL || dialect == DBDialect.OCEANBASE || dialect == DBDialect.DOLT)
                && "SET".equals(normalizeType(type));
    }

    /**
     * 判断字段是否为 SQL Server rowversion 类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return rowversion 类型返回 {@code true}
     */
    public static boolean isRowVersion(DBDialect dialect, String type) {
        return dialect == DBDialect.SQLSERVER
                && StringUtil.equalsAnyIgnoreCase(normalizeType(type), "ROWVERSION", "TIMESTAMP");
    }

    /**
     * 判断字段是否为 BFILE 类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return BFILE 类型返回 {@code true}
     */
    public static boolean isBfile(DBDialect dialect, String type) {
        return (dialect == DBDialect.DB2 || dialect == DBDialect.ORACLE)
                && "BFILE".equals(normalizeType(type));
    }

    /**
     * 判断字段是否为 XML 类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return XML 类型返回 {@code true}
     */
    public static boolean isXmlType(DBDialect dialect, String type) {
        String normalized = normalizeType(type);
        if (dialect == DBDialect.DB2) {
            return StringUtil.equalsAnyIgnoreCase(normalized, "XML", "XMLTYPE");
        }
        return dialect == DBDialect.ORACLE && "XMLTYPE".equals(normalized);
    }

    /**
     * 判断字段是否为 COLLECTION 类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return XML 类型返回 {@code true}
     */
    public static boolean isCollectionType(DBDialect dialect, String type) {
        if (dialect == DBDialect.DB2 || dialect == DBDialect.ORACLE) {
            return StringUtil.equalsAnyIgnoreCase(type, "COLLECTION");
        }
        return false;
    }

    /**
     * 判断字段是否为 OBJECT 类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return XML 类型返回 {@code true}
     */
    public static boolean isObjectType(DBDialect dialect, String type) {
        if (dialect == DBDialect.DB2 || dialect == DBDialect.ORACLE) {
            return StringUtil.equalsAnyIgnoreCase(type, "OBJECT");
        }
        return false;
    }

    /**
     * 判断字段是否为 ANYDATA 类型。
     *
     * @param dialect 数据库方言
     * @param type    类型名称
     * @return ANYDATA 类型返回 {@code true}
     */
    public static boolean isAnyDataType(DBDialect dialect, String type) {
        return (dialect == DBDialect.DB2 || dialect == DBDialect.ORACLE)
                && "ANYDATA".equals(normalizeType(type));
    }

    /**
     * 判断自动递增类型是否为数据库原生 IDENTITY/SERIAL 类型。
     *
     * @param dialect 数据库方言
     * @param type    自动递增类型
     * @return IDENTITY/SERIAL 类型返回 {@code true}
     */
    public static boolean isIdentityAutoIncrementType(DBDialect dialect, String type) {
        String normalized = normalizeType(type);
        // Set.of 生成的不可变集合不接受 null 查询，未取到类型时直接判定为非 IDENTITY
        if (normalized == null) {
            return false;
        }
        if (dialect == DBDialect.POSTGRESQL || dialect == DBDialect.KINGBASE || dialect == DBDialect.COCKROACHDB || dialect == DBDialect.OPENGAUSS) {
            return POSTGRESQL_IDENTITY_TYPES.contains(normalized);
        }
        return "IDENTITY".equals(normalized);
    }

    /**
     * 判断是否操作
     *
     * @param type  类型
     * @param token 令牌
     * @return 是否满足条件
     */
    private static boolean contains(String type, String token) {
        String normalized = normalizeType(type);
        return normalized != null && normalized.contains(token);
    }

    /**
     * 获取主键列，优先返回自动递增列
     *
     * @param columns 参数
     * @return 主键列
     */
    public static DBColumn getPrimaryKey(DBColumns<?> columns) {
        DBColumn dbColumn = null;
        if (columns != null) {
            for (DBColumn column : columns) {
                if (column.isAutoIncrement()) {
                    dbColumn = column;
                    break;
                }
            }
            for (DBColumn column : columns.primaryKeys()) {
                return column;
            }
        }
        return dbColumn;
    }
}

package cn.oyzh.fx.db.util;

import cn.oyzh.fx.db.DBDialect;
import org.junit.Assert;
import org.junit.Test;

/**
 * 公共列类型判断测试。
 *
 * @author oyzh
 * @since 2026-12-01
 */
public class DBColumnUtilTest {

    /**
     * 判断是否应当解析Common日期时间Types
     */
    @Test
    public void shouldResolveCommonDateAndTimeTypes() {
        Assert.assertTrue(DBColumnUtil.isYearType(DBDialect.MYSQL, "YEAR"));
        Assert.assertFalse(DBColumnUtil.isYearType(DBDialect.POSTGRESQL, "YEAR"));

        Assert.assertTrue(DBColumnUtil.isDateType(DBDialect.ORACLE, "DATE"));
        Assert.assertTrue(DBColumnUtil.isDateTimeType(DBDialect.H2, "TIMESTAMP WITH TIME ZONE"));
        Assert.assertTrue(DBColumnUtil.isDateTimeType(DBDialect.POSTGRESQL, "TIMESTAMP(6) WITHOUT TIME ZONE"));
        Assert.assertTrue(DBColumnUtil.isDateTimeType(DBDialect.SQLSERVER, "DATETIME2"));
        Assert.assertTrue(DBColumnUtil.isTimeType(DBDialect.SQLSERVER, "TIME"));

        Assert.assertTrue(DBColumnUtil.isDateTimeType(DBDialect.SQLITE, "CUSTOM_DATETIME"));
        Assert.assertFalse(DBColumnUtil.isDateType(DBDialect.SQLITE, "DATETIME"));
        Assert.assertTrue(DBColumnUtil.isTimeType(DBDialect.SQLITE, "TIME_VALUE"));
        Assert.assertFalse(DBColumnUtil.isDateType(DBDialect.MONGODB, "date"));
    }

    /**
     * 判断是否应当解析DialectSpecificTypes
     */
    @Test
    public void shouldResolveDialectSpecificTypes() {
        Assert.assertTrue(DBColumnUtil.isEnumType(DBDialect.MYSQL, "ENUM('a','b')"));
        Assert.assertTrue(DBColumnUtil.isSetType(DBDialect.MARIADB, "SET('a','b')"));
        Assert.assertTrue(DBColumnUtil.isGeometryType(DBDialect.MYSQL, "GEOMETRY"));
        Assert.assertTrue(DBColumnUtil.isGeometryType(DBDialect.H2, "GEOMETRY"));
        Assert.assertTrue(DBColumnUtil.supportBoolean(DBDialect.MYSQL, "TINYINT", 1));
        Assert.assertFalse(DBColumnUtil.supportBoolean(DBDialect.MYSQL, "TINYINT", 2));

        Assert.assertTrue(DBColumnUtil.isRowVersion(DBDialect.SQLSERVER, "ROWVERSION"));
        Assert.assertTrue(DBColumnUtil.isBfile(DBDialect.ORACLE, "BFILE"));
        Assert.assertTrue(DBColumnUtil.isXmlType(DBDialect.DB2, "XML"));
        Assert.assertTrue(DBColumnUtil.isXmlType(DBDialect.ORACLE, "XMLTYPE"));
        Assert.assertTrue(DBColumnUtil.isAnyDataType(DBDialect.DB2, "ANYDATA"));
    }

    /**
     * 判断是否应当解析IdentityTypes
     */
    @Test
    public void shouldResolveIdentityTypes() {
        Assert.assertTrue(DBColumnUtil.isIdentityAutoIncrementType(DBDialect.MYSQL, "IDENTITY"));
        Assert.assertTrue(DBColumnUtil.isIdentityAutoIncrementType(DBDialect.POSTGRESQL, "BIGSERIAL"));
        Assert.assertTrue(DBColumnUtil.isIdentityAutoIncrementType(DBDialect.POSTGRESQL, "GENERATED"));
        Assert.assertFalse(DBColumnUtil.isIdentityAutoIncrementType(DBDialect.POSTGRESQL, "OTHER"));
    }

    /**
     * 判断是否应当解析NullableVirtualBehavior
     */
    @Test
    public void shouldResolveNullableAndVirtualBehavior() {
        Assert.assertTrue(DBColumnUtil.isNullable(DBDialect.H2, null));
        Assert.assertTrue(DBColumnUtil.isNullable(DBDialect.SQLITE, null));
        Assert.assertFalse(DBColumnUtil.isNullable(DBDialect.MYSQL, null));

        Assert.assertTrue(DBColumnUtil.isVirtual(DBDialect.DAMENG, true, null, false));
        Assert.assertTrue(DBColumnUtil.isVirtual(DBDialect.MYSQL, true, "VIRTUAL", false));
        Assert.assertFalse(DBColumnUtil.isVirtual(DBDialect.MYSQL, true, "STORED", false));
        Assert.assertTrue(DBColumnUtil.isVirtual(DBDialect.ORACLE, false, null, true));
    }
}

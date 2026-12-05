package cn.oyzh.fx.db.sql;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DB2 LUW 分页 SQL 生成器。
 *
 * <p>DB2 9.7 及以上支持 {@code OFFSET n ROWS FETCH NEXT m ROWS ONLY}；
 * 旧版本回退到 {@code ROW_NUMBER()} 包装查询。常量分页值来自 long 类型，
 * 不存在字符串拼接注入；同时提供占位符形式供调用方绑定参数。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public final class DBDb2Pagination {

    /** ROW_NUMBER 回退分页使用的别名。 */
    public static final String ROW_NUMBER_ALIAS = "EASYSHELL_ROW_NUMBER";

    private static final Pattern VERSION = Pattern.compile("(\\d+)\\.(\\d+)");

    /**
     * 构造DBDb2Pagination实例
     */
    private DBDb2Pagination() {
    }

    /**
     * 判断服务端版本是否支持 OFFSET/FETCH。
     *
     * @param productVersion 服务端版本
     * @return 是否支持，未知版本按支持处理
     */
    public static boolean supportsOffsetFetch(String productVersion) {
        if (productVersion == null || productVersion.isBlank()) {
            return true;
        }
        Matcher matcher = VERSION.matcher(productVersion);
        if (!matcher.find()) {
            return true;
        }
        int major = Integer.parseInt(matcher.group(1));
        int minor = Integer.parseInt(matcher.group(2));
        return major > 9 || (major == 9 && minor >= 7);
    }

    /**
     * 生成 DB2 分页 SQL（数值为 long，安全内联）。
     *
     * @param sql            原始查询
     * @param offset         跳过行数
     * @param limit          返回行数
     * @param productVersion 服务端版本
     * @return 分页 SQL
     */
    public static String paginate(String sql, long offset, long limit, String productVersion) {
        long safeOffset = Math.max(0, offset);
        long safeLimit = Math.max(0, limit);
        if (supportsOffsetFetch(productVersion)) {
            return sql + " OFFSET " + safeOffset + " ROWS FETCH NEXT " + safeLimit + " ROWS ONLY";
        }
        long end = safeOffset + safeLimit;
        return "SELECT * FROM (SELECT ROW_NUMBER() OVER () AS \"" + ROW_NUMBER_ALIAS
                + "\", T.* FROM (" + sql + ") AS T) AS R WHERE \"" + ROW_NUMBER_ALIAS
                + "\" > " + safeOffset + " AND \"" + ROW_NUMBER_ALIAS + "\" <= " + end;
    }

    /**
     * 生成带绑定参数的 DB2 分页 SQL。
     *
     * @param sql            原始查询
     * @param productVersion 服务端版本
     * @return 分页 SQL，含两个 {@code ?} 占位符
     */
    public static String paginateWithParameters(String sql, String productVersion) {
        if (supportsOffsetFetch(productVersion)) {
            return sql + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        }
        return "SELECT * FROM (SELECT ROW_NUMBER() OVER () AS \"" + ROW_NUMBER_ALIAS
                + "\", T.* FROM (" + sql + ") AS T) AS R WHERE \"" + ROW_NUMBER_ALIAS
                + "\" > ? AND \"" + ROW_NUMBER_ALIAS + "\" <= ?";
    }

    /**
     * 获取分页参数值。
     *
     * @param offset 跳过行数
     * @param limit  返回行数
     * @return 绑定参数数组
     */
    public static Object[] parameterValues(long offset, long limit) {
        return new Object[]{Math.max(0, offset), Math.max(0, limit)};
    }

    /**
     * 获取 ROW_NUMBER 回退分页的绑定参数值。
     *
     * @param offset 跳过行数
     * @param limit  返回行数
     * @return 绑定参数数组
     */
    public static Object[] fallbackParameterValues(long offset, long limit) {
        long safeOffset = Math.max(0, offset);
        return new Object[]{safeOffset, safeOffset + Math.max(0, limit)};
    }
}

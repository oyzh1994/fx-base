package cn.oyzh.fx.db.query;

import cn.oyzh.common.util.StringUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 从单表查询中恢复结果来源。
 * <p>
 * JDBC 元数据并不总会返回结果字段所属的表和模式。查询结果编辑依赖这些信息生成
 * UPDATE/DELETE，因此在元数据缺失时从 FROM 子句恢复来源。
 *
 * @param schema 模式或数据库
 * @param name   表或视图
 *
 * @author oyzh
 * @since 2026-12-01
 */
public record DBQuerySource(String schema, String name) {

    private static final String IDENTIFIER =
            "(?:\"(?:[^\"]|\"\")*+\"|`(?:[^`]|``)*+`|\\[(?:[^\\]]|\\]\\])*+\\]"
                    + "|[\\p{L}_][\\p{L}\\p{N}_$#]*)";

    private static final Pattern SOURCE_NAME = Pattern.compile(
            "(" + IDENTIFIER + ")(?:\\s*\\.\\s*(" + IDENTIFIER + "))?"
                    + "(?:\\s*\\.\\s*(" + IDENTIFIER + "))?",
            Pattern.CASE_INSENSITIVE);

    /**
     * 解析查询来源。
     *
     * @param sql           SQL
     * @param defaultSchema 默认模式或数据库
     * @return 来源，无法解析时返回 null
     */
    public static DBQuerySource parse(String sql, String defaultSchema) {
        if (StringUtil.isBlank(sql)) {
            return null;
        }
        String content = sql.strip();
        int select = skipLeadingIgnored(content);
        if (!startsWithKeyword(content, select, "SELECT")) {
            return null;
        }
        int from = findTopLevelKeyword(content, "FROM", 0);
        if (from < 0) {
            return null;
        }
        int sourceStart = skipSpaces(content, from + "FROM".length());
        Matcher matcher = SOURCE_NAME.matcher(content);
        matcher.region(sourceStart, content.length());
        if (!matcher.lookingAt()) {
            return null;
        }
        int afterSource = skipSpaces(content, matcher.end());
        if (afterSource < content.length() && content.charAt(afterSource) == '(') {
            return null;
        }
        int clauseEnd = findFromClauseEnd(content, afterSource);
        if (hasSourceSeparator(content, afterSource, clauseEnd)
                || hasTopLevelKeyword(content, "UNION", sourceStart, content.length())
                || hasTopLevelKeyword(content, "EXCEPT", sourceStart, content.length())
                || hasTopLevelKeyword(content, "INTERSECT", sourceStart, content.length())) {
            return null;
        }
        String third = matcher.group(3);
        String second = matcher.group(2);
        String first = matcher.group(1);
        if (StringUtil.isNotBlank(third)) {
            return new DBQuerySource(unquote(second), unquote(third));
        }
        if (StringUtil.isNotBlank(second)) {
            return new DBQuerySource(unquote(first), unquote(second));
        }
        return new DBQuerySource(defaultSchema, unquote(first));
    }

    /**
     * 查找顶层关键字。
     *
     * @param content SQL
     * @param keyword 关键字
     * @param start   起点
     * @return 位置，未找到时返回 -1
     */
    private static int findTopLevelKeyword(String content, String keyword, int start) {
        return findTopLevelKeyword(content, keyword, start, content.length());
    }

    /**
     * 在指定范围内查找顶层关键字。
     *
     * @param content SQL
     * @param keyword 关键字
     * @param start   起点
     * @param end     终点
     * @return 位置，未找到时返回 -1
     */
    private static int findTopLevelKeyword(String content, String keyword,
                                           int start, int end) {
        int depth = 0;
        for (int index = start; index < end; index++) {
            int ignoredEnd = skipIgnored(content, index, end);
            if (ignoredEnd > index) {
                index = ignoredEnd - 1;
                continue;
            }
            char value = content.charAt(index);
            if (value == '(') {
                depth++;
            } else if (value == ')') {
                depth = Math.max(0, depth - 1);
            } else if (depth == 0 && startsWithKeyword(content, index, keyword)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 是否包含顶层关键字。
     *
     * @param content 参数
     * @param keyword 参数
     * @param start 参数
     * @param end 参数
     */
    private static boolean hasTopLevelKeyword(String content, String keyword,
                                              int start, int end) {
        return findTopLevelKeyword(content, keyword, start, end) >= 0;
    }

    /**
     * 查找 FROM 子句终点。
     *
     * @param content 参数
     * @param start 参数
     */
    private static int findFromClauseEnd(String content, int start) {
        String[] keywords = {"WHERE", "GROUP", "HAVING", "ORDER", "RETURNING",
                "LIMIT", "OFFSET", "FETCH", "UNION", "EXCEPT", "INTERSECT", "QUALIFY"};
        int result = content.length();
        for (String keyword : keywords) {
            int index = findTopLevelKeyword(content, keyword, start);
            if (index >= 0 && index < result) {
                result = index;
            }
        }
        int semicolon = findTopLevelChar(content, ';', start, result);
        return semicolon >= 0 ? semicolon : result;
    }

    /**
     * FROM 子句是否包含多表、JOIN 或表函数。
     *
     * @param content 参数
     * @param start 参数
     * @param end 参数
     */
    private static boolean hasSourceSeparator(String content, int start, int end) {
        return findTopLevelChar(content, ',', start, end) >= 0
                || hasTopLevelKeyword(content, "JOIN", start, end)
                || hasTopLevelKeyword(content, "APPLY", start, end)
                || hasTopLevelKeyword(content, "PIVOT", start, end)
                || hasTopLevelKeyword(content, "UNPIVOT", start, end);
    }

    /**
     * 查找顶层字符。
     *
     * @param content 参数
     * @param target 目标
     * @param start 参数
     * @param end 参数
     */
    private static int findTopLevelChar(String content, char target, int start, int end) {
        int depth = 0;
        for (int index = start; index < end; index++) {
            int ignoredEnd = skipIgnored(content, index, end);
            if (ignoredEnd > index) {
                index = ignoredEnd - 1;
                continue;
            }
            char value = content.charAt(index);
            if (value == '(') {
                depth++;
            } else if (value == ')') {
                depth = Math.max(0, depth - 1);
            } else if (depth == 0 && value == target) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 跳过字符串、引用标识符和注释。
     *
     * @param content 参数
     * @param start 参数
     * @param end 参数
     */
    private static int skipIgnored(String content, int start, int end) {
        char first = content.charAt(start);
        if (first == '\'' || first == '"' || first == '`') {
            for (int index = start + 1; index < end; index++) {
                if (content.charAt(index) == '\\' && index + 1 < end) {
                    index++;
                    continue;
                }
                if (content.charAt(index) == first) {
                    if (index + 1 < end && content.charAt(index + 1) == first) {
                        index++;
                    } else {
                        return index + 1;
                    }
                }
            }
            return end;
        }
        if (first == '[') {
            for (int index = start + 1; index < end; index++) {
                if (content.charAt(index) == ']') {
                    if (index + 1 < end && content.charAt(index + 1) == ']') {
                        index++;
                    } else {
                        return index + 1;
                    }
                }
            }
            return end;
        }
        if (first == '-' && start + 1 < end && content.charAt(start + 1) == '-') {
            int index = start + 2;
            while (index < end && content.charAt(index) != '\n') {
                index++;
            }
            return index;
        }
        if (first == '/' && start + 1 < end && content.charAt(start + 1) == '*') {
            int index = start + 2;
            while (index + 1 < end
                    && !(content.charAt(index) == '*' && content.charAt(index + 1) == '/')) {
                index++;
            }
            return Math.min(end, index + 2);
        }
        return start;
    }

    /**
     * 判断是否startsKeyword
     *
     * @param content 参数
     * @param start 参数
     * @param keyword 参数
     * @return 是否满足条件
     */
    private static boolean startsWithKeyword(String content, int start, String keyword) {
        int end = start + keyword.length();
        if (end > content.length()
                || !content.regionMatches(true, start, keyword, 0, keyword.length())) {
            return false;
        }
        return (start == 0 || !isIdentifierPart(content.charAt(start - 1)))
                && (end == content.length() || !isIdentifierPart(content.charAt(end)));
    }

    /**
     * 判断是否为IdentifierPart
     *
     * @param value 值
     * @return 是否满足条件
     */
    private static boolean isIdentifierPart(char value) {
        return Character.isLetterOrDigit(value) || value == '_' || value == '$' || value == '#';
    }

    /**
     * 获取skipSpaces
     *
     * @param content 参数
     * @param start 参数
     * @return 处理结果
     */
    private static int skipSpaces(String content, int start) {
        int index = start;
        while (index < content.length() && Character.isWhitespace(content.charAt(index))) {
            index++;
        }
        return index;
    }

    /**
     * 获取skipLeadingIgnored
     *
     * @param content 参数
     * @return 处理结果
     */
    private static int skipLeadingIgnored(String content) {
        int index = 0;
        while (index < content.length()) {
            index = skipSpaces(content, index);
            int ignoredEnd = skipIgnored(content, index, content.length());
            if (ignoredEnd <= index) {
                return index;
            }
            index = ignoredEnd;
        }
        return index;
    }

    /**
     * 去除标识符引号。
     *
     * @param value 标识符
     * @return 名称
     */
    private static String unquote(String value) {
        String result = value.trim();
        if (result.length() < 2) {
            return result;
        }
        char first = result.charAt(0);
        char last = result.charAt(result.length() - 1);
        if ((first == '"' && last == '"') || (first == '`' && last == '`')) {
            char quote = first;
            return result.substring(1, result.length() - 1)
                    .replace(String.valueOf(quote).repeat(2), String.valueOf(quote));
        }
        if (first == '[' && last == ']') {
            return result.substring(1, result.length() - 1).replace("]]", "]");
        }
        return result;
    }
}

package cn.oyzh.fx.db.util;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBScopeLevel;

import java.util.List;

/**
 * 终端工具类
 *
 * @author oyzh
 * @since 2026-10-19
 */
public class DBTerminalUtil {
    /**
     * 私有构造，禁止实例化
     */
    private DBTerminalUtil() {
    }

    /**
     * 修正参数
     *
     * @param arg 参数
     * @return 结果
     */
    public static String fixArg(String arg) {
        arg = arg.trim();
        if (arg.endsWith(";")) {
            arg = arg.substring(0, arg.length() - 1).trim();
        }
        return arg;
    }

    /**
     * 解析 {@code use} 命令的目标所属层级
     * <p>
     * 库与模式是两个独立维度，同名写入会让连接去打开一个以模式命名的库
     * （SQL Server 直接报 «Cannot open database»）。因此先按真实对象判定：
     * 命中库列表即库维度，命中模式列表即模式维度。两个列表都为空说明该方言取不到元数据，
     * 此时退回方言声明的单参层级（{@link cn.oyzh.fx.db.DBDialect#scopeLevel()}）。
     * 名称匹配不区分大小写：SQL Server、MySQL 等按设置视为同一对象，输入 {@code DBO} 与
     * {@code dbo} 应当等效。
     *
     * @param name      目标名称
     * @param databases 库名称列表
     * @param schemas   模式名称列表
     * @param fallback  方言声明的单参层级，可为空
     * @return 目标所属层级；名称无效时返回 {@code null}
     */
    public static DBScopeLevel resolveScope(String name, List<String> databases, List<String> schemas,
                                            DBScopeLevel fallback) {
        if (StringUtil.isBlank(name)) {
            return null;
        }
        if (containsIgnoreCase(databases, name)) {
            return DBScopeLevel.DATABASE;
        }
        if (containsIgnoreCase(schemas, name)) {
            return DBScopeLevel.SCHEMA;
        }
        boolean noMetadata = CollectionUtil.isEmpty(databases) && CollectionUtil.isEmpty(schemas);
        return noMetadata ? fallback : null;
    }

    /**
     * 判断名称列表中是否包含目标名称（忽略大小写）
     *
     * @param names 名称列表
     * @param name  目标名称
     * @return 结果
     */
    private static boolean containsIgnoreCase(List<String> names, String name) {
        if (CollectionUtil.isEmpty(names)) {
            return false;
        }
        for (String item : names) {
            if (item != null && item.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}

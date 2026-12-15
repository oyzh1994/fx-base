package cn.oyzh.fx.db.generator;

import cn.oyzh.common.util.ClassUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.param.DBViewCreateParam;

import java.util.List;

/**
 * 视图创建SQL生成器基类
 *
 * @author oyzh
 * @since 2026-12-16
 */
public abstract class DBViewCreateSqlGenerator extends DBSqlGeneratorBase<DBViewCreateParam<?>> {

    public DBViewCreateSqlGenerator(DBDialect dialect) {
        super(dialect);
    }

    /**
     * 生成SQL列表
     *
     * @param param 创建参数
     * @return SQL列表
     */
    public static List<String> generateSql(DBViewCreateParam<?> param, Class<? extends DBViewCreateSqlGenerator> clazz) {
        DBViewCreateSqlGenerator generator = ClassUtil.newInstance(clazz);
        return generator.generate(param);
    }

    /**
     * 生成单条SQL
     *
     * @param param 创建参数
     * @return SQL语句
     */
    public static String generateSqlSingle(DBViewCreateParam<?> param, Class<? extends DBViewCreateSqlGenerator> clazz) {
        DBViewCreateSqlGenerator generator = ClassUtil.newInstance(clazz);
        return generator.generateSingle(param);
    }
}

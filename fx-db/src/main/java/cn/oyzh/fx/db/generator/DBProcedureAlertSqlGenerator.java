package cn.oyzh.fx.db.generator;

import cn.oyzh.common.util.ClassUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.param.DBProcedureAlertParam;

import java.util.List;

/**
 * 存储过程修改SQL生成器基类
 *
 * @author oyzh
 * @since 2026-12-16
 */
public abstract class DBProcedureAlertSqlGenerator extends DBSqlGeneratorBase<DBProcedureAlertParam<?>> {

    public DBProcedureAlertSqlGenerator(DBDialect dialect) {
        super(dialect);
    }

    /**
     * 生成SQL列表
     *
     * @param param 修改参数
     * @return SQL列表
     */
    public static List<String> generateSql(DBProcedureAlertParam<?> param, Class<? extends DBProcedureAlertSqlGenerator> clazz) {
        DBProcedureAlertSqlGenerator generator = ClassUtil.newInstance(clazz);
        return generator.generate(param);
    }

    /**
     * 生成单条SQL
     *
     * @param param 修改参数
     * @return SQL语句
     */
    public static String generateSqlSingle(DBProcedureAlertParam<?> param, Class<? extends DBProcedureAlertSqlGenerator> clazz) {
        DBProcedureAlertSqlGenerator generator = ClassUtil.newInstance(clazz);
        return generator.generateSingle(param);
    }
}

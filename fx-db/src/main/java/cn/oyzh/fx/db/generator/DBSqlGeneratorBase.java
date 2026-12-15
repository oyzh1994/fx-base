package cn.oyzh.fx.db.generator;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.DBScope;

import java.util.List;

/**
 * MariaDB修改存储过程SQL生成器
 *
 * @author oyzh
 * @since 2026-08-28
 */
public abstract class DBSqlGeneratorBase<P extends DBScope> extends DBSqlGenerator {

    public DBSqlGeneratorBase(DBDialect dialect) {
        super(dialect);
    }

    /**
     * 生成SQL片段
     *
     * @param param 修改存储过程参数
     */
    protected abstract void generateInner(P param) ;

    /**
     * 生成SQL列表
     *
     * @param param 修改存储过程参数
     * @return SQL列表
     */
    public List<String> generate(P param) {
        this.generateInner(param);
        return this.buildSql();
    }

    /**
     * 生成单条SQL
     *
     * @param param 修改存储过程参数
     * @return SQL语句
     */
    public String generateSingle(P param) {
        this.generateInner(param);
        return this.buildSqlSingle();
    }
}

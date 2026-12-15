package cn.oyzh.fx.db.generator;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDialectObject;

import java.util.ArrayList;
import java.util.List;

/**
 * SQL生成器基类，负责收集与拼接SQL语句
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DBSqlGenerator implements DBDialectObject {

    /**
     * SQL列表
     */
    protected final List<String> sqlList = new ArrayList<>();

    /**
     * SQL构建器
     */
    protected final StringBuilder sqlBuilder = new StringBuilder();

    /**
     * 方言
     */
    private final DBDialect dialect;

    public DBSqlGenerator(DBDialect dialect) {
        this.dialect = dialect;
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }

    /**
     * 构建SQL列表，并将构建器中的内容置于列表首位
     *
     * @return SQL列表
     */
    protected List<String> buildSql() {
        if (StringUtil.isNotEmpty(this.sqlBuilder)) {
            this.sqlList.addFirst(this.sqlBuilder.toString().trim());
        }
        return this.sqlList;
    }

    /**
     * 构建单条SQL，将构建器内容与列表中已有的SQL拼接
     *
     * @return 单条SQL
     */
    protected String buildSqlSingle() {
        StringBuilder builder = new StringBuilder();
        if (StringUtil.isNotEmpty(this.sqlBuilder)) {
            builder.append(this.sqlBuilder.toString().trim());
        }
        for (String sql : this.sqlList) {
            builder.append("\n").append(sql);
        }
        return builder.toString().trim();
    }
}


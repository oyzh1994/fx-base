package cn.oyzh.fx.db;

import cn.oyzh.common.util.StringUtil;

/**
 *
 * @author oyzh
 * @since 2026-12-04
 */
public class DBScopeBase implements DBScope{

    /**
     * 库名称
     */
    private String dbName;

    /**
     * 模式名称
     */
    private String schema;

    /**
     * 构造DBScopeBase实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBScopeBase(String dbName, String schema) {
        this.dbName = dbName;
        this.schema = schema;
    }

    @Override
    public String getDbName() {
        return this.dbName;
    }

    @Override
    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    @Override
    public String getSchema() {
        return this.schema;
    }

    @Override
    public void setSchema(String schema) {
        this.schema = schema;
    }

    /**
     * 获取作用域名称（库名称或模式名称）
     *
     * @return 作用域名称
     */
    public String getScope() {
        return StringUtil.isBlank(this.schema) ? this.dbName : this.schema;
    }
}

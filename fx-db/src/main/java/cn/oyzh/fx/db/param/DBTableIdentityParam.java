package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 自增开关参数
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DBTableIdentityParam extends DBScopeBase {

    /**
     * 表名称
     */
    private String table;

    /**
     * 是否启用自增
     */
    private boolean enabled;

    /**
     * 构造自增开关参数
     *
     * @param dbName  数据库名称
     * @param schema  模式名称
     * @param table   表名称
     * @param enabled 是否启用
     */
    public DBTableIdentityParam(String dbName, String schema, String table, boolean enabled) {
        super(dbName, schema);
        this.table = table;
        this.enabled = enabled;
    }

    public String getTable() {
        return this.table;
    }

    public boolean isEnabled() {
        return this.enabled;
    }
}

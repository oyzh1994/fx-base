package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 视图查询参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBViewSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 视图名称
     */
    private String viewName;

    /**
     * 构造视图查询参数
     *
     * @param viewName 视图名称
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBViewSelectParam(String dbName, String schema, String viewName) {
        super(dbName, schema);
        this.viewName = viewName;
    }

    /**
     * 获取是否查询完整信息
     *
     * @return 是否查询完整信息
     */
    public boolean isFull() {
        return this.full;
    }

    /**
     * 设置是否查询完整信息
     *
     * @param full 是否查询完整信息
     */
    public void setFull(boolean full) {
        this.full = full;
    }

    /**
     * 获取视图名称
     *
     * @return 视图名称
     */
    public String getViewName() {
        return this.viewName;
    }

    /**
     * 设置视图名称
     *
     * @param viewName 视图名称
     */
    public void setViewName(String viewName) {
        this.viewName = viewName;
    }
}

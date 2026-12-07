package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * Object
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DBObjectParam extends DBScopeBase {

    /**
     * name
     */
    private String name;

    /**
     * objectType
     */
    private String objectType;

    /**
     * cascade
     */
    private boolean cascade;

    /**
     * 构造参数
     */
    public DBObjectParam(String dbName, String schema, String name, String objectType, boolean cascade) {
        super(dbName, schema);
        this.name = name;
        this.objectType = objectType;
        this.cascade = cascade;
    }

    /**
     * 获取name
     *
     * @return name
     */
    public String getName() {
        return this.name;
    }

    /**
     * 设置name
     *
     * @param name name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取objectType
     *
     * @return objectType
     */
    public String getObjectType() {
        return this.objectType;
    }

    /**
     * 设置objectType
     *
     * @param objectType objectType
     */
    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    /**
     * 获取cascade
     *
     * @return cascade
     */
    public boolean isCascade() {
        return this.cascade;
    }

    /**
     * 设置cascade
     *
     * @param cascade cascade
     */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }
}

package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * Clone
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DBCloneParam extends DBScopeBase {

    /**
     * name
     */
    private String name;

    /**
     * newName
     */
    private String newName;

    /**
     * includeRecord
     */
    private boolean includeRecord;

    /**
     * 构造参数
     */
    public DBCloneParam(String dbName, String schema, String name, String newName, boolean includeRecord) {
        super(dbName, schema);
        this.name = name;
        this.newName = newName;
        this.includeRecord = includeRecord;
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
     * 获取newName
     *
     * @return newName
     */
    public String getNewName() {
        return this.newName;
    }

    /**
     * 设置newName
     *
     * @param newName newName
     */
    public void setNewName(String newName) {
        this.newName = newName;
    }

    /**
     * 获取includeRecord
     *
     * @return includeRecord
     */
    public boolean isIncludeRecord() {
        return this.includeRecord;
    }

    /**
     * 设置includeRecord
     *
     * @param includeRecord includeRecord
     */
    public void setIncludeRecord(boolean includeRecord) {
        this.includeRecord = includeRecord;
    }
}

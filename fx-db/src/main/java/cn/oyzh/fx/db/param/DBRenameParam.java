package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * Rename
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DBRenameParam extends DBScopeBase {

    /**
     * name
     */
    private String name;

    /**
     * newName
     */
    private String newName;

    /**
     * 具体名称（DB2 的 SPECIFICNAME，用于重载例程精确定位；其他方言为空）
     */
    private String specificName;

    /**
     * 构造参数
     */
    public DBRenameParam(String dbName, String schema, String name, String newName) {
        super(dbName, schema);
        this.name = name;
        this.newName = newName;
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
     * 获取具体名称。
     *
     * @return 具体名称
     */
    public String getSpecificName() {
        return this.specificName;
    }

    /**
     * 设置具体名称。
     *
     * @param specificName 具体名称
     */
    public void setSpecificName(String specificName) {
        this.specificName = specificName;
    }
}

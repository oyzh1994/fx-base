package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 类型查询参数
 * <p>各数据库统一使用此参数查询自定义类型列表，库名称与模式名称同时保留，由各数据库按需取用。
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBTypeSelectParam extends DBScopeBase {

    /**
     * 类型名称，为空表示查询全部
     */
    private String typeName;

    /**
     * 构造类型查询参数
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBTypeSelectParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 构造类型查询参数
     *
     * @param typeName 类型名称，为空表示查询全部
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBTypeSelectParam(String dbName, String schema, String typeName) {
        super(dbName, schema);
        this.typeName = typeName;
    }

    /**
     * 获取类型名称
     *
     * @return 类型名称
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 设置类型名称
     *
     * @param typeName 类型名称
     */
    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}

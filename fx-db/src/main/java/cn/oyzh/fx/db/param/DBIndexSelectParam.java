package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * 索引查询参数
 * <p>各数据库统一使用此参数查询索引列表，库名称与模式名称同时保留，由各数据库按需取用。
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBIndexSelectParam extends DBScopeBase {

    /**
     * 是否查询完整信息
     */
    private boolean full;

    /**
     * 索引名称，为空表示查询全部
     */
    private String indexName;

    /**
     * 表名称，为空表示查询作用域下全部表的索引
     */
    private String tableName;

    /**
     * 构造索引查询参数
     *
     * @param indexName 索引名称，为空表示查询全部
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBIndexSelectParam(String dbName, String schema, String indexName) {
        super(dbName,schema);
        this.indexName = indexName;
    }

    /**
     * 获取表名称
     *
     * @return 表名称
     */
    public String getTableName() {
        return this.tableName;
    }

    /**
     * 设置表名称
     *
     * @param tableName 表名称
     */
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    /**
     * 获取索引名称
     *
     * @return 索引名称
     */
    public String getIndexName() {
        return this.indexName;
    }

    /**
     * 设置索引名称
     *
     * @param indexName 索引名称
     */
    public void setIndexName(String indexName) {
        this.indexName = indexName;
    }

    /**
     * 判断是否为Full
     *
     * @return 是否满足条件
     */
    public boolean isFull() {
        return full;
    }

    /**
     * 设置Full
     *
     * @param full 参数
     */
    public void setFull(boolean full) {
        this.full = full;
    }
}

package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.record.DBRecordFilter;
import cn.oyzh.fx.db.record.DBRecordPrimaryKey;

import java.util.List;

/**
 * 记录查询参数
 * <p>各数据库统一使用此参数查询记录列表，库名称与模式名称同时保留，由各数据库按需取用。
 *
 * @param <C> 字段类型
 * @param <K> 主键类型
 * @author oyzh
 * @since 2026-12-03
 */
public class DBRecordSelectParam<C extends DBColumn, K extends DBRecordPrimaryKey<?>> extends DBScopeBase {

    /**
     * 起始位置
     */
    private Long start;

    /**
     * 查询条数
     */
    private Long limit;

    /**
     * 表或集合名称
     */
    private String tableName;

    /**
     * 是否只读
     */
    private boolean readonly;

    /**
     * 字段列表
     */
    private List<C> columns;

    /**
     * 过滤条件列表
     */
    private List<? extends DBRecordFilter> filters;

    /**
     * 主键
     */
    private K primaryKey;

    /**
     * 构造记录查询参数
     *
     * @param tableName 表或集合名称
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBRecordSelectParam(String dbName, String schema, String tableName) {
        super(dbName, schema);
        this.tableName = tableName;
    }

    /**
     * 构造DBRecordSelectParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBRecordSelectParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 是否包含分页条件
     *
     * @return 是否包含分页条件
     */
    public boolean hasPageControl() {
        return this.start != null && this.limit != null;
    }

    /**
     * 获取起始位置
     *
     * @return 起始位置
     */
    public Long getStart() {
        return this.start;
    }

    /**
     * 设置起始位置
     *
     * @param start 起始位置
     */
    public void setStart(Long start) {
        this.start = start;
    }

    /**
     * 获取查询条数
     *
     * @return 查询条数
     */
    public Long getLimit() {
        return this.limit;
    }

    /**
     * 设置查询条数
     *
     * @param limit 查询条数
     */
    public void setLimit(Long limit) {
        this.limit = limit;
    }

    /**
     * 获取表或集合名称
     *
     * @return 表或集合名称
     */
    public String getTableName() {
        return this.tableName;
    }

    /**
     * 设置表或集合名称
     *
     * @param tableName 表或集合名称
     */
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    /**
     * 获取集合名称，语义等同于表名称
     *
     * @return 集合名称
     */
    public String getCollectionName() {
        return this.tableName;
    }

    /**
     * 设置集合名称，语义等同于表名称
     *
     * @param collectionName 集合名称
     */
    public void setCollectionName(String collectionName) {
        this.tableName = collectionName;
    }

    /**
     * 是否只读
     *
     * @return 是否只读
     */
    public boolean isReadonly() {
        return this.readonly;
    }

    /**
     * 设置是否只读
     *
     * @param readonly 是否只读
     */
    public void setReadonly(boolean readonly) {
        this.readonly = readonly;
    }

    /**
     * 获取字段列表
     *
     * @return 字段列表
     */
    public List<C> getColumns() {
        return this.columns;
    }

    /**
     * 获取字段列表
     *
     * @param <T> 泛型类型
     * @return 字段列表
     */
    public <T extends DBColumn> List<T> columns() {
        return (List<T>) this.columns;
    }

    /**
     * 设置字段列表
     *
     * @param columns 字段列表
     */
    public void columns(List<? extends DBColumn> columns) {
        this.columns = (List<C>) columns;
    }

    /**
     * 设置字段列表
     *
     * @param columns 字段列表
     */
    public void setColumns(List<C> columns) {
        this.columns = columns;
    }

    /**
     * 获取过滤条件列表
     *
     * @param <F> 过滤条件类型
     * @return 过滤条件列表
     */
    @SuppressWarnings("unchecked")
    public <F extends DBRecordFilter> List<F> getFilters() {
        return (List<F>) this.filters;
    }

    /**
     * 设置过滤条件列表
     *
     * @param filters 过滤条件列表
     */
    public void setFilters(List<? extends DBRecordFilter> filters) {
        this.filters = filters;
    }

    /**
     * 获取主键
     *
     * @return 主键
     */
    public K getPrimaryKey() {
        return this.primaryKey;
    }

    /**
     * 获取记录主键
     *
     * @param <T> 泛型类型
     * @return 记录主键
     */
    public <T extends DBRecordPrimaryKey<?>>T primaryKey() {
        return (T) this.primaryKey;
    }

    /**
     * 设置主键
     *
     * @param primaryKey 主键
     */
    public void setPrimaryKey(K primaryKey) {
        this.primaryKey = primaryKey;
    }
}

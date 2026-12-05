package cn.oyzh.fx.db.record;

import cn.oyzh.fx.db.column.DBColumn;

import java.util.Objects;

/**
 * Db2记录主键
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBRecordPrimaryKey<C extends DBColumn> {

    /**
     * 当前数据
     */
    protected Object data;

    /**
     * 字段
     */
    protected C column;

    /**
     * 字段名称，无字段对象时使用
     */
    protected String columnName;

    /**
     * 自动递增的返回值
     */
    protected Object returnData;

    /**
     * 编辑前的原始数据
     */
    protected Object originalData;

    /**
     * 是否自动递增
     */
    protected boolean autoIncrement;

    /**
     * 初始化主键信息
     *
     * @param column 字段
     * @param record 记录
     */
    public void init(C column, DBRecord record) {
        this.column = column;
        this.autoIncrement = column.isAutoIncrement();
        this.data = record.getValue(this.getColumnName());
        this.originalData = record.getOriginal(this.getColumnName());
    }

    /**
     * 获取数据
     *
     * @return 数据
     */
    public Object data() {
        if (this.data != null) {
            return this.data;
        }
        return this.returnData;
    }

    /**
     * 获取原始数据
     *
     * @return 原始数据
     */
    public Object originalData() {
        if (this.originalData != null) {
            return this.originalData;
        }
        return this.data;
    }

    /**
     * 是否需要返回数据
     *
     * @return 结果
     */
    public boolean shouldReturnData() {
        return this.data == null && this.autoIncrement;
    }

    /**
     * 是否已变更
     *
     * @return 结果
     */
    public boolean isChanged() {
        if (this.originalData == null) {
            return false;
        }
        return !Objects.equals(this.originalData, this.data);
    }

    /**
     * 获取数据
     *
     * @return 数据
     */
    public Object getData() {
        return data;
    }

    /**
     * 设置数据
     *
     * @param data 数据
     */
    public void setData(Object data) {
        this.data = data;
    }

    /**
     * 获取字段名称
     *
     * @return 字段名称
     */
    public String getColumnName() {
        if (this.column != null) {
            return this.column.getName();
        }
        return this.columnName;
    }

    /**
     * 设置字段名称
     *
     * @param columnName 字段名称
     */
    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    /**
     * 获取自动递增返回值
     *
     * @return 自动递增返回值
     */
    public Object getReturnData() {
        return returnData;
    }

    /**
     * 设置自动递增返回值
     *
     * @param returnData 自动递增返回值
     */
    public void setReturnData(Object returnData) {
        this.returnData = returnData;
    }

    /**
     * 获取原始数据
     *
     * @return 原始数据
     */
    public Object getOriginalData() {
        return originalData;
    }

    /**
     * 设置原始数据
     *
     * @param originalData 原始数据
     */
    public void setOriginalData(Object originalData) {
        this.originalData = originalData;
    }

    /**
     * 是否自动递增
     *
     * @return 结果
     */
    public boolean isAutoIncrement() {
        return autoIncrement;
    }

    /**
     * 设置是否自动递增
     *
     * @param autoIncrement 是否自动递增
     */
    public void setAutoIncrement(boolean autoIncrement) {
        this.autoIncrement = autoIncrement;
    }

    /**
     * 获取字段
     *
     * @return 字段
     */
    public C getColumn() {
        return column;
    }

    /**
     * 设置字段
     *
     * @param column 字段
     */
    public void setColumn(C column) {
        this.column = column;
    }
}

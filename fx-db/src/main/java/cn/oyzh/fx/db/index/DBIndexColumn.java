package cn.oyzh.fx.db.index;

import cn.oyzh.common.util.StringUtil;

import java.util.Objects;

/**
 * 数据库索引字段
 * <p>
 * 各数据库索引字段模型统一使用该类型。多数数据库只需要字段名，
 * MySQL、MariaDB 等支持前缀长度的数据库可额外携带子部分。
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBIndexColumn {

    /**
     * 字段名
     */
    private String columnName;

    /**
     * 子部分（前缀长度），不支持该特性的数据库为 {@code null}
     */
    private Integer subPart;

    /**
     * 构造索引字段
     */
    public DBIndexColumn() {
    }

    /**
     * 构造索引字段
     *
     * @param columnName 字段名
     */
    public DBIndexColumn(String columnName) {
        this(columnName, null);
    }

    /**
     * 构造索引字段
     *
     * @param columnName 字段名
     * @param subPart    子部分
     */
    public DBIndexColumn(String columnName, Integer subPart) {
        this.columnName = columnName;
        this.subPart = subPart;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (o instanceof DBIndexColumn column) {
            return Objects.equals(column.subPart, this.subPart)
                    && StringUtil.equals(this.columnName, column.columnName);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.columnName, this.subPart);
    }

    @Override
    public String toString() {
        return this.subPart == null ? this.columnName : this.columnName + "(" + this.subPart + ")";
    }

    /**
     * 获取字段名
     *
     * @return 字段名
     */
    public String getColumnName() {
        return columnName;
    }

    /**
     * 设置字段名
     *
     * @param columnName 字段名
     */
    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    /**
     * 获取子部分
     *
     * @return 子部分
     */
    public Integer getSubPart() {
        return subPart;
    }

    /**
     * 设置子部分
     *
     * @param subPart 子部分
     */
    public void setSubPart(Integer subPart) {
        this.subPart = subPart;
    }
}

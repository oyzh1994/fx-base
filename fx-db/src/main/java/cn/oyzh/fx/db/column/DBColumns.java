package cn.oyzh.fx.db.column;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBObjectList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SQLite 字段列表。
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DBColumns<E extends DBColumn> extends DBObjectList<E> {

    /**
     * 构造DBColumns实例
     */
    public DBColumns() {
    }

    /**
     * 构造DBColumns实例
     *
     * @param columns 参数
     */
    public DBColumns(List<E> columns) {
        super.addAll(columns);
    }

    /**
     * 获取
     *
     * @param <T> 泛型类型
     * @param columns 参数
     * @return 处理结果
     */
    public static  <T extends DBColumn> DBColumns<T> of(List<? extends DBColumn> columns) {
        DBColumns<T> dbColumns = new DBColumns<>();
        for (DBColumn column : columns) {
            dbColumns.add((T) column);
        }
        return dbColumns;
    }

    /**
     * 判断是否exists
     *
     * @param name 名称
     * @return 是否满足条件
     */
    public boolean exists(String name) {
        return this.column(name) != null;
    }

    /**
     * 获取primaryKeys
     *
     * @return 结果集合
     */
    public List<E> primaryKeys() {
        List<E> columns = new ArrayList<>();
        for (E column : this) {
            if (column.isPrimaryKey() && !DBObjectList.isDeleted(column)) {
                columns.add(column);
            }
        }
        return columns.parallelStream().filter(E::isPrimaryKey)
                .sorted((left, right) -> Boolean.compare(right.isAutoIncrement(), left.isAutoIncrement()))
                .collect(Collectors.toList());
    }

    /**
     * 判断是否primary键Changed
     *
     * @return 是否满足条件
     */
    public boolean primaryKeyChanged() {
        for (E column : this) {
            if (column.isPrimaryKey() && column.isColumnChanged()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取列
     *
     * @param name 名称
     * @return 处理结果
     */
    public E column(String name) {
        if (!this.isEmpty()) {
            for (E column : this) {
                if (StringUtil.equalsAnyIgnoreCase(column.getName(), name)) {
                    return column;
                }
            }
        }
        return null;
    }

    /**
     * 获取索引
     *
     * @param name 名称
     * @return 处理结果
     */
    public int index(String name) {
        for (int index = 0; index < this.size(); index++) {
            if (StringUtil.equals(this.get(index).getName(), name)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 排序位置
     *
     * @return 结果集合
     */
    public List<E> sortOfPosition() {
        return this.parallelStream()
                .sorted(Comparator.comparing(E::getPosition,
                        Comparator.nullsLast(Integer::compareTo)))
                .collect(Collectors.toList());
    }

    /**
     * 获取表名称
     *
     * @return 结果字符串
     */
    public String tableName() {
        for (E column : this) {
            return column.getTableName();
        }
        return null;
    }

    /**
     * 获取数据库名称
     *
     * @return 结果字符串
     */
    public String dbName() {
        for (E column : this) {
            return column.getDbName();
        }
        return null;
    }

    /**
     * 获取schema
     *
     * @return 结果字符串
     */
    public String schema() {
        for (E column : this) {
            return column.getSchema();
        }
        return null;
    }

    /**
     * 获取列Names
     *
     * @return 结果字符串
     */
    public List<String> columnNames() {
        List<String> names = new ArrayList<>();
        for (E column : this) {
            names.add(column.getName());
        }
        return names;
    }

    /**
     * 判断是否包含Primary键
     *
     * @return 是否满足条件
     */
    public boolean hasPrimaryKey() {
        for (E column : this) {
            if (column.isPrimaryKey() || column.isAutoIncrement()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否包含AutoIncrement
     *
     * @return 是否满足条件
     */
    public boolean hasAutoIncrement() {
        for (E column : this) {
            if (column.isAutoIncrement()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 默认值是否序列
     *
     * @return 结果
     */
    public boolean isDefaultValueSequence() {
        for (E column : this) {
            if (column.isDefaultValueSequence()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 是否IDENTITY自动递增类型
     *
     * @return 结果
     */
    public boolean isIdentityAutoIncrementType() {
        for (E column : this) {
            if (column.isIdentityAutoIncrementType()) {
                return true;
            }
        }
        return false;
    }
}

package cn.oyzh.fx.db.foreignKey;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBObjectList;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite 字段列表。
 *
 * @author oyzh
 * @since 2026-12-04
 */
public class DBForeignKeys<E extends DBForeignKey> extends DBObjectList<E> {

    /**
     * 构造DBForeignKeys实例
     */
    public DBForeignKeys() {
    }

    /**
     * 构造DBForeignKeys实例
     *
     * @param columns 参数
     */
    public DBForeignKeys(List<E> columns) {
        super.addAll(columns);
    }

    /**
     * 获取
     *
     * @param <T> 泛型类型
     * @param columns 参数
     * @return 处理结果
     */
    public static <T extends DBForeignKey> DBForeignKeys<T> of(List<? extends DBForeignKey> columns) {
        DBForeignKeys<T> dbColumns = new DBForeignKeys<>();
        if (columns != null) {
            for (DBForeignKey column : columns) {
                dbColumns.add((T) column);
            }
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
}

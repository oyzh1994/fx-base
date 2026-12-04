package cn.oyzh.fx.db;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBObjectList;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite 字段列表。
 *
 * @author oyzh
 * @since 2026-11-02
 */
public class DBForeignKeys<E extends DBForeignKey> extends DBObjectList<E> {

    public DBForeignKeys() {
    }

    public DBForeignKeys(List<E> columns) {
        super.addAll(columns);
    }

    public static <T extends DBForeignKey> DBForeignKeys<T> of(List<? extends DBForeignKey> columns) {
        DBForeignKeys<T> dbColumns = new DBForeignKeys<>();
        if (columns != null) {
            for (DBForeignKey column : columns) {
                dbColumns.add((T) column);
            }
        }
        return dbColumns;
    }

    public boolean exists(String name) {
        return this.column(name) != null;
    }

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

    public String tableName() {
        for (E column : this) {
            return column.getTableName();
        }
        return null;
    }

    public String dbName() {
        for (E column : this) {
            return column.getDbName();
        }
        return null;
    }

    public String schema() {
        for (E column : this) {
            return column.getSchema();
        }
        return null;
    }

    public List<String> columnNames() {
        List<String> names = new ArrayList<>();
        for (E column : this) {
            names.add(column.getName());
        }
        return names;
    }
}

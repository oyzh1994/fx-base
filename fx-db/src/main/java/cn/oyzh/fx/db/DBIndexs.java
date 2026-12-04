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
public class DBIndexs<E extends DBIndex> extends DBObjectList<E> {

    public DBIndexs() {
    }

    public DBIndexs(List<E> list) {
        super.addAll(list);
    }

    public static <T extends DBIndex> DBIndexs<T> of(List<? extends DBIndex> list) {
        DBIndexs<T> dbColumns = new DBIndexs<>();
        if (list != null) {
            for (DBIndex column : list) {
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

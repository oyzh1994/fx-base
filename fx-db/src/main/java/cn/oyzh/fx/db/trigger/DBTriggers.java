package cn.oyzh.fx.db.trigger;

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
public class DBTriggers<E extends DBTrigger> extends DBObjectList<E> {

    /**
     * 构造DBTriggers实例
     */
    public DBTriggers() {
    }

    /**
     * 构造DBTriggers实例
     *
     * @param list 列表
     */
    public DBTriggers(List<E> list) {
        super.addAll(list);
    }

    /**
     * 获取
     *
     * @param <T> 泛型类型
     * @param list 列表
     * @return 处理结果
     */
    public static <T extends DBTrigger> DBTriggers<T> of(List<? extends DBTrigger> list) {
        DBTriggers<T> triggers = new DBTriggers<>();
        if (list != null) {
            for (DBTrigger column : list) {
                triggers.add((T) column);
            }
        }
        return triggers;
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

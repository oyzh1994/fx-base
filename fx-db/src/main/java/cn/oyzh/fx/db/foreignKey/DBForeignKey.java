package cn.oyzh.fx.db.foreignKey;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBTableNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleStringProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 外键接口，统一维护名称、字段映射、引用目标及删除更新策略的
 * 当前值、原始快照与变更状态。
 *
 * <p>H2、SQLite 没有引用库概念，由对应实现覆盖相关方法。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBForeignKey extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject, DBTableNameObject {

    /**
     * 获取外键字段列表。
     *
     * @return 外键字段列表，未设置时返回 {@code null}
     */
    @SuppressWarnings("unchecked")
    default List<String> getColumns() {
        Object columns = this.getData("columns");
        return columns instanceof List<?> list ? (List<String>) list : null;
    }

    /**
     * 设置外键字段列表。
     *
     * @param columns 外键字段列表
     */
    default void setColumns(List<String> columns) {
        this.currentData().put("columns", columns);
        this.putOriginalData("columns", columns == null ? null : new ArrayList<>(columns));
        this.setChangedFlag("columns", !Objects.equals(this.getOriginalData("columns"), columns));
    }

    /**
     * 获取可写外键字段列表，不存在时创建空列表。
     *
     * <p>该列表仅用于元数据解析阶段累积字段，不会自动触发变更标记；
     * 界面编辑请使用 {@link #setColumns(List)}。</p>
     *
     * @return 外键字段列表
     */
    default List<String> columns() {
        List<String> columns = this.getColumns();
        if (columns == null) {
            columns = new ArrayList<>();
            this.currentData().put("columns", columns);
        }
        return columns;
    }

    /**
     * 添加外键字段。
     *
     * @param column 外键字段
     */
    default void addColumn(String column) {
        List<String> columns = this.columns();
        columns.add(column);
        this.refreshChangedFlag("columns", columns);
    }

    /**
     * 获取外键字段列表原始值。
     *
     * @return 原始外键字段列表
     */
    default List<String> originalColumns() {
        Object columns = this.getOriginalData("columns");
        return columns instanceof List<?> list ? (List<String>) list : null;
    }

    /**
     * 外键字段列表是否变更。
     *
     * @return 变更结果
     */
    default boolean isColumnsChanged() {
        return this.checkOriginalData("columns", this.getColumns());
    }

    /*
     * 引用库和引用表
     */

    /**
     * 获取引用库名称。
     *
     * @return 引用库名称
     */
    default String getReferencedDatabase() {
        return this.getDataString("referencedDatabase");
    }

    /**
     * 设置引用库名称。
     *
     * @param referencedDatabase 引用库名称
     */
    default void setReferencedDatabase(String referencedDatabase) {
        DBObjectUtil.setString(this, "referencedDatabase", referencedDatabase);
    }

    /**
     * 获取引用库名称属性。
     *
     * @return 引用库名称属性
     */
    default SimpleStringProperty referencedDatabaseProperty() {
        return DBObjectUtil.stringProperty(this, "referencedDatabase");
    }

    /**
     * 获取引用库名称原始值。
     *
     * @return 原始引用库名称
     */
    default String originalReferencedDatabase() {
        return this.getOriginalDataString("referencedDatabase");
    }

    /**
     * 引用库名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isReferencedDatabaseChanged() {
        return this.checkOriginalData("referencedDatabase", this.getReferencedDatabase());
    }

    /**
     * 获取引用表名称。
     *
     * @return 引用表名称
     */
    default String getReferencedTable() {
        return this.getDataString("referencedTable");
    }

    /**
     * 设置引用表名称。
     *
     * @param referencedTable 引用表名称
     */
    default void setReferencedTable(String referencedTable) {
        DBObjectUtil.setString(this, "referencedTable", referencedTable);
    }

    /**
     * 获取引用表名称属性。
     *
     * @return 引用表名称属性
     */
    default SimpleStringProperty referencedTableProperty() {
        return DBObjectUtil.stringProperty(this, "referencedTable");
    }

    /**
     * 获取引用表名称原始值。
     *
     * @return 原始引用表名称
     */
    default String originalReferencedTable() {
        return this.getOriginalDataString("referencedTable");
    }

    /**
     * 引用表名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isReferencedTableChanged() {
        return this.checkOriginalData("referencedTable", this.getReferencedTable());
    }

    /*
     * 引用字段列表
     */

    /**
     * 获取引用字段列表。
     *
     * @return 引用字段列表，未设置时返回 {@code null}
     */
    @SuppressWarnings("unchecked")
    default List<String> getReferencedColumns() {
        Object columns = this.getData("referencedColumns");
        return columns instanceof List<?> list ? (List<String>) list : null;
    }

    /**
     * 设置引用字段列表。
     *
     * @param referencedColumns 引用字段列表
     */
    default void setReferencedColumns(List<String> referencedColumns) {
        this.currentData().put("referencedColumns", referencedColumns);
        this.putOriginalData("referencedColumns",
                referencedColumns == null ? null : new ArrayList<>(referencedColumns));
        this.setChangedFlag("referencedColumns",
                !Objects.equals(this.getOriginalData("referencedColumns"), referencedColumns));
    }

    /**
     * 获取可写引用字段列表，不存在时创建空列表。
     *
     * <p>该列表仅用于元数据解析阶段累积字段，不会自动触发变更标记；
     * 界面编辑请使用 {@link #setReferencedColumns(List)}。</p>
     *
     * @return 引用字段列表
     */
    default List<String> referencedColumns() {
        List<String> columns = this.getReferencedColumns();
        if (columns == null) {
            columns = new ArrayList<>();
            this.currentData().put("referencedColumns", columns);
        }
        return columns;
    }

    /**
     * 添加引用字段。
     *
     * @param columnName 字段名称
     */
    default void addReferencedColumn(String columnName) {
        List<String> columns = this.referencedColumns();
        columns.add(columnName);
        this.refreshChangedFlag("referencedColumns", columns);
    }

    /**
     * 获取引用字段列表原始值。
     *
     * @return 原始引用字段列表
     */
    default List<String> originalReferencedColumns() {
        Object columns = this.getOriginalData("referencedColumns");
        return columns instanceof List<?> list ? (List<String>) list : null;
    }

    /**
     * 引用字段列表是否变更。
     *
     * @return 变更结果
     */
    default boolean isReferencedColumnsChanged() {
        return this.checkOriginalData("referencedColumns", this.getReferencedColumns());
    }

    /*
     * 删除和更新策略
     */

    /**
     * 获取删除策略。
     *
     * @return 删除策略
     */
    default String getDeletePolicy() {
        return this.getDataString("deletePolicy");
    }

    /**
     * 设置删除策略。
     *
     * @param deletePolicy 删除策略
     */
    default void setDeletePolicy(String deletePolicy) {
        this.putData("deletePolicy", deletePolicy);
    }

    /**
     * 获取删除策略原始值。
     *
     * @return 原始删除策略
     */
    default String originalDeletePolicy() {
        return this.getOriginalDataString("deletePolicy");
    }

    /**
     * 删除策略是否变更。
     *
     * @return 变更结果
     */
    default boolean isDeletePolicyChanged() {
        return this.checkOriginalData("deletePolicy", this.getDeletePolicy());
    }

    /**
     * 获取更新策略。
     *
     * @return 更新策略
     */
    default String getUpdatePolicy() {
        return this.getDataString("updatePolicy");
    }

    /**
     * 设置更新策略。
     *
     * @param updatePolicy 更新策略
     */
    default void setUpdatePolicy(String updatePolicy) {
        this.putData("updatePolicy", updatePolicy);
    }

    /**
     * 获取更新策略原始值。
     *
     * @return 原始更新策略
     */
    default String originalUpdatePolicy() {
        return this.getOriginalDataString("updatePolicy");
    }

    /**
     * 更新策略是否变更。
     *
     * @return 变更结果
     */
    default boolean isUpdatePolicyChanged() {
        return this.checkOriginalData("updatePolicy", this.getUpdatePolicy());
    }

    /*
     * 聚合状态和复制
     */

    /**
     * 是否无效。
     *
     * <p>外键必须具备名称、外键字段、引用字段、引用表与引用库；
     * H2、SQLite 无引用库概念，由对应实现覆盖。</p>
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName())
                || CollectionUtil.isEmpty(this.getColumns())
                || CollectionUtil.isEmpty(this.getReferencedColumns())
                || StringUtil.isBlank(this.getReferencedTable())
                || StringUtil.isBlank(this.getReferencedDatabase());
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setSchema(this.getSchema());
        this.setDbName(this.getDbName());
        this.setColumns(this.getColumns());
        this.setTableName(this.getTableName());
        this.setDeletePolicy(this.getDeletePolicy());
        this.setUpdatePolicy(this.getUpdatePolicy());
        this.setReferencedTable(this.getReferencedTable());
        this.setReferencedColumns(this.getReferencedColumns());
        this.setReferencedDatabase(this.getReferencedDatabase());
    }

    /**
     * 将另一外键的公共当前值复制到当前外键。
     *
     * @param foreignKey 源外键，允许为 {@code null}
     */
    default void copyForeignKey(DBForeignKey foreignKey) {
        if (foreignKey == null) {
            return;
        }
        this.setName(foreignKey.getName());
        this.setSchema(foreignKey.getSchema());
        this.setDbName(foreignKey.getDbName());
        this.setTableName(foreignKey.getTableName());
        this.setDeletePolicy(foreignKey.getDeletePolicy());
        this.setUpdatePolicy(foreignKey.getUpdatePolicy());
        this.setReferencedTable(foreignKey.getReferencedTable());
        List<String> columns = foreignKey.getColumns();
        this.setColumns(columns == null ? null : new ArrayList<>(columns));
        List<String> referencedColumns = foreignKey.getReferencedColumns();
        this.setReferencedColumns(referencedColumns == null ? null : new ArrayList<>(referencedColumns));
        this.setReferencedDatabase(foreignKey.getReferencedDatabase());
    }
}

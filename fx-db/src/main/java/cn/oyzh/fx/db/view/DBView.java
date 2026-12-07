package cn.oyzh.fx.db.view;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.column.DBColumns;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import cn.oyzh.fx.db.object.DBSchemaObject;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

import java.util.Collections;
import java.util.List;

/**
 * 视图接口，统一维护名称、注释、模式、库名、可更新标识、视图语句、
 * 安全性、创建定义以及字段集合的当前值、原始快照与变更状态。
 *
 * <p>定义者、算法、检查选项等仅 MySQL 系存在的属性保留在对应实现中。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBView extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject {

    /**
     * 获取注释。
     *
     * @return 注释
     */
    default String getComment() {
        return this.getDataString("comment");
    }

    /**
     * 设置注释。
     *
     * @param comment 注释
     */
    default void setComment(String comment) {
        DBObjectUtil.setString(this, "comment", comment);
    }

    /**
     * 获取注释属性。
     *
     * @return 注释属性
     */
    default SimpleStringProperty commentProperty() {
        return DBObjectUtil.stringProperty(this, "comment");
    }

    /**
     * 获取注释原始值。
     *
     * @return 原始注释
     */
    default String originalComment() {
        return this.getOriginalDataString("comment");
    }

    /**
     * 是否有注释。
     *
     * @return 结果
     */
    default boolean hasComment() {
        return this.getComment() != null;
    }

    /**
     * 注释是否变更。
     *
     * @return 变更结果
     */
    default boolean isCommentChanged() {
        return this.checkOriginalData("comment", this.getComment());
    }

    /*
     * 可更新标识
     */

    /**
     * 设置可更新。
     *
     * @param updatable 可更新
     */
    default void setUpdatable(boolean updatable) {
        DBObjectUtil.setBoolean(this, "updatable", updatable);
    }

    /**
     * 是否可更新。
     *
     * @return 结果
     */
    default boolean isUpdatable() {
        return BooleanUtil.isTrue(this.getDataBoolean("updatable"));
    }

    /**
     * 获取可更新属性。
     *
     * @return 可更新属性
     */
    default SimpleBooleanProperty updatableProperty() {
        return DBObjectUtil.booleanProperty(this, "updatable");
    }

    /**
     * 获取可更新标识原始值。
     *
     * @return 原始可更新标识
     */
    default Boolean originalUpdatable() {
        return this.getOriginalDataBoolean("updatable");
    }

    /**
     * 可更新标识是否变更。
     *
     * @return 变更结果
     */
    default boolean isUpdatableChanged() {
        return this.checkOriginalData("updatable", this.isUpdatable());
    }

    /*
     * 视图语句
     */

    /**
     * 获取视图语句。
     *
     * @return 视图语句
     */
    default String getDefinition() {
        return this.getDataString("definition");
    }

    /**
     * 设置视图语句。
     *
     * @param definition 视图语句
     */
    default void setDefinition(String definition) {
        DBObjectUtil.setString(this, "definition", definition);
    }

    /**
     * 获取视图语句属性。
     *
     * @return 视图语句属性
     */
    default SimpleStringProperty definitionProperty() {
        return DBObjectUtil.stringProperty(this, "definition");
    }

    /**
     * 获取视图语句原始值。
     *
     * @return 原始视图语句
     */
    default String originalDefinition() {
        return this.getOriginalDataString("definition");
    }

    /**
     * 视图语句是否变更。
     *
     * @return 变更结果
     */
    default boolean isDefinitionChanged() {
        return this.checkOriginalData("definition", this.getDefinition());
    }

    /*
     * 历史别名，保留以兼容既有调用
     */

    /**
     * 获取视图语句，与 {@link #getDefinition()} 同义。
     *
     * @return 视图语句
     */
    default String getDefinitionProperty() {
        return this.getDefinition();
    }

    /**
     * 获取视图语句属性，与 {@link #definitionProperty()} 同义。
     *
     * @return 视图语句属性
     */
    default SimpleStringProperty definitionPropertyProperty() {
        return this.definitionProperty();
    }

    /**
     * 设置视图语句，与 {@link #setDefinition(String)} 同义。
     *
     * @param definition 视图语句
     */
    default void setDefinitionProperty(String definition) {
        this.setDefinition(definition);
    }

    /*
     * 安全性
     */

    /**
     * 获取安全性。
     *
     * @return 安全性
     */
    default String getSecurityType() {
        return this.getDataString("securityType");
    }

    /**
     * 设置安全性。
     *
     * @param securityType 安全性
     */
    default void setSecurityType(String securityType) {
        this.putData("securityType", securityType);
    }

    /**
     * 获取安全性原始值。
     *
     * @return 原始安全性
     */
    default String originalSecurityType() {
        return this.getOriginalDataString("securityType");
    }

    /**
     * 安全性是否变更。
     *
     * @return 变更结果
     */
    default boolean isSecurityTypeChanged() {
        return this.checkOriginalData("securityType", this.getSecurityType());
    }

    /*
     * 创建定义
     */

    /**
     * 获取创建定义。
     *
     * @return 创建定义
     */
    default String getCreateDefinition() {
        return this.getDataString("createDefinition");
    }

    /**
     * 设置创建定义。
     *
     * @param createDefinition 创建定义
     */
    default void setCreateDefinition(String createDefinition) {
        this.putData("createDefinition", createDefinition);
    }

    /**
     * 获取创建定义原始值。
     *
     * @return 原始创建定义
     */
    default String originalCreateDefinition() {
        return this.getOriginalDataString("createDefinition");
    }

    /**
     * 创建定义是否变更。
     *
     * @return 变更结果
     */
    default boolean isCreateDefinitionChanged() {
        return this.checkOriginalData("createDefinition", this.getCreateDefinition());
    }

    /*
     * 字段集合
     */

    /**
     * 创建字段集合实例。
     *
     * <p>由具体数据库实现返回方言字段集合类型。</p>
     *
     * @return 字段集合实例
     */
    DBColumns<?> newColumns();

    /**
     * 获取字段集合。
     *
     * @return 字段集合，未设置时返回 {@code null}
     */
    default DBColumns<?> getColumns() {
        Object columns = this.getData("columns");
        return columns instanceof DBColumns<?> value ? value : null;
    }

    /**
     * 设置字段集合。
     *
     * <p>同时写入当前值与原始快照，供首次加载后直接进行变更比较。</p>
     *
     * @param columns 字段集合
     */
    default void setColumns(List<? extends DBColumn> columns) {
        DBColumns<?> columns1;
        if (columns == null) {
            columns1 = null;
        } else if (columns instanceof DBColumns<?> columns2) {
            columns1 = columns2;
        } else {
            DBColumns<DBColumn> converted = new DBColumns<>();
            converted.addAll(columns);
            columns1 = converted;
        }
        this.currentData().put("columns", columns1);
        this.originalData().put("columns", columns1);
    }

    /**
     * 获取字段集合，不存在时创建。
     *
     * @return 字段集合
     */
    default DBColumns<?> columns() {
        DBColumns<?> columns = this.getColumns();
        if (columns == null) {
            columns = this.newColumns();
            this.setColumns(columns);
        }
        return columns;
    }

    /**
     * 是否包含字段。
     *
     * @return 结果
     */
    default boolean hasColumns() {
        DBColumns<?> columns = this.getColumns();
        return CollectionUtil.isNotEmpty(columns);
    }

    /**
     * 移除字段。
     *
     * @param column 字段
     */
    default void removeColumn(DBColumn column) {
        if (column != null) {
            DBColumns<?> columns = this.getColumns();
            if (columns != null) {
                columns.remove(column);
            }
        }
    }

    /**
     * 获取主键字段列表。
     *
     * @return 主键字段列表，无主键时返回空列表
     */
    default List<? extends DBColumn> primaryKeys() {
        DBColumns<?> columns = this.getColumns();
        if (columns != null && !columns.isEmpty()) {
            return columns.primaryKeys();
        }
        return Collections.emptyList();
    }

    /**
     * 是否有主键。
     *
     * @return 结果
     */
    default boolean hasPrimaryKey() {
        return CollectionUtil.isNotEmpty(this.primaryKeys());
    }

    /**
     * 主键是否变更。
     *
     * <p>既包含既有主键字段自身的变更，也包含新增字段被标记为主键的情况。</p>
     *
     * @return 结果
     */
    default boolean primaryKeyChanged() {
        DBColumns<?> columns = this.getColumns();
        if (columns != null && !columns.isEmpty()) {
            if (columns.primaryKeyChanged()) {
                return true;
            }
            for (DBColumn column : columns.createdList()) {
                if (column.isPrimaryKey()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 是否无效
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName());
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setSchema(this.getSchema());
        this.setDbName(this.getDbName());
        this.setComment(this.getComment());
        this.setDefinition(this.getDefinition());
        this.setUpdatable(this.isUpdatable());
        this.setCreateDefinition(this.getCreateDefinition());
        this.setSecurityType(this.getSecurityType());
    }

    /**
     * 将另一视图的公共可变属性复制到当前视图。
     *
     * <p>名称、模式和库名随视图身份一并复制；方言特有属性由对应实现自行补充。</p>
     *
     * @param view 源视图，允许为 {@code null}
     */
    default void copyView(DBView view) {
        if (view == null) {
            return;
        }
        this.setName(view.getName());
        this.setDbName(view.getDbName());
        this.setSchema(view.getSchema());
        this.setColumns(view.getColumns());
        this.setComment(view.getComment());
        this.setDefinition(view.getDefinition());
        this.setUpdatable(view.isUpdatable());
        this.setCreateDefinition(view.getCreateDefinition());
        this.setSecurityType(view.getSecurityType());
    }
}

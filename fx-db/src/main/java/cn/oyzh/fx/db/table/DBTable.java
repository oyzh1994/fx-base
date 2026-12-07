package cn.oyzh.fx.db.table;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * 数据表接口，统一维护名称、注释、模式、库名、创建定义及主键标识的
 * 当前值、原始快照与变更状态。
 *
 * <p>引擎、字符集、表空间等仅部分数据库存在的属性保留在对应实现中。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBTable extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject {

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
     * 获取表定义语句，与创建定义同义。
     *
     * @return 表定义语句
     */
    default String getDefinition() {
        return this.getCreateDefinition();
    }

    /**
     * 设置表定义语句，与创建定义同义。
     *
     * @param definition 表定义语句
     */
    default void setDefinition(String definition) {
        this.setCreateDefinition(definition);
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
     * 定义语句是否变更。
     *
     * @return 变更结果
     */
    default boolean isDefinitionChanged() {
        return this.checkOriginalData("createDefinition", this.getCreateDefinition());
    }

    /*
     * 主键标识
     */

    /**
     * 获取主键标识。
     *
     * @return 主键标识
     */
    default Boolean getHasPrimaryKey() {
        return this.getDataBoolean("hasPrimaryKey");
    }

    /**
     * 设置是否有主键。
     *
     * @param hasPrimaryKey 是否有主键
     */
    default void setHasPrimaryKey(boolean hasPrimaryKey) {
        DBObjectUtil.setBoolean(this, "hasPrimaryKey", hasPrimaryKey);
    }

    /**
     * 是否有主键。
     *
     * @return 结果
     */
    default boolean isHasPrimaryKey() {
        return BooleanUtil.isTrue(this.getHasPrimaryKey());
    }

    /**
     * 获取主键标识属性。
     *
     * @return 主键标识属性
     */
    default SimpleBooleanProperty hasPrimaryKeyProperty() {
        return DBObjectUtil.booleanProperty(this, "hasPrimaryKey");
    }

    /**
     * 获取主键标识原始值。
     *
     * @return 原始主键标识
     */
    default Boolean originalHasPrimaryKey() {
        return this.getOriginalDataBoolean("hasPrimaryKey");
    }

    /**
     * 主键标识是否变更。
     *
     * @return 变更结果
     */
    default boolean isHasPrimaryKeyChanged() {
        return this.checkOriginalData("hasPrimaryKey", this.getHasPrimaryKey());
    }

    /*
     * 聚合状态和复制
     */

    /**
     * 是否无效
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName());
    }

    /**
     * 获取表空间
     *
     * @return 表空间
     */
    default String getTableSpace() {
        return this.getDataString("tableSpace");
    }

    /**
     * 设置表空间
     *
     * @param tableSpace 表空间
     */
    default void setTableSpace(String tableSpace) {
        this.putData("tableSpace", tableSpace);
    }

    /**
     * 表空间是否已变更
     *
     * @return 结果
     */
    default boolean isTableSpaceChanged() {
        return this.checkOriginalData("tableSpace", this.getTableSpace());
    }

    /**
     * 是否包含表空间
     *
     * @return 结果
     */
    default boolean hasTableSpace() {
        return this.getTableSpace() != null;
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setSchema(this.getSchema());
        this.setDbName(this.getDbName());
        this.setComment(this.getComment());
        this.setHasPrimaryKey(this.isHasPrimaryKey());
        this.setCreateDefinition(this.getCreateDefinition());
    }

    /**
     * 将另一表的公共可变属性复制到当前表。
     *
     * <p>名称、模式和库名随表身份一并复制；方言特有属性由对应实现自行补充。</p>
     *
     * @param table 源表，允许为 {@code null}
     */
    default void copyTable(DBTable table) {
        if (table == null) {
            return;
        }
        this.setName(table.getName());
        this.setSchema(table.getSchema());
        this.setDbName(table.getDbName());
        this.setComment(table.getComment());
        this.setTableSpace(table.getTableSpace());
        this.setHasPrimaryKey(table.isHasPrimaryKey());
        this.setCreateDefinition(table.getCreateDefinition());
    }
}

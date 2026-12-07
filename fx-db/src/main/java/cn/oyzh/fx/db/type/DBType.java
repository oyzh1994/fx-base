package cn.oyzh.fx.db.type;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleStringProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 用户自定义类型接口，统一维护名称、对象类型、创建语句、类型体及依赖的
 * 当前值、原始快照与变更状态。
 *
 * <p>仅 Oracle、DB2 支持类型体，其余数据库的 {@link #getBodyDefinition()}
 * 返回 {@code null}。</p>
 *
 * @author oyzh
 * @since 2026-11-25
 */
public interface DBType extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject {

    /*
     * 对象类型
     */

    /**
     * 获取对象类型。
     *
     * @return 对象类型
     */
    default String getObjectType() {
        return this.getDataString("objectType");
    }

    /**
     * 设置对象类型。
     *
     * @param objectType 对象类型
     */
    default void setObjectType(String objectType) {
        DBObjectUtil.setString(this, "objectType", objectType);
    }

    /**
     * 获取对象类型属性。
     *
     * @return 对象类型属性
     */
    default SimpleStringProperty objectTypeProperty() {
        return DBObjectUtil.stringProperty(this, "objectType");
    }

    /**
     * 获取对象类型原始值。
     *
     * @return 原始对象类型
     */
    default String originalObjectType() {
        return this.getOriginalDataString("objectType");
    }

    /**
     * 对象类型是否变更。
     *
     * @return 变更结果
     */
    default boolean isObjectTypeChanged() {
        return this.checkOriginalData("objectType", this.getObjectType());
    }

    /*
     * 级联删除
     */

    /**
     * 删除时是否级联清理依赖对象。
     *
     * @return 是否级联删除
     */
    default boolean isCascade() {
        return Boolean.TRUE.equals(this.getDataBoolean("cascade"));
    }

    /**
     * 设置删除时是否级联清理依赖对象。
     *
     * @param cascade 是否级联删除
     */
    default void setCascade(boolean cascade) {
        this.putData("cascade", cascade);
    }

    /*
     * 创建语句和类型体
     */

    /**
     * 获取创建语句。
     *
     * @return 创建语句
     */
    default String getCreateDefinition() {
        return this.getDataString("createDefinition");
    }

    /**
     * 设置创建语句。
     *
     * @param createDefinition 创建语句
     */
    default void setCreateDefinition(String createDefinition) {
        this.putData("createDefinition", createDefinition);
    }

    /**
     * 获取创建语句原始值。
     *
     * @return 原始创建语句
     */
    default String originalCreateDefinition() {
        return this.getOriginalDataString("createDefinition");
    }

    /**
     * 创建语句是否变更。
     *
     * @return 变更结果
     */
    default boolean isCreateDefinitionChanged() {
        return this.checkOriginalData("createDefinition", this.getCreateDefinition());
    }

    /**
     * 获取类型体创建语句。
     *
     * @return 类型体创建语句，不支持时返回 {@code null}
     */
    default String getBodyDefinition() {
        return this.getDataString("bodyDefinition");
    }

    /**
     * 设置类型体创建语句。
     *
     * @param bodyDefinition 类型体创建语句
     */
    default void setBodyDefinition(String bodyDefinition) {
        this.putData("bodyDefinition", bodyDefinition);
    }

    /**
     * 获取类型体创建语句原始值。
     *
     * @return 原始类型体创建语句
     */
    default String originalBodyDefinition() {
        return this.getOriginalDataString("bodyDefinition");
    }

    /**
     * 类型体创建语句是否变更。
     *
     * @return 变更结果
     */
    default boolean isBodyDefinitionChanged() {
        return this.checkOriginalData("bodyDefinition", this.getBodyDefinition());
    }

    /**
     * 判断是否支持类型体。
     *
     * @return 支持返回 {@code true}
     */
    default boolean supportBodyDefinition() {
        return this.getBodyDefinition() != null;
    }

    /*
     * 依赖
     */

    /**
     * 获取依赖。
     *
     * <p>未设置时返回一个保存在当前数据中的空列表，调用方可直接修改返回值。</p>
     *
     * @return 依赖列表
     */
    default List<String> getDependencies() {
        return this.dependencies();
    }

    /**
     * 设置依赖。
     *
     * @param dependencies 依赖
     */
    default void setDependencies(List<String> dependencies) {
        this.currentData().put("dependencies", dependencies);
        this.putOriginalData("dependencies", dependencies == null ? null : new ArrayList<>(dependencies));
        this.setChangedFlag("dependencies", !Objects.equals(this.getOriginalData("dependencies"), dependencies));
    }

    /**
     * 获取可写依赖列表，不存在时创建空列表。
     *
     * @return 依赖列表
     */
    @SuppressWarnings("unchecked")
    default List<String> dependencies() {
        Object dependencies = this.getData("dependencies");
        if (dependencies instanceof List<?> list) {
            return (List<String>) list;
        }
        List<String> list = new ArrayList<>();
        this.currentData().put("dependencies", list);
        return list;
    }

    /**
     * 添加依赖。
     *
     * @param dependency 依赖名称
     */
    default void addDependency(String dependency) {
        List<String> dependencies = this.dependencies();
        dependencies.add(dependency);
        if (this.hasOriginalData("dependencies")) {
            this.setChangedFlag("dependencies",
                    !Objects.equals(this.getOriginalData("dependencies"), dependencies));
        }
    }

    /**
     * 获取依赖原始值。
     *
     * @return 原始依赖列表
     */
    default List<String> originalDependencies() {
        Object dependencies = this.getOriginalData("dependencies");
        return dependencies instanceof List<?> list ? (List<String>) list : null;
    }

    /**
     * 依赖是否变更。
     *
     * @return 变更结果
     */
    default boolean isDependenciesChanged() {
        return this.checkOriginalData("dependencies", this.getDependencies());
    }

    /*
     * 聚合状态和复制
     */

    /**
     * 是否无效。
     *
     * @return 名称或创建语句为空时返回 {@code true}
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName())
                || StringUtil.isBlank(this.getObjectType())
                || StringUtil.isBlank(this.getCreateDefinition());
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setSchema(this.getSchema());
        this.setObjectType(this.getObjectType());
        this.setDependencies(this.getDependencies());
        this.setCascade(this.isCascade());
        this.setBodyDefinition(this.getBodyDefinition());
        this.setCreateDefinition(this.getCreateDefinition());
    }

    /**
     * 将另一类型定义的公共当前值复制到当前定义。
     *
     * @param definition 源类型定义，允许为 {@code null}
     */
    default void copyTypeDefinition(DBType definition) {
        if (definition == null) {
            return;
        }
        this.setName(definition.getName());
        this.setSchema(definition.getSchema());
        this.setObjectType(definition.getObjectType());
        this.setBodyDefinition(definition.getBodyDefinition());
        this.setCascade(definition.isCascade());
        this.setCreateDefinition(definition.getCreateDefinition());
        this.setDependencies(new ArrayList<>(definition.getDependencies()));
    }
}

package cn.oyzh.fx.db.trigger;

import java.util.Locale;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBTableNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleStringProperty;

/**
 * 触发器接口，统一维护名称、模式、表名、触发策略、触发器主体及创建定义的
 * 当前值、原始快照与变更状态。
 *
 * <p>策略的取值与解析方式由各数据库决定，本接口只负责存取与变更判断。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBTrigger extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject, DBTableNameObject {

    /**
     * 获取触发策略。
     *
     * @return 触发策略
     */
    default String getPolicy() {
        return this.getDataString("policy");
    }

    /**
     * 设置触发策略。
     *
     * @param policy 触发策略
     */
    default void setPolicy(String policy) {
        DBObjectUtil.setString(this, "policy", policy);
    }

    /**
     * 根据触发时机与触发操作设置策略。
     *
     * @param timing       触发时机
     * @param manipulation 触发操作
     */
    default void setPolicy(String timing, String manipulation) {
        this.setPolicy(timing.toUpperCase(Locale.ROOT) + " " + manipulation.toUpperCase(Locale.ROOT));
    }

    /**
     * 获取触发策略属性。
     *
     * @return 触发策略属性
     */
    default SimpleStringProperty policyProperty() {
        return DBObjectUtil.stringProperty(this, "policy");
    }

    /**
     * 获取触发策略原始值。
     *
     * @return 原始触发策略
     */
    default String originalPolicy() {
        return this.getOriginalDataString("policy");
    }

    /**
     * 设置触发策略原始值。
     *
     * @param originalPolicy 原始触发策略
     */
    default void setOriginalPolicy(String originalPolicy) {
        this.originalData().put("policy", originalPolicy);
    }

    /**
     * 触发策略是否变更。
     *
     * @return 变更结果
     */
    default boolean isPolicyChanged() {
        return this.checkOriginalData("policy", this.getPolicy());
    }

    /*
     * 触发器主体
     */

    /**
     * 获取触发器主体。
     *
     * @return 触发器主体
     */
    default String getDefinition() {
        return this.getDataString("definition");
    }

    /**
     * 设置触发器主体。
     *
     * @param definition 触发器主体
     */
    default void setDefinition(String definition) {
        DBObjectUtil.setString(this, "definition", definition);
    }

    /**
     * 获取触发器主体属性。
     *
     * @return 触发器主体属性
     */
    default SimpleStringProperty definitionProperty() {
        return DBObjectUtil.stringProperty(this, "definition");
    }

    /**
     * 获取触发器主体原始值。
     *
     * @return 原始触发器主体
     */
    default String getOriginalDefinition() {
        return this.getOriginalDataString("definition");
    }

    /**
     * 设置触发器主体原始值。
     *
     * @param originalDefinition 原始触发器主体
     */
    default void setOriginalDefinition(String originalDefinition) {
        this.originalData().put("definition", originalDefinition);
    }

    /**
     * 触发器主体是否变更。
     *
     * @return 变更结果
     */
    default boolean isDefinitionChanged() {
        return this.checkOriginalData("definition", this.getDefinition());
    }

    /**
     * 触发器定义、名称或策略是否变更。
     *
     * @return 变更结果
     */
    default boolean isChangedDefinition() {
        return this.isDefinitionChanged() || this.isNameChanged() || this.isPolicyChanged();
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
     * 聚合状态和复制
     */

    /**
     * 是否无效。
     *
     * <p>名称是各数据库的公共必填项；H2、SQLite 还要求触发器主体非空，
     * 由对应实现覆盖补充。</p>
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
        this.setPolicy(this.getPolicy());
        this.setDefinition(this.getDefinition());
        this.setTableName(this.getTableName());
        this.setCreateDefinition(this.getCreateDefinition());
    }

    /**
     * 将另一触发器的公共当前值复制到当前触发器。
     *
     * @param trigger 源触发器，允许为 {@code null}
     */
    default void copyTrigger(DBTrigger trigger) {
        if (trigger == null) {
            return;
        }
        this.setName(trigger.getName());
        this.setSchema(trigger.getSchema());
        this.setDbName(trigger.getDbName());
        this.setPolicy(trigger.getPolicy());
        this.setDefinition(trigger.getDefinition());
        this.setTableName(trigger.getTableName());
        this.setCreateDefinition(trigger.getCreateDefinition());
    }
}

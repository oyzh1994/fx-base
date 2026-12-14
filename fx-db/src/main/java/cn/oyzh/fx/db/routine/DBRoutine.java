package cn.oyzh.fx.db.routine;


import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import cn.oyzh.fx.db.object.DBSchemaObject;
import javafx.beans.property.SimpleStringProperty;

import java.util.List;

/**
 * 存储过程/函数结构接口，统一维护名称、模式/库名、定义语句、创建语句、
 * 注释、定义者、安全性及特征的当前值、原始快照与变更状态。
 *
 * <p>参数列表因各数据库参数类型不同，仍保留在对应实现中。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBRoutine extends DBNameObject, DBDialectObject, DBDatabaseObject, DBSchemaObject {

    /*
     * 程序定义
     */

    /**
     * 获取参数
     *
     * @return 参数
     */
    default <T extends DBRoutineParam> List<T> getParams() {
        return (List<T>) this.getData("params");
    }

    /**
     * 设置参数
     *
     * @param params 参数
     */
    default <T extends DBRoutineParam> void setParams(List<T> params) {
        DBObjectUtil.setObject(this, "params", params);
    }

    /**
     * 获取修改前的参数列表
     *
     * @return 修改前的参数列表
     */
    default <T extends DBRoutineParam> List<T> getOriginalParams() {
        return (List<T>) this.getData("originalParams");
    }

    /**
     * 设置修改前的参数列表
     *
     * @param originalParams 修改前的参数列表
     */
    default <T extends DBRoutineParam> void setOriginalParams(List<T> originalParams) {
        DBObjectUtil.setObject(this, "originalParams", originalParams);
    }

    /**
     * 获取程序定义。
     *
     * @return 程序定义
     */
    default String getDefinition() {
        return this.getDataString("definition");
    }

    /**
     * 设置程序定义。
     *
     * @param definition 程序定义
     */
    default void setDefinition(String definition) {
        DBObjectUtil.setString(this, "definition", definition);
    }

    /**
     * 获取程序定义属性。
     *
     * @return 程序定义属性
     */
    default SimpleStringProperty definitionProperty() {
        return DBObjectUtil.stringProperty(this, "definition");
    }

    /**
     * 获取程序定义原始值。
     *
     * @return 原始程序定义
     */
    default String originalDefinition() {
        return this.getOriginalDataString("definition");
    }

    /**
     * 程序定义是否变更。
     *
     * @return 变更结果
     */
    default boolean isDefinitionChanged() {
        return this.checkOriginalData("definition", this.getDefinition());
    }

    /*
     * 程序创建定义
     */

    /**
     * 获取程序创建定义。
     *
     * @return 程序创建定义
     */
    default String getCreateDefinition() {
        return this.getDataString("createDefinition");
    }

    /**
     * 设置程序创建定义。
     *
     * @param createDefinition 程序创建定义
     */
    default void setCreateDefinition(String createDefinition) {
        DBObjectUtil.setString(this, "createDefinition", createDefinition);
    }

    /**
     * 获取程序创建定义属性。
     *
     * @return 程序创建定义属性
     */
    default SimpleStringProperty createDefinitionProperty() {
        return DBObjectUtil.stringProperty(this, "createDefinition");
    }

    /**
     * 获取程序创建定义原始值。
     *
     * @return 原始程序创建定义
     */
    default String originalCreateDefinition() {
        return this.getOriginalDataString("createDefinition");
    }

    /**
     * 程序创建定义是否变更。
     *
     * @return 变更结果
     */
    default boolean isCreateDefinitionChanged() {
        return this.checkOriginalData("createDefinition", this.getCreateDefinition());
    }

    /*
     * 具体名称（DB2 等支持重载的方言用 SPECIFICNAME 唯一标识例程）
     */

    /**
     * 获取具体名称。
     * <p>
     * DB2 使用 SPECIFICNAME 唯一标识同名重载例程；PostgreSQL 使用 pg_proc.oid
     * 的字符串形式作为重载定位标识。不支持该概念的方言返回空即可。
     *
     * @return 具体名称
     */
    default String getSpecificName() {
        return this.getDataString("specificName");
    }

    /**
     * 设置具体名称。
     *
     * @param specificName 具体名称
     */
    default void setSpecificName(String specificName) {
        this.putData("specificName", specificName);
    }

    /**
     * 获取具体名称属性。
     *
     * @return 具体名称属性
     */
    default SimpleStringProperty specificNameProperty() {
        return DBObjectUtil.stringProperty(this, "specificName");
    }

    /**
     * 获取原始签名。
     * <p>
     * 重载例程修改时，由客户端按定位标识从系统目录回读输入参数签名，
     * 供 SQL 生成器精确删除旧签名。非重载方言无需设置。
     *
     * @return 原始签名
     */
    default String getOriginalSignature() {
        return this.getDataString("originalSignature");
    }

    /**
     * 设置原始签名。
     *
     * @param originalSignature 原始签名
     */
    default void setOriginalSignature(String originalSignature) {
        this.putData("originalSignature", originalSignature);
    }

    /*
     * 注释与定义者
     */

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
     * 获取注释原始值。
     *
     * @return 原始注释
     */
    default String originalComment() {
        return this.getOriginalDataString("comment");
    }

    /**
     * 注释是否变更。
     *
     * @return 变更结果
     */
    default boolean isCommentChanged() {
        return this.checkOriginalData("comment", this.getComment());
    }

    /**
     * 获取定义者。
     *
     * @return 定义者
     */
    default String getDefiner() {
        return this.getDataString("definer");
    }

    /**
     * 设置定义者。
     *
     * @param definer 定义者
     */
    default void setDefiner(String definer) {
        DBObjectUtil.setString(this, "definer", definer);
    }

    /**
     * 获取定义者原始值。
     *
     * @return 原始定义者
     */
    default String originalDefiner() {
        return this.getOriginalDataString("definer");
    }

    /**
     * 定义者是否变更。
     *
     * @return 变更结果
     */
    default boolean isDefinerChanged() {
        return this.checkOriginalData("definer", this.getDefiner());
    }

    /*
     * 安全性与特征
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

    /**
     * 获取特征。
     *
     * @return 特征
     */
    default String getCharacteristic() {
        return this.getDataString("characteristic");
    }

    /**
     * 设置特征。
     *
     * @param characteristic 特征
     */
    default void setCharacteristic(String characteristic) {
        this.putData("characteristic", characteristic);
    }

    /**
     * 获取特征原始值。
     *
     * @return 原始特征
     */
    default String originalCharacteristic() {
        return this.getOriginalDataString("characteristic");
    }

    /**
     * 特征是否变更。
     *
     * @return 变更结果
     */
    default boolean isCharacteristicChanged() {
        return this.checkOriginalData("characteristic", this.getCharacteristic());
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
        this.setSpecificName(this.getSpecificName());
        this.setComment(this.getComment());
        this.setDefiner(this.getDefiner());
        this.setDefinition(this.getDefinition());
        this.setSecurityType(this.getSecurityType());
        this.setCharacteristic(this.getCharacteristic());
        this.setCreateDefinition(this.getCreateDefinition());
    }

    /**
     * 将另一程序结构的公共可变属性复制到当前对象。
     *
     * <p>名称、模式和库名标识对象身份，参数列表由对应实现自行复制。</p>
     *
     * @param routine 源程序结构，允许为 {@code null}
     */
    default void copyRoutine(DBRoutine routine) {
        if (routine == null) {
            return;
        }
        this.setName(routine.getName());
        this.setDbName(routine.getDbName());
        this.setSchema(routine.getSchema());
        this.setParams(routine.getParams());
        this.setComment(routine.getComment());
        this.setDefiner(routine.getDefiner());
        this.setDefinition(routine.getDefinition());
        this.setSpecificName(routine.getSpecificName());
        this.setSecurityType(routine.getSecurityType());
        this.setOriginalParams(routine.getOriginalParams());
        this.setCharacteristic(routine.getCharacteristic());
        this.setCreateDefinition(routine.getCreateDefinition());

    }
}

package cn.oyzh.fx.db.event;

import cn.oyzh.common.date.DateUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.util.DBUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import java.util.Date;

/**
 * 事件（调度器事件）接口，统一维护名称、模式、调度参数、状态、定义者、事件主体及创建定义
 * 的当前值、原始快照与变更状态。
 *
 * <p>调度参数（类型、循环值、循环类型、起止时间）的取值与解析方式由各数据库决定，
 * 本接口只负责存取与变更判断。</p>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public interface DBEvent extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject {

    /*
     * 调度类型
     */

    /**
     * 获取调度类型，取值 {@code ONE TIME} 或 {@code RECURRING}。
     *
     * @return 调度类型
     */
    default String getType() {
        return this.getDataString("type");
    }

    /**
     * 设置调度类型。
     *
     * @param type 调度类型
     */
    default void setType(String type) {
        DBObjectUtil.setString(this, "type", type);
    }

    /**
     * 判断是否为单次类型。
     *
     * @return 结果
     */
    default boolean isOnTimeType() {
        return StringUtil.equalsIgnoreCase("ONE TIME", this.getType());
    }

    /**
     * 判断是否为循环类型。
     *
     * @return 结果
     */
    default boolean isRecurringType() {
        return StringUtil.equalsIgnoreCase("RECURRING", this.getType());
    }

    /*
     * 循环参数
     */

    /**
     * 获取循环值。
     *
     * @return 循环值
     */
    default Integer getIntervalValue() {
        return this.getDataInteger("intervalValue");
    }

    /**
     * 设置循环值。
     *
     * @param intervalValue 循环值
     */
    default void setIntervalValue(Integer intervalValue) {
        DBObjectUtil.setObject(this, "intervalValue", intervalValue);
    }

    /**
     * 获取循环类型。
     *
     * @return 循环类型
     */
    default String getIntervalField() {
        return this.getDataString("intervalField");
    }

    /**
     * 设置循环类型。
     *
     * @param intervalField 循环类型
     */
    default void setIntervalField(String intervalField) {
        DBObjectUtil.setString(this, "intervalField", intervalField);
    }

    /*
     * 时间参数
     */

    /**
     * 获取执行时间。
     *
     * @return 执行时间
     */
    default Object getExecuteAt() {
        return this.getData("executeAt");
    }

    /**
     * 设置执行时间。
     *
     * @param executeAt 执行时间
     */
    default void setExecuteAt(Object executeAt) {
        this.putData("executeAt", executeAt);
    }

    /**
     * 获取格式化后的执行时间。
     *
     * @param dialect 方言，用于日期字面量包装
     * @return 执行时间
     */
    default Object executeAt(DBDialect dialect) {
        return this.formatDate(this.getExecuteAt(), dialect);
    }

    /**
     * 获取开始时间。
     *
     * @return 开始时间
     */
    default Object getStarts() {
        return this.getData("starts");
    }

    /**
     * 设置开始时间。
     *
     * @param starts 开始时间
     */
    default void setStarts(Object starts) {
        this.putData("starts", starts);
    }

    /**
     * 获取格式化后的开始时间。
     *
     * @param dialect 方言，用于日期字面量包装
     * @return 开始时间
     */
    default Object starts(DBDialect dialect) {
        return this.formatDate(this.getStarts(), dialect);
    }

    /**
     * 获取开始循环值。
     *
     * @return 开始循环值
     */
    default Integer getStartIntervalValue() {
        return this.getDataInteger("startIntervalValue");
    }

    /**
     * 设置开始循环值。
     *
     * @param startIntervalValue 开始循环值
     */
    default void setStartIntervalValue(Integer startIntervalValue) {
        DBObjectUtil.setObject(this, "startIntervalValue", startIntervalValue);
    }

    /**
     * 获取开始循环类型。
     *
     * @return 开始循环类型
     */
    default String getStartIntervalField() {
        return this.getDataString("startIntervalField");
    }

    /**
     * 设置开始循环类型。
     *
     * @param startIntervalField 开始循环类型
     */
    default void setStartIntervalField(String startIntervalField) {
        DBObjectUtil.setString(this, "startIntervalField", startIntervalField);
    }

    /**
     * 获取结束时间。
     *
     * @return 结束时间
     */
    default Object getEnds() {
        return this.getData("ends");
    }

    /**
     * 设置结束时间。
     *
     * @param ends 结束时间
     */
    default void setEnds(Object ends) {
        this.putData("ends", ends);
    }

    /**
     * 获取格式化后的结束时间。
     *
     * @param dialect 方言，用于日期字面量包装
     * @return 结束时间
     */
    default Object ends(DBDialect dialect) {
        return this.formatDate(this.getEnds(), dialect);
    }

    /**
     * 获取结束循环值。
     *
     * @return 结束循环值
     */
    default Integer getEndIntervalValue() {
        return this.getDataInteger("endIntervalValue");
    }

    /**
     * 设置结束循环值。
     *
     * @param endIntervalValue 结束循环值
     */
    default void setEndIntervalValue(Integer endIntervalValue) {
        DBObjectUtil.setObject(this, "endIntervalValue", endIntervalValue);
    }

    /**
     * 获取结束循环类型。
     *
     * @return 结束循环类型
     */
    default String getEndIntervalField() {
        return this.getDataString("endIntervalField");
    }

    /**
     * 设置结束循环类型。
     *
     * @param endIntervalField 结束循环类型
     */
    default void setEndIntervalField(String endIntervalField) {
        DBObjectUtil.setString(this, "endIntervalField", endIntervalField);
    }

    /*
     * 状态与定义者
     */

    /**
     * 获取事件状态，取值如 {@code ENABLED}、{@code DISABLED}、{@code SLAVESIDE_DISABLED}。
     *
     * @return 事件状态
     */
    default String getEventStatus() {
        return this.getDataString("eventStatus");
    }

    /**
     * 设置事件状态。
     *
     * @param eventStatus 事件状态
     */
    default void setEventStatus(String eventStatus) {
        DBObjectUtil.setString(this, "eventStatus", eventStatus);
    }

    /**
     * 判断事件是否启用。
     *
     * @return 结果
     */
    default boolean isEnable() {
        return StringUtil.equalsAnyIgnoreCase(this.getEventStatus(), "ENABLE", "ENABLED");
    }

    /**
     * 判断事件完成后是否保留。
     *
     * @return 结果
     */
    default boolean isPreserve() {
        return StringUtil.equalsIgnoreCase("PRESERVE", this.getOnCompletion());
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
     * 获取完成时动作。
     *
     * @return 完成时动作
     */
    default String getOnCompletion() {
        return this.getDataString("onCompletion");
    }

    /**
     * 设置完成时动作。
     *
     * @param onCompletion 完成时动作
     */
    default void setOnCompletion(String onCompletion) {
        DBObjectUtil.setString(this, "onCompletion", onCompletion);
    }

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

    /*
     * 事件主体
     */

    /**
     * 获取事件主体。
     *
     * @return 事件主体
     */
    default String getDefinition() {
        return this.getDataString("definition");
    }

    /**
     * 设置事件主体。
     *
     * @param definition 事件主体
     */
    default void setDefinition(String definition) {
        DBObjectUtil.setString(this, "definition", definition);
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
     * 设置创建定义，并从定义中解析定义者。
     *
     * @param createDefinition 创建定义
     */
    default void setCreateDefinition(String createDefinition) {
        this.putData("createDefinition", createDefinition);
        if (StringUtil.isNotBlank(createDefinition)) {
            String[] arr = createDefinition.split(" ");
            for (String string : arr) {
                if (StringUtil.startWithIgnoreCase(string, "DEFINER=")) {
                    this.setDefiner(string.substring(8));
                    break;
                }
            }
        }
    }

    /**
     * 获取创建定义原始值。
     *
     * @return 原始创建定义
     */
    default String originalCreateDefinition() {
        return this.getOriginalDataString("createDefinition");
    }

    /*
     * JavaFX 属性
     */

    /**
     * 获取调度类型属性。
     *
     * @return 调度类型属性
     */
    default SimpleStringProperty typeProperty() {
        return DBObjectUtil.stringProperty(this, "type");
    }

    /**
     * 获取循环值属性。
     *
     * @return 循环值属性
     */
    default SimpleIntegerProperty intervalValueProperty() {
        return DBObjectUtil.integerProperty(this, "intervalValue");
    }

    /**
     * 获取循环类型属性。
     *
     * @return 循环类型属性
     */
    default SimpleStringProperty intervalFieldProperty() {
        return DBObjectUtil.stringProperty(this, "intervalField");
    }

    /**
     * 获取执行时间属性。
     *
     * @return 执行时间属性
     */
    default SimpleObjectProperty<Object> executeAtProperty() {
        return DBObjectUtil.objectProperty(this, "executeAt", Object.class);
    }

    /**
     * 获取事件状态属性。
     *
     * @return 事件状态属性
     */
    default SimpleStringProperty eventStatusProperty() {
        return DBObjectUtil.stringProperty(this, "eventStatus");
    }

    /*
     * 聚合状态和复制
     */

    /**
     * 是否无效。
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName());
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setDbName(this.getDbName());
        this.setSchema(this.getSchema());
        this.setType(this.getType());
        this.setIntervalValue(this.getIntervalValue());
        this.setIntervalField(this.getIntervalField());
        this.setEventStatus(this.getEventStatus());
        this.setDefiner(this.getDefiner());
        this.setExecuteAt(this.getExecuteAt());
        this.setStarts(this.getStarts());
        this.setStartIntervalValue(this.getStartIntervalValue());
        this.setStartIntervalField(this.getStartIntervalField());
        this.setEnds(this.getEnds());
        this.setEndIntervalValue(this.getEndIntervalValue());
        this.setEndIntervalField(this.getEndIntervalField());
        this.setOnCompletion(this.getOnCompletion());
        this.setComment(this.getComment());
        this.setDefinition(this.getDefinition());
        this.setCreateDefinition(this.getCreateDefinition());
    }

    /**
     * 将另一事件的公共当前值复制到当前事件。
     *
     * @param event 源事件，允许为 {@code null}
     */
    default void copyEvent(DBEvent event) {
        if (event == null) {
            return;
        }
        this.setName(event.getName());
        this.setDbName(event.getDbName());
        this.setSchema(event.getSchema());
        this.setType(event.getType());
        this.setIntervalValue(event.getIntervalValue());
        this.setIntervalField(event.getIntervalField());
        this.setEventStatus(event.getEventStatus());
        this.setDefiner(event.getDefiner());
        this.setExecuteAt(event.getExecuteAt());
        this.setStarts(event.getStarts());
        this.setStartIntervalValue(event.getStartIntervalValue());
        this.setStartIntervalField(event.getStartIntervalField());
        this.setEnds(event.getEnds());
        this.setEndIntervalValue(event.getEndIntervalValue());
        this.setEndIntervalField(event.getEndIntervalField());
        this.setOnCompletion(event.getOnCompletion());
        this.setComment(event.getComment());
        this.setDefinition(event.getDefinition());
        this.setCreateDefinition(event.getCreateDefinition());
    }

    /**
     * 将日期值格式化为方言可识别的字面量。
     *
     * @param value   日期值
     * @param dialect 方言
     * @return 字面量
     */
    default Object formatDate(Object value, DBDialect dialect) {
        if (value instanceof Date date) {
            Object val = DateUtil.format(date, "yyyy-MM-dd HH:mm:ss");
            return DBUtil.wrapData(val, dialect);
        }
        return value;
    }
}

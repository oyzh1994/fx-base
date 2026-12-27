package cn.oyzh.fx.db.column;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBTableNameObject;
import cn.oyzh.fx.db.util.DBColumnUtil;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.StringProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 数据库列接口，统一维护列属性、当前值、原始值、变更状态及复制能力。
 *
 * @author oyzh
 * @since 2026-09-01
 */
public interface DBColumn extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject, DBTableNameObject {

    /**
     * 普通列类型。
     */
    String KIND_NORMAL = "NORMAL";

    /**
     * 生成列类型。
     */
    String KIND_GENERATED = "GENERATED";

    /*
     * 方言
     */

//    /**
//     * 获取字段所属数据库方言。
//     *
//     * @return 数据库方言
//     */
//    DBDialect getDialect();
    // 方言契约已上提到公共接口 DBDialectObject，此处保留原声明备查，待清理。

    /*
     * 字段类型
     */

    /**
     * 获取字段类型。
     *
     * @return 字段类型
     */
    default String getType() {
        return this.typeProperty().get();
    }

    /**
     * 设置字段类型。
     *
     * @param type 字段类型
     */
    default void setType(String type) {
        // 类型名保留数据库给出的原始大小写：PostgreSQL 用 FORMAT_TYPE 输出 "char"、character varying，
        // SQL Server 输出 nvarchar；统一大写会把引用标识符改坏（"char" 变成不存在的 "CHAR"）。
        // 类型比较一律用忽略大小写（DBColumnFieldManager#matchesType），不依赖这里的写法。
        // 原实现（已由下方取代，待清理）：
        // type = StringUtil.toUpperCase(StringUtil.trim(type));
        type = StringUtil.trim(type);
        this.typeProperty().set(type);
        this.putData("type", type);
    }

    /**
     * 获取字段类型属性。
     *
     * @return 字段类型属性
     */
    default StringProperty typeProperty() {
        return DBObjectUtil.stringProperty(this, "type");
    }

    /**
     * 获取字段类型原始值。
     *
     * @return 原始字段类型
     */
    default String originalType() {
        return this.getOriginalDataString("type");
    }

    /**
     * 获取字段类型原始值。
     *
     * @return 原始字段类型
     */
    default String getTypeOriginal() {
        return this.originalType();
    }

    /**
     * 字段类型是否变更。
     *
     * @return 变更结果
     */
    default boolean isTypeChanged() {
        return this.checkOriginalData("type", this.getType());
    }

    /*
     * 字段类型所属模式与类型编码
     */

    /**
     * 获取字段类型所属模式。
     *
     * @return 类型所属模式
     */
    default String getTypeOwner() {
        return this.getDataString("typeOwner");
    }

    /**
     * 设置字段类型所属模式。
     *
     * @param typeOwner 类型所属模式
     */
    default void setTypeOwner(String typeOwner) {
        this.putData("typeOwner", StringUtil.trim(typeOwner));
    }

    /**
     * 获取字段类型所属模式原始值。
     *
     * @return 原始类型所属模式
     */
    default String originalTypeOwner() {
        return this.getOriginalDataString("typeOwner");
    }

    /**
     * 获取字段类型所属模式原始值。
     *
     * @return 原始类型所属模式
     */
    default String getTypeOwnerOriginal() {
        return this.originalTypeOwner();
    }

    /**
     * 字段类型所属模式是否变更。
     *
     * @return 变更结果
     */
    default boolean isTypeOwnerChanged() {
        return this.checkOriginalData("typeOwner", this.getTypeOwner());
    }

    /**
     * 获取字段类型编码。
     *
     * @return 类型编码
     */
    default String getTypeCode() {
        return this.getDataString("typeCode");
    }

    /**
     * 设置字段类型编码。
     *
     * @param typeCode 类型编码
     */
    default void setTypeCode(String typeCode) {
        this.putData("typeCode", typeCode);
    }

    /**
     * 获取字段类型编码原始值。
     *
     * @return 原始类型编码
     */
    default String originalTypeCode() {
        return this.getOriginalDataString("typeCode");
    }

    /**
     * 获取字段类型编码原始值。
     *
     * @return 原始类型编码
     */
    default String getTypeCodeOriginal() {
        return this.originalTypeCode();
    }

    /**
     * 字段类型编码是否变更。
     *
     * @return 变更结果
     */
    default boolean isTypeCodeChanged() {
        return this.checkOriginalData("typeCode", this.getTypeCode());
    }

    /*
     * 长度、小数位和位置
     */

    /**
     * 获取字段长度。
     *
     * @return 字段长度
     */
    default Integer getSize() {
        return this.getDataInteger("size");
    }

    /**
     * 设置字段长度。
     *
     * @param size 字段长度
     */
    default void setSize(Integer size) {
        this.putData("size", size);
    }

    /**
     * 获取字段长度原始值。
     *
     * @return 原始字段长度
     */
    default Integer originalSize() {
        return this.getOriginalDataInteger("size");
    }

    /**
     * 获取字段长度原始值。
     *
     * @return 原始字段长度
     */
    default Integer getSizeOriginal() {
        return this.originalSize();
    }

    /**
     * 字段长度是否变更。
     *
     * @return 变更结果
     */
    default boolean isSizeChanged() {
        return this.checkOriginalData("size", this.getSize());
    }

    /**
     * 获取字段小数位。
     *
     * @return 小数位
     */
    default Integer getDigits() {
        return this.getDataInteger("digits");
    }

    /**
     * 设置字段小数位。
     *
     * @param digits 小数位
     */
    default void setDigits(Integer digits) {
        this.putData("digits", digits);
    }

    /**
     * 获取字段小数位原始值。
     *
     * @return 原始小数位
     */
    default Integer originalDigits() {
        return this.getOriginalDataInteger("digits");
    }

    /**
     * 获取字段小数位原始值。
     *
     * @return 原始小数位
     */
    default Integer getDigitsOriginal() {
        return this.originalDigits();
    }

    /**
     * 字段小数位是否变更。
     *
     * @return 变更结果
     */
    default boolean isDigitsChanged() {
        return this.checkOriginalData("digits", this.getDigits());
    }

    /**
     * 获取字段位置。
     *
     * @return 字段位置
     */
    default Integer getPosition() {
        return this.getDataInteger("position");
    }

    /**
     * 设置字段位置。
     *
     * @param position 字段位置
     */
    default void setPosition(Integer position) {
        this.putData("position", position);
    }

    /**
     * 获取字段位置原始值。
     *
     * @return 原始字段位置
     */
    default Integer originalPosition() {
        return this.getOriginalDataInteger("position");
    }

    /**
     * 字段位置是否变更。
     *
     * @return 变更结果
     */
    default boolean isPositionChanged() {
        return this.checkOriginalData("position", this.getPosition());
    }

    /*
     * 通用属性
     */

    /**
     * 获取字段是否可为空。
     *
     * @return 可为空返回 {@code true}
     */
    default Boolean getNullable() {
        return this.getDataBoolean("nullable");
    }

    /**
     * 设置字段是否可为空。
     *
     * @param nullable 是否可为空
     */
    default void setNullable(Boolean nullable) {
        this.putData("nullable", nullable);
    }

    /**
     * 获取字段是否可为空的原始值。
     *
     * @return 原始可为空状态
     */
    default Boolean originalNullable() {
        return this.getOriginalDataBoolean("nullable");
    }

    /**
     * 获取字段是否可为空的原始值。
     *
     * @return 原始可为空状态
     */
    default Boolean getNullableOriginal() {
        return this.originalNullable();
    }

    /**
     * 判断字段是否可为空。
     *
     * @return 可为空返回 {@code true}
     */
    default boolean isNullable() {
        return DBColumnUtil.isNullable(this.getDialect(), this.getNullable());
    }

    /**
     * 判断字段原始状态是否可为空。
     *
     * @return 原始状态可为空返回 {@code true}
     */
    default boolean isNullableOriginal() {
        Boolean original = this.originalNullable();
        return BooleanUtil.isTrue(original == null ? this.getNullable() : original);
    }

    /**
     * 字段可空状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isNullableChanged() {
        return this.checkOriginalData("nullable", this.getNullable());
    }

    /**
     * 获取字段是否无符号。
     *
     * @return 无符号状态
     */
    default Boolean getUnsigned() {
        return this.getDataBoolean("unsigned");
    }

    /**
     * 设置字段是否无符号。
     *
     * @param unsigned 是否无符号
     */
    default void setUnsigned(Boolean unsigned) {
        this.putData("unsigned", unsigned);
    }

    /**
     * 获取字段无符号状态原始值。
     *
     * @return 原始无符号状态
     */
    default Boolean originalUnsigned() {
        return this.getOriginalDataBoolean("unsigned");
    }

    /**
     * 获取字段无符号状态原始值。
     *
     * @return 原始无符号状态
     */
    default Boolean getUnsignedOriginal() {
        return this.originalUnsigned();
    }

    /**
     * 判断字段是否无符号。
     *
     * @return 无符号返回 {@code true}
     */
    default boolean isUnsigned() {
        return BooleanUtil.isTrue(this.getUnsigned());
    }

    /**
     * 字段无符号状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isUnsignedChanged() {
        return this.checkOriginalData("unsigned", this.getUnsigned());
    }

    /**
     * 获取字段是否填充零。
     *
     * @return 填充零状态
     */
    default Boolean getZeroFill() {
        return this.getDataBoolean("zeroFill");
    }

    /**
     * 设置字段是否填充零。
     *
     * @param zeroFill 是否填充零
     */
    default void setZeroFill(Boolean zeroFill) {
        this.putData("zeroFill", zeroFill);
    }

    /**
     * 获取字段填充零状态原始值。
     *
     * @return 原始填充零状态
     */
    default Boolean originalZeroFill() {
        return this.getOriginalDataBoolean("zeroFill");
    }

    /**
     * 判断字段是否填充零。
     *
     * @return 填充零返回 {@code true}
     */
    default boolean isZeroFill() {
        return BooleanUtil.isTrue(this.getZeroFill());
    }

    /**
     * 字段填充零状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isZeroFillChanged() {
        return this.checkOriginalData("zeroFill", this.getZeroFill());
    }

    /**
     * 获取字段是否随当前时间戳更新。
     *
     * @return 时间戳更新状态
     */
    default Boolean getUpdateOnCurrentTimestamp() {
        return this.getDataBoolean("updateOnCurrentTimestamp");
    }

    /**
     * 设置字段是否随当前时间戳更新。
     *
     * @param updateOnCurrentTimestamp 是否随当前时间戳更新
     */
    default void setUpdateOnCurrentTimestamp(Boolean updateOnCurrentTimestamp) {
        this.putData("updateOnCurrentTimestamp", updateOnCurrentTimestamp);
    }

    /**
     * 获取字段时间戳更新状态原始值。
     *
     * @return 原始时间戳更新状态
     */
    default Boolean originalUpdateOnCurrentTimestamp() {
        return this.getOriginalDataBoolean("updateOnCurrentTimestamp");
    }

    /**
     * 判断字段是否随当前时间戳更新。
     *
     * @return 随当前时间戳更新返回 {@code true}
     */
    default boolean isUpdateOnCurrentTimestamp() {
        return BooleanUtil.isTrue(this.getUpdateOnCurrentTimestamp());
    }

    /**
     * 字段时间戳更新状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isUpdateOnCurrentTimestampChanged() {
        return this.checkOriginalData("updateOnCurrentTimestamp", this.getUpdateOnCurrentTimestamp());
    }

    /*
     * 自动递增
     */

    /**
     * 获取字段是否自动递增。
     *
     * @return 自动递增状态
     */
    default Boolean getAutoIncrement() {
        return this.getDataBoolean("autoIncrement");
    }

    /**
     * 设置字段是否自动递增。
     *
     * @param autoIncrement 是否自动递增
     */
    default void setAutoIncrement(Boolean autoIncrement) {
        this.putData("autoIncrement", autoIncrement);
    }

    /**
     * 获取字段自动递增状态原始值。
     *
     * @return 原始自动递增状态
     */
    default Boolean originalAutoIncrement() {
        return this.getOriginalDataBoolean("autoIncrement");
    }

    /**
     * 获取字段自动递增状态原始值。
     *
     * @return 原始自动递增状态
     */
    default Boolean getAutoIncrementOriginal() {
        return this.originalAutoIncrement();
    }

    /**
     * 判断字段原始状态是否自动递增。
     *
     * @return 原始状态自动递增返回 {@code true}
     */
    default boolean isAutoIncrementOriginal() {
        return BooleanUtil.isTrue(this.originalAutoIncrement());
    }

    /**
     * 判断字段是否自动递增。
     *
     * @return 自动递增返回 {@code true}
     */
    default boolean isAutoIncrement() {
        return BooleanUtil.isTrue(this.getAutoIncrement());
    }

    /**
     * 字段自动递增状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isAutoIncrementChanged() {
        return this.checkOriginalData("autoIncrement", this.getAutoIncrement());
    }

    /**
     * 获取自动递增类型。
     *
     * @return 自动递增类型
     */
    default String getAutoIncrementType() {
        return this.getDataString("autoIncrementType");
    }

    /**
     * 设置自动递增类型。
     *
     * @param autoIncrementType 自动递增类型
     */
    default void setAutoIncrementType(String autoIncrementType) {
        this.putData("autoIncrementType", autoIncrementType);
    }

    /**
     * 获取自动递增类型原始值。
     *
     * @return 原始自动递增类型
     */
    default String originalAutoIncrementType() {
        return this.getOriginalDataString("autoIncrementType");
    }

    /**
     * 获取自动递增类型原始值。
     *
     * @return 原始自动递增类型
     */
    default String getAutoIncrementTypeOriginal() {
        return this.originalAutoIncrementType();
    }

    /**
     * 自动递增类型是否变更。
     *
     * @return 变更结果
     */
    default boolean isAutoIncrementTypeChanged() {
        return this.checkOriginalData("autoIncrementType", this.getAutoIncrementType());
    }

    /**
     * 判断自动递增类型是否为 IDENTITY。
     *
     * @return 是 IDENTITY 返回 {@code true}
     */
    default boolean isIdentityAutoIncrementType() {
        return DBColumnUtil.isIdentityAutoIncrementType(this.getDialect(), this.getAutoIncrementType());
    }

    /**
     * 获取自动递增触发器名称
     *
     * @return 结果
     */
    default String getAutoIncrementTriggerName() {
        return this.getDataString("autoIncrementTriggerName");
    }

    /**
     * 设置自动递增触发器名称
     *
     * @param autoIncrementTriggerName 自动递增触发器名称
     */
    default void setAutoIncrementTriggerName(String autoIncrementTriggerName) {
        this.putData("autoIncrementTriggerName", autoIncrementTriggerName);
    }

    /**
     * 获取自动递增触发器名称原始值。
     *
     * @return 原始自动递增触发器名称
     */
    default String originalAutoIncrementTriggerName() {
        return this.getOriginalDataString("autoIncrementTriggerName");
    }

    /**
     * 自动递增触发器名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isAutoIncrementTriggerNameChanged() {
        return this.checkOriginalData("autoIncrementTriggerName", this.getAutoIncrementTriggerName());
    }

    /**
     * 获取自动递增序列
     *
     * @return 结果
     */
    default String getAutoIncrementSequenceName() {
        return this.getDataString("autoIncrementSequenceName");
    }

    /**
     * 设置自动递增序列
     *
     * @param autoIncrementSequenceName 自动递增序列名称
     */
    default void setAutoIncrementSequenceName(String autoIncrementSequenceName) {
        this.putData("autoIncrementSequenceName", autoIncrementSequenceName);
    }

    /**
     * 获取自动递增序列原始值。
     *
     * @return 原始自动递增序列
     */
    default String originalAutoIncrementSequenceName() {
        return this.getOriginalDataString("autoIncrementSequenceName");
    }

    /**
     * 自动递增序列是否变更。
     *
     * @return 变更结果
     */
    default boolean isAutoIncrementSequenceNameChanged() {
        return this.checkOriginalData("autoIncrementSequenceName", this.getAutoIncrementSequenceName());
    }

    /*
     * 主键
     */

    /**
     * 获取字段是否为主键。
     *
     * @return 主键状态
     */
    default Boolean getPrimaryKey() {
        return this.primaryKeyProperty().get();
    }

    /**
     * 判断字段是否为主键。
     *
     * @return 主键返回 {@code true}
     */
    default boolean isPrimaryKey() {
        return BooleanUtil.isTrue(this.getPrimaryKey());
    }

    /**
     * 设置字段是否为主键。
     *
     * @param primaryKey 是否为主键
     */
    default void setPrimaryKey(boolean primaryKey) {
        this.primaryKeyProperty().set(primaryKey);
        this.putData("primaryKey", primaryKey);
    }

    /**
     * 获取字段主键属性。
     *
     * @return 主键属性
     */
    default SimpleBooleanProperty primaryKeyProperty() {
        return DBObjectUtil.booleanProperty(this, "primaryKey");
    }

    /**
     * 获取字段主键状态原始值。
     *
     * @return 原始主键状态
     */
    default Boolean originalPrimaryKey() {
        return this.getOriginalDataBoolean("primaryKey");
    }

    /**
     * 字段主键状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isPrimaryKeyChanged() {
        if (this.checkOriginalData("primaryKey", this.getPrimaryKey())
                || this.checkOriginalData("primaryKeySize", this.getPrimaryKeySize())) {
            return true;
        }
        if (this.isCreated() && this.isPrimaryKey()) {
            return true;
        }
        if (this.isNameChanged() && this.isPrimaryKey()) {
            return true;
        }
        return this.isDeleted() && this.isPrimaryKey();
    }

    /**
     * 解析数据库返回的主键标识。
     *
     * @param key 主键标识
     */
    default void parseKey(String key) {
        if (StringUtil.isEmpty(key)) {
            return;
        }
        this.setPrimaryKey("pri".equalsIgnoreCase(key));
    }

    /**
     * 获取主键长度。
     *
     * @return 主键长度
     */
    default Integer getPrimaryKeySize() {
        return this.getDataInteger("primaryKeySize");
    }

    /**
     * 设置主键长度。
     *
     * @param primaryKeySize 主键长度
     */
    default void setPrimaryKeySize(Integer primaryKeySize) {
        this.putData("primaryKeySize", primaryKeySize);
    }

    /**
     * 获取主键长度原始值。
     *
     * @return 原始主键长度
     */
    default Integer originalPrimaryKeySize() {
        return this.getOriginalDataInteger("primaryKeySize");
    }

    /**
     * 获取主键长度原始值。
     *
     * @return 原始主键长度
     */
    default Integer getPrimaryKeySizeOriginal() {
        return this.originalPrimaryKeySize();
    }

    /**
     * 主键长度是否变更。
     *
     * @return 变更结果
     */
    default boolean isPrimaryKeySizeChanged() {
        return this.checkOriginalData("primaryKeySize", this.getPrimaryKeySize());
    }

    /*
     * 默认值和字段值
     */

    /**
     * 获取字段默认值。
     *
     * @return 默认值
     */
    default Object getDefaultValue() {
        return this.getData("defaultValue");
    }

    /**
     * 设置字段默认值。
     *
     * @param defaultValue 默认值
     */
    default void setDefaultValue(Object defaultValue) {
        this.putData("defaultValue", defaultValue);
    }

    /**
     * 获取字段默认值原始值。
     *
     * @return 原始默认值
     */
    default Object originalDefaultValue() {
        return this.getOriginalData("defaultValue");
    }

    /**
     * 获取字段默认值字符串形式。
     *
     * @return 默认值字符串，默认值为空时返回 {@code null}
     */
    default String getDefaultValueString() {
        Object defaultValue = this.getDefaultValue();
        return defaultValue == null ? null : defaultValue.toString();
    }

    /**
     * 判断字段是否存在默认值。
     *
     * @return 存在默认值返回 {@code true}
     */
    default boolean hasDefaultValue() {
        return this.getDefaultValue() != null;
    }

    /**
     * 字段默认值是否变更。
     *
     * @return 变更结果
     */
    default boolean isDefaultValueChanged() {
        return this.checkOriginalData("defaultValue", this.getDefaultValue());
    }

    /**
     * 获取字段值。
     *
     * @return 字段值
     */
    default String getValue() {
        return this.valueProperty().get();
    }

    /**
     * 设置字段值。
     *
     * @param value 字段值
     */
    default void setValue(String value) {
        this.valueProperty().set(value);
        this.putData("value", value);
    }

    /**
     * 获取字段值属性。
     *
     * @return 字段值属性
     */
    default StringProperty valueProperty() {
        return DBObjectUtil.stringProperty(this, "value");
    }

    /**
     * 获取字段值原始值。
     *
     * @return 原始字段值
     */
    default String originalValue() {
        return this.getOriginalDataString("value");
    }

    /**
     * 字段值是否变更。
     *
     * @return 变更结果
     */
    default boolean isValueChanged() {
        return this.checkOriginalData("value", this.getValue());
    }

    /**
     * 获取字段值列表。
     *
     * <p>字段值按英文逗号拆分，并移除每个值首尾的单引号。</p>
     *
     * @return 字段值列表
     */
    default List<String> getValueList() {
        List<String> valueList = new ArrayList<>();
        if (this.getValue() != null) {
            List<String> list = StringUtil.split(this.getValue(), ",");
            for (String s : list) {
                String value = s.trim();
                if (value.startsWith("'") && value.endsWith("'")) {
                    valueList.add(value.substring(1, value.length() - 1));
                } else {
                    valueList.add(value);
                }
            }
        }
        return valueList;
    }

    /**
     * 获取按字段类型修正后的默认值。
     *
     * <p>公共实现保留序列表达式和普通默认值，具体方言可覆盖并完成数字、
     * 日期时间、布尔值及字面量包装等转换。</p>
     *
     * @return 修正后的默认值
     */
    default Object getDefaultValueFix() {
        Object defaultValue = this.getDefaultValue();
        if (defaultValue == null) {
            return null;
        }
        if (this.isDefaultValueSequence()) {
            return defaultValue;
        }
        return defaultValue;
    }

    /**
     * 判断字段默认值是否为序列表达式。
     *
     * @return 是序列表达式返回 {@code true}
     */
    default boolean isDefaultValueSequence() {
        Object defaultValue = this.getDefaultValue();
        return defaultValue instanceof String s
                && (StringUtil.endsWithIgnoreCase(s, ".NEXTVAL")
                || StringUtil.startWithIgnoreCase(s.trim(), "NEXT VALUE FOR "));
    }

    /**
     * 获取默认值表达式中的序列名称。
     *
     * @return 序列名称，默认值不是序列时返回 {@code null}
     */
    default String getSequenceName() {
        if (!this.isDefaultValueSequence()) {
            return null;
        }
        String def = this.getDefaultValue().toString().trim();
        if (StringUtil.startWithIgnoreCase(def, "NEXT VALUE FOR ")) {
            return def.substring("NEXT VALUE FOR ".length()).trim();
        }
        return def.substring(0, def.lastIndexOf("."));
    }

    /*
     * 虚拟列、生成列和注释
     */

    /**
     * 获取数据库元数据中的虚拟列状态。
     *
     * @return 虚拟列状态
     */
    default Boolean getVirtual() {
        return this.getDataBoolean("virtual");
    }

    /**
     * 判断字段是否为数据库元数据中的虚拟列。
     *
     * @return 虚拟列返回 {@code true}
     */
    default boolean isVirtual() {
        return DBColumnUtil.isVirtual(
                this.getDialect(), this.getGenerated(), this.getGeneratedStorage(), this.getVirtual());
    }

    /**
     * 设置字段是否为数据库元数据中的虚拟列。
     *
     * @param virtual 是否虚拟列
     */
    default void setVirtual(boolean virtual) {
        this.putData("virtual", virtual);
    }

    /**
     * 获取虚拟列状态原始值。
     *
     * @return 原始虚拟列状态
     */
    default Boolean originalVirtual() {
        return this.getOriginalDataBoolean("virtual");
    }

    /**
     * 虚拟列状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isVirtualChanged() {
        return this.checkOriginalData("virtual", this.getVirtual());
    }

    /**
     * 获取字段是否为生成列。
     *
     * @return 生成列状态
     */
    default Boolean getGenerated() {
        return this.getDataBoolean("generated");
    }

    /**
     * 判断字段是否为生成列。
     *
     * @return 生成列返回 {@code true}
     */
    default boolean isGenerated() {
        return BooleanUtil.isTrue(this.getGenerated());
    }

    /**
     * 设置字段是否为生成列。
     *
     * @param generated 是否生成列
     */
    default void setGenerated(boolean generated) {
        this.putData("generated", generated);
    }

    /**
     * 获取生成列状态原始值。
     *
     * @return 原始生成列状态
     */
    default Boolean originalGenerated() {
        return this.getOriginalDataBoolean("generated");
    }

    /**
     * 判断字段原始状态是否为生成列。
     *
     * @return 原始状态为生成列返回 {@code true}
     */
    default boolean isGeneratedOriginal() {
        return BooleanUtil.isTrue(this.originalGenerated());
    }

    /**
     * 生成列状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isGeneratedChanged() {
        return this.checkOriginalData("generated", this.getGenerated());
    }

    /**
     * 获取生成列表达式。
     *
     * @return 生成列表达式
     */
    default String getGeneratedExpression() {
        return this.getDataString("generatedExpression");
    }

    /**
     * 设置生成列表达式。
     * <p>
     * 表达式与「是否生成列」是同一份语义：只要写入了非空表达式就视为生成列，
     * 避免调用方只设置表达式而遗漏 {@link #setGenerated(boolean)}，导致建表/改表时
     * 生成列子句被静默丢弃。清空表达式不会反向修改生成列标志。
     *
     * @param generatedExpression 生成列表达式
     */
    default void setGeneratedExpression(String generatedExpression) {
        this.putData("generatedExpression", generatedExpression);
        if (StringUtil.isNotBlank(generatedExpression)) {
            this.setGenerated(true);
        }
    }

    /**
     * 获取生成列表达式原始值。
     *
     * @return 原始生成列表达式
     */
    default String originalGeneratedExpression() {
        return this.getOriginalDataString("generatedExpression");
    }

    /**
     * 生成列表达式是否变更。
     *
     * @return 变更结果
     */
    default boolean isGeneratedExpressionChanged() {
        return this.checkOriginalData("generatedExpression", this.getGeneratedExpression());
    }

    /**
     * 获取生成列存储方式。
     *
     * @return 生成列存储方式
     */
    default String getGeneratedStorage() {
        return this.getDataString("generatedStorage");
    }

    /**
     * 设置生成列存储方式。
     *
     * @param generatedStorage 生成列存储方式
     */
    default void setGeneratedStorage(String generatedStorage) {
        this.putData("generatedStorage", generatedStorage);
    }

    /**
     * 获取生成列存储方式原始值。
     *
     * @return 原始生成列存储方式
     */
    default String originalGeneratedStorage() {
        return this.getOriginalDataString("generatedStorage");
    }

    /**
     * 生成列存储方式是否变更。
     *
     * @return 变更结果
     */
    default boolean isGeneratedStorageChanged() {
        return this.checkOriginalData("generatedStorage", this.getGeneratedStorage());
    }

    /**
     * 获取字段注释。
     *
     * @return 字段注释
     */
    default String getComment() {
        return this.getDataString("comment");
    }

    /**
     * 设置字段注释。
     *
     * @param comment 字段注释
     */
    default void setComment(String comment) {
        this.putData("comment", comment);
    }

    /**
     * 获取字段注释原始值。
     *
     * @return 原始字段注释
     */
    default String originalComment() {
        return this.getOriginalDataString("comment");
    }

    /**
     * 判断字段是否存在注释。
     *
     * @return 存在注释返回 {@code true}
     */
    default boolean hasComment() {
        return this.getComment() != null;
    }

    /**
     * 字段注释是否变更。
     *
     * @return 变更结果
     */
    default boolean isCommentChanged() {
        return this.checkOriginalData("comment", this.getComment());
    }

    /*
     * 字符集和排序规则
     */

    /**
     * 获取字段字符集。
     *
     * @return 字段字符集
     */
    default String getCharset() {
        return this.getDataString("charset");
    }

    /**
     * 设置字段字符集。
     *
     * @param charset 字段字符集
     */
    default void setCharset(String charset) {
        this.putData("charset", charset);
    }

    /**
     * 获取字段字符集原始值。
     *
     * @return 原始字段字符集
     */
    default String originalCharset() {
        return this.getOriginalDataString("charset");
    }

    /**
     * 字段字符集是否变更。
     *
     * @return 变更结果
     */
    default boolean isCharsetChanged() {
        return this.checkOriginalData("charset", this.getCharset());
    }

    /**
     * 获取字段排序规则。
     *
     * @return 字段排序规则
     */
    default String getCollation() {
        return this.getDataString("collation");
    }

    /**
     * 设置字段排序规则。
     *
     * @param collation 字段排序规则
     */
    default void setCollation(String collation) {
        this.putData("collation", collation);
    }

    /**
     * 获取字段排序规则原始值。
     *
     * @return 原始字段排序规则
     */
    default String originalCollation() {
        return this.getOriginalDataString("collation");
    }

    /**
     * 字段排序规则是否变更。
     *
     * @return 变更结果
     */
    default boolean isCollationChanged() {
        return this.checkOriginalData("collation", this.getCollation());
    }

    /*
     * 字段类型能力
     */

    /**
     * 判断当前字段是否支持自动递增。
     *
     * @return 支持自动递增返回 {@code true}
     */
    default boolean supportAutoIncrement() {
        return !this.isGenerated() && DBColumnFieldManager.supportAutoIncrement(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否支持长整数。
     *
     * @return 支持长整数返回 {@code true}
     */
    default boolean supportBigInteger() {
        return DBColumnFieldManager.supportBigInteger(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否为二进制类型。
     *
     * @return 二进制类型返回 {@code true}
     */
    default boolean supportBinary() {
        return DBColumnFieldManager.supportBinary(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否为 BIT 类型。
     *
     * @return BIT 类型返回 {@code true}
     */
    default boolean supportBit() {
        return DBColumnFieldManager.supportBit(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否为布尔类型。
     *
     * @return 布尔类型返回 {@code true}
     */
    default boolean supportBoolean() {
        return DBColumnUtil.supportBoolean(this.getDialect(), this.getType(), this.getSize());
    }

    /**
     * 判断当前字段类型是否支持字符集。
     *
     * @return 支持字符集返回 {@code true}
     */
    default boolean supportCharset() {
        return DBColumnFieldManager.supportCharset(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段是否支持默认值。
     *
     * @return 支持默认值返回 {@code true}
     */
    default boolean supportDefaultValue() {
        return !this.isGenerated() && DBColumnFieldManager.supportDefaultValue(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否支持小数位。
     *
     * @return 支持小数位返回 {@code true}
     */
    default boolean supportDigits() {
        return DBColumnFieldManager.supportDigits(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否为枚举类型。
     *
     * @return 枚举类型返回 {@code true}
     */
    default boolean supportEnum() {
        return DBColumnFieldManager.supportEnum(this.getDialect(), this.getType());
    }

    /**
     * 判断是否supportGenerated
     *
     * @return 是否满足条件
     */
    default boolean supportGenerated() {
        return false;
    }

    /**
     * 判断当前字段类型是否支持几何数据。
     *
     * @return 支持几何数据返回 {@code true}
     */
    default boolean supportGeometry() {
        return DBColumnFieldManager.supportGeometry(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否为整数。
     *
     * @return 整数类型返回 {@code true}
     */
    default boolean supportInteger() {
        return DBColumnFieldManager.supportInteger(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否支持 JSON。
     *
     * @return 支持 JSON 返回 {@code true}
     */
    default boolean supportJson() {
        return DBColumnFieldManager.supportJson(this.getDialect(), this.getType()) || this.isObjectType();
    }

    /**
     * 判断当前字段类型是否支持 JSON 数组。
     *
     * @return 支持 JSON 数组返回 {@code true}
     */
    default boolean supportJsonArray() {
        return DBColumnFieldManager.supportJsonArray(this.getDialect(), this.getType()) || this.isCollectionType();
    }

    /**
     * 判断当前字段类型是否支持键长度。
     *
     * @return 支持键长度返回 {@code true}
     */
    default boolean supportKeySize() {
        return DBColumnFieldManager.supportKeySize(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否支持长度。
     *
     * @return 支持长度返回 {@code true}
     */
    default boolean supportSize() {
        return DBColumnFieldManager.supportSize(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否为字符串类型。
     *
     * @return 字符串类型返回 {@code true}
     */
    default boolean supportString() {
        return DBColumnFieldManager.supportString(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否为文本类型。
     *
     * @return 文本类型返回 {@code true}
     */
    default boolean supportText() {
        return DBColumnFieldManager.supportText(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段是否支持时间戳。
     *
     * @return 支持时间戳返回 {@code true}
     */
    default boolean supportTimestamp() {
        return this.isDateTimeType()
                || DBColumnFieldManager.supportTimestamp(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否支持无符号。
     *
     * @return 支持无符号返回 {@code true}
     */
    default boolean supportUnsigned() {
        return DBColumnFieldManager.supportUnsigned(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段是否支持编辑临时值。
     *
     * @return 支持临时值返回 {@code true}
     */
    default boolean supportValue() {
        return DBColumnFieldManager.supportValue(this.getDialect(), this.getType());
    }

    /**
     * 判断当前字段类型是否支持填充零。
     *
     * @return 支持填充零返回 {@code true}
     */
    default boolean supportZeroFill() {
        return DBColumnFieldManager.supportZeroFill(this.getDialect(), this.getType());
    }

    /*
     * 类型值辅助
     */

    /**
     * 获取推荐长度
     *
     * @return 推荐长度
     */
    default Integer suggestSize() {
        return DBColumnFieldManager.suggestSize(this.getDialect(), this.getType());
    }

    /**
     * 获取当前字段类型的最小值。
     *
     * @return 最小值，不支持时返回 {@code null}
     */
    default Long minValue() {
        return DBColumnFieldManager.minValue(this.getDialect(), this.getType());
    }

    /**
     * 获取当前字段类型的最大值。
     *
     * @return 最大值，不支持时返回 {@code null}
     */
    default Long maxValue() {
        return DBColumnFieldManager.maxValue(this.getDialect(), this.getType());
    }

    /**
     * 获取当前字段类型的示例值。
     *
     * @return 示例值，不支持时返回 {@code null}
     */
    default Object exampleValue() {
        return DBColumnFieldManager.exampleValue(this.getDialect(), this.getType());
    }

    /*
     * 类型判定
     */

    /**
     * 判断字段是否为年份类型。
     *
     * @return 年份类型返回 {@code true}
     */
    default boolean isYearType() {
        return DBColumnUtil.isYearType(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为时间类型。
     *
     * @return 时间类型返回 {@code true}
     */
    default boolean isTimeType() {
        return DBColumnUtil.isTimeType(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为日期类型。
     *
     * @return 日期类型返回 {@code true}
     */
    default boolean isDateType() {
        return DBColumnUtil.isDateType(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为日期时间类型。
     *
     * @return 日期时间类型返回 {@code true}
     */
    default boolean isDateTimeType() {
        return DBColumnUtil.isDateTimeType(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为几何类型。
     *
     * @return 几何类型返回 {@code true}
     */
    default boolean isGeometryType() {
        return DBColumnUtil.isGeometryType(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为枚举类型。
     *
     * @return 枚举类型返回 {@code true}
     */
    default boolean isEnumType() {
        return DBColumnUtil.isEnumType(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为 SET 类型。
     *
     * @return SET 类型返回 {@code true}
     */
    default boolean isSetType() {
        return DBColumnUtil.isSetType(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为 SQL Server rowversion 类型。
     *
     * @return rowversion 类型返回 {@code true}
     */
    default boolean isRowVersion() {
        return DBColumnUtil.isRowVersion(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为 BFILE 类型。
     *
     * @return BFILE 类型返回 {@code true}
     */
    default boolean isBfile() {
        return DBColumnUtil.isBfile(this.getDialect(), this.getType());
    }

    /**
     * 判断字段是否为 XML 类型。
     *
     * @return XML 类型返回 {@code true}
     */
    default boolean isXmlType() {
        return DBColumnUtil.isXmlType(this.getDialect(), this.getType());
    }

    /**
     * 是否对象类型
     *
     * @return 结果
     */
    default boolean isObjectType() {
        return DBColumnUtil.isObjectType(this.getDialect(), this.getTypeCode());
    }

    /**
     * 是否集合类型
     *
     * @return 结果
     */
    default boolean isCollectionType() {
        return DBColumnUtil.isCollectionType(this.getDialect(), this.getTypeCode());
    }

    /**
     * 判断字段是否为 ANYDATA 类型。
     *
     * @return ANYDATA 类型返回 {@code true}
     */
    default boolean isAnyDataType() {
        return DBColumnUtil.isAnyDataType(this.getDialect(), this.getTypeCode());
    }

    /**
     * 判断字段是否允许参与 DML 写入。
     *
     * @return 允许写入返回 {@code true}
     */
    default boolean isDmlWritable() {
        return !this.isGenerated();
    }

    /**
     * 判断字段定义是否无效。
     *
     * @return 名称或类型为空时返回 {@code true}
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName())
                || StringUtil.isBlank(this.getType())
                || (this.isGenerated() && StringUtil.isBlank(this.getGeneratedExpression()));
    }

    /*
     * 聚合状态和复制
     */

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setType(this.getType());
        this.setTypeOwner(this.getTypeOwner());
        this.setTypeCode(this.getTypeCode());
        this.setSize(this.getSize());
        this.setValue(this.getValue());
        this.setDbName(this.getDbName());
        this.setSchema(this.getSchema());
        this.setDigits(this.getDigits());
        this.setComment(this.getComment());
        this.setCharset(this.getCharset());
        this.setNullable(this.getNullable());
        this.setUnsigned(this.getUnsigned());
        this.setPosition(this.getPosition());
        this.setZeroFill(this.getZeroFill());
        this.setCollation(this.getCollation());
        this.setTableName(this.getTableName());
        this.setPrimaryKey(this.isPrimaryKey());
        this.setAutoIncrement(this.getAutoIncrement());
        this.setAutoIncrementType(this.getAutoIncrementType());
        this.setAutoIncrementTriggerName(this.getAutoIncrementTriggerName());
        this.setAutoIncrementSequenceName(this.getAutoIncrementSequenceName());
        this.setPrimaryKeySize(this.getPrimaryKeySize());
        this.setDefaultValue(this.getDefaultValue());
        this.setVirtual(this.isVirtual());
        this.setGenerated(this.isGenerated());
        this.setGeneratedExpression(this.getGeneratedExpression());
        this.setGeneratedStorage(this.getGeneratedStorage());
        this.setUpdateOnCurrentTimestamp(this.getUpdateOnCurrentTimestamp());
    }

    /**
     * 判断字段结构是否变更。
     *
     * <p>主键及其长度单独通过主键变更流程处理，不纳入普通字段结构变更。</p>
     *
     * @return 存在普通字段变更时返回 {@code true}
     */
    default boolean isColumnChanged() {
        for (Map.Entry<String, Boolean> entry : this.changedFlag().entrySet()) {
            if (BooleanUtil.isTrue(entry.getValue())
                    && !StringUtil.equalsAny(entry.getKey(), "primaryKey", "primaryKeySize")) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将另一字段的公共当前值复制到当前字段。
     *
     * @param column 源字段，允许为 {@code null}
     */
    default void copyColumn(DBColumn column) {
        if (column == null) {
            return;
        }
        this.setName(column.getName());
        this.setType(column.getType());
        this.setTypeOwner(column.getTypeOwner());
        this.setTypeCode(column.getTypeCode());
        this.setSize(column.getSize());
        this.setValue(column.getValue());
        this.setSchema(column.getSchema());
        this.setDigits(column.getDigits());
        this.setDbName(column.getDbName());
        this.setVirtual(column.isVirtual());
        this.setComment(column.getComment());
        this.setCharset(column.getCharset());
        this.setPosition(column.getPosition());
        this.setNullable(column.getNullable());
        this.setUnsigned(column.getUnsigned());
        this.setZeroFill(column.getZeroFill());
        this.setGenerated(column.isGenerated());
        this.setCollation(column.getCollation());
        this.setTableName(column.getTableName());
        this.setPrimaryKey(column.isPrimaryKey());
        this.setDefaultValue(column.getDefaultValue());
        this.setAutoIncrement(column.getAutoIncrement());
        this.setPrimaryKeySize(column.getPrimaryKeySize());
        this.setGeneratedStorage(column.getGeneratedStorage());
        this.setAutoIncrementType(column.getAutoIncrementType());
        this.setGeneratedExpression(column.getGeneratedExpression());
        this.setAutoIncrementTriggerName(column.getAutoIncrementTriggerName());
        this.setAutoIncrementSequenceName(column.getAutoIncrementSequenceName());
        this.setUpdateOnCurrentTimestamp(column.getUpdateOnCurrentTimestamp());
    }
}

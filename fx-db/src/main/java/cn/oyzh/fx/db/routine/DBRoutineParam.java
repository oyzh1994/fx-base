package cn.oyzh.fx.db.routine;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.StringProperty;

import java.util.Locale;

/**
 * 存储过程/函数参数接口，统一维护名称、类型、模式、长度、小数位、值、字符集、
 * 排序及位置的当前值、原始快照与变更状态。
 *
 * <p>参数是否属于返回值、参数定义语句以及界面组件因各数据库而异，保留在对应实现中。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBRoutineParam extends DBNameObject, DBDialectObject {

    /*
     * 类型
     */

    /**
     * 获取类型。
     *
     * @return 类型
     */
    default String getType() {
        return this.getDataString("type");
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    default void setType(String type) {
        DBObjectUtil.setString(this, "type", this.normalizeType(type));
    }

    /**
     * 获取类型属性。
     *
     * @return 类型属性
     */
    default StringProperty typeProperty() {
        return DBObjectUtil.stringProperty(this, "type");
    }

    /**
     * 获取类型原始值。
     *
     * @return 原始类型
     */
    default String originalType() {
        return this.getOriginalDataString("type");
    }

    /**
     * 类型是否变更。
     *
     * @return 变更结果
     */
    default boolean isTypeChanged() {
        return this.checkOriginalData("type", this.getType());
    }

    /**
     * 类型规范化扩展点。
     *
     * @param type 类型
     * @return 规范化后的类型
     */
    default String normalizeType(String type) {
        return StringUtil.trim(type);
    }

    /*
     * 模式
     */

    /**
     * 获取模式。
     *
     * @return 模式
     */
    default String getMode() {
        return this.getDataString("mode");
    }

    /**
     * 设置模式。
     *
     * @param mode 模式
     */
    default void setMode(String mode) {
        DBObjectUtil.setString(this, "mode", this.normalizeMode(mode));
    }

    /**
     * 模式规范化扩展点。
     *
     * @param mode 模式
     * @return 规范化后的模式
     */
    default String normalizeMode(String mode) {
        return StringUtil.trim(mode);
    }

    /**
     * 获取模式属性。
     *
     * @return 模式属性
     */
    default StringProperty modeProperty() {
        return DBObjectUtil.stringProperty(this, "mode");
    }

    /**
     * 获取模式原始值。
     *
     * @return 原始模式
     */
    default String originalMode() {
        return this.getOriginalDataString("mode");
    }

    /**
     * 模式是否变更。
     *
     * @return 变更结果
     */
    default boolean isModeChanged() {
        return this.checkOriginalData("mode", this.getMode());
    }

    /*
     * 长度
     */

    /**
     * 获取长度。
     *
     * @return 长度
     */
    default Integer getSize() {
        return this.getDataInteger("size");
    }

    /**
     * 设置长度。
     *
     * @param size 长度
     */
    default void setSize(Integer size) {
        DBObjectUtil.setInteger(this, "size", size);
    }

    /**
     * 获取长度属性。
     *
     * @return 长度属性
     */
    default SimpleIntegerProperty sizeProperty() {
        return DBObjectUtil.integerProperty(this, "size");
    }

    /**
     * 获取长度原始值。
     *
     * @return 原始长度
     */
    default Integer originalSize() {
        return this.getOriginalDataInteger("size");
    }

    /**
     * 长度是否变更。
     *
     * @return 变更结果
     */
    default boolean isSizeChanged() {
        return this.checkOriginalData("size", this.getSize());
    }

    /*
     * 小数位
     */

    /**
     * 获取小数位。
     *
     * @return 小数位
     */
    default Integer getDigits() {
        return this.getDataInteger("digits");
    }

    /**
     * 设置小数位。
     *
     * @param digits 小数位
     */
    default void setDigits(Integer digits) {
        DBObjectUtil.setInteger(this, "digits", digits);
    }

    /**
     * 获取小数位属性。
     *
     * @return 小数位属性
     */
    default SimpleIntegerProperty digitsProperty() {
        return DBObjectUtil.integerProperty(this, "digits");
    }

    /**
     * 获取小数位原始值。
     *
     * @return 原始小数位
     */
    default Integer originalDigits() {
        return this.getOriginalDataInteger("digits");
    }

    /**
     * 小数位是否变更。
     *
     * @return 变更结果
     */
    default boolean isDigitsChanged() {
        return this.checkOriginalData("digits", this.getDigits());
    }

    /*
     * 值
     */

    /**
     * 获取值。
     *
     * @return 值
     */
    default String getValue() {
        return this.getDataString("value");
    }

    /**
     * 设置值。
     *
     * @param value 值
     */
    default void setValue(String value) {
        DBObjectUtil.setString(this, "value", value);
    }

    /**
     * 获取值属性。
     *
     * @return 值属性
     */
    default StringProperty valueProperty() {
        return DBObjectUtil.stringProperty(this, "value");
    }

    /**
     * 获取值原始值。
     *
     * @return 原始值
     */
    default String originalValue() {
        return this.getOriginalDataString("value");
    }

    /**
     * 值是否变更。
     *
     * @return 变更结果
     */
    default boolean isValueChanged() {
        return this.checkOriginalData("value", this.getValue());
    }

    /*
     * 字符集
     */

    /**
     * 获取字符集。
     *
     * @return 字符集
     */
    default String getCharset() {
        return this.getDataString("charset");
    }

    /**
     * 设置字符集。
     *
     * @param charset 字符集
     */
    default void setCharset(String charset) {
        DBObjectUtil.setString(this, "charset", this.normalizeCharset(charset));
    }

    /**
     * 获取字符集属性。
     *
     * @return 字符集属性
     */
    default StringProperty charsetProperty() {
        return DBObjectUtil.stringProperty(this, "charset");
    }

    /**
     * 获取字符集原始值。
     *
     * @return 原始字符集
     */
    default String originalCharset() {
        return this.getOriginalDataString("charset");
    }

    /**
     * 字符集是否变更。
     *
     * @return 变更结果
     */
    default boolean isCharsetChanged() {
        return this.checkOriginalData("charset", this.getCharset());
    }

    /**
     * 字符集规范化扩展点，默认转为大写。
     *
     * @param charset 字符集
     * @return 规范化后的字符集
     */
    default String normalizeCharset(String charset) {
        return charset == null ? null : charset.toUpperCase(Locale.ROOT);
    }

    /*
     * 排序
     */

    /**
     * 获取排序。
     *
     * @return 排序
     */
    default String getCollation() {
        return this.getDataString("collation");
    }

    /**
     * 设置排序。
     *
     * @param collation 排序
     */
    default void setCollation(String collation) {
        DBObjectUtil.setString(this, "collation", this.normalizeCollation(collation));
    }

    /**
     * 获取排序属性。
     *
     * @return 排序属性
     */
    default StringProperty collationProperty() {
        return DBObjectUtil.stringProperty(this, "collation");
    }

    /**
     * 获取排序原始值。
     *
     * @return 原始排序
     */
    default String originalCollation() {
        return this.getOriginalDataString("collation");
    }

    /**
     * 排序是否变更。
     *
     * @return 变更结果
     */
    default boolean isCollationChanged() {
        return this.checkOriginalData("collation", this.getCollation());
    }

    /**
     * 排序规范化扩展点，默认转为大写。
     *
     * @param collation 排序
     * @return 规范化后的排序
     */
    default String normalizeCollation(String collation) {
        return collation == null ? null : collation.toUpperCase(Locale.ROOT);
    }

    /*
     * 位置
     */

    /**
     * 获取位置。
     *
     * @return 位置
     */
    default Integer getPosition() {
        return this.getDataInteger("position");
    }

    /**
     * 设置位置。
     *
     * @param position 位置
     */
    default void setPosition(Integer position) {
        DBObjectUtil.setInteger(this, "position", position);
    }

    /**
     * 获取位置属性。
     *
     * @return 位置属性
     */
    default SimpleIntegerProperty positionProperty() {
        return DBObjectUtil.integerProperty(this, "position");
    }

    /**
     * 获取位置原始值。
     *
     * @return 原始位置
     */
    default Integer originalPosition() {
        return this.getOriginalDataInteger("position");
    }

    /**
     * 位置是否变更。
     *
     * @return 变更结果
     */
    default boolean isPositionChanged() {
        return this.checkOriginalData("position", this.getPosition());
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
        this.setType(this.getType());
        this.setMode(this.getMode());
        this.setSize(this.getSize());
        this.setDigits(this.getDigits());
        this.setValue(this.getValue());
        this.setCharset(this.getCharset());
        this.setCollation(this.getCollation());
        this.setPosition(this.getPosition());
    }

    /**
     * 将另一参数的公共可变属性复制到当前参数。
     *
     * <p>名称标识参数身份，不在此复制。</p>
     *
     * @param param 源参数，允许为 {@code null}
     */
    default void copyParam(DBRoutineParam param) {
        if (param == null) {
            return;
        }
        this.setType(param.getType());
        this.setMode(param.getMode());
        this.setSize(param.getSize());
        this.setDigits(param.getDigits());
        this.setValue(param.getValue());
        this.setCharset(param.getCharset());
        this.setCollation(param.getCollation());
        this.setPosition(param.getPosition());
    }

    /**
     * 是否为返回值参数
     *
     * @return 结果
     */
    default boolean isReturnParam() {
        return false;
    }

    /**
     * 获取字段定义
     *
     * @return 字段定义
     */
    default String getDefinition() {
        return this.getDefinition(false);
    }

    /**
     * 获取字段定义
     *
     * @param mode 包含mode类型
     * @return 字段定义
     */
    default String getDefinition(boolean mode) {
        return null;
    }

    /**
     * 获取类型定义（用于函数返回类型）。
     *
     * @return 类型定义
     */
    default String getTypeDefinition() {
        return null;
    }
}

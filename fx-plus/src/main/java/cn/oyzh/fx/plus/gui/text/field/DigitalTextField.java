package cn.oyzh.fx.plus.gui.text.field;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.NumberUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.gui.skin.DigitalTextFieldSkin;
import cn.oyzh.fx.plus.converter.DigitalConverter;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

/**
 * 数字文本输入框
 *
 * @author oyzh
 * @since 2023-12-27
 */
public abstract class DigitalTextField extends LimitTextField {

    /**
     * 最大值
     */
    protected Number maxVal;

    /**
     * 最小值
     */
    protected Number minVal;

    /**
     * 递进值
     */
    protected Number step = 1;

    /**
     * 获取最大值。
     *
     * @return 最大值
     */
    public Number getMaxVal() {
        return maxVal;
    }

    /**
     * 设置最大值。
     *
     * @param maxVal 最大值
     */
    public void setMaxVal(Number maxVal) {
        this.maxVal = maxVal;
    }

    /**
     * 获取最小值。
     *
     * @return 最小值
     */
    public Number getMinVal() {
        return minVal;
    }

    /**
     * 设置最小值。
     *
     * @param minVal 最小值
     */
    public void setMinVal(Number minVal) {
        this.minVal = minVal;
    }

    /**
     * 获取步进。
     *
     * @return 步进
     */
    public Number getStep() {
        return step;
    }

    /**
     * 设置步进。
     *
     * @param step 步进
     */
    public void setStep(Number step) {
        this.step = step;
    }

    /**
     * 获取文本格式器
     *
     * @return 文本格式器
     */
    public TextFormatter<String> textFormatter() {
        return textFormatter;
    }

    /**
     * 文本格式器
     */
    protected TextFormatter<String> textFormatter;

    /**
     * 构造数字文本输入框
     *
     * @param maxLen 最大长度
     */
    public DigitalTextField(Long maxLen) {
        this.setMaxLen(maxLen);
    }

    /**
     * 获取数字转换器
     *
     * @return 数字转换器
     */
    protected abstract DigitalConverter getConverter();

    /**
     * 值变化
     *
     * @param newVal 新值
     */
    protected void valueChanged(String newVal) {
        // 检查新值是否有效
        if (StringUtil.isNotBlank(newVal)) {
            // 获取当前皮肤
            DigitalTextFieldSkin skin = this.skin();
            // 解析值
            Number number = NumberUtil.parseNumber(newVal);
            // 判断新值是否小于等于最小值，如果是则禁用减号按钮
            if (this.minVal != null && NumberUtil.isLTEq(number, this.minVal)) {
                skin.disableDecrButton();
            } else {
                // 否则启用减号按钮
                skin.enableDecrButton();
            }
            // 判断新值是否大于等于最大值，如果是则禁用加号按钮
            if (this.maxVal != null && NumberUtil.isGTEq(number, this.maxVal)) {
                skin.disableIncrButton();
            } else {
                // 否则启用加号按钮
                skin.enableIncrButton();
            }
        }
    }

    /**
     * 获取byte值
     *
     * @return byte值
     */
    public Byte getByteValue() {
        Number val = this.value();
        return val == null ? null : val.byteValue();
    }

    /**
     * 获取short值
     *
     * @return short值
     */
    public Short getShortValue() {
        Number val = this.value();
        return val == null ? null : val.shortValue();
    }

    /**
     * 获取int值
     *
     * @return int值
     */
    public Integer getIntValue() {
        Number val = this.value();
        return val == null ? null : val.intValue();
    }

    /**
     * 获取long值
     *
     * @return long值
     */
    public Long getLongValue() {
        Number val = this.value();
        return val == null ? null : val.longValue();
    }

    /**
     * 获取float值
     *
     * @return float值
     */
    public Float getFloatValue() {
        Number val = this.value();
        return val == null ? null : val.floatValue();
    }

    /**
     * 获取double值
     *
     * @return double值
     */
    public Double getDoubleValue() {
        Number val = this.value();
        return val == null ? null : val.doubleValue();
    }

    /**
     * 增加值
     */
    protected abstract void incrValue();

    /**
     * 减少值
     */
    protected abstract void decrValue();

    /**
     * 创建一个过滤器，用于限制文本输入
     *
     * @return 过滤器
     */
    protected abstract UnaryOperator<TextFormatter.Change> createFilter();

    /**
     * 获取值
     *
     * @return 值
     */
    protected Number value() {
        String text = this.getText();
        if (StringUtil.isBlank(text)) {
            return null;
        }
        return NumberUtil.parseNumber(text);
    }

    /**
     * 规范化数字输入文本。
     *
     * <p>中文输入法在「中文标点」状态下输入小数点是全角句号「。」，数字键盘也可能送出
     * 逗号作为小数点，全角数字同样会出现。这些字符过不了数字校验，会被过滤器静默丢弃，
     * 用户看到的现象就是「数字能输入，但小数点输不进去」。这里在过滤前统一折算成半角。</p>
     *
     * @param text 原始文本
     * @return 规范化文本
     */
    public static String normalizeInput(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '０' && c <= '９') {
                // 全角数字
                builder.append((char) ('0' + (c - '０')));
            } else if (c == '。' || c == '．' || c == '，' || c == ',') {
                // 全角句号/全角点/全角逗号/逗号都按小数点处理
                builder.append('.');
            } else if (c == '＋') {
                builder.append('+');
            } else if (c == '－') {
                builder.append('-');
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    /**
     * 把本次变更插入的文本折算成半角数字字符。
     *
     * @param change 变更
     * @return 折算后的控件新文本
     */
    protected static String normalizeChange(TextFormatter.Change change) {
        String added = change.getText();
        String normalized = normalizeInput(added);
        if (added != null && !added.equals(normalized)) {
            change.setText(normalized);
        }
        return change.getControlNewText();
    }

    /**
     * 设置值，如果超出最大值或最小值，将设置为最大值或最小值
     *
     * @param value 值
     */
    protected void value(Number value) {
        if (value != null) {
            if (this.maxVal != null && NumberUtil.isGT(value, this.maxVal)) {
                value = this.maxVal;
            } else if (this.minVal != null && NumberUtil.isLT(value, this.minVal)) {
                value = this.minVal;
            }
            Number finalValue = value;
            FXUtil.runWait(()-> this.textFormatter.setValue(finalValue.toString()));
        }
    }

    @Override
    public void setValue(Object value) {
        try {
            if (value instanceof Number number) {
                this.value(number);
            } else if (value instanceof CharSequence sequence) {
                this.value(NumberUtil.parseNumber(sequence.toString()));
            }
        } catch (NumberFormatException ignore) {
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }

    @Override
    public DigitalTextFieldSkin skin() {
        return (DigitalTextFieldSkin) super.skin();
    }

    @Override
    protected DigitalTextFieldSkin createDefaultSkin() {
        return new DigitalTextFieldSkin(this, this::incrValue, this::decrValue);
    }

    @Override
    protected void onBlur() {
        super.onBlur();
        Number val = this.value();
        if (val == null) {
            return;
        }
        if (this.minVal != null && NumberUtil.isLT(val, this.minVal)) {
            this.setValue(this.minVal);
        } else if (this.maxVal != null && NumberUtil.isGT(val, this.maxVal)) {
            this.setValue(this.maxVal);
        }
    }

    @Override
    public void initNode() {
        // 创建文本格式化器
        this.textFormatter = new TextFormatter<>(this.getConverter(), null, this.createFilter());
        // 将TextFormatter对象设置到文本字段中
        this.setTextFormatter(this.textFormatter);
        // 监听值变化
        this.textFormatter.valueProperty().addListener((observableValue, number, t1) -> this.valueChanged(t1));
        // 焦点
        this.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                this.onFocus();
            } else {
                this.onBlur();
            }
        });
        super.initNode();
    }
}

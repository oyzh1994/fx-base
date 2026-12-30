package cn.oyzh.fx.plus.gui.text.field;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.StringUtil;

/**
 * 布尔文本输入框，默认以 true/false 风格显示，可通过 numberStyle 切换为 1/0 风格
 *
 * @author oyzh
 * @since 2026-06-05
 */
public class BooleanTextFiled extends SelectTextFiled<String> {

    /**
     * 是否使用1/0数字风格
     */
    private boolean numberStyle;

    /**
     * 构造布尔文本输入框（默认true/false风格）
     */
    public BooleanTextFiled() {
    }

    /**
     * 构造布尔文本输入框
     *
     * @param numberStyle 是否使用1/0数字风格
     */
    public BooleanTextFiled(boolean numberStyle) {
        this.numberStyle = numberStyle;
    }

    /**
     * 是否使用1/0数字风格
     *
     * @return 结果
     */
    public boolean isNumberStyle() {
        return numberStyle;
    }

    /**
     * 设置是否使用1/0数字风格
     *
     * @param numberStyle 是否使用1/0数字风格
     */
    public void setNumberStyle(boolean numberStyle) {
        if (this.numberStyle == numberStyle) {
            return;
        }
        this.numberStyle = numberStyle;
        super.clearItemList();
        super.addItem(this.getValueText(true));
        super.addItem(this.getValueText(false));
        this.formatValue();
    }

    @Override
    public Boolean getValue() {
        String text = this.getSelectedItem();
        return StringUtil.equalsIgnoreCase(text, "1") || StringUtil.equalsIgnoreCase(text, "true");
    }

    @Override
    public void formatValue() {
        String item = format(super.value(), this.numberStyle);
        if (item != null) {
            super.selectItem(item);
        }
    }

    @Override
    public void initNode() {
        super.clearItemList();
        super.addItem(this.getValueText(true));
        super.addItem(this.getValueText(false));
        this.setEditable(false);
        super.initNode();
    }

    /**
     * 获取布尔值对应的文本
     *
     * @param value 布尔值
     * @return 文本
     */
    private String getValueText(boolean value) {
        if (this.numberStyle) {
            return value ? "1" : "0";
        }
        return value ? "true" : "false";
    }

    /**
     * 将任意值格式化为 "true" 或 "false"
     *
     * @param o 值
     * @return 格式化结果
     */
    public static String format(Object o) {
        return format(o, false);
    }

    /**
     * 将任意值格式化为指定风格文本
     *
     * @param o           值
     * @param numberStyle 是否使用1/0数字风格
     * @return 格式化结果
     */
    public static String format(Object o, boolean numberStyle) {
        if (o instanceof CharSequence s) {
            boolean value = s.equals("1") || s.toString().equalsIgnoreCase("true");
            return format(value, numberStyle);
        }
        if (o instanceof Boolean b) {
            return format(BooleanUtil.isTrue(b), numberStyle);
        }
        if (o instanceof Number n) {
            return format(n.doubleValue() == 1, numberStyle);
        }
        if (o != null) {
            return format(false, numberStyle);
        }
        return null;
    }

    /**
     * 将布尔值格式化为指定风格文本
     *
     * @param value       布尔值
     * @param numberStyle 是否使用1/0数字风格
     * @return 格式化结果
     */
    private static String format(boolean value, boolean numberStyle) {
        if (numberStyle) {
            return value ? "1" : "0";
        }
        return value ? "true" : "false";
    }
}

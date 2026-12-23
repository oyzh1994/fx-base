package cn.oyzh.fx.editor.incubator.control;


import cn.oyzh.common.json.JSONUtil;
import cn.oyzh.fx.plus.gui.text.field.LimitTextField;

/**
 * JSON文本输入框
 *
 * @author oyzh
 * @since 2026-06-05
 */
public class JsonTextFiled extends LimitTextField {

    @Override
    public LongTextFiledSkin skin() {
        return (LongTextFiledSkin) super.skin();
    }

    @Override
    protected LongTextFiledSkin createDefaultSkin() {
        return new LongTextFiledSkin(this);
    }

    /**
     * 设置展开宽度
     *
     * @param width 展开宽度
     */
    public void setEnlargeWidth(double width) {
        this.skin().setEnlargeWidth(width);
    }

    /**
     * 获取展开宽度
     *
     * @return 展开宽度
     */
    public double getEnlargeWidth() {
        return this.skin().getEnlargeWidth();
    }

    /**
     * 设置展开高度
     *
     * @param height 展开高度
     */
    public void setEnlargeHeight(double height) {
        this.skin().setEnlargeHeight(height);
    }

    /**
     * 获取展开高度
     *
     * @return 展开高度
     */
    public double getEnlargeHeight() {
        return this.skin().getEnlargeHeight();
    }

    /**
     * 是否为数组
     */
    private boolean array;

    /**
     * 是否为数组
     *
     * @return 结果
     */
    public boolean isArray() {
        return array;
    }

    /**
     * 设置是否为数组
     *
     * @param array 是否为数组
     */
    public void setArray(boolean array) {
        this.array = array;
    }

    @Override
    public Object getValue() {
        String text = this.getText();
        try {
            return this.isArray() ? JSONUtil.parseArray(text) : JSONUtil.parseObject(text);
        } catch (Exception ignored) {
            // 字段内容可能是历史遗留的非 JSON 文本（如 "{a,b,中文}"），
            // 解析失败时按原文返回，不能影响单元格渲染与保存前取值
            return text;
        }
    }

    @Override
    public void formatValue() {
        this.setText(format(super.value()));
    }

    /**
     * 格式化对象
     *
     * @param val 对象
     * @return 格式化后的文本
     */
    public static String format(Object val) {
        if (val instanceof CharSequence sequence) {
            String text = sequence.toString();
            // 合法 JSON 才美化；非 JSON 文本原样展示，避免每条非法内容都走解析异常
            return JSONUtil.isJson(text) ? JSONUtil.toPretty(text) : text;
        }
        return JSONUtil.toPretty(val);
    }

}

package cn.oyzh.fx.editor.incubator;

import javafx.scene.paint.Color;

/**
 * @author oyzh
 * @since 2023/10/8
 */
public class EditorStyle {

    private int start;

    private int end;

    private String style;

    private Color color;

    /**
     * 构造EditorStyle实例
     *
     * @param start 参数
     * @param end 参数
     * @param color 颜色
     */
    public EditorStyle(int start, int end, Color color) {
        this.start = start;
        this.end = end;
        this.color = color;
    }

    /**
     * 构造EditorStyle实例
     *
     * @param start 参数
     * @param end 参数
     * @param style 参数
     */
    public EditorStyle(int start, int end, String style) {
        this.start = start;
        this.end = end;
        this.style = style;
    }

    /**
     * 启动
     *
     * @return 处理结果
     */
    public int start() {
        return start;
    }

    /**
     * 启动
     *
     * @param start 参数
     */
    public void start(int start) {
        this.start = start;
    }

    /**
     * 获取end
     *
     * @return 处理结果
     */
    public int end() {
        return end;
    }

    /**
     * 执行end处理
     *
     * @param end 参数
     */
    public void end(int end) {
        this.end = end;
    }

    /**
     * 获取style
     *
     * @return 结果字符串
     */
    public String style() {
        return style;
    }

    /**
     * 执行style处理
     *
     * @param style 参数
     */
    public void style(String style) {
        this.style = style;
    }

    /**
     * 获取颜色
     *
     * @return 处理结果
     */
    public Color color() {
        return color;
    }

    /**
     * 执行颜色处理
     *
     * @param color 颜色
     */
    public void color(Color color) {
        this.color = color;
    }
}

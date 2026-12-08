package cn.oyzh.fx.plus.controls.svg;

import cn.oyzh.common.object.Destroyable;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.adapter.TipAdapter;
import cn.oyzh.fx.plus.font.FontManager;
import cn.oyzh.fx.plus.mouse.MouseAdapter;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeGroup;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.node.NodeUtil;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.ThemeStyle;
import cn.oyzh.fx.plus.util.FXColorUtil;
import javafx.beans.InvalidationListener;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;


/**
 * svg图像
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class SVGGlyph extends StackPane implements LayoutAdapter, NodeGroup, NodeAdapter, ThemeAdapter, MouseAdapter, TipAdapter, StateAdapter, Destroyable {

    {
        NodeManager.init(this);
    }

//    /**
//     * 默认大小
//     */
//    public static float DEFAULT_SIZE = 16;

    /**
     * 图标地址
     */
    protected String url;

    /**
     * 图标颜色
     */
    protected Paint color;

    // /**
    //  * 是否激活态
    //  */
    // protected Boolean active;

    /**
     * 激活时的颜色
     */
    protected Color activeColor = Color.ORANGERED;

    /**
     * 是否等待中
     */
    private Boolean waiting;

    /**
     * 是否开启动画功能
     */
    private boolean enableWaiting;
//     private boolean enableWaiting = true;

    /**
     * 原始svg组件
     */
    protected FXSVGPath original;

    /**
     * 是否激活状态
     *
     * @return 结果
     */
    public boolean isActive() {
        return this.activeProperty != null && this.activeProperty().get();
    }

    /**
     * 是否等待状态
     *
     * @return 结果
     */
    public boolean isWaiting() {
        return this.waiting != null && this.waiting;
    }

    @Override
    public void enableTheme() {
        ThemeAdapter.super.enableTheme();
        this.getStyleClass().add("svg-glyph");
    }

    @Override
    public void disableTheme() {
        ThemeAdapter.super.disableTheme();
        this.getStyleClass().remove("svg-glyph");
    }

    /**
     * 更新内容
     */
    protected void updateContent() {
        // 获取图标
        Node child = this.getChild(0);
        // 无内容
        if (child == null) {
            return;
        }
        // loading图标
        if (child instanceof ProgressIndicator) {
            return;
        }
        FXSVGPath svgPath = (FXSVGPath) child;
        // 更新鼠标
        if (this.getCursor() != svgPath.getCursor()) {
            svgPath.setCursor(this.getCursor());
        }
        // 更新透明度
        if (this.isDisabled() || this.isDisabled()) {
            this.setOpacity(0.4);
        } else {
            this.setOpacity(1.0);
        }
        // 更新颜色
        if (this.isActive()) {// 激活
            this.updateColor(svgPath, this.activeColor);
        } else if (this.color != null) {// 指定颜色
            this.updateColor(svgPath, this.color);
        } else if (this.isEnableTheme()) {// 前景色
            this.updateColor(svgPath, ThemeManager.currentForegroundColor());
        }
    }

    /**
     * 更新颜色
     *
     * @param svgPath 组件
     * @param color   颜色
     */
    protected void updateColor(FXSVGPath svgPath, Paint color) {
        svgPath.setFill(color);
        svgPath.setStroke(color);
    }

    /**
     * 开始动画
     */
    public void startWaiting() {
        if (this.isWaiting()) {
            return;
        }
        try {
            this.setWaiting(true);
            // 动画
            ProgressIndicator progress = new ProgressIndicator();
            progress.setFocusTraversable(false);
            Color color = ThemeManager.currentForegroundColor();
            String colorHex = FXColorUtil.getColorHex(color);
            progress.setStyle("-fx-progress-color: " + colorHex);
            // 设置loading图标
            this.setChild(progress);
        } catch (Exception ex) {
            ex.printStackTrace();
            this.setWaiting(false);
        }
    }

    /**
     * 结束动画
     */
    public void stopWaiting() {
        this.setWaiting(false);
        // 恢复原始图标，并更新内容
        this.setChild(this.original);
        this.updateContent();
        this.waiting = null;
    }

    @Override
    public void setOnMousePrimaryClicked(EventHandler<? super MouseEvent> handler) {
        if (handler != null) {
            MouseAdapter.super.setOnMousePrimaryClicked(event -> {
                if (this.enableWaiting) {
                    try {
                        this.startWaiting();
                        handler.handle(event);
                    } finally {
                        this.stopWaiting();
                    }
                } else {
                    handler.handle(event);
                }
            });
        }
    }

    /**
     * 构造图标对象。
     */
    public SVGGlyph() {
        this.setSize(FontManager.currentFontSize());
    }

    /**
     * 构造图标对象。
     *
     * @param url 地址
     */
    public SVGGlyph(String url) {
        this(url, FontManager.currentFontSize());
    }

    /**
     * 构造图标对象。
     *
     * @param url 地址
     * @param color 颜色
     */
    public SVGGlyph(String url, Paint color) {
        this(url, FontManager.currentFontSize());
        this.setColor(color);
    }

    /**
     * 构造图标对象。
     *
     * @param url 地址
     * @param size 大小
     */
    public SVGGlyph(String url, String size) {
        this();
        this.setUrl(url);
        this.setSizeStr(size);
    }

    /**
     * 构造图标对象。
     *
     * @param url 地址
     * @param size 大小
     */
    public SVGGlyph(String url, double size) {
        this();
        this.setUrl(url);
        this.setSize(size);
    }

    /**
     * 设置svg地址
     *
     * @param url svg地址
     */
    public void setUrl(String url) {
        this.url = url;
        // 创建图标
        this.original = SVGManager.load(this.url);
        if (this.original == null) {
            throw new RuntimeException("SVG path " + this.url + " is not found");
        }
        // 设置光标
        this.original.setCursor(this.getCursor());
        // 动态绑定缩放比例
        this.original.scaleXProperty().bind(this.widthProperty().multiply(this.contentScaleX()).divide(this.original.getBoundsInLocal().getWidth()));
        this.original.scaleYProperty().bind(this.heightProperty().multiply(this.contentScaleY()).divide(this.original.getBoundsInLocal().getHeight()));
        // 设置节点
        this.setChild(this.original);
        // 更新内容
        this.updateContent();
    }

    /**
     * 设置颜色
     *
     * @param color 颜色
     */
    public void setColor(String color) {
        try {
            if (StringUtil.isNotBlank(color)) {
                this.setColor(Color.valueOf(color.trim()));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * 获取颜色。
     *
     * @return 颜色
     */
    public Paint getColor() {
        return color;
    }

    /**
     * 设置颜色
     *
     * @param color 颜色
     */
    public void setColor(Paint color) {
        this.color = color;
        this.updateContent();
    }

    /**
     * 设置大小
     *
     * @param size 大小
     */
    public void setSize(double size) {
        if (size > 0) {
            this.setSizeStr(size + "");
        }
    }

    /**
     * 设置大小
     *
     * @param width  宽
     * @param height 高
     */
    public void setSize(double width, double height) {
        if (width > 0 && height > 0) {
            this.setSizeStr(width + "," + height);
        }
    }

    /**
     * 获取大小
     *
     * @return 大小
     */
    public double getSize() {
        return this.getWidth();
    }

    /**
     * 获取大小字符串形式
     *
     * @return 大小字符串形式
     */
    public String getSizeStr() {
        return NodeUtil.getWidth(this) + "," + NodeUtil.getHeight(this);
    }

    /**
     * 设置大小，字符串形式
     *
     * @param size 大小字符串形式
     */
    public void setSizeStr(String size) {
        if (StringUtil.isNotBlank(size)) {
            try {
                size = size.trim();
                double w, h;
                if (size.contains(",")) {
                    String[] strArr = size.split(",");
                    w = Double.parseDouble(strArr[0].trim());
                    h = Double.parseDouble(strArr[1].trim());
                } else {
                    double[] arr = this.calculateSize(Double.parseDouble(size));
                    w = arr[0];
                    h = arr[1];
                }
                this.setMaxSize(w, h);
                this.setMinSize(w, h);
                this.setPrefSize(w, h);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * 计算大小
     *
     * @param size 当前大小
     * @return 宽高值
     */
    protected double[] calculateSize(double size) {
        double w, h;
        w = h = size;
        return new double[]{w, h};
    }

//    /**
//     * 当设置标准大小时，缩放此组件大小
//     * 已停用：属于旧的不对称图标特异化补偿，现统一由 contentScaleX/contentScaleY 按路径包围盒等比适配
//     *
//     * @return 结果
//     */
//    public double sizeScaling() {
//        return 1.d;
//    }

//    /**
//     * 当设置标准大小时，缩放此组件宽大小
//     * 已停用：宽/高分别缩放会拉伸图标，统一由 contentScaleX/contentScaleY 按路径包围盒等比适配
//     *
//     * @return 结果
//     */
//    public double widthScaling() {
//        return 1.d;
//    }
//
//    /**
//     * 当设置标准大小时，缩放此组件高大小
//     * 已停用：宽/高分别缩放会拉伸图标，统一由 contentScaleX/contentScaleY 按路径包围盒等比适配
//     *
//     * @return 结果
//     */
//    public double heightScaling() {
//        return 1.d;
//    }

    /**
     * 获取内容X轴缩放比例
     * 与 Y 轴共用路径包围盒长边作为基准，等比缩放，避免图标被拉伸或溢出容器
     *
     * @return 结果
     */
    protected double contentScaleX() {
        return this.ratio(true);
    }

    /**
     * 获取内容Y轴缩放比例
     * 与 X 轴共用路径包围盒长边作为基准，等比缩放
     *
     * @return 结果
     */
    protected double contentScaleY() {
        return this.ratio(false);
    }

//    /**
//     * 原始路径的宽高比（旧算法：按高度填满容器，宽图标会溢出容器造成视觉拉伸）
//     * 已由 ratio(boolean) 取代：按路径长边适配，宽高同一缩放系数
//     *
//     * @return 宽 / 高，无法获取时返回 1
//     */
//    private double pathRatio() {
//        FXSVGPath path = this.original;
//        if (path == null) {
//            return 1.d;
//        }
//        double height = path.getBoundsInLocal().getHeight();
//        if (height <= 0) {
//            return 1.d;
//        }
//        return path.getBoundsInLocal().getWidth() / height;
//    }

    /**
     * 内容更新监听器
     */
    private InvalidationListener contentFunc;

    /**
     * 获取内容更新监听器（延迟创建）
     *
     * @return 内容更新监听器
     */
    private InvalidationListener contentFunc() {
        if (this.contentFunc == null) {
            this.contentFunc = (observable) -> this.updateContent();
        }
        return this.contentFunc;
    }

    @Override
    public void initNode() {
//        this.setCache(false);
//        this.setSize(DEFAULT_SIZE);
        this.setPickOnBounds(true);
        this.setCursor(Cursor.HAND);
        this.setPadding(Insets.EMPTY);
        this.setFocusTraversable(false);
        this.cursorProperty().addListener(this.contentFunc());
        this.disableProperty().addListener(this.contentFunc());
        this.disabledProperty().addListener(this.contentFunc());
        NodeAdapter.super.initNode();
    }

    @Override
    public void changeTheme(ThemeStyle style) {
        if (style != null && this.isEnableTheme() && !this.isActive()) {
            this.updateContent();
        }
    }

    /**
     * 激活
     */
    public void active() {
        this.setActive(true);
    }

    /**
     * 设置激活态
     *
     * @param active 激活态
     */
    public void setActive(boolean active) {
        this.activeProperty().set(active);
    }

    @Override
    public void disable() {
        StateAdapter.super.disable();
        this.setActive(false);
    }

    @Override
    public SVGGlyph clone() {
        SVGGlyph glyph = new SVGGlyph(this.url, this.color);
        glyph.setSizeStr(this.getSizeStr());
        return glyph;
    }

    /**
     * 禁用等待动画
     */
    public void disableWaiting() {
        this.enableWaiting = false;
    }

    /**
     * 获取地址。
     *
     * @return 地址
     */
    public String getUrl() {
        return url;
    }

    /**
     * 获取活跃颜色。
     *
     * @return 活跃颜色
     */
    public Color getActiveColor() {
        return activeColor;
    }

    /**
     * 设置活跃颜色。
     *
     * @param activeColor 活跃颜色
     */
    public void setActiveColor(Color activeColor) {
        this.activeColor = activeColor;
        this.setActive(activeColor != null);
    }

    /**
     * 获取等待。
     *
     * @return 等待
     */
    public Boolean getWaiting() {
        return waiting;
    }

    /**
     * 设置等待。
     *
     * @param waiting 等待
     */
    public void setWaiting(Boolean waiting) {
        this.waiting = waiting;
    }

    /**
     * 是否启用等待。
     *
     * @return 启用等待
     */
    public boolean isEnableWaiting() {
        return enableWaiting;
    }

    /**
     * 设置启用等待。
     *
     * @param enableWaiting 启用等待
     */
    public void setEnableWaiting(boolean enableWaiting) {
        this.enableWaiting = enableWaiting;
    }

    /**
     * 获取原始。
     *
     * @return 原始
     */
    public FXSVGPath getOriginal() {
        return original;
    }

    /**
     * 设置原始。
     *
     * @param original 原始
     */
    public void setOriginal(FXSVGPath original) {
        this.original = original;
        this.setChild(original);
        this.updateContent();
    }

    /**
     * 激活状态属性
     */
    private BooleanProperty activeProperty;

    /**
     * 获取活跃属性。
     *
     * @return 活跃属性
     */
    public BooleanProperty activeProperty() {
        if (this.activeProperty == null) {
            this.activeProperty = new SimpleBooleanProperty(false);
            this.activeProperty.addListener(this.contentFunc());
        }
        return this.activeProperty;
    }

    /**
     * 设置svg画笔宽
     *
     * @param strokeWidth 画笔宽
     */
    public void setStrokeWidth(double strokeWidth) {
        if (this.original != null) {
            this.original.setStrokeWidth(strokeWidth);
        }
    }

    @Override
    public void destroy() {
        this.cursorProperty().removeListener(this.contentFunc);
        this.disableProperty().removeListener(this.contentFunc);
        this.disabledProperty().removeListener(this.contentFunc);
        if (this.activeProperty != null) {
            this.activeProperty.removeListener(this.contentFunc);
            this.activeProperty.unbind();
            this.activeProperty = null;
        }
        if (this.original != null) {
            this.original.destroy();
            this.original = null;
        }
        this.contentFunc = null;
    }

    /**
     * 按路径包围盒的长边计算单轴缩放系数
     *
     * @param x X 轴为 true，Y 轴为 false
     * @return 单轴缩放系数
     */
    protected double ratio(boolean x) {
        FXSVGPath path = this.getOriginal();
        if (path == null) {
            return 1;
        }
        double w = path.getBoundsInLocal().getWidth();
        double h = path.getBoundsInLocal().getHeight();
        double max = Math.max(w, h);
        if (max <= 0) {
            return 1;
        }
        return x ? w / max : h / max;
    }
}

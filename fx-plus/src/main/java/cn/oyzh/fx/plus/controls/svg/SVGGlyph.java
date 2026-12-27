package cn.oyzh.fx.plus.controls.svg;

import cn.oyzh.common.log.JulLog;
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
import cn.oyzh.fx.plus.window.StageManager;
import javafx.beans.InvalidationListener;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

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
     * 原始svg组件（单路径为FXSVGPath，多路径为承载多个FXSVGPath的Group）
     */
    protected Node original;

    // 旧字段：仅支持单一路径，已由 Node 承载的 original 取代，以支持多路径分别着色
    // protected FXSVGPath original;

    /**
     * 全局多彩渲染开关，默认单色
     */
    private static boolean globalColorful = false;

    /**
     * 实例级多彩渲染配置，null表示跟随全局配置；非null时覆盖全局配置
     */
    private Boolean colorful;

    /**
     * 原始svg中的路径数量，-1表示尚未解析
     * 用于判断单色/多彩切换时是否需要重建节点结构
     */
    protected int svgPathCount = -1;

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
        if (!this.getStyleClass().contains("svg-glyph")) {
            this.getStyleClass().add("svg-glyph");
        }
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
        // 单色/多彩模式切换时按需重建节点结构
        this.ensureStructure();
        child = this.getChild(0);
        if (child == null) {
            return;
        }
        // 旧逻辑：仅支持单一路径
        // FXSVGPath svgPath = (FXSVGPath) child;
        // 更新鼠标
        if (this.getCursor() != child.getCursor()) {
            child.setCursor(this.getCursor());
        }
        // 更新透明度
        if (this.isDisabled()) {
            this.setOpacity(0.4);
        } else {
            this.setOpacity(1.0);
        }
        // 更新颜色
        if (this.isActive()) {// 激活
            this.updateColors(child, this.activeColor);
        } else if (this.color != null) {// 指定颜色
            this.updateColors(child, this.color);
        } else if (this.isEnableTheme()) {// 前景色
            boolean colorful = this.isColorful();
            if (colorful && child instanceof Group group && this.pathCount(group) > 1) {
                // 多路径svg按主题配色为每条路径分配不同颜色，避免整体跟随主题色显得单调
                this.updateThemeColors(group);
            } else if (colorful && child instanceof FXSVGPath svgPath) {
                // 旧逻辑：仅当单路径包含多条子路径时才应用渐变，导致单路径单子路径图标（parallel/run）仍为纯前景色
                // 已由下方逻辑取代：多彩模式下所有未能拆分成多路径的 SVG 统一应用主题渐变，确保视觉上也是多彩
                // } else if (colorful && child instanceof FXSVGPath svgPath && this.subPathCount(svgPath) > 1) {
                //     // 单路径但包含多条子路径的svg无法拆分着色，使用主题配色渐变避免整体单色
                //     this.updateColor(svgPath, SVGColorPalette.gradient(4));
                this.updateColor(svgPath, SVGColorPalette.gradient(4));
            } else {
                this.updateColors(child, ThemeManager.currentForegroundColor());
            }
        }
    }

    /**
     * 统计路径内的子路径数量
     * 旧逻辑曾据此决定是否应用渐变；现已改为所有单路径图标统一渐变，方法保留供诊断与后续扩展
     *
     * @param svgPath 路径
     * @return 子路径数量
     */
    protected int subPathCount(FXSVGPath svgPath) {
        String content = svgPath.getContent();
        if (content == null || content.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == 'M' || c == 'm') {
                count++;
            }
        }
        return count;
    }

    /**
     * 更新节点颜色
     *
     * @param node  节点（FXSVGPath或承载多个FXSVGPath的Group）
     * @param color 颜色
     */
    protected void updateColors(Node node, Paint color) {
        if (node instanceof FXSVGPath svgPath) {
            this.updateColor(svgPath, color);
        } else if (node instanceof Group group) {
            for (Node child : group.getChildren()) {
                if (child instanceof FXSVGPath svgPath) {
                    this.updateColor(svgPath, color);
                }
            }
        }
    }

    /**
     * 按主题配色更新多路径svg的颜色
     *
     * @param group 路径分组
     */
    protected void updateThemeColors(Group group) {
        int total = this.pathCount(group);
        int index = 0;
        for (Node child : group.getChildren()) {
            if (child instanceof FXSVGPath svgPath) {
                this.updateColor(svgPath, SVGColorPalette.color(index++, total));
            }
        }
    }

    /**
     * 统计分组内的路径数量
     *
     * @param group 路径分组
     * @return 路径数量
     */
    protected int pathCount(Group group) {
        int total = 0;
        for (Node child : group.getChildren()) {
            if (child instanceof FXSVGPath) {
                total++;
            }
        }
        return total;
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
            JulLog.error("Exception caught", ex);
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
        if (this.original != null) {
            this.original.scaleXProperty().unbind();
            this.original.scaleYProperty().unbind();
            this.destroyOriginal(this.original);
            this.original = null;
        }
        this.svgPathCount = -1;
        // 创建图标
        // this.original = SVGManager.load(this.url); // 旧逻辑：合并为单一路径，无法分别着色
        this.original = this.loadOriginal(this.url);
        if (this.original == null) {
            throw new RuntimeException("SVG path " + this.url + " is not found");
        }
        // 绑定缩放与光标
        this.bindOriginal(this.original);
        // 设置节点
        this.setChild(this.original);
        // 更新内容
        this.updateContent();
    }

    /**
     * 是否需要多彩渲染的多节点结构
     * 显式指定颜色或激活态仍按单色渲染，无需拆分节点
     *
     * @return 结果
     */
    protected boolean needMultiNode() {
        return this.isColorful() && this.color == null && this.isEnableTheme();
    }

    /**
     * 确保节点结构与当前渲染模式一致
     * 单色模式合并为单个FXSVGPath以降低场景图节点开销，多彩模式按路径拆分以便分别着色
     */
    protected void ensureStructure() {
        if (this.url == null || this.original == null) {
            return;
        }
        boolean wantGroup = this.needMultiNode() && this.svgPathCount != 1;
        boolean isGroup = this.original instanceof Group;
        if (wantGroup == isGroup) {
            return;
        }
        Node old = this.original;
        old.scaleXProperty().unbind();
        old.scaleYProperty().unbind();
        this.destroyOriginal(old);
        Node node = this.loadOriginal(this.url);
        if (node == null) {
            this.original = null;
            return;
        }
        this.original = node;
        this.bindOriginal(node);
        this.setChild(node);
    }

    /**
     * 绑定原始节点的缩放与光标
     *
     * @param node 原始节点
     */
    protected void bindOriginal(Node node) {
        node.setCursor(this.getCursor());
        // 动态绑定缩放比例
        node.scaleXProperty().bind(this.widthProperty().multiply(this.contentScaleX()).divide(node.getBoundsInLocal().getWidth()));
        node.scaleYProperty().bind(this.heightProperty().multiply(this.contentScaleY()).divide(node.getBoundsInLocal().getHeight()));
    }

    /**
     * 加载图标原始节点
     * 单色模式合并为单个FXSVGPath；多彩模式保留每条路径为独立节点以便分别着色
     *
     * @param url svg地址
     * @return 原始节点
     */
    protected Node loadOriginal(String url) {
        if (this.needMultiNode()) {
            List<FXSVGPath> paths = SVGManager.loadPaths(url);
            if (paths == null || paths.isEmpty()) {
                return null;
            }
            this.svgPathCount = paths.size();
            if (paths.size() == 1) {
                return paths.get(0);
            }
            Group group = new Group();
            group.getChildren().addAll(paths);
            return group;
        }
        // 单色模式：所有路径合并为单个FXSVGPath
        return SVGManager.load(url);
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
            JulLog.error("Exception caught", ex);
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
     * 清除指定颜色，恢复主题渲染（多彩图标）
     * 注意：这里不能调用 enableTheme()，否则会添加 svg-glyph 样式类，被主题样式刷上背景色块
     */
    public void clearColor() {
        this.color = null;
        ThemeAdapter.super.enableTheme();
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
                JulLog.error("Exception caught", ex);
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

    /**
     * 当设置标准大小时，缩放此组件大小（等比，不引起拉伸）
     *
     * @return 结果
     */
    public double sizeScaling() {
        return 1.d;
    }

    /**
     * 当设置标准大小时，缩放此组件宽大小
     * 供需要非等比微调视觉大小的子类覆写
     *
     * @return 结果
     */
    public double widthScaling() {
        return 1.d;
    }

    /**
     * 当设置标准大小时，缩放此组件高大小
     * 供需要非等比微调视觉大小的子类覆写
     *
     * @return 结果
     */
    public double heightScaling() {
        return 1.d;
    }

    /**
     * 获取内容X轴缩放比例
     * 以路径包围盒长边为等比基准（不溢出容器），再叠加子类特意设置的整体/宽缩放
     *
     * @return 结果
     */
    protected double contentScaleX() {
        return this.sizeScaling() * this.widthScaling() * this.ratio(true);
    }

    /**
     * 获取内容Y轴缩放比例
     * 与 X 轴共用长边等比基准，再叠加子类特意设置的整体/高缩放
     *
     * @return 结果
     */
    protected double contentScaleY() {
        return this.sizeScaling() * this.heightScaling() * this.ratio(false);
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
        glyph.colorful = this.colorful;
        glyph.updateContent();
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
    // 旧签名：仅支持单一路径，已由 Node 取代以兼容多路径Group
    // public FXSVGPath getOriginal() {
    public Node getOriginal() {
        return original;
    }

    /**
     * 设置原始。
     *
     * @param original 原始
     */
    // 旧签名：仅支持单一路径，已由 Node 取代以兼容多路径Group
    // public void setOriginal(FXSVGPath original) {
    public void setOriginal(Node original) {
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
        // if (this.original != null) {
        //     this.original.setStrokeWidth(strokeWidth);
        // }
        if (this.original instanceof FXSVGPath svgPath) {
            svgPath.setStrokeWidth(strokeWidth);
        } else if (this.original instanceof Group group) {
            for (Node child : group.getChildren()) {
                if (child instanceof FXSVGPath svgPath) {
                    svgPath.setStrokeWidth(strokeWidth);
                }
            }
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
            // this.original.destroy();
            // this.original = null;
            this.original.scaleXProperty().unbind();
            this.original.scaleYProperty().unbind();
            this.destroyOriginal(this.original);
            this.original = null;
        }
        this.svgPathCount = -1;
        this.contentFunc = null;
    }

    /**
     * 销毁原始节点
     *
     * @param node 原始节点
     */
    private void destroyOriginal(Node node) {
        if (node instanceof FXSVGPath svgPath) {
            svgPath.destroy();
        } else if (node instanceof Group group) {
            for (Node child : group.getChildren()) {
                if (child instanceof FXSVGPath svgPath) {
                    svgPath.destroy();
                }
            }
            group.getChildren().clear();
        }
    }

    /**
     * 是否多彩渲染。
     * 实例未显式配置时跟随全局配置
     *
     * @return 是否多彩渲染
     */
    public boolean isColorful() {
        return this.colorful != null ? this.colorful : globalColorful;
    }

    /**
     * 设置是否多彩渲染。
     * 开启后多路径svg在主题色模式下按主题配色为每条路径分配不同颜色；该配置优先级高于全局配置
     *
     * @param colorful 是否多彩渲染
     */
    public void setColorful(boolean colorful) {
        this.colorful = colorful;
        this.updateContent();
    }

    /**
     * 清除实例级多彩渲染配置，恢复跟随全局配置
     */
    public void clearColorful() {
        this.colorful = null;
        this.updateContent();
    }

    /**
     * 是否开启全局多彩渲染
     *
     * @return 结果
     */
    public static boolean isGlobalColorful() {
        return globalColorful;
    }

    /**
     * 设置全局多彩渲染开关，并刷新已创建的图标
     * 默认单色；单个图标仍可通过 setColorful 覆盖全局配置
     *
     * @param colorful 是否多彩渲染
     */
    public static void setGlobalColorful(boolean colorful) {
        globalColorful = colorful;
        try {
            List<Window> windows = StageManager.allWindows();
            for (Window window : windows) {
                refreshColorful(window);
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }

    /**
     * 刷新节点树中的图标配色
     *
     * @param root 根节点
     */
    private static void refreshColorful(EventTarget root) {
        if (root instanceof SVGGlyph glyph) {
            glyph.updateContent();
        }
        if (root instanceof Parent parent) {
            for (Node node : new CopyOnWriteArrayList<>(parent.getChildrenUnmodifiable())) {
                refreshColorful(node);
            }
        } else if (root instanceof Popup popup) {
            for (Node node : new CopyOnWriteArrayList<>(popup.getContent())) {
                refreshColorful(node);
            }
        } else if (root instanceof Scene scene) {
            refreshColorful(scene.getRoot());
        } else if (root instanceof Stage stage) {
            refreshColorful(stage.getScene());
        } else if (root instanceof Window window) {
            refreshColorful(window.getScene());
        }
    }

    /**
     * 按路径包围盒的长边计算单轴缩放系数
     *
     * @param x X 轴为 true，Y 轴为 false
     * @return 单轴缩放系数
     */
    protected double ratio(boolean x) {
        // FXSVGPath path = this.getOriginal(); // 旧逻辑：仅支持单一路径
        Node path = this.getOriginal();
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

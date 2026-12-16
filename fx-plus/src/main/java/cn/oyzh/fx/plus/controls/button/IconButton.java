package cn.oyzh.fx.plus.controls.button;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;
import cn.oyzh.fx.plus.theme.ThemeManager;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

/**
 * 图标按钮
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class IconButton extends FXButton {

    //    /**
    //     * 图标对比字符的百分比
    //     */
    //    @Deprecated
    //    private Double iconSizePercent = 1.0;
    //
    //    @Deprecated
    //    public Double getIconSizePercent() {
    //        return iconSizePercent;
    //    }

    @Override
    public void initNode() {
        this.initListener();
        super.initNode();
    }

    //    /**
    //     * 设置图标对比字符的百分比
    //     *
    //     * @param iconSizePercent 图标对比字符的百分比
    //     */
    //    @Deprecated
    //    public void setIconSizePercent(Double iconSizePercent) {
    ////        this.iconSizePercent = iconSizePercent;
    ////        if (iconSizePercent != null && this.getFont() != null && this.getGraphic() instanceof SVGGlyph glyph) {
    ////            glyph.setSize(this.getFont().getSize() * iconSizePercent);
    ////        }
    //    }

    /**
     * 初始化图标
     *
     * @param iconUrl 图标地址
     */
    protected void init(String iconUrl) {
        if (iconUrl != null) {
            SVGGlyph glyph = new SVGGlyph(iconUrl);
            this.setGraphic(glyph);
        }
        //        this.setIconSizePercent(iconSizePercent);
        this.initGlyph();
    }

    /**
     * 初始化图标
     *
     * @param glyph 图标
     */
    protected void init(SVGGlyph glyph) {
        this.setGraphic(glyph);
        //        this.setIconSizePercent(iconSizePercent);
        this.initGlyph();
    }

    /**
     * 设置图标地址。
     *
     * @param url 地址
     */
    public void setIconUrl(String url) {
        this.init(url);
    }

    /**
     * 获取图标地址。
     *
     * @return 图标地址
     */
    public String getIconUrl() {
        if (this.getGraphic() instanceof SVGGlyph glyph) {
            return glyph.getUrl();
        }
        return null;
    }

    /**
     * 初始化图标相关监听器，用于在字体、图标、文字颜色、背景变化时重新初始化图标
     */
    protected void initListener() {
        this.fontProperty().addListener((observable, o, n) -> this.initGlyph());
        this.graphicProperty().addListener((observable, o, n) -> this.initGlyph());
        this.textFillProperty().addListener((observable, o, n) -> this.initGlyph());
        this.backgroundProperty().addListener((observable, o, n) -> this.initGlyph());
    }

    /**
     * 初始化图标
     */
    private void initGlyph() {
        if (this.getGraphic() instanceof SVGGlyph glyph) {
            Paint textFill = this.getTextFill();
            // 文字颜色为主题默认前景色时，图标跟随主题多彩渲染；否则（如彩色按钮上的白色文字）保持单色以匹配文字
            if (textFill == null || this.isThemeForeground(textFill)) {
                glyph.clearColor();
            } else {
                glyph.disableTheme();
                glyph.setColor(textFill);
            }
        }
    }

    /**
     * 是否为主题默认前景色
     *
     * @param paint 颜色
     * @return 结果
     */
    private boolean isThemeForeground(Paint paint) {
        if (!(paint instanceof Color color)) {
            return false;
        }
        Color foreground = ThemeManager.currentForegroundColor();
        if (foreground == null) {
            return false;
        }
        return Math.abs(color.getRed() - foreground.getRed()) < 0.02
                && Math.abs(color.getGreen() - foreground.getGreen()) < 0.02
                && Math.abs(color.getBlue() - foreground.getBlue()) < 0.02;
    }

    //    @Override
    //    public void changeTheme(ThemeStyle style) {
    //        super.changeTheme(style);
    //        if (this.getGraphic() instanceof ThemeAdapter adapter) {
    //            adapter.changeTheme(style);
    //        }
    //    }
}

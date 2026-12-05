package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.FXSVGPath;
import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 关于 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-05-14
 */
public class ICloudSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public ICloudSVGGlyph() {
        super("/fx-svg/iCloud.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public ICloudSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    /**
     * 云朵原始路径为 1024x683，按控件宽高等比缩放，避免被拉伸变形
     *
     * @return X 轴缩放系数
     */
    @Override
    protected double contentScaleX() {
        return ratio(true);
    }

    /**
     * 云朵原始路径为 1024x683，按控件宽高等比缩放，避免被拉伸变形
     *
     * @return Y 轴缩放系数
     */
    @Override
    protected double contentScaleY() {
        return ratio(false);
    }

    /**
     * 按路径包围盒的长边计算单轴缩放系数
     *
     * @param x X 轴为 true，Y 轴为 false
     * @return 单轴缩放系数
     */
    private double ratio(boolean x) {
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

package cn.oyzh.fx.plus.gui.svg.glyph;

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

    @Override
    protected double contentScaleX() {
        return super.ratio(true);
    }

    @Override
    protected double contentScaleY() {
        return super.ratio(false);
    }
}

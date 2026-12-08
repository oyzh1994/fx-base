package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 选择 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-07-12
 */
public class SelectSVGGlyph extends SVGGlyph {

    /**
     * 构造选择 SVG 图标控件
     */
    public SelectSVGGlyph() {
        super("/fx-svg/select.svg");
    }

    /**
     * 构造指定尺寸的选择 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public SelectSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工宽/高缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double heightScaling() {
//        return 0.6;
//    }
//
//    @Override
//    public double widthScaling() {
//        return 0.9;
//    }
}

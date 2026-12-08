package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 提交 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class SubmitSVGGlyph extends SVGGlyph {

    /**
     * 构造提交 SVG 图标控件
     */
    public SubmitSVGGlyph() {
        super("/fx-svg/check.svg");
    }

    /**
     * 构造指定尺寸的提交 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public SubmitSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double sizeScaling() {
//        return 0.9;
//    }

    // 已停用手工宽/高缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double widthScaling() {
//        return 1.1;
//    }
//
//    @Override
//    public double heightScaling() {
//        return 0.9;
//    }
}

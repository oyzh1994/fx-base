package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 关闭 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class CloseSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public CloseSVGGlyph() {
        super("/fx-svg/close.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public CloseSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double sizeScaling() {
//        return 0.75;
//    }
}

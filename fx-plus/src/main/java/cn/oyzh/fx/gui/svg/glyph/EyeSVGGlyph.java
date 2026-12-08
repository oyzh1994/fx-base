package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 眼睛 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class EyeSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public EyeSVGGlyph() {
        super("/fx-svg/eye.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public EyeSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工宽/高缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double widthScaling() {
//        return 1.2;
//    }
}

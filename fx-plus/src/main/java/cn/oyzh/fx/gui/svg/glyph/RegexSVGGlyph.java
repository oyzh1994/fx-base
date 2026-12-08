package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 正则表达式 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class RegexSVGGlyph extends SVGGlyph {

    /**
     * 构造正则表达式 SVG 图标控件
     */
    public RegexSVGGlyph() {
        super("/fx-svg/regex.svg");
    }

    /**
     * 构造指定尺寸的正则表达式 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public RegexSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double sizeScaling() {
//        return 0.85;
//    }
}

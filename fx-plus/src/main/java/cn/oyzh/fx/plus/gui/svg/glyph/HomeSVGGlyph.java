package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 主页 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class HomeSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public HomeSVGGlyph() {
        super("/fx-svg/home.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public HomeSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

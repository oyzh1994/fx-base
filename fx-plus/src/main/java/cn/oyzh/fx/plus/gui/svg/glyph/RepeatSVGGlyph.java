package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 重复 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class RepeatSVGGlyph extends SVGGlyph {

    /**
     * 构造重复 SVG 图标控件
     */
    public RepeatSVGGlyph() {
        super("/fx-svg/repeated.svg");
    }

    /**
     * 构造指定尺寸的重复 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public RepeatSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

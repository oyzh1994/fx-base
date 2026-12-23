package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 信息 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-05-14
 */
public class InfoSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public InfoSVGGlyph() {
        super("/fx-svg/info-circle.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public InfoSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

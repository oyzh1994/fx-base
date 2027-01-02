package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Redka 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class RedkaSVGGlyph extends SVGGlyph {

    /**
     * 构造 Redka 协议 SVG 图标控件
     */
    public RedkaSVGGlyph() {
        super("/fx-svg/protol/redka.svg");
    }

    /**
     * 构造指定尺寸的 Redka 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public RedkaSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

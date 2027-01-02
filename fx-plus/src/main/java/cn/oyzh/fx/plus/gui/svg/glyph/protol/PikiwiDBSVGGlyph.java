package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * PikiwiDB 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class PikiwiDBSVGGlyph extends SVGGlyph {

    /**
     * 构造 PikiwiDB 协议 SVG 图标控件
     */
    public PikiwiDBSVGGlyph() {
        super("/fx-svg/protol/pikiwidb.svg");
    }

    /**
     * 构造指定尺寸的 PikiwiDB 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public PikiwiDBSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

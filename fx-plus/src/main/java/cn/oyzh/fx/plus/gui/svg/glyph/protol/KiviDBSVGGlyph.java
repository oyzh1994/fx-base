package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * KiviDB 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class KiviDBSVGGlyph extends SVGGlyph {

    /**
     * 构造 KiviDB 协议 SVG 图标控件
     */
    public KiviDBSVGGlyph() {
        super("/fx-svg/protol/kividb.svg");
    }

    /**
     * 构造指定尺寸的 KiviDB 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public KiviDBSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

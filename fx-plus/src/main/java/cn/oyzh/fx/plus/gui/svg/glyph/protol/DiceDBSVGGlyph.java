package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * DiceDB 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class DiceDBSVGGlyph extends SVGGlyph {

    /**
     * 构造 DiceDB 协议 SVG 图标控件
     */
    public DiceDBSVGGlyph() {
        super("/fx-svg/protol/dicedb.svg");
    }

    /**
     * 构造指定尺寸的 DiceDB 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public DiceDBSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

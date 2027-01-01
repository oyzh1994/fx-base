package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Garnet 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-11-08
 */
public class GarnetSVGGlyph extends SVGGlyph {

    /**
     * 构造 Garnet 协议 SVG 图标控件
     */
    public GarnetSVGGlyph() {
        super("/fx-svg/protol/garnet.svg");
    }

    /**
     * 构造指定尺寸的 Garnet 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public GarnetSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

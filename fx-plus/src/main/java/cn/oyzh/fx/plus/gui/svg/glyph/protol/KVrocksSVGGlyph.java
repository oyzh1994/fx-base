package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * HTTP 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-11-08
 */
public class KVrocksSVGGlyph extends SVGGlyph {

    /**
     * 构造 HTTP 协议 SVG 图标控件
     */
    public KVrocksSVGGlyph() {
        super("/fx-svg/protol/kvrocks.svg");
    }

    /**
     * 构造指定尺寸的 HTTP 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public KVrocksSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * memcached 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-11-08
 */
public class TendisSVGGlyph extends SVGGlyph {

    /**
     * 构造 memcached 协议 SVG 图标控件
     */
    public TendisSVGGlyph() {
        super("/fx-svg/protol/Memcached.svg");
    }

    /**
     * 构造指定尺寸的 memcached 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public TendisSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

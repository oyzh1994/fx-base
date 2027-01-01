package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 关于 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-05-14
 */
public class RedisSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public RedisSVGGlyph() {
        super("/fx-svg/protol/redis.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public RedisSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

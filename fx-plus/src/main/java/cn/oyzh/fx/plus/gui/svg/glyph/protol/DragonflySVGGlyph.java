package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Dragonfly 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-01
 */
public class DragonflySVGGlyph extends SVGGlyph {

    /**
     * 构造 Dragonfly 协议 SVG 图标控件
     */
    public DragonflySVGGlyph() {
        super("/fx-svg/protol/dragonfly.svg");
    }

    /**
     * 构造指定尺寸的 Dragonfly 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public DragonflySVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

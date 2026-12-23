package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 主键 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class KeySVGGlyph extends SVGGlyph {

    /**
     * 构造主键 SVG 图标控件
     */
    public KeySVGGlyph() {
        super("/fx-svg/database/Key.svg");
    }

    /**
     * 构造指定尺寸的主键 SVG 图标控件
     *
     * @param size 尺寸
     */
    public KeySVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

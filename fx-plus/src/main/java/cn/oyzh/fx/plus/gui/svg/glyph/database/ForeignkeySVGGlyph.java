package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 外键 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class ForeignkeySVGGlyph extends SVGGlyph {

    /**
     * 构造外键 SVG 图标控件
     */
    public ForeignkeySVGGlyph() {
        super("/fx-svg/database/foreignkey.svg");
    }

    /**
     * 构造指定尺寸的外键 SVG 图标控件
     *
     * @param size 尺寸
     */
    public ForeignkeySVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

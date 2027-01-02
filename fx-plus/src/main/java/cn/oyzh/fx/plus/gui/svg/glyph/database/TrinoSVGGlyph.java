package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Trino 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class TrinoSVGGlyph extends SVGGlyph {

    /**
     * 构造Trino 数据库 SVG 图标控件
     */
    public TrinoSVGGlyph() {
        super("/fx-svg/database/trino.svg");
    }

    /**
     * 构造指定尺寸的Trino 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public TrinoSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

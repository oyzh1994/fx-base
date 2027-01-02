package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Presto 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class PrestoSVGGlyph extends SVGGlyph {

    /**
     * 构造Presto 数据库 SVG 图标控件
     */
    public PrestoSVGGlyph() {
        super("/fx-svg/database/Presto.svg");
    }

    /**
     * 构造指定尺寸的Presto 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public PrestoSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

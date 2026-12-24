package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * GreatSQL 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class GreatsqlSVGGlyph extends SVGGlyph {

    /**
     * 构造GreatSQL 数据库 SVG 图标控件
     */
    public GreatsqlSVGGlyph() {
        super("/fx-svg/database/GreatSQL.svg");
    }

    /**
     * 构造指定尺寸的GreatSQL 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public GreatsqlSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

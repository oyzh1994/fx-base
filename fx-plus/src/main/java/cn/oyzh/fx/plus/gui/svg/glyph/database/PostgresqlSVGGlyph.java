package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * postgresql 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-11-06
 */
public class PostgresqlSVGGlyph extends SVGGlyph {

    /**
     * 构造postgresql 数据库 SVG 图标控件
     */
    public PostgresqlSVGGlyph() {
        super("/fx-svg/database/postgresql.svg");
    }

    /**
     * 构造指定尺寸的postgresql 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public PostgresqlSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

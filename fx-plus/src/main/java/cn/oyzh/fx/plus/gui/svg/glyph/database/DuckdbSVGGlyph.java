package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * DuckDB 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class DuckdbSVGGlyph extends SVGGlyph {

    /**
     * 构造 DuckDB 数据库 SVG 图标控件
     */
    public DuckdbSVGGlyph() {
        super("/fx-svg/database/duckdb.svg");
    }

    /**
     * 构造指定尺寸的 DuckDB 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public DuckdbSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}
package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * PolarDB-X 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class PolardbxSVGGlyph extends SVGGlyph {

    /**
     * 构造 PolarDB-X 数据库 SVG 图标控件
     */
    public PolardbxSVGGlyph() {
        super("/fx-svg/database/polardbx.svg");
    }

    /**
     * 构造指定尺寸的 PolarDB-X 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public PolardbxSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}
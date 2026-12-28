package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * ClickHouse 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class DoltSVGGlyph extends SVGGlyph {

    /**
     * 构造ClickHouse 数据库 SVG 图标控件
     */
    public DoltSVGGlyph() {
        super("/fx-svg/database/Dolt.svg");
    }

    /**
     * 构造指定尺寸的ClickHouse 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public DoltSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

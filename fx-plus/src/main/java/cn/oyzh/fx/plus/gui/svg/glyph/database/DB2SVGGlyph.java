package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * SQL Server 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class DB2SVGGlyph extends SVGGlyph {

    /**
     * 构造SQL Server 数据库 SVG 图标控件
     */
    public DB2SVGGlyph() {
        super("/fx-svg/database/DB2.svg");
    }

    /**
     * 构造指定尺寸的SQL Server 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public DB2SVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Microsoft Access 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class HiveSVGGlyph extends SVGGlyph {

    /**
     * 构造Microsoft Access 数据库 SVG 图标控件
     */
    public HiveSVGGlyph() {
        super("/fx-svg/database/hive.svg");
    }

    /**
     * 构造指定尺寸的Microsoft Access 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public HiveSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

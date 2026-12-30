package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Microsoft Access 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class QuestDBSVGGlyph extends SVGGlyph {

    /**
     * 构造Microsoft Access 数据库 SVG 图标控件
     */
    public QuestDBSVGGlyph() {
        super("/fx-svg/database/QuestDB.svg");
    }

    /**
     * 构造指定尺寸的Microsoft Access 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public QuestDBSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * kingbase 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class KingbaseSVGGlyph extends SVGGlyph {

    /**
     * 构造kingbase 数据库 SVG 图标控件
     */
    public KingbaseSVGGlyph() {
        super("/fx-svg/database/kingbase.svg");
    }

    /**
     * 构造指定尺寸的kingbase 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public KingbaseSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}
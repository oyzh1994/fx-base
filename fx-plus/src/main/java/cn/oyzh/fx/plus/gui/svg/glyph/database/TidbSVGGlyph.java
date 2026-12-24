package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * TiDB 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class TidbSVGGlyph extends SVGGlyph {

    /**
     * 构造TiDB数据库 SVG 图标控件
     */
    public TidbSVGGlyph() {
        super("/fx-svg/database/TIDB.svg");
    }

    /**
     * 构造指定尺寸的TiDB数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public TidbSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

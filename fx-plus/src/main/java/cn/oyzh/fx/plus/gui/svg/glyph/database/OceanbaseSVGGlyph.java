package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * OceanBase 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class OceanbaseSVGGlyph extends SVGGlyph {

    /**
     * 构造OceanBase 数据库 SVG 图标控件
     */
    public OceanbaseSVGGlyph() {
        super("/fx-svg/database/oceanbase.svg");
    }

    /**
     * 构造指定尺寸的OceanBase 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public OceanbaseSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

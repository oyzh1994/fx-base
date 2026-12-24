package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * openGauss 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class OpenGuassSVGGlyph extends SVGGlyph {

    /**
     * 构造 openGauss 数据库 SVG 图标控件
     */
    public OpenGuassSVGGlyph() {
        super("/fx-svg/database/openguass.svg");
    }

    /**
     * 构造指定尺寸的 openGauss 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public OpenGuassSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

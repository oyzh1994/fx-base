package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * InterSystems IRIS 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class IrisSVGGlyph extends SVGGlyph {

    /**
     * 构造InterSystems IRIS 数据库 SVG 图标控件
     */
    public IrisSVGGlyph() {
        super("/fx-svg/database/iris.svg");
    }

    /**
     * 构造指定尺寸的InterSystems IRIS 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public IrisSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

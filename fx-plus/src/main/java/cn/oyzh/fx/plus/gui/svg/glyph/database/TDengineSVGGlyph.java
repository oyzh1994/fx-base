package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 检查约束 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-11-04
 */
public class TDengineSVGGlyph extends SVGGlyph {

    /**
     * 构造检查约束 SVG 图标控件
     */
    public TDengineSVGGlyph() {
        super("/fx-svg/database/TDengine.svg");
    }

    /**
     * 构造指定尺寸的检查约束 SVG 图标控件
     *
     * @param size 尺寸
     */
    public TDengineSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

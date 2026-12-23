package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 暂停 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-03-13
 */
public class PauseSVGGlyph extends SVGGlyph {

    /**
     * 构造暂停 SVG 图标控件
     */
    public PauseSVGGlyph() {
        super("/fx-svg/pause.svg");
    }

    /**
     * 构造指定尺寸的暂停 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public PauseSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

}

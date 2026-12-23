package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 列表展开状态图标
 *
 * @author oyzh
 * @since 2026-10-18
 */
public class ExpandListSVGGlyph extends SVGGlyph {

    /**
     * 构造列表展开图标
     */
    public ExpandListSVGGlyph() {
        super("/fx-svg/arrow-down-double-line.svg");
    }

    /**
     * 构造指定尺寸的列表展开图标
     *
     * @param size 图标尺寸
     */
    public ExpandListSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

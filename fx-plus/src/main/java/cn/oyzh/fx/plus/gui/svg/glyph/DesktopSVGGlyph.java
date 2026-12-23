package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 桌面 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class DesktopSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public DesktopSVGGlyph() {
        super("/fx-svg/desktop.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public DesktopSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

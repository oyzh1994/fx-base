package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 并发命令 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-21
 */
public class ParallelSVGGlyph extends SVGGlyph {

    /**
     * 构造并发命令 SVG 图标控件
     */
    public ParallelSVGGlyph() {
        super("/fx-svg/parallel.svg");
    }

    /**
     * 构造指定尺寸的并发命令 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public ParallelSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

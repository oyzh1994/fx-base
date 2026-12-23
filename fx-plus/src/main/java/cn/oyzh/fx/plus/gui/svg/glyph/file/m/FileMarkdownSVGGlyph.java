package cn.oyzh.fx.plus.gui.svg.glyph.file.m;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Markdown 文档 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileMarkdownSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileMarkdownSVGGlyph() {
        super("/fx-svg/file/m/file-markdown.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileMarkdownSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

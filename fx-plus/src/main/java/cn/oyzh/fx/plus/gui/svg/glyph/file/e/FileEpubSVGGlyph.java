package cn.oyzh.fx.plus.gui.svg.glyph.file.e;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * EPUB 电子书 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileEpubSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileEpubSVGGlyph() {
        super("/fx-svg/file/e/file-epub.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileEpubSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

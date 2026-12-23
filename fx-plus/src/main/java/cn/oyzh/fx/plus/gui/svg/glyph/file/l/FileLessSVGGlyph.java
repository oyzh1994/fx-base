package cn.oyzh.fx.plus.gui.svg.glyph.file.l;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * LESS 样式文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileLessSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileLessSVGGlyph() {
        super("/fx-svg/file/l/file-less.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileLessSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

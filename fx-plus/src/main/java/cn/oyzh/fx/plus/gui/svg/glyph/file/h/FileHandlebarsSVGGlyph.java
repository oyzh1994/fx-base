package cn.oyzh.fx.plus.gui.svg.glyph.file.h;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Handlebars 模板文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileHandlebarsSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileHandlebarsSVGGlyph() {
        super("/fx-svg/file/h/file-handlebars.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileHandlebarsSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

package cn.oyzh.fx.plus.gui.svg.glyph.file.j;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * JSP 页面文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileJspSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileJspSVGGlyph() {
        super("/fx-svg/file/j/file-jsp.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileJspSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

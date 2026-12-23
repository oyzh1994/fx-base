package cn.oyzh.fx.plus.gui.svg.glyph.file.p;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Python 字节码文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FilePycSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FilePycSVGGlyph() {
        super("/fx-svg/file/p/file-pyc.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FilePycSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

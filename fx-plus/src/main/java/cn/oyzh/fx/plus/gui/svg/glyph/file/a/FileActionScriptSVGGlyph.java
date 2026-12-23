package cn.oyzh.fx.plus.gui.svg.glyph.file.a;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * ActionScript 源文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileActionScriptSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileActionScriptSVGGlyph() {
        super("/fx-svg/file/a/file-actionscript.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileActionScriptSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

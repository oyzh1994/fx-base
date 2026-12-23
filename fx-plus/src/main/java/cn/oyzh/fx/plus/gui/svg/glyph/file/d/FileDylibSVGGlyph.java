package cn.oyzh.fx.plus.gui.svg.glyph.file.d;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * macOS 动态库文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileDylibSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileDylibSVGGlyph() {
        super("/fx-svg/file/d/file-dylib.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileDylibSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

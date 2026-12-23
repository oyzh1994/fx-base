package cn.oyzh.fx.plus.gui.svg.glyph.file.a;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * AAC 音频文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileAacSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileAacSVGGlyph() {
        super("/fx-svg/file/a/file-aac.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileAacSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

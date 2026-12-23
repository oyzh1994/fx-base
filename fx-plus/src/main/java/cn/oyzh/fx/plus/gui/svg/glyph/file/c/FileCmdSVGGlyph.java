package cn.oyzh.fx.plus.gui.svg.glyph.file.c;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Windows 命令脚本文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileCmdSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileCmdSVGGlyph() {
        super("/fx-svg/file/c/file-cmd.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileCmdSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

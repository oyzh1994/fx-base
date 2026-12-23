package cn.oyzh.fx.plus.gui.svg.glyph.file.p;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * PowerShell 脚本文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FilePowershellSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FilePowershellSVGGlyph() {
        super("/fx-svg/file/p/file-powershell.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FilePowershellSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

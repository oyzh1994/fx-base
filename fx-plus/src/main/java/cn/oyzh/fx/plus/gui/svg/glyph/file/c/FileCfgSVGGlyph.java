package cn.oyzh.fx.plus.gui.svg.glyph.file.c;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 配置文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileCfgSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileCfgSVGGlyph() {
        super("/fx-svg/file/c/file-cfg.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileCfgSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

package cn.oyzh.fx.plus.gui.svg.glyph.file.y;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * YAML 配置文件 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-06-16
 */
public class FileYamlSVGGlyph extends SVGGlyph {

    /**
     * 构造器，加载默认尺寸的图标。
     */
    public FileYamlSVGGlyph() {
        super("/fx-svg/file/y/file-yaml.svg");
    }

    /**
     * 构造器，加载指定尺寸的图标。
     *
     * @param size 图标尺寸
     */
    public FileYamlSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

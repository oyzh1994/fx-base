package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 新增文档 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class AddDocumentSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public AddDocumentSVGGlyph() {
        super("/fx-svg/add-document.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public AddDocumentSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    @Override
    public double widthScaling() {
        return 0.9;
    }
}


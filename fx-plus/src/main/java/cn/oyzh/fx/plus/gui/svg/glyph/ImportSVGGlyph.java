package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 导入 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class ImportSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public ImportSVGGlyph() {
        super("/fx-svg/import.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public ImportSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

//    @Override
//    public void initNode() {
//        this.setTipText(I18nHelper._import());
//        super.initNode();
//    }

    @Override
    public double widthScaling() {
        return 1.1;
    }

    @Override
    public double heightScaling() {
        return 0.9;
    }
}

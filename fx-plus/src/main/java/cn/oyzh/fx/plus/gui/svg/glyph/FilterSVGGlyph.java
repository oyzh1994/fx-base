package cn.oyzh.fx.plus.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 过滤 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-10
 */
public class FilterSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public FilterSVGGlyph() {
        super("/fx-svg/filter.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public FilterSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

//    @Override
//    public void initNode() {
//        this.setTipText(I18nHelper.filter());
//        super.initNode();
//    }
}

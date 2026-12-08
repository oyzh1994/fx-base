package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 区分大小写 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class MatchCaseSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public MatchCaseSVGGlyph() {
        super("/fx-svg/match_case.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public MatchCaseSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工宽/高缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double heightScaling() {
//        return 0.83;
//    }
}

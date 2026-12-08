package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 定位 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-10
 */
public class PositioningSVGGlyph  extends SVGGlyph {

    /**
     * 构造定位 SVG 图标控件
     */
    public PositioningSVGGlyph() {
        super("/fx-svg/positioning.svg");
    }

    /**
     * 构造指定尺寸的定位 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public PositioningSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double sizeScaling() {
//        return 1.05;
//    }
}

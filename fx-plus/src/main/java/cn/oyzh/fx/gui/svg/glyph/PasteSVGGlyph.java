package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 粘贴 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-04-10
 */
public class PasteSVGGlyph extends SVGGlyph {

    /**
     * 构造粘贴 SVG 图标控件
     */
    public PasteSVGGlyph() {
        super("/fx-svg/file-paste.svg");
    }

    /**
     * 构造指定尺寸的粘贴 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public PasteSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工宽/高缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double widthScaling() {
//        return 0.875;
//    }
}

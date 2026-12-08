package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 关于 SVG 图标控件
 *
 * @author oyzh
 * @since 2024-05-14
 */
public class ICloudSVGGlyph extends SVGGlyph {

    /**
     * 构造 SVG 图标控件
     */
    public ICloudSVGGlyph() {
        super("/fx-svg/iCloud.svg");
    }

    /**
     * 构造指定尺寸的 SVG 图标控件
     *
     * @param size 尺寸
     */
    public ICloudSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

//    /**
//     * 云朵原始路径为 1024x683，按控件宽高等比缩放，避免被拉伸变形
//     * 已停用：SVGGlyph#contentScaleX/contentScaleY 已统一按路径包围盒长边等比适配，此覆写不再需要
//     *
//     * @return X 轴缩放系数
//     */
//    @Override
//    protected double contentScaleX() {
//        return super.ratio(true);
//    }
//
//    /**
//     * 云朵原始路径为 1024x683，按控件宽高等比缩放，避免被拉伸变形
//     * 已停用：SVGGlyph#contentScaleX/contentScaleY 已统一按路径包围盒长边等比适配，此覆写不再需要
//     *
//     * @return Y 轴缩放系数
//     */
//    @Override
//    protected double contentScaleY() {
//        return super.ratio(false);
//    }
}

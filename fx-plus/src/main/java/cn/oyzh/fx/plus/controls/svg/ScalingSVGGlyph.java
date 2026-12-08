// 已停用：缩放逻辑已全部合并到 cn.oyzh.fx.plus.controls.svg.SVGGlyph，所有子类已改为直接继承 SVGGlyph。
// 原实现整体保留为注释，仅作历史参考，不再参与编译。
//package cn.oyzh.fx.plus.controls.svg;
//
//import javafx.scene.paint.Paint;
//
//
///**
// * 缩放svg图像
// * 缩放方法已合并到 {@link SVGGlyph}，此类仅保留以兼容现有子类，待清理
// *
// * @author oyzh
// * @since 2026-05-29
// */
//public class ScalingSVGGlyph extends SVGGlyph {
//
//    /**
//     * 构造缩放图标对象。
//     *
//     * @param url 地址
//     */
//    public ScalingSVGGlyph(String url) {
//        super(url);
//    }
//
//    /**
//     * 构造缩放图标对象。
//     *
//     * @param url 地址
//     * @param color 颜色
//     */
//    public ScalingSVGGlyph(String url, Paint color) {
//        super(url, color);
//    }
//
//    /**
//     * 构造缩放图标对象。
//     *
//     * @param url 地址
//     * @param size 大小
//     */
//    public ScalingSVGGlyph(String url, String size) {
//        super(url, size);
//    }
//
//    /**
//     * 构造缩放图标对象。
//     *
//     * @param url 地址
//     * @param size 大小
//     */
//    public ScalingSVGGlyph(String url, double size) {
//        super(url, size);
//    }
//
//    // 以下缩放方法已合并到 SVGGlyph：size/width/height 手工缩放保留，并在 contentScaleX/contentScaleY 中
//    // 叠加到按路径包围盒长边的等比基准之上；仅 calculateSize 里的 Insets 边距屏障已撤销，保留注释仅作历史参考。
//
//    //@Override
//    //protected double[] calculateSize(double size) {
//    //    double w, h;
//    //    // 针对部分图标的处理
//    //    if (this.sizeScaling() != 1.0) {
//    //        w = h = size * this.sizeScaling();
//    //    } else {
//    //        w = h = size;
//    //    }
//    //    if (this.widthScaling() != 1.0) {
//    //        w *= this.widthScaling();
//    //    }
//    //    if (this.heightScaling() != 1.0) {
//    //        h *= this.heightScaling();
//    //    }
//    //    // 旧不对称图标的边距屏障（已撤销）：按高度差补 Insets，统一等比适配后不再需要
//    //    if (h != size) {
//    //        Insets padding = this.getPadding();
//    //        Insets insets;
//    //        if (padding == null) {
//    //            insets = new Insets(size - h, 0, 0, 0);
//    //        } else {
//    //            insets = new Insets(size - h, padding.getRight(), padding.getBottom(), padding.getLeft());
//    //        }
//    //        this.setPadding(insets);
//    //    }
//    //    return new double[]{w, h};
//    //}
//
//    //@Override
//    //protected double contentScaleX() {
//    //    return this.sizeScaling() * this.widthScaling();
//    //}
//
//    //@Override
//    //protected double contentScaleY() {
//    //    return this.sizeScaling() * this.heightScaling();
//    //}
//
//    ///**
//    // * 当设置标准大小时，缩放此组件大小
//    // *
//    // * @return 结果
//    // */
//    //public double sizeScaling() {
//    //    return 1.0;
//    //}
//
//    ///**
//    // * 当设置标准大小时，缩放此组件宽大小
//    // *
//    // * @return 结果
//    // */
//    //public double widthScaling() {
//    //    return 1.0;
//    //}
//
//    ///**
//    // * 当设置标准大小时，缩放此组件高大小
//    // *
//    // * @return 结果
//    // */
//    //public double heightScaling() {
//    //    return 1.0;
//    //}
//
//}

package cn.oyzh.fx.gui.svg.glyph;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * 上传下载 SVG 图标控件
 *
 * @author oyzh
 * @since 2025-12-25
 */
public class UploadDownloadSVGGlyph extends SVGGlyph {

    /**
     * 构造上传下载 SVG 图标控件
     */
    public UploadDownloadSVGGlyph() {
        super("/fx-svg/upload-download.svg");
    }

    /**
     * 构造指定尺寸的上传下载 SVG 图标控件
     *
     * @param size 图标尺寸
     */
    public UploadDownloadSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }

    // 已停用手工宽/高缩放：统一由 SVGGlyph#contentScaleX/contentScaleY 按路径包围盒等比适配
//    @Override
//    public double heightScaling() {
//        return 0.875;
//    }
}

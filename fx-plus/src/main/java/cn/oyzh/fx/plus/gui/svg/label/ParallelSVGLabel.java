package cn.oyzh.fx.plus.gui.svg.label;

import cn.oyzh.fx.plus.gui.svg.glyph.ParallelSVGGlyph;
import cn.oyzh.fx.plus.controls.svg.SVGLabel;
import cn.oyzh.i18n.I18nHelper;

/**
 * 并发命令标签
 *
 * @author oyzh
 * @since 2026-12-21
 */
public class ParallelSVGLabel extends SVGLabel {

    /**
     * 构造并发命令标签
     */
    public ParallelSVGLabel() {
        this.setGraphic(new ParallelSVGGlyph());
    }

    /**
     * 构造并发命令标签
     *
     * @param size 图标尺寸
     */
    public ParallelSVGLabel(String size) {
        this();
        this.setSizeStr(size);
    }

    @Override
    public void initNode() {
        this.setText(I18nHelper.parallel());
        super.initNode();
    }
}

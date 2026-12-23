package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.SplitViewSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;

/**
 * 分屏按钮
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class SplitViewButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.init(new SplitViewSVGGlyph());
        super.initNode();
    }
}

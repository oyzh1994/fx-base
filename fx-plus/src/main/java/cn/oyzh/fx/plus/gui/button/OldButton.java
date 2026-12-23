package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.OldSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;

/**
 * 旧版按钮
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class OldButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("danger");
        this.init(new OldSVGGlyph());
        super.initNode();
    }
}

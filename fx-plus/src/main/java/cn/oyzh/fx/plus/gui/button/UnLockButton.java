package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.UnLockSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;

/**
 * 解锁按钮
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class UnLockButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("accent");
        this.init(new UnLockSVGGlyph());
        super.initNode();
    }
}

package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.PrevStepSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 上一步按钮
 *
 * @author oyzh
 * @since 2024-08-26
 */
public class PrevStepButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("accent");
        this.setText(I18nHelper.prevStep());
        this.setTipText(I18nHelper.prevStep());
        this.init(new PrevStepSVGGlyph());
        super.initNode();
    }
}

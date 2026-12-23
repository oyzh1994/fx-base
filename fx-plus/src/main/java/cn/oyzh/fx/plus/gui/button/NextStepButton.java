package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.NextStepSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 下一步按钮
 *
 * @author oyzh
 * @since 2024-08-26
 */
public class NextStepButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("accent");
        this.setText(I18nHelper.nextStep());
        this.setTipText(I18nHelper.nextStep());
        this.init(new NextStepSVGGlyph());
        super.initNode();
    }
}

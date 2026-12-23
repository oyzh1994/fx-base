package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.CalcSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 计算按钮
 *
 * @author oyzh
 * @since 2024-04-08
 */
public class CalcButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("accent");
        this.setText(I18nHelper.calc());
        this.setTipText(I18nHelper.calc());
        this.init(new CalcSVGGlyph());
        super.initNode();
    }
}

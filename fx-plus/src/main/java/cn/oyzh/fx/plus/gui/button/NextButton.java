package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.NextSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 下一个按钮
 *
 * @author oyzh
 * @since 2024-08-09
 */
public class NextButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("accent");
        this.setText(I18nHelper.next());
        this.setTipText(I18nHelper.next());
        this.init(new NextSVGGlyph());
        super.initNode();
    }
}

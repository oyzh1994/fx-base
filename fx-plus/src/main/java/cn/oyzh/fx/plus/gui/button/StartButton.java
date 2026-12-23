package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.SubmitSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 启动按钮
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class StartButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("accent");
        this.setText(I18nHelper.start());
        this.setTipText(I18nHelper.start());
        this.init(new SubmitSVGGlyph());
        super.initNode();
    }
}

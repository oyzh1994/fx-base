package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.SettingSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 设置按钮
 *
 * @author oyzh
 * @since 2024-07-11
 */
public class SettingButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.setText(I18nHelper.setting());
        this.setTipText(I18nHelper.setting());
        this.init(new SettingSVGGlyph());
        super.initNode();
    }
}

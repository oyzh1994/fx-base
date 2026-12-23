package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.ClearSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 清空按钮
 *
 * @author oyzh
 * @since 2024-04-08
 */
public class ClearButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("danger");
        this.setText(I18nHelper.clear());
        this.setTipText(I18nHelper.clear());
        this.init(new ClearSVGGlyph());
        super.initNode();
    }
}

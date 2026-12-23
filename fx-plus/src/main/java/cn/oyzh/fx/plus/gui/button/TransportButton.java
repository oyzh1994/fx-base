package cn.oyzh.fx.plus.gui.button;

import cn.oyzh.fx.plus.gui.svg.glyph.TransportSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 传输按钮
 *
 * @author oyzh
 * @since 2024-04-10
 */
public class TransportButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.setText(I18nHelper.transport());
        this.setTipText(I18nHelper.transport());
        this.init(new TransportSVGGlyph());
        super.initNode();
    }
}

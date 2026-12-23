package cn.oyzh.fx.plus.gui.button;

import cn.oyzh.fx.plus.gui.svg.glyph.database.DumpSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 转储按钮
 *
 * @author oyzh
 * @since 2024-08-28
 */
public class DumpButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.setText(I18nHelper.dump());
        this.setTipText(I18nHelper.dump());
        this.init(new DumpSVGGlyph());
        super.initNode();
    }
}

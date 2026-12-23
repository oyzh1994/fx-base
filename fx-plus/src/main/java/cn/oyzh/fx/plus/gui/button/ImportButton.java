package cn.oyzh.fx.plus.gui.button;

import cn.oyzh.fx.plus.gui.svg.glyph.ImportSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 导入按钮
 *
 * @author oyzh
 * @since 2024-04-11
 */
public class ImportButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.setText(I18nHelper._import());
        this.setTipText(I18nHelper._import());
        this.init(new ImportSVGGlyph());
        super.initNode();
    }
}

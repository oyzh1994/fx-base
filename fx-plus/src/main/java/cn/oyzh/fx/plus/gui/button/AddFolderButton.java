package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.AddGroupSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 新建文件夹按钮
 *
 * @author oyzh
 * @since 2024-04-08
 */
public class AddFolderButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("accent");
        this.setText(I18nHelper.addFolder1());
        this.setTipText(I18nHelper.addFolder1());
        this.init(new AddGroupSVGGlyph());
        super.initNode();
    }
}

package cn.oyzh.fx.plus.gui.button;


import cn.oyzh.fx.plus.gui.svg.glyph.CloseSVGGlyph;
import cn.oyzh.fx.plus.controls.button.IconButton;
import cn.oyzh.i18n.I18nHelper;

/**
 * 取消按钮，点击后隐藏当前窗口
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class CancelButton extends IconButton {

    @Override
    public void initNode() {
        this.setRealHeight(30);
        this.addClass("danger");
        this.setText(I18nHelper.cancel());
        this.setTipText(I18nHelper.cancel());
        this.init(new CloseSVGGlyph());
        this.setOnAction(actionEvent -> this.getScene().getWindow().hide());
        super.initNode();
    }
}

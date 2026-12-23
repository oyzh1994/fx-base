package cn.oyzh.fx.plus.gui.text.field;

import cn.oyzh.fx.plus.controls.text.field.FXTextField;

/**
 * 禁用文本控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class DisabledTextField extends FXTextField {

    @Override
    public void initNode() {
        this.setDisable(true);
        this.setEditable(false);
        this.setPickOnBounds(true);
        super.initNode();
    }
}

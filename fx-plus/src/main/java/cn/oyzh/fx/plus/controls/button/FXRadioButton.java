package cn.oyzh.fx.plus.controls.button;

import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.adapter.TextAdapter;
import cn.oyzh.fx.plus.adapter.TipAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeGroup;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.scene.Cursor;
import javafx.scene.control.RadioButton;

/**
 * 单选按钮控件，继承自 RadioButton，支持主题、字体、状态、布局等适配
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXRadioButton extends RadioButton implements NodeGroup, NodeAdapter, ThemeAdapter, TextAdapter, StateAdapter, LayoutAdapter, TipAdapter, FontAdapter {

    {
        NodeManager.init(this);
    }

    /**
     * 反转选择
     */
    public void reversalSelected() {
        this.selected(!this.isSelected());
    }

    /**
     * 设置选中
     *
     * @param selected 选中
     */
    public void selected(boolean selected) {
        FXUtil.runWait(() -> super.setSelected(selected));
    }

    @Override
    public void initNode() {
        this.setCursor(Cursor.HAND);
        this.setMnemonicParsing(false);
        NodeAdapter.super.initNode();
    }
}

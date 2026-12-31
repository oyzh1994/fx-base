package cn.oyzh.fx.plus.controls.button;

import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.adapter.TextAdapter;
import cn.oyzh.fx.plus.adapter.TipAdapter;
import cn.oyzh.fx.plus.flex.FlexAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.mouse.MouseAdapter;
import cn.oyzh.fx.plus.node.NodeGroup;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;

/**
 * 按钮控件，继承自 Button，支持主题、字体、状态、提示等适配
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXButton extends Button implements FlexAdapter, NodeGroup, ThemeAdapter, TextAdapter, MouseAdapter, TipAdapter, StateAdapter, LayoutAdapter, FontAdapter {

    {
        NodeManager.init(this);
    }

    @Override
    public void initNode() {
        this.setCursor(Cursor.HAND);
        this.setPickOnBounds(true);
        this.setMnemonicParsing(false);
        FlexAdapter.super.initNode();
//        this.setFocusTraversable(false);
    }

    /**
     * 构造按钮对象。
     */
    public FXButton() {
        super();
    }

    /**
     * 构造按钮对象。
     *
     * @param text 文本
     */
    public FXButton(String text) {
        super(text);
    }

//    @Override
//    public boolean isEnableTheme() {
//        return ThemeAdapter.super.isEnableTheme();
//    }
//
//    @Override
//    public void setEnableTheme(boolean enableTheme) {
//        ThemeAdapter.super.setEnableTheme(enableTheme);
//    }

    /**
     * 执行文本处理
     *
     * @param text 文本
     */
    public void text(String text) {
        FXUtil.runWait(() -> super.setText(text));
    }

    /**
     * 设置图标
     *
     * @param node 节点
     */
    public void graphic(Node node) {
        FXUtil.runWait(() -> super.setGraphic(node));
    }

    @Override
    public void resize(double width, double height) {
        double[] size = this.computeSize(width, height);
        super.resize(size[0], size[1]);
        this.resizeNode();
    }
}

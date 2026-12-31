package cn.oyzh.fx.plus.menu;

import cn.oyzh.common.object.Destroyable;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.adapter.TextAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.font.FontUtil;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.node.NodeUtil;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import javafx.scene.Node;
import javafx.scene.control.Menu;

/**
 * 自定义菜单，支持状态、主题与字体适配
 *
 * @author oyzh
 * @since 2025-07-24
 */
public class FXMenu extends Menu implements TextAdapter, NodeAdapter, StateAdapter, ThemeAdapter, FontAdapter, Destroyable {

    {
        NodeManager.init(this);
    }

    //    {
    ////        this.setStyle("-fx-padding: 0 0 0 0;");
    //        this.disableProperty().addListener((observable, oldValue, newValue) -> {
    //            if (this.getGraphic() != null) {
    //                this.getGraphic().setDisable(newValue);
    //            }
    //        });
    //    }

    /**
     * 构造菜单对象。
     */
    public FXMenu() {
        super();
    }

    /**
     * 构造菜单对象。
     *
     * @param text 文本
     */
    public FXMenu(String text) {
        this(null, text, null);
    }

    /**
     * 构造菜单对象。
     *
     * @param text   文本
     * @param action 执行动作
     */
    public FXMenu(String text, Runnable action) {
        this(null, text, action);
    }

    /**
     * 构造菜单对象。
     *
     * @param graphic 图形
     * @param text    文本
     * @param action  执行动作
     */
    public FXMenu(Node graphic, String text, Runnable action) {
        if (text != null) {
            super.setText(text);
        }
        if (graphic != null) {
            super.setGraphic(graphic);
        }
        if (action != null) {
            super.setOnAction(event -> action.run());
        }
    }

    /**
     * 获取宽度
     *
     * @return 宽度
     */
    public double getWidth() {
        String str = this.getText();
        Node graphic = this.getGraphic();
        double w = FontUtil.textWidth(str, this.getFont());
        if (graphic != null) {
            w += NodeUtil.getWidth(graphic);
        }
        return w;
    }

    @Override
    public void initNode() {
        //        this.setStyle("-fx-padding: 0 0 0 0;");
        this.disableProperty().addListener((observable, oldValue, newValue) -> {
            if (this.getGraphic() != null) {
                this.getGraphic().setDisable(newValue);
            }
        });
        NodeAdapter.super.initNode();
    }

    @Override
    public void destroy() {
        this.setText(null);
        this.setGraphic(null);
        this.setOnAction(null);
        NodeDestroyUtil.destroyObject(this);
    }
}

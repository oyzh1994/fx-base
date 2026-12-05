package cn.oyzh.fx.plus.controls.pane;

import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.flex.FlexAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

/**
 * 面板容器控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXPane extends Pane implements FlexAdapter, LayoutAdapter, NodeAdapter, ThemeAdapter, FontAdapter {

    {
        NodeManager.init(this);
    }

    /**
     * 构造面板对象。
     */
    public FXPane() {
        super();
    }

    /**
     * 构造面板对象。
     *
     * @param nodes...nodes 节点节点集合
     */
    public FXPane(Node...nodes) {
        super(nodes);
    }

    @Override
    public void resize(double width, double height) {
        double[] size = this.computeSize(width, height);
        super.resize(size[0], size[1]);
        this.resizeNode();
    }

    @Override
    protected void layoutChildren() {
        for (Node child : this.getChildren()) {
            child.autosize();
        }
        super.layoutChildren();
    }
}

package cn.oyzh.fx.gui.test;

import cn.oyzh.fx.gui.tree.view.RichTreeItem;
import cn.oyzh.fx.gui.tree.view.RichTreeView;
import cn.oyzh.fx.plus.drag.DragNodeItem;

import java.util.Objects;

/**
 * 树拖拽测试中的可拖拽子节点
 *
 * @author oyzh
 * @since 2025-08-29
 */
public class SubTreeItem extends RichTreeItem implements DragNodeItem {

    /**
     * 构造SubTreeItem实例
     *
     * @param treeView 树视图
     */
    public SubTreeItem(RichTreeView treeView) {
        super(treeView);
    }

    @Override
    public boolean allowDrag() {
        return true;
    }
}

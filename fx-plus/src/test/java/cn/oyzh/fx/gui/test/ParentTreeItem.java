package cn.oyzh.fx.gui.test;

import cn.oyzh.fx.plus.gui.tree.view.RichTreeItem;
import cn.oyzh.fx.plus.gui.tree.view.RichTreeView;
import cn.oyzh.fx.plus.drag.DragNodeItem;

/**
 * 树拖拽测试中的父节点，可接收子节点拖放
 *
 * @author oyzh
 * @since 2025-08-29
 */
public class ParentTreeItem extends RichTreeItem implements DragNodeItem {

    /**
     * 构造ParentTreeItem实例
     *
     * @param treeView 树视图
     */
    public ParentTreeItem(RichTreeView treeView) {
        super(treeView);
    }

    @Override
    public boolean allowDropNode(DragNodeItem item) {
        if (item instanceof SubTreeItem subTreeItem) {
            return true;
        }
        return false;
    }

    @Override
    public void onDropNode(DragNodeItem item) {
        if (item instanceof SubTreeItem subTreeItem) {
            subTreeItem.remove();
            // this.flushLocal();
            this.addChild(subTreeItem);
            // this.flushLocal();
            // TreeUtil(this);
        }
    }

}

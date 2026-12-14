package cn.oyzh.fx.plus.controls.tree.view;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.object.Destroyable;
import cn.oyzh.fx.plus.adapter.SelectAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.flex.FlexAdapter;
import cn.oyzh.fx.plus.keyboard.KeyListener;
import cn.oyzh.fx.plus.menu.ContextMenuAdapter;
import cn.oyzh.fx.plus.mouse.MouseAdapter;
import cn.oyzh.fx.plus.mouse.MouseUtil;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.theme.ThemeStyle;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.util.TreeViewUtil;
import javafx.event.EventTarget;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.KeyCode;

import java.util.List;
import java.util.function.Consumer;

/**
 * 树形视图控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXTreeView extends TreeView implements FlexAdapter, Destroyable, NodeAdapter, ThemeAdapter, ContextMenuAdapter, MouseAdapter, SelectAdapter<TreeItem<?>>, StateAdapter {

    {
        NodeManager.init(this);
    }

    /**
     * 拖动内容
     */
    protected String dragContent = "tree_view_drag";

    /**
     * 获取拖拽内容。
     *
     * @return 拖拽内容
     */
    public String getDragContent() {
        return dragContent;
    }

    /**
     * 初始化组件
     */
    protected void initTreeView() {
        this.initEvenListener();
    }

    /**
     * 初始化根节点
     */
    protected void initRoot() {
    }

    /**
     * 解析右键事件实际命中的树节点。
     *
     * <p>事件目标可能是单元格内的图标或文本；部分平台选中事件晚于右键事件，
     * 此时不能用 still-selected 的旧节点生成菜单。找不到单元格时才回退到选中项。</p>
     *
     * @param event 右键事件
     * @return 命中的树节点
     */
    private FXTreeItem<?> contextMenuTargetItem(ContextMenuEvent event) {
        EventTarget target = event.getTarget();
        if (target instanceof Node node) {
            for (Node current = node; current != null; current = current.getParent()) {
                if (current instanceof TreeCell<?> cell && cell.getTreeView() == this) {
                    if (cell.getTreeItem() instanceof FXTreeItem<?> item) {
                        return item;
                    }
                    return this.itemAtRow(cell.getIndex());
                }
            }
        }
        return this.getSelectedItem();
    }

    /**
     * 按行号获取树节点。
     *
     * @param row 行号
     * @return 树节点，行号无效时返回 null
     */
    private FXTreeItem<?> itemAtRow(int row) {
        if (row < 0) {
            return null;
        }
        try {
            TreeItem<?> item = this.getTreeItem(row);
            return item instanceof FXTreeItem<?> treeItem ? treeItem : null;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 初始化事件监听器
     */
    protected void initEvenListener() {
        // 右键菜单事件：必须在 Control 内置处理器之前接管，避免它先 show 出残留菜单。
        this.addEventFilter(ContextMenuEvent.CONTEXT_MENU_REQUESTED, e -> {
            try {
                ContextMenu current = this.getContextMenu();
                if (current != null) {
                    current.hide();
                    this.setContextMenu(null);
                }
                FXTreeItem<?> item = this.contextMenuTargetItem(e);
                if (item != null) {
                    if (this.getSelectedItem() != item) {
                        this.select(item);
                    }
                    this.showContextMenu(item.getMenuItems(), e.getScreenX(), e.getScreenY());
                } else {
                    this.clearContextMenu();
                }
            } finally {
                e.consume();
            }
        });
        // f2按键处理
        KeyListener.listenReleased(this, KeyCode.F2, event -> {
            FXTreeItem<?> item = this.getSelectedItem();
            if (item != null) {
                item.rename();
            }
        });
        // 删除按键处理
        KeyListener.listenReleased(this, KeyCode.DELETE, event -> {
            FXTreeItem<?> item = this.getSelectedItem();
            if (item != null) {
                item.delete();
            }
        });
        // 鼠标按键处理
        this.setOnMousePrimaryClicked(event -> {
            if (MouseUtil.isPrimaryButton(event)) {
                this.clearContextMenu();
                FXTreeItem<?> item = this.getSelectedItem();
                if (item != null) {
                    if (event.getClickCount() == 1) {
                        item.onPrimarySingleClick();
                    } else if (event.getClickCount() >= 2) {
                        item.onPrimaryDoubleClick();
                    }
                }
            }
        });
    }

    /**
     * 重新选择节点
     */
    public void reselect() {
        TreeItem<?> item = this.getSelectedItem();
        if (item == null) {
            this.select(null);
        } else {
            this.clearSelection();
            this.select(item);
        }
    }

    /**
     * 节点变更事件
     *
     * @param consumer 消费器
     */
    public void selectItemChanged(Consumer<TreeItem<?>> consumer) {
        this.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!this.isIgnoreChanged()) {
                consumer.accept((TreeItem<?>) newValue);
            }
        });
    }

    @Override
    public void scrollTo(int index) {
        FXUtil.runWait(() -> super.scrollTo(index));
    }

    /**
     * 滚动到目标节点
     *
     * @param item 节点
     */
    public void scrollTo(TreeItem<?> item) {
        if (item != null) {
            int index = this.getRow(item);
            if (index >= 0) {
                this.scrollTo(index);
            } else {
                JulLog.warn("row index:{} invalid.", index);
            }
        }
    }

    /**
     * 选中并滚动到节点
     *
     * @param item 节点
     */
    public void selectAndScroll(TreeItem<?> item) {
        if (item == null) {
            this.clearSelection();
        } else {
            this.select(item);
            this.scrollTo(item);
        }
    }

    /**
     * 节点是否选中
     *
     * @param item 节点
     * @return 结果
     */
    public boolean isSelected(TreeItem<?> item) {
        return item != null && this.getSelectedItem() == item;
    }

    @Override
    public void changeTheme(ThemeStyle style) {
        ThemeAdapter.super.changeTheme(style);
        this.refresh();
    }

    @Override
    public void initNode() {
        FlexAdapter.super.initNode();
        this.initTreeView();
        this.initRoot();
    }

    /**
     * 定位节点
     */
    public void positionItem() {
        this.scrollTo(this.getSelectedItem());
    }

    @Override
    public FXTreeItem<?> getSelectedItem() {
        return (FXTreeItem<?>) SelectAdapter.super.getSelectedItem();
    }

    /**
     * 展开节点
     */
    public synchronized void expand() {
        FXTreeItem<?> item = this.getSelectedItem();
        if (item != null) {
            item.expend();
            this.select(item);
        }
    }

    /**
     * 收缩节点
     */
    public synchronized void collapse() {
        FXTreeItem<?> item = this.getSelectedItem();
        if (item != null) {
            item.collapse();
            this.select(item);
        }
    }

    /**
     * 重新载入
     */
    public synchronized void reload() {
        FXTreeItem<?> item = this.getSelectedItem();
        if (item != null) {
            item.reloadChild();
            this.refresh();
        }
    }

    @Override
    public void resize(double width, double height) {
        double[] size = this.computeSize(width, height);
        super.resize(size[0], size[1]);
        this.resizeNode();
    }

    /**
     * 获取全部节点
     *
     * @return 结果
     */
    public List<TreeItem<?>> getAllItem() {
        return TreeViewUtil.getAllItem(this, null);
    }

    @Override
    public void destroy() {
        this.setRoot(null);
        NodeDestroyUtil.destroyNode(this);
        NodeDestroyUtil.destroyObject(this);
    }
}

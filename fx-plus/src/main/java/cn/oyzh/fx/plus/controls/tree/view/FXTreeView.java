package cn.oyzh.fx.plus.controls.tree.view;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.object.Destroyable;
import cn.oyzh.fx.plus.adapter.SelectAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.flex.FlexAdapter;
import cn.oyzh.fx.plus.keyboard.KeyListener;
import cn.oyzh.fx.plus.menu.ContextMenuAdapter;
import cn.oyzh.fx.plus.menu.FXContextMenu;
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
import javafx.scene.control.MenuItem;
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
     * <p>
     * 事件目标可能是单元格内部的图标或文本，因此向上遍历父节点找到所属 TreeCell；
     * 找不到单元格（例如右键空白区或用键盘触发菜单）时回退到当前选中项。
     *
     * @param event 右键事件
     * @return 命中的树节点
     */
    private FXTreeItem<?> contextMenuTargetItem(ContextMenuEvent event) {
        EventTarget target = event.getTarget();
        if (target instanceof Node node) {
            for (Node current = node; current != null; current = current.getParent()) {
                if (current instanceof TreeCell<?> cell && cell.getTreeView() == this) {
                    // 命中本树单元格后只信该单元格，不能回退到可能残留的旧选中项
                    if (cell.getTreeItem() instanceof FXTreeItem<?> item) {
                        return item;
                    }
                    // 单元格正在复用或尚未绑定节点时 getTreeItem() 为 null。此时若直接返回 null，
                    // 这次右键就完全没有菜单，用户必须切换节点触发布局刷新才能恢复。
                    // 按单元格行号兜底取节点。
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
     * @return 树节点，行号无效时返回null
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
        // 右键菜单事件
        // 旧实现：用 setOnContextMenuRequested 注册。Control 在构造时已注册内置菜单处理器，
        // 且它先于 onContextMenuRequested 执行；当上一次菜单正在隐藏、control.contextMenu
        // 尚未清理但菜单项已销毁时，内置处理器会先 show 旧菜单。改为 capture 阶段过滤器
        // 抢占事件，先清旧菜单再按当前节点重建，并消费事件避免内置处理器重复 show。
//        this.setOnContextMenuRequested(e -> {
//            FXTreeItem<?> item = this.getSelectedItem();
//            if (item != null) {
//                this.showContextMenu(item.getMenuItems(), e.getScreenX() , e.getScreenY());
//            } else {
//                this.clearContextMenu();
//            }
//        });
        this.addEventFilter(ContextMenuEvent.CONTEXT_MENU_REQUESTED, e -> {
            try {
                // 右键菜单必须来自鼠标实际命中的节点。部分平台先派发 CONTEXT_MENU_REQUESTED、
                // 后完成单元格选中，此时 getSelectedItem() 仍是上一个节点；若据此取菜单，
                // 视图分组右键会显示模式节点的「关闭模式/刷新数据库」菜单。
                FXTreeItem<?> item = this.contextMenuTargetItem(e);
                // 先隐藏旧菜单并解除树对它的引用。不能用 clearContextMenu()：它会把旧菜单的
                // items 直接清空并逐个销毁，若这些菜单项归树节点所有，该节点的菜单会永久变空。
                ContextMenu previous = this.getContextMenu();
                if (previous != null) {
                    previous.hide();
                }
                this.setContextMenu(null);
                if (item != null) {
                    // 同步选中项，保证后续 F2/Delete 与右键目标一致
                    if (this.getSelectedItem() != item) {
                        this.select(item);
                    }
                    // 未覆写 getMenuItems() 的节点会返回 null（MenuItemAdapter 默认实现），
                    // 此处必须 null 安全：一旦抛 NPE，下面的 e.consume() 不会执行，
                    // 内置处理器接管后该节点右键将永久不再显示菜单。
                    List<? extends MenuItem> items = item.getMenuItems();
                    if (items != null && !items.isEmpty()) {
                        // 每次右键使用独立菜单实例。全局单例菜单会在下一次 show 时清空并重建，
                        // 若复用它，已经显示的菜单文案/动作会被后续事件替换为别的节点内容，
                        // 表现为「新增视图」文字却执行「关闭模式」。菜单项与动作在 show 时固定绑定。
                        FXContextMenu menu = new FXContextMenu();
                        // 菜单项由树节点创建并持有，菜单只借用引用；销毁菜单时不得销毁它们，
                        // 否则左键关闭菜单会把节点菜单项清成空文本/空动作，之后该节点右键失效。
                        menu.setDestroyItemsOnHide(false);
                        menu.getItems().setAll(items);
                        this.setContextMenu(menu);
                        menu.show(this, e.getScreenX(), e.getScreenY());
                    }
                }
            } catch (Throwable ex) {
                // 任何异常都不能让事件继续冒泡到内置 contextMenuHandler（会弹出空菜单）
                ex.printStackTrace();
            } finally {
                // 消费事件，阻止 Control 的内置 contextMenuHandler 重复 show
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
                // 只隐藏菜单并解除引用。不能用 clearContextMenu()：它会销毁菜单项，
                // 而菜单项由树节点创建并持有，销毁后该节点下次右键将弹不出可见菜单
                // （items 全为空文本，窗口极小且吞掉后续点击）。
                ContextMenu menu = this.getContextMenu();
                if (menu != null) {
                    menu.hide();
                }
                this.setContextMenu(null);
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

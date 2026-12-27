package cn.oyzh.fx.plus.gui.tree.view;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.object.Destroyable;
import cn.oyzh.common.util.ArrayUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.plus.controls.tree.view.FXTreeItem;
import cn.oyzh.fx.plus.drag.DragNodeItem;
import cn.oyzh.fx.plus.menu.MenuItemAdapter;
import cn.oyzh.fx.plus.thread.BackgroundService;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.collections.ObservableList;
import javafx.scene.control.TreeItem;

import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 富功能树节点
 *
 * @author oyzh
 * @since 2023-11-10
 */
public abstract class RichTreeItem<V extends RichTreeItemValue> extends FXTreeItem<V> implements MenuItemAdapter, DragNodeItem, Comparable<Object>, Destroyable {

    //    /**
    //     * 空节点
    //     */
    //    public static final RichTreeItem<?> EMPTY = new RichTreeItem<>(null) {
    //        @Override
    //        protected BitSet bitValue() {
    //            return super.bitValue();
    //        }
    //    };

    /**
     * bit值设置，减少内存占用
     */
    protected BitSet bitValue;

    /**
     * bit值设置
     *
     * @return BitSet
     */
    protected BitSet bitValue() {
        if (this.bitValue == null) {
            // 18位
            this.bitValue = BitSet.valueOf(new byte[]{0b000_000_000_001_100_101});
        }
        return this.bitValue;
    }

    /**
     * 设置可见
     *
     * @param visible 可见
     */
    public void setVisible(boolean visible) {
        this.bitValue().set(0, visible);
    }

    /**
     * 是否可见
     *
     * @return 结果
     */
    public boolean isVisible() {
        return this.bitValue == null || this.bitValue().get(0);
    }

    /**
     * 设置排序中
     *
     * @param sorting 排序中
     */
    public void setSorting(boolean sorting) {
        this.bitValue().set(1, sorting);
    }

    /**
     * 是否排序中
     *
     * @return 结果
     */
    public boolean isSorting() {
        return this.bitValue().get(1);
    }

    /**
     * 设置可排序
     *
     * @param sortable 可排序
     */
    public void setSortable(boolean sortable) {
        this.bitValue().set(2, sortable);
    }

    /**
     * 是否可排序
     *
     * @return 结果
     */
    public boolean isSortable() {
        return this.bitValue == null || this.bitValue().get(2);
    }

    /**
     * 设置已加载
     *
     * @param loaded 已加载
     */
    public void setLoaded(boolean loaded) {
        this.bitValue().set(3, loaded);
    }

    /**
     * 是否已加载
     *
     * @return 结果
     */
    public boolean isLoaded() {
        return this.bitValue().get(3);
    }

    /**
     * 设置加载中
     *
     * @param loading 加载中
     */
    public void setLoading(boolean loading) {
        this.bitValue().set(4, loading);
    }

    /**
     * 是否加载中
     *
     * @return 结果
     */
    public boolean isLoading() {
        return this.bitValue().get(4);
    }

    /**
     * 设置可过滤
     *
     * @param filterable 可过滤
     */
    public void setFilterable(boolean filterable) {
        this.bitValue().set(5, filterable);
    }

    /**
     * 是否可过滤
     *
     * @return 结果
     */
    public boolean isFilterable() {
        return this.bitValue == null || this.bitValue().get(5);
    }

    /**
     * 设置asr排序
     *
     * @param sortAsc 是否升序
     */
    public void setSortAsc(boolean sortAsc) {
        this.bitValue().set(6, sortAsc);
    }

    /**
     * 是否asc排序
     *
     * @return 结果
     */
    public boolean isSortAsc() {
        return this.bitValue().get(6);
    }

    /**
     * 是否desc排序
     *
     * @return 结果
     */
    public boolean isSortDesc() {
        return !this.isSortAsc();
    }

    /**
     * 构造富功能树节点
     *
     * @param treeView 所属树视图
     */
    public RichTreeItem(RichTreeView treeView) {
        super(treeView);
    }

    @Override
    public void loadChild() {
        this.setLoaded(true);
    }

    /**
     * 获取所属树视图
     *
     * @return 富功能树视图
     */
    public RichTreeView getTreeView() {
        return (RichTreeView) super.getTreeView();
    }

    //    @Override
    //    protected void updateChildren(ListChangeListener.Change<? extends TreeItem<V>> c) {
    //        super.updateChildren(c);
    //        if (!this.isSorting()) {
    //            this.doFilter();
    //        }
    //    }

    @Override
    public ObservableList getChildren() {
        return super.getChildren().filtered(item -> {
            if (item instanceof RichTreeItem<?> richItem && richItem.isFilterable()) {
                return richItem.itemVisible();
            }
            return true;
        });
    }

    /**
     * 获取显示子节点列表
     *
     * @return 子节点列表
     */
    public ObservableList<TreeItem<?>> unfilteredChildren() {
        ObservableList list = super.getChildren();
        // 如果是可过滤则显示真实子节点列表
        return (ObservableList<TreeItem<?>>) list;
    }

    /**
     * 获取显示子节点数量
     *
     * @return 子节点数量
     */
    public int unfilteredChildrenSize() {
        return super.getChildren().size();
    }

    /**
     * 获取富功能子节点列表
     *
     * @return 子节点列表
     */
    public ObservableList<RichTreeItem<?>> richChildren() {
        List list = super.getChildren();
        return (ObservableList<RichTreeItem<?>>) list;
    }

    @Override
    public void remove() {
        FXUtil.runWait(() -> {
            if (this.parent() instanceof RichTreeItem<?> treeItem) {
                treeItem.unfilteredChildren().remove(this);
            } else {
                super.remove();
            }
        });
    }

    @Override
    public TreeItem<?> firstChild() {
        return CollectionUtil.getFirst(this.unfilteredChildren());
    }

    @Override
    public void clearChild() {
        // 注意：不能在子节点为空时直接返回。分组首次加载结果为空后 loaded 仍为 true，
        // 手动刷新会走 reloadChild -> clearChild -> loadChild；若这里不重置加载状态，
        // 各分组的 loadChild 守卫会直接返回，表现为刷新不到脚本执行后新增的对象。
        ObservableList<TreeItem<V>> rootChildren = super.getChildren();
        if (rootChildren.isEmpty()) {
            this.setLoaded(false);
            return;
        }
        // 清理子节点
        Consumer<TreeItem<?>> clearChildren = (treeItem) -> {
            ObservableList<? extends TreeItem<?>> children;
            if (treeItem instanceof RichTreeItem<?> item) {
                children = item.unfilteredChildren();
            } else {
                children = treeItem.getChildren();
            }
            for (TreeItem<?> child : children) {
                if (child instanceof RichTreeItem<?> item) {
                    item.destroy();
                } else {
                    child.getChildren().clear();
                }
            }
            children.clear();
        };
        FXUtil.runWait(() -> {
            for (TreeItem<?> child : rootChildren) {
                clearChildren.accept(child);
            }
            rootChildren.clear();
            this.refresh();
        });
        this.setLoaded(false);
    }

    @Override
    public boolean containsChild(TreeItem<?> item) {
        if (item != null) {
            return this.unfilteredChildren().contains(item);
        }
        return false;
    }

    @Override
    public void setChild(TreeItem<?> item) {
        if (item != null) {
            FXUtil.runWait(() -> this.unfilteredChildren().setAll(item));
            //            this.service().submitFX(() -> this.unfilteredChildren().setAll(item));
        }
    }

    @Override
    public void setChild(TreeItem<?>... items) {
        if (ArrayUtil.isEmpty(items)) {
            FXUtil.runWait(() -> this.unfilteredChildren().setAll(items));
            //            this.service().submitFX(() -> this.unfilteredChildren().setAll(items));
        }
    }

    @Override
    public void setChild(List<TreeItem<?>> items) {
        if (CollectionUtil.isNotEmpty(items)) {
            FXUtil.runWait(() -> this.unfilteredChildren().setAll(items));
            // this.service().submitFX(() -> this.unfilteredChildren().setAll(items));
        }
    }

    @Override
    public void addChild(TreeItem<?> item) {
        if (item != null) {
            FXUtil.runWait(() -> this.unfilteredChildren().add(item));
            // this.service().submitFX(() -> this.unfilteredChildren().add(item));
        }
    }

    @Override
    public void addChild(List<TreeItem<?>> items) {
        if (CollectionUtil.isNotEmpty(items)) {
            FXUtil.runWait(() -> this.unfilteredChildren().addAll(items));
            //            this.service().submitFX(() -> this.unfilteredChildren().addAll(items));
        }
    }

    @Override
    public void removeChild(TreeItem<?> item) {
        if (item != null) {
            FXUtil.runWait(() -> this.unfilteredChildren().remove(item));
            //            this.service().submitFX(() -> this.unfilteredChildren().remove(item));
        }
    }

    @Override
    public void removeChild(List<TreeItem<?>> items) {
        if (CollectionUtil.isNotEmpty(items)) {
            FXUtil.runWait(() -> this.unfilteredChildren().removeAll(items));
            //            this.service().submitFX(() -> this.unfilteredChildren().removeAll(items));
        }
    }

    @Override
    public boolean isChildEmpty() {
        return this.unfilteredChildren().isEmpty();
    }

    /**
     * 执行排序
     */
    public void doSort() {
        if (this.isSortable()) {
            if (this.isSortAsc()) {
                this.sortAsc();
            } else {
                this.sortDesc();
            }
        }
    }

    /**
     * 对节点排序，正序
     */
    public void sortAsc() {
        if (this.isSortable() && !this.isSorting()) {
            this.setSortAsc(true);
            this.sortChild(true);
        }
    }

    /**
     * 对节点排序，倒序
     */
    public void sortDesc() {
        if (this.isSortable() && !this.isSorting()) {
            this.setSortAsc(false);
            this.sortChild(false);
        }
    }

    /**
     * 子节点排序
     *
     * @param sortAsc sortAsc
     */
    protected void sortChild(boolean sortAsc) {
        FXUtil.runWait(() -> {
            this.setSorting(true);
            try {
                // 执行排序
                ObservableList<RichTreeItem<?>> children = this.richChildren();
                if (!children.isEmpty()) {
                    // asc
                    if (sortAsc) {
                        children.sort(RichTreeItem::compareTo);
                    } else {// desc
                        //                        children.sort((o1, o2) -> {
                        //                            if (!o2.isSortable()) {
                        //                                return -1;
                        //                            }
                        //                            return o2.compareTo(o1);
                        //                        });
                        children.sort(Comparator.reverseOrder());
                    }
                }
            } finally {
                this.setSorting(false);
            }
        });
    }

    /**
     * 执行过滤
     */
    public synchronized void doFilter() {
        RichTreeView treeView = this.getTreeView();
        if (treeView != null) {
            this.doFilter(treeView.getItemFilter());
            this.refresh();
        }
    }

    /**
     * 执行过滤
     *
     * @param itemFilter 节点过滤器
     */
    public void doFilter(RichTreeItemFilter itemFilter) {
        List<RichTreeItem<?>> items = this.richChildren();
        if (items.isEmpty()) {
            return;
        }
        BackgroundService.submitFX(() -> {
            this.getTreeView().setIgnoreChanged(true);
            try {
                this.doFilter(itemFilter, items);
                items.set(0, items.getFirst());
            } finally {
                this.getTreeView().setIgnoreChanged(false);
            }
        });
    }

    /**
     * 执行过滤
     *
     * @param itemFilter 节点过滤器
     * @param items      节点列表
     */
    public void doFilter(RichTreeItemFilter itemFilter, List<RichTreeItem<?>> items) {
        if (itemFilter != null) {
            try {
                if (this.isFilterable()) {
                    items.forEach(child -> {
                        child.setVisible(itemFilter.test(child));
                        child.doFilter(itemFilter);
                    });
                    // items.parallelStream().forEach(child -> {
                    //    child.setVisible(itemFilter.test(child));
                    //    ThreadUtil.start(() -> child.doFilter(itemFilter));
                    //});
                } else {
                    items.forEach(child -> {
                        child.doFilter(itemFilter);
                    });
                    // items.parallelStream().forEach(child -> {
                    //    ThreadUtil.start(() -> child.doFilter(itemFilter));
                    //});
                }
                // this.doSort();
                //                items.add(EMPTY);
                //                items.remove(EMPTY);
                //                this.refresh();
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
    }

    /**
     * 节点是否可见
     *
     * @return 结果
     */
    public boolean itemVisible() {
        return this.itemVisible(this);
    }

    /**
     * 节点是否可见
     *
     * @param item 节点
     * @return 结果
     */
    public boolean itemVisible(RichTreeItem<?> item) {
        if (item.isVisible()) {
            return true;
        }
        if (item.isLeaf() || item.isChildEmpty()) {
            return false;
        }
        return item.richChildren().parallelStream().anyMatch(RichTreeItem::itemVisible);
    }

    @Override
    public int compareTo(Object o) {
        if (this == o) {
            return 0;
        }
        if (o == null) {
            return 1;
        }
        if (o instanceof RichTreeItem<?> item) {
            if (item.getValue() == this.getValue()) {
                return 0;
            }
            if (this.getValue() == null || this.getValue().name() == null) {
                return -1;
            }
            if (item.getValue() == null || item.getValue().name() == null) {
                return 1;
            }
            String name1 = this.getValue().name();
            String name2 = item.getValue().name();
            if (Objects.equals(name1, name2)) {
                return 0;
            }
            return CharSequence.compare(name1, name2);
        }
        return 0;
    }

    @Override
    public void destroy() {
        this.bitValue = null;
        super.destroy();
    }
}

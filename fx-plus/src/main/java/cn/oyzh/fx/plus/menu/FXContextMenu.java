package cn.oyzh.fx.plus.menu;

import cn.oyzh.common.object.Destroyable;
import cn.oyzh.common.object.ObjectWatcherManager;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

import java.lang.ref.WeakReference;
import java.util.Collection;

/**
 * 自定义上下文菜单，支持销毁、节点、布局与主题适配
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXContextMenu extends ContextMenu implements Destroyable, NodeAdapter, LayoutAdapter, ThemeAdapter {

//    private final ListChangeListener<MenuItem> itemsListener = c -> this.calcWidth();

    {
        NodeManager.init(this);
    }

    /**
     * 目标对象的弱引用
     */
    private WeakReference<Object> targetRef;

    /**
     * 销毁时是否销毁菜单项。
     * <p>
     * 菜单项可能由外部对象（如树节点）创建并持有、可被反复复用；此时菜单只是借用引用，
     * 销毁菜单若连带销毁菜单项，会把复用实例清成空文本/空动作，导致该对象后续右键
     * 弹不出可见菜单。这类场景必须置为 false，只解除菜单对菜单项的引用。
     */
    private boolean destroyItemsOnHide = true;

    /**
     * 设置销毁时是否销毁菜单项
     *
     * @param destroyItemsOnHide 是否销毁菜单项
     */
    public void setDestroyItemsOnHide(boolean destroyItemsOnHide) {
        this.destroyItemsOnHide = destroyItemsOnHide;
    }

    /**
     * 构造上下文菜单
     */
    public FXContextMenu() {
        this(null);
    }

    /**
     * 构造上下文菜单
     *
     * @param target 目标对象
     */
    public FXContextMenu(Object target) {
        super();
        if (target != null) {
            this.targetRef = new WeakReference<>(target);
        }
    }

    /**
     * 设置目标对象
     *
     * @param target 目标对象
     */
    public void setTarget(Object target) {
        this.targetRef = new WeakReference<>(target);
    }

//    private double width;

//    /**
//     * 计算菜单宽度
//     */
//    protected void calcWidth() {
//        ObservableList<MenuItem> items = this.getItems();
//        if (CollectionUtil.isNotEmpty(items)) {
//            double width = 0.d;
//            for (MenuItem item : items) {
//                double w = FXMenuItem.getWidth(item);
//                if (w > width) {
//                    width = w;
//                }
//            }
//            // 设置宽度
//            this.setWidth(width);
//            this.width = width;
//        } else {
//            this.width = Double.NaN;
//        }
//    }

    /**
     * 添加菜单项
     *
     * @param item 菜单项
     */
    public void addItem(MenuItem item) {
        if (item != null) {
            this.getItems().add(item);
        }
    }

    /**
     * 设置菜单项
     *
     * @param item 菜单项
     */
    public void setItem(MenuItem item) {
        if (item != null) {
            this.getItems().setAll(item);
        }
    }

    /**
     * 设置菜单项
     *
     * @param items 菜单项数组
     */
    public void setItem(MenuItem... items) {
        if (items != null) {
            //            DestroyUtil.destroy(this.getItems());
            this.getItems().setAll(items);
        }
    }

    /**
     * 设置菜单项
     *
     * @param items 菜单项集合
     */
    public void setItem(Collection<? extends MenuItem> items) {
        if (items != null) {
            //            DestroyUtil.destroy(this.getItems());
            this.getItems().setAll(items);
        }
    }

    @Override
    public void initNode() {
        ObjectWatcherManager.watch(this);
        this.sizeToScene();
//        this.setStyle("-fx-padding: 0 0 0 0;");
//        this.getItems().addListener(this.itemsListener);
        this.showingProperty().addListener((observable, oldValue, newValue) ->
                this.handleShowingChanged(newValue));
//        this.prefWidthProperty().addListener((observable, oldValue, newValue) -> {
//            if (!Double.isNaN(this.width) && newValue.doubleValue() != this.width) {
//                this.getScene().getWindow().setWidth(this.width);
//                this.setPrefWidth(this.width);
//            }
//        });
        NodeAdapter.super.initNode();
    }

    /**
     * 处理显示状态变化。
     * <p>
     * 隐藏通知可能晚于下一次 show 到达：若菜单已被复用并重新显示，立即 destroy
     * 会把新菜单项清空，表现为某次右键始终不出菜单。延迟到下一帧复核，
     * 只有仍处于隐藏状态才真正清理。
     *
     * @param showing 当前是否显示
     */
    private void handleShowingChanged(boolean showing) {
        if (showing) {
            return;
        }
        Platform.runLater(() -> {
            if (!this.isShowing()) {
                this.destroy();
            }
        });
    }

    @Override
    public void destroy() {
        if (this.destroyItemsOnHide) {
            for (MenuItem item : this.getItems()) {
                if (item instanceof Destroyable menuItem) {
                    menuItem.destroy();
                } else {
                    item.setText(null);
                    item.setGraphic(null);
                    item.setOnAction(null);
                }
            }
        }
        // 无论菜单项是否归本菜单所有，都只解除引用，不销毁外部复用的实例
        this.getItems().clear();
        if (this.targetRef != null) {
            synchronized (this) {
                ContextMenuManager.clearContextMenu(this.targetRef.get());
                this.targetRef.clear();
                this.targetRef = null;
            }
        }
    }
}

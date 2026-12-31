package cn.oyzh.fx.plus.adapter;

import cn.oyzh.fx.plus.node.NodeUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.window.StageAdapter;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumnBase;
import javafx.scene.layout.Background;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * 状态适配器
 *
 * @author oyzh
 * @since 2023-10-09
 */
public interface StateAdapter extends PropAdapter {

    /**
     * 隐藏
     */
    default void disappear() {
        synchronized (this) {
            NodeUtil.disappear(this);
        }
    }

    /**
     * 显示
     */
    default void display() {
        synchronized (this) {
            NodeUtil.display(this);
        }
    }

    /**
     * 禁用
     */
    default void disable() {
        this.disable(true);
    }

    /**
     * 启用
     */
    default void enable() {
        this.disable(false);
    }

    /**
     * 设置禁用状态
     *
     * @param disabled 是否禁用
     */
    default void disable(boolean disabled) {
        FXUtil.runWait(() -> {
            if (disabled) {
                NodeUtil.disable(this);
            } else {
                NodeUtil.enable(this);
            }
        });
    }

    /**
     * 设置可见状态
     *
     * @param visible 是否可见
     */
    default void visible(boolean visible) {
        FXUtil.runWait(() -> {
            if (this instanceof Node node) {
                if (!node.visibleProperty().isBound()) {
                    node.setVisible(visible);
                }
            } else if (this instanceof TableColumnBase<?, ?> column) {
                if (!column.visibleProperty().isBound()) {
                    column.setVisible(visible);
                }
            } else if (this instanceof MenuItem item) {
                if (!item.visibleProperty().isBound()) {
                    item.setVisible(visible);
                }
            } else if (this instanceof Tab tab) {
                Node content = tab.getContent();
                if (content != null && !content.visibleProperty().isBound()) {
                    content.setVisible(visible);
                }
            }
        });
    }

    /**
     * 设置托管状态
     *
     * @param managed 是否托管
     */
    default void managed(boolean managed) {
        FXUtil.runWait(() -> {
            if (this instanceof Node node && !node.managedProperty().isBound()) {
                node.setManaged(managed);
            }
        });
    }

    /**
     * 设置是否能获得焦点
     *
     * @param focusTraversable 是否能获得焦点
     */
    default void focusTraversable(boolean focusTraversable) {
        FXUtil.runWait(() -> {
            if (this instanceof Node node) {
                node.setFocusTraversable(focusTraversable);
            }
        });
    }

    /**
     * 设置是否忽略鼠标事件
     *
     * @param mouseTransparent 是否忽略鼠标事件
     */
    default void mouseTransparent(boolean mouseTransparent) {
        FXUtil.runWait(() -> {
            if (this instanceof Node node) {
                node.setMouseTransparent(mouseTransparent);
            }
        });
    }

    /**
     * 设置背景
     *
     * @param background 背景
     */
    default void background(Background background) {
        FXUtil.runWait(() -> {
            if (this instanceof Region region) {
                region.setBackground(background);
            }
        });
    }

    /**
     * 设置鼠标指针
     *
     * @param cursor 鼠标指针
     */
    default void cursor(Cursor cursor) {
        FXUtil.runWait(() -> {
            if (this instanceof Node node) {
                node.setCursor(cursor);
            }
        });
    }

    /**
     * 设置managed属性绑定visible属性
     *
     * @param managedBindVisible 是否managed属性绑定visible属性
     */
    default void setManagedBindVisible(boolean managedBindVisible) {
        if (managedBindVisible) {
            this.managedBindVisible();
        }
        this.setProp("_managed_bind_visible", managedBindVisible);
    }

    /**
     * 是否managed属性绑定visible属性
     *
     * @return 结果
     */
    default boolean isManagedBindVisible() {
        return this.getProp("_managed_bind_visible");
    }

    /**
     * managed属性绑定visible属性
     */
    default void managedBindVisible() {
        if (this instanceof Node node) {
            this.managedBindVisible(node);
        } else if (this instanceof Stage stage) {
            Scene scene = stage.getScene();
            if (scene != null && scene.getRoot() != null && !scene.getRoot().disableProperty().isBound()) {
                this.managedBindVisible(scene.getRoot());
            }
        } else if (this instanceof StageAdapter stage) {
            if (stage.root() != null && !stage.root().disableProperty().isBound()) {
                this.managedBindVisible(stage.root());
            }
        }
    }

    /**
     * managed属性绑定visible属性
     *
     * @param other 其他节点
     */
    default void managedBindVisible(Node other) {
        if (this instanceof Node node) {
            if (!node.managedProperty().isBound()) {
                node.managedProperty().bind(other.visibleProperty());
            }
        } else if (this instanceof Tab tab) {
            if (tab.getContent() != null && !tab.getContent().visibleProperty().isBound()) {
                tab.getContent().managedProperty().bind(other.visibleProperty());
            }
        }
    }
}

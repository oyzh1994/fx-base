package cn.oyzh.fx.plus.menu;

import cn.oyzh.common.object.ObjectWatcherManager;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;

import java.util.List;

/**
 * 上下文菜单管理器，负责全局上下文菜单的创建、获取、显示与清理
 *
 * @author oyzh
 * @since 2025-06-25
 */
public class ContextMenuManager {

    /**
     * 当前操作面板，全局一个
     */
    private static FXContextMenu contextMenu;

    /**
     * 创建上下文菜单，全局唯一
     *
     * @param object 目标对象
     * @param items  列表项
     * @return 菜单
     */
    public static FXContextMenu createContextMenu(Object object, List<? extends MenuItem> items) {
        // 每次显示都用新菜单实例，避免复用同一个 popup 时出现「看不见但仍能点到」的残留菜单。
        FXContextMenu previous = contextMenu;
        if (previous != null) {
            previous.hide();
            previous.destroy();
        }
        contextMenu = new FXContextMenu(object);
        contextMenu.setItem(items);
        return contextMenu;
    }

    /**
     * 创建新上下文菜单
     *
     * @param items 列表项
     * @return 菜单
     */
    public static ContextMenu createNewContextMenu(List<? extends MenuItem> items) {
        ContextMenu contextMenu = new ContextMenu();
        contextMenu.getItems().setAll(items);
        ObjectWatcherManager.watch(contextMenu);
        return contextMenu;
    }

    /**
     * 获取操作面板
     *
     * @param object 对象
     * @return ContextMenu
     */
    public static ContextMenu getContextMenu(Object object) {
        if (object instanceof Control control) {
            return control.getContextMenu();
        }
        if (object instanceof Tab tab) {
            return tab.getContextMenu();
        }
        return null;
    }

    /**
     * 设置操作面板
     *
     * @param object      对象
     * @param contextMenu 操作面板
     */
    public static void setContextMenu(Object object, ContextMenu contextMenu) {
        if (object instanceof Control control) {
            control.setContextMenu(contextMenu);
        } else if (object instanceof Tab tab) {
            tab.setContextMenu(contextMenu);
        }
    }

    /**
     * 清除操作面板
     *
     * @param object 对象
     */
    public static void clearContextMenu(Object object) {
        clearContextMenu(object, null, false);
    }

    /**
     * 清除操作面板
     *
     * @param object   对象
     * @param hideMenu 隐藏菜单
     */
    public static void clearContextMenu(Object object, boolean hideMenu) {
        clearContextMenu(object, null, hideMenu);
    }

    /**
     * 仅当目标当前持有指定菜单时清除，避免旧菜单的隐藏回调误清新菜单。
     *
     * @param object   对象
     * @param expected 期望的菜单实例
     */
    public static void clearContextMenu(Object object, ContextMenu expected) {
        clearContextMenu(object, expected, false);
    }

    /**
     * 清除操作面板
     *
     * @param object   对象
     * @param expected 期望的菜单实例，null 表示不校验
     * @param hideMenu 隐藏菜单
     */
    private static void clearContextMenu(Object object, ContextMenu expected, boolean hideMenu) {
        ContextMenu menu = null;
        if (object instanceof Control control) {
            menu = control.getContextMenu();
            if (menu != expected && expected != null) {
                return;
            }
            control.setContextMenu(null);
            control.contextMenuProperty().unbind();
        } else if (object instanceof Tab tab) {
            menu = tab.getContextMenu();
            if (menu != expected && expected != null) {
                return;
            }
            tab.setContextMenu(null);
            tab.contextMenuProperty().unbind();
        } else if (object instanceof ContextMenu menu1) {
            menu = menu1;
            if (menu != expected && expected != null) {
                return;
            }
        }
        if (menu != null) {
            // 先关闭菜单，断开与 Scene 的关联
            if (hideMenu) {
                menu.hide();
            }
            boolean destroyItems = !(menu instanceof FXContextMenu fxMenu)
                    || fxMenu.isDestroyItemsOnHide();
            if (destroyItems) {
                // 清理菜单项
                for (MenuItem item : menu.getItems()) {
                    if (item instanceof FXMenuItem menuItem) {
                        menuItem.destroy();
                    } else {
                        item.setText(null);
                        item.setGraphic(null);
                        item.setOnAction(null);
                        item.setAccelerator(null);
                        item.setId(null);
                        item.setStyle(null);
                    }
                }
                // 复用菜单项不从列表摘除，避免旧菜单的延迟清理影响仍在显示的菜单
                menu.getItems().clear();
            }
        }
    }

    /**
     * 显示操作面板
     *
     * @param contextMenu 上下文
     * @param node        节点
     * @param event       事件
     */
    public static void showContextMenu(ContextMenu contextMenu, Node node, MouseEvent event) {
        contextMenu.show(node, event.getScreenX(), event.getScreenY());
    }

    /**
     * 显示操作面板
     *
     * @param contextMenu 上下文
     * @param node        节点
     * @param event       事件
     */
    public static void showContextMenu(ContextMenu contextMenu, Node node, ContextMenuEvent event) {
        contextMenu.show(node, event.getScreenX(), event.getScreenY());
    }

    /**
     * 将鼠标事件转换为上下文菜单请求事件
     *
     * @param e 鼠标事件
     * @return 上下文菜单请求事件
     */
    public static ContextMenuEvent contextMenuRequestedEvent(MouseEvent e) {
        return new ContextMenuEvent(
                ContextMenuEvent.CONTEXT_MENU_REQUESTED,
                e.getX(),
                e.getY(),
                e.getScreenX(),
                e.getScreenY(),
                false,
                new PickResult(e.getTarget(), e.getSceneX(), e.getSceneY())
        );
    }

}

package cn.oyzh.fx.db.listener;

import javafx.beans.property.Property;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextInputControl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 数据库对象状态监听器管理器，负责监听器的注册、移除、查找及节点绑定
 *
 * <p>同一键值允许注册多个监听器：同一张表的记录页和设计页可能同时打开，
 * 记录页靠键值接收单元格变更通知，设计页只把监听器直接绑到控件上。
 * 早期实现按键值只保留一个监听器，后注册的会把先注册的顶掉，
 * 先打开的页面就再也收不到通知（表现为改完数据保存按钮还是灰的）。</p>
 *
 * @author oyzh
 * @since 2026-09-01
 */
public class DBStatusListenerManager {

    /**
     * 监听器缓存，一个键值对应多个监听器
     */
    private static final Map<String, List<DBStatusListener>> LISTENERS = new HashMap<>();

    /**
     * 聚合监听器缓存，仅在同一个键值注册了多个监听器时使用
     */
    private static final Map<String, DBStatusListener> DISPATCHERS = new HashMap<>();

    /**
     * 注册监听器
     *
     * @param listener 监听器
     */
    public static void addListener(DBStatusListener listener) {
        if (listener != null) {
            LISTENERS.computeIfAbsent(listener.getKey(), key -> new CopyOnWriteArrayList<>()).add(listener);
            // 监听器数量变化后聚合器需要重建
            DISPATCHERS.remove(listener.getKey());
        }
    }

    /**
     * 移除监听器
     *
     * @param listener 监听器
     */
    public static void removeListener(DBStatusListener listener) {
        if (listener != null) {
            List<DBStatusListener> listeners = LISTENERS.get(listener.getKey());
            if (listeners != null) {
                listeners.remove(listener);
                if (listeners.isEmpty()) {
                    LISTENERS.remove(listener.getKey());
                }
            }
            DISPATCHERS.remove(listener.getKey());
        }
    }

    /**
     * 根据键值获取监听器
     *
     * <p>同一个键值注册了多个监听器时返回聚合监听器，
     * 调用方（记录属性）不需要关心有几个页面在监听。</p>
     *
     * @param key 监听器键值
     * @return 监听器
     */
    public static DBStatusListener getListener(String key) {
        List<DBStatusListener> listeners = LISTENERS.get(key);
        if (listeners == null || listeners.isEmpty()) {
            return null;
        }
        if (listeners.size() == 1) {
            return listeners.getFirst();
        }
        return DISPATCHERS.computeIfAbsent(key, k -> new Dispatcher(k, LISTENERS.get(k)));
    }

    /**
     * 绑定监听器
     *
     * @param node     节点
     * @param listener 监听器
     */
    public static void bindListener(Object node, DBStatusListener listener) {
        // if (node instanceof GenericStyledArea<?, ?, ?> node1) {
        //     node1.textProperty().addListener((observable, oldValue, newValue) -> {
        //         if (listener != null) {
        //             listener.changed(observable, oldValue, newValue);
        //         }
        //     });
        // }
        if (listener == null) {
            return;
        }
        if (node instanceof TextInputControl node1) {
            node1.textProperty().addListener(listener);
        } else if (node instanceof ComboBox<?> node1) {
            node1.getSelectionModel().selectedItemProperty().addListener(listener);
        } else if (node instanceof CheckBox checkBox) {
            checkBox.selectedProperty().addListener(listener);
        } else if (node instanceof Property<?> property) {
            property.addListener(listener);
        }
    }

    /**
     * 解绑监听器
     *
     * @param node     节点
     * @param listener 监听器
     */
    public static void unbindListener(Object node, DBStatusListener listener) {
        if (listener == null) {
            return;
        }
        if (node instanceof TextInputControl node1) {
            node1.textProperty().removeListener(listener);
        } else if (node instanceof ComboBox<?> node1) {
            node1.getSelectionModel().selectedItemProperty().removeListener(listener);
        } else if (node instanceof CheckBox checkBox) {
            checkBox.selectedProperty().removeListener(listener);
        } else if (node instanceof Property<?> property) {
            property.removeListener(listener);
        }
    }

    /**
     * 聚合监听器：把一次状态变更转发给同一键值下的所有监听器
     */
    private static final class Dispatcher extends DBStatusListener {

        /**
         * 被聚合的监听器
         */
        private final List<DBStatusListener> listeners;

        /**
         * 构造聚合监听器
         *
         * @param key       监听器键值
         * @param listeners 被聚合的监听器
         */
        private Dispatcher(String key, List<DBStatusListener> listeners) {
            // 聚合器自身不注册，避免递归通知
            super(key, false);
            this.listeners = listeners;
        }

        @Override
        public void changed(ObservableValue<?> observable, Object oldValue, Object newValue) {
            for (DBStatusListener listener : this.listeners) {
                listener.changed(observable, oldValue, newValue);
            }
        }
    }
}

package cn.oyzh.fx.plus.node;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.object.Destroyable;
import cn.oyzh.common.thread.ThreadUtil;
import cn.oyzh.common.util.ReflectUtil;
import cn.oyzh.fx.plus.RemoveNodeable;
import cn.oyzh.fx.plus.menu.ContextMenuManager;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Control;
import javafx.scene.control.Tab;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * 节点销毁工具类
 *
 * @author oyzh
 * @since 2025-06-12
 */
public class NodeDestroyUtil {
    /**
     * 私有构造，禁止实例化
     */
    private NodeDestroyUtil() {
    }

    //    /**
    //     * 销毁属性
    //     *
    //     * @param property 属性
    //     */
    //    public static void destroyProperty(Property<?> property) {
    //        // 解除单向绑定
    //        if (property != null) {
    //            property.unbind();
    //        }
    //    }

    /**
     * 销毁节点
     *
     * @param node 节点
     */
    public static void destroyNode(Object node) {
        ContextMenuManager.clearContextMenu(node);
        if (NodeUtil.isMediaImport && node instanceof javafx.scene.media.MediaView mediaView) {
            if (mediaView.getMediaPlayer() != null) {
                mediaView.mediaPlayerProperty().unbind();
                mediaView.getMediaPlayer().stop();
                mediaView.getMediaPlayer().dispose();
                mediaView.setMediaPlayer(null);
            }
        }
        if (node instanceof ImageView imageView) {
            if (imageView.getImage() != null) {
                imageView.imageProperty().unbind();
                imageView.getImage().cancel();
                imageView.setImage(null);
            }
        }
        if (node instanceof Image image) {
            image.cancel();
        }
        if (node instanceof Control control) {
            if (control.getSkin() != null) {
                control.skinProperty().unbind();
                FXUtil.runWait(() -> control.getSkin().dispose());
            }
            if (control.getTooltip() != null) {
                control.tooltipProperty().unbind();
                control.setTooltip(null);
            }
        }
        if (node instanceof Tab control) {
            if (control.getTooltip() != null) {
                control.tooltipProperty().unbind();
                control.setTooltip(null);
            }
        }
    }

    /**
     * 销毁对象
     *
     * @param object 对象
     */
    public static void destroyObject(Object object) {
        if (object == null) {
            return;
        }
        // 异步执行
        ThreadUtil.startVirtual(() -> {
            List<Object> handles = new ArrayList<>();
            doDestroyObject(object, handles);
            handles.clear();
        });
    }

    //    /**
    //     * 销毁对象
    //     *
    //     * @param object 对象
    //     */
    //    private static void doDestroyObject(Object object) {
    //        if (object != null) {
    //            List<Object> handles = new ArrayList<>();
    //            doDestroyObject(object, handles);
    //            handles.clear();
    //        }
    //    }

    /**
     * 销毁对象
     *
     * @param object  对象
     * @param handles 已处理对象列表
     */
    private static void doDestroyObject(Object object, List<Object> handles) {
        if (object == null) {
            return;
        }
        // 已处理跳过
        if (handles.contains(object)) {
            return;
        }
        // 添加到列表
        handles.add(object);
        //        if (object instanceof Parent parent) {
        //            for (Node node : new ArrayList<>(parent.getChildrenUnmodifiable())) {
        //                doDestroyObject(node, handles);
        //            }
        //        }
        Class<?> cType = object.getClass();
        // 获取所有字段
        Field[] fields = ReflectUtil.getFields(cType, true, true);
        for (Field field : fields) {
            try {
                // 修饰符
                int modifiers = field.getModifiers();
                boolean isFinal = Modifier.isFinal(modifiers);
                if (Modifier.isStatic(modifiers)) {
                    continue;
                }
                // 获取属性类型
                //                Class<?> clazz = field.getType();
                if (!field.trySetAccessible()) {
                    continue;
                }
                // 是否可以设置为null
                boolean setNullable = false;
                // 获取对象
                Object object1 = field.get(object);
                // 对象为null
                if (object1 == null) {
                    continue;
                }
                // fxml注入对象
                if (field.getAnnotation(FXML.class) != null) {
                    //                    // 递归销毁
                    //                    doDestroyObject(object1, handles);
                    // 从父节点移除
                    try {
                        if (object1 instanceof RemoveNodeable) {
                            NodeUtil.removeNode(object1);
                        }
                    } catch (Exception ex) {
                        JulLog.error("Exception caught", ex);
                    }
                    // 执行销毁
                    try {
                        if (object1 instanceof Destroyable destroyable) {
                            destroyable.destroy();
                        }
                    } catch (Exception ex) {
                        JulLog.error("Exception caught", ex);
                    }
                    // 清理上下文菜单
                    try {
                        ContextMenuManager.clearContextMenu(object);
                    } catch (Exception ex) {
                        JulLog.error("Exception caught", ex);
                    }
                    setNullable = true;
                }
                //                // 属性类型
                //                if (Property.class.isAssignableFrom(clazz)) {
                ////                    Property<?> object2 = (Property<?>) object1;
                ////                    destroy(object2);
                //                    if (field.getName().equals("parent")) {
                //                        setNullable = true;
                //                    }
                //                }
                //// 节点类型
                //if (Node.class.isAssignableFrom(clazz)) {
                //    Node object2 = (Node) object1;
                //    destroy(object2);
                //}
                if (setNullable && !isFinal) {
                    ReflectUtil.setFieldValue(field, null, object);
                }
            } catch (Throwable ex) {
                JulLog.error("Exception caught", ex);
            }
        }
    }
}

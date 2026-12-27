package cn.oyzh.fx.plus.window;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.thread.DownLatch;
import cn.oyzh.common.thread.ThreadUtil;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.util.PropertiesUtil;
import javafx.application.Platform;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 舞台工具类
 *
 * @author oyzh
 * @since 2023-10-10
 */
public class StageManager {

    /**
     * 引用属性
     */
    public static final String REF_ATTR = "stage:ref";

    /**
     * 主舞台
     */
    private volatile static Stage primaryStage;

    /**
     * 获取主舞台
     *
     * @return 主舞台
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * 设置主舞台
     *
     * @param primaryStage 主舞台
     */
    public static void setPrimaryStage(Stage primaryStage) {
        StageManager.primaryStage = primaryStage;
    }

    /**
     * 程序已退出标志位
     */
    private final static AtomicBoolean EXITED = new AtomicBoolean();

    /**
     * 退出系统
     */
    public static void exit() {
        if (EXITED.get()) {
            return;
        }
        EXITED.set(true);
        for (StageAdapter adapter : allStages()) {
            if (adapter.controller() instanceof StageListener listener) {
                try {
                    if (JulLog.isInfoEnabled()) {
                        JulLog.info("exit listener:{}", listener.getClass());
                    }
                    listener.onSystemExit();
                    if (JulLog.isInfoEnabled()) {
                        JulLog.info("exit listener:{} success.", listener.getClass());
                    }
                } catch (Exception ex) {
                    JulLog.error("Exception caught", ex);
                }
            }
        }
        if (JulLog.isInfoEnabled()) {
            JulLog.info("javafx exit...");
        }
        // 设置超时
        DownLatch latch = DownLatch.of();
        ThreadUtil.startVirtual(() -> {
            try {
                Platform.exit();
            } finally {
                latch.countDown();
            }
        });
        latch.await(3000);
        if (JulLog.isInfoEnabled()) {
            JulLog.info("system exit...");
        }
        System.exit(0);
    }

    /**
     * 获取所有舞台适配器
     */
    public static List<StageAdapter> allStages() {
        List<StageAdapter> list = new ArrayList<>();
        for (Window window : Window.getWindows()) {
            if (PropertiesUtil.has(window, REF_ATTR)) {
                list.add((StageAdapter) PropertiesUtil.get(window, REF_ATTR));
            }
        }
        return list;
    }

    /**
     * 获取所有窗口
     */
    public static List<Window> allWindows() {
        return new ArrayList<>(Window.getWindows());
    }

    /**
     * 获取舞台
     *
     * @param controllerClass controller类
     * @return 舞台适配器
     */
    public static StageAdapter getStage(Class<?> controllerClass) {
        for (Window window : Window.getWindows()) {
            if (PropertiesUtil.has(window, REF_ATTR)) {
                StageAdapter adapter = (StageAdapter) PropertiesUtil.get(window, REF_ATTR);
                if (adapter.controllerClass() == controllerClass) {
                    return adapter;
                }
            }
        }
        return null;
    }

    /**
     * 获取舞台
     *
     * @param controllerClass controller类
     * @param propKey         属性key
     * @param prop            属性
     * @return 舞台适配器
     */
    public static StageAdapter getStage(Class<?> controllerClass, String propKey, Object prop) {
        for (StageAdapter adapter : listStage(controllerClass)) {
            if (adapter.controllerClass() == controllerClass && adapter.getProp(propKey) == prop) {
                return adapter;
            }
        }
        return null;
    }

    /**
     * 舞台前置
     *
     * @param controllerClass controller类
     * @return 结果
     */
    public static boolean frontStage(Class<?> controllerClass) {
        StageAdapter adapter = getStage(controllerClass);
        if (adapter != null) {
            adapter.front();
            return true;
        }
        return false;
    }

    /**
     * 舞台前置
     *
     * @param controllerClass controller类
     * @param propKey         属性key
     * @param prop            属性
     * @return 结果
     */
    public static boolean frontStage(Class<?> controllerClass, String propKey, Object prop) {
        StageAdapter adapter = getStage(controllerClass, propKey, prop);
        if (adapter != null) {
            adapter.front();
            return true;
        }
        return false;
    }

    /**
     * 是否为舞台适配器
     *
     * @param window 窗口
     * @return 结果
     */
    public static boolean isAdapter(Window window) {
        if (window == null) {
            return false;
        }
        if (PropertiesUtil.has(window, REF_ATTR)) {
            return PropertiesUtil.get(window, REF_ATTR) != null;
        }
        return false;
    }

    /**
     * 获取stage适配器
     *
     * @param window 窗口
     * @return stage适配器
     */
    public static StageAdapter getAdapter(Window window) {
        if (window == null) {
            return null;
        }
        if (PropertiesUtil.has(window, REF_ATTR)) {
            return (StageAdapter) PropertiesUtil.get(window, REF_ATTR);
        }
        return null;
    }

    /**
     * 获取舞台
     *
     * @param controllerClass controller类
     * @return 舞台列表
     */
    public static List<StageAdapter> listStage(Class<?> controllerClass) {
        List<StageAdapter> list = new ArrayList<>();
        for (Window window : Window.getWindows()) {
            if (PropertiesUtil.has(window, REF_ATTR)) {
                StageAdapter adapter = (StageAdapter) PropertiesUtil.get(window, REF_ATTR);
                if (adapter.controllerClass() == controllerClass) {
                    list.add(adapter);
                }
            }
        }
        return list;
    }

    /**
     * 显示舞台
     *
     * @param clazz 舞台类
     */
    public static void showStage(Class<?> clazz) {
        showStage(clazz, (Window) null);
    }

    /**
     * 显示舞台
     *
     * @param clazz   舞台类
     * @param adapter 舞台包装
     */
    public static void showStage(Class<?> clazz, StageAdapter adapter) {
        showStage(clazz, adapter == null ? null : adapter.stage());
    }

    /**
     * 显示舞台
     *
     * @param clazz 舞台类
     * @param owner 父窗口
     */
    public static void showStage(Class<?> clazz, Window owner) {
        StageAdapter adapter = parseStage(clazz, owner);
        adapter.display();
    }

    //    /**
    //     * 创建舞台
    //     *
    //     * @return StageExt
    //     */
    //    public static StageExt newStage() {
    //        return new StageExt(null);
    //    }

    /**
     * 创建舞台
     *
     * @param owner 父窗口
     * @return StageExt
     */
    public static StageExt newStage(Window owner) {
        return new StageExt(owner);
    }

    /**
     * 解析舞台
     *
     * @param clazz 舞台类
     * @return StageAdapter
     */
    public static StageAdapter parseStage(Class<?> clazz) {
        //        Window frontWindow = getFrontWindow();
        //        if (Primary_Stage != null && Primary_Stage.isShowing()) {
        //            return parseStage(clazz, Primary_Stage);
        //        }
        return parseStage(clazz, null);
    }

    /**
     * 解析舞台
     *
     * @param clazz 舞台类
     * @param owner 父窗口
     * @return StageAdapter
     */
    public static StageAdapter parseStage(Class<?> clazz, Window owner) {
        //        if (owner == null) {
        //            owner = getFrontWindow();
        //        }
        StageAttribute attribute = clazz.getAnnotation(StageAttribute.class);
        if (attribute == null) {
            throw new RuntimeException("can not find annotation[" + StageAttribute.class.getSimpleName() + "] from class: " + clazz.getName());
        }
        // 获取舞台
        StageAdapter stage = null;
        // 如果不是多实例，则获取当前实例
        if (!attribute.multipliable()) {
            stage = getStage(clazz);
        } else {// 多实例不应该有父窗口
            owner = null;
        }
        // 创建舞台
        if (stage == null) {
            Window stageOwner = owner;
            AtomicReference<StageAdapter> ref = new AtomicReference<>();
            FXUtil.runWait(() -> {
                Window finalOwner = stageOwner == null ? null : resolveDialogOwner(stageOwner);
                // 主舞台
                if (attribute.usePrimary()) {
                    StageAdapter stage1 = new PrimaryStage(primaryStage, attribute, finalOwner);
                    ref.set(stage1);
                } else {// 一般舞台
                    StageAdapter stage1 = new StageExt(attribute, finalOwner);
                    ref.set(stage1);
                }
            });
            stage = ref.get();
        }
        return stage;
    }

    /**
     * 窗口隐藏在任务栏
     *
     * @param stage 窗口
     */
    public static void hideTaskbar(Stage stage) {
        if (OSUtil.isLinux()) {
            return;
        }
        if (stage != null) {
            // 任务栏stage
            final Stage transparentStage = getTaskbarStage();
            // 设置拥有者
            stage.initOwner(transparentStage);
            // stage展示出来，此步骤不可少，缺少此步骤stage还是会存在任务栏
            transparentStage.show();
        }
    }

    /**
     * 获取任务栏舞台
     *
     * @return 任务栏舞台
     */
    public static Stage getTaskbarStage() {
        // 新建一个stage
        final Stage transparentStage = new Stage();
        // stage采用UTILITY风格
        transparentStage.initStyle(StageStyle.UTILITY);
        transparentStage.setWidth(0);
        transparentStage.setMinWidth(0);
        transparentStage.setMaxWidth(0);
        transparentStage.setHeight(0);
        transparentStage.setMinHeight(0);
        transparentStage.setMaxHeight(0);
        transparentStage.setResizable(false);
        transparentStage.toBack();
        // 将stage的透明度设置为0
        transparentStage.setOpacity(0);
        transparentStage.setIconified(true);
        transparentStage.setX(-1000);
        transparentStage.setY(-1000);
        return transparentStage;
    }

    /**
     * mask显示中标志位
     */
    public static final String MASK_SHOWING_KEY = "mask:showing";

    /**
     * 显示遮罩面板
     *
     * @param callback 遮罩关闭处理完成后的回调
     */
    @Deprecated
    public static void showMask(Runnable callback) {
        Window window = getFrontWindow();
        if (window == null || !window.isShowing()) {
            window = getPrimaryStage();
        }
        showMask(window, callback);
    }

    /**
     * 显示遮罩面板
     *
     * @param adapter  需要遮罩的窗口
     * @param callback 遮罩关闭处理完成后的回调
     */
    public static void showMask(StageAdapter adapter, Runnable callback) {
        if (adapter != null) {
            showMask(adapter.stage(), callback);
        } else {
            showMask((Window) null, callback);
        }
    }

    /**
     * 显示遮罩面板。显示期间按 ESC 会取消任务、关闭遮罩，并清理遮罩状态。
     *
     * @param window   需要遮罩的窗口
     * @param callback 遮罩关闭处理完成后的回调
     */
    public static void showMask(Window window, Runnable callback) {
        showMask(window, callback, null);
    }

    /**
     * 显示遮罩面板。显示期间按 ESC 会执行 cancelAction、关闭遮罩，并清理遮罩状态。
     *
     * @param window       需要遮罩的窗口
     * @param callback     遮罩关闭处理完成后的回调
     * @param cancelAction ESC 取消时用于中断实际操作的清理动作
     */
    public static void showMask(Window window, Runnable callback, Runnable cancelAction) {
        if (window == null) {
            window = getFrontWindow();
        }
        // 判断是否处于mask状态
        if (!PropertiesUtil.has(window, MASK_SHOWING_KEY)) {
            // 设置状态位
            PropertiesUtil.set(window, MASK_SHOWING_KEY, true);
            // 窗口
            Window finalWindow = window;
            // 回调函数
            Runnable maskCallback = () -> {
                try {
                    if (callback != null) {
                        callback.run();
                    }
                } catch (Exception ex) {
                    JulLog.error("Exception caught", ex);
                    JulLog.warn("showMask callback error:{}", ex);
                } finally {
                    // 移除标志位
                    PropertiesUtil.remove(finalWindow, MASK_SHOWING_KEY);
                }
            };
            // 遮罩关闭时移除状态，避免后续 showMask 直接执行回调
            Runnable closeCallback = () -> PropertiesUtil.remove(finalWindow, MASK_SHOWING_KEY);
            // 显示遮罩
            EmbeddedMask.showMask(window, maskCallback, cancelAction, closeCallback, () -> {
                boolean showMask;
                if (finalWindow instanceof Stage stage && stage.isFullScreen()) {
                    showMask = OSUtil.isMacOS();
                } else {
                    showMask = true;
                }
                if (showMask) {
                    StageMask.showMask(finalWindow, callback, cancelAction, closeCallback);
                } else {
                    // 无独立遮罩时也要保持回调在后台线程，避免 SQL 等耗时操作卡住 FX 线程；
                    // 同时清理状态位，防止后续 showMask 一直走直接执行分支。
                    ThreadUtil.start(() -> {
                        try {
                            if (callback != null) {
                                callback.run();
                            }
                        } finally {
                            PropertiesUtil.remove(finalWindow, MASK_SHOWING_KEY);
                        }
                    });
                }
            });
        } else {// 已有遮罩时同样后台执行，禁止把耗时回调放到 FX 线程
            if (callback != null) {
                ThreadUtil.start(callback);
            }
        }
    }

    /**
     * 获取前台窗口
     *
     * @return 前台窗口
     */
    public static Window getFrontWindow() {
        for (Window window : Window.getWindows()) {
            if (window instanceof PopupWindow || window instanceof StageMask) {
                continue;
            }
            if (window.isShowing() && window.isFocused()) {
                return window;
            }
        }
        if (primaryStage != null && primaryStage.isShowing()) {
            return primaryStage;
        }
        return null;
    }

    /**
     * 获取模态弹窗使用的父窗口。存在遮罩时使用遮罩作为父窗口，确保弹窗位于遮罩之上。
     *
     * @return 弹窗父窗口
     */
    public static Window resolveDialogOwner() {
        Window owner = getFrontWindow();
        return resolveDialogOwner(owner == null ? getPrimaryStage() : owner);
    }

    /**
     * 获取模态弹窗使用的父窗口。存在遮罩时使用遮罩作为父窗口，确保弹窗位于遮罩之上。
     *
     * @param owner 原始父窗口
     * @return 弹窗父窗口
     */
    public static Window resolveDialogOwner(Window owner) {
        //if (owner == null) {
        //    return null;
        //}
        //for (Window window : Window.getWindows()) {
        //    if (!window.isShowing()) {
        //        continue;
        //    }
        //    Window target = null;
        //    if (window instanceof StageMask mask) {
        //        target = mask.targetWindow();
        //    }
        //    if (target != null && matchesOwner(target, owner)) {
        //        return window;
        //    }
        //}
        return owner;
    }

    /**
     * 判断窗口是否属于目标窗口链
     *
     * @param target 目标窗口
     * @param window 窗口
     * @return 结果
     */
    private static boolean matchesOwner(Window target, Window window) {
        Window current = window;
        while (current != null) {
            if (current == target) {
                return true;
            }
            if (current instanceof Stage stage) {
                current = stage.getOwner();
            } else if (current instanceof PopupWindow popup) {
                current = popup.getOwnerWindow();
            } else {
                current = null;
            }
        }
        return false;
    }

    // /**
    //  * 是否有焦点窗口
    //  *
    //  * @return 结果
    //  */
    // public static boolean hasFocusedWindow() {
    //     for (Window window : Window.getWindows()) {
    //         if (window instanceof StageMask) {
    //             //            if (window instanceof StageMask || window instanceof PopupMask) {
    //             continue;
    //         }
    //         if (window.isShowing() && window.isFocused()) {
    //             return true;
    //         }
    //     }
    //     return false;
    // }
}

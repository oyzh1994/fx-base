package cn.oyzh.fx.plus.ext;

import cn.oyzh.common.SysConst;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.fx.plus.information.MessageBox;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.window.StageManager;
import com.sun.javafx.application.LauncherImpl;
import com.sun.javafx.runtime.VersionInfo;
import javafx.application.Application;
import javafx.application.ConditionalFeature;
import javafx.application.Platform;
import javafx.application.Preloader;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * fx 应用启动主入口，封装应用初始化、启动与停止流程
 *
 * @author oyzh
 * @since 2023-10-09
 */
public abstract class FXApplication extends Application {

    /**
     * 启动时间
     */
    protected final long startAt = System.currentTimeMillis();

    @Override
    public void init() throws Exception {
        // // 设置stage全部关闭后不自动销毁进程
        // Platform.setImplicitExit(false);
        // 禁用fx的css日志
        FXUtil.disableCSSLogger();
        // 调用父类
        super.init();
        if (JulLog.isInfoEnabled()) {
            JulLog.info("{} init finish.", SysConst.projectName());
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            // 设置主stage
            StageManager.setPrimaryStage(primaryStage);
            // 显示主窗口
            this.showMainView();
            // 启动完成
            this.afterStarted();
        } catch (Exception ex) {
            JulLog.error("start fail", ex);
            MessageBox.exception(ex, primaryStage);
        }
    }

    /**
     * 启动后业务，避免部分业务塞到启动流程
     */
    protected void afterStarted() {
        // 启动耗时
        long startCost = System.currentTimeMillis() - this.startAt;
        if (JulLog.isInfoEnabled()) {
            JulLog.info("Startup elapsed: {} ms-------------------------------", startCost);
        }
        // 内存消耗
        double usedMemory = SystemUtil.getUsedMemory();
        if (JulLog.isInfoEnabled()) {
            JulLog.info("Memory used: {} MB-------------------------------", usedMemory);
        }
        // 打印特性支持情况
        for (ConditionalFeature feature : ConditionalFeature.values()) {
            if (JulLog.isInfoEnabled()) {
                JulLog.info("{}={}", feature.name(), Platform.isSupported(feature) ? "supported" : "unsupported");
            }
        }
        if (JulLog.isInfoEnabled()) {
            JulLog.info("{} start.", SysConst.projectName());
        }
        // 初始化系统托盘
        this.initSystemTray();
    }

    /**
     * 显示主窗口
     */
    protected void showMainView() {

    }

    @Override
    public void stop() {
        try {
            // 运行时间
            long runAlive = System.currentTimeMillis() - this.startAt;
            if (JulLog.isInfoEnabled()) {
                JulLog.info("Running time: {} ms-------------------------------", runAlive);
            }
            super.stop();
            if (JulLog.isInfoEnabled()) {
                JulLog.info("{} stop.", SysConst.projectName());
            }
            // System.exit(0);
            //            StageManager.exit();
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        } finally {
            System.exit(0);
        }
    }

    /**
     * 初始化系统托盘
     */
    @Deprecated
    protected void initSystemTray() {

    }

    /**
     * 启动
     *
     * @param appClass app类
     * @param args     参数
     */
    public static void launch(Class<? extends Application> appClass, String... args) {
        try {
            // 注册fx属性
            VersionInfo.setupSystemProperties();
            if (JulLog.isInfoEnabled()) {
                JulLog.info("appClass:{}", appClass.getName());
            }
            if (args != null && args.length > 0) {
                if (JulLog.isInfoEnabled()) {
                    JulLog.info("=============launch args start---------->");
                }
                for (String arg : args) {
                    if (JulLog.isInfoEnabled()) {
                        JulLog.info("launch arg={}", arg);
                    }
                }
                if (JulLog.isInfoEnabled()) {
                    JulLog.info("=============launch args end---------->");
                }
            }
            // 移除可选属性
            // TODO: 暂时注释
            //            SystemUtil.removeOptionalProperties();
            Properties properties = System.getProperties();
            if (!properties.isEmpty()) {
                if (JulLog.isInfoEnabled()) {
                    JulLog.info("=============System Properties start---------->");
                }
                // 对名称进行排序
                List<String> keys = new ArrayList<>(properties.stringPropertyNames());
                keys.sort(String.CASE_INSENSITIVE_ORDER);
                // 打印属性
                for (String key : keys) {
                    if (JulLog.isInfoEnabled()) {
                        JulLog.info("System Property {}={}", key, System.getProperty(key));
                    }
                }
                if (JulLog.isInfoEnabled()) {
                    JulLog.info("=============System Properties end---------->");
                }
            }
            // 启动工程
            if (JulLog.isInfoEnabled()) {
                JulLog.info("=============launchApplication start---------->");
            }
            if (Preloader.class.isAssignableFrom(appClass)) {
                Class<Preloader> preloaderClass = (Class<Preloader>) appClass;
                LauncherImpl.launchApplication(appClass, preloaderClass, args);
            } else {
                LauncherImpl.launchApplication(appClass, args);
            }
            if (JulLog.isInfoEnabled()) {
                JulLog.info("=============launchApplication finish---------->");
            }
        } catch (Exception ex) {
            JulLog.error("launch fail", ex);
            JulLog.error("Exception caught", ex);
        }
    }

    // @Override
    // public void handleApplicationNotification(PreloaderNotification info) {
    //     super.handleApplicationNotification(info);
    // }
    //
    // @Override
    // public void handleStateChangeNotification(StateChangeNotification info) {
    //     super.handleStateChangeNotification(info);
    // }
    //
    // @Override
    // public void handleProgressNotification(ProgressNotification info) {
    //     super.handleProgressNotification(info);
    // }
    //
    // @Override
    // public boolean handleErrorNotification(ErrorNotification info) {
    //     Throwable throwable = info == null ? null : info.getCause();
    //     if (throwable != null) {
    //         throwable.printStackTrace();
    //         return false;
    //     }
    //     return super.handleErrorNotification(info);
    // }
}

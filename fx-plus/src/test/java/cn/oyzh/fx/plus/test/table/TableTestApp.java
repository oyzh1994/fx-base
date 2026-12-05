package cn.oyzh.fx.plus.test.table;

import cn.oyzh.fx.plus.ext.FXApplication;
import cn.oyzh.fx.plus.window.StageManager;
import javafx.stage.Stage;

/**
 * 表格测试应用入口，加载表格测试界面
 *
 * @author oyzh
 * @since 2023-11-22
 */
public class TableTestApp extends FXApplication {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(TableTestApp.class, args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        super.start(primaryStage);
        // 显示主页面
        // StageManager.showStage(TableTestController.class);
        StageManager.showStage(TableTest1Controller.class, StageManager.getFrontWindow());
    }

    @Override
    protected void initSystemTray() {

    }

}

package cn.oyzh.fx.plus.test.memory;

import cn.oyzh.common.object.ObjectWatcherManager;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Popup;
import javafx.stage.Stage;


/**
 * 原生弹窗测试，演示 Popup 的显示与自动隐藏
 *
 * @author oyzh
 * @since 2026-05-15
 */
public class PopupTest extends Application {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(PopupTest.class, args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        ThemeManager.apply(Themes.PRIMER_LIGHT);
        test1(stage);
        stage.getScene().getStylesheets().add("/fx-plus/css/fx-base.css");
        stage.setTitle("popup");
    }

    /**
     * 执行test1处理
     *
     * @param stage 阶段
     */
    private void test1(Stage stage) {
        ObjectWatcherManager.enable();
        Button button = new Button("新页面");
        button.setOnAction(event -> {
            Popup popup = new Popup();
            popup.setAutoHide(true);
            popup.getContent().setAll(new Label("测试"));
            Point2D point2D = button.localToScreen(button.getScaleX(), button.getScaleY());
            popup.show(button, point2D.getX(), point2D.getY());
            popup.setOnHidden(event1 -> {
                System.out.println("close----");
            });
            ObjectWatcherManager.watch(popup);
        });

        Scene scene = new Scene(button);
        stage.setScene(scene);
        stage.setWidth(300);
        stage.setHeight(200);
        stage.show();
    }

    public static class PopupTestStarter {

        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            PopupTest.main(args);
        }

    }

}

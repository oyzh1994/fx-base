package cn.oyzh.fx.editor.test.incubator;

import cn.oyzh.common.object.ObjectWatcherManager;
import cn.oyzh.fx.plus.node.NodeUtil;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import jfx.incubator.scene.control.richtext.RichTextArea;


/**
 * incubator 模块 RichTextArea 测试，演示在新窗口中创建富文本区域并验证关闭后的资源释放。
 *
 * @author oyzh
 * @since 2026-05-15
 */
public class RichTextAreaTest extends Application {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(RichTextAreaTest.class, args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        ThemeManager.apply(Themes.PRIMER_LIGHT);
        test1(stage);
        stage.getScene().getStylesheets().add("/fx-plus/css/fx-base.css");
        stage.setTitle("richtext area");
    }

    /**
     * 执行test1处理
     *
     * @param stage 阶段
     */
    private void test1(Stage stage) {

        Button button = new Button("新页面");
        button.setOnAction(event -> {
            Stage stage1 = new Stage();
            RichTextArea textArea = new RichTextArea();
            textArea.appendText("hello richtext area");
            Scene scene1 = new Scene(textArea);
            stage1.setScene(scene1);
            stage1.setWidth(800);
            stage1.setHeight(600);
            stage1.show();

            stage1.setOnHidden(event1 -> {
//                textArea.setModel(null);
//                textArea.modelProperty().unbind();
                textArea.getSkin().dispose();
//                textArea.skinProperty().unbind();
//                textArea.setSkin(null);
                NodeUtil.removeNode(textArea);
                System.out.println("close----");
            });
            ObjectWatcherManager.watch(stage1);
        });

        Scene scene = new Scene(button);
        stage.setScene(scene);
        stage.setWidth(300);
        stage.setHeight(200);
        stage.show();
    }

    public static class RichTextAreaTestStarter {

        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            RichTextAreaTest.main(args);
        }

    }

}

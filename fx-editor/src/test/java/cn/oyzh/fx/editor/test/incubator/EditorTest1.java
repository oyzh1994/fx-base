package cn.oyzh.fx.editor.test.incubator;

import cn.oyzh.common.object.ObjectWatcherManager;
import cn.oyzh.fx.editor.incubator.Editor;
import cn.oyzh.fx.plus.node.NodeUtil;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import jfx.incubator.scene.control.richtext.CodeArea;


/**
 * incubator 模块编辑器窗口关闭测试，演示关闭新窗口后的场景解绑与对象回收。
 *
 * @author oyzh
 * @since 2026-05-15
 */
public class EditorTest1 extends Application {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(EditorTest1.class, args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        ThemeManager.apply(Themes.PRIMER_LIGHT);
        test1(stage);
        stage.getScene().getStylesheets().add("/fx-plus/css/fx-base.css");
        stage.setTitle("editor");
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
            Editor editor = new Editor();
            editor.appendText("hello editor");
            Scene scene1 = new Scene(editor);
            stage1.setScene(scene1);
            stage1.setWidth(800);
            stage1.setHeight(600);
            stage1.show();

            stage1.setOnHidden(event1 -> {
//                editor.getSkin().dispose();
                scene1.rootProperty().unbind();
//                editor.destroy();
                stage.setScene(null);
//                NodeUtil.removeNode(editor);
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

    public static class EditorTest1Starter {

        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            EditorTest1.main(args);
        }

    }

}

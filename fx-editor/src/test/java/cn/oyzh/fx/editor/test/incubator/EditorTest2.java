package cn.oyzh.fx.editor.test.incubator;

import cn.oyzh.common.object.ObjectWatcherManager;
import cn.oyzh.fx.editor.incubator.Editor;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.window.StageAdapter;
import cn.oyzh.fx.plus.window.StageExt;
import cn.oyzh.fx.plus.window.StageManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;


/**
 * incubator 模块编辑器舞台测试，演示通过 StageAdapter 打开自定义编辑器窗口。
 *
 * @author oyzh
 * @since 2026-05-15
 */
public class EditorTest2 extends Application {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
//        FXUtil.enablePreview();
        launch(EditorTest2.class, args);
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
            StageAdapter adapter =  StageManager.parseStage(Test1Controler.class, StageManager.getFrontWindow());

            adapter.show();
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
            EditorTest2.main(args);
        }

    }

}

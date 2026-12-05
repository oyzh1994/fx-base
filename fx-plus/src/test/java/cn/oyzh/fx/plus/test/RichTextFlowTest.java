package cn.oyzh.fx.plus.test;

import cn.oyzh.fx.plus.rich.RichTextFlow;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


/**
 * 富文本流控件测试，验证文本高亮显示
 *
 * @author oyzh
 * @since 2025-01-22
 */
public class RichTextFlowTest extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.test1(primaryStage);
    }

    /**
     * 执行test1处理
     *
     * @param primaryStage primary阶段
     */
    private void test1(Stage primaryStage) {
        RichTextFlow richTextFlow = new RichTextFlow();
        richTextFlow.setText("1a2a3a");
        richTextFlow.setHighlight("a");
        Scene scene = new Scene(richTextFlow);
        primaryStage.setWidth(200);
        primaryStage.setHeight(200);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(args);
    }
}

class RichTextFlowTestMain {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        RichTextFlowTest.main(args);
    }
}

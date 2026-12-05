package cn.oyzh.fx.rdp.test.rdp4j;

import cn.oyzh.fx.plus.controls.pane.FXScrollPane;
import cn.oyzh.fx.plus.ext.FXApplication;
import com.tangluobo.rdp4j.RdpClient;
import com.tangluobo.rdp4j.frontend.FxRdpFrontend;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * rdp4j 远程桌面测试，通过 RdpClient 连接远程主机并展示远程桌面画面。
 *
 * @author oyzh
 * @since 2026-09-20
 */
public class Rdp4jTest extends FXApplication {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        super.start(primaryStage);
        //        this.test1(primaryStage);
        this.test2(primaryStage);
    }

//    private void test1(Stage primaryStage) {
//        RdpPane rdpPane = new RdpPane();
//        primaryStage.setScene(new Scene(rdpPane));
//        primaryStage.show();
//
//        rdpPane.connect("192.168.22.149",
//                3389,
//                "oyzh",
//                "123456",
//                null,
//                1920,
//                1080, 32, true, false, false);
//    }

    /**
     * 执行test2处理
     *
     * @param primaryStage primary阶段
     */
    private void test2(Stage primaryStage) {
        RdpView view = new RdpView();
        view.setFlexWidth("100%");
        view.setFlexHeight("100%");
        primaryStage.setScene(new Scene(new FXScrollPane(view)));

        primaryStage.setWidth(800);
        primaryStage.setHeight(600);

        primaryStage.setMaximized(true);
        primaryStage.show();

        FxRdpFrontend frontend = new FxRdpFrontend();
        RdpClient client = new RdpClient(frontend);
        view.steup(client, frontend);

        client.connect("192.168.22.149",
                3389,
                "oyzh",
                "123456",
                null,
                1920,
                1080, 32, true, true, false);
    }

    public static class Rdp4jStarter {
        /**
         * 程序入口
         *
         * @param args 参数
         */
        static void main(String[] args) {
            Rdp4jTest.main(args);
        }
    }

}

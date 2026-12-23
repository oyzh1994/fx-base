package cn.oyzh.fx.plus.test.svg;

import cn.oyzh.fx.plus.gui.svg.glyph.UploadDownloadSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.label.UploadDownloadSVGLabel;
import cn.oyzh.fx.plus.controls.box.FXHBox;
import cn.oyzh.fx.plus.controls.svg.SVGLabel;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * 自定义标题栏测试，演示原生 HeaderBar 与窗口样式
 *
 * @author oyzh
 * @since 2026-10-18
 */
public class SVGTest extends Application {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        System.setProperty("javafx.enablePreview", "true");
        System.setProperty("javafx.suppressPreviewWarning", "true");
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        // 应用主题
        //ThemeManager.apply(Themes.DRACULA);
        ThemeManager.apply(Themes.PRIMER_LIGHT);
        UploadDownloadSVGGlyph svgGlyph = new UploadDownloadSVGGlyph();
        UploadDownloadSVGGlyph1 svgGlyph1 = new UploadDownloadSVGGlyph1();
        UploadDownloadSVGLabel svgLabel = new UploadDownloadSVGLabel();
        UploadDownloadSVGLabel1 svgLabel1 = new UploadDownloadSVGLabel1();
        svgLabel1.setSyncHeightType(SVGLabel.SyncHeightType.GRAPHIC);
        FXHBox hBox = new FXHBox(svgGlyph, svgGlyph1, svgLabel, svgLabel1);
        //FXHBox.setMargin(svgGlyph, new Insets(0, 0, 0, 5));
        //FXHBox.setMargin(svgGlyph1, new Insets(0, 0, 0, 5));
        //FXHBox.setMargin(svgLabel, new Insets(0, 0, 0, 5));
        Scene scene = new Scene(hBox, (double) 800.0F, (double) 600.0F);
        stage.initStyle(StageStyle.EXTENDED);
        stage.setScene(scene);
        scene.setFill(ThemeManager.currentBackgroundColor());
        stage.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            System.out.println(event.getTarget());
        });
        stage.show();
    }

    public static class SVGTestStarter {
        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            SVGTest.main(args);
        }
    }
}

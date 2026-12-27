package cn.oyzh.fx.plus.chooser.demo;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.fx.plus.FXConst;
import cn.oyzh.fx.plus.chooser.FileChooserMode;
import cn.oyzh.fx.plus.chooser.FileChooserOption;
import cn.oyzh.fx.plus.chooser.FXFilePicker;
import cn.oyzh.fx.plus.font.FontManager;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 真实屏幕截图，用于验证原生窗口按钮（scene.snapshot 拍不到系统覆盖层）
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class PickerScreenShot extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        ThemeManager.apply(Themes.PRIMER_LIGHT);
        FontManager.apply(Font.font(13));
        // 临时设置一个应用图标，验证标题栏图标是否生效
        FXConst.appIcon("/tray/RemoteNotifications.png");
        File sample = new File(System.getProperty("java.io.tmpdir"), "fx-file-picker-shot");
        if (!sample.exists() && !sample.mkdirs()) {
            throw new IllegalStateException("create sample fail");
        }
        for (String name : new String[]{"Configs", "Documents", "JDKs", "Tools"}) {
            File dir = new File(sample, name);
            if (!dir.exists()) {
                dir.mkdirs();
            }
        }
        FileChooserOption option = new FileChooserOption()
                .setSave(true)
                .setInitialFileName("demo-save.txt")
                .setInitialDirectory(sample)
                .setRememberDirectory(false);
        FXFilePicker picker = new FXFilePicker(option, null);
        picker.show();
        picker.toFront();
        PauseTransition pause = new PauseTransition(Duration.millis(1500));
        pause.setOnFinished(event -> {
            try {
                // JavaFX 的 Robot 与 Stage 使用同一套逻辑坐标，避免高 DPI 下的偏移
                javafx.scene.robot.Robot robot = new javafx.scene.robot.Robot();
                javafx.scene.image.WritableImage image = robot.getScreenCapture(null,
                        picker.getX(), picker.getY(), picker.getWidth(), picker.getHeight());
                File file = new File(System.getProperty("java.io.tmpdir"), "picker-screen.png");
                this.write(image, file);
                System.out.println("screen: " + file.getAbsolutePath());
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            } finally {
                picker.hide();
                Platform.exit();
            }
        });
        pause.play();
    }

    /**
     * 写出图片
     *
     * @param image 图片
     * @param file  文件
     */
    private void write(javafx.scene.image.Image image, File file) throws Exception {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        javafx.scene.image.PixelReader reader = image.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        ImageIO.write(buffered, "png", file);
    }
}

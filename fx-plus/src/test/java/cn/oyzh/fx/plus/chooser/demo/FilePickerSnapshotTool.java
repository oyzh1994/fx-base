package cn.oyzh.fx.plus.chooser.demo;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.fx.plus.chooser.FileChooserMode;
import cn.oyzh.fx.plus.chooser.FileChooserOption;
import cn.oyzh.fx.plus.chooser.FileChooserUtil;
import cn.oyzh.fx.plus.chooser.FileChooserView;
import cn.oyzh.fx.plus.chooser.FXFilePicker;
import cn.oyzh.fx.plus.font.FontManager;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import cn.oyzh.i18n.I18nManager;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Side;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import cn.oyzh.fx.plus.theme.ThemeStyle;

/**
 * 文件选择器截图工具（用于界面自检）
 * <p>
 * 以编程方式依次打开多个场景的选择器并截图保存，便于在无人工干预的情况下检查样式是否正常、
 * 主题与字体是否生效。默认输出到 java.io.tmpdir。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FilePickerSnapshotTool {

    /**
     * 启动入口
     *
     * @param args 参数：可选输出目录
     */
    public static void main(String[] args) {
        SnapshotApp.outputDir = args != null && args.length > 0 ? args[0] : System.getProperty("java.io.tmpdir");
        Application.launch(SnapshotApp.class);
    }

    /**
     * 截图应用
     */
    public static class SnapshotApp extends Application {

        /**
         * 输出目录
         */
        static String outputDir = System.getProperty("java.io.tmpdir");

        /**
         * 场景
         */
        private final List<Scenario> scenarios = new ArrayList<>();

        /**
         * 当前索引
         */
        private int index = -1;

        /**
         * 需要额外截图的弹出层根节点（如右键菜单）
         */
        private javafx.scene.Node extraRoot;

        @Override
        public void start(Stage stage) {
            I18nManager.apply(Locale.SIMPLIFIED_CHINESE);
            FontManager.apply(Font.font(FontManager.defaultFontFamily, 13));

            File sample = this.prepareSampleDirectory();
            List<File> selectFiles = new ArrayList<>();
            for (File file : sample.listFiles()) {
                if (file.getName().equals("report.pdf") || file.getName().equals("notes.md")) {
                    selectFiles.add(file);
                }
            }
            this.scenarios.add(new Scenario("01-light-mixed-multiple", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setMultiple(true).setInitialDirectory(sample),
                    selectFiles, null));
            this.scenarios.add(new Scenario("02-dark-mixed-exclusive", Themes.PRIMER_DARK,
                    new FileChooserOption(FileChooserMode.MIXED).setMultiple(true).setExclusive(true)
                            .setInitialDirectory(sample), List.of(new File(sample, "Alpha")), null));
            this.scenarios.add(new Scenario("03-light-file-filter", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.FILE).setMultiple(true)
                            .addFilter("文本", "*.txt", "*.md").setInitialDirectory(sample),
                    List.of(new File(sample, "notes.md")), null));
            this.scenarios.add(new Scenario("04-dark-directory", Themes.PRIMER_DARK,
                    new FileChooserOption(FileChooserMode.DIRECTORY).setInitialDirectory(sample), null, null));
            // 交互态：搜索框清除按钮、路径编辑、内联新建、右键菜单
            this.scenarios.add(new Scenario("05-light-search", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.FILE).setMultiple(true).setInitialDirectory(sample), null,
                    picker -> {
                        javafx.scene.control.TextField search =
                                (javafx.scene.control.TextField) picker.getScene().lookup(".fc-search");
                        if (search != null) {
                            search.setText("o");
                        }
                    }));
            this.scenarios.add(new Scenario("06-light-path-edit", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.FILE).setInitialDirectory(sample), null,
                    picker -> {
                        javafx.scene.control.Button edit =
                                (javafx.scene.control.Button) picker.getScene().lookup(".fc-edit-path");
                        if (edit != null) {
                            edit.fire();
                        }
                    }));
            this.scenarios.add(new Scenario("07-dark-new-folder", Themes.PRIMER_DARK,
                    new FileChooserOption(FileChooserMode.MIXED).setInitialDirectory(sample), null,
                    picker -> {
                        javafx.scene.control.Button button =
                                (javafx.scene.control.Button) picker.getScene().lookup("#fc-new-folder");
                        if (button != null) {
                            button.fire();
                        }
                    }));
            this.scenarios.add(new Scenario("08-light-context-menu", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setInitialDirectory(sample),
                    List.of(new File(sample, "report.pdf")),
                    picker -> {
                        javafx.scene.control.TableView<?> table =
                                (javafx.scene.control.TableView<?>) picker.getScene().lookup(".fc-table");
                        if (table != null && table.getContextMenu() != null) {
                            table.getContextMenu().show(table, Side.RIGHT, 60, 80);
                            this.extraRoot = table.getContextMenu().getScene() == null
                                    ? null : table.getContextMenu().getScene().getRoot();
                        }
                    }));
            this.scenarios.add(new Scenario("09-dark-save", Themes.PRIMER_DARK,
                    new FileChooserOption().setSave(true)
                            .setInitialFileName("report-copy.pdf")
                            .addFilter("PDF (*.pdf)", "*.pdf")
                            .addFilter("所有文件 (*.*)", "*.*")
                            .setInitialDirectory(sample), null, null));
            // 主目录匹配左侧“主目录”位置，用于检查选中项的文字是否还有高亮
            this.scenarios.add(new Scenario("10-light-home", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.FILE)
                            .setInitialDirectory(new File(System.getProperty("user.home"))), null, null));
            // 暗色下的右键菜单，用于确认菜单图标在深色背景上是否可见
            this.scenarios.add(new Scenario("11-dark-context-menu", Themes.PRIMER_DARK,
                    new FileChooserOption(FileChooserMode.MIXED).setMultiple(true)
                            .setInitialDirectory(sample),
                    List.of(new File(sample, "report.pdf")),
                    picker -> {
                        javafx.scene.control.TableView<?> table =
                                (javafx.scene.control.TableView<?>) picker.getScene().lookup(".fc-table");
                        if (table != null && table.getContextMenu() != null) {
                            table.getContextMenu().show(table, Side.RIGHT, 60, 80);
                            this.extraRoot = table.getContextMenu().getScene() == null
                                    ? null : table.getContextMenu().getScene().getRoot();
                        }
                    }));
            // 拖拽框选：在空白处按下并向上拖动，截图时保持框选框可见
            this.scenarios.add(new Scenario("12-light-marquee", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setMultiple(true).setInitialDirectory(sample),
                    null,
                    picker -> Platform.runLater(() -> {
                        javafx.scene.control.TableView<?> table =
                                (javafx.scene.control.TableView<?>) picker.getScene().lookup(".fc-table");
                        javafx.scene.Node header = table == null ? null : table.lookup(".column-header-background");
                        if (header == null) {
                            return;
                        }
                        double top = table.sceneToLocal(header.localToScene(header.getBoundsInLocal())).getMaxY() + 32;
                        double x = table.getWidth() * 0.62;
                        double bottom = table.getHeight() - 40;
                        this.drag(table, javafx.scene.input.MouseEvent.MOUSE_PRESSED, x, bottom, true);
                        this.drag(table, javafx.scene.input.MouseEvent.MOUSE_DRAGGED, table.getWidth() * 0.3, top, true);
                    })));
            // 网格视图：默认打开即为网格（验证 FileChooserOption.setView 与网格样式）
            this.scenarios.add(new Scenario("13-light-grid", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setMultiple(true)
                            .setView(FileChooserView.GRID).setInitialDirectory(sample), null, null));
            this.scenarios.add(new Scenario("14-dark-grid", Themes.PRIMER_DARK,
                    new FileChooserOption(FileChooserMode.FILE).setMultiple(true)
                            .setView(FileChooserView.GRID).setInitialDirectory(sample), null, null));
            // 网格视图选中：通过公开 selectFile 触发选中（验证选中态与状态栏）
            this.scenarios.add(new Scenario("15-light-grid-selected", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setMultiple(true)
                            .setView(FileChooserView.GRID).setInitialDirectory(sample), null,
                    picker -> picker.selectFile(new File(sample, "Alpha"))));
            // 五种分组方式
            this.scenarios.add(new Scenario("16-light-group-kind", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setInitialDirectory(sample), null,
                    picker -> this.selectGroup(picker, FileChooserUtil.FileGroupMode.KIND)));
            this.scenarios.add(new Scenario("17-light-group-type", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setInitialDirectory(sample), null,
                    picker -> this.selectGroup(picker, FileChooserUtil.FileGroupMode.TYPE)));
            this.scenarios.add(new Scenario("18-light-group-time", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setInitialDirectory(sample), null,
                    picker -> this.selectGroup(picker, FileChooserUtil.FileGroupMode.TIME)));
            this.scenarios.add(new Scenario("19-light-group-size", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setInitialDirectory(sample), null,
                    picker -> this.selectGroup(picker, FileChooserUtil.FileGroupMode.SIZE)));
            this.scenarios.add(new Scenario("20-light-group-name", Themes.PRIMER_LIGHT,
                    new FileChooserOption(FileChooserMode.MIXED).setInitialDirectory(sample), null,
                    picker -> this.selectGroup(picker, FileChooserUtil.FileGroupMode.NAME)));
            this.scenarios.add(new Scenario("21-dark-group-grid", Themes.PRIMER_DARK,
                    new FileChooserOption(FileChooserMode.MIXED).setView(FileChooserView.GRID)
                            .setInitialDirectory(sample), null,
                    picker -> this.selectGroup(picker, FileChooserUtil.FileGroupMode.TYPE)));
            this.next();
        }

        /**
         * 切换分组方式
         *
         * @param picker 选择器
         * @param mode   分组方式
         */
        @SuppressWarnings("unchecked")
        private void selectGroup(FXFilePicker picker, FileChooserUtil.FileGroupMode mode) {
            javafx.scene.control.ComboBox<FileChooserUtil.FileGroupMode> box =
                    (javafx.scene.control.ComboBox<FileChooserUtil.FileGroupMode>)
                            picker.getScene().lookup("#fc-group-box");
            if (box != null) {
                box.getSelectionModel().select(mode);
            }
        }

        /**
         * 派发鼠标事件（用于模拟拖动框选）
         *
         * @param node   节点
         * @param type   事件类型
         * @param x      节点本地坐标 X
         * @param y      节点本地坐标 Y
         * @param down   左键是否按下
         */
        private void drag(javafx.scene.Node node, javafx.event.EventType<javafx.scene.input.MouseEvent> type,
                          double x, double y, boolean down) {
            javafx.geometry.Point2D point = node.localToScene(x, y);
            javafx.scene.input.MouseEvent event = new javafx.scene.input.MouseEvent(type,
                    point.getX(), point.getY(), point.getX(), point.getY(),
                    javafx.scene.input.MouseButton.PRIMARY, 1,
                    false, false, false, false, down, false, false, false, false, false, null);
            javafx.event.Event.fireEvent(node, event);
        }

        /**
         * 准备示例目录
         *
         * @return 示例目录
         */
        private File prepareSampleDirectory() {
            try {
                File dir = new File(System.getProperty("java.io.tmpdir"), "fx-file-picker-demo");
                if (!dir.exists() && !dir.mkdirs()) {
                    return new File(System.getProperty("user.home"));
                }
                for (File file : dir.listFiles()) {
                    if (file.isDirectory()) {
                        File[] children = file.listFiles();
                        if (children != null) {
                            for (File child : children) {
                                child.delete();
                            }
                        }
                    }
                    file.delete();
                }
                new File(dir, "Alpha").mkdirs();
                new File(dir, "Beta").mkdirs();
                new File(dir, "Gamma").mkdirs();
                this.createFile(dir, "report.pdf", 512 * 1024);
                this.createFile(dir, "notes.md", 8 * 1024);
                this.createFile(dir, "data.csv", 1024 * 1024);
                this.createFile(dir, "script.py", 3 * 1024);
                this.createFile(dir, "photo.png", 256 * 1024);
                this.createFile(dir, "archive.zip", 4 * 1024 * 1024);
                this.createFile(dir, "video.mp4", 12 * 1024 * 1024);
                this.createFile(dir, "config.json", 1024);
                this.createFile(dir, "README", 2 * 1024);
                this.createFile(dir, ".hidden-file", 512);
                // 为时间分组准备各区间样本
                long day = 24L * 60 * 60 * 1000;
                new File(dir, "report.pdf").setLastModified(System.currentTimeMillis() - day);
                new File(dir, "notes.md").setLastModified(System.currentTimeMillis() - 3 * day);
                new File(dir, "data.csv").setLastModified(
                        java.time.YearMonth.from(java.time.LocalDate.now()).minusMonths(1).atDay(15)
                                .atTime(12, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
                new File(dir, "script.py").setLastModified(
                        java.time.LocalDate.now().withDayOfYear(1)
                                .atTime(12, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
                new File(dir, "photo.png").setLastModified(System.currentTimeMillis() - 400 * day);
                return dir;
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
                return new File(System.getProperty("user.home"));
            }
        }

        /**
         * 创建示例文件
         *
         * @param dir  目录
         * @param name 名称
         * @param size 大小
         */
        private void createFile(File dir, String name, int size) throws Exception {
            File file = new File(dir, name);
            byte[] bytes = new byte[size];
            java.util.Arrays.fill(bytes, (byte) 65);
            java.nio.file.Files.write(file.toPath(), bytes);
        }

        /**
         * 执行下一个场景
         */
        private void next() {
            this.index++;
            if (this.index >= this.scenarios.size()) {
                Platform.exit();
                return;
            }
            Scenario scenario = this.scenarios.get(this.index);
            ThemeManager.apply(scenario.theme());
            FXFilePicker picker = new FXFilePicker(scenario.option(), null);
            picker.setWidth(1000);
            picker.setHeight(680);
            if (scenario.selections() != null) {
                for (File selection : scenario.selections()) {
                    picker.selectFile(selection);
                }
            }
            picker.show();
            picker.toFront();
            if (scenario.prepare() != null) {
                try {
                    scenario.prepare().accept(picker);
                } catch (Exception ignored) {
                    // 交互态准备失败不影响主流程截图
                }
            }
            PauseTransition pause = new PauseTransition(Duration.millis(1200));
            pause.setOnFinished(event -> {
                try {
                    WritableImage image = picker.getScene().snapshot(null);
                    File file = new File(outputDir, "picker-" + scenario.name() + ".png");
                    this.write(image, file);
                    System.out.println("snapshot: " + file.getAbsolutePath());
                    // 弹出层（右键菜单）不在窗口场景内，单独截图
                    if (this.extraRoot != null) {
                        WritableImage extra = this.extraRoot.snapshot(null, null);
                        File extraFile = new File(outputDir, "picker-" + scenario.name() + "-popup.png");
                        this.write(extra, extraFile);
                        System.out.println("snapshot: " + extraFile.getAbsolutePath());
                        this.extraRoot = null;
                    }
                } catch (Exception ex) {
                    JulLog.error("Exception caught", ex);
                } finally {
                    picker.hide();
                    this.next();
                }
            });
            pause.play();
        }

        /**
         * 写入图片
         *
         * @param image 图片
         * @param file  文件
         * @throws Exception 异常
         */
        private void write(WritableImage image, File file) throws Exception {
            int width = (int) image.getWidth();
            int height = (int) image.getHeight();
            BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            PixelReader reader = image.getPixelReader();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    buffered.setRGB(x, y, reader.getArgb(x, y));
                }
            }
            ImageIO.write(buffered, "png", file);
        }
    }

    /**
     * 场景定义
     *
     * @param name    名称
     * @param theme   主题
     * @param option  配置
     * @param prepare 截图前执行的交互准备
     */
    record Scenario(String name, ThemeStyle theme, FileChooserOption option,
                    List<File> selections, java.util.function.Consumer<FXFilePicker> prepare) {
    }
}

package cn.oyzh.fx.plus.chooser;

import cn.oyzh.fx.plus.font.FontManager;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import cn.oyzh.i18n.I18nHelper;
import cn.oyzh.i18n.I18nManager;
import javafx.application.Platform;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import cn.oyzh.fx.plus.gui.svg.glyph.PickedSVGGlyph;
import cn.oyzh.fx.plus.controls.FXHeaderBar;

/**
 * 文件选择器界面逻辑测试
 * <p>
 * 在真实的 JavaFX 环境中构建选择器（不显示窗口），验证模式约束、多选、排斥模式下的选中规则。
 * 无图形环境（headless）时自动跳过。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FilePickerUiTest {

    /**
     * JavaFX 是否可用
     */
    private static boolean available;

    /**
     * 测试目录
     */
    private static File root;

    @BeforeClass
    public static void setUpClass() throws Throwable {
        if (GraphicsEnvironment.isHeadless()) {
            available = false;
            return;
        }
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException ex) {
            // JavaFX 已经启动
            latch.countDown();
        }
        available = latch.await(15, TimeUnit.SECONDS);
        if (!available) {
            return;
        }
        // 准备测试目录结构
        root = new File(System.getProperty("java.io.tmpdir"), "fx-file-picker-ui-test");
        delete(root);
        Assert.assertTrue(root.mkdirs());
        Assert.assertTrue(new File(root, "folder-a").mkdirs());
        Assert.assertTrue(new File(root, "folder-b").mkdirs());
        write(new File(root, "file-a.txt"));
        write(new File(root, "file-b.pdf"));
        runFx(() -> {
            I18nManager.apply(Locale.SIMPLIFIED_CHINESE);
            FontManager.apply(javafx.scene.text.Font.font(13));
            ThemeManager.apply(Themes.PRIMER_LIGHT);
            return null;
        });
    }

    @AfterClass
    public static void tearDownClass() {
        if (root != null) {
            delete(root);
        }
    }

    /**
     * 写入文件
     *
     * @param file 文件
     */
    private static void write(File file) throws Throwable {
        java.nio.file.Files.write(file.toPath(), "hello".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /**
     * 递归删除
     *
     * @param file 文件
     */
    private static void delete(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        File[] files = file.listFiles();
        if (files != null) {
            for (File child : files) {
                delete(child);
            }
        }
        file.delete();
    }

    /**
     * 在 JavaFX 线程执行
     *
     * @param callable 任务
     * @param <T>      结果类型
     * @return 结果
     */
    private static <T> T runFx(Callable<T> callable) throws Throwable {
        AtomicReference<T> reference = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                reference.set(callable.call());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                latch.countDown();
            }
        });
        Assert.assertTrue("等待 JavaFX 线程超时", latch.await(20, TimeUnit.SECONDS));
        if (error.get() != null) {
            throw error.get();
        }
        return reference.get();
    }

    /**
     * 构建选择器
     *
     * @param option 配置
     * @return 选择器
     */
    private FXFilePicker picker(FileChooserOption option) {
        return new FXFilePicker(option, null);
    }

    @Test
    public void testFileModeSelection() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setRememberDirectory(false));
            // 可以选中文件
            picker.selectFile(new File(root, "file-a.txt"));
            Assert.assertEquals(List.of(new File(root, "file-a.txt")), picker.getSelectedFiles());
            // 单选模式下再次选中另一个文件，之前的选中被替换
            picker.selectFile(new File(root, "file-b.pdf"));
            Assert.assertEquals(1, picker.getSelectedFiles().size());
            Assert.assertEquals(new File(root, "file-b.pdf"), picker.getSelectedFiles().get(0));
            return null;
        });
    }

    @Test
    public void testMultipleSelection() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED).setMultiple(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.selectFile(new File(root, "file-a.txt"));
            picker.selectFile(new File(root, "file-b.pdf"));
            Assert.assertEquals(2, picker.getSelectedFiles().size());
            return null;
        });
    }

    @Test
    public void testGridViewSelection() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED).setMultiple(true)
                    .setView(FileChooserView.GRID).setInitialDirectory(root).setRememberDirectory(false));
            // 未显示的窗口需先布局，才能查找到内容区节点
            picker.getScene().getRoot().resize(1000, 700);
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            // 网格视图默认展示且选中可用
            Assert.assertNotNull("视图下拉框应存在", picker.getScene().lookup("#fc-view-box"));
            javafx.scene.Node grid = picker.getScene().lookup("#fc-grid-scroll");
            Assert.assertNotNull("网格视图应存在", grid);
            Assert.assertTrue("网格视图应可见", grid.isVisible());
            picker.selectFile(new File(root, "file-a.txt"));
            Assert.assertEquals(List.of(new File(root, "file-a.txt")), picker.getSelectedFiles());
            // 网格单元格应有选中样式
            long selected = picker.getScene().getRoot().lookupAll("*").stream()
                    .filter(n -> n.getStyleClass().contains("fc-grid-cell-selected"))
                    .filter(javafx.scene.Node::isVisible).count();
            Assert.assertTrue("应有选中的网格单元格", selected > 0);
            return null;
        });
    }

    @Test
    public void testViewSwitchCombo() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED).setMultiple(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().resize(1000, 700);
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            javafx.scene.control.ComboBox<FileChooserView> viewBox =
                    (javafx.scene.control.ComboBox<FileChooserView>) picker.getScene().lookup("#fc-view-box");
            Assert.assertNotNull(viewBox);
            // 默认列表视图
            Assert.assertEquals(FileChooserView.LIST, viewBox.getSelectionModel().getSelectedItem());
            Assert.assertTrue(picker.getScene().lookup("#fc-table").isVisible());
            // 下拉框选择网格切换
            viewBox.getSelectionModel().select(FileChooserView.GRID);
            Assert.assertEquals(FileChooserView.GRID, viewBox.getSelectionModel().getSelectedItem());
            Assert.assertTrue(picker.getScene().lookup("#fc-grid-scroll").isVisible());
            // 切回列表
            viewBox.getSelectionModel().select(FileChooserView.LIST);
            Assert.assertEquals(FileChooserView.LIST, viewBox.getSelectionModel().getSelectedItem());
            Assert.assertTrue(picker.getScene().lookup("#fc-table").isVisible());
            return null;
        });
    }

    @Test
    public void testExclusiveSelection() throws Throwable {
        Assume.assumeTrue(available);
        FXFilePicker[] holder = new FXFilePicker[1];
        runFx(() -> {
            holder[0] = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setMultiple(true).setExclusive(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            return null;
        });
        // 选中目录
        runFx(() -> {
            holder[0].selectFile(new File(root, "folder-a"));
            return null;
        });
        runFx(() -> {
            Assert.assertEquals(1, holder[0].getSelectedFiles().size());
            Assert.assertTrue(holder[0].getSelectedFiles().get(0).isDirectory());
            return null;
        });
        // 再选中文件，目录应被清除（排斥掉另一类型）
        runFx(() -> {
            holder[0].selectFile(new File(root, "file-a.txt"));
            return null;
        });
        runFx(() -> {
            Assert.assertEquals(1, holder[0].getSelectedFiles().size());
            Assert.assertTrue(holder[0].getSelectedFiles().get(0).isFile());
            return null;
        });
        // 再选中目录，文件应被清除
        runFx(() -> {
            holder[0].selectFile(new File(root, "folder-b"));
            return null;
        });
        runFx(() -> {
            Assert.assertEquals(1, holder[0].getSelectedFiles().size());
            Assert.assertTrue(holder[0].getSelectedFiles().get(0).isDirectory());
            return null;
        });
    }

    @Test
    public void testNavigation() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setRememberDirectory(false));
            Assert.assertEquals(root.getAbsoluteFile(), picker.getCurrentDirectory().getAbsoluteFile());
            // 通过初始文件选中（模拟从外部传入文件路径）
            FXFilePicker picker2 = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setInitialFileName("file-b.pdf").setRememberDirectory(false));
            Assert.assertEquals(List.of(new File(root, "file-b.pdf")), picker2.getSelectedFiles());
            return null;
        });
    }

    @Test
    public void testCancelResult() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setRememberDirectory(false));
            // 未确认时结果为空
            Assert.assertNull(picker.getResult());
            return null;
        });
    }

    @Test
    public void testStageProperties() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setTitle("自定义标题").setInitialDirectory(root).setRememberDirectory(false));
            Assert.assertEquals("自定义标题", picker.getTitle());
            Stage stage = picker;
            Assert.assertTrue(stage.getWidth() > 0);
            Assert.assertEquals(FileChooserMode.MIXED, picker.getOption().getMode());
            return null;
        });
    }

    @Test
    public void testExtendedHeaderBar() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setRememberDirectory(false));
            // 使用扩展标题栏，标题栏与内容一体化
            Assert.assertEquals(javafx.stage.StageStyle.EXTENDED, picker.getStyle());
            javafx.scene.Node header = picker.getScene().lookup("#headerBar");
            Assert.assertNotNull("标题栏未创建", header);
            Assert.assertTrue("标题栏应为扩展标题栏", header instanceof FXHeaderBar);
            return null;
        });
    }

    @Test
    public void testPathEditToggle() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setRememberDirectory(false));
            // 未显示的窗口不会构建 SplitPane 的皮肤，需先应用 CSS 与布局再查找节点
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            {
                javafx.scene.Node pathField = picker.getScene().lookup(".fc-path-field");
                javafx.scene.Node crumbs = picker.getScene().lookup(".fc-crumb-scroll");
                javafx.scene.control.Button edit =
                        (javafx.scene.control.Button) picker.getScene().lookup(".fc-edit-path");
                Assert.assertNotNull(pathField);
                Assert.assertNotNull(crumbs);
                Assert.assertNotNull(edit);
                // 默认显示面包屑，路径输入框隐藏
                Assert.assertFalse(pathField.isVisible());
                Assert.assertTrue(crumbs.isVisible());
                // 进入编辑后互换
                edit.fire();
                Assert.assertTrue(pathField.isVisible());
                Assert.assertFalse(crumbs.isVisible());
                Assert.assertEquals(root.getAbsolutePath(),
                        ((javafx.scene.control.TextField) pathField).getText());
                // 输入目录路径回车跳转
                ((javafx.scene.control.TextField) pathField).setText(new File(root, "folder-a").getAbsolutePath());
                edit.fire();
                Assert.assertEquals(new File(root, "folder-a").getAbsoluteFile(),
                        picker.getCurrentDirectory().getAbsoluteFile());
                Assert.assertFalse(pathField.isVisible());
                Assert.assertTrue(crumbs.isVisible());
            }
            return null;
        });
    }

    /**
     * 面包屑与路径输入框切换时，路径栏高度应保持不变，避免下方列表上下跳动。
     */
    @Test
    public void testPathBarHeightStableAcrossEdit() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            javafx.scene.Node pathBar = picker.getScene().lookup(".fc-pathbar");
            javafx.scene.Node crumbs = picker.getScene().lookup(".fc-crumb-scroll");
            javafx.scene.Node pathField = picker.getScene().lookup(".fc-path-field");
            javafx.scene.control.Button edit =
                    (javafx.scene.control.Button) picker.getScene().lookup(".fc-edit-path");
            Assert.assertNotNull("路径栏应存在", pathBar);
            Assert.assertNotNull("面包屑应存在", crumbs);
            Assert.assertNotNull("路径输入框应存在", pathField);
            Assert.assertNotNull("编辑路径按钮应存在", edit);
            // 面包屑与输入框必须同高，这是路径栏不跳动的前提
            Assert.assertEquals("面包屑与路径输入框高度应一致",
                    crumbs.prefHeight(-1), pathField.prefHeight(-1), 0.001);
            // 切换编辑态前后，整条路径栏的偏好高度不变
            double before = pathBar.prefHeight(-1);
            edit.fire();
            Assert.assertTrue("应进入路径编辑态", pathField.isVisible());
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            double editing = pathBar.prefHeight(-1);
            Assert.assertEquals("进入路径编辑后路径栏高度不应变化", before, editing, 0.001);
            // 退出编辑态同样不变
            edit.fire();
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            Assert.assertEquals("退出路径编辑后路径栏高度不应变化",
                    before, pathBar.prefHeight(-1), 0.001);
            return null;
        });
    }

    @Test
    public void testInlineCreateAndRename() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            {
                javafx.scene.Node bar = picker.getScene().lookup(".fc-rename-bar");
                Assert.assertNotNull(bar);
                Assert.assertFalse("命名条默认应隐藏", bar.isVisible());
                javafx.scene.control.TextField field =
                        (javafx.scene.control.TextField) picker.getScene().lookup(".fc-rename-field");
                javafx.scene.control.Button ok =
                        (javafx.scene.control.Button) picker.getScene().lookup(".fc-inline-ok");
                Assert.assertNotNull(field);
                Assert.assertNotNull(ok);
                // 新建文件夹
                ((javafx.scene.control.Button) picker.getScene().lookup("#fc-new-folder")).fire();
                Assert.assertTrue(bar.isVisible());
                field.setText("ui-created-folder");
                ok.fire();
                Assert.assertFalse(bar.isVisible());
                Assert.assertTrue(new File(root, "ui-created-folder").isDirectory());
                // 新建文件
                ((javafx.scene.control.Button) picker.getScene().lookup("#fc-new-file")).fire();
                Assert.assertTrue(bar.isVisible());
                field.setText("ui-created.txt");
                ok.fire();
                Assert.assertTrue(new File(root, "ui-created.txt").isFile());
                // 重命名
                picker.selectFile(new File(root, "ui-created.txt"));
                Assert.assertEquals(1, picker.getSelectedFiles().size());
                javafx.scene.control.TableView<?> table =
                        (javafx.scene.control.TableView<?>) picker.getScene().lookup("#fc-table");
                javafx.scene.control.MenuItem rename = table.getContextMenu().getItems().stream()
                        .filter(item -> !(item instanceof javafx.scene.control.SeparatorMenuItem)
                                && item.getText() != null
                                && item.getText().equals(FilePickerI18n.rename()))
                        .map(item -> (javafx.scene.control.MenuItem) item)
                        .findFirst().orElse(null);
                Assert.assertNotNull("右键菜单缺少重命名项", rename);
                rename.fire();
                Assert.assertTrue(bar.isVisible());
                field.setText("ui-renamed.txt");
                ok.fire();
                Assert.assertTrue(new File(root, "ui-renamed.txt").isFile());
                Assert.assertFalse(new File(root, "ui-created.txt").exists());
            }
            return null;
        });
    }

    @Test
    public void testSaveMode() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption()
                    .setMultiple(true).setMode(FileChooserMode.MIXED)
                    .setSave(true)
                    .setInitialFileName("saved-by-ui.txt")
                    .setInitialDirectory(root).setRememberDirectory(false));
            // 保存模式强制为单文件模式
            Assert.assertTrue(picker.getOption().isSave());
            Assert.assertEquals(FileChooserMode.FILE, picker.getOption().getMode());
            Assert.assertFalse(picker.getOption().isMultiple());
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            {
                javafx.scene.control.TextField nameField =
                        (javafx.scene.control.TextField) picker.getScene().lookup(".fc-name-field");
                Assert.assertNotNull(nameField);
                Assert.assertEquals("初始文件名应填入名称框", "saved-by-ui.txt", nameField.getText());
                javafx.scene.control.Button ok =
                        (javafx.scene.control.Button) picker.getScene().lookup(".fc-confirm");
                Assert.assertNotNull(ok);
                Assert.assertEquals("保存", ok.getText());
                Assert.assertFalse("有文件名时确定按钮应可用", ok.isDisabled());
                // 确定后返回目标路径，选择器不负责写入
                ok.fire();
                File target = new File(root, "saved-by-ui.txt");
                Assert.assertEquals(List.of(target), picker.getResult());
                Assert.assertTrue(picker.getResult().get(0).getAbsolutePath()
                        .endsWith("saved-by-ui.txt"));
            }
            return null;
        });
    }

    @Test
    public void testSaveWithEmptyName() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption().setSave(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            {
                javafx.scene.control.TextField nameField =
                        (javafx.scene.control.TextField) picker.getScene().lookup(".fc-name-field");
                javafx.scene.control.Button ok =
                        (javafx.scene.control.Button) picker.getScene().lookup(".fc-confirm");
                Assert.assertNotNull(nameField);
                Assert.assertNotNull(ok);
                // 未输入文件名时不可确定
                Assert.assertTrue("无文件名时确定按钮应禁用", ok.isDisabled());
                // 在名称框回车提交时给出提示
                nameField.fireEvent(new javafx.event.ActionEvent());
                javafx.scene.control.Label hint =
                        (javafx.scene.control.Label) picker.getScene().lookup(".fc-hint");
                Assert.assertNotNull(hint);
                Assert.assertEquals(FilePickerI18n.needFileName(), hint.getText());
                Assert.assertNull(picker.getResult());
            }
            return null;
        });
    }

    @Test
    public void testSaveAppendsFilterExtension() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption()
                    .setSave(true)
                    .addFilter("文本", "*.txt")
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            {
                javafx.scene.control.TextField nameField =
                        (javafx.scene.control.TextField) picker.getScene().lookup(".fc-name-field");
                javafx.scene.control.Button ok =
                        (javafx.scene.control.Button) picker.getScene().lookup(".fc-confirm");
                Assert.assertNotNull(nameField);
                Assert.assertNotNull(ok);
                // 名称缺少扩展名时按当前过滤器补齐
                nameField.setText("no-extension");
                ok.fire();
                Assert.assertNotNull(picker.getResult());
                Assert.assertEquals(new File(root, "no-extension.txt"),
                        picker.getResult().get(0));
            }
            return null;
        });
    }

    @Test
    public void testHintIsEmptyByDefault() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setMultiple(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            {
                javafx.scene.control.Label hint =
                        (javafx.scene.control.Label) picker.getScene().lookup(".fc-hint");
                Assert.assertNotNull(hint);
                Assert.assertEquals("底部不再常驻说明文案", "", hint.getText());
            }
            return null;
        });
    }

    @Test
    public void testSaveKeepsNameAcrossNavigation() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption()
                    .setSave(true)
                    .setInitialFileName("keep-me.txt")
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            javafx.scene.control.TextField nameField =
                    (javafx.scene.control.TextField) picker.getScene().lookup(".fc-name-field");
            javafx.scene.control.Button ok =
                    (javafx.scene.control.Button) picker.getScene().lookup(".fc-confirm");
            Assert.assertNotNull(nameField);
            Assert.assertNotNull(ok);
            Assert.assertEquals("keep-me.txt", nameField.getText());
            Assert.assertFalse(ok.isDisabled());
            // 选中目录不能让保存文件名被目录名覆盖
            picker.selectFile(new File(root, "folder-a"));
            Assert.assertEquals(1, picker.getSelectedFiles().size());
            Assert.assertEquals("选中目录后文件名不应被覆盖", "keep-me.txt", nameField.getText());
            Assert.assertFalse("选中目录后保存按钮不应禁用", ok.isDisabled());
            // 进入子目录再返回，文件名与按钮状态都应保持
            navigate(picker, new File(root, "folder-a"), true);
            Assert.assertEquals(new File(root, "folder-a").getAbsoluteFile(),
                    picker.getCurrentDirectory().getAbsoluteFile());
            Assert.assertEquals("进入目录后文件名不应被覆盖", "keep-me.txt", nameField.getText());
            Assert.assertFalse("进入目录后保存按钮不应禁用", ok.isDisabled());
            navigate(picker, root, false);
            Assert.assertEquals(root.getAbsoluteFile(), picker.getCurrentDirectory().getAbsoluteFile());
            Assert.assertEquals("返回上级后文件名不应被覆盖", "keep-me.txt", nameField.getText());
            Assert.assertFalse("返回上级后保存按钮不应禁用", ok.isDisabled());
            ok.fire();
            Assert.assertNotNull(picker.getResult());
            Assert.assertEquals(new File(root, "keep-me.txt"), picker.getResult().get(0));
            return null;
        });
    }

    @Test
    public void testHeaderSystemButtonsHeight() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.FILE)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            javafx.scene.layout.HeaderBar bar =
                    (javafx.scene.layout.HeaderBar) picker.getScene().lookup("#headerBar");
            Assert.assertNotNull("扩展标题栏应存在", bar);
            Assert.assertTrue("标题栏应有高度", bar.getHeight() > 0);
            // 系统按钮高度为 0 时原生按钮不可见
            Assert.assertEquals("系统按钮高度应与标题栏高度一致", bar.getHeight(),
                    javafx.scene.layout.HeaderBar.getSystemButtonHeight(picker), 0.001);
            Assert.assertTrue("系统按钮高度应为正值",
                    javafx.scene.layout.HeaderBar.getSystemButtonHeight(picker) > 0);
            return null;
        });
    }

    @Test
    public void testContextMenuContent() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setMultiple(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            javafx.scene.control.TableView<?> table =
                    (javafx.scene.control.TableView<?>) picker.getScene().lookup("#fc-table");
            Assert.assertNotNull(table);
            javafx.scene.control.ContextMenu menu = table.getContextMenu();
            Assert.assertNotNull("表格未绑定右键菜单", menu);
            // 选定是主操作，应在最上面，并按 PickedSVGGlyph 显示图标
            javafx.scene.control.MenuItem first = menu.getItems().get(0);
            Assert.assertFalse(first instanceof javafx.scene.control.SeparatorMenuItem);
            Assert.assertEquals(FilePickerI18n.select(), first.getText());
            Assert.assertTrue("选定项应使用 PickedSVGGlyph",
                    first.getGraphic() instanceof PickedSVGGlyph);
            // 11 个功能项 + 4 条分隔线
            long actions = menu.getItems().stream()
                    .filter(item -> !(item instanceof javafx.scene.control.SeparatorMenuItem)).count();
            Assert.assertEquals("功能项数量不符", 11, actions);
            Assert.assertEquals(15, menu.getItems().size());
            // 常见文件操作齐备
            List<String> texts = menu.getItems().stream()
                    .filter(item -> !(item instanceof javafx.scene.control.SeparatorMenuItem))
                    .map(javafx.scene.control.MenuItem::getText).toList();
            Assert.assertTrue(texts.contains(FilePickerI18n.open()));
            Assert.assertTrue(texts.contains(FilePickerI18n.copyFile()));
            Assert.assertTrue(texts.contains(FilePickerI18n.copyPath()));
            Assert.assertTrue(texts.contains(FilePickerI18n.reveal()));
            Assert.assertTrue(texts.contains(FilePickerI18n.openWith()));
            // 全选不再放在右键菜单，改由 Ctrl+A 触发
            Assert.assertFalse("右键菜单不应再有全选", texts.contains(FilePickerI18n.selectAll()));
            return null;
        });
    }

    @Test
    public void testColumnSortingSupport() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setInitialDirectory(root).setRememberDirectory(false));
            picker.getScene().getRoot().applyCss();
            picker.getScene().getRoot().layout();
            @SuppressWarnings("unchecked")
            TableView<FileChooserEntry> table = (TableView<FileChooserEntry>) picker.getScene().lookup("#fc-table");
            Assert.assertNotNull(table);
            List<String> ids = List.of("fc-col-name", "fc-col-size", "fc-col-type", "fc-col-modified");
            for (String id : ids) {
                TableColumn<FileChooserEntry, ?> column = table.getColumns().stream()
                        .filter(item -> id.equals(item.getId())).findFirst().orElse(null);
                Assert.assertNotNull("缺少列: " + id, column);
                Assert.assertTrue("列应可排序: " + id, column.isSortable());
                Assert.assertNotNull("列应绑定比较器: " + id, column.getComparator());
            }
            TableColumn<FileChooserEntry, ?> sizeColumn = table.getColumns().stream()
                    .filter(item -> "fc-col-size".equals(item.getId())).findFirst().orElseThrow();
            FileChooserEntry directory = FileChooserEntry.of(new File(root, "folder-a"));
            FileChooserEntry file = FileChooserEntry.of(new File(root, "file-a.txt"));
            Assert.assertNotNull(directory);
            Assert.assertNotNull(file);
            @SuppressWarnings("unchecked")
            Comparator<FileChooserEntry> comparator = (Comparator<FileChooserEntry>) sizeColumn.getComparator();
            Assert.assertTrue("大小列应按数值升序比较", comparator.compare(directory, file) < 0);
            sizeColumn.setSortType(TableColumn.SortType.DESCENDING);
            table.getSortOrder().setAll(sizeColumn);
            List<?> sorted = table.getItems();
            int fileIndex = -1;
            int dirIndex = -1;
            for (int i = 0; i < sorted.size(); i++) {
                if (sorted.get(i) instanceof FileChooserEntry entry && !entry.isGroupHeader()) {
                    if ("file-a.txt".equals(entry.getName())) {
                        fileIndex = i;
                    } else if ("folder-a".equals(entry.getName())) {
                        dirIndex = i;
                    }
                }
            }
            Assert.assertTrue("实际列表应按大小降序重排", fileIndex >= 0 && dirIndex >= 0 && fileIndex < dirIndex);
            return null;
        });
    }

    @Test
    public void testBlankContextMenu() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setInitialDirectory(root).setRememberDirectory(false));
            Field field = FXFilePicker.class.getDeclaredField("blankContextMenu");
            field.setAccessible(true);
            ContextMenu menu = (ContextMenu) field.get(picker);
            Assert.assertNotNull("列表空白处应绑定右键菜单", menu);
            Assert.assertEquals("fc-blank-context-menu", menu.getId());
            List<String> texts = menu.getItems().stream()
                    .filter(item -> !(item instanceof javafx.scene.control.SeparatorMenuItem))
                    .map(MenuItem::getText).toList();
            Assert.assertTrue(texts.contains(FilePickerI18n.newFolder()));
            Assert.assertTrue(texts.contains(FilePickerI18n.newFile()));
            Assert.assertTrue(texts.contains(I18nHelper.refresh()));
            Assert.assertFalse("空白处菜单不应包含选定动作", texts.contains(FilePickerI18n.select()));
            return null;
        });
    }

    @Test
    public void testMarqueeSelection() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setMultiple(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            javafx.scene.Parent root = picker.getScene().getRoot();
            // 未显示的窗口没有真实尺寸，给定尺寸后再布局，才能取到行与坐标
            root.resize(1000, 700);
            root.applyCss();
            root.layout();
            javafx.scene.control.TableView<?> table =
                    (javafx.scene.control.TableView<?>) picker.getScene().lookup("#fc-table");
            Assert.assertNotNull(table);
            int total = table.getItems().size();
            Assert.assertTrue("测试目录条目过少，无法验证框选", total >= 3);
            javafx.scene.Node header = table.lookup(".column-header-background");
            Assert.assertNotNull("表头未创建，无法定位内容区顶部", header);
            double top = table.sceneToLocal(header.localToScene(header.getBoundsInLocal())).getMaxY() + 2;
            double x = table.getWidth() / 2;
            double bottom = table.getHeight() - 6;
            // 在列表空白处按下，向上拖动到内容区顶部，应覆盖全部条目
            fireMouse(table, javafx.scene.input.MouseEvent.MOUSE_PRESSED, x, bottom, true);
            fireMouse(table, javafx.scene.input.MouseEvent.MOUSE_DRAGGED, x, top, true);
            javafx.scene.Node marquee = picker.getScene().lookup(".fc-marquee");
            Assert.assertNotNull("框选矩形未创建", marquee);
            Assert.assertTrue("拖动过程中框选矩形应可见", marquee.isVisible());
            // 样式变量必须生效，否则矩形会退回默认的黑色填充
            javafx.scene.paint.Paint fill = ((javafx.scene.shape.Rectangle) marquee).getFill();
            Assert.assertNotNull(fill);
            Assert.assertNotEquals("框选矩形应使用主题色", javafx.scene.paint.Color.BLACK, fill);
            fireMouse(table, javafx.scene.input.MouseEvent.MOUSE_RELEASED, x, top, false);
            Assert.assertFalse("松开后框选矩形应隐藏", marquee.isVisible());
            Assert.assertEquals("框选应选中范围内的全部条目", total, picker.getSelectedFiles().size());
            return null;
        });
    }

    /**
     * 从条目行上按下并拖动也能框选（不仅限于空白区域）
     */
    @Test
    public void testMarqueeFromRow() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setMultiple(true)
                    .setInitialDirectory(root).setRememberDirectory(false));
            javafx.scene.Parent root = picker.getScene().getRoot();
            root.resize(1000, 700);
            root.applyCss();
            root.layout();
            javafx.scene.control.TableView<?> table =
                    (javafx.scene.control.TableView<?>) picker.getScene().lookup("#fc-table");
            Assert.assertNotNull(table);
            Assert.assertTrue("测试目录条目过少，无法验证框选", table.getItems().size() >= 3);
            javafx.scene.control.TableRow<?> first = null;
            for (javafx.scene.Node node : table.lookupAll(".table-row-cell")) {
                if (node instanceof javafx.scene.control.TableRow<?> row && row.getIndex() == 0) {
                    first = row;
                    break;
                }
            }
            Assert.assertNotNull("未找到首行，无法验证框选", first);
            double height = first.getBoundsInLocal().getHeight();
            Assert.assertTrue("行高应为正值", height > 0);
            // 在首行按下，向下拖过第二行
            fireMouse(first, javafx.scene.input.MouseEvent.MOUSE_PRESSED, 20, 4, true);
            fireMouse(first, javafx.scene.input.MouseEvent.MOUSE_DRAGGED, 20, 4 + height + 10, true);
            fireMouse(first, javafx.scene.input.MouseEvent.MOUSE_RELEASED, 20, 4 + height + 10, false);
            Assert.assertEquals("拖动覆盖的 2 行应被选中", 2, picker.getSelectedFiles().size());
            return null;
        });
    }

    @Test
    public void testGrouping() throws Throwable {
        Assume.assumeTrue(available);
        runFx(() -> {
            FXFilePicker picker = this.picker(new FileChooserOption(FileChooserMode.MIXED)
                    .setMultiple(true).setInitialDirectory(root).setRememberDirectory(false));
            javafx.scene.Parent sceneRoot = picker.getScene().getRoot();
            sceneRoot.resize(1000, 700);
            sceneRoot.applyCss();
            sceneRoot.layout();
            javafx.scene.control.TableView<?> table =
                    (javafx.scene.control.TableView<?>) picker.getScene().lookup("#fc-table");
            @SuppressWarnings("unchecked")
            javafx.scene.control.ComboBox<FileChooserUtil.FileGroupMode> box =
                    (javafx.scene.control.ComboBox<FileChooserUtil.FileGroupMode>)
                            picker.getScene().lookup("#fc-group-box");
            Assert.assertNotNull(table);
            Assert.assertNotNull(box);
            // 其它用例会在共享目录中创建文件，以当前实际条目数为基准
            int baseline = table.getItems().size();
            Assert.assertTrue("测试目录条目过少", baseline >= 4);
            box.getSelectionModel().select(FileChooserUtil.FileGroupMode.TYPE);
            List<?> items = table.getItems();
            long headers = items.stream().filter(item -> item instanceof FileChooserEntry entry
                    && entry.isGroupHeader()).count();
            Assert.assertTrue("应插入分组标题", headers >= 2);
            Assert.assertEquals("标题不应计入条目数", baseline, items.size() - headers);
            // 全选不能把分组标题算进去
            picker.selectAll();
            Assert.assertEquals(baseline, picker.getSelectedFiles().size());
            // 切换到名称分组，文件数保持不变
            box.getSelectionModel().select(FileChooserUtil.FileGroupMode.NAME);
            long nameHeaders = table.getItems().stream().filter(item -> item instanceof FileChooserEntry entry
                    && entry.isGroupHeader()).count();
            Assert.assertTrue("名称分组应插入标题", nameHeaders > 0);
            Assert.assertEquals(baseline, table.getItems().size() - nameHeaders);
            // 关闭分组后标题消失
            box.getSelectionModel().select(FileChooserUtil.FileGroupMode.NONE);
            Assert.assertEquals(baseline, table.getItems().size());
            return null;
        });
    }

    /**
     * 调用选择器的私有导航方法（界面测试中模拟真实的目录切换）
     *
     * @param picker        选择器
     * @param dir           目标目录
     * @param pushBackward  是否记录后退栈
     */
    private static void navigate(FXFilePicker picker, File dir, boolean pushBackward) throws Exception {
        java.lang.reflect.Method method = FXFilePicker.class.getDeclaredMethod("navigate", File.class, boolean.class);
        method.setAccessible(true);
        method.invoke(picker, dir, pushBackward);
    }

    /**
     * 向节点派发鼠标事件
     *
     * @param node        节点
     * @param type        事件类型
     * @param localX      节点本地坐标 X
     * @param localY      节点本地坐标 Y
     * @param primaryDown 左键是否按下
     */
    private static void fireMouse(javafx.scene.Node node, javafx.event.EventType<javafx.scene.input.MouseEvent> type,
                                  double localX, double localY, boolean primaryDown) {
        javafx.geometry.Point2D point = node.localToScene(localX, localY);
        javafx.scene.input.MouseEvent event = new javafx.scene.input.MouseEvent(type,
                point.getX(), point.getY(), point.getX(), point.getY(),
                javafx.scene.input.MouseButton.PRIMARY, 1,
                false, false, false, false,
                primaryDown, false, false, false, false, false, null);
        javafx.event.Event.fireEvent(node, event);
    }
}

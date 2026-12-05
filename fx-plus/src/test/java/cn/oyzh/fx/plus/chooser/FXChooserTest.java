package cn.oyzh.fx.plus.chooser;

import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.List;

/**
 * 统一选择器 FXChooser / FXChooserHelper 的逻辑测试
 *
 * @author oyzh
 * @since 2026-12-06
 */
public class FXChooserTest {

    /**
     * 默认启用新式选择器
     */
    @Test
    public void testDefaultSwitch() {
        Assert.assertTrue("默认应启用新式选择器", FXChooser.enableNewStyle);
    }

    /**
     * 开关可来回切换（不影响旧值恢复）
     */
    @Test
    public void testSwitchToggle() {
        boolean old = FXChooser.enableNewStyle;
        try {
            FXChooser.enableNewStyle = false;
            Assert.assertFalse(FXChooser.enableNewStyle);
            FXChooser.enableNewStyle = true;
            Assert.assertTrue(FXChooser.enableNewStyle);
        } finally {
            FXChooser.enableNewStyle = old;
        }
    }

    /**
     * 属性完全对齐新式选择器，并兼容旧别名
     */
    @Test
    public void testPropertiesAlignWithPicker() throws Exception {
        File dir = Files.createTempDirectory("fx-chooser-test").toFile();
        FileExtensionFilter filter = new FileExtensionFilter("Text", "*.txt");
        FXChooser chooser = new FXChooser(FileChooserMode.DIRECTORY)
                .title("标题")
                .initDir(dir)
                .initialFileName("name.txt")
                .filters(List.of(filter))
                .setConfirmText("确定")
                .setShowHidden(true)
                .setRememberDirectory(false);
        Assert.assertEquals(FileChooserMode.DIRECTORY, chooser.getMode());
        Assert.assertEquals("标题", chooser.getTitle());
        Assert.assertEquals(dir, chooser.getInitialDirectory());
        Assert.assertEquals("name.txt", chooser.getInitialFileName());
        Assert.assertEquals(List.of(filter), chooser.getFilters());
        Assert.assertEquals("确定", chooser.getConfirmText());
        Assert.assertTrue(chooser.isShowHidden());
        Assert.assertFalse(chooser.isRememberDirectory());
    }

    /**
     * 保存模式强制文件模式且单选
     */
    @Test
    public void testSaveForcesFileMode() {
        FXChooser chooser = new FXChooser(FileChooserMode.MIXED)
                .setMultiple(true)
                .setExclusive(true)
                .setSave(true);
        Assert.assertTrue(chooser.isSave());
        Assert.assertEquals(FileChooserMode.FILE, chooser.getMode());
        Assert.assertFalse(chooser.isMultiple());
        Assert.assertFalse(chooser.isExclusive());
    }

    /**
     * 由配置构造选择器时属性完整复制
     */
    @Test
    public void testCopyFromOption() {
        FileChooserOption option = new FileChooserOption(FileChooserMode.MIXED)
                .setTitle("混合")
                .setMultiple(true)
                .setExclusive(true)
                .setShowHidden(true)
                .setRememberDirectory(false)
                .addFilter("JSON", "*.json");
        FXChooser chooser = new FXChooser(option);
        Assert.assertEquals(FileChooserMode.MIXED, chooser.getMode());
        Assert.assertEquals("混合", chooser.getTitle());
        Assert.assertTrue(chooser.isMultiple());
        Assert.assertTrue(chooser.isExclusive());
        Assert.assertTrue(chooser.isShowHidden());
        Assert.assertFalse(chooser.isRememberDirectory());
        Assert.assertEquals(1, chooser.getFilters().size());
    }

    /**
     * 兼容层仍保留原有类与模式
     */
    @Test
    public void testCompatibilityClasses() {
        FXFileChooser fileChooser = new FXFileChooser();
        FXDirChooser dirChooser = new FXDirChooser();
        Assert.assertEquals(FileChooserMode.FILE, fileChooser.getMode());
        Assert.assertEquals(FileChooserMode.DIRECTORY, dirChooser.getMode());
    }

    /**
     * 过滤器工厂与原实现一致
     */
    @Test
    public void testHelperFilters() {
        FileExtensionFilter json = FXChooserHelper.extensionFilter("json");
        Assert.assertEquals(I18nHelperName.jsonType(), json.getDesc());
        Assert.assertEquals(List.of("*.json"), json.getExtensions());
        Assert.assertEquals(List.of("*.txt"), FXChooserHelper.newExtensionFilter("txt").getExtensions());
        Assert.assertEquals(2, FXChooserHelper.excelExtensionFilter().getExtensions().size());
        Assert.assertEquals(1, FXChooserHelper.allExtensionFilter().getExtensions().size());
    }

    /**
     * 常用目录返回非空路径
     */
    @Test
    public void testHelperDirectories() {
        Assert.assertNotNull(FXChooserHelper.HOME_DIR);
        Assert.assertNotNull(FXChooserHelper.getDesktopDirectory());
        Assert.assertNotNull(FXChooserHelper.getDownloadDirectory());
        Assert.assertNotNull(FXChooserHelper.getDocumentDirectory());
    }

    /**
     * Helper 内部构造的选择器模式与旧 Helper 对齐
     */
    @Test
    public void testHelperBuildsChooser() throws Exception {
        Method fileMethod = FXChooserHelper.class.getDeclaredMethod(
                "fileChooser", String.class, String.class, List.class);
        fileMethod.setAccessible(true);
        FXChooser file = (FXChooser) fileMethod.invoke(null, "文件", "a.txt", List.of());
        Assert.assertEquals(FileChooserMode.FILE, file.getMode());
        Assert.assertEquals("文件", file.getTitle());
        Assert.assertEquals("a.txt", file.getInitialFileName());

        Method dirMethod = FXChooserHelper.class.getDeclaredMethod(
                "directoryChooser", String.class, String.class);
        dirMethod.setAccessible(true);
        FXChooser dir = (FXChooser) dirMethod.invoke(null, "目录", "C:\\");
        Assert.assertEquals(FileChooserMode.DIRECTORY, dir.getMode());
        Assert.assertEquals("目录", dir.getTitle());
        Assert.assertEquals(new File("C:\\"), dir.getInitialDirectory());
    }

    /**
     * 避免直接依赖 I18nHelper 的方法名拼写
     */
    private static final class I18nHelperName {
        static String jsonType() {
            return cn.oyzh.i18n.I18nHelper.jsonType();
        }
    }
}

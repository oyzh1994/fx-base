package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.window.StageManager;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 跨平台文件选择器门面类
 * <p>
 * 提供常用的静态入口，全部基于 {@link FXFilePicker}（纯 JavaFX 实现），不依赖系统原生对话框，
 * 因此不受平台差异影响，并且完整继承应用的主题与字体设置。
 * <p>
 * 所有方法都可以在任意线程中调用：内部会自动切换到 JavaFX 线程并等待对话框关闭。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FilePicker {

    /**
     * 私有构造，禁止实例化
     */
    private FilePicker() {
    }

    /**
     * 打开文件选择器
     *
     * @param option 配置
     * @param owner  父窗口，为空时使用前台窗口
     * @return 选中的文件列表，取消时返回 null
     */
    public static List<File> show(FileChooserOption option, javafx.stage.Window owner) {
        FileChooserOption target = option == null ? new FileChooserOption() : option;
        AtomicReference<List<File>> reference = new AtomicReference<>();
        FXUtil.runWait(() -> {
            javafx.stage.Window window = owner != null ? owner : StageManager.resolveDialogOwner();
            FXFilePicker picker = new FXFilePicker(target, window);
            reference.set(picker.showDialog());
        });
        return reference.get();
    }

    /**
     * 打开文件选择器并返回单个结果
     *
     * @param option 配置
     * @param owner  父窗口
     * @return 选中的文件，取消时返回 null
     */
    public static File showSingle(FileChooserOption option, javafx.stage.Window owner) {
        List<File> files = show(option, owner);
        if (CollectionUtil.isEmpty(files)) {
            return null;
        }
        return files.get(0);
    }

    /**
     * 选择单个文件
     *
     * @param owner   父窗口
     * @param title   标题
     * @param filters 扩展名过滤器
     * @return 文件，取消时返回 null
     */
    public static File chooseFile(javafx.stage.Window owner, String title, FileExtensionFilter... filters) {
        FileChooserOption option = new FileChooserOption(FileChooserMode.FILE).setTitle(title);
        if (filters != null) {
            option.setFilters(Arrays.asList(filters));
        }
        return showSingle(option, owner);
    }

    /**
     * 选择单个文件
     *
     * @param owner 父窗口
     * @param title 标题
     * @return 文件，取消时返回 null
     */
    public static File chooseFile(javafx.stage.Window owner, String title) {
        return chooseFile(owner, title, new FileExtensionFilter[0]);
    }

    /**
     * 选择多个文件
     *
     * @param owner   父窗口
     * @param title   标题
     * @param filters 扩展名过滤器
     * @return 文件列表，取消时返回 null
     */
    public static List<File> chooseFiles(javafx.stage.Window owner, String title, List<FileExtensionFilter> filters) {
        FileChooserOption option = new FileChooserOption(FileChooserMode.FILE)
                .setTitle(title)
                .setMultiple(true)
                .setFilters(filters);
        return show(option, owner);
    }

    /**
     * 选择单个目录
     *
     * @param owner     父窗口
     * @param title     标题
     * @param initDir   初始目录
     * @return 目录，取消时返回 null
     */
    public static File chooseDirectory(javafx.stage.Window owner, String title, String initDir) {
        FileChooserOption option = new FileChooserOption(FileChooserMode.DIRECTORY)
                .setTitle(title)
                .setInitialDirectory(initDir);
        return showSingle(option, owner);
    }

    /**
     * 选择多个目录
     *
     * @param owner   父窗口
     * @param title   标题
     * @param initDir 初始目录
     * @return 目录列表，取消时返回 null
     */
    public static List<File> chooseDirectories(javafx.stage.Window owner, String title, String initDir) {
        FileChooserOption option = new FileChooserOption(FileChooserMode.DIRECTORY)
                .setTitle(title)
                .setInitialDirectory(initDir)
                .setMultiple(true);
        return show(option, owner);
    }

    /**
     * 以保存模式打开选择器
     * <p>
     * 返回的是目标路径，选择器不写入任何内容，由调用方负责保存；
     * 目标文件已存在时会先请求确认覆盖。
     *
     * @param option 配置（会自动开启保存模式）
     * @param owner  父窗口
     * @return 目标文件，取消时返回 null
     */
    public static File save(FileChooserOption option, javafx.stage.Window owner) {
        FileChooserOption target = option == null ? new FileChooserOption() : option;
        target.setSave(true);
        return showSingle(target, owner);
    }

    /**
     * 保存文件
     *
     * @param owner           父窗口
     * @param title           标题
     * @param initialFileName 初始文件名称
     * @return 目标文件，取消时返回 null
     */
    public static File save(javafx.stage.Window owner, String title, String initialFileName) {
        return save(owner, title, initialFileName, new FileExtensionFilter[0]);
    }

    /**
     * 保存文件
     *
     * @param owner           父窗口
     * @param title           标题
     * @param initialFileName 初始文件名称
     * @param filters         扩展名过滤器
     * @return 目标文件，取消时返回 null
     */
    public static File save(javafx.stage.Window owner, String title, String initialFileName,
                            FileExtensionFilter... filters) {
        return save(owner, title, initialFileName, (String) null, filters);
    }

    /**
     * 保存文件
     *
     * @param owner           父窗口
     * @param title           标题
     * @param initialFileName 初始文件名称
     * @param initialDirectory 初始目录
     * @param filters         扩展名过滤器
     * @return 目标文件，取消时返回 null
     */
    public static File save(javafx.stage.Window owner, String title, String initialFileName,
                            String initialDirectory, FileExtensionFilter... filters) {
        FileChooserOption option = new FileChooserOption(FileChooserMode.FILE)
                .setSave(true)
                .setTitle(title)
                .setInitialFileName(initialFileName)
                .setInitialDirectory(initialDirectory);
        if (filters != null && filters.length > 0) {
            option.setFilters(Arrays.asList(filters));
        }
        return showSingle(option, owner);
    }

    /**
     * 混合选择文件与目录
     *
     * @param owner     父窗口
     * @param title     标题
     * @param multiple  是否多选
     * @param exclusive 是否排斥（文件与目录互斥）
     * @param filters   扩展名过滤器
     * @return 文件列表，取消时返回 null
     */
    public static List<File> chooseMixed(javafx.stage.Window owner, String title, boolean multiple,
                                         boolean exclusive, List<FileExtensionFilter> filters) {
        FileChooserOption option = new FileChooserOption(FileChooserMode.MIXED)
                .setTitle(title)
                .setMultiple(multiple)
                .setExclusive(exclusive)
                .setFilters(filters);
        return show(option, owner);
    }
}

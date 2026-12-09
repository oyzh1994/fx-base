package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.window.StageManager;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 统一文件选择器
 * <p>
 * 本类同时承接旧的 {@link FXFileChooser} / {@link FXDirChooser} 与新的 {@link FXFilePicker} 两套实现：
 * <ul>
 *     <li>{@link #enableNewStyle} 为 true（默认）时使用平台无关的新式选择器；</li>
 *     <li>为 false 时回退到 JavaFX 原生 {@code FileChooser} / {@code DirectoryChooser}；</li>
 *     <li>混合模式（{@link FileChooserMode#MIXED}）原生对话框无法表达，始终使用新式实现。</li>
 * </ul>
 * 属性直接继承 {@link FileChooserOption}，因此与新式选择器完全一致；同时保留旧选择器常用的
 * {@code title/initDir/initialFileName/filters} 等别名，便于平滑迁移。
 * <p>
 * 所有显示方法均可在任意线程调用，内部会自动切换到 JavaFX 线程并等待对话框关闭。
 *
 * @author oyzh
 * @since 2025-03-07
 */
public class FXChooser extends FileChooserOption {

    /**
     * 是否启用新式选择器（默认启用，可通过该开关回退到原生实现）
     */
    public static boolean enableNewStyle = true;

    /**
     * 默认父窗口，显示方法显式传入的窗口优先
     */
    private Window owner;

    /**
     * 构造文件模式选择器
     */
    public FXChooser() {
        this(FileChooserMode.FILE);
    }

    /**
     * 构造指定模式的选择器
     *
     * @param mode 选择模式
     */
    public FXChooser(FileChooserMode mode) {
        super(mode);
    }

    /**
     * 由已有配置构造选择器
     *
     * @param option 配置，为空时按文件模式处理
     */
    public FXChooser(FileChooserOption option) {
        this(option == null ? FileChooserMode.FILE : option.getMode());
        if (option != null) {
            this.setMultiple(option.isMultiple());
            this.setExclusive(option.isExclusive());
            this.setFilters(option.getFilters());
            this.setInitialDirectory(option.getInitialDirectory());
            this.setInitialFileName(option.getInitialFileName());
            this.setTitle(option.getTitle());
            this.setConfirmText(option.getConfirmText());
            this.setShowHidden(option.isShowHidden());
            this.setListUnmatched(option.isListUnmatched());
            this.setRememberDirectory(option.isRememberDirectory());
            this.setSave(option.isSave());
            this.setView(option.getView());
        }
    }

    @Override
    public FXChooser setMode(FileChooserMode mode) {
        super.setMode(mode);
        return this;
    }

    @Override
    public FXChooser setMultiple(boolean multiple) {
        super.setMultiple(multiple);
        return this;
    }

    @Override
    public FXChooser setExclusive(boolean exclusive) {
        super.setExclusive(exclusive);
        return this;
    }

    @Override
    public FXChooser setFilters(List<FileExtensionFilter> filters) {
        super.setFilters(filters);
        return this;
    }

    @Override
    public FXChooser setInitialDirectory(File initialDirectory) {
        super.setInitialDirectory(initialDirectory);
        return this;
    }

    @Override
    public FXChooser setInitialDirectory(String initialDirectory) {
        super.setInitialDirectory(initialDirectory);
        return this;
    }

    @Override
    public FXChooser setInitialFileName(String initialFileName) {
        super.setInitialFileName(initialFileName);
        return this;
    }

    @Override
    public FXChooser setTitle(String title) {
        super.setTitle(title);
        return this;
    }

    @Override
    public FXChooser setConfirmText(String confirmText) {
        super.setConfirmText(confirmText);
        return this;
    }

    @Override
    public FXChooser setShowHidden(boolean showHidden) {
        super.setShowHidden(showHidden);
        return this;
    }

    @Override
    public FXChooser setListUnmatched(boolean listUnmatched) {
        super.setListUnmatched(listUnmatched);
        return this;
    }

    @Override
    public FXChooser setRememberDirectory(boolean rememberDirectory) {
        super.setRememberDirectory(rememberDirectory);
        return this;
    }

    @Override
    public FXChooser setSave(boolean save) {
        super.setSave(save);
        return this;
    }

    @Override
    public FXChooser setView(FileChooserView view) {
        super.setView(view);
        return this;
    }

    @Override
    public FXChooser addFilter(FileExtensionFilter filter) {
        super.addFilter(filter);
        return this;
    }

    @Override
    public FXChooser addFilter(String desc, String... extensions) {
        super.addFilter(desc, extensions);
        return this;
    }

    /**
     * 设置标题（旧选择器别名）
     *
     * @param title 标题
     * @return 当前选择器
     */
    public FXChooser title(String title) {
        return this.setTitle(title);
    }

    /**
     * 设置初始化目录（旧选择器别名）
     *
     * @param initDir 初始目录
     * @return 当前选择器
     */
    public FXChooser initDir(String initDir) {
        return this.setInitialDirectory(initDir);
    }

    /**
     * 设置初始化目录（旧选择器别名）
     *
     * @param initDir 初始目录
     * @return 当前选择器
     */
    public FXChooser initDir(File initDir) {
        return this.setInitialDirectory(initDir);
    }

    /**
     * 设置初始文件名称（旧选择器别名）
     *
     * @param initialFileName 初始文件名称
     * @return 当前选择器
     */
    public FXChooser initialFileName(String initialFileName) {
        return this.setInitialFileName(initialFileName);
    }

    /**
     * 设置过滤器（旧选择器别名）
     *
     * @param filters 过滤器集合
     * @return 当前选择器
     */
    public FXChooser filters(List<FileExtensionFilter> filters) {
        return this.setFilters(filters);
    }

    /**
     * 批量添加过滤器
     *
     * @param filters 过滤器集合
     * @return 当前选择器
     */
    public FXChooser addFilters(List<FileExtensionFilter> filters) {
        if (filters != null) {
            for (FileExtensionFilter filter : filters) {
                this.addFilter(filter);
            }
        }
        return this;
    }

    /**
     * 设置默认父窗口
     *
     * @param owner 父窗口
     * @return 当前选择器
     */
    public FXChooser owner(Window owner) {
        this.owner = owner;
        return this;
    }

    /**
     * 获取默认父窗口
     *
     * @return 父窗口
     */
    public Window getOwner() {
        return this.owner;
    }

    /**
     * 显示打开文件对话框（单文件）
     *
     * @param owner 父窗口，为空时使用默认父窗口
     * @return 选中的文件，取消时返回 null
     */
    public File showOpenDialog(Window owner) {
        this.setSave(false);
        this.setMode(FileChooserMode.FILE);
        this.setMultiple(false);
        return this.showSingle(owner);
    }

    /**
     * 显示保存文件对话框
     *
     * @param owner 父窗口，为空时使用默认父窗口
     * @return 目标文件，取消时返回 null
     */
    public File showSaveDialog(Window owner) {
        this.setSave(true);
        return this.showSingle(owner);
    }

    /**
     * 显示打开多个文件对话框
     *
     * @param owner 父窗口，为空时使用默认父窗口
     * @return 选中的文件列表，取消时返回空列表
     */
    public List<File> showOpenMultipleDialog(Window owner) {
        this.setSave(false);
        this.setMode(FileChooserMode.FILE);
        this.setMultiple(true);
        return this.show(owner);
    }

    /**
     * 显示对话框（单结果，目录模式下返回目录）
     *
     * @param owner 父窗口，为空时使用默认父窗口
     * @return 选中的文件或目录，取消时返回 null
     */
    public File showDialog(Window owner) {
        return this.showSingle(owner);
    }

    /**
     * 显示对话框（多结果）
     *
     * @param owner 父窗口，为空时使用默认父窗口
     * @return 选中的文件或目录列表，取消时返回空列表
     */
    public List<File> showMultipleDialog(Window owner) {
        this.setMultiple(true);
        return this.show(owner);
    }

    /**
     * 显示对话框
     *
     * @param owner 父窗口，为空时使用默认父窗口
     * @return 选中的文件或目录列表，取消时返回空列表
     */
    public List<File> show(Window owner) {
        Window target = owner != null ? owner : this.owner;
        if (enableNewStyle || this.getMode() == FileChooserMode.MIXED) {
            // FXChooser 本身就是 FileChooserOption，新式实现直接接管全部属性
            return FilePicker.show(this, target);
        }
        return this.showLegacy(target);
    }

    /**
     * 显示对话框并返回单个结果
     *
     * @param owner 父窗口，为空时使用默认父窗口
     * @return 选中的文件或目录，取消时返回 null
     */
    public File showSingle(Window owner) {
        List<File> files = this.show(owner);
        return CollectionUtil.isEmpty(files) ? null : files.get(0);
    }

    /**
     * 原生实现（{@link #enableNewStyle} 为 false 时）
     *
     * @param owner 父窗口
     * @return 选中的文件或目录列表
     */
    private List<File> showLegacy(Window owner) {
        AtomicReference<List<File>> reference = new AtomicReference<>();
        FXUtil.runWait(() -> {
            Window window = StageManager.resolveDialogOwner(owner);
            if (this.getMode() == FileChooserMode.DIRECTORY) {
                DirectoryChooser chooser = new DirectoryChooser();
                if (this.getTitle() != null) {
                    chooser.setTitle(this.getTitle());
                }
                chooser.setInitialDirectory(this.resolveLegacyDirectory());
                File dir = chooser.showDialog(window);
                reference.set(dir == null ? List.of() : List.of(dir));
                return;
            }
            FileChooser chooser = new FileChooser();
            if (this.getTitle() != null) {
                chooser.setTitle(this.getTitle());
            }
            chooser.setInitialDirectory(this.resolveLegacyDirectory());
            if (this.getInitialFileName() != null) {
                chooser.setInitialFileName(this.getInitialFileName());
            }
            if (this.getFilters() != null) {
                for (FileExtensionFilter filter : this.getFilters()) {
                    if (filter == null || filter.getExtensions() == null || filter.getExtensions().isEmpty()) {
                        continue;
                    }
                    chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                            filter.getDesc() == null ? "" : filter.getDesc(), filter.getExtensions()));
                }
            }
            List<File> files;
            if (this.isMultiple()) {
                files = chooser.showOpenMultipleDialog(window);
            } else if (this.isSave()) {
                File file = chooser.showSaveDialog(window);
                files = file == null ? null : List.of(file);
            } else {
                File file = chooser.showOpenDialog(window);
                files = file == null ? null : List.of(file);
            }
            reference.set(files == null ? List.of() : new ArrayList<>(files));
        });
        return reference.get();
    }

    /**
     * 原生对话框的初始目录：优先使用配置目录，否则按模式回退
     *
     * @return 初始目录
     */
    private File resolveLegacyDirectory() {
        File dir = this.getInitialDirectory();
        if (dir != null && dir.exists() && dir.isDirectory()) {
            return dir;
        }
        if (this.getMode() == FileChooserMode.DIRECTORY) {
            return FXChooserHelper.HOME_DIR;
        }
        return new File(FXChooserHelper.getDesktopDirectory());
    }
}

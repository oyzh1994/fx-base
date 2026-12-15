package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.file.FileUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件选择器配置
 * <p>
 * 用于描述文件选择器的行为：选择模式（文件/目录/混合）、是否多选、是否排斥（混合模式下的互斥）、
 * 扩展名过滤器、初始目录、是否显示隐藏项等。
 * <p>
 * 排斥模式（{@link #setExclusive(boolean)}）仅在混合模式下生效：
 * 一旦选中了文件则不能再选中目录，选中了目录则不能再选中文件，二者互斥。
 * <p>
 * 保存模式（{@link #setSave(boolean)}）用于另存为场景：只允许指定单个文件，确定时返回目标路径，
 * 目标已存在时先请求确认覆盖，内容由调用方写入。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FileChooserOption {

    /**
     * 选择模式，默认文件模式
     */
    private FileChooserMode mode = FileChooserMode.FILE;

    /**
     * 是否多选，默认否
     */
    private boolean multiple;

    /**
     * 是否排斥（仅混合模式生效）
     */
    private boolean exclusive;

    /**
     * 扩展名过滤器集合，为空表示不过滤
     */
    private List<FileExtensionFilter> filters = new ArrayList<>();

    /**
     * 初始目录
     */
    private File initialDirectory;

    /**
     * 初始文件名称
     */
    private String initialFileName;

    /**
     * 标题，为空时按模式取默认标题
     */
    private String title;

    /**
     * 确定按钮文本，为空时取默认文本
     */
    private String confirmText;

    /**
     * 是否显示隐藏项，默认否
     */
    private boolean showHidden;

    /**
     * 是否保留扩展名不匹配的条目，默认否
     * <p>
     * 默认为 false 时，指定扩展名过滤器后列表只展示匹配扩展名的文件及全部目录（进入子目录同样按过滤器过滤文件）；
     * 置为 true 时禁用非目标扩展名过滤，列表仍展示目录下的全部文件，不匹配过滤器的条目不隐藏而是置灰且不可选中，
     * 与系统文件选择器的表现保持一致。
     */
    private boolean listUnmatched = false;

    /**
     * 是否记住上次访问的目录，默认是
     */
    private boolean rememberDirectory = true;

    /**
     * 是否为保存模式，默认否
     */
    private boolean save;

    /**
     * 内容视图，默认列表
     */
    private FileChooserView view = FileChooserView.LIST;

    /**
     * 构造文件选择器配置
     */
    public FileChooserOption() {
    }

    /**
     * 构造文件选择器配置
     *
     * @param mode 选择模式
     */
    public FileChooserOption(FileChooserMode mode) {
        this.mode = mode == null ? FileChooserMode.FILE : mode;
    }

    /**
     * 获取选择模式
     *
     * @return 选择模式
     */
    public FileChooserMode getMode() {
        return mode;
    }

    /**
     * 设置选择模式
     *
     * @param mode 选择模式
     * @return 当前配置
     */
    public FileChooserOption setMode(FileChooserMode mode) {
        this.mode = mode == null ? FileChooserMode.FILE : mode;
        return this;
    }

    /**
     * 是否多选
     *
     * @return 结果
     */
    public boolean isMultiple() {
        return multiple;
    }

    /**
     * 设置是否多选
     *
     * @param multiple 是否多选
     * @return 当前配置
     */
    public FileChooserOption setMultiple(boolean multiple) {
        this.multiple = multiple;
        return this;
    }

    /**
     * 是否排斥（仅混合模式生效）
     *
     * @return 结果
     */
    public boolean isExclusive() {
        return exclusive && this.mode != null && this.mode.isMixed();
    }

    /**
     * 设置是否排斥，只有混合模式下才有实际意义
     *
     * @param exclusive 是否排斥
     * @return 当前配置
     */
    public FileChooserOption setExclusive(boolean exclusive) {
        this.exclusive = exclusive;
        return this;
    }

    /**
     * 获取扩展名过滤器集合
     *
     * @return 扩展名过滤器集合
     */
    public List<FileExtensionFilter> getFilters() {
        return filters;
    }

    /**
     * 设置扩展名过滤器集合
     *
     * @param filters 扩展名过滤器集合
     * @return 当前配置
     */
    public FileChooserOption setFilters(List<FileExtensionFilter> filters) {
        this.filters = filters == null ? new ArrayList<>() : filters;
        return this;
    }

    /**
     * 添加扩展名过滤器
     *
     * @param filter 扩展名过滤器
     * @return 当前配置
     */
    public FileChooserOption addFilter(FileExtensionFilter filter) {
        if (filter != null) {
            this.filters.add(filter);
        }
        return this;
    }

    /**
     * 添加扩展名过滤器
     *
     * @param desc       描述
     * @param extensions 扩展名
     * @return 当前配置
     */
    public FileChooserOption addFilter(String desc, String... extensions) {
        return this.addFilter(new FileExtensionFilter(desc, extensions));
    }

    /**
     * 获取初始目录
     *
     * @return 初始目录
     */
    public File getInitialDirectory() {
        return initialDirectory;
    }

    /**
     * 设置初始目录
     *
     * @param initialDirectory 初始目录
     * @return 当前配置
     */
    public FileChooserOption setInitialDirectory(File initialDirectory) {
        this.initialDirectory = initialDirectory;
        return this;
    }

    /**
     * 设置初始目录
     *
     * @param initialDirectory 初始目录
     * @return 当前配置
     */
    public FileChooserOption setInitialDirectory(String initialDirectory) {
        if (initialDirectory != null && !initialDirectory.isBlank()) {
            this.initialDirectory = new File(initialDirectory);
        }
        return this;
    }

    /**
     * 获取初始文件名称
     *
     * @return 初始文件名称
     */
    public String getInitialFileName() {
        return initialFileName;
    }

    /**
     * 设置初始文件名称
     *
     * @param initialFileName 初始文件名称
     * @return 当前配置
     */
    public FileChooserOption setInitialFileName(String initialFileName) {
        this.initialFileName = initialFileName;
        return this;
    }

    /**
     * 获取标题
     *
     * @return 标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置标题
     *
     * @param title 标题
     * @return 当前配置
     */
    public FileChooserOption setTitle(String title) {
        this.title = title;
        return this;
    }

    /**
     * 获取确定按钮文本
     *
     * @return 确定按钮文本
     */
    public String getConfirmText() {
        return confirmText;
    }

    /**
     * 设置确定按钮文本
     *
     * @param confirmText 确定按钮文本
     * @return 当前配置
     */
    public FileChooserOption setConfirmText(String confirmText) {
        this.confirmText = confirmText;
        return this;
    }

    /**
     * 是否显示隐藏项
     *
     * @return 结果
     */
    public boolean isShowHidden() {
        return showHidden;
    }

    /**
     * 设置是否显示隐藏项
     *
     * @param showHidden 是否显示隐藏项
     * @return 当前配置
     */
    public FileChooserOption setShowHidden(boolean showHidden) {
        this.showHidden = showHidden;
        return this;
    }

    /**
     * 是否保留扩展名不匹配的条目
     *
     * @return 结果
     */
    public boolean isListUnmatched() {
        return listUnmatched;
    }

    /**
     * 设置是否保留扩展名不匹配的条目
     * <p>
     * 默认为 false，直接过滤掉不匹配的条目，只展示匹配扩展名的文件及全部目录；
     * 置为 true 时禁用非目标扩展名过滤，不匹配的条目仍显示在列表中，只是置灰且不可选中（与系统文件选择器一致）。
     *
     * @param listUnmatched 是否保留不匹配条目
     * @return 当前配置
     */
    public FileChooserOption setListUnmatched(boolean listUnmatched) {
        this.listUnmatched = listUnmatched;
        return this;
    }

    /**
     * 是否记住上次访问的目录
     *
     * @return 结果
     */
    public boolean isRememberDirectory() {
        return rememberDirectory;
    }

    /**
     * 设置是否记住上次访问的目录
     *
     * @param rememberDirectory 是否记住上次访问的目录
     * @return 当前配置
     */
    public FileChooserOption setRememberDirectory(boolean rememberDirectory) {
        this.rememberDirectory = rememberDirectory;
        return this;
    }

    /**
     * 获取有效的初始目录，若初始目录不可用，则回退到桌面临时目录、用户主目录
     *
     * @return 有效的初始目录
     */
    public File resolveInitialDirectory() {
        File dir = this.initialDirectory;
        if (dir != null && FileUtil.exists(dir) && FileUtil.isDirectory(dir)) {
            return dir;
        }
        return new File(FXChooserHelper.HOME_DIR.getPath());
    }

    /**
     * 是否为保存模式
     * <p>
     * 保存模式下只允许指定文件，不支持多选与排斥；确定时返回目标文件（可以不存在），
     * 由调用方负责写入内容。若目标文件已存在，选择器会先请求确认覆盖。
     *
     * @return 结果
     */
    public boolean isSave() {
        return save;
    }

    /**
     * 设置是否为保存模式
     * <p>
     * 开启后强制为文件模式且单选，其它与之冲突的参数会被忽略。
     *
     * @param save 是否为保存模式
     * @return 当前配置
     */
    public FileChooserOption setSave(boolean save) {
        this.save = save;
        if (save) {
            this.mode = FileChooserMode.FILE;
            this.multiple = false;
            this.exclusive = false;
        }
        return this;
    }

    /**
     * 获取内容视图
     *
     * @return 内容视图
     */
    public FileChooserView getView() {
        return view;
    }

    /**
     * 设置内容视图
     *
     * @param view 内容视图，为空时回退到列表视图
     * @return 当前配置
     */
    public FileChooserOption setView(FileChooserView view) {
        this.view = view == null ? FileChooserView.LIST : view;
        return this;
    }
}

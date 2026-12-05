package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.window.StageManager;
import cn.oyzh.i18n.I18nHelper;
import javafx.stage.Window;

import javax.swing.filechooser.FileSystemView;
import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * 统一文件选择器入口
 * <p>
 * 合并原 {@code FXChooser} 的静态属性/过滤器工厂、{@code FileChooserHelper} 的文件选择入口、
 * {@code DirChooserHelper} 的目录选择入口，并补齐混合选择、保存模式等新式选择器的能力。
 * 所有方法内部统一构造 {@link FXChooser}，由它根据 {@link FXChooser#enableNewStyle} 决定
 * 使用新式实现还是 JavaFX 原生实现。
 *
 * @author oyzh
 * @since 2025-03-07
 */
public final class FXChooserHelper {

    /**
     * 私有构造，禁止实例化
     */
    private FXChooserHelper() {
    }

    /**
     * 主目录
     */
    public static final File HOME_DIR = FileSystemView.getFileSystemView().getHomeDirectory();

    // ------------------------------------------------------------------
    // 过滤器（原 FXChooser 静态方法）
    // ------------------------------------------------------------------

    /**
     * 获取类型过滤器
     *
     * @param type 类型
     * @return 类型过滤器
     */
    public static FileExtensionFilter extensionFilter(String type) {
        if (StringUtil.equalsAnyIgnoreCase("sql", type)) {
            return sqlExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("txt", type)) {
            return txtExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("json", type)) {
            return jsonExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("xml", type)) {
            return xmlExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("csv", type)) {
            return csvExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("html", type)) {
            return htmlExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("xls", type)) {
            return xlsExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("xlsx", type)) {
            return xlsxExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("excel", type)) {
            return excelExtensionFilter();
        }
        if (StringUtil.equalsAnyIgnoreCase("js", type)) {
            return jsExtensionFilter();
        }
        return allExtensionFilter();
    }

    /**
     * 获取js类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter jsExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.jsType(), "*.js");
    }

    /**
     * 获取sql类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter sqlExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.sqlType(), "*.sql");
    }

    /**
     * 获取txt类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter txtExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.txtType(), "*.txt");
    }

    /**
     * 获取xml类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter xmlExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.xmlType(), "*.xml");
    }

    /**
     * 获取csv类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter csvExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.csvType(), "*.csv");
    }

    /**
     * 获取html类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter htmlExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.htmlType(), "*.html");
    }

    /**
     * 获取xls类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter xlsExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.xlsType(), "*.xls");
    }

    /**
     * 获取xlsx类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter xlsxExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.xlsxType(), "*.xlsx");
    }

    /**
     * 获取excel类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter excelExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.excelType(), "*.xls", "*.xlsx");
    }

    /**
     * 获取word类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter wordExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.wordType(), "*.doc", "*.docx");
    }

    /**
     * 获取全部类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter allExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.allType(), "*.*");
    }

    /**
     * 获取json类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter jsonExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.jsonType(), "*.json");
    }

    /**
     * 获取png类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter pngExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.pngType(), "*.png");
    }

    /**
     * 获取jpg类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter jpgExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.jpgType(), "*.jpg");
    }

    /**
     * 获取jpeg类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter jpegExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.jpegType(), "*.jpeg");
    }

    /**
     * 获取gif类型过滤器
     *
     * @return 类型过滤器
     */
    public static FileExtensionFilter gifExtensionFilter() {
        return new FileExtensionFilter(I18nHelper.gifType(), "*.gif");
    }

    /**
     * 创建指定类型的文件过滤器
     *
     * @param type 类型
     * @return 类型过滤器
     */
    public static FileExtensionFilter newExtensionFilter(String type) {
        return new FileExtensionFilter(type, "*." + type);
    }

    // ------------------------------------------------------------------
    // 常用目录（原 FXChooser 静态方法）
    // ------------------------------------------------------------------

    /**
     * 获取下载路径
     *
     * @return 结果
     */
    public static String getDownloadDirectory() {
        File file = new File(SystemUtil.userHome(), "Downloads");
        if (!file.exists() || !file.isDirectory()) {
            file = new File(SystemUtil.userHome(), "下载");
        }
        if (file.exists() && file.isDirectory()) {
            return file.getPath();
        }
        return HOME_DIR.getPath();
    }

    /**
     * 获取桌面路径
     *
     * @return 结果
     */
    public static String getDesktopDirectory() {
        if (!OSUtil.isWindows()) {
            String userHome = SystemUtil.userHome();
            File file = new File(userHome, "Desktop");
            if (!file.exists() || !file.isDirectory()) {
                file = new File(userHome, "桌面");
            }
            if (file.exists() && file.isDirectory()) {
                return file.getPath();
            }
        }
        return HOME_DIR.getPath();
    }

    /**
     * 获取文档路径
     *
     * @return 结果
     */
    public static String getDocumentDirectory() {
        File file = new File(SystemUtil.userHome(), "Documents");
        if (!file.exists() || !file.isDirectory()) {
            file = new File(SystemUtil.userHome(), "文档");
        }
        if (file.exists() && file.isDirectory()) {
            return file.getPath();
        }
        return HOME_DIR.getPath();
    }

    // ------------------------------------------------------------------
    // 新式选择器入口（对齐 FileChooserOption）
    // ------------------------------------------------------------------

    /**
     * 按配置显示选择器
     *
     * @param option 配置
     * @param owner  父窗口
     * @return 选中的文件或目录列表，取消时返回空列表
     */
    public static List<File> show(FileChooserOption option, Window owner) {
        return new FXChooser(option).show(owner);
    }

    /**
     * 按配置显示选择器并返回单个结果
     *
     * @param option 配置
     * @param owner  父窗口
     * @return 选中的文件或目录，取消时返回 null
     */
    public static File showSingle(FileChooserOption option, Window owner) {
        return new FXChooser(option).showSingle(owner);
    }

    /**
     * 以保存模式显示选择器
     *
     * @param option 配置
     * @param owner  父窗口
     * @return 目标文件，取消时返回 null
     */
    public static File save(FileChooserOption option, Window owner) {
        FXChooser chooser = new FXChooser(option);
        chooser.setSave(true);
        return chooser.showSaveDialog(owner);
    }

    /**
     * 选择单个文件
     *
     * @param owner   父窗口
     * @param title   标题
     * @param filters 过滤器
     * @return 文件，取消时返回 null
     */
    public static File chooseFile(Window owner, String title, FileExtensionFilter... filters) {
        return fileChooser(title, null, filters == null ? List.of() : Arrays.asList(filters))
                .showOpenDialog(owner);
    }

    /**
     * 选择多个文件
     *
     * @param owner   父窗口
     * @param title   标题
     * @param filters 过滤器
     * @return 文件列表，取消时返回空列表
     */
    public static List<File> chooseFiles(Window owner, String title, List<FileExtensionFilter> filters) {
        return fileChooser(title, null, filters).showOpenMultipleDialog(owner);
    }

    /**
     * 选择单个目录
     *
     * @param owner  父窗口
     * @param title  标题
     * @param initDir 初始目录
     * @return 目录，取消时返回 null
     */
    public static File chooseDirectory(Window owner, String title, String initDir) {
        return directoryChooser(title, initDir).showDialog(owner);
    }

    /**
     * 选择多个目录
     *
     * @param owner   父窗口
     * @param title   标题
     * @param initDir 初始目录
     * @return 目录列表，取消时返回空列表
     */
    public static List<File> chooseDirectories(Window owner, String title, String initDir) {
        return directoryChooser(title, initDir).showMultipleDialog(owner);
    }

    /**
     * 混合选择文件与目录
     *
     * @param owner     父窗口
     * @param title     标题
     * @param multiple  是否多选
     * @param exclusive 是否排斥（文件与目录互斥）
     * @param filters   扩展名过滤器
     * @return 文件列表，取消时返回空列表
     */
    public static List<File> chooseMixed(Window owner, String title, boolean multiple,
                                         boolean exclusive, List<FileExtensionFilter> filters) {
        FXChooser chooser = new FXChooser(FileChooserMode.MIXED)
                .setTitle(title)
                .setMultiple(multiple)
                .setExclusive(exclusive)
                .setFilters(filters);
        return chooser.show(owner);
    }

    // ------------------------------------------------------------------
    // 文件选择入口（原 FileChooserHelper）
    // ------------------------------------------------------------------

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param desc         描述
     * @param extension    扩展名
     * @return 文件
     */
    public static File save(String title, String initFileName, String desc, String extension) {
        return save(title, initFileName, List.of(new FileExtensionFilter(desc, extension)),
                StageManager.getFrontWindow());
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param filter       过滤器
     * @return 文件
     */
    public static File save(String title, String initFileName, FileExtensionFilter filter) {
        return save(title, initFileName, List.of(filter), StageManager.getFrontWindow());
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param filters      过滤器
     * @return 文件
     */
    public static File save(String title, String initFileName, FileExtensionFilter... filters) {
        return save(title, initFileName, filters == null ? List.of() : Arrays.asList(filters),
                StageManager.getFrontWindow());
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param filters      过滤器
     * @return 文件
     */
    public static File save(String title, String initFileName, List<FileExtensionFilter> filters) {
        return save(title, initFileName, filters, StageManager.getFrontWindow());
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param filter       过滤器
     * @param owner        父窗口
     * @return 文件
     */
    public static File save(String title, String initFileName, FileExtensionFilter filter, Window owner) {
        return save(title, initFileName, List.of(filter), owner);
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param filters      过滤器
     * @param owner        父窗口
     * @return 文件
     */
    public static File save(String title, String initFileName, List<FileExtensionFilter> filters, Window owner) {
        return fileChooser(title, initFileName, filters).showSaveDialog(owner);
    }

    /**
     * 选择文件
     *
     * @param title     标题
     * @param desc      描述
     * @param extension 扩展名
     * @return 文件
     */
    public static File choose(String title, String desc, String extension) {
        return choose(title, List.of(new FileExtensionFilter(desc, extension)), StageManager.getFrontWindow());
    }

    /**
     * 选择文件
     *
     * @param title  标题
     * @param filter 过滤器
     * @return 文件
     */
    public static File choose(String title, FileExtensionFilter filter) {
        return choose(title, List.of(filter), StageManager.getFrontWindow());
    }

    /**
     * 选择文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @return 文件
     */
    public static File choose(String title, FileExtensionFilter... filters) {
        return choose(title, filters == null ? List.of() : Arrays.asList(filters), StageManager.getFrontWindow());
    }

    /**
     * 选择文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @return 文件
     */
    public static File choose(String title, List<FileExtensionFilter> filters) {
        return choose(title, filters, StageManager.getFrontWindow());
    }

    /**
     * 选择文件
     *
     * @param title 标题
     * @param owner 父窗口
     * @return 文件
     */
    public static File choose(String title, Window owner) {
        return choose(title, List.of(), owner);
    }

    /**
     * 选择文件
     *
     * @param title  标题
     * @param filter 过滤器
     * @param owner  父窗口
     * @return 文件
     */
    public static File choose(String title, FileExtensionFilter filter, Window owner) {
        return choose(title, List.of(filter), owner);
    }

    /**
     * 选择文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @param owner   父窗口
     * @return 文件
     */
    public static File choose(String title, List<FileExtensionFilter> filters, Window owner) {
        return fileChooser(title, null, filters).showOpenDialog(owner);
    }

    /**
     * 选择多个文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @return 文件列表
     */
    public static List<File> chooseMultiple(String title, FileExtensionFilter... filters) {
        return chooseMultiple(title, filters == null ? List.of() : Arrays.asList(filters), null);
    }

    /**
     * 选择多个文件
     *
     * @param title  标题
     * @param filter 过滤器
     * @param owner  父窗口
     * @return 文件列表
     */
    public static List<File> chooseMultiple(String title, FileExtensionFilter filter, Window owner) {
        return chooseMultiple(title, List.of(filter), owner);
    }

    /**
     * 选择多个文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @param owner   父窗口
     * @return 文件列表
     */
    public static List<File> chooseMultiple(String title, List<FileExtensionFilter> filters, Window owner) {
        return fileChooser(title, null, filters).showOpenMultipleDialog(owner);
    }

    // ------------------------------------------------------------------
    // 目录选择入口（原 DirChooserHelper）
    // ------------------------------------------------------------------

    /**
     * 选择文件夹
     *
     * @param title 标题
     * @return 文件夹
     */
    public static File choose(String title) {
        return choose(title, (String) null, StageManager.getFrontWindow());
    }

    /**
     * 选择下载文件夹
     *
     * @param title 标题
     * @return 文件夹
     */
    public static File chooseDownload(String title) {
        return choose(title, getDownloadDirectory(), StageManager.getFrontWindow());
    }

    /**
     * 选择桌面文件夹
     *
     * @param title 标题
     * @return 文件夹
     */
    public static File chooseDesktop(String title) {
        return choose(title, getDesktopDirectory(), StageManager.getFrontWindow());
    }

    /**
     * 选择文件夹
     *
     * @param title   标题
     * @param initDir 初始目录
     * @param owner   父窗口
     * @return 文件夹
     */
    public static File choose(String title, String initDir, Window owner) {
        return directoryChooser(title, initDir).showDialog(owner);
    }

    /**
     * 选择文件夹（显式指定父窗口）
     *
     * @param title 标题
     * @param owner 父窗口
     * @return 文件夹
     */
    public static File chooseFolder(String title, Window owner) {
        return choose(title, (String) null, owner);
    }

    /**
     * 构造文件模式选择器
     *
     * @param title           标题
     * @param initialFileName 初始文件名称
     * @param filters         过滤器
     * @return 选择器
     */
    private static FXChooser fileChooser(String title, String initialFileName, List<FileExtensionFilter> filters) {
        return new FXChooser(FileChooserMode.FILE)
                .setTitle(title)
                .setInitialFileName(initialFileName)
                .setFilters(filters);
    }

    /**
     * 构造目录模式选择器
     *
     * @param title   标题
     * @param initDir 初始目录
     * @return 选择器
     */
    private static FXChooser directoryChooser(String title, String initDir) {
        return new FXChooser(FileChooserMode.DIRECTORY)
                .setTitle(title)
                .setInitialDirectory(initDir);
    }
}

package cn.oyzh.fx.plus.chooser;

import javafx.stage.Window;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * 文件选择器（兼容层）
 * <p>
 * 已由 {@link FXChooserHelper} 统一替代，本类保留旧有 API 以兼容既有调用。
 *
 * @author oyzh
 * @since 2024-08-28
 * @deprecated 使用 {@link FXChooserHelper}
 */
@Deprecated
public final class FileChooserHelper {

    /**
     * 私有构造，禁止实例化
     */
    private FileChooserHelper() {
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param desc         描述
     * @param extension    扩展名
     * @return 文件
     */
    @Deprecated
    public static File save(String title, String initFileName, String desc, String extension) {
        return FXChooserHelper.save(title, initFileName, desc, extension);
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param filter       过滤器
     * @return 文件
     */
    @Deprecated
    public static File save(String title, String initFileName, FileExtensionFilter filter) {
        return FXChooserHelper.save(title, initFileName, filter);
    }

    /**
     * 保存文件
     *
     * @param title        标题
     * @param initFileName 初始文件名称
     * @param filters      过滤器
     * @return 文件
     */
    @Deprecated
    public static File save(String title, String initFileName, FileExtensionFilter... filters) {
        List<FileExtensionFilter> list = filters == null ? List.of() : Arrays.asList(filters);
        return FXChooserHelper.save(title, initFileName, list);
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
        return FXChooserHelper.save(title, initFileName, filter, owner);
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
        return FXChooserHelper.save(title, initFileName, filters, owner);
    }

    /**
     * 选择文件
     *
     * @param title     标题
     * @param desc      描述
     * @param extension 扩展名
     * @return 文件
     */
    @Deprecated
    public static File choose(String title, String desc, String extension) {
        return FXChooserHelper.choose(title, desc, extension);
    }

    /**
     * 选择文件
     *
     * @param title  标题
     * @param filter 过滤器
     * @return 文件
     */
    @Deprecated
    public static File choose(String title, FileExtensionFilter filter) {
        return FXChooserHelper.choose(title, filter);
    }

    /**
     * 选择文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @return 文件
     */
    @Deprecated
    public static File choose(String title, FileExtensionFilter... filters) {
        return FXChooserHelper.choose(title, filters);
    }

    /**
     * 选择文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @return 文件
     */
    @Deprecated
    public static File choose(String title, List<FileExtensionFilter> filters) {
        return FXChooserHelper.choose(title, filters);
    }

    /**
     * 选择文件
     *
     * @param title 标题
     * @param owner 父窗口
     * @return 文件
     */
    public static File choose(String title, Window owner) {
        return FXChooserHelper.choose(title, owner);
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
        return FXChooserHelper.choose(title, filter, owner);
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
        return FXChooserHelper.choose(title, filters, owner);
    }

    /**
     * 选择多个文件
     *
     * @param title   标题
     * @param filters 过滤器
     * @return 文件列表
     */
    @Deprecated
    public static List<File> chooseMultiple(String title, FileExtensionFilter... filters) {
        return FXChooserHelper.chooseMultiple(title, filters);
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
        return FXChooserHelper.chooseMultiple(title, filter, owner);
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
        return FXChooserHelper.chooseMultiple(title, filters, owner);
    }
}

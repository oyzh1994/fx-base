package cn.oyzh.fx.plus.chooser;

import cn.oyzh.i18n.I18nHelper;

/**
 * 文件选择器国际化辅助类
 * <p>
 * 文案全部来自 base-i18n 模块已声明的国际化资源：单字取自 base_i18n，组合词取自 base_compound，
 * 这里仅按选择器的语义做一层封装，便于选择器内部统一调用。
 *
 * @author oyzh
 * @since 2026-12-05
 */
final class FilePickerI18n {

    private FilePickerI18n() {
    }

    /**
     * 桌面
     */
    static String desktop() {
        return I18nHelper.desktop();
    }

    /**
     * 此电脑
     */
    static String computer() {
        return I18nHelper.computer();
    }

    /**
     * 选择目录标题
     */
    static String chooseDirectory() {
        return I18nHelper.chooseDir();
    }

    /**
     * 选择文件或目录标题
     */
    static String chooseMixed() {
        return I18nHelper.chooseFileOrDir();
    }

    /**
     * 空目录
     */
    static String emptyDirectory() {
        return I18nHelper.dirIsEmpty();
    }

    /**
     * 无匹配项
     */
    static String noMatched() {
        return I18nHelper.noMatched();
    }

    /**
     * 无法访问
     */
    static String cannotAccess() {
        return I18nHelper.canNotAccessDir();
    }

    /**
     * 未选择任何条目
     */
    static String noneSelected() {
        return I18nHelper.noneSelected();
    }

    /**
     * 已选择
     *
     * @param count 数量
     */
    static String selectedCount(int count) {
        return I18nHelper.statusSelected(count);
    }

    /**
     * 共
     *
     * @param count 数量
     */
    static String totalCount(int count) {
        return I18nHelper.statusTotal(count);
    }

    /**
     * 文件不可选
     */
    static String fileNotSelectable() {
        return I18nHelper.onlyCanSelectDir();
    }

    /**
     * 音乐
     */
    static String music() {
        return I18nHelper.music();
    }

    /**
     * 视频
     */
    static String video() {
        return I18nHelper.video();
    }

    /**
     * 图片
     */
    static String picture() {
        return I18nHelper.picture();
    }

    /**
     * iCloud 云盘
     */
    static String iCloudDrive() {
        return I18nHelper.iCloudDrive();
    }

    /**
     * 新建文件夹
     */
    static String newFolder() {
        return I18nHelper.newFolder();
    }

    /**
     * 新建文件
     */
    static String newFile() {
        return I18nHelper.newFile();
    }

    /**
     * 新建文件夹的默认名称
     */
    static String defaultFolderName() {
        return I18nHelper.newFolder();
    }

    /**
     * 新建文件的默认名称
     */
    static String defaultFileName() {
        return I18nHelper.newFile();
    }

    /**
     * 编辑路径
     */
    static String editPath() {
        return I18nHelper.editPath();
    }

    /**
     * 路径输入框提示
     */
    static String pathPrompt() {
        return I18nHelper.pathPrompt();
    }

    /**
     * 打开
     */
    static String open() {
        return I18nHelper.open();
    }

    /**
     * 选定
     */
    static String select() {
        return I18nHelper.select1();
    }

    /**
     * 重命名
     */
    static String rename() {
        return I18nHelper.rename();
    }

    /**
     * 删除
     */
    static String delete() {
        return I18nHelper.delete();
    }

    /**
     * 复制文件
     */
    static String copyFile() {
        return I18nHelper.copyFile();
    }

    /**
     * 复制文件地址
     */
    static String copyPath() {
        return I18nHelper.copyFilePath();
    }

    /**
     * 在文件夹中显示
     */
    static String reveal() {
        return I18nHelper.reveal();
    }

    /**
     * 用默认程序打开
     */
    static String openWith() {
        return I18nHelper.openWithDefault();
    }

    /**
     * 全选
     */
    static String selectAll() {
        return I18nHelper.selectAll();
    }

    /**
     * 操作失败
     */
    static String actionFailed() {
        return I18nHelper.actionNotSupport();
    }

    /**
     * 名称不合法
     */
    static String invalidName() {
        return I18nHelper.invalidName();
    }

    /**
     * 创建失败
     */
    static String createFailed() {
        return I18nHelper.createFailed();
    }

    /**
     * 重命名失败
     */
    static String renameFailed() {
        return I18nHelper.renameFailed();
    }

    /**
     * 删除失败
     *
     * @param count 失败数量
     */
    static String deleteFailed(int count) {
        return I18nHelper.deleteFailedCount(count);
    }

    /**
     * 无写入权限
     */
    static String cannotWrite() {
        return I18nHelper.canNotWrite();
    }

    /**
     * 保存模式下未输入文件名
     */
    static String needFileName() {
        return I18nHelper.pleaseInputFileName();
    }

    /**
     * 保存模式下目标文件已存在
     *
     * @param name 名称
     */
    static String overwriteConfirm(String name) {
        return I18nHelper.overwriteConfirm(name);
    }

    /**
     * 删除确认（单项）
     *
     * @param name 名称
     */
    static String deleteConfirm(String name) {
        return I18nHelper.deleteConfirm(name);
    }

    /**
     * 删除确认（多项）
     *
     * @param count 数量
     */
    static String deleteConfirmMultiple(int count) {
        return I18nHelper.deleteConfirmMultiple(count);
    }

    /**
     * 显示隐藏项
     */
    static String showHidden() {
        return I18nHelper.hiddenFile();
    }

    /**
     * 主目录
     */
    static String home() {
        return I18nHelper.home();
    }

    /**
     * 文档
     */
    static String document() {
        return I18nHelper.document();
    }

    /**
     * 下载
     */
    static String download() {
        return I18nHelper.download();
    }

    /**
     * 过滤器
     */
    static String filters() {
        return I18nHelper.filters();
    }

    /**
     * 上级
     */
    static String parent() {
        return I18nHelper.parent();
    }

    /**
     * 后退
     */
    static String back() {
        return I18nHelper.back();
    }

    /**
     * 前进
     */
    static String forward() {
        return I18nHelper.forward();
    }

    /**
     * 链接
     */
    static String link() {
        return I18nHelper.link();
    }

    /**
     * 分组名称
     *
     * @param group 分组
     * @return 名称
     */
    static String groupLabel(FileChooserUtil.FileGroup group) {
        if (group == null) {
            return "";
        }
        return switch (group) {
            case FOLDER -> I18nHelper.folder();
            case FILE -> I18nHelper.file();
            // 无扩展名归入「其他」，不再需要单独文案
            // case NO_EXTENSION -> I18nHelper.noExtension();
            case AUDIO -> I18nHelper.audio();
            case VIDEO -> I18nHelper.video();
            case DOCUMENT -> I18nHelper.document();
            case PROGRAM -> I18nHelper.program();
            case ARCHIVE -> I18nHelper.compressedFile();
            case OTHER -> I18nHelper.other();
            case TODAY -> I18nHelper.today();
            case YESTERDAY -> I18nHelper.yesterday();
            case THIS_WEEK -> I18nHelper.thisWeek();
            case LAST_MONTH -> I18nHelper.lastMonth();
            case EARLIER_THIS_YEAR -> I18nHelper.earlierThisYear();
            case LONG_AGO -> I18nHelper.longAgo();
            case TINY -> I18nHelper.tiny();
            case SMALL -> I18nHelper.small();
            case MEDIUM -> I18nHelper.medium();
            case LARGE -> I18nHelper.large();
            case HUGE -> I18nHelper.huge();
        };
    }

    /**
     * 分组键的显示名称
     *
     * @param mode 分组方式
     * @param key  分组键
     * @return 名称
     */
    static String groupKeyLabel(FileChooserUtil.FileGroupMode mode, String key) {
        if (key == null) {
            return "";
        }
        if (mode == FileChooserUtil.FileGroupMode.NAME) {
            return key;
        }
        try {
            return groupLabel(FileChooserUtil.FileGroup.valueOf(key));
        } catch (IllegalArgumentException ex) {
            return key;
        }
    }

    /**
     * 分组方式名称
     *
     * @param mode 分组方式
     * @return 名称
     */
    static String groupModeLabel(FileChooserUtil.FileGroupMode mode) {
        if (mode == FileChooserUtil.FileGroupMode.KIND) {
            return I18nHelper.category();
        }
        if (mode == FileChooserUtil.FileGroupMode.TYPE) {
            return I18nHelper.type();
        }
        if (mode == FileChooserUtil.FileGroupMode.TIME) {
            return I18nHelper.time();
        }
        if (mode == FileChooserUtil.FileGroupMode.SIZE) {
            return I18nHelper.size();
        }
        if (mode == FileChooserUtil.FileGroupMode.NAME) {
            return I18nHelper.initial();
        }
        return I18nHelper.noGroup();
    }
}

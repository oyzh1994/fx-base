package cn.oyzh.fx.plus.chooser;

import javafx.stage.Window;

import java.io.File;

/**
 * 文件夹选择器（兼容层）
 * <p>
 * 已由 {@link FXChooserHelper} 统一替代，本类保留旧有 API 以兼容既有调用。
 *
 * @author oyzh
 * @since 2025-03-07
 * @deprecated 使用 {@link FXChooserHelper}
 */
@Deprecated
public final class DirChooserHelper {

    /**
     * 私有构造，禁止实例化
     */
    private DirChooserHelper() {
    }

    /**
     * 选择文件夹
     *
     * @param title 标题
     * @return 文件夹
     */
    public static File choose(String title) {
        return FXChooserHelper.choose(title);
    }

    /**
     * 选择下载文件夹
     *
     * @param title 标题
     * @return 文件夹
     */
    public static File chooseDownload(String title) {
        return FXChooserHelper.chooseDownload(title);
    }

    /**
     * 选择桌面文件夹
     *
     * @param title 标题
     * @return 文件夹
     */
    public static File chooseDesktop(String title) {
        return FXChooserHelper.chooseDesktop(title);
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
        return FXChooserHelper.choose(title, initDir, owner);
    }
}

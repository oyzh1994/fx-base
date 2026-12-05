package cn.oyzh.fx.plus.chooser;

import javafx.stage.DirectoryChooser;

import java.io.File;

/**
 * 目录选择器（兼容层）
 * <p>
 * 已由 {@link FXChooser} 统一替代，本类保留旧有 API 以兼容既有调用，
 * 新代码请直接使用 {@link FXChooserHelper}。
 *
 * @author oyzh
 * @since 2025-03-07
 * @deprecated 使用 {@link FXChooser} 或 {@link FXChooserHelper}
 */
@Deprecated
public class FXDirChooser extends FXChooser {

    /**
     * 构造目录选择器
     */
    public FXDirChooser() {
        super(FileChooserMode.DIRECTORY);
    }

    /**
     * 构建原生目录选择器（仅供旧式实现使用）
     *
     * @return 目录选择器
     */
    public DirectoryChooser chooser() {
        DirectoryChooser chooser = new DirectoryChooser();
        if (this.getTitle() != null) {
            chooser.setTitle(this.getTitle());
        }
        File dir = this.getInitialDirectory();
        chooser.setInitialDirectory(dir != null && dir.exists() && dir.isDirectory()
                ? dir : FXChooserHelper.HOME_DIR);
        return chooser;
    }
}

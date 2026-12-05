package cn.oyzh.fx.plus.chooser;

import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * 文件选择器（兼容层）
 * <p>
 * 已由 {@link FXChooser} 统一替代，本类保留旧有 API 以兼容既有调用，
 * 新代码请直接使用 {@link FXChooserHelper}。
 *
 * @author oyzh
 * @since 2024-08-28
 * @deprecated 使用 {@link FXChooser} 或 {@link FXChooserHelper}
 */
@Deprecated
public class FXFileChooser extends FXChooser {

    /**
     * 构造文件选择器
     */
    public FXFileChooser() {
        super(FileChooserMode.FILE);
    }

    /**
     * 构建原生文件选择器（仅供旧式实现使用）
     *
     * @return 文件选择器
     */
    public FileChooser chooser() {
        FileChooser chooser = new FileChooser();
        if (this.getTitle() != null) {
            chooser.setTitle(this.getTitle());
        }
        File dir = this.getInitialDirectory();
        chooser.setInitialDirectory(dir != null && dir.exists() && dir.isDirectory()
                ? dir : new File(FXChooserHelper.getDesktopDirectory()));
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
        return chooser;
    }
}

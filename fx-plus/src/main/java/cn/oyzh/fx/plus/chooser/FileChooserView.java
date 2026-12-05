package cn.oyzh.fx.plus.chooser;

/**
 * 文件选择器内容视图
 * <p>
 * 列表视图展示名称、大小、类型、修改时间等多列信息；网格视图以图标为主，适合快速浏览图片等文件。
 * 两种视图共享同一份条目与选中状态，可在选择器工具栏中随时切换。
 *
 * @author oyzh
 * @since 2026-12-06
 */
public enum FileChooserView {

    /**
     * 列表视图（默认）
     */
    LIST,

    /**
     * 网格视图
     */
    GRID
}

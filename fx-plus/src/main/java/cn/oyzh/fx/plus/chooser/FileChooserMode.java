package cn.oyzh.fx.plus.chooser;

/**
 * 文件选择器模式
 * <p>
 * 用于描述选择器允许选择的对象类型，与原生文件对话框不同，本模式支持文件与目录的混合选择。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public enum FileChooserMode {

    /**
     * 文件模式，只能选择文件
     */
    FILE("file", true, false),

    /**
     * 目录模式，只能选择目录
     */
    DIRECTORY("directory", false, true),

    /**
     * 混合模式，文件与目录都可以选择
     */
    MIXED("mixed", true, true);

    /**
     * 键，用于区分不同模式的记忆目录
     */
    private final String key;

    /**
     * 是否允许选择文件
     */
    private final boolean fileSelectable;

    /**
     * 是否允许选择目录
     */
    private final boolean directorySelectable;

    FileChooserMode(String key, boolean fileSelectable, boolean directorySelectable) {
        this.key = key;
        this.fileSelectable = fileSelectable;
        this.directorySelectable = directorySelectable;
    }

    /**
     * 获取键
     *
     * @return 键
     */
    public String getKey() {
        return key;
    }

    /**
     * 是否允许选择文件
     *
     * @return 结果
     */
    public boolean isFileSelectable() {
        return fileSelectable;
    }

    /**
     * 是否允许选择目录
     *
     * @return 结果
     */
    public boolean isDirectorySelectable() {
        return directorySelectable;
    }

    /**
     * 是否混合模式
     *
     * @return 结果
     */
    public boolean isMixed() {
        return this == MIXED;
    }
}

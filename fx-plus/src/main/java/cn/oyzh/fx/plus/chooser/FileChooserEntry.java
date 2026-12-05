package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.date.DateUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.i18n.I18nHelper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Locale;

/**
 * 文件选择器条目
 * <p>
 * 包装一个 {@link File}，并在构造时一次性读取所需属性（类型、大小、修改时间、是否隐藏、是否符号链接），
 * 避免在表格渲染时反复进行磁盘 IO，保证大数据量目录下的流畅度。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FileChooserEntry {

    /**
     * 文件，分组标题行为空
     */
    private final File file;

    /**
     * 是否为分组标题行
     */
    private final boolean groupHeader;

    /**
     * 分组名称
     */
    private final String groupLabel;

    /**
     * 名称
     */
    private final String name;

    /**
     * 是否目录
     */
    private final boolean directory;

    /**
     * 是否符号链接
     */
    private final boolean symbolicLink;

    /**
     * 是否隐藏
     */
    private final boolean hidden;

    /**
     * 大小（字节），目录为 0
     */
    private final long size;

    /**
     * 修改时间（毫秒）
     */
    private final long lastModified;

    private FileChooserEntry(File file) {
        this.file = file;
        this.groupHeader = false;
        this.groupLabel = null;
        this.name = file.getName();
        boolean dir = file.isDirectory();
        boolean link = false;
        // 以点开头的文件在类 Unix 系统上属于隐藏文件，Windows 上默认不隐藏，这里统一视为隐藏项，保证跨平台表现一致
        boolean hide = this.name != null && this.name.startsWith(".");
        long length = 0;
        long modified = 0;
        try {
            Path path = file.toPath();
            link = Files.isSymbolicLink(path);
            BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            modified = attributes.lastModifiedTime().toMillis();
            if (!dir) {
                length = attributes.size();
            }
        } catch (IOException | SecurityException ignored) {
            // 读取属性失败时保持默认值，不影响列表展示
        }
        if (!hide) {
            try {
                hide = file.isHidden();
            } catch (SecurityException ignored) {
                // 无权限查询隐藏属性时按非隐藏处理
            }
        }
        this.directory = dir;
        this.symbolicLink = link;
        this.hidden = hide;
        this.size = length;
        this.lastModified = modified;
    }

    /**
     * 构建文件条目
     *
     * @param file 文件
     * @return 文件条目，参数为空时返回 null
     */
    public static FileChooserEntry of(File file) {
        if (file == null) {
            return null;
        }
        return new FileChooserEntry(file);
    }

    /**
     * 构建分组标题条目
     *
     * @param label 分组名称
     * @return 分组标题条目
     */
    public static FileChooserEntry group(String label) {
        return new FileChooserEntry(label);
    }

    /**
     * 构建分组标题条目
     *
     * @param label 分组名称
     */
    private FileChooserEntry(String label) {
        this.file = null;
        this.groupHeader = true;
        this.groupLabel = label;
        this.name = label;
        this.directory = false;
        this.symbolicLink = false;
        this.hidden = false;
        this.size = 0;
        this.lastModified = 0;
    }

    /**
     * 是否为分组标题行
     *
     * @return 结果
     */
    public boolean isGroupHeader() {
        return groupHeader;
    }

    /**
     * 获取分组名称
     *
     * @return 分组名称，非标题行为空
     */
    public String getGroupLabel() {
        return groupLabel;
    }

    /**
     * 获取文件
     *
     * @return 文件
     */
    public File getFile() {
        return file;
    }

    /**
     * 获取名称
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 是否目录
     *
     * @return 结果
     */
    public boolean isDirectory() {
        return directory;
    }

    /**
     * 是否文件
     *
     * @return 结果
     */
    public boolean isFile() {
        return !directory;
    }

    /**
     * 是否符号链接
     *
     * @return 结果
     */
    public boolean isSymbolicLink() {
        return symbolicLink;
    }

    /**
     * 是否隐藏
     *
     * @return 结果
     */
    public boolean isHidden() {
        return hidden;
    }

    /**
     * 获取大小（字节）
     *
     * @return 大小
     */
    public long getSize() {
        return size;
    }

    /**
     * 获取修改时间
     *
     * @return 修改时间
     */
    public long getLastModified() {
        return lastModified;
    }

    /**
     * 获取扩展名（不含点，小写）
     *
     * @return 扩展名
     */
    public String getExtension() {
        if (this.directory || this.name == null) {
            return "";
        }
        int index = this.name.lastIndexOf('.');
        if (index <= 0 || index == this.name.length() - 1) {
            return "";
        }
        return this.name.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 获取大小文本
     *
     * @return 大小文本
     */
    public String getSizeText() {
        if (this.groupHeader || this.directory) {
            return "";
        }
        return FileChooserUtil.formatSize(this.size);
    }

    /**
     * 获取修改时间文本
     *
     * @return 修改时间文本
     */
    public String getLastModifiedText() {
        if (this.lastModified <= 0) {
            return "";
        }
        return DateUtil.format(this.lastModified, "yyyy-MM-dd HH:mm");
    }

    /**
     * 获取类型描述
     *
     * @return 类型描述
     */
    public String getTypeText() {
        if (this.groupHeader) {
            return "";
        }
        if (this.directory) {
            return I18nHelper.folder();
        }
        String extension = this.getExtension();
        if (StringUtil.isBlank(extension)) {
            return I18nHelper.file();
        }
        return extension.toUpperCase(Locale.ROOT) + " " + I18nHelper.file();
    }

    /**
     * 获取图标地址
     *
     * @return 图标地址
     */
    public String getIconPath() {
        if (this.groupHeader) {
            return "";
        }
        return FileChooserUtil.iconOf(this);
    }

    @Override
    public String toString() {
        return this.name;
    }
}

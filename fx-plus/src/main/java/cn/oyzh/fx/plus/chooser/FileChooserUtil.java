package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;

import javax.swing.filechooser.FileSystemView;
import java.io.File;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件选择器工具类
 * <p>
 * 提供跨平台的能力：驱动器/根目录枚举、常用位置、面包屑路径、扩展名匹配、大小格式化、图标解析等。
 * 所有实现均基于 {@link File} 与 NIO，不依赖任何平台专有 API（驱动器名称查询失败时会自动降级）。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FileChooserUtil {

    /**
     * 私有构造，禁止实例化
     */
    private FileChooserUtil() {
    }

    /**
     * 目录图标
     */
    public static final String ICON_FOLDER = "/fx-svg/folder.svg";

    /**
     * 文件图标
     */
    public static final String ICON_FILE = "/fx-svg/file/file.svg";

    /**
     * 未知文件图标
     */
    public static final String ICON_UNKNOWN = "/fx-svg/file/file-unknown.svg";

    /**
     * 符号链接目录图标
     */
    public static final String ICON_SYMLINK_FOLDER = "/fx-svg/file/file-symlink-directory.svg";

    /**
     * 符号链接文件图标
     */
    public static final String ICON_SYMLINK_FILE = "/fx-svg/file/file-symlink-file.svg";

    /**
     * 文档图标
     */
    public static final String ICON_DOCUMENT = "/fx-svg/file/t/file-text.svg";

    /**
     * 磁盘/驱动器图标
     */
    public static final String ICON_DRIVE = "/fx-svg/sever.svg";

    /**
     * 扩展名图标映射
     */
    private static final Map<String, String> EXT_ICONS = new ConcurrentHashMap<>();

    /**
     * 目录记忆
     */
    private static final Map<String, File> LAST_DIRECTORIES = new ConcurrentHashMap<>();

    static {
        // 文本类
        put("txt", "file-text");
        put("log", "file-text");
        put("md", "file-markdown");
        put("markdown", "file-markdown");
        put("rst", "file-restructuredtext");
        put("rtf", "file-rtf");
        put("tex", "file-tex");
        put("srt", "file-srt");
        put("epub", "file-epub");
        // 数据与配置
        put("json", "file-json");
        put("xml", "file-xml");
        put("xsl", "file-xsl");
        put("yml", "file-yml");
        put("yaml", "file-yaml");
        put("toml", "file-toml");
        put("ini", "file-ini");
        put("conf", "file-conf");
        put("cfg", "file-cfg");
        put("kconfig", "file-kconfig");
        put("properties", "file-properties");
        put("plist", "file-plist");
        put("csv", "file-csv");
        put("sql", "file-sql");
        put("db", "file-db");
        put("proto", "file-protobuf");
        // 代码类
        put("js", "file-js");
        put("mjs", "file-js");
        put("cjs", "file-js");
        put("jsx", "file-jsx");
        put("ts", "file-ts");
        put("tsx", "file-tsx");
        put("java", "file-java");
        put("class", "file-class");
        put("jar", "file-jar");
        put("py", "file-py");
        put("pyc", "file-pyc");
        put("go", "file-go");
        put("rs", "file-rust");
        put("c", "file-c");
        put("h", "file-h");
        put("cpp", "file-cpp");
        put("cc", "file-cpp");
        put("hpp", "file-cpp");
        put("cs", "file-cs");
        put("php", "file-php");
        put("rb", "file-ruby");
        put("lua", "file-lua");
        put("kt", "file-kt");
        put("swift", "file-swift");
        put("scala", "file-scala");
        put("dart", "file-dart");
        put("groovy", "file-groovy");
        put("r", "file-r");
        put("pl", "file-perl");
        put("sh", "file-sh");
        put("bash", "file-sh");
        put("bat", "file-bat");
        put("cmd", "file-cmd");
        put("ps1", "file-powershell");
        put("html", "file-html");
        put("htm", "file-html");
        put("css", "file-css");
        put("scss", "file-scss");
        put("less", "file-less");
        put("vue", "file-html");
        put("gitignore", "file-gitignore");
        put("dockerfile", "file-dockerfile");
        put("makefile", "file-makefile");
        // 文档
        put("pdf", "file-pdf");
        put("doc", "file-word");
        put("docx", "file-word");
        put("wps", "file-wps");
        put("xls", "file-excel");
        put("xlsx", "file-excel");
        put("ppt", "file-ppt");
        put("pptx", "file-ppt");
        put("dot", "file-dot");
        put("psd", "file-psd");
        // 压缩包
        put("zip", "file-zip");
        put("rar", "file-rar");
        put("7z", "/fx-svg/file/file-7z.svg");
        put("gz", "file-gzip");
        put("gzip", "file-gzip");
        put("tar", "file-tar");
        put("bz2", "file-bz2");
        put("xz", "file-xz");
        put("iso", "file-iso");
        put("dmg", "file-dmg");
        put("rpm", "file-rpm");
        // 图片
        put("png", "file-image");
        put("jpg", "file-jpg");
        put("jpeg", "file-jpg");
        put("gif", "file-gif");
        put("bmp", "file-bmp");
        put("webp", "file-webp");
        put("ico", "file-ico");
        put("icns", "file-icns");
        put("svg", "file-svg");
        // 音视频
        put("mp3", "file-mp3");
        put("wav", "file-wav");
        put("flac", "file-flac");
        put("m4a", "file-m4a");
        put("aac", "file-aac");
        put("amr", "file-amr");
        put("ogg", "file-ogg");
        put("mp4", "file-mp4");
        put("mkv", "file-mkv");
        put("mov", "file-mov");
        put("flv", "file-flv");
        put("webm", "file-webm");
        put("rm", "file-rm");
        put("rmvb", "file-rmvb");
        // 可执行与二进制
        put("exe", "file-exe");
        put("msi", "file-exe");
        put("dll", "file-dll");
        put("so", "file-so");
        put("bin", "file-bin");
        put("apk", "file-apk");
        put("war", "file-war");
        put("com", "file-com");
    }

    /**
     * 注册扩展名图标
     *
     * @param extension 扩展名
     * @param icon      图标名称，以 / 开头时视为完整地址
     */
    private static void put(String extension, String icon) {
        EXT_ICONS.put(extension.toLowerCase(Locale.ROOT), iconPath(icon));
    }

    /**
     * 解析图标地址。图标资源按首字母分目录存放，例如 file-pdf 位于 /fx-svg/file/p/ 下。
     *
     * @param icon 图标名称
     * @return 图标地址
     */
    public static String iconPath(String icon) {
        if (icon == null || icon.isBlank()) {
            return ICON_FILE;
        }
        if (icon.startsWith("/")) {
            return icon;
        }
        String letter = "u";
        if (icon.startsWith("file-") && icon.length() > 5) {
            letter = icon.substring(5, 6).toLowerCase(Locale.ROOT);
        }
        return "/fx-svg/file/" + letter + "/" + icon + ".svg";
    }

    /**
     * 获取图标地址
     *
     * @param entry 条目
     * @return 图标地址
     */
    public static String iconOf(FileChooserEntry entry) {
        if (entry == null) {
            return ICON_FILE;
        }
        if (entry.isDirectory()) {
            return entry.isSymbolicLink() ? ICON_SYMLINK_FOLDER : ICON_FOLDER;
        }
        if (entry.isSymbolicLink()) {
            return ICON_SYMLINK_FILE;
        }
        String extension = entry.getExtension();
        if (StringUtil.isBlank(extension)) {
            return ICON_FILE;
        }
        String icon = EXT_ICONS.get(extension);
        if (icon == null) {
            return ICON_FILE;
        }
        return icon;
    }

    /**
     * 格式化文件大小
     *
     * @param size 大小（字节）
     * @return 大小文本
     */
    public static String formatSize(long size) {
        if (size < 0) {
            return "";
        }
        if (size < 1024) {
            return size + " B";
        }
        double value = size;
        String[] units = {"KB", "MB", "GB", "TB", "PB"};
        for (String unit : units) {
            value /= 1024;
            if (value < 1024) {
                return String.format(Locale.ROOT, value < 10 ? "%.1f %s" : "%.0f %s", value, unit);
            }
        }
        return String.format(Locale.ROOT, "%.0f EB", value / 1024);
    }

    /**
     * 判断文件是否匹配扩展名过滤器
     *
     * @param entry   条目
     * @param filters 过滤器集合
     * @return 结果
     */
    public static boolean matches(FileChooserEntry entry, List<FileExtensionFilter> filters) {
        if (entry == null) {
            return false;
        }
        if (entry.isDirectory()) {
            return true;
        }
        if (CollectionUtil.isEmpty(filters)) {
            return true;
        }
        String name = entry.getName();
        if (name == null) {
            return true;
        }
        String lowerName = name.toLowerCase(Locale.ROOT);
        for (FileExtensionFilter filter : filters) {
            List<String> extensions = filter == null ? null : filter.getExtensions();
            if (CollectionUtil.isEmpty(extensions)) {
                return true;
            }
            for (String extension : extensions) {
                if (matchesExtension(lowerName, extension)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 判断文件名是否匹配扩展名表达式，兼容 *.txt、.txt、txt、*.*、* 等写法
     *
     * @param lowerName 小写文件名
     * @param extension 扩展名表达式
     * @return 结果
     */
    public static boolean matchesExtension(String lowerName, String extension) {
        if (lowerName == null || StringUtil.isBlank(extension)) {
            return true;
        }
        String pattern = extension.trim().toLowerCase(Locale.ROOT);
        if ("*".equals(pattern) || "*.*".equals(pattern) || "*.".equals(pattern) || ".".equals(pattern)) {
            return true;
        }
        if (pattern.startsWith("*.")) {
            pattern = pattern.substring(2);
        } else if (pattern.startsWith("*")) {
            pattern = pattern.substring(1);
            if (pattern.startsWith(".")) {
                pattern = pattern.substring(1);
            }
        } else if (pattern.startsWith(".")) {
            pattern = pattern.substring(1);
        }
        if (pattern.isEmpty() || "*".equals(pattern)) {
            return true;
        }
        return lowerName.endsWith("." + pattern);
    }

    /**
     * 列出目录下的条目
     *
     * @param directory  目录
     * @param showHidden 是否显示隐藏项
     * @param filters    扩展名过滤器
     * @return 条目列表，目录不存在或不可读时返回空列表
     */
    public static List<FileChooserEntry> list(File directory, boolean showHidden, List<FileExtensionFilter> filters) {
        List<FileChooserEntry> list = new ArrayList<>();
        if (directory == null || !directory.isDirectory()) {
            return list;
        }
        File[] files = null;
        try {
            files = directory.listFiles();
        } catch (SecurityException ignored) {
            // 无权限时按空目录处理
        }
        if (files == null || files.length == 0) {
            return list;
        }
        for (File file : files) {
            FileChooserEntry entry = FileChooserEntry.of(file);
            if (entry == null) {
                continue;
            }
            if (!showHidden && entry.isHidden()) {
                continue;
            }
            if (!matches(entry, filters)) {
                continue;
            }
            list.add(entry);
        }
        list.sort(comparator());
        return list;
    }

    /**
     * 获取条目比较器：目录优先，其余按名称排序（本地化排序规则）
     *
     * @return 比较器
     */
    public static Comparator<FileChooserEntry> comparator() {
        Collator collator = Collator.getInstance(Locale.getDefault());
        collator.setStrength(Collator.SECONDARY);
        return (o1, o2) -> {
            if (o1.isDirectory() != o2.isDirectory()) {
                return o1.isDirectory() ? -1 : 1;
            }
            int result = collator.compare(o1.getName(), o2.getName());
            if (result != 0) {
                return result;
            }
            return o1.getName().compareToIgnoreCase(o2.getName());
        };
    }

    /**
     * 获取系统根目录（Windows 为各驱动器，类 Unix 为 /）
     *
     * @return 根目录列表
     */
    public static List<File> roots() {
        File[] roots = null;
        try {
            roots = File.listRoots();
        } catch (Exception ignored) {
            // 忽略异常，走降级逻辑
        }
        if (roots == null || roots.length == 0) {
            return new ArrayList<>(List.of(new File("/")));
        }
        return new ArrayList<>(Arrays.asList(roots));
    }

    /**
     * 获取根目录显示名称
     *
     * @param root 根目录
     * @return 显示名称
     */
    public static String rootName(File root) {
        if (root == null) {
            return "";
        }
        try {
            String name = FileSystemView.getFileSystemView().getSystemDisplayName(root);
            if (StringUtil.isNotBlank(name)) {
                return name;
            }
        } catch (Throwable ignored) {
            // 某些平台下 FileSystemView 不可用，降级为绝对路径
        }
        String path = root.getAbsolutePath();
        return StringUtil.isBlank(path) ? root.getName() : path;
    }

    /**
     * 获取常用位置（用户主目录、桌面、文档、下载），仅返回实际存在的目录
     *
     * @return 常用位置列表
     */
    public static List<File> places() {
        List<File> list = new ArrayList<>();
        addIfDirectory(list, new File(SystemUtil.userHome()));
        addIfDirectory(list, new File(FXChooserHelper.getDesktopDirectory()));
        addIfDirectory(list, new File(FXChooserHelper.getDocumentDirectory()));
        addIfDirectory(list, new File(FXChooserHelper.getDownloadDirectory()));
        return list;
    }

    /**
     * 添加存在的目录
     *
     * @param list 列表
     * @param dir  目录
     */
    private static void addIfDirectory(List<File> list, File dir) {
        if (dir == null || !FileUtil.exists(dir) || !FileUtil.isDirectory(dir)) {
            return;
        }
        for (File file : list) {
            if (isSameFile(file, dir)) {
                return;
            }
        }
        list.add(dir);
    }

    /**
     * 获取父目录
     *
     * @param dir 目录
     * @return 父目录，无父目录时返回 null
     */
    public static File parent(File dir) {
        if (dir == null) {
            return null;
        }
        File parent = dir.getParentFile();
        if (parent == null && !isRoot(dir)) {
            parent = new File(dir.getAbsolutePath()).getParentFile();
        }
        return parent;
    }

    /**
     * 是否根目录
     *
     * @param dir 目录
     * @return 结果
     */
    public static boolean isRoot(File dir) {
        if (dir == null) {
            return false;
        }
        File parent = dir.getParentFile();
        return parent == null || parent.equals(dir);
    }

    /**
     * 获取面包屑路径
     *
     * @param dir 目录
     * @return 从根目录到当前目录的列表
     */
    public static List<File> breadcrumb(File dir) {
        LinkedList<File> list = new LinkedList<>();
        if (dir == null) {
            return list;
        }
        File current = dir.getAbsoluteFile();
        while (current != null) {
            list.addFirst(current);
            File parent = parent(current);
            if (parent == null || parent.equals(current)) {
                break;
            }
            current = parent;
        }
        return list;
    }

    /**
     * 获取面包屑名称
     *
     * @param dir 目录
     * @param root 是否根节点
     * @return 名称
     */
    public static String breadcrumbName(File dir, boolean root) {
        if (dir == null) {
            return "";
        }
        if (root) {
            String path = dir.getAbsolutePath();
            if (path.length() > 3) {
                return path;
            }
            return path.endsWith(File.separator) ? path.substring(0, path.length() - 1) : path;
        }
        String name = dir.getName();
        return StringUtil.isBlank(name) ? dir.getAbsolutePath() : name;
    }

    /**
     * 判断是否同一个文件
     *
     * @param file1 文件1
     * @param file2 文件2
     * @return 结果
     */
    public static boolean isSameFile(File file1, File file2) {
        if (file1 == null || file2 == null) {
            return false;
        }
        if (file1.equals(file2)) {
            return true;
        }
        try {
            return file1.getCanonicalFile().equals(file2.getCanonicalFile());
        } catch (Exception ignored) {
            return file1.getAbsolutePath().equals(file2.getAbsolutePath());
        }
    }

    /**
     * 解析用户输入的路径
     *
     * @param text 用户输入
     * @param base 基准目录
     * @return 文件，无法解析时返回 null
     */
    public static File resolve(String text, File base) {
        File file = resolvePath(text, base);
        return file != null && file.exists() ? file : null;
    }

    /**
     * 解析用户输入的路径（不校验是否存在）
     * <p>
     * 保存模式下目标文件通常尚不存在，因此不能复用 {@link #resolve(String, File)}。
     * 支持引号包裹、波浪号展开、相对路径（相对 base 解析）。
     *
     * @param text 文本
     * @param base 基础目录
     * @return 路径，无法解析时返回 null
     */
    public static File resolvePath(String text, File base) {
        if (StringUtil.isBlank(text)) {
            return null;
        }
        String value = text.trim();
        // 引号包裹的路径（拖拽或复制时常见）
        if (value.length() > 1 && (value.startsWith("\"") && value.endsWith("\""))) {
            value = value.substring(1, value.length() - 1);
        }
        if (value.isEmpty()) {
            return null;
        }
        // 波浪号展开为用户主目录
        if ("~".equals(value) || value.startsWith("~/") || value.startsWith("~" + File.separator)) {
            String home = SystemUtil.userHome();
            value = home + value.substring(1);
        }
        File file = new File(value);
        if (!file.isAbsolute() && base != null) {
            file = new File(base, value);
        }
        return file.getAbsoluteFile();
    }

    /**
     * 获取记忆的目录
     *
     * @param mode 模式
     * @return 目录，无记忆时返回 null
     */
    public static File rememberedDirectory(FileChooserMode mode) {
        return LAST_DIRECTORIES.get(mode.getKey());
    }

    /**
     * 记忆目录
     *
     * @param mode 模式
     * @param dir  目录
     */
    public static void rememberDirectory(FileChooserMode mode, File dir) {
        if (mode != null && dir != null && dir.isDirectory()) {
            LAST_DIRECTORIES.put(mode.getKey(), dir);
        }
    }

    /**
     * 清空记忆中目录
     */
    public static void clearRememberedDirectories() {
        LAST_DIRECTORIES.clear();
    }

    /**
     * 拼接文件路径文本，用于复制到剪贴板
     *
     * @param files 文件列表
     * @return 每行一个绝对路径的文本，列表为空时返回空字符串
     */
    public static String pathsText(List<File> files) {
        if (CollectionUtil.isEmpty(files)) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (File file : files) {
            if (file == null) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(System.lineSeparator());
            }
            builder.append(file.getAbsolutePath());
        }
        return builder.toString();
    }

    /**
     * 常用位置图标：主目录
     */
    public static final String ICON_HOME = "/fx-svg/home.svg";

    /**
     * 常用位置图标：桌面
     */
    public static final String ICON_DESKTOP = "/fx-svg/desktop.svg";

    /**
     * 常用位置图标：下载
     */
    public static final String ICON_DOWNLOAD = "/fx-svg/download.svg";

    /**
     * 常用位置图标：音乐
     */
    public static final String ICON_MUSIC = "/fx-svg/music.svg";

    /**
     * 常用位置图标：视频
     */
    public static final String ICON_VIDEO = "/fx-svg/play-circle.svg";

    /**
     * 常用位置图标：图片
     */
    public static final String ICON_PICTURE = "/fx-svg/file/i/file-image.svg";

    /**
     * 常用位置类型
     */
    public enum PlaceType {
        /**
         * 主目录
         */
        HOME,
        /**
         * 桌面
         */
        DESKTOP,
        /**
         * 文档
         */
        DOCUMENT,
        /**
         * 下载
         */
        DOWNLOAD,
        /**
         * 音乐
         */
        MUSIC,
        /**
         * 视频
         */
        VIDEO,
        /**
         * 图片
         */
        PICTURE,
        /**
         * 驱动器
         */
        DRIVE
    }

    /**
     * 常用位置
     * <p>
     * 结构化描述，避免调用方按下标猜测位置与图标（位置数量随系统差异变化）。
     */
    public static class Place {

        private final PlaceType type;

        private final File directory;

        private final String label;

        private final String iconPath;

        Place(PlaceType type, File directory, String label, String iconPath) {
            this.type = type;
            this.directory = directory;
            this.label = label;
            this.iconPath = iconPath;
        }

        public PlaceType getType() {
            return type;
        }

        public File getDirectory() {
            return directory;
        }

        /**
         * 位置名称，为空时由界面按类型翻译
         *
         * @return 名称
         */
        public String getLabel() {
            return label;
        }

        public String getIconPath() {
            return iconPath;
        }
    }

    /**
     * 获取常用位置（主目录、桌面、文档、下载、音乐、视频、图片、各驱动器）
     * <p>
     * 只包含真实存在的目录，不存在的常用目录会被跳过，不会退化为其它目录。
     *
     * @return 位置列表
     */
    public static List<Place> placeItems() {
        List<Place> list = new ArrayList<>();
        addPlace(list, new Place(PlaceType.HOME, new File(SystemUtil.userHome()), null, ICON_HOME));
        addPlace(list, new Place(PlaceType.DESKTOP, userDirectory("Desktop", "桌面"), null, ICON_DESKTOP));
        addPlace(list, new Place(PlaceType.DOCUMENT, userDirectory("Documents", "文档"), null, ICON_DOCUMENT));
        addPlace(list, new Place(PlaceType.DOWNLOAD, userDirectory("Downloads", "下载"), null, ICON_DOWNLOAD));
        addPlace(list, new Place(PlaceType.MUSIC, userDirectory("Music", "音乐"), null, ICON_MUSIC));
        addPlace(list, new Place(PlaceType.VIDEO, userDirectory("Videos", "视频"), null, ICON_VIDEO));
        addPlace(list, new Place(PlaceType.PICTURE, userDirectory("Pictures", "图片"), null, ICON_PICTURE));
        for (File root : roots()) {
            list.add(new Place(PlaceType.DRIVE, root, rootName(root), ICON_DRIVE));
        }
        return list;
    }

    /**
     * 添加位置（目录不存在或已存在相同目录时跳过）
     *
     * @param list  列表
     * @param place 位置
     */
    private static void addPlace(List<Place> list, Place place) {
        File dir = place.getDirectory();
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        for (Place item : list) {
            if (isSameFile(item.getDirectory(), dir)) {
                return;
            }
        }
        list.add(place);
    }

    /**
     * 在用户主目录下查找第一个存在的目录
     *
     * @param names 候选目录名（按优先级排列）
     * @return 目录，均不存在时返回 null
     */
    private static File userDirectory(String... names) {
        File home = new File(SystemUtil.userHome());
        for (String name : names) {
            File dir = new File(home, name);
            if (dir.isDirectory()) {
                return dir;
            }
        }
        return null;
    }

    /**
     * 名称是否合法
     * <p>
     * 统一按最严格的规则校验（禁止 Windows 保留字符），保证同一名称在所有平台上行为一致。
     *
     * @param name 名称
     * @return 结果
     */
    public static boolean isValidName(String name) {
        if (StringUtil.isBlank(name)) {
            return false;
        }
        String value = name.trim();
        if (value.isEmpty() || ".".equals(value) || "..".equals(value)) {
            return false;
        }
        for (char ch : "\\/:*?\"<>|".toCharArray()) {
            if (value.indexOf(ch) >= 0) {
                return false;
            }
        }
        // 名称以点结尾在 Windows 上会被静默截断，视为不合法
        return !value.endsWith(".");
    }

    /**
     * 在目录中获取不冲突的子文件
     * <p>
     * 名称已存在时追加序号，如 {@code a.txt -> a (1).txt}。
     *
     * @param dir  目录
     * @param name 名称
     * @return 不冲突的文件
     */
    public static File uniqueChild(File dir, String name) {
        File file = new File(dir, name);
        if (!file.exists()) {
            return file;
        }
        String base = name;
        String ext = "";
        int index = name.lastIndexOf('.');
        if (index > 0) {
            base = name.substring(0, index);
            ext = name.substring(index);
        }
        for (int i = 1; i < 1000; i++) {
            file = new File(dir, base + " (" + i + ")" + ext);
            if (!file.exists()) {
                return file;
            }
        }
        return new File(dir, base + " (" + System.currentTimeMillis() + ")" + ext);
    }

    /**
     * 新建文件
     *
     * @param dir  目录
     * @param name 名称（重名时自动追加序号）
     * @return 新建的文件，失败时返回 null
     */
    public static File createFile(File dir, String name) {
        if (dir == null || !dir.isDirectory() || !isValidName(name)) {
            return null;
        }
        File file = uniqueChild(dir, name.trim());
        try {
            return file.createNewFile() ? file : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * 新建目录
     *
     * @param dir  父目录
     * @param name 名称（重名时自动追加序号）
     * @return 新建的目录，失败时返回 null
     */
    public static File createDirectory(File dir, String name) {
        if (dir == null || !dir.isDirectory() || !isValidName(name)) {
            return null;
        }
        File file = uniqueChild(dir, name.trim());
        return file.mkdir() ? file : null;
    }

    /**
     * 重命名
     *
     * @param file    原文件
     * @param newName 新名称
     * @return 结果
     */
    public static boolean rename(File file, String newName) {
        if (file == null || !file.exists() || !isValidName(newName)) {
            return false;
        }
        String name = newName.trim();
        if (name.equals(file.getName())) {
            return true;
        }
        File target = new File(file.getParentFile(), name);
        if (target.exists()) {
            return false;
        }
        try {
            return FileUtil.renameFile(file, target, false);
        } catch (Exception ignored) {
            return file.renameTo(target);
        }
    }

    /**
     * 删除
     * <p>
     * 优先移入系统回收站，回收站不可用时才做永久删除。
     *
     * @param file 文件
     * @return 结果
     */
    public static boolean delete(File file) {
        return delete(file, true);
    }

    /**
     * 删除
     *
     * @param file    文件
     * @param toTrash 是否优先移入回收站
     * @return 结果
     */
    public static boolean delete(File file, boolean toTrash) {
        if (file == null || !file.exists()) {
            return false;
        }
        if (toTrash) {
            try {
                java.awt.Desktop desktop = java.awt.Desktop.isDesktopSupported()
                        ? java.awt.Desktop.getDesktop() : null;
                if (desktop != null && desktop.isSupported(java.awt.Desktop.Action.MOVE_TO_TRASH)
                        && desktop.moveToTrash(file)) {
                    return true;
                }
            } catch (Exception | Error ignored) {
                // 无图形环境或平台不支持回收站时降级为直接删除
            }
        }
        return FileUtil.del(file);
    }
}

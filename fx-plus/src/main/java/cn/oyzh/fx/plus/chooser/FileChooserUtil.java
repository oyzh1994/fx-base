package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;

import javax.swing.filechooser.FileSystemView;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.Collator;
import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件选择器工具类
 * <p>
 * 提供跨平台的能力：驱动器/根目录枚举、已挂载卷枚举、常用位置、面包屑路径、扩展名匹配、大小格式化、图标解析等。
 * 实现基于 {@link File} 与 NIO，不依赖平台专有 API（驱动器名称查询失败时会自动降级）；
 * 唯一的例外是读取系统挂载信息：macOS 读 {@code /sbin/mount}（识别系统隐藏卷与网络位置），
 * Linux 读 {@code /proc/mounts}（不可用时退化为 mount 命令，并覆盖 gvfs 网络位置），
 * Windows 读 {@code net use}（识别映射的网络驱动器）；信息不可用时自动退化为不识别。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FileChooserUtil {

    /**
     * 分组方式
     */
    public enum FileGroupMode {

        /**
         * 不分组
         */
        NONE,
        /**
         * 按类别（文件夹、文件）
         */
        KIND,
        /**
         * 按文件类型
         */
        TYPE,
        /**
         * 按修改时间
         */
        TIME,
        /**
         * 按文件大小
         */
        SIZE,
        /**
         * 按名称首字母（中文取拼音首字母）
         */
        NAME
    }

    /**
     * 文件分组
     */
    public enum FileGroup {

        /**
         * 文件夹
         */
        FOLDER,
        /**
         * 文件
         */
        FILE,
        // 已由 OTHER 取代（无扩展名归入「其他」），待清理
        // /**
        //  * 无扩展名
        //  */
        // NO_EXTENSION,
        /**
         * 音频
         */
        AUDIO,
        /**
         * 视频
         */
        VIDEO,
        /**
         * 文档
         */
        DOCUMENT,
        /**
         * 程序
         */
        PROGRAM,
        /**
         * 压缩文件
         */
        ARCHIVE,
        /**
         * 其它
         */
        OTHER,
        /**
         * 今天
         */
        TODAY,
        /**
         * 昨天
         */
        YESTERDAY,
        /**
         * 本周
         */
        THIS_WEEK,
        /**
         * 上个月
         */
        LAST_MONTH,
        /**
         * 今年早些时候
         */
        EARLIER_THIS_YEAR,
        /**
         * 很久以前
         */
        LONG_AGO,
        /**
         * 极小（小于 128 KB）
         */
        TINY,
        /**
         * 小（128 KB 到 1 MB）
         */
        SMALL,
        /**
         * 中（1 MB 到 16 MB）
         */
        MEDIUM,
        /**
         * 大（16 MB 到 128 MB）
         */
        LARGE,
        /**
         * 巨大（128 MB 以上）
         */
        HUGE
    }

    /**
     * 音频扩展名
     */
    private static final Set<String> AUDIO_EXTENSIONS = Set.of(
            "mp3", "wav", "flac", "aac", "m4a", "ogg", "oga", "wma", "aiff", "aif", "mid", "midi");

    /**
     * 视频扩展名
     */
    private static final Set<String> VIDEO_EXTENSIONS = Set.of(
            "mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v", "mpg", "mpeg", "3gp", "ts");

    /**
     * 文档扩展名
     */
    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of(
            "txt", "doc", "docx", "pdf", "xls", "xlsx", "ppt", "pptx", "md", "csv", "rtf", "odt", "ods", "odp");

    /**
     * 程序扩展名
     */
    private static final Set<String> PROGRAM_EXTENSIONS = Set.of(
            "exe", "msi", "sh", "bat", "cmd", "com", "dmg", "pkg", "apk", "jar", "deb", "rpm",
            "appimage", "py", "js", "ts", "java", "c", "cpp", "h", "hpp", "cs", "go", "rs",
            "php", "rb", "pl", "lua", "swift", "kt", "scala", "ps1");

    /**
     * 压缩文件扩展名
     */
    private static final Set<String> ARCHIVE_EXTENSIONS = Set.of(
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "tgz", "tbz2", "zst", "iso");

    /**
     * 大小分组边界（字节）
     */
    private static final long SIZE_TINY = 128L * 1024;
    private static final long SIZE_SMALL = 1024L * 1024;
    private static final long SIZE_MEDIUM = 16L * 1024 * 1024;
    private static final long SIZE_LARGE = 128L * 1024 * 1024;

    /**
     * 各拼音首字母的参照汉字，用于通过中文排序规则判定汉字的拼音首字母
     */
    private static final String[] PINYIN_BOUNDARIES = {
            "阿", "八", "擦", "搭", "蛾", "发", "嘎", "哈", "击", "喀", "垃", "妈",
            "拿", "哦", "啪", "期", "然", "撒", "塌", "挖", "昔", "压", "匝"
    };

    /**
     * 与 {@link #PINYIN_BOUNDARIES} 对应的拼音首字母（按汉语拼音顺序，不含 v）
     */
    private static final String PINYIN_LETTERS = "ABCDEFGHJKLMNOPQRSTWXYZ";

    /**
     * 中文排序器，按拼音排序
     */
    private static final Collator PINYIN_COLLATOR = Collator.getInstance(Locale.CHINA);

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
     * 磁盘/驱动器图标（与 Windows 盘符一致：系统根目录和已挂载卷使用同一个磁盘图标）
     */
    // public static final String ICON_DRIVE = "/fx-svg/sever.svg"; // 原服务器图标，已由下方磁盘图标取代
    public static final String ICON_DRIVE = "/fx-svg/hard-drive.svg";

    /**
     * 可移动/外挂卷图标（与系统根目录共用磁盘图标）
     */
    public static final String ICON_VOLUME = ICON_DRIVE;

    /**
     * 网络位置图标
     */
    public static final String ICON_NETWORK = "/fx-svg/sever.svg";

    /**
     * 云盘图标（与 ICloudSVGGlyph 使用同一资源）
     */
    public static final String ICON_CLOUD = "/fx-svg/iCloud.svg";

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
     * 获取条目所属分组
     *
     * @param entry 文件条目
     * @param mode  分组方式
     * @return 分组，不分组或条目为分组标题时返回 null
     */
    public static FileGroup group(FileChooserEntry entry, FileGroupMode mode) {
        if (entry == null || entry.isGroupHeader() || mode == null || mode == FileGroupMode.NONE) {
            return null;
        }
        if (mode == FileGroupMode.KIND) {
            return entry.isDirectory() ? FileGroup.FOLDER : FileGroup.FILE;
        }
        if (mode == FileGroupMode.TIME) {
            return timeGroup(entry.getLastModified(), System.currentTimeMillis());
        }
        if (mode == FileGroupMode.SIZE) {
            return sizeGroup(entry.getSize(), entry.isDirectory());
        }
        // NAME 模式使用字符串键（A-Z 或 #），不走枚举
        if (mode == FileGroupMode.NAME) {
            return null;
        }
        String name = entry.getName();
        // macOS 的 .app 是程序包（目录），归入程序组
        if (entry.isDirectory()) {
            if (OSUtil.isMacOSX() && name != null && name.toLowerCase(Locale.ROOT).endsWith(".app")) {
                return FileGroup.PROGRAM;
            }
            return FileGroup.FOLDER;
        }
        String ext = entry.getExtension();
        if (ext.isEmpty()) {
            // 无扩展名归入「其他」，不再单独分组
            // return FileGroup.NO_EXTENSION;
            return FileGroup.OTHER;
        }
        if (AUDIO_EXTENSIONS.contains(ext)) {
            return FileGroup.AUDIO;
        }
        if (VIDEO_EXTENSIONS.contains(ext)) {
            return FileGroup.VIDEO;
        }
        if (DOCUMENT_EXTENSIONS.contains(ext)) {
            return FileGroup.DOCUMENT;
        }
        if (PROGRAM_EXTENSIONS.contains(ext)) {
            return FileGroup.PROGRAM;
        }
        if (ARCHIVE_EXTENSIONS.contains(ext)) {
            return FileGroup.ARCHIVE;
        }
        return FileGroup.OTHER;
    }

    /**
     * 获取条目所属分组的键
     *
     * @param entry 条目
     * @param mode  分组方式
     * @return 分组键，不分组时返回 null
     */
    public static String groupKey(FileChooserEntry entry, FileGroupMode mode) {
        if (entry == null || entry.isGroupHeader() || mode == null || mode == FileGroupMode.NONE) {
            return null;
        }
        if (mode == FileGroupMode.NAME) {
            return nameGroup(entry.getName());
        }
        FileGroup group = group(entry, mode);
        return group == null ? null : group.name();
    }

    /**
     * 获取某种分组方式下的全部分组键，按展示顺序排列
     *
     * @param mode 分组方式
     * @return 分组键列表，不分组时为空列表
     */
    public static List<String> groupKeys(FileGroupMode mode) {
        if (mode == null || mode == FileGroupMode.NONE) {
            return Collections.emptyList();
        }
        if (mode == FileGroupMode.NAME) {
            List<String> keys = new ArrayList<>();
            keys.add("#");
            for (char c = 'A'; c <= 'Z'; c++) {
                keys.add(String.valueOf(c));
            }
            return keys;
        }
        FileGroup[] groups = switch (mode) {
            case KIND -> new FileGroup[]{FileGroup.FOLDER, FileGroup.FILE};
            // 已移除 NO_EXTENSION 分组：无扩展名归并到 OTHER，待清理
            // case TYPE -> new FileGroup[]{FileGroup.FOLDER, FileGroup.NO_EXTENSION, FileGroup.AUDIO,
            //         FileGroup.VIDEO, FileGroup.DOCUMENT, FileGroup.PROGRAM, FileGroup.ARCHIVE, FileGroup.OTHER};
            case TYPE -> new FileGroup[]{FileGroup.FOLDER, FileGroup.AUDIO,
                    FileGroup.VIDEO, FileGroup.DOCUMENT, FileGroup.PROGRAM, FileGroup.ARCHIVE, FileGroup.OTHER};
            case TIME -> new FileGroup[]{FileGroup.TODAY, FileGroup.YESTERDAY, FileGroup.THIS_WEEK,
                    FileGroup.LAST_MONTH, FileGroup.EARLIER_THIS_YEAR, FileGroup.LONG_AGO};
            case SIZE -> new FileGroup[]{FileGroup.FOLDER, FileGroup.TINY, FileGroup.SMALL,
                    FileGroup.MEDIUM, FileGroup.LARGE, FileGroup.HUGE};
            case NONE, NAME -> new FileGroup[0];
        };
        List<String> keys = new ArrayList<>(groups.length);
        for (FileGroup group : groups) {
            keys.add(group.name());
        }
        return keys;
    }

    /**
     * 按修改时间分组（相对今天）。测试时可通过 nowMillis 指定基准时间。
     *
     * @param lastModified 修改时间（毫秒），小于等于 0 时按很久以前处理
     * @param nowMillis    当前时间（毫秒）
     * @return 时间分组
     */
    static FileGroup timeGroup(long lastModified, long nowMillis) {
        if (lastModified <= 0) {
            return FileGroup.LONG_AGO;
        }
        ZoneId zone = ZoneId.systemDefault();
        LocalDate date = Instant.ofEpochMilli(lastModified).atZone(zone).toLocalDate();
        LocalDate today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate();
        if (date.equals(today)) {
            return FileGroup.TODAY;
        }
        if (date.equals(today.minusDays(1))) {
            return FileGroup.YESTERDAY;
        }
        if (date.with(DayOfWeek.MONDAY).equals(today.with(DayOfWeek.MONDAY))) {
            return FileGroup.THIS_WEEK;
        }
        if (YearMonth.from(date).equals(YearMonth.from(today).minusMonths(1))) {
            return FileGroup.LAST_MONTH;
        }
        if (date.getYear() == today.getYear()) {
            return FileGroup.EARLIER_THIS_YEAR;
        }
        return FileGroup.LONG_AGO;
    }

    /**
     * 按文件大小分组，目录统一归入文件夹组
     *
     * @param size      大小（字节）
     * @param directory 是否目录
     * @return 大小分组
     */
    static FileGroup sizeGroup(long size, boolean directory) {
        if (directory) {
            return FileGroup.FOLDER;
        }
        if (size < SIZE_TINY) {
            return FileGroup.TINY;
        }
        if (size < SIZE_SMALL) {
            return FileGroup.SMALL;
        }
        if (size < SIZE_MEDIUM) {
            return FileGroup.MEDIUM;
        }
        if (size < SIZE_LARGE) {
            return FileGroup.LARGE;
        }
        return FileGroup.HUGE;
    }

    /**
     * 按名称首字母分组，中文取拼音首字母，其它无法归类的字符归入 # 组
     *
     * @param name 名称
     * @return 大写字母或 #
     */
    static String nameGroup(String name) {
        if (name == null || name.isEmpty()) {
            return "#";
        }
        int codePoint = name.codePointAt(0);
        String first = new String(Character.toChars(codePoint));
        // 带变音符号的拉丁字母（如 é）折算为对应字母
        String normalized = Normalizer.normalize(first, Normalizer.Form.NFKD);
        StringBuilder latin = new StringBuilder();
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (Character.isLetter(c) && c < 128) {
                latin.append(Character.toUpperCase(c));
            }
        }
        if (StringUtil.isNotEmpty(latin)) {
            return String.valueOf(latin.charAt(0));
        }
        if ((codePoint >= 0x3400 && codePoint <= 0x9FFF) || (codePoint >= 0xF900 && codePoint <= 0xFAFF)) {
            for (int i = PINYIN_BOUNDARIES.length - 1; i >= 0; i--) {
                if (PINYIN_COLLATOR.compare(first, PINYIN_BOUNDARIES[i]) >= 0) {
                    return String.valueOf(PINYIN_LETTERS.charAt(i));
                }
            }
            return "A";
        }
        return "#";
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
        return list(directory, showHidden, filters, false);
    }

    /**
     * 列出目录下的条目
     *
     * @param directory     目录
     * @param showHidden    是否显示隐藏项
     * @param filters       扩展名过滤器
     * @param listUnmatched 是否保留扩展名不匹配的条目，为 true 时由调用方负责置灰禁用，默认 false 直接过滤
     * @return 条目列表，目录不存在或不可读时返回空列表
     */
    public static List<FileChooserEntry> list(File directory, boolean showHidden, List<FileExtensionFilter> filters,
                                              boolean listUnmatched) {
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
            if (!listUnmatched && !matches(entry, filters)) {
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
            // 类 Unix 的根目录就是 "/"，去掉分隔符后会变成空名称
            if (path.length() > 3 || path.length() == 1) {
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
            if (StringUtil.isNotEmpty(builder)) {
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
         * 云盘（如 macOS 的 iCloud 云盘）
         */
        CLOUD,
        /**
         * 驱动器（Windows 的盘符、类 Unix 的根目录）
         */
        DRIVE,
        /**
         * 已挂载的卷（macOS 的 /Volumes 下的 SD 卡、U 盘、外接硬盘、挂载的镜像等）
         */
        VOLUME,
        /**
         * 已挂载的网络位置（SMB/NFS/AFP/WebDAV 等），不主动扫描局域网设备
         */
        NETWORK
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

        /**
         * 获取类型。
         *
         * @return 处理结果。
         */
        public PlaceType getType() {
            return type;
        }

        /**
         * 获取目录。
         *
         * @return 处理结果。
         */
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

        /**
         * 获取图标路径。
         *
         * @return 处理结果。
         */
        public String getIconPath() {
            return iconPath;
        }
    }

    /**
     * 获取常用位置（主目录、桌面、文档、下载、音乐、视频、图片、云盘、各驱动器、各已挂载卷）
     * <p>
     * 只包含真实存在的目录，不存在的常用目录会被跳过，不会退化为其它目录。
     *
     * @return 位置列表
     */
    public static List<Place> placeItems() {
        MountInfo mounts = mountInfo();
        List<Place> list = new ArrayList<>();
        addPlace(list, new Place(PlaceType.HOME, new File(SystemUtil.userHome()), null, ICON_HOME));
        addPlace(list, new Place(PlaceType.DESKTOP, userDirectory("Desktop", "桌面"), null, ICON_DESKTOP));
        addPlace(list, new Place(PlaceType.DOCUMENT, userDirectory("Documents", "文档"), null, ICON_DOCUMENT));
        addPlace(list, new Place(PlaceType.DOWNLOAD, userDirectory("Downloads", "下载"), null, ICON_DOWNLOAD));
        addPlace(list, new Place(PlaceType.MUSIC, userDirectory("Music", "音乐"), null, ICON_MUSIC));
        // 已由 videoDirectory() 取代（macOS 的视频目录名为 Movies，只找 Videos/视频 会漏掉），待清理
        // addPlace(list, new Place(PlaceType.VIDEO, userDirectory("Videos", "视频"), null, ICON_VIDEO));
        addPlace(list, new Place(PlaceType.VIDEO, videoDirectory(), null, ICON_VIDEO));
        addPlace(list, new Place(PlaceType.PICTURE, userDirectory("Pictures", "图片"), null, ICON_PICTURE));
        // 云盘目录仅 macOS 存在（iCloud 云盘的固定目录），未启用 iCloud 或非 macOS 时为空
        addPlace(list, new Place(PlaceType.CLOUD, cloudDirectory(), null, ICON_CLOUD));
        for (File root : roots()) {
            String key = canonicalPath(root);
            boolean network = mounts.network.contains(key);
            String label = mounts.networkLabels.get(key);
            if (StringUtil.isBlank(label)) {
                label = rootName(root);
            }
            addPlace(list, new Place(network ? PlaceType.NETWORK : PlaceType.DRIVE,
                    root, label, network ? ICON_NETWORK : ICON_DRIVE));
        }
        // 驱动器之外再补充已挂载的卷：macOS 的 listRoots 只返回 /，SD 卡、U 盘等需要单独枚举
        for (File volume : volumes(mounts)) {
            String key = canonicalPath(volume);
            boolean gvfs = key.contains("/gvfs/");
            boolean network = mounts.network.contains(key) || gvfs;
            // gvfs 的目录名形如 smb-share:server=host,share=name，转成 host/name 便于识别
            String label = gvfs ? networkName(volume) : rootName(volume);
            addPlace(list, new Place(network ? PlaceType.NETWORK : PlaceType.VOLUME,
                    volume, label, network ? ICON_NETWORK : ICON_VOLUME));
        }
        return list;
    }

    /**
     * 获取视频目录
     * <p>
     * macOS 的视频目录名为 {@code Movies}，Windows/Linux 为 {@code Videos}，中文系统可能为“视频”。
     *
     * @return 目录，均不存在时返回 null
     */
    public static File videoDirectory() {
        if (OSUtil.isMacOSX()) {
            return userDirectory("Movies", "Videos", "视频");
        }
        return userDirectory("Videos", "Movies", "视频");
    }

    /**
     * macOS 的 iCloud 云盘目录（相对用户主目录）
     */
    private static final String MACOS_CLOUD_DIRECTORY = "Library/Mobile Documents/com~apple~CloudDocs";

    /**
     * 获取云盘目录
     * <p>
     * 目前仅实现 macOS 的 iCloud 云盘：它是用户主目录下的一个固定目录，未开启 iCloud 时不存于本地文件系统。
     * 其它平台的云盘（OneDrive、坚果云等）路径不固定，不具备通用性，暂不处理。
     *
     * @return 目录，不存在时返回 null
     */
    public static File cloudDirectory() {
        if (!OSUtil.isMacOSX()) {
            return null;
        }
        File dir = new File(SystemUtil.userHome(), MACOS_CLOUD_DIRECTORY);
        return dir.isDirectory() ? dir : null;
    }

    /**
     * 获取已挂载的卷
     * <p>
     * 用于补齐 {@link #roots()} 在类 Unix 上的不足：macOS 只返回 {@code /}，SD 卡、U 盘、外接硬盘、
     * 挂载的系统镜像都挂在 {@code /Volumes} 下；Linux 则挂在 {@code /media/$USER}、{@code /run/media/$USER}、
     * {@code /mnt} 以及 GNOME/KDE 的 {@code /run/user/<uid>/gvfs} 下。
     * Windows 的各盘符已由 {@link #roots()} 返回，这里不做重复枚举。
     *
     * @return 卷列表
     */
    public static List<File> volumes() {
        return volumes(mountInfo());
    }

    /**
     * 按系统挂载信息枚举已挂载的卷
     *
     * @param mounts 挂载信息
     * @return 卷列表
     */
    private static List<File> volumes(MountInfo mounts) {
        List<File> list = new ArrayList<>();
        List<File> roots = roots();
        for (File base : volumeBases()) {
            File[] children;
            try {
                children = base.listFiles();
            } catch (Exception ignored) {
                children = null;
            }
            if (children == null) {
                continue;
            }
            for (File child : children) {
                File volume = volumeOf(child, roots, mounts.noBrowse);
                if (volume != null && list.stream().noneMatch(item -> isSameFile(item, volume))) {
                    list.add(volume);
                }
            }
        }
        list.sort(Comparator.comparing(volume -> volume.getName().toLowerCase(Locale.ROOT)));
        return list;
    }

    /**
     * 判断目录是否为可用卷
     *
     * @param candidate 待判断目录
     * @param roots     系统根目录
     * @param noBrowse  不参与浏览的挂载点
     * @return 卷目录，不是卷时返回 null
     */
    private static File volumeOf(File candidate, List<File> roots, Set<String> noBrowse) {
        if (candidate == null || !candidate.isDirectory()) {
            return null;
        }
        File volume = candidate;
        if (Files.isSymbolicLink(candidate.toPath())) {
            // gvfs 的网络挂载常为符号链接，解析到真实目录；其它符号链接（如启动卷别名）跳过
            if (!candidate.getAbsolutePath().contains("/gvfs/")) {
                return null;
            }
            try {
                volume = candidate.getCanonicalFile();
            } catch (Exception ex) {
                return null;
            }
            if (!volume.isDirectory()) {
                return null;
            }
        }
        String path = canonicalPath(volume);
        // 启动卷 / 根目录已由 roots() 呈现，避免重复
        final File resolved = volume;
        if ("/".equals(path) || roots.stream().anyMatch(root -> isSameFile(root, resolved))) {
            return null;
        }
        if (noBrowse.contains(path)) {
            return null;
        }
        // 只保留真正的挂载点：与父目录属于同一文件系统时，只是普通子目录。
        // gvfs 的网络位置是同一 fuse 挂载下的子目录，不做此过滤。
        if (!path.contains("/gvfs/")) {
            try {
                File parent = volume.getParentFile();
                if (parent != null && Files.getFileStore(volume.toPath())
                        .equals(Files.getFileStore(parent.toPath()))) {
                    return null;
                }
            } catch (Exception ignored) {
                // 无法读取文件系统信息时保留，交由上层按目录是否可读处理
            }
        }
        return volume.canRead() ? volume : null;
    }

    /**
     * 获取卷枚举的基准目录
     *
     * @return 基准目录列表
     */
    private static List<File> volumeBases() {
        List<File> list = new ArrayList<>();
        // Windows 的盘符由 File.listRoots() 提供
        if (OSUtil.isWindows()) {
            return list;
        }
        if (OSUtil.isMacOSX()) {
            list.add(new File("/Volumes"));
            return list;
        }
        String user = System.getProperty("user.name");
        if (StringUtil.isNotBlank(user)) {
            list.add(new File("/media/" + user));
            list.add(new File("/run/media/" + user));
        }
        list.add(new File("/mnt"));
        list.add(new File("/media"));
        // GNOME/KDE 把 SMB/SFTP 等网络位置挂到 /run/user/<uid>/gvfs，逐个用户枚举
        File[] users = new File("/run/user").listFiles();
        if (users != null) {
            for (File dir : users) {
                if (dir.isDirectory()) {
                    list.add(new File(dir, "gvfs"));
                }
            }
        }
        return list;
    }

    /**
     * 系统挂载信息
     */
    static class MountInfo {

        /**
         * 不参与浏览的挂载点（如 macOS 的 Recovery）
         */
        final Set<String> noBrowse = new HashSet<>();

        /**
         * 网络文件系统的挂载点（Windows 下为映射驱动器的盘符）
         */
        final Set<String> network = new HashSet<>();

        /**
         * 网络位置的显示名兜底（Windows 下为 UNC 路径）
         */
        final Map<String, String> networkLabels = new HashMap<>();
    }

    /**
     * 类 Unix 的挂载条目
     */
    static class MountEntry {

        final String path;

        final String details;

        MountEntry(String path, String details) {
            this.path = path;
            this.details = details;
        }
    }

    /**
     * Windows 网络映射驱动器条目
     */
    static class NetUseEntry {

        final String local;

        final String remote;

        NetUseEntry(String local, String remote) {
            this.local = local;
            this.remote = remote;
        }
    }

    /**
     * 读取系统挂载信息
     * <p>
     * Windows 读 {@code net use} 识别映射的网络驱动器；Linux 优先读 {@code /proc/mounts}
     * （读不到时退化为 mount 命令）；macOS 读 {@code /sbin/mount}，同时识别 nobrowse 系统卷。
     * 命令不可用或解析失败时返回空信息，此时仅影响卷的展示类型，不影响功能。
     *
     * @return 挂载信息
     */
    private static MountInfo mountInfo() {
        MountInfo info = new MountInfo();
        if (OSUtil.isWindows()) {
            readNetUse(info);
        } else if (new File("/proc/mounts").isFile()) {
            if (!readProcMounts(info)) {
                readMountCommand(info);
            }
        } else {
            readMountCommand(info);
        }
        return info;
    }

    /**
     * 读取 Windows 网络映射驱动器
     *
     * @param info 挂载信息
     */
    private static void readNetUse(MountInfo info) {
        Process process = null;
        try {
            process = new ProcessBuilder("net", "use").redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    NetUseEntry entry = parseNetUseLine(line);
                    if (entry == null) {
                        continue;
                    }
                    String key = canonicalPath(new File(entry.local + File.separator));
                    info.network.add(key);
                    info.networkLabels.put(key, entry.remote);
                }
            }
            process.waitFor();
        } catch (Throwable ignored) {
            // 命令缺失或被沙箱限制时按无网络映射处理
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    /**
     * 解析 net use 的一行输出
     * <p>
     * 示例：{@code OK  Z:  \\server\share  Microsoft Windows Network}
     * 中文系统状态列可能为“连接完成”，不影响按盘符与 UNC 路径定位。
     *
     * @param line 输出行
     * @return 映射条目，不是映射行时返回 null
     */
    static NetUseEntry parseNetUseLine(String line) {
        if (StringUtil.isBlank(line)) {
            return null;
        }
        String[] parts = line.trim().split("\\s+");
        for (int i = 0; i + 1 < parts.length; i++) {
            String part = parts[i];
            if (part.length() == 2 && Character.isLetter(part.charAt(0)) && part.charAt(1) == ':'
                    && parts[i + 1].startsWith("\\\\")) {
                return new NetUseEntry(part, parts[i + 1]);
            }
        }
        return null;
    }

    /**
     * 读取 Linux 的 /proc/mounts
     *
     * @param info 挂载信息
     */
    private static boolean readProcMounts(MountInfo info) {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get("/proc/mounts"), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                MountEntry entry = parseProcMountLine(line);
                if (entry != null) {
                    addMountEntry(info, entry);
                }
            }
            return true;
        } catch (Throwable ignored) {
            // /proc 不可读时返回 false，由调用方退化为 mount 命令
            return false;
        }
    }

    /**
     * 解析 /proc/mounts 的一行输出
     * <p>
     * 形如：{@code //192.168.1.1/share /mnt/nas cifs rw,relatime 0 0}
     *
     * @param line 输出行
     * @return 挂载条目，格式不符时返回 null
     */
    static MountEntry parseProcMountLine(String line) {
        if (StringUtil.isBlank(line)) {
            return null;
        }
        String[] fields = line.trim().split("\\s+");
        if (fields.length < 4) {
            return null;
        }
        String path = decodeMountPath(fields[1]);
        if (!path.startsWith("/")) {
            return null;
        }
        return new MountEntry(path, fields[2] + " " + fields[3]);
    }

    /**
     * 读取类 Unix 的 mount 命令输出
     *
     * @param info 挂载信息
     */
    private static void readMountCommand(MountInfo info) {
        Process process = null;
        try {
            // macOS 的 mount 不在默认 PATH 中，其它 Unix 用 PATH 查找
            String command = OSUtil.isMacOSX() ? "/sbin/mount" : "mount";
            process = new ProcessBuilder(command).redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    MountEntry entry = parseUnixMountLine(line);
                    if (entry != null) {
                        addMountEntry(info, entry);
                    }
                }
            }
            process.waitFor();
        } catch (Throwable ignored) {
            // 命令缺失或被沙箱限制时按空信息处理
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    /**
     * 解析 macOS/BSD 风格 mount 输出的一行
     * <p>
     * 形如：{@code /dev/disk3s3 on /Volumes/Recovery (apfs, local, journaled, nobrowse)}
     *
     * @param line 输出行
     * @return 挂载条目，格式不符时返回 null
     */
    static MountEntry parseUnixMountLine(String line) {
        if (StringUtil.isBlank(line)) {
            return null;
        }
        int start = line.indexOf(" on ");
        if (start < 0) {
            return null;
        }
        int bracket = line.indexOf(" (", start);
        int typeAt = line.indexOf(" type ", start);
        int end = bracket < 0 ? typeAt : (typeAt < 0 ? bracket : Math.min(bracket, typeAt));
        if (end < start) {
            return null;
        }
        String path = decodeMountPath(line.substring(start + 4, end).trim());
        if (!path.startsWith("/")) {
            return null;
        }
        return new MountEntry(path, line.substring(end + 1));
    }

    /**
     * 把类 Unix 挂载条目并入挂载信息
     *
     * @param info  挂载信息
     * @param entry 挂载条目
     */
    private static void addMountEntry(MountInfo info, MountEntry entry) {
        String key = canonicalPath(new File(entry.path));
        if (entry.details.contains("nobrowse")) {
            info.noBrowse.add(key);
        }
        if (isNetworkMount(entry.details) || entry.path.contains("/gvfs")) {
            info.network.add(key);
        }
    }

    /**
     * 判断 mount 输出中的文件系统是否为网络类型
     *
     * @param details mount 输出的挂载点之后部分
     * @return 是网络文件系统时返回 true
     */
    static boolean isNetworkMount(String details) {
        return details != null && details.matches("(?s).*\\b(smbfs|cifs|smb|afpfs|afp|nfs4?|webdav|sshfs|davfs2?|9p|fuse\\.sshfs|fuse\\.sftp|fuse\\.rclone)\\b.*");
    }

    /**
     * 从 gvfs 的目录名中提取易读的网络位置名称
     *
     * @param dir 网络位置目录
     * @return 显示名
     */
    private static String networkName(File dir) {
        String name = dir.getName();
        String host = between(name, "server=", ",");
        if (StringUtil.isBlank(host)) {
            host = between(name, "host=", ",");
        }
        String share = between(name, "share=", null);
        if (StringUtil.isNotBlank(host)) {
            return StringUtil.isNotBlank(share) ? host + "/" + share : host;
        }
        return rootName(dir);
    }

    /**
     * 取两个标记之间的文本
     *
     * @param text  原文本
     * @param start 起始标记
     * @param end   结束标记，为空时取到末尾
     * @return 文本，找不到时返回 null
     */
    private static String between(String text, String start, String end) {
        int i = text.indexOf(start);
        if (i < 0) {
            return null;
        }
        i += start.length();
        int j = end == null ? text.length() : text.indexOf(end, i);
        if (j < 0) {
            j = text.length();
        }
        String value = text.substring(i, j);
        return StringUtil.isBlank(value) ? null : value;
    }

    /**
     * 还原 mount 输出中转义的字符（如空格显示为 \040）
     *
     * @param path 挂载路径
     * @return 还原后的路径
     */
    private static String decodeMountPath(String path) {
        return path.replace("\\040", " ").replace("\\011", "\t")
                .replace("\\012", "\n").replace("\\134", "\\");
    }

    /**
     * 获取路径的规范形式，用于与 mount 输出比较
     *
     * @param file 文件
     * @return 规范路径
     */
    private static String canonicalPath(File file) {
        try {
            return file.getCanonicalPath();
        } catch (Exception ex) {
            return file.getAbsolutePath();
        }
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

package cn.oyzh.fx.plus.chooser;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 文件选择器纯逻辑测试（不依赖 JavaFX 界面，可直接以 JUnit 运行）
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FileChooserLogicTest {

    /**
     * 临时目录
     */
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        this.tempDir = Files.createTempDirectory("fx-file-picker-test");
    }

    @After
    public void tearDown() throws IOException {
        this.delete(this.tempDir.toFile());
    }

    /**
     * 递归删除测试目录
     *
     * @param file 文件或目录
     */
    private void delete(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        File[] files = file.listFiles();
        if (files != null) {
            for (File child : files) {
                this.delete(child);
            }
        }
        Assert.assertTrue("清理测试文件失败:" + file, file.delete());
    }

    /**
     * 创建测试文件
     *
     * @param name    文件名
     * @param content 内容
     * @return 文件
     */
    private File create(String name, String content) throws IOException {
        Path path = this.tempDir.resolve(name);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        return Files.write(path, content.getBytes(StandardCharsets.UTF_8)).toFile();
    }

    @Test
    public void testModeCapability() {
        // 文件模式
        Assert.assertTrue(FileChooserMode.FILE.isFileSelectable());
        Assert.assertFalse(FileChooserMode.FILE.isDirectorySelectable());
        Assert.assertFalse(FileChooserMode.FILE.isMixed());
        // 目录模式
        Assert.assertFalse(FileChooserMode.DIRECTORY.isFileSelectable());
        Assert.assertTrue(FileChooserMode.DIRECTORY.isDirectorySelectable());
        Assert.assertFalse(FileChooserMode.DIRECTORY.isMixed());
        // 混合模式
        Assert.assertTrue(FileChooserMode.MIXED.isFileSelectable());
        Assert.assertTrue(FileChooserMode.MIXED.isDirectorySelectable());
        Assert.assertTrue(FileChooserMode.MIXED.isMixed());
    }

    @Test
    public void testExclusiveOnlyInMixedMode() {
        FileChooserOption option = new FileChooserOption();
        // 非混合模式下排斥参数不生效
        option.setMode(FileChooserMode.FILE).setExclusive(true);
        Assert.assertFalse(option.isExclusive());
        option.setMode(FileChooserMode.DIRECTORY).setExclusive(true);
        Assert.assertFalse(option.isExclusive());
        // 混合模式下生效
        option.setMode(FileChooserMode.MIXED).setExclusive(true);
        Assert.assertTrue(option.isExclusive());
        option.setExclusive(false);
        Assert.assertFalse(option.isExclusive());
    }

    @Test
    public void testOptionDefaults() {
        FileChooserOption option = new FileChooserOption();
        Assert.assertEquals(FileChooserMode.FILE, option.getMode());
        Assert.assertFalse(option.isMultiple());
        Assert.assertFalse(option.isExclusive());
        Assert.assertTrue(option.isRememberDirectory());
        Assert.assertFalse(option.isShowHidden());
        // 空模式兜底
        Assert.assertEquals(FileChooserMode.FILE, new FileChooserOption(null).getMode());
        Assert.assertEquals(FileChooserMode.FILE, new FileChooserOption().setMode(null).getMode());
    }

    @Test
    public void testMatchesExtension() {
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.txt", "*.txt"));
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.txt", ".txt"));
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.txt", "txt"));
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.txt", "TXT"));
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.txt", "*.*"));
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.txt", "*"));
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.tar.gz", "tar.gz"));
        Assert.assertFalse(FileChooserUtil.matchesExtension("a.txt", "*.md"));
        Assert.assertFalse(FileChooserUtil.matchesExtension("a.txt", "xt"));
        // 空表达式代表不过滤
        Assert.assertTrue(FileChooserUtil.matchesExtension("a.txt", "  "));
    }

    @Test
    public void testMatchesEntry() throws IOException {
        File txt = this.create("demo.txt", "hello");
        File pdf = this.create("demo.pdf", "pdf");
        File dir = new File(this.tempDir.toFile(), "folder");
        Assert.assertTrue(dir.mkdirs());

        FileChooserEntry txtEntry = FileChooserEntry.of(txt);
        FileChooserEntry pdfEntry = FileChooserEntry.of(pdf);
        FileChooserEntry dirEntry = FileChooserEntry.of(dir);

        Assert.assertNotNull(txtEntry);
        Assert.assertNotNull(dirEntry);
        Assert.assertTrue(dirEntry.isDirectory());
        Assert.assertFalse(txtEntry.isDirectory());

        List<FileExtensionFilter> filters = new ArrayList<>();
        filters.add(new FileExtensionFilter("文本", "*.txt"));
        // 目录不受过滤器限制
        Assert.assertTrue(FileChooserUtil.matches(dirEntry, filters));
        Assert.assertTrue(FileChooserUtil.matches(txtEntry, filters));
        Assert.assertFalse(FileChooserUtil.matches(pdfEntry, filters));
        // 空过滤器代表不过滤
        Assert.assertTrue(FileChooserUtil.matches(pdfEntry, new ArrayList<>()));
        Assert.assertTrue(FileChooserUtil.matches(pdfEntry, null));
    }

    @Test
    public void testFormatSize() {
        Assert.assertEquals("0 B", FileChooserUtil.formatSize(0));
        Assert.assertEquals("1023 B", FileChooserUtil.formatSize(1023));
        Assert.assertEquals("1.0 KB", FileChooserUtil.formatSize(1024));
        Assert.assertEquals("1.5 KB", FileChooserUtil.formatSize(1536));
        Assert.assertEquals("1.0 MB", FileChooserUtil.formatSize(1024L * 1024L));
        Assert.assertEquals("2.0 GB", FileChooserUtil.formatSize(2L * 1024L * 1024L * 1024L));
    }

    @Test
    public void testListEntries() throws IOException {
        File dirB = new File(this.tempDir.toFile(), "b-dir");
        File dirA = new File(this.tempDir.toFile(), "a-dir");
        Assert.assertTrue(dirB.mkdirs());
        Assert.assertTrue(dirA.mkdirs());
        this.create("b.txt", "b");
        this.create("a.txt", "a");
        this.create(".hidden.txt", "hidden");
        this.create("c.md", "md");

        // 不显示隐藏项
        List<FileChooserEntry> list = FileChooserUtil.list(this.tempDir.toFile(), false, null);
        Assert.assertEquals(5, list.size());
        // 目录优先
        Assert.assertTrue(list.get(0).isDirectory());
        Assert.assertTrue(list.get(1).isDirectory());
        // 名称升序
        Assert.assertEquals("a-dir", list.get(0).getName());
        Assert.assertEquals("b-dir", list.get(1).getName());
        Assert.assertEquals("a.txt", list.get(2).getName());
        Assert.assertEquals("b.txt", list.get(3).getName());
        Assert.assertEquals("c.md", list.get(4).getName());
        // 隐藏项被过滤
        Assert.assertTrue(list.stream().noneMatch(entry -> entry.getName().startsWith(".hidden")));

        // 显示隐藏项
        List<FileChooserEntry> withHidden = FileChooserUtil.list(this.tempDir.toFile(), true, null);
        Assert.assertEquals(6, withHidden.size());

        // 扩展名过滤
        List<FileExtensionFilter> filters = List.of(new FileExtensionFilter("文本", "*.txt"));
        List<FileChooserEntry> filtered = FileChooserUtil.list(this.tempDir.toFile(), false, filters);
        Assert.assertEquals(4, filtered.size());
        Assert.assertTrue(filtered.stream().filter(entry -> !entry.isDirectory())
                .allMatch(entry -> entry.getName().endsWith(".txt")));

        // 不存在的目录返回空列表
        Assert.assertTrue(FileChooserUtil.list(new File(this.tempDir.toFile(), "not-exists"), false, null).isEmpty());
    }

    @Test
    public void testEntryAttributes() throws IOException {
        File file = this.create("attrs.txt", "0123456789");
        FileChooserEntry entry = FileChooserEntry.of(file);
        Assert.assertNotNull(entry);
        Assert.assertEquals("attrs.txt", entry.getName());
        Assert.assertEquals("txt", entry.getExtension());
        Assert.assertEquals(10, entry.getSize());
        Assert.assertTrue(entry.getLastModified() > 0);
        Assert.assertFalse(entry.getLastModifiedText().isEmpty());
        Assert.assertTrue(entry.getTypeText().toUpperCase(Locale.ROOT).contains("TXT"));
        Assert.assertNull(FileChooserEntry.of(null));
    }

    @Test
    public void testIconResolution() throws IOException {
        File pdf = this.create("a.pdf", "x");
        File unknown = this.create("a.unknown-ext", "x");
        File dir = new File(this.tempDir.toFile(), "folder");
        Assert.assertTrue(dir.mkdirs());

        Assert.assertEquals(FileChooserUtil.ICON_FOLDER, FileChooserUtil.iconOf(FileChooserEntry.of(dir)));
        Assert.assertEquals("/fx-svg/file/p/file-pdf.svg", FileChooserUtil.iconOf(FileChooserEntry.of(pdf)));
        Assert.assertEquals(FileChooserUtil.ICON_FILE, FileChooserUtil.iconOf(FileChooserEntry.of(unknown)));
        Assert.assertEquals(FileChooserUtil.ICON_FILE, FileChooserUtil.iconOf(null));
    }

    @Test
    public void testBreadcrumb() throws IOException {
        Path child = this.tempDir.resolve("level1").resolve("level2");
        Files.createDirectories(child);
        List<File> paths = FileChooserUtil.breadcrumb(child.toFile());
        Assert.assertTrue(paths.size() >= 3);
        // 首元素为根，末元素为当前目录
        Assert.assertTrue(FileChooserUtil.isRoot(paths.get(0)));
        Assert.assertEquals(child.toFile().getAbsoluteFile(), paths.get(paths.size() - 1).getAbsoluteFile());
        // 相邻元素构成父子关系
        for (int i = 1; i < paths.size(); i++) {
            Assert.assertEquals(paths.get(i - 1).getAbsoluteFile(), paths.get(i).getParentFile().getAbsoluteFile());
        }
        // 面包屑名称
        Assert.assertEquals("level1", FileChooserUtil.breadcrumbName(paths.get(paths.size() - 2), false));
        Assert.assertEquals("level2", FileChooserUtil.breadcrumbName(paths.get(paths.size() - 1), false));
        Assert.assertFalse(FileChooserUtil.breadcrumbName(paths.get(0), true).isEmpty());
    }

    @Test
    public void testParent() {
        File root = FileChooserUtil.roots().get(0);
        Assert.assertTrue(FileChooserUtil.isRoot(root));
        Assert.assertNull(FileChooserUtil.parent(root));
        File dir = new File(this.tempDir.toFile(), "child");
        Assert.assertTrue(dir.mkdirs());
        Assert.assertEquals(this.tempDir.toFile().getAbsoluteFile(), FileChooserUtil.parent(dir).getAbsoluteFile());
    }

    @Test
    public void testResolve() throws IOException {
        File file = this.create("resolve.txt", "x");
        File dir = new File(this.tempDir.toFile(), "sub");
        Assert.assertTrue(dir.mkdirs());

        // 绝对路径
        Assert.assertEquals(file.getAbsoluteFile(), FileChooserUtil.resolve(file.getAbsolutePath(), null));
        // 相对路径
        Assert.assertEquals(file.getAbsoluteFile(),
                FileChooserUtil.resolve("resolve.txt", this.tempDir.toFile()));
        Assert.assertEquals(dir.getAbsoluteFile(),
                FileChooserUtil.resolve("sub", this.tempDir.toFile()));
        // 引号包裹
        Assert.assertEquals(file.getAbsoluteFile(),
                FileChooserUtil.resolve("\"" + file.getAbsolutePath() + "\"", null));
        // 波浪号展开
        File homeResolved = FileChooserUtil.resolve("~", null);
        Assert.assertNotNull(homeResolved);
        Assert.assertTrue(homeResolved.isDirectory());
        // 不存在
        Assert.assertNull(FileChooserUtil.resolve("not-exists.txt", this.tempDir.toFile()));
        Assert.assertNull(FileChooserUtil.resolve("  ", this.tempDir.toFile()));
        Assert.assertNull(FileChooserUtil.resolve(null, this.tempDir.toFile()));
    }

    @Test
    public void testResolvePath() throws IOException {
        File existing = this.create("resolve-path.txt", "x");
        // 已存在的文件：两者一致
        Assert.assertEquals(existing.getAbsoluteFile(),
                FileChooserUtil.resolvePath("resolve-path.txt", this.tempDir.toFile()));
        // 不存在的文件：resolve 返回 null，resolvePath 仍能给出目标路径（保存模式依赖该行为）
        Assert.assertNull(FileChooserUtil.resolve("brand-new.txt", this.tempDir.toFile()));
        Assert.assertEquals(new File(this.tempDir.toFile(), "brand-new.txt").getAbsoluteFile(),
                FileChooserUtil.resolvePath("brand-new.txt", this.tempDir.toFile()));
        // 空值仍返回 null
        Assert.assertNull(FileChooserUtil.resolvePath("  ", this.tempDir.toFile()));
        Assert.assertNull(FileChooserUtil.resolvePath(null, this.tempDir.toFile()));
    }

    @Test
    public void testSameFile() throws IOException {
        File file = this.create("same.txt", "x");
        Assert.assertTrue(FileChooserUtil.isSameFile(file, new File(file.getAbsolutePath())));
        Assert.assertFalse(FileChooserUtil.isSameFile(file, new File(this.tempDir.toFile(), "other.txt")));
        Assert.assertFalse(FileChooserUtil.isSameFile(null, file));
        Assert.assertFalse(FileChooserUtil.isSameFile(file, null));
    }

    @Test
    public void testPlaces() {
        List<File> places = FileChooserUtil.places();
        Assert.assertFalse(places.isEmpty());
        Assert.assertTrue(places.stream().allMatch(File::isDirectory));
        // 常用位置不应重复
        Assert.assertEquals(places.size(), places.stream()
                .map(file -> file.getAbsolutePath()).distinct().count());
    }

    @Test
    public void testRoots() {
        List<File> roots = FileChooserUtil.roots();
        Assert.assertFalse(roots.isEmpty());
        Assert.assertTrue(roots.stream().allMatch(FileChooserUtil::isRoot));
        Assert.assertFalse(FileChooserUtil.rootName(roots.get(0)).isEmpty());
    }

    @Test
    public void testRememberDirectory() throws IOException {
        File dir = new File(this.tempDir.toFile(), "remember");
        Assert.assertTrue(dir.mkdirs());
        FileChooserUtil.clearRememberedDirectories();
        Assert.assertNull(FileChooserUtil.rememberedDirectory(FileChooserMode.FILE));
        FileChooserUtil.rememberDirectory(FileChooserMode.FILE, dir);
        Assert.assertEquals(dir, FileChooserUtil.rememberedDirectory(FileChooserMode.FILE));
        // 不同模式互不影响
        Assert.assertNull(FileChooserUtil.rememberedDirectory(FileChooserMode.MIXED));
        FileChooserUtil.clearRememberedDirectories();
    }

    @Test
    public void testPlaceItems() {
        List<FileChooserUtil.Place> places = FileChooserUtil.placeItems();
        Assert.assertFalse(places.isEmpty());
        // 所有位置目录必须真实存在，且不重复
        for (FileChooserUtil.Place place : places) {
            Assert.assertNotNull("位置目录为空:" + place.getType(), place.getDirectory());
            Assert.assertTrue("位置目录不存在:" + place.getDirectory(), place.getDirectory().isDirectory());
            Assert.assertNotNull("位置图标为空:" + place.getType(), place.getIconPath());
        }
        Assert.assertEquals(places.size(), places.stream()
                .map(place -> place.getDirectory().getAbsolutePath()).distinct().count());
        // 主目录与驱动器必须存在
        Assert.assertTrue(places.stream().anyMatch(place -> place.getType() == FileChooserUtil.PlaceType.HOME));
        Assert.assertTrue(places.stream().anyMatch(place -> place.getType() == FileChooserUtil.PlaceType.DRIVE));
        // 磁盘根目录与已挂载卷共用同一磁盘图标（与 Windows 盘符一致），网络位置仍用独立图标
        Assert.assertEquals(FileChooserUtil.ICON_VOLUME, FileChooserUtil.ICON_DRIVE);
        Assert.assertNotEquals(FileChooserUtil.ICON_NETWORK, FileChooserUtil.ICON_DRIVE);
        // 音乐/视频/图片为可选位置，存在时必须有独立图标，且不能与主目录图标相同
        for (FileChooserUtil.Place place : places) {
            if (place.getType() == FileChooserUtil.PlaceType.MUSIC) {
                Assert.assertEquals(FileChooserUtil.ICON_MUSIC, place.getIconPath());
            } else if (place.getType() == FileChooserUtil.PlaceType.VIDEO) {
                Assert.assertEquals(FileChooserUtil.ICON_VIDEO, place.getIconPath());
            } else if (place.getType() == FileChooserUtil.PlaceType.PICTURE) {
                Assert.assertEquals(FileChooserUtil.ICON_PICTURE, place.getIconPath());
            }
        }
        // 驱动器、已挂载卷与网络位置使用系统显示名，其余位置名由界面按类型翻译
        for (FileChooserUtil.Place place : places) {
            if (place.getType() == FileChooserUtil.PlaceType.DRIVE
                    || place.getType() == FileChooserUtil.PlaceType.VOLUME
                    || place.getType() == FileChooserUtil.PlaceType.NETWORK) {
                Assert.assertNotNull(place.getLabel());
            } else {
                Assert.assertNull(place.getLabel());
            }
            if (place.getType() == FileChooserUtil.PlaceType.CLOUD) {
                Assert.assertEquals(FileChooserUtil.ICON_CLOUD, place.getIconPath());
            }
            if (place.getType() == FileChooserUtil.PlaceType.DRIVE) {
                Assert.assertEquals(FileChooserUtil.ICON_DRIVE, place.getIconPath());
            }
            if (place.getType() == FileChooserUtil.PlaceType.VOLUME) {
                Assert.assertEquals(FileChooserUtil.ICON_VOLUME, place.getIconPath());
            }
            if (place.getType() == FileChooserUtil.PlaceType.NETWORK) {
                Assert.assertEquals(FileChooserUtil.ICON_NETWORK, place.getIconPath());
            }
        }
    }

    @Test
    public void testNetworkMountDetection() {
        Assert.assertTrue(FileChooserUtil.isNetworkMount("(smbfs, local, nodev, nosuid)"));
        Assert.assertTrue(FileChooserUtil.isNetworkMount(" type cifs (rw,relatime)"));
        Assert.assertTrue(FileChooserUtil.isNetworkMount("(nfs, nodev, nosuid)"));
        Assert.assertTrue(FileChooserUtil.isNetworkMount("(fuse.sshfs, nosuid)"));
        Assert.assertFalse(FileChooserUtil.isNetworkMount("(apfs, local, journaled)"));
        Assert.assertFalse(FileChooserUtil.isNetworkMount("(hfs, local, read-only)"));
        Assert.assertFalse(FileChooserUtil.isNetworkMount(null));
        // Linux 常见类型
        Assert.assertTrue(FileChooserUtil.isNetworkMount("fuse.sftp nosuid,nodev"));
        Assert.assertTrue(FileChooserUtil.isNetworkMount("davfs2 rw,relatime"));
        Assert.assertTrue(FileChooserUtil.isNetworkMount("9p rw,relatime"));
    }

    @Test
    public void testUnixMountParsing() {
        FileChooserUtil.MountEntry entry = FileChooserUtil.parseUnixMountLine(
                "/dev/disk3s3 on /Volumes/Recovery (apfs, local, journaled, nobrowse)");
        Assert.assertNotNull(entry);
        Assert.assertEquals("/Volumes/Recovery", entry.path);
        Assert.assertTrue(entry.details.contains("nobrowse"));
        entry = FileChooserUtil.parseUnixMountLine(
                "//192.168.1.1/share on /mnt/nas type cifs (rw,relatime)");
        Assert.assertNotNull(entry);
        Assert.assertEquals("/mnt/nas", entry.path);
        Assert.assertTrue(FileChooserUtil.isNetworkMount(entry.details));
        entry = FileChooserUtil.parseUnixMountLine(
                "/dev/disk4s1 on /Volumes/My\\040Disk (apfs, local)");
        Assert.assertNotNull(entry);
        Assert.assertEquals("/Volumes/My Disk", entry.path);
        Assert.assertNull(FileChooserUtil.parseUnixMountLine("garbage"));
        Assert.assertNull(FileChooserUtil.parseUnixMountLine(null));
    }

    @Test
    public void testProcMountParsing() {
        FileChooserUtil.MountEntry entry = FileChooserUtil.parseProcMountLine(
                "//192.168.1.1/share /mnt/nas cifs rw,relatime 0 0");
        Assert.assertNotNull(entry);
        Assert.assertEquals("/mnt/nas", entry.path);
        Assert.assertTrue(FileChooserUtil.isNetworkMount(entry.details));
        entry = FileChooserUtil.parseProcMountLine("/dev/sda1 / ext4 rw,relatime 0 0");
        Assert.assertNotNull(entry);
        Assert.assertEquals("/", entry.path);
        Assert.assertFalse(FileChooserUtil.isNetworkMount(entry.details));
        Assert.assertNull(FileChooserUtil.parseProcMountLine("bad line"));
    }

    @Test
    public void testNetUseParsing() {
        FileChooserUtil.NetUseEntry entry = FileChooserUtil.parseNetUseLine(
                "OK           Z:        \\\\server\\share            Microsoft Windows Network");
        Assert.assertNotNull(entry);
        Assert.assertEquals("Z:", entry.local);
        Assert.assertEquals("\\\\server\\share", entry.remote);
        entry = FileChooserUtil.parseNetUseLine(
                "连接完成   Y:        \\\\nas\\public             Microsoft Windows Network");
        Assert.assertNotNull(entry);
        Assert.assertEquals("Y:", entry.local);
        Assert.assertEquals("\\\\nas\\public", entry.remote);
        Assert.assertNull(FileChooserUtil.parseNetUseLine("Status       Local     Remote"));
        Assert.assertNull(FileChooserUtil.parseNetUseLine(null));
    }

    @Test
    public void testVideoDirectory() {
        File video = FileChooserUtil.videoDirectory();
        // macOS 为 Movies，Windows/Linux 为 Videos，中文系统可能为“视频”
        if (video != null) {
            Assert.assertTrue("视频目录不存在:" + video, video.isDirectory());
            Assert.assertTrue("视频目录名不合法:" + video,
                    List.of("Movies", "Videos", "视频").contains(video.getName()));
        }
        File home = new File(System.getProperty("user.home"));
        File movies = new File(home, "Movies");
        if (movies.isDirectory()) {
            Assert.assertEquals("macOS 的视频目录应为 Movies", movies,
                    FileChooserUtil.placeItems().stream()
                            .filter(place -> place.getType() == FileChooserUtil.PlaceType.VIDEO)
                            .map(FileChooserUtil.Place::getDirectory)
                            .findFirst().orElse(null));
        }
    }

    @Test
    public void testCloudDirectory() {
        File cloud = FileChooserUtil.cloudDirectory();
        if (cloud != null) {
            Assert.assertTrue("云盘目录不存在:" + cloud, cloud.isDirectory());
            Assert.assertEquals("com~apple~CloudDocs", cloud.getName());
            Assert.assertTrue("云盘位置缺失", FileChooserUtil.placeItems().stream()
                    .anyMatch(place -> place.getType() == FileChooserUtil.PlaceType.CLOUD
                            && FileChooserUtil.isSameFile(place.getDirectory(), cloud)));
        }
    }

    @Test
    public void testVolumes() {
        List<File> volumes = FileChooserUtil.volumes();
        Assert.assertEquals("卷不能重复", volumes.size(), volumes.stream()
                .map(File::getAbsolutePath).distinct().count());
        for (File volume : volumes) {
            Assert.assertTrue("卷目录不存在:" + volume, volume.isDirectory());
            Assert.assertFalse("启动卷不应重复列出:" + volume, FileChooserUtil.isRoot(volume));
        }
        // macOS 的挂载卷位于 /Volumes，这里按系统实际挂载情况校验
        File sdCard = new File("/Volumes/SD_Card");
        if (sdCard.isDirectory()) {
            Assert.assertTrue("SD 卡未出现在卷列表", volumes.stream()
                    .anyMatch(volume -> FileChooserUtil.isSameFile(volume, sdCard)));
        }
        for (FileChooserUtil.Place place : FileChooserUtil.placeItems()) {
            if (place.getType() == FileChooserUtil.PlaceType.VOLUME) {
                Assert.assertTrue("卷位置不在卷列表:" + place.getDirectory(),
                        volumes.stream().anyMatch(volume ->
                                FileChooserUtil.isSameFile(volume, place.getDirectory())));
            }
        }
    }

    @Test
    public void testCreateFileAndDirectory() {
        File dir = this.tempDir.toFile();
        // 新建文件
        File file = FileChooserUtil.createFile(dir, "created.txt");
        Assert.assertNotNull(file);
        Assert.assertTrue(file.isFile());
        Assert.assertEquals("created.txt", file.getName());
        // 新建目录
        File folder = FileChooserUtil.createDirectory(dir, "created-dir");
        Assert.assertNotNull(folder);
        Assert.assertTrue(folder.isDirectory());
        // 重名时自动追加序号，不覆盖已有内容
        File again = FileChooserUtil.createFile(dir, "created.txt");
        Assert.assertNotNull(again);
        Assert.assertNotEquals(file.getName(), again.getName());
        Assert.assertTrue(again.getName().startsWith("created (1)"));
        // 非法入参不创建
        Assert.assertNull(FileChooserUtil.createFile(dir, "bad:name.txt"));
        Assert.assertNull(FileChooserUtil.createFile(dir, "   "));
        Assert.assertNull(FileChooserUtil.createFile(null, "x.txt"));
    }

    @Test
    public void testRename() throws IOException {
        File file = this.create("rename-me.txt", "content");
        Assert.assertTrue(FileChooserUtil.rename(file, "renamed.txt"));
        File renamed = new File(this.tempDir.toFile(), "renamed.txt");
        Assert.assertTrue(renamed.exists());
        Assert.assertFalse(file.exists());
        // 内容未丢失
        Assert.assertEquals("content", Files.readString(renamed.toPath()));
        // 目标已存在时不覆盖
        this.create("taken.txt", "x");
        Assert.assertFalse(FileChooserUtil.rename(renamed, "taken.txt"));
        Assert.assertTrue(renamed.exists());
        // 重命名为自身名称视为成功
        Assert.assertTrue(FileChooserUtil.rename(renamed, "renamed.txt"));
        // 非法名称不生效
        Assert.assertFalse(FileChooserUtil.rename(renamed, "a/b.txt"));
        Assert.assertFalse(FileChooserUtil.rename(null, "x.txt"));
    }

    @Test
    public void testDelete() throws IOException {
        File file = this.create("delete-me.txt", "x");
        // 测试中直接永久删除，避免污染系统回收站
        Assert.assertTrue(FileChooserUtil.delete(file, false));
        Assert.assertFalse(file.exists());
        // 不存在的文件返回 false
        Assert.assertFalse(FileChooserUtil.delete(file, false));
        Assert.assertFalse(FileChooserUtil.delete(null, false));
        // 目录可删除（测试目录内，不涉及用户数据）
        File dir = new File(this.tempDir.toFile(), "delete-dir");
        Assert.assertTrue(dir.mkdirs());
        Assert.assertTrue(FileChooserUtil.delete(dir, false));
        Assert.assertFalse(dir.exists());
    }

    @Test
    public void testValidName() {
        Assert.assertTrue(FileChooserUtil.isValidName("normal.txt"));
        Assert.assertTrue(FileChooserUtil.isValidName("中文名称.txt"));
        Assert.assertTrue(FileChooserUtil.isValidName("a b c"));
        Assert.assertFalse(FileChooserUtil.isValidName(null));
        Assert.assertFalse(FileChooserUtil.isValidName(""));
        Assert.assertFalse(FileChooserUtil.isValidName("   "));
        Assert.assertFalse(FileChooserUtil.isValidName("."));
        Assert.assertFalse(FileChooserUtil.isValidName(".."));
        // 各平台保留字符统一禁止
        for (String name : new String[]{"a/b", "a\\b", "a:b", "a*b", "a?b", "a\"b", "a<b", "a>b", "a|b"}) {
            Assert.assertFalse("应判为非法:" + name, FileChooserUtil.isValidName(name));
        }
        // 以点结尾在 Windows 上会被截断，统一判为非法
        Assert.assertFalse(FileChooserUtil.isValidName("trailing."));
    }

    @Test
    public void testSaveOption() {
        // 保存模式强制为单文件，忽略多选与排斥
        FileChooserOption option = new FileChooserOption(FileChooserMode.MIXED)
                .setMultiple(true).setExclusive(true)
                .setSave(true);
        Assert.assertTrue(option.isSave());
        Assert.assertEquals(FileChooserMode.FILE, option.getMode());
        Assert.assertFalse(option.isMultiple());
        Assert.assertFalse(option.isExclusive());
        // 关闭保存模式后原有参数不会被强制改变（但已被重置）
        option.setSave(false);
        Assert.assertFalse(option.isSave());
        Assert.assertEquals(FileChooserMode.FILE, option.getMode());
        // 默认非保存模式
        Assert.assertFalse(new FileChooserOption().isSave());
    }

    @Test
    public void testViewOption() {
        // 默认列表视图
        Assert.assertEquals(FileChooserView.LIST, new FileChooserOption().getView());
        // 可设置网格视图
        Assert.assertEquals(FileChooserView.GRID,
                new FileChooserOption().setView(FileChooserView.GRID).getView());
        // 空值回退到列表视图
        Assert.assertEquals(FileChooserView.LIST,
                new FileChooserOption().setView(FileChooserView.GRID).setView(null).getView());
        // FXChooser 由配置构造时透传视图
        FXChooser chooser = new FXChooser(new FileChooserOption().setView(FileChooserView.GRID));
        Assert.assertEquals(FileChooserView.GRID, chooser.getView());
        Assert.assertEquals(FileChooserView.LIST, new FXChooser().getView());
    }

    @Test
    public void testPathsText() {
        File a = new File(this.tempDir.toFile(), "a.txt");
        File b = new File(this.tempDir.toFile(), "b.txt");
        // 单个路径就是绝对路径本身
        Assert.assertEquals(a.getAbsolutePath(), FileChooserUtil.pathsText(List.of(a)));
        // 多个路径按行分隔
        Assert.assertEquals(a.getAbsolutePath() + System.lineSeparator() + b.getAbsolutePath(),
                FileChooserUtil.pathsText(List.of(a, b)));
        // 空列表返回空串
        Assert.assertEquals("", FileChooserUtil.pathsText(List.of()));
        Assert.assertEquals("", FileChooserUtil.pathsText(null));
    }

    @Test
    public void testFileTypeGroup() {
        FileChooserUtil.FileGroupMode mode = FileChooserUtil.FileGroupMode.TYPE;
        Assert.assertEquals(FileChooserUtil.FileGroup.FOLDER, groupOf("folder", true));
        // 无扩展名归入「其他」
        Assert.assertEquals(FileChooserUtil.FileGroup.OTHER, groupOf("song", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.OTHER, groupOf("README", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.AUDIO, groupOf("song.mp3", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.VIDEO, groupOf("movie.mp4", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.DOCUMENT, groupOf("doc.pdf", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.PROGRAM, groupOf("run.sh", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.PROGRAM, groupOf("hello.py", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.ARCHIVE, groupOf("pack.zip", false));
        Assert.assertEquals(FileChooserUtil.FileGroup.OTHER, groupOf("unknown.xyz", false));
        Assert.assertNull(FileChooserUtil.group(FileChooserEntry.group("分组"), mode));
    }

    private FileChooserUtil.FileGroup groupOf(String name, boolean directory) {
        File file = this.tempDir.resolve(name).toFile();
        if (directory) {
            Assert.assertTrue(file.mkdirs());
        } else {
            try {
                Files.write(file.toPath(), new byte[]{1});
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
        return FileChooserUtil.group(FileChooserEntry.of(file), FileChooserUtil.FileGroupMode.TYPE);
    }

    @Test
    public void testTimeGroup() {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now();
        long now = today.atTime(12, 0).atZone(zone).toInstant().toEpochMilli();
        Assert.assertEquals(FileChooserUtil.FileGroup.TODAY, FileChooserUtil.timeGroup(now, now));
        Assert.assertEquals(FileChooserUtil.FileGroup.YESTERDAY,
                FileChooserUtil.timeGroup(at(today.minusDays(1)), now));
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        if (!monday.equals(today) && !monday.equals(today.minusDays(1))) {
            Assert.assertEquals(FileChooserUtil.FileGroup.THIS_WEEK,
                    FileChooserUtil.timeGroup(at(monday), now));
        }
        LocalDate lastMonth = YearMonth.from(today).minusMonths(1).atDay(15);
        if (!lastMonth.isAfter(today.minusDays(2)) && !lastMonth.with(DayOfWeek.MONDAY).equals(monday)) {
            Assert.assertEquals(FileChooserUtil.FileGroup.LAST_MONTH,
                    FileChooserUtil.timeGroup(at(lastMonth), now));
        }
        if (today.getMonthValue() > 1 || today.getDayOfYear() > 3) {
            LocalDate earlier = today.withDayOfYear(1);
            if (!earlier.isAfter(today.minusDays(2)) && !earlier.with(DayOfWeek.MONDAY).equals(monday)) {
                Assert.assertEquals(FileChooserUtil.FileGroup.EARLIER_THIS_YEAR,
                        FileChooserUtil.timeGroup(at(earlier), now));
            }
        }
        Assert.assertEquals(FileChooserUtil.FileGroup.LONG_AGO,
                FileChooserUtil.timeGroup(at(today.minusYears(1)), now));
        Assert.assertEquals(FileChooserUtil.FileGroup.LONG_AGO, FileChooserUtil.timeGroup(0, now));
    }

    private long at(LocalDate date) {
        return date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    @Test
    public void testSizeGroup() {
        Assert.assertEquals(FileChooserUtil.FileGroup.FOLDER, FileChooserUtil.sizeGroup(0, true));
        Assert.assertEquals(FileChooserUtil.FileGroup.TINY, FileChooserUtil.sizeGroup(0, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.TINY, FileChooserUtil.sizeGroup(128 * 1024 - 1, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.SMALL, FileChooserUtil.sizeGroup(128 * 1024, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.SMALL, FileChooserUtil.sizeGroup(1024 * 1024 - 1, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.MEDIUM, FileChooserUtil.sizeGroup(1024 * 1024, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.MEDIUM, FileChooserUtil.sizeGroup(16L * 1024 * 1024 - 1, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.LARGE, FileChooserUtil.sizeGroup(16L * 1024 * 1024, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.LARGE, FileChooserUtil.sizeGroup(128L * 1024 * 1024 - 1, false));
        Assert.assertEquals(FileChooserUtil.FileGroup.HUGE, FileChooserUtil.sizeGroup(128L * 1024 * 1024, false));
    }

    @Test
    public void testNameGroup() {
        Assert.assertEquals("Y", FileChooserUtil.nameGroup("音乐.mp3"));
        Assert.assertEquals("Z", FileChooserUtil.nameGroup("中文.md"));
        Assert.assertEquals("C", FileChooserUtil.nameGroup("测试.txt"));
        Assert.assertEquals("A", FileChooserUtil.nameGroup("App.exe"));
        Assert.assertEquals("S", FileChooserUtil.nameGroup("SD 卡"));
        Assert.assertEquals("E", FileChooserUtil.nameGroup("éclair.txt"));
        Assert.assertEquals("#", FileChooserUtil.nameGroup("123.txt"));
        Assert.assertEquals("#", FileChooserUtil.nameGroup("#note"));
        Assert.assertEquals("#", FileChooserUtil.nameGroup(null));
        Assert.assertEquals("#", FileChooserUtil.nameGroup(""));
    }

    @Test
    public void testGroupKeys() {
        Assert.assertTrue(FileChooserUtil.groupKeys(FileChooserUtil.FileGroupMode.NONE).isEmpty());
        Assert.assertEquals(List.of("FOLDER", "FILE"),
                FileChooserUtil.groupKeys(FileChooserUtil.FileGroupMode.KIND));
        Assert.assertEquals(List.of("FOLDER", "AUDIO", "VIDEO", "DOCUMENT", "PROGRAM", "ARCHIVE", "OTHER"),
                FileChooserUtil.groupKeys(FileChooserUtil.FileGroupMode.TYPE));
        Assert.assertEquals(List.of("TODAY", "YESTERDAY", "THIS_WEEK", "LAST_MONTH", "EARLIER_THIS_YEAR", "LONG_AGO"),
                FileChooserUtil.groupKeys(FileChooserUtil.FileGroupMode.TIME));
        List<String> nameKeys = FileChooserUtil.groupKeys(FileChooserUtil.FileGroupMode.NAME);
        Assert.assertEquals(27, nameKeys.size());
        Assert.assertEquals("#", nameKeys.get(0));
        Assert.assertEquals("A", nameKeys.get(1));
        Assert.assertEquals("Z", nameKeys.get(26));
        FileChooserEntry header = FileChooserEntry.group("音乐");
        Assert.assertTrue(header.isGroupHeader());
        Assert.assertEquals("音乐", header.getGroupLabel());
        Assert.assertEquals("", header.getSizeText());
        Assert.assertEquals("", header.getTypeText());
        Assert.assertEquals("", header.getIconPath());
        Assert.assertNull(FileChooserUtil.groupKey(header, FileChooserUtil.FileGroupMode.TIME));
        Assert.assertNull(FileChooserUtil.groupKey(null, FileChooserUtil.FileGroupMode.NAME));
    }
}

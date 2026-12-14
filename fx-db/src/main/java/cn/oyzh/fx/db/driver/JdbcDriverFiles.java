package cn.oyzh.fx.db.driver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * JDBC 驱动文件操作的本地工具。
 *
 * <p>fx-db 通过已发布的 base-common 依赖编译，新增的公共工具不能要求下游
 * 必须先安装未发布的 base 版本；这里保留驱动安装需要的最小文件操作集合。</p>
 *
 * @author oyzh
 * @since 2026-12-15
 */
public final class JdbcDriverFiles {

    /**
     * 构造JdbcDriverFiles实例
     */
    private JdbcDriverFiles() {
    }

    /**
     * 校验目标路径位于根目录内，并检查已存在路径段的真实位置。
     *
     * @param root   根目录
     * @param target 目标路径
     * @return 规范化绝对路径
     * @throws IOException 路径越界或无法读取真实路径
     */
    public static Path ensureUnder(Path root, Path target) throws IOException {
        if (root == null || target == null) {
            throw new IOException("invalid driver path");
        }
        Path rootPath = root.toAbsolutePath().normalize();
        Path targetPath = target.toAbsolutePath().normalize();
        if (!targetPath.startsWith(rootPath)) {
            throw new IOException("path outside driver root: " + target);
        }
        Path realRoot = Files.exists(rootPath, LinkOption.NOFOLLOW_LINKS)
                ? rootPath.toRealPath() : rootPath;
        Path existing = targetPath;
        while (existing != null && !Files.exists(existing, LinkOption.NOFOLLOW_LINKS)) {
            if (existing.equals(rootPath)) {
                break;
            }
            existing = existing.getParent();
        }
        if (existing != null && Files.exists(existing, LinkOption.NOFOLLOW_LINKS)
                && (existing.equals(rootPath) || existing.startsWith(rootPath))) {
            Path realExisting = existing.toRealPath();
            if (!realExisting.equals(realRoot) && !realExisting.startsWith(realRoot)) {
                throw new IOException("path escapes driver root through symbolic link: " + target);
            }
        }
        return targetPath;
    }

    /**
     * 原子写入文本文件。
     *
     * @param file    目标文件
     * @param content 文件内容
     * @throws IOException 写入失败
     */
    public static void writeStringAtomic(Path file, String content) throws IOException {
        if (file == null) {
            throw new IOException("invalid file path");
        }
        Path target = file.toAbsolutePath().normalize();
        Path parent = target.getParent();
        if (parent == null) {
            throw new IOException("invalid file path: " + file);
        }
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "driver-", ".tmp");
        try {
            Files.writeString(temp, content == null ? "" : content, StandardCharsets.UTF_8);
            moveAtomic(temp, target);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /**
     * 同目录移动，优先使用原子移动。
     *
     * @param source 来源
     * @param target 目标
     * @throws IOException 移动失败
     */
    public static void moveAtomic(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * 递归删除目录，不跟随软链接。
     *
     * @param path 目录
     * @throws IOException 删除失败
     */
    public static void deleteRecursively(Path path) throws IOException {
        if (path == null || !Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(path)) {
            for (Path item : stream.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(item);
            }
        }
    }
}

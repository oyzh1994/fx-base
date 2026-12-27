package cn.oyzh.fx.tty.ghostty;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipInputStream;

/**
 * ResourceCache 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class ResourceCache {
    private static final ConcurrentHashMap<Resource, Path> CACHE = new ConcurrentHashMap<>();

    /**
     * 构造ResourceCache实例
     */
    private ResourceCache() {}

    /**
     * 提取文件
     *
     * @param anchor 参数
     * @param resourcePath resource路径
     * @return 处理结果
     */
    static Path extractFile(Class<?> anchor, String resourcePath) {
        if (!resourcePath.startsWith("/")) {
            throw new IllegalArgumentException("Expected absolute resource path: " + resourcePath);
        }
        return CACHE.computeIfAbsent(new Resource(anchor, resourcePath), _ -> {
            try (InputStream input = anchor.getResourceAsStream(resourcePath)) {
                if (input == null) {
                    throw new IllegalStateException("Missing bundled resource: " + resourcePath);
                }
                byte[] bytes = input.readAllBytes();
                String digest = sha256(bytes);
                Path relative = Path.of(resourcePath.substring(1));
                if (relative.isAbsolute() || relative.normalize().startsWith("..")) {
                    throw new IllegalArgumentException("Unsafe resource path: " + resourcePath);
                }
                Path directory = cacheRoot().resolve("fx-tty").resolve(relative.getParent()).resolve(digest);
                Path target = directory.resolve(relative.getFileName());
                if (Files.isRegularFile(target) && Files.size(target) == bytes.length) {
                    return target;
                }
                Files.createDirectories(directory);
                Path temporary = Files.createTempFile(directory, relative.getFileName() + "-", ".tmp");
                try {
                    Files.write(temporary, bytes);
                    move(temporary, target);
                    return target;
                } catch (IOException | RuntimeException e) {
                    deleteQuietly(temporary, e);
                    throw e;
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to extract bundled resource: " + resourcePath, e);
            }
        });
    }

    /**
     * 提取ZIP
     *
     * @param anchor 参数
     * @param resourcePath resource路径
     * @return 处理结果
     */
    static Path extractZip(Class<?> anchor, String resourcePath) {
        if (!resourcePath.startsWith("/") || !resourcePath.endsWith(".zip")) {
            throw new IllegalArgumentException("Expected absolute zip resource path: " + resourcePath);
        }
        return CACHE.computeIfAbsent(new Resource(anchor, resourcePath), _ -> {
            try (InputStream input = anchor.getResourceAsStream(resourcePath)) {
                if (input == null) {
                    throw new IllegalStateException("Missing bundled resource: " + resourcePath);
                }
                byte[] bytes = input.readAllBytes();
                String digest = sha256(bytes);
                Path cachePath = Path.of(resourcePath.substring(1, resourcePath.length() - ".zip".length()));
                if (cachePath.isAbsolute() || cachePath.normalize().startsWith("..")) {
                    throw new IllegalArgumentException("Unsafe resource path: " + resourcePath);
                }
                Path directory = cacheRoot().resolve("fx-tty").resolve(cachePath).resolve(digest);
                if (Files.isDirectory(directory)) {
                    return directory;
                }
                Files.createDirectories(directory.getParent());
                Path temporary = Files.createTempDirectory(directory.getParent(), directory.getFileName() + "-");
                try {
                    unzip(bytes, temporary);
                    move(temporary, directory);
                    return directory;
                } catch (IOException | RuntimeException e) {
                    deleteQuietly(temporary, e);
                    throw e;
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to extract bundled resource: " + resourcePath, e);
            }
        });
    }

    private record Resource(Class<?> anchor, String path) {}

    /**
     * 获取缓存根
     *
     * @return 处理结果
     */
    private static Path cacheRoot() {
        switch (HostPlatform.CURRENT.os()) {
            case WINDOWS -> {
                String localAppData = System.getenv("LOCALAPPDATA");
                if (localAppData != null && !localAppData.isBlank()) {
                    return Path.of(localAppData);
                }
            }
            case MACOS -> {
                return Path.of(System.getProperty("user.home"), "Library", "Caches");
            }
            case LINUX -> {
                String xdgCacheHome = System.getenv("XDG_CACHE_HOME");
                if (xdgCacheHome != null && !xdgCacheHome.isBlank()) {
                    return Path.of(xdgCacheHome);
                }
            }
        }
        return Path.of(System.getProperty("user.home"), ".cache");
    }

    /**
     * 执行unzip处理
     *
     * @param bytes 字节数组
     * @param destination 参数
     * @throws IOException 异常
     */
    private static void unzip(byte[] bytes, Path destination) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                Path resolved = destination.resolve(entry.getName()).normalize();
                if (!resolved.startsWith(destination)) {
                    throw new IOException("zip entry escapes destination: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(resolved);
                    continue;
                }
                Files.createDirectories(resolved.getParent());
                Files.copy(zip, resolved, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    /**
     * 移动
     *
     * @param source 来源
     * @param target 目标
     * @throws IOException 异常
     */
    private static void move(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException _) {
            moveNonAtomic(source, target);
        } catch (FileAlreadyExistsException _) {
            moveOverIncomplete(source, target);
        }
    }

    /**
     * 移动NonAtomic
     *
     * @param source 来源
     * @param target 目标
     * @throws IOException 异常
     */
    private static void moveNonAtomic(Path source, Path target) throws IOException {
        try {
            Files.move(source, target);
        } catch (FileAlreadyExistsException _) {
            moveOverIncomplete(source, target);
        }
    }

    /**
     * 移动OverIncomplete
     *
     * @param source 来源
     * @param target 目标
     * @throws IOException 异常
     */
    private static void moveOverIncomplete(Path source, Path target) throws IOException {
        if (Files.isDirectory(target)) {
            deleteDirectory(source);
            return;
        }
        deleteDirectory(target);
        Files.move(source, target);
    }

    /**
     * 删除Quietly
     *
     * @param path 路径
     * @param cause 异常
     */
    private static void deleteQuietly(Path path, Exception cause) {
        try {
            deleteDirectory(path);
        } catch (IOException suppressed) {
            cause.addSuppressed(suppressed);
        }
    }

    /**
     * 删除目录
     *
     * @param path 路径
     * @throws IOException 异常
     */
    private static void deleteDirectory(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        Files.walkFileTree(path, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                if (exc != null) {
                    throw exc;
                }
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    /**
     * 获取sha256
     *
     * @param bytes 字节数组
     * @return 结果字符串
     */
    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}

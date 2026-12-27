package cn.oyzh.fx.tty.ghostty;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.file.Files;
import java.nio.file.Path;

import cn.oyzh.fx.tty.ghostty.bindings.GhosttySysDecodePngFn;
import cn.oyzh.fx.tty.ghostty.bindings.ghostty_vt_h;

/**
 * NativeLibrary 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class NativeLibrary {
    private static final Arena CALLBACK_ARENA = Arena.global();
    private static final Path PATH = extractAndLoad();
    private static final MemorySegment PNG_DECODER = installPngDecoder();

    /**
     * 构造NativeLibrary实例
     */
    private NativeLibrary() {}

    /**
     * 确保Loaded
     */
    static void ensureLoaded() {
        PATH.toString();
        PNG_DECODER.address();
    }

    /**
     * 提取加载
     *
     * @return 处理结果
     */
    private static Path extractAndLoad() {
        HostPlatform platform = HostPlatform.CURRENT;

        String os = switch (platform.os()) {
            case WINDOWS -> "windows";
            case MACOS -> "macos";
            case LINUX -> "linux";
        };
        String ext = switch (platform.os()) {
            case WINDOWS -> "dll";
            case MACOS -> "dylib";
            case LINUX -> "so";
        };
        String arch = switch (platform.arch()) {
            case X86_64 -> "x86_64";
            case AARCH64 -> "aarch64";
        };

        String platformId = os + "-" + arch;
        String fileName = "libghostty-vt-" + platformId + "." + ext;
        Path library = ResourceCache.extractFile(
                ghostty_vt_h.class, "/ghostty/" + platformId + "/" + fileName);
        if (!Files.isRegularFile(library)) {
            throw new IllegalStateException("Missing native library in extracted bundle: " + library);
        }
        System.load(library.toAbsolutePath().toString());
        return library;
    }

    /**
     * 获取installPngDecoder
     *
     * @return 处理结果
     */
    private static MemorySegment installPngDecoder() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment supported = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            if (ghostty_vt_h.ghostty_build_info(
                    ghostty_vt_h.GHOSTTY_BUILD_INFO_KITTY_GRAPHICS(),
                    supported) != ghostty_vt_h.GHOSTTY_SUCCESS()
                    || !supported.get(ValueLayout.JAVA_BOOLEAN, 0)) {
                throw new IllegalStateException("Bundled libghostty does not support Kitty graphics");
            }
        }

        MemorySegment decoder = GhosttySysDecodePngFn.allocate(PngDecoder::decode, CALLBACK_ARENA);
        if (ghostty_vt_h.ghostty_sys_set(
                ghostty_vt_h.GHOSTTY_SYS_OPT_DECODE_PNG(),
                decoder) != ghostty_vt_h.GHOSTTY_SUCCESS()) {
            throw new IllegalStateException("Failed to install libghostty PNG decoder");
        }
        return decoder;
    }
}

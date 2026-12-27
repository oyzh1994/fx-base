package cn.oyzh.fx.tty.ghostty;

/**
 * HostPlatform 数据结构。
 *
 * @author oyzh
 * @since 2026-11-11
 */
record HostPlatform(OS os, Arch arch) {
    static final HostPlatform CURRENT = detect();

    /**
     * 获取detect
     *
     * @return 处理结果
     */
    private static HostPlatform detect() {
        String osName = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        HostPlatform.OS os = osName.contains("mac") || osName.contains("darwin")
                ? OS.MACOS
                : osName.contains("win")
                        ? OS.WINDOWS
                        : OS.LINUX;
        String archName = System.getProperty("os.arch", "").toLowerCase(java.util.Locale.ROOT);
        HostPlatform.Arch arch = switch (archName) {
            case "x8664", "amd64", "x86_64" -> Arch.X86_64;
            case "aarch64", "arm64" -> Arch.AARCH64;
            default -> throw new IllegalStateException("Unsupported os.arch: " + archName);
        };
        return new HostPlatform(os, arch);
    }

    enum OS {
        WINDOWS,
        MACOS,
        LINUX
    }

    enum Arch {
        X86_64,
        AARCH64
    }
}

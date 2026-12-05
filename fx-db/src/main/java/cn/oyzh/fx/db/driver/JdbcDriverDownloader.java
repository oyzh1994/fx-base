package cn.oyzh.fx.db.driver;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Maven 仓库下载：多镜像探测、择优、摘要校验。
 *
 * <p>镜像地址由驱动清单提供。下载前并发测速，按延迟从低到高尝试；
 * 同一镜像内完成摘要与正文下载，避免跨镜像摘要不一致。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public final class JdbcDriverDownloader {

    /**
     * 探测用轻量文件。
     */
    private static final String PROBE_PATH = "com/h2database/h2/maven-metadata.xml";

    private static final Pattern RELEASE_PATTERN = Pattern.compile("<release>([^<]+)</release>");

    private static final Pattern VERSION_PATTERN = Pattern.compile("<version>([^<]+)</version>");

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

    private static final HttpClient PROBE_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

    private static final Object CACHE_LOCK = new Object();

    private static final long CACHE_TTL_MS = 30L * 60 * 1000;

    private static volatile List<JdbcDriverMirror> cachedOrder;

    private static volatile String cachedSignature;

    private static volatile long cachedAt;

    private static final Map<String, VersionCache> VERSION_CACHE = new ConcurrentHashMap<>();

    private static final long VERSION_CACHE_TTL_MS = 30L * 60 * 1000;

    /**
     * 构造JdbcDriverDownloader实例
     */
    private JdbcDriverDownloader() {
    }

    /**
     * 探测镜像延迟，按最快优先排序。结果缓存 30 分钟。
     *
     * @param mirrors 清单配置的镜像
     * @return 按优先级排序的镜像列表
     */
    public static List<JdbcDriverMirror> probeMirrors(List<JdbcDriverMirror> mirrors) {
        List<JdbcDriverMirror> configured = sanitizeMirrors(mirrors);
        if (configured.isEmpty()) {
            return List.of();
        }
        String signature = mirrorSignature(configured);
        long now = System.currentTimeMillis();
        List<JdbcDriverMirror> cached = cachedOrder;
        if (cached != null && !cached.isEmpty() && signature.equals(cachedSignature)
                && now - cachedAt < CACHE_TTL_MS) {
            return cached;
        }
        synchronized (CACHE_LOCK) {
            cached = cachedOrder;
            if (cached != null && !cached.isEmpty() && signature.equals(cachedSignature)
                    && System.currentTimeMillis() - cachedAt < CACHE_TTL_MS) {
                return cached;
            }
            List<MirrorProbe> probes = new ArrayList<>();
            ExecutorService executor = Executors.newFixedThreadPool(configured.size());
            try {
                List<CompletableFuture<MirrorProbe>> futures = new ArrayList<>();
                for (JdbcDriverMirror mirror : configured) {
                    futures.add(CompletableFuture.supplyAsync(() -> probeOne(mirror), executor));
                }
                for (int i = 0; i < futures.size(); i++) {
                    try {
                        MirrorProbe probe = futures.get(i).get(4, TimeUnit.SECONDS);
                        probes.add(probe == null
                                ? new MirrorProbe(configured.get(i), Long.MAX_VALUE) : probe);
                    } catch (Exception ex) {
                        probes.add(new MirrorProbe(configured.get(i), Long.MAX_VALUE));
                        JulLog.debug("driver mirror probe failed: " + ex.getMessage());
                    }
                }
            } finally {
                executor.shutdownNow();
            }
            boolean mainland = isMainland();
            List<JdbcDriverMirror> order = orderMirrors(probes, mainland);
            JulLog.debug("driver mirror order: " + order);
            cachedOrder = List.copyOf(order);
            cachedSignature = signature;
            cachedAt = System.currentTimeMillis();
            return cachedOrder;
        }
    }

    /**
     * 清除镜像探测缓存，下次操作重新探测。
     */
    public static void resetMirrors() {
        synchronized (CACHE_LOCK) {
            cachedOrder = null;
            cachedSignature = null;
            cachedAt = 0;
        }
    }

    /**
     * 按探测延迟排序镜像，延迟相同时按当前网络的镜像归属优先。
     *
     * <p>探测失败与未测速的镜像都记为最大延迟，此时用归属做次级排序：
     * 中国大陆网络优先国内镜像、其他网络优先海外镜像，避免兜底顺序退化为配置顺序。</p>
     *
     * @param probes   探测结果
     * @param mainland 是否按中国大陆网络处理
     * @return 按优先级排序的镜像列表
     */
    static List<JdbcDriverMirror> orderMirrors(List<MirrorProbe> probes, boolean mainland) {
        if (probes == null || probes.isEmpty()) {
            return List.of();
        }
        List<MirrorProbe> sorted = new ArrayList<>(probes);
        sorted.sort(Comparator.comparingLong(MirrorProbe::latency)
                .thenComparingInt(probe -> regionRank(probe.mirror(), mainland)));
        List<JdbcDriverMirror> order = new ArrayList<>(sorted.size());
        for (MirrorProbe probe : sorted) {
            order.add(probe.mirror());
        }
        return order;
    }

    /**
     * 镜像归属与当前网络一致时优先。
     *
     * @param mirror   镜像
     * @param mainland 是否按中国大陆网络处理
     * @return 排序权重
     */
    private static int regionRank(JdbcDriverMirror mirror, boolean mainland) {
        return mirror.domestic() == mainland ? 0 : 1;
    }

    /**
     * 当前环境是否按中国大陆网络处理。
     *
     * @return 大陆返回 true
     */
    public static boolean isMainland() {
        String region = System.getProperty("jdbc.driver.mirrorRegion", "").trim().toLowerCase(Locale.ROOT);
        if ("cn".equals(region) || "china".equals(region)) {
            return true;
        }
        if ("global".equals(region) || "overseas".equals(region)) {
            return false;
        }
        String country = Locale.getDefault().getCountry();
        if ("CN".equalsIgnoreCase(country)) {
            return true;
        }
        String zone = java.util.TimeZone.getDefault().getID();
        return zone.startsWith("Asia/Shanghai") || zone.startsWith("Asia/Chongqing")
                || zone.startsWith("Asia/Harbin") || zone.startsWith("Asia/Urumqi");
    }

    /**
     * 下载 jar 并校验摘要，自动按镜像优先级逐个尝试。
     *
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param coordinate    Maven 坐标
     * @param target        落地文件
     * @param mirrors       清单配置的镜像
     * @param progress      进度回调，可为 null
     * @throws Exception 全部镜像下载失败
     */
    public static void download(String preferredBase, String coordinate, Path target,
                                List<JdbcDriverMirror> mirrors,
                                Consumer<String> progress) throws Exception {
        if (JdbcDriverCoordinate.parse(coordinate) == null) {
            throw new IllegalArgumentException("invalid maven coordinate: " + coordinate);
        }
        if (target == null || target.getParent() == null) {
            throw new IllegalArgumentException("invalid target path");
        }
        Exception lastError = null;
        for (String base : orderedBases(preferredBase, mirrors)) {
            try {
                downloadFromBase(base, coordinate, target, progress);
                return;
            } catch (Exception ex) {
                lastError = ex;
                JulLog.debug("driver download from " + base + " failed: " + ex.getMessage());
            }
        }
        throw new IOException("download from all mirrors failed: "
                + (lastError == null ? "unknown" : lastError.getMessage()), lastError);
    }

    /**
     * 读取最新版本；先按镜像顺序取元数据，再按版本线过滤。
     *
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param groupId       groupId
     * @param artifactId    artifactId
     * @param versionPrefix 版本线前缀，例如 2.5.，可为空
     * @param mirrors       清单配置的镜像
     * @return 最新版本，未找到返回 null
     * @throws Exception 网络异常
     */
    public static String latestVersion(String preferredBase, String groupId, String artifactId,
                                       List<JdbcDriverMirror> mirrors,
                                       String versionPrefix) throws Exception {
        List<String> versions = versions(preferredBase, groupId, artifactId, mirrors);
        if (versions.isEmpty()) {
            return null;
        }
        String prefix = versionPrefix == null ? "" : versionPrefix.trim();
        if (prefix.isEmpty()) {
            String release = latestRelease(preferredBase, groupId, artifactId, mirrors);
            if (release != null) {
                return release;
            }
            versions.sort(JdbcDriverUtil.versionComparator());
            return versions.get(versions.size() - 1);
        }
        List<String> filtered = versions.stream()
                .filter(version -> version.startsWith(prefix))
                .sorted(JdbcDriverUtil.versionComparator())
                .toList();
        return filtered.isEmpty() ? null : filtered.get(filtered.size() - 1);
    }

    /**
     * 校验版本是否存在于仓库元数据。
     *
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param coordinate    Maven 坐标
     * @param mirrors       清单配置的镜像
     * @return 存在返回 true
     * @throws Exception 网络异常
     */
    public static boolean versionExists(String preferredBase, String coordinate,
                                        List<JdbcDriverMirror> mirrors) throws Exception {
        JdbcDriverCoordinate.Parsed parsed = JdbcDriverCoordinate.parse(coordinate);
        if (parsed == null) {
            return false;
        }
        return versions(preferredBase, parsed.groupId(), parsed.artifactId(), mirrors)
                .contains(parsed.version());
    }

    /**
     * 读取指定 Maven 坐标对应的 POM。
     *
     * @param preferredBase 首选仓库地址
     * @param coordinate    Maven 坐标
     * @param mirrors       镜像
     * @return POM 文本，未找到返回 null
     * @throws Exception 网络异常
     */
    public static String pom(String preferredBase, String coordinate,
                             List<JdbcDriverMirror> mirrors) throws Exception {
        JdbcDriverCoordinate.Parsed parsed = JdbcDriverCoordinate.parse(coordinate);
        if (parsed == null) {
            throw new IllegalArgumentException("invalid maven coordinate: " + coordinate);
        }
        String relative = parsed.groupId().replace('.', '/') + "/"
                + parsed.artifactId() + "/" + parsed.version() + "/"
                + parsed.artifactId() + "-" + parsed.version() + ".pom";
        for (String base : orderedBases(preferredBase, mirrors)) {
            try {
                String xml = fetchText(base, relative);
                if (StringUtil.isNotBlank(xml)) {
                    return xml;
                }
            } catch (Exception ex) {
                JulLog.debug("driver POM from " + base + " failed: " + ex.getMessage());
            }
        }
        return null;
    }

    /**
     * 列出仓库中的全部版本。
     *
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param groupId       groupId
     * @param artifactId    artifactId
     * @param mirrors       清单配置的镜像
     * @return 版本列表
     * @throws Exception 网络异常
     */
    public static List<String> versions(String preferredBase, String groupId, String artifactId,
                                        List<JdbcDriverMirror> mirrors) throws Exception {
        List<JdbcDriverMirror> configuredMirrors = sanitizeMirrors(mirrors);
        String cacheKey = JdbcDriverCoordinate.normalizeBase(preferredBase) + "|"
                + mirrorSignature(configuredMirrors) + "|" + groupId + ":" + artifactId;
        VersionCache cached = VERSION_CACHE.get(cacheKey);
        if (cached != null && System.currentTimeMillis() - cached.cachedAt() < VERSION_CACHE_TTL_MS) {
            return cached.versions();
        }
        String relative = groupId.replace('.', '/') + "/" + artifactId + "/maven-metadata.xml";
        List<String> bases = metadataBases(preferredBase, configuredMirrors);
        if (bases.isEmpty()) {
            return List.of();
        }
        ExecutorService executor = Executors.newFixedThreadPool(bases.size());
        try {
            ExecutorCompletionService<MetadataResult> completion =
                    new ExecutorCompletionService<>(executor);
            for (String base : bases) {
                completion.submit(() -> new MetadataResult(base, parseVersions(
                        fetchTextUrl(base + "/" + relative, Duration.ofSeconds(5)))));
            }
            long deadline = System.currentTimeMillis() + 6000;
            for (int i = 0; i < bases.size(); i++) {
                long wait = Math.max(1, deadline - System.currentTimeMillis());
                Future<MetadataResult> future = completion.poll(wait, TimeUnit.MILLISECONDS);
                if (future == null) {
                    break;
                }
                try {
                    MetadataResult result = future.get();
                    if (!result.versions().isEmpty()) {
                        List<String> versions = List.copyOf(result.versions());
                        VERSION_CACHE.put(cacheKey, new VersionCache(versions, System.currentTimeMillis()));
                        return versions;
                    }
                } catch (Exception ex) {
                    JulLog.debug("driver metadata result failed: " + ex.getMessage());
                }
            }
        } finally {
            executor.shutdownNow();
        }
        JulLog.debug("driver metadata unavailable: " + groupId + ":" + artifactId);
        return List.of();
    }

    /**
     * 获取metadataBases
     *
     * @param preferredBase preferredBase
     * @param mirrors 参数
     * @return 结果字符串
     */
    private static List<String> metadataBases(String preferredBase, List<JdbcDriverMirror> mirrors) {
        List<String> bases = new ArrayList<>();
        String preferred = JdbcDriverCoordinate.normalizeBase(preferredBase);
        if (preferred != null) {
            bases.add(preferred);
        }
        for (JdbcDriverMirror mirror : mirrors) {
            if (!bases.contains(mirror.baseUrl())) {
                bases.add(mirror.baseUrl());
            }
        }
        return bases;
    }

    /**
     * 解析Versions
     *
     * @param xml XML
     * @return 结果字符串
     */
    private static List<String> parseVersions(String xml) {
        if (StringUtil.isBlank(xml)) {
            return List.of();
        }
        Set<String> versions = new LinkedHashSet<>();
        Matcher matcher = VERSION_PATTERN.matcher(xml);
        while (matcher.find()) {
            versions.add(matcher.group(1).trim());
        }
        return new ArrayList<>(versions);
    }

    /**
     * 获取latestRelease
     *
     * @param preferredBase preferredBase
     * @param groupId 组标识
     * @param artifactId artifact标识
     * @param mirrors 参数
     * @return 结果字符串
     * @throws Exception 异常
     */
    private static String latestRelease(String preferredBase, String groupId, String artifactId,
                                        List<JdbcDriverMirror> mirrors) throws Exception {
        String relative = groupId.replace('.', '/') + "/" + artifactId + "/maven-metadata.xml";
        for (String base : orderedBases(preferredBase, mirrors)) {
            String xml = fetchText(base, relative);
            if (StringUtil.isBlank(xml)) {
                continue;
            }
            Matcher matcher = RELEASE_PATTERN.matcher(xml);
            if (matcher.find()) {
                return matcher.group(1).trim();
            }
        }
        return null;
    }

    /**
     * 获取orderedBases
     *
     * @param preferredBase preferredBase
     * @param mirrors 参数
     * @return 结果字符串
     */
    private static List<String> orderedBases(String preferredBase, List<JdbcDriverMirror> mirrors) {
        String base = JdbcDriverCoordinate.normalizeBase(preferredBase);
        List<String> bases = new ArrayList<>();
        if (base != null) {
            bases.add(base);
        }
        for (JdbcDriverMirror mirror : probeMirrors(mirrors)) {
            if (!bases.contains(mirror.baseUrl())) {
                bases.add(mirror.baseUrl());
            }
        }
        return bases;
    }

    /**
     * 清理Mirrors
     *
     * @param mirrors 参数
     * @return 结果集合
     */
    private static List<JdbcDriverMirror> sanitizeMirrors(List<JdbcDriverMirror> mirrors) {
        if (mirrors == null || mirrors.isEmpty()) {
            return List.of();
        }
        Set<String> bases = new LinkedHashSet<>();
        List<JdbcDriverMirror> result = new ArrayList<>();
        for (JdbcDriverMirror mirror : mirrors) {
            if (mirror == null) {
                continue;
            }
            String base = JdbcDriverCoordinate.normalizeBase(mirror.baseUrl());
            if (StringUtil.isBlank(base) || !bases.add(base)) {
                continue;
            }
            String name = StringUtil.isBlank(mirror.name()) ? base : mirror.name();
            result.add(new JdbcDriverMirror(name, base, mirror.domestic()));
        }
        return result;
    }

    /**
     * 获取mirrorSignature
     *
     * @param mirrors 参数
     * @return 结果字符串
     */
    private static String mirrorSignature(List<JdbcDriverMirror> mirrors) {
        StringBuilder signature = new StringBuilder();
        for (JdbcDriverMirror mirror : mirrors) {
            signature.append(mirror.name()).append('|')
                    .append(mirror.baseUrl()).append('|')
                    .append(mirror.domestic()).append('\n');
        }
        return signature.toString();
    }

    /**
     * 获取probeOne
     *
     * @param mirror 参数
     * @return 处理结果
     */
    private static MirrorProbe probeOne(JdbcDriverMirror mirror) {
        long start = System.nanoTime();
        try {
            URI uri = URI.create(mirror.baseUrl() + "/" + PROBE_PATH);
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(3))
                    .header("User-Agent", "EasyShell-Driver-Manager")
                    .GET()
                    .build();
            HttpResponse<Void> response = PROBE_CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
            if (!isHttps(response.uri()) || response.statusCode() != 200) {
                return null;
            }
            long latency = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            return new MirrorProbe(mirror, latency);
        } catch (Exception ex) {
            JulLog.debug("driver mirror " + mirror.name() + " unreachable: " + ex.getMessage());
            return null;
        }
    }

    /**
     * 下载FromBase
     *
     * @param base 参数
     * @param coordinate 参数
     * @param target 目标
     * @param progress 参数
     * @throws Exception 异常
     */
    private static void downloadFromBase(String base, String coordinate, Path target,
                                         Consumer<String> progress) throws Exception {
        String url = JdbcDriverCoordinate.downloadUrl(base, coordinate);
        if (url == null) {
            throw new IllegalArgumentException("invalid maven coordinate: " + coordinate);
        }
        // 摘要与正文必须来自同一镜像；摘要缺失视为该镜像不可用。
        String sha256 = fetchTextUrl(url + ".sha256");
        String sha1 = sha256 == null ? fetchTextUrl(url + ".sha1") : null;
        String algorithm = sha256 != null ? "SHA-256" : "SHA-1";
        String expected = sha256 != null ? sha256 : sha1;
        if (StringUtil.isBlank(expected)) {
            throw new IOException("checksum not available: " + url);
        }
        expected = expected.trim().split("\\s+")[0].toLowerCase(Locale.ROOT);
        if (!expected.matches("[0-9a-f]{40}|[0-9a-f]{64}")) {
            throw new IOException("invalid checksum: " + expected);
        }
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), "driver-", ".part");
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofMinutes(5))
                    .header("User-Agent", "EasyShell-Driver-Manager")
                    .GET()
                    .build();
            HttpResponse<InputStream> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (!isHttps(response.uri()) || response.statusCode() != 200) {
                throw new IOException("download failed: HTTP " + response.statusCode() + " " + url);
            }
            long contentLength = response.headers().firstValueAsLong("content-length").orElse(-1);
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            long total = 0;
            byte[] buffer = new byte[64 * 1024];
            try (InputStream input = response.body();
                 java.io.OutputStream output = Files.newOutputStream(temp)) {
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                    digest.update(buffer, 0, read);
                    total += read;
                    if (progress != null && contentLength > 0) {
                        int percent = (int) Math.min(100, total * 100 / contentLength);
                        progress.accept(percent + "%");
                    }
                }
            }
            String actual = HexFormat.of().formatHex(digest.digest());
            if (!expected.equals(actual)) {
                throw new IOException("checksum mismatch: expected " + expected + ", actual " + actual);
            }
            move(temp, target);
            if (progress != null) {
                progress.accept("100%");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("download interrupted", ex);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /**
     * 获取fetch文本
     *
     * @param base 参数
     * @param relative 参数
     * @return 结果字符串
     * @throws Exception 异常
     */
    private static String fetchText(String base, String relative) throws Exception {
        return fetchTextUrl(base + "/" + relative);
    }

    /**
     * 获取fetch文本URL
     *
     * @param url URL
     * @return 结果字符串
     * @throws Exception 异常
     */
    private static String fetchTextUrl(String url) throws Exception {
        return fetchTextUrl(url, Duration.ofSeconds(15));
    }

    /**
     * 获取fetch文本URL
     *
     * @param url URL
     * @param timeout 超时时间
     * @return 结果字符串
     * @throws Exception 异常
     */
    private static String fetchTextUrl(String url, Duration timeout) throws Exception {
        URI uri = URI.create(url);
        if (!isHttps(uri)) {
            throw new IOException("only https source is allowed: " + url);
        }
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(timeout)
                .header("User-Agent", "EasyShell-Driver-Manager")
                .GET()
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (!isHttps(response.uri()) || response.statusCode() != 200) {
            return null;
        }
        return response.body();
    }

    /**
     * 判断是否为Https
     *
     * @param uri URI
     * @return 是否满足条件
     */
    private static boolean isHttps(URI uri) {
        return uri != null && "https".equalsIgnoreCase(uri.getScheme());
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
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    record MirrorProbe(JdbcDriverMirror mirror, long latency) {
    }

    private record MetadataResult(String base, List<String> versions) {
    }

    private record VersionCache(List<String> versions, long cachedAt) {
    }
}

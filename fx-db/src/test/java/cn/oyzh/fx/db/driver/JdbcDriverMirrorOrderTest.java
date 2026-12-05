package cn.oyzh.fx.db.driver;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 驱动镜像排序测试。
 *
 * <p>延迟探测结果决定首选镜像；探测失败（延迟记为 {@link Long#MAX_VALUE}）的镜像
 * 必须按当前网络的镜像归属兜底，不能退化成配置顺序。</p>
 *
 * @since 2026-12-06
 */
public class JdbcDriverMirrorOrderTest {

    private static final JdbcDriverMirror ALIYUN =
            new JdbcDriverMirror("aliyun-public", "https://maven.aliyun.com/repository/public", true);

    private static final JdbcDriverMirror HUAWEI =
            new JdbcDriverMirror("huawei", "https://repo.huaweicloud.com/repository/maven", true);

    private static final JdbcDriverMirror CENTRAL =
            new JdbcDriverMirror("maven-central", "https://repo1.maven.org/maven2", false);

    private static final JdbcDriverMirror GOOGLE =
            new JdbcDriverMirror("google-central",
                    "https://maven-central.storage-download.googleapis.com/maven2", false);

    /**
     * 延迟低者优先，与归属无关
     */
    @Test
    public void fasterMirrorWinsAcrossRegion() {
        List<JdbcDriverMirror> order = JdbcDriverDownloader.orderMirrors(List.of(
                new JdbcDriverDownloader.MirrorProbe(ALIYUN, 320),
                new JdbcDriverDownloader.MirrorProbe(CENTRAL, 80)), true);
        assertEquals(CENTRAL, order.get(0));
        assertEquals(ALIYUN, order.get(1));
    }

    /**
     * 探测全部失败时，大陆网络优先国内镜像
     */
    @Test
    public void failedProbesFallBackToDomesticInMainland() {
        List<JdbcDriverMirror> order = JdbcDriverDownloader.orderMirrors(List.of(
                new JdbcDriverDownloader.MirrorProbe(CENTRAL, Long.MAX_VALUE),
                new JdbcDriverDownloader.MirrorProbe(GOOGLE, Long.MAX_VALUE),
                new JdbcDriverDownloader.MirrorProbe(HUAWEI, Long.MAX_VALUE),
                new JdbcDriverDownloader.MirrorProbe(ALIYUN, Long.MAX_VALUE)), true);
        assertEquals(2, order.stream().filter(JdbcDriverMirror::domestic).count());
        assertTrue(order.get(0).domestic());
        assertTrue(order.get(1).domestic());
        assertEquals(CENTRAL, order.get(2));
        assertEquals(GOOGLE, order.get(3));
    }

    /**
     * 探测全部失败时，海外网络优先海外镜像
     */
    @Test
    public void failedProbesFallBackToOverseasAbroad() {
        List<JdbcDriverMirror> order = JdbcDriverDownloader.orderMirrors(List.of(
                new JdbcDriverDownloader.MirrorProbe(HUAWEI, Long.MAX_VALUE),
                new JdbcDriverDownloader.MirrorProbe(CENTRAL, Long.MAX_VALUE),
                new JdbcDriverDownloader.MirrorProbe(ALIYUN, Long.MAX_VALUE),
                new JdbcDriverDownloader.MirrorProbe(GOOGLE, Long.MAX_VALUE)), false);
        assertEquals(CENTRAL, order.get(0));
        assertEquals(GOOGLE, order.get(1));
        assertEquals(2, order.stream().filter(mirror -> !mirror.domestic()).count());
    }

    /**
     * 空输入与单元素输入不抛异常
     */
    @Test
    public void emptyAndSingleInputsAreSafe() {
        assertTrue(JdbcDriverDownloader.orderMirrors(List.of(), true).isEmpty());
        assertTrue(JdbcDriverDownloader.orderMirrors(null, false).isEmpty());
        List<JdbcDriverMirror> single = JdbcDriverDownloader.orderMirrors(List.of(
                new JdbcDriverDownloader.MirrorProbe(ALIYUN, 10)), false);
        assertEquals(List.of(ALIYUN), single);
    }
}

package cn.oyzh.fx.db.driver;

import fixture.LoadProbe;
import org.junit.Test;

import java.lang.ref.WeakReference;
import java.net.URL;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JDBC 驱动类加载器池的回收策略测试。
 *
 * @author oyzh
 * @since 2026-12-18
 */
public class JdbcDriverClassLoaderPoolTest {

    /**
     * 空 URL 的受管加载器工厂。
     *
     * @param decide 清理动作计数器
     * @return 加载器工厂
     */
    private static JdbcDriverClassLoaderPool.LoaderFactory factory(AtomicInteger closeCount) {
        return () -> {
            ManagedDriverClassLoader loader = new ManagedDriverClassLoader(
                    "k", new URL[0], Set.of(), Set.of());
            loader.addCloseAction(closeCount::incrementAndGet);
            return loader;
        };
    }

    /**
     * 即时策略：最后一个租约释放即关闭并移除条目，重复关闭幂等。
     *
     * @throws Exception 异常
     */
    @Test
    public void immediatePolicyRetiresOnLastLeaseRelease() throws Exception {
        AtomicInteger closeCount = new AtomicInteger();
        JdbcDriverClassLoaderPool pool = new JdbcDriverClassLoaderPool(
                JdbcDriverClassLoaderPool.ReclaimPolicy.IMMEDIATE, 60_000L, 60_000L);
        JdbcDriverClassLoaderPool.Lease first = pool.acquire("k", factory(closeCount));
        ManagedDriverClassLoader loader = first.loader();
        JdbcDriverClassLoaderPool.Lease second = pool.acquire("k", factory(closeCount));
        assertSame("同一键在租约期内复用加载器", loader, second.loader());
        assertEquals(2, pool.activeCount("k"));

        second.close();
        assertEquals(1, pool.activeCount("k"));
        assertEquals(1, pool.loaderCount());
        assertFalse(loader.isClosed());

        first.close();
        assertEquals(0, pool.activeCount("k"));
        assertEquals(0, pool.loaderCount());
        assertTrue(loader.isClosed());
        assertEquals(1, closeCount.get());

        first.close();
        assertEquals("租约关闭幂等", 1, closeCount.get());

        JdbcDriverClassLoaderPool.Lease third = pool.acquire("k", factory(closeCount));
        assertNotSame("退役后重新获取创建新加载器", loader, third.loader());
        third.close();
        assertEquals(2, closeCount.get());
    }

    /**
     * 延迟策略：宽限期内重新获取复用热加载器，宽限期满后自动关闭。
     *
     * @throws Exception 异常
     */
    @Test
    public void delayedPolicyReusesDuringGraceAndClosesWhenExpired() throws Exception {
        AtomicInteger closeCount = new AtomicInteger();
        JdbcDriverClassLoaderPool pool = new JdbcDriverClassLoaderPool(
                JdbcDriverClassLoaderPool.ReclaimPolicy.DELAYED, 300L, 60_000L);
        JdbcDriverClassLoaderPool.Lease first = pool.acquire("k", factory(closeCount));
        ManagedDriverClassLoader loader = first.loader();
        first.close();
        assertEquals(1, pool.loaderCount());
        assertEquals(1, pool.idleCount());
        assertFalse(loader.isClosed());

        JdbcDriverClassLoaderPool.Lease second = pool.acquire("k", factory(closeCount));
        assertSame("宽限期内复用", loader, second.loader());
        second.close();
        assertEquals(0, pool.activeCount("k"));

        awaitClosed(loader);
        assertEquals(0, pool.loaderCount());
        assertEquals(0, pool.idleCount());
        assertEquals(1, closeCount.get());
    }

    /**
     * 定期策略：释放时不立即退役，靠扫描按空闲时间回收。
     *
     * @throws Exception 异常
     */
    @Test
    public void periodicPolicyRetiresOnlyAfterSweep() throws Exception {
        AtomicInteger closeCount = new AtomicInteger();
        JdbcDriverClassLoaderPool pool = new JdbcDriverClassLoaderPool(
                JdbcDriverClassLoaderPool.ReclaimPolicy.PERIODIC, 0L, 60_000L);
        JdbcDriverClassLoaderPool.Lease lease = pool.acquire("k", factory(closeCount));
        ManagedDriverClassLoader loader = lease.loader();
        lease.close();
        assertEquals(1, pool.loaderCount());
        assertEquals(1, pool.idleCount());
        assertFalse("周期策略释放时不应立即关闭", loader.isClosed());
        assertEquals(0, closeCount.get());

        assertEquals(1, pool.sweepNow());
        assertTrue(loader.isClosed());
        assertEquals(0, pool.loaderCount());
        assertEquals(1, closeCount.get());
        assertEquals(0, pool.sweepNow());
    }

    /**
     * 定期策略：后台扫描任务自动回收到期空闲加载器。
     *
     * @throws Exception 异常
     */
    @Test
    public void periodicSweepSchedulerReclaimsIdleLoader() throws Exception {
        AtomicInteger closeCount = new AtomicInteger();
        JdbcDriverClassLoaderPool pool = new JdbcDriverClassLoaderPool(
                JdbcDriverClassLoaderPool.ReclaimPolicy.PERIODIC, 0L, 30L);
        JdbcDriverClassLoaderPool.Lease lease = pool.acquire("k", factory(closeCount));
        ManagedDriverClassLoader loader = lease.loader();
        lease.close();
        awaitClosed(loader);
        assertEquals(0, pool.loaderCount());
        assertEquals(1, closeCount.get());
    }

    /**
     * 显式退役受活动租约保护，租约释放后可立即退役而不等宽限期。
     *
     * @throws Exception 异常
     */
    @Test
    public void explicitRetireWaitsForActiveLeaseThenClosesImmediately() throws Exception {
        AtomicInteger closeCount = new AtomicInteger();
        JdbcDriverClassLoaderPool pool = new JdbcDriverClassLoaderPool(
                JdbcDriverClassLoaderPool.ReclaimPolicy.DELAYED, 60_000L, 60_000L);
        JdbcDriverClassLoaderPool.Lease lease = pool.acquire("k", factory(closeCount));
        ManagedDriverClassLoader loader = lease.loader();
        assertFalse("有活动租约时跳过退役", pool.retire("k"));
        assertEquals(1, pool.activeCount("k"));
        assertFalse(loader.isClosed());

        lease.close();
        assertEquals(1, pool.idleCount());
        assertTrue("释放后可显式立即退役", pool.retire("k"));
        assertTrue(loader.isClosed());
        assertEquals(0, pool.loaderCount());
        assertEquals(1, closeCount.get());
        assertFalse("重复退役返回 false", pool.retire("k"));
    }

    /**
     * 租约关闭后再次获取加载器会抛错，且关闭不泄漏加载器引用。
     *
     * @throws Exception 异常
     */
    @Test
    public void closedLeaseRejectsLoaderAccess() throws Exception {
        AtomicInteger closeCount = new AtomicInteger();
        JdbcDriverClassLoaderPool pool = new JdbcDriverClassLoaderPool(
                JdbcDriverClassLoaderPool.ReclaimPolicy.PERIODIC, 60_000L, 60_000L);
        JdbcDriverClassLoaderPool.Lease lease = pool.acquire("k", factory(closeCount));
        assertNotNull(lease.loader());
        assertEquals("k", lease.key());
        lease.close();
        assertTrue(lease.isClosed());
        assertNull(lease.key());
        try {
            lease.loader();
            fail("closed lease should not expose loader");
        } catch (IllegalStateException expected) {
            // 预期异常
        }
        assertTrue(pool.retire("k"));
    }

    /**
     * 退役并关闭加载器、释放租约后，加载器及其定义的类可被 GC 卸载。
     *
     * @throws Exception 异常
     */
    @Test
    public void classLoaderAndDefinedClassAreReclaimableAfterRetire() throws Exception {
        JdbcDriverClassLoaderPool pool = new JdbcDriverClassLoaderPool(
                JdbcDriverClassLoaderPool.ReclaimPolicy.PERIODIC, 60_000L, 60_000L);
        AtomicInteger closeCount = new AtomicInteger();
        WeakReference<ClassLoader> loaderRef = loadAndRetire(pool, closeCount);
        awaitCleared(loaderRef);
        assertNull("加载器应可被回收", loaderRef.get());
        assertEquals(0, pool.loaderCount());
        assertEquals(1, closeCount.get());
    }

    /**
     * 在独立方法栈帧中加载探针类并退役，避免测试方法局部变量延续强引用。
     *
     * @param pool       加载器池
     * @param closeCount 清理动作计数器
     * @return 加载器弱引用
     * @throws Exception 异常
     */
    private static WeakReference<ClassLoader> loadAndRetire(JdbcDriverClassLoaderPool pool,
                                                             AtomicInteger closeCount) throws Exception {
        Path classesDir = Path.of(LoadProbe.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
        URL url = classesDir.toUri().toURL();
        WeakReference<ClassLoader> ref;
        try (JdbcDriverClassLoaderPool.Lease lease = pool.acquire("probe", () -> {
            ManagedDriverClassLoader loader = new ManagedDriverClassLoader(
                    "probe", new URL[]{url}, Set.of(), Set.of());
            loader.addCloseAction(closeCount::incrementAndGet);
            return loader;
        })) {
            ManagedDriverClassLoader loader = lease.loader();
            Class<?> type = loader.loadClass("fixture.LoadProbe");
            Object instance = type.getDeclaredConstructor().newInstance();
            assertEquals("load-probe", type.getField("MARKER").get(null));
            assertNotNull(LoadProbe.create());
            assertNotNull(instance);
            ref = new WeakReference<>(loader);
        }
        assertTrue(pool.retire("probe"));
        return ref;
    }

    /**
     * 等待加载器关闭。
     *
     * @param loader 加载器
     * @throws InterruptedException 中断
     */
    private static void awaitClosed(ManagedDriverClassLoader loader) throws InterruptedException {
        long deadline = System.nanoTime() + 5_000_000_000L;
        while (!loader.isClosed() && System.nanoTime() < deadline) {
            Thread.sleep(10L);
        }
        assertTrue("加载器应在回收策略触发后关闭", loader.isClosed());
    }

    /**
     * 循环触发 GC 等待弱引用被清除。
     *
     * @param ref 弱引用
     * @throws InterruptedException 中断
     */
    private static void awaitCleared(WeakReference<?> ref) throws InterruptedException {
        for (int i = 0; i < 100 && ref.get() != null; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(30L);
        }
    }
}

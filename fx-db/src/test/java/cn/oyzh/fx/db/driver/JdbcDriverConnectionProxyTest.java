package cn.oyzh.fx.db.driver;

import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * JDBC 连接代理的租约释放边界测试。
 *
 * @author oyzh
 * @since 2026-12-15
 */
public class JdbcDriverConnectionProxyTest {

    /**
     * 驱动侧扩展接口：unwrap 后调用方通常只持有它。
     */
    public interface ExtraConnection extends Connection {
    }

    @Test
    public void unwrappedConnectionStillReleasesLease() throws Exception {
        AtomicInteger delegateCloses = new AtomicInteger();
        AtomicInteger releases = new AtomicInteger();
        ExtraConnection delegate = (ExtraConnection) Proxy.newProxyInstance(
                ExtraConnection.class.getClassLoader(),
                new Class<?>[]{ExtraConnection.class},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (method.getName()) {
                            case "equals" -> proxy == args[0];
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "toString" -> "FakeConnection";
                            default -> throw new UnsupportedOperationException(method.getName());
                        };
                    }
                    if ("close".equals(method.getName())) {
                        delegateCloses.incrementAndGet();
                    }
                    return null;
                });

        JdbcDriverConnection managed = JdbcDriverConnectionProxy.wrap(
                delegate, null, releases::incrementAndGet);
        Object unwrapped = managed.unwrap(ExtraConnection.class);
        Assert.assertTrue(unwrapped instanceof ExtraConnection);

        ((ExtraConnection) unwrapped).close();
        Assert.assertEquals(1, releases.get());
        Assert.assertEquals(1, delegateCloses.get());

        managed.close();
        Assert.assertEquals("租约只释放一次", 1, releases.get());
        Assert.assertEquals(2, delegateCloses.get());
    }
}

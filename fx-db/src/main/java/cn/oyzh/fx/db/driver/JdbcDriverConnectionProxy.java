package cn.oyzh.fx.db.driver;

import cn.oyzh.common.util.ReflectUtil;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 带驱动 ClassLoader 租约的 JDBC 连接代理。
 *
 * @author oyzh
 * @since 2026-11-29
 */
final class JdbcDriverConnectionProxy implements InvocationHandler {

    private final Connection connection;

    private final JdbcConnectionInfo connectionInfo;

    private final LeaseReleaser lease;

    private JdbcDriverConnection proxy;

    /**
     * 构造JdbcDriverConnectionProxy实例
     *
     * @param connection     连接
     * @param connectionInfo 连接信息
     * @param release        租约释放回调
     */
    private JdbcDriverConnectionProxy(Connection connection,
                                      JdbcConnectionInfo connectionInfo,
                                      Runnable release) {
        this.connection = connection;
        this.connectionInfo = connectionInfo;
        this.lease = new LeaseReleaser(release);
    }

    /**
     * 包装
     *
     * @param connection     连接
     * @param connectionInfo 连接信息
     * @param release        租约释放回调
     * @return 处理结果
     */
    static JdbcDriverConnection wrap(Connection connection,
                                     JdbcConnectionInfo connectionInfo,
                                     Runnable release) {
        JdbcDriverConnectionProxy handler =
                new JdbcDriverConnectionProxy(connection, connectionInfo, release);
        handler.proxy = (JdbcDriverConnection) Proxy.newProxyInstance(
                JdbcDriverConnection.class.getClassLoader(),
                new Class<?>[]{JdbcDriverConnection.class},
                handler);
        return handler.proxy;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();
        if (method.getDeclaringClass() == Object.class) {
            return switch (name) {
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> "JdbcDriverConnection(" + this.connection + ")";
                default -> throw new UnsupportedOperationException(name);
            };
        }
        if ("getConnectionInfo".equals(name)
                && method.getDeclaringClass() == JdbcDriverConnection.class) {
            return this.connectionInfo;
        }
        if (method.isDefault()) {
            return InvocationHandler.invokeDefault(proxy, method, args);
        }
        if ("unwrap".equals(name) && args != null && args.length == 1
                && args[0] instanceof Class<?> type) {
            if (type.isInstance(proxy)) {
                return proxy;
            }
            // 驱动可能由独立 ClassLoader 加载，调用方持有的接口类来自另一份驱动副本，
            // 直接 unwrap 会抛「对象不使用请求的接口包装任何内容」(如 Oracle ORA-17177)。
            // 这里按真实连接的接口层次重新解析同名接口后再返回。
            Class<?> resolved = resolveInterface(this.connection.getClass(), type.getName());
            if (resolved != null && resolved.isInstance(this.connection)) {
                // unwrap 出来的对象也必须带租约释放：调用方通常只 close 这个对象。
                ClassLoader loader = resolved.getClassLoader() == null
                        ? this.connection.getClass().getClassLoader() : resolved.getClassLoader();
                return Proxy.newProxyInstance(loader, new Class<?>[]{resolved},
                        new UnwrappedConnectionProxy(this.connection, this.lease));
            }
        }
        if ("isWrapperFor".equals(name) && args != null && args.length == 1
                && args[0] instanceof Class<?> type) {
            if (type.isInstance(proxy)) {
                return true;
            }
            Class<?> resolved = resolveInterface(this.connection.getClass(), type.getName());
            if (resolved != null && resolved.isInstance(this.connection)) {
                return true;
            }
        }
        return invokeChecked(this.connection, method, args, this.lease);
    }

    /**
     * 在类型及其父类、父接口中按名称查找接口
     *
     * @param type 类型
     * @param name 接口全限定名
     * @return 接口，未找到返回 {@code null}
     */
    private static Class<?> resolveInterface(Class<?> type, String name) {
        if (type == null) {
            return null;
        }
        for (Class<?> anInterface : type.getInterfaces()) {
            if (anInterface.getName().equals(name)) {
                return anInterface;
            }
            Class<?> nested = resolveInterface(anInterface, name);
            if (nested != null) {
                return nested;
            }
        }
        return resolveInterface(type.getSuperclass(), name);
    }

    /**
     * 委托调用，并在 close/abort 时释放租约。
     *
     * @param delegate 目标对象
     * @param method   方法
     * @param args     参数
     * @param lease    租约释放器
     * @return 调用结果
     * @throws Throwable 目标异常
     */
    private static Object invokeChecked(Object delegate, Method method, Object[] args,
                                        LeaseReleaser lease) throws Throwable {
        String name = method.getName();
        boolean closeOperation = "close".equals(name)
                || ("abort".equals(name) && args != null && args.length == 1);
        try {
            Object result = ReflectUtil.invokeChecked(delegate, method, args);
            if (closeOperation) {
                lease.release();
            }
            return result;
        } catch (InvocationTargetException ex) {
            if (closeOperation) {
                lease.release();
            }
            Throwable cause = ex.getCause();
            throw cause == null ? ex : cause;
        } catch (Throwable ex) {
            if (closeOperation) {
                lease.release();
            }
            throw ex;
        }
    }

    /**
     * unwrap 出来的连接代理：调用方只 close 它时也要归还租约。
     */
    private static final class UnwrappedConnectionProxy implements InvocationHandler {

        private final Connection delegate;

        private final LeaseReleaser lease;

        private UnwrappedConnectionProxy(Connection delegate, LeaseReleaser lease) {
            this.delegate = delegate;
            this.lease = lease;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> "UnwrappedConnection(" + this.delegate + ")";
                    default -> throw new UnsupportedOperationException(method.getName());
                };
            }
            return invokeChecked(this.delegate, method, args, this.lease);
        }
    }

    /**
     * 外层代理与 unwrap 代理共享同一份一次性释放状态。
     */
    private static final class LeaseReleaser {

        private final Runnable release;

        private final AtomicBoolean released = new AtomicBoolean();

        private LeaseReleaser(Runnable release) {
            this.release = release;
        }

        private void release() {
            if (this.released.compareAndSet(false, true)) {
                this.release.run();
            }
        }
    }
}

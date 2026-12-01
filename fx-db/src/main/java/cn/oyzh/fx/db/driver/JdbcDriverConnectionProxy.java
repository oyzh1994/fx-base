package cn.oyzh.fx.db.driver;

import cn.oyzh.common.util.ReflectUtil;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 带驱动 ClassLoader 租约的 JDBC 连接代理。
 */
final class JdbcDriverConnectionProxy implements InvocationHandler {

    private final Connection connection;

    private final JdbcConnectionInfo connectionInfo;

    private final Runnable release;

    private final AtomicBoolean released = new AtomicBoolean();

    private JdbcDriverConnection proxy;

    private JdbcDriverConnectionProxy(Connection connection,
                                      JdbcConnectionInfo connectionInfo,
                                      Runnable release) {
        this.connection = connection;
        this.connectionInfo = connectionInfo;
        this.release = release;
    }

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
                && args[0] instanceof Class<?> type && type.isInstance(proxy)) {
            return proxy;
        }
        if ("isWrapperFor".equals(name) && args != null && args.length == 1
                && args[0] instanceof Class<?> type && type.isInstance(proxy)) {
            return true;
        }
        boolean closeOperation = "close".equals(name)
                || ("abort".equals(name) && args != null && args.length == 1);
        try {
            Object result = ReflectUtil.invokeChecked(this.connection, method, args);
            if (closeOperation) {
                this.release();
            }
            return result;
        } catch (Throwable ex) {
            if (closeOperation) {
                this.release();
            }
            throw ex;
        }
    }

    private void release() {
        if (this.released.compareAndSet(false, true)) {
            this.release.run();
        }
    }
}

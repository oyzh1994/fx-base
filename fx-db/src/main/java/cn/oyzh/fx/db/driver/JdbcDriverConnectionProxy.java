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

    /**
     * 构造JdbcDriverConnectionProxy实例
     *
     * @param connection 连接
     * @param connectionInfo 连接信息
     * @param release 参数
     */
    private JdbcDriverConnectionProxy(Connection connection,
                                      JdbcConnectionInfo connectionInfo,
                                      Runnable release) {
        this.connection = connection;
        this.connectionInfo = connectionInfo;
        this.release = release;
    }

    /**
     * 包装
     *
     * @param connection 连接
     * @param connectionInfo 连接信息
     * @param release 参数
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
                return this.connection;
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

    /**
     * 释放
     */
    private void release() {
        if (this.released.compareAndSet(false, true)) {
            this.release.run();
        }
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
}

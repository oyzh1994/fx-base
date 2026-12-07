package cn.oyzh.fx.db.test;

import cn.oyzh.fx.db.DBClient;
import cn.oyzh.fx.db.DBConnectionScope;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.DBScopeLevel;
import cn.oyzh.fx.db.conn.DBConnManager;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 方言连接作用域测试
 * <p>
 * 固定一条约定：连接划分方式必须与该方言的真实能力一致——能在会话里切换模式才允许按模式
 * （或库 + 模式）划分连接，否则退到按库划分，模式限定交给语句。
 * <p>
 * SQL Server 驱动与服务端都不提供会话级默认模式（{@code setSchema} 空实现、无 {@code SET SCHEMA}），
 * 所以它只能按库划分；PostgreSQL 由连接属性 {@code currentSchema} 真正生效，保持库 + 模式。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class DBDialectScopeTest {

    /**
     * SQL Server 按库划分连接，但对象仍是模式级
     */
    @Test
    public void sqlServerConnectsByDatabaseOnly() {
        assertTrue(DBDialect.SQLSERVER.supportDatabase());
        assertTrue(DBDialect.SQLSERVER.supportSchema());
        // 按「库 + 模式」划分会给每个模式多开一条会话仍是 dbo 的连接，属于假作用域
        assertEquals(DBConnectionScope.DATABASE, DBDialect.SQLSERVER.connectionScope());
        assertFalse(DBDialect.SQLSERVER.connectByDatabaseSchema());
        assertTrue(DBDialect.SQLSERVER.connectByDatabase());
        // 层级能力不受影响：单参入口传入的仍是模式名，查询参数依旧同时带库与模式
        assertEquals(DBScopeLevel.SCHEMA, DBDialect.SQLSERVER.scopeLevel());
        assertEquals("dbo", DBDialect.SQLSERVER.scopeLevel().schema("dbo"));
        assertNull(DBDialect.SQLSERVER.scopeLevel().database("dbo"));
        // PostgreSQL 能真正在连接层切换模式（currentSchema 被驱动放进 startup packet）
        assertEquals(DBConnectionScope.DATABASE_SCHEMA, DBDialect.POSTGRESQL.connectionScope());
    }

    /**
     * 新建连接不得复用作用域缓存里的既有连接
     * <p>
     * 按库划分后，库级缓存是全局共用的；如果 {@code newConnection} 退化成 {@code connection}，
     * 「新建」会拿到别人正在改 autoCommit 的连接。
     *
     * @throws Exception 异常
     */
    @Test
    public void newConnectionNeverReusesCachedConnection() throws Exception {
        this.assertNewConnection(DBDialect.SQLSERVER, "newConnection:db1");
        this.assertNewConnection(DBDialect.POSTGRESQL, "newConnection:db1/s1");
        this.assertNewConnection(DBDialect.MYSQL, "newConnection:db1");
        this.assertNewConnection(DBDialect.ORACLE, "newConnection:s1");
        this.assertNewConnection(DBDialect.H2, "newConnection:null");
        this.assertNewConnection(DBDialect.SQLITE, "newConnection:null");
    }

    /**
     * 作用域连接键必须无歧义
     * <p>
     * 「库 + 模式」与「只有模式」是两种不同的作用域（前者按该库建连接，后者按配置库建连接后
     * 切模式）。若单边为空时直接拿名称做键，`(db, null)` 与 `(null, db)` 会命中同一项，
     * 把模式名误填进库名位置时会静默复用另一侧的连接。
     */
    @Test
    public void scopeKeyIsUnambiguous() {
        RecordingConnManager manager = new RecordingConnManager();
        // 同键不同作用域必须区分开
        assertNotEquals(manager.key("db1", null), manager.key(null, "db1"));
        assertNotEquals(manager.key(null, null), manager.key("db1", null));
        assertNotEquals(manager.key(null, null), manager.key(null, "s1"));
        assertNotEquals(manager.key("db1", null), manager.key("db1", "s1"));
        assertNotEquals(manager.key(null, "s1"), manager.key("db1", "s1"));
        assertNotEquals(manager.key("db1", "s1"), manager.key("db2", "s1"));
        // 同一入参必须稳定，且空白与 null 视为同一作用域
        assertEquals(manager.key("db1", "s1"), manager.key("db1", "s1"));
        assertEquals(manager.key(null, "s1"), manager.key("", "s1"));
        assertEquals(manager.key("db1", null), manager.key("db1", ""));
        assertFalse("键不能为空串", manager.key(null, null).isEmpty());
    }

    /**
     * 断言新建连接时实际调用的管理器方法
     *
     * @param dialect  方言
     * @param expected 期望调用
     * @throws Exception 异常
     */
    private void assertNewConnection(DBDialect dialect, String expected) throws Exception {
        RecordingConnManager manager = new RecordingConnManager();
        DBClient client = this.client(dialect, manager);
        client.newConnection("db1", "s1");
        assertEquals(dialect.name(), List.of(expected), manager.calls);
    }

    /**
     * 构造只固定方言与连接管理器的客户端代理，其余方法走接口默认实现
     *
     * @param dialect 方言
     * @param manager 连接管理器
     * @return 客户端
     */
    private DBClient client(DBDialect dialect, DBConnManager manager) {
        return (DBClient) Proxy.newProxyInstance(DBClient.class.getClassLoader(),
                new Class<?>[]{DBClient.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getDialect" -> dialect;
                    case "getConnManager" -> manager;
                    default -> InvocationHandler.invokeDefault(proxy, method, args);
                });
    }

    /**
     * 记录连接管理器调用的桩实现
     */
    private static final class RecordingConnManager extends DBConnManager {

        /**
         * 调用记录
         */
        private final List<String> calls = new ArrayList<>();

        @Override
        public Connection connection() {
            this.calls.add("connection()");
            return null;
        }

        @Override
        public Connection connection(String name) {
            this.calls.add("connection:" + name);
            return null;
        }

        @Override
        public Connection connection(String database, String schema) {
            this.calls.add("connection:" + database + "/" + schema);
            return null;
        }

        @Override
        public Connection newConnection(String name) {
            this.calls.add("newConnection:" + name);
            return null;
        }

        @Override
        public Connection newConnection(String database, String schema) {
            this.calls.add("newConnection:" + database + "/" + schema);
            return null;
        }

        @Override
        public Connection initConnection(String name, String user, String password) {
            throw new UnsupportedOperationException("测试桩不应真正建立连接");
        }

        @Override
        public String getConnectionString() {
            return "";
        }

        /**
         * 暴露作用域键，便于校验键的唯一性
         *
         * @param database 库名称
         * @param schema   模式名称
         * @return 作用域连接键
         */
        private String key(String database, String schema) {
            return this.scopeKey(database, schema);
        }
    }
}

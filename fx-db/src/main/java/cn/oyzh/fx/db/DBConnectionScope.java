package cn.oyzh.fx.db;

/**
 * 数据库连接划分方式
 * <p>
 * 不同数据库的层级与连接的对应关系不同，客户端统一按“库 + 模式”两个参数调用，
 * 由方言声明该数据库如何按层级划分连接：
 * <ul>
 *     <li>{@link #DATABASE}：一个库一个连接（MySQL、MariaDB、SQLite 附加库；
 *     SQL Server 也按库划分，因为它无法在连接层切换模式）</li>
 *     <li>{@link #SCHEMA}：一个模式一个连接（Oracle、达梦、DB2）</li>
 *     <li>{@link #DATABASE_SCHEMA}：库与模式共同决定连接（PostgreSQL：库决定物理连接，
 *     模式经连接属性 {@code currentSchema} 写入会话）</li>
 *     <li>{@link #SINGLE}：全部对象共用一个连接（H2、SQLite 单文件）</li>
 * </ul>
 * <p>
 * 该枚举只描述连接的复用粒度，<b>不代表会话能切换层级</b>。声明 {@link #SCHEMA} 或
 * {@link #DATABASE_SCHEMA} 要求该方言真的能改变会话的模式（驱动有会话级默认模式、
 * 或服务端有对应语句）；不具备该能力的方言必须退到 {@link #DATABASE}，
 * 模式限定改由语句承担，否则得到的是「缓存键写着某模式、会话仍是登录默认模式」的假作用域。
 *
 * @author oyzh
 * @since 2026-12-04
 */
public enum DBConnectionScope {

    /**
     * 按库划分连接
     * <p>
     * 库之间的隔离由连接（{@code databaseName} / {@code USE}）保证，模式不参与连接划分：
     * 要么该方言没有模式层级，要么有模式但无法在连接层指定（SQL Server）。
     */
    DATABASE,

    /**
     * 按模式划分连接
     * <p>
     * 连接建立后通过会话语句或连接属性把当前模式切到目标模式（Oracle 的
     * {@code ALTER SESSION SET CURRENT_SCHEMA}、DB2 的 {@code SET SCHEMA}、达梦的连接 URL 模式段）。
     */
    SCHEMA,

    /**
     * 按库 + 模式划分连接
     * <p>
     * 物理连接由库决定，模式作为连接属性写入会话（PostgreSQL 的 {@code currentSchema}
     * 被驱动放进 startup packet），因此同一库的不同模式需要各自的连接。
     */
    DATABASE_SCHEMA,

    /**
     * 单一连接
     */
    SINGLE,
    ;
}

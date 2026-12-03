package cn.oyzh.fx.db;

/**
 * 数据库连接划分方式
 * <p>
 * 不同数据库的层级与连接的对应关系不同，客户端统一按“库 + 模式”两个参数调用，
 * 由方言声明该数据库如何按层级划分连接：
 * <ul>
 *     <li>{@link #DATABASE}：一个库一个连接（MySQL、MariaDB、SQLite 附加库）</li>
 *     <li>{@link #SCHEMA}：一个模式一个连接（Oracle、达梦、DB2）</li>
 *     <li>{@link #DATABASE_SCHEMA}：库与模式共同决定连接（PostgreSQL、SQL Server）</li>
 *     <li>{@link #SINGLE}：全部对象共用一个连接（H2、SQLite 单文件）</li>
 * </ul>
 *
 * @author oyzh
 * @since 2026-12-03
 */
public enum DBConnectionScope {

    /**
     * 按库划分连接
     */
    DATABASE,

    /**
     * 按模式划分连接
     */
    SCHEMA,

    /**
     * 按库 + 模式划分连接
     */
    DATABASE_SCHEMA,

    /**
     * 单一连接
     */
    SINGLE,
    ;
}

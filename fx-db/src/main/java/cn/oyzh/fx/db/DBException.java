package cn.oyzh.fx.db;

/**
 * 数据库操作异常
 * <p>
 * fx-db 通用实现抛出的运行时异常，供各数据库客户端统一捕获与转换。
 *
 * @author oyzh
 * @since 2026-12-04
 */
public class DBException extends RuntimeException {

    /**
     * 构造异常
     */
    public DBException() {
        super();
    }

    /**
     * 构造异常
     *
     * @param message 异常信息
     */
    public DBException(String message) {
        super(message);
    }

    /**
     * 构造异常
     *
     * @param cause 原因
     */
    public DBException(Throwable cause) {
        super(cause);
    }

    /**
     * 构造异常
     *
     * @param message 异常信息
     * @param cause   原因
     */
    public DBException(String message, Throwable cause) {
        super(message, cause);
    }
}

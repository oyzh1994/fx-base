package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.sequence.DBSequence;

/**
 * 序列修改参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBSequenceAlertParam<T extends DBSequence> extends DBSequenceCreateParam<T> {

    /**
     * 原序列
     */
    private T originalSequence;

    /**
     * 构造DBSequenceAlertParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBSequenceAlertParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 获取原序列
     *
     * @return 原序列
     */
    public T getOriginalSequence() {
        return this.originalSequence;
    }
    /**
     * 获取原序列
     *
     * @param <D> 泛型类型
     * @return 原序列
     */
    public <D extends DBSequence> D originalSequence() {
        return (D) this.originalSequence;
    }

    /**
     * 设置原序列
     *
     * @param originalSequence 原序列
     */
    public void setOriginalSequence(T originalSequence) {
        this.originalSequence = originalSequence;
    }

    /**
     * 设置原序列
     *
     * @param originalSequence 原序列
     */
    public void originalSequence(DBSequence originalSequence) {
        this.originalSequence = (T) originalSequence;
    }

    private  boolean restartSupported;

    /**
     * 设置RestartSupported
     *
     * @param restartSupported restartSupported
     */
    public void setRestartSupported(boolean restartSupported) {
        this.restartSupported = restartSupported;
    }

    /**
     * 判断是否为RestartSupported
     *
     * @return 是否满足条件
     */
    public boolean isRestartSupported() {
        return restartSupported;
    }
}

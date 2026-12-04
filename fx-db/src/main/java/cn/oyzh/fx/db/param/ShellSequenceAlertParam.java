package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBName;
import cn.oyzh.fx.db.DBScope;
import cn.oyzh.fx.db.DBSequence;

/**
 * 序列修改参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class ShellSequenceAlertParam<T extends DBSequence> extends ShellSequenceCreateParam<T>   {

    /**
     * 原序列
     */
    private T originalSequence;

    public ShellSequenceAlertParam(String dbName, String schema) {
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

    public void setRestartSupported(boolean restartSupported) {
        this.restartSupported = restartSupported;
    }

    public boolean isRestartSupported() {
        return restartSupported;
    }
}

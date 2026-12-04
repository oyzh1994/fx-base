package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBName;
import cn.oyzh.fx.db.DBScope;
import cn.oyzh.fx.db.DBScopeBase;
import cn.oyzh.fx.db.DBSequence;

/**
 * 序列创建参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class ShellSequenceCreateParam<T extends DBName> extends DBScopeBase {

    /**
     * 序列
     */
    private T sequence;

    public ShellSequenceCreateParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 获取序列
     *
     * @return 序列
     */
    public T getSequence() {
        return this.sequence;
    }

    /**
     * 获取序列
     *
     * @return 序列
     */
    public <D extends DBSequence> D sequence() {
        return (D) this.sequence;
    }

    /**
     * 设置序列
     *
     * @param sequence 序列
     */
    public void setSequence(T sequence) {
        this.sequence = sequence;
    }

    /**
     * 获取序列名称
     *
     * @return 序列名称
     */
    public String getSequenceName() {
        return this.sequence.getName();
    }

    /**
     * 设置序列名称
     *
     * @param sequenceName 序列名称
     */
    public void setSequenceName(String sequenceName) {
        this.sequence.setName(sequenceName);
    }
}

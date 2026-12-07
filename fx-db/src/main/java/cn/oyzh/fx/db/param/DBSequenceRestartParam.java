package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * RestartSequence
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DBSequenceRestartParam extends DBScopeBase {

    /**
     * sequenceName
     */
    private String sequenceName;

    /**
     * nextValue
     */
    private java.math.BigInteger nextValue;

    /**
     * 构造参数
     */
    public DBSequenceRestartParam(String dbName, String schema, String sequenceName, java.math.BigInteger nextValue) {
        super(dbName, schema);
        this.sequenceName = sequenceName;
        this.nextValue = nextValue;
    }

    /**
     * 获取sequenceName
     *
     * @return sequenceName
     */
    public String getSequenceName() {
        return this.sequenceName;
    }

    /**
     * 设置sequenceName
     *
     * @param sequenceName sequenceName
     */
    public void setSequenceName(String sequenceName) {
        this.sequenceName = sequenceName;
    }

    /**
     * 获取nextValue
     *
     * @return nextValue
     */
    public java.math.BigInteger getNextValue() {
        return this.nextValue;
    }

    /**
     * 设置nextValue
     *
     * @param nextValue nextValue
     */
    public void setNextValue(java.math.BigInteger nextValue) {
        this.nextValue = nextValue;
    }
}

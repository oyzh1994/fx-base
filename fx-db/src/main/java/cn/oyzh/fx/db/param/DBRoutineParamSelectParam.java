package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;

/**
 * RoutineSelect
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DBRoutineParamSelectParam extends DBScopeBase {

    /**
     * routineName
     */
    private String routineName;

    /**
     * routineType
     */
    private String routineType;

    /**
     * 构造参数
     */
    public DBRoutineParamSelectParam(String dbName, String schema, String routineName, String routineType) {
        super(dbName, schema);
        this.routineName = routineName;
        this.routineType = routineType;
    }

    /**
     * 获取routineName
     *
     * @return routineName
     */
    public String getRoutineName() {
        return this.routineName;
    }

    /**
     * 设置routineName
     *
     * @param routineName routineName
     */
    public void setRoutineName(String routineName) {
        this.routineName = routineName;
    }

    /**
     * 获取routineType
     *
     * @return routineType
     */
    public String getRoutineType() {
        return this.routineType;
    }

    /**
     * 设置routineType
     *
     * @param routineType routineType
     */
    public void setRoutineType(String routineType) {
        this.routineType = routineType;
    }
}

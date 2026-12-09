package cn.oyzh.fx.db.object;

import cn.oyzh.common.util.StringUtil;

/**
 * 数据库对象模式公共模型。
 *
 * <p>模式名称在部分数据库中以 dbName 表达，两者均在此统一维护，
 * 未使用的键保持 {@code null}，不影响变更判断。</p>
 *
 * @author oyzh
 * @since 2026-12-02
 */
public interface DBDatabaseObject extends DBBaseObject {

    /**
     * 获取数据库名称。
     *
     * @return 数据库名称
     */
    default String getDbName() {
        return this.getDataString("dbName");
    }

    /**
     * 设置数据库名称。
     *
     * <p>数据库名称是对象的归属上下文，不是用户编辑项，
     * 因此写入时同步原始快照，不参与变更判定。</p>
     *
     * @param dbName 数据库名称
     */
    default void setDbName(String dbName) {
        this.putContextData("dbName", dbName);
    }

    /**
     * 获取数据库名称原始值。
     *
     * @return 原始数据库名称
     */
    default String originalDbName() {
        return this.getOriginalDataString("dbName");
    }

    /**
     * 数据库名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isDbNameChanged() {
        return this.checkOriginalData("dbName", this.getDbName());
    }

    /**
     * 判断是否存在模式或库名称。
     *
     * @return 存在返回 {@code true}
     */
    default boolean hasDbName() {
        return  StringUtil.isNotBlank(this.getDbName());
    }
}

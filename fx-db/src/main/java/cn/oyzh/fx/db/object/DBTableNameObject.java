package cn.oyzh.fx.db.object;

import cn.oyzh.common.util.StringUtil;

/**
 * 数据库对象所属表名称公共模型。
 *
 * @author oyzh
 * @since 2026-12-01
 */
public interface DBTableNameObject extends DBBaseObject {

    /**
     * 获取所属表名称。
     *
     * @return 表名称
     */
    default String getTableName() {
        return this.getDataString("tableName");
    }

    /**
     * 设置所属表名称。
     *
     * @param tableName 表名称
     */
    default void setTableName(String tableName) {
        this.putData("tableName", StringUtil.trim(tableName));
    }

    /**
     * 获取所属表名称原始值。
     *
     * @return 原始表名称
     */
    default String originalTableName() {
        return this.getOriginalDataString("tableName");
    }

    /**
     * 所属表名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isTableNameChanged() {
        return this.checkOriginalData("tableName", this.getTableName());
    }
}

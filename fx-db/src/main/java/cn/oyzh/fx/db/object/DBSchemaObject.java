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
public interface DBSchemaObject extends DBBaseObject {

    /**
     * 获取模式名称。
     *
     * @return 模式名称
     */
    default String getSchema() {
        return this.getDataString("schema");
    }

    /**
     * 设置模式名称。
     *
     * <p>模式名称是对象的归属上下文，不是用户编辑项，
     * 因此写入时同步原始快照，不参与变更判定。</p>
     *
     * @param schema 模式名称
     */
    default void setSchema(String schema) {
        this.putContextData("schema", StringUtil.trim(schema));
    }

    /**
     * 获取模式名称原始值。
     *
     * @return 原始模式名称
     */
    default String originalSchema() {
        return this.getOriginalDataString("schema");
    }

    /**
     * 模式名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isSchemaChanged() {
        return this.checkOriginalData("schema", this.getSchema());
    }

    /**
     * 判断是否存在模式或库名称。
     *
     * @return 存在返回 {@code true}
     */
    default boolean hasSchema() {
        return StringUtil.isNotBlank(this.getSchema());
    }
}

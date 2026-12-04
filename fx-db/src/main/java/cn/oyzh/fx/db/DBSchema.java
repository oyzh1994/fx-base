package cn.oyzh.fx.db;


import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBNameObject;

/**
 * 数据库模式接口，统一维护模式名称的当前值、原始快照与变更状态。
 *
 * <p>密码、所有者、模式标识等仅部分数据库存在的属性保留在对应实现中。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBSchema extends DBNameObject, DBDatabaseObject {

    /**
     * 是否无效
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName());
    }

    /**
     * 初始化公共属性的当前值和原始快照。
     */
    @Override
    default void initStatus() {
        this.setName(this.getName());
    }
}

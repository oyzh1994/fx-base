package cn.oyzh.fx.db;


import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;

/**
 * 数据库模式接口，统一维护模式名称的当前值、原始快照与变更状态。
 *
 * <p>密码、所有者等模式属性在此提供统一访问入口，仅部分数据库支持的模式属性
 * 由具体实现的方言客户端能力开关决定是否在界面展示。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBSchema extends DBNameObject, DBDatabaseObject {

    /**
     * 获取模式用户密码
     *
     * @return 密码
     */
    default String getPassword() {
        return this.getDataString("password");
    }

    /**
     * 设置模式用户密码
     *
     * @param password 密码
     */
    default void setPassword(String password) {
        DBObjectUtil.setString(this, "password", password);
    }

    /**
     * 获取模式所有者
     *
     * @return 所有者
     */
    default String getOwner() {
        return this.getDataString("owner");
    }

    /**
     * 设置模式所有者
     *
     * @param owner 所有者
     */
    default void setOwner(String owner) {
        DBObjectUtil.setString(this, "owner", owner);
    }

    /**
     * 是否无效
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName());
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
    }
}

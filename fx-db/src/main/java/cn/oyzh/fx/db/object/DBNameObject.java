package cn.oyzh.fx.db.object;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBName;
import javafx.beans.property.SimpleStringProperty;

/**
 * 数据库对象名称公共模型。
 *
 * <p>统一维护名称的当前值、原始快照、变更状态及 JavaFX 属性，供数据库对象复用。</p>
 *
 * <p>该接口要求实现 {@link DBBaseObject}，因此不能直接提升到 {@link DBName}：
 * DBName 还被存储过程参数等无数据集合的对象使用。</p>
 *
 * @author oyzh
 * @since 2026-12-01
 */
public interface DBNameObject extends DBName, DBBaseObject {

    @Override
    default String getName() {
        return this.getDataString("name");
    }

    @Override
    default void setName(String name) {
        DBObjectUtil.setString(this, "name", StringUtil.trim(name));
    }

    /**
     * 获取名称属性。
     *
     * @return 名称属性
     */
    default SimpleStringProperty nameProperty() {
        return DBObjectUtil.stringProperty(this, "name");
    }

    /**
     * 获取原始名称。
     *
     * @return 原始名称
     */
    default String originalName() {
        return this.getOriginalDataString("name");
    }

    /**
     * 设置原始名称，用于保存对象创建时的名称快照。
     *
     * @param originalName 原始名称
     */
    default void setOriginalName(String originalName) {
        this.originalData().put("name", originalName);
    }

    /**
     * 名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isNameChanged() {
        return this.checkOriginalData("name", this.getName());
    }
}

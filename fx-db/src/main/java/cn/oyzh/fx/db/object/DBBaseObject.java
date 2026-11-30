package cn.oyzh.fx.db.object;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.CollectionUtil;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

import java.util.Map;
import java.util.Objects;

/**
 * 数据库对象基类，维护对象的变更、新增、删除状态及原始数据
 *
 * @author oyzh
 * @since 2026-09-01
 */
public interface DBBaseObject {

    /*
     * 获取变更属性
     *
     * @return 变更属性
     */
    SimpleBooleanProperty changedProperty();

    /**
     * 获取删除属性
     *
     * @return 删除属性
     */
    SimpleBooleanProperty deletedProperty();

    /**
     * 获取新增属性
     *
     * @return 新增属性
     */
    SimpleBooleanProperty createdProperty();

    /**
     * 获取变更标记集合
     *
     * @return 变更标记集合
     */
    Map<String, Boolean> changedFlag();

    /**
     * 设置指定键的变更标记
     *
     * @param key   键
     * @param value 变更标记
     */
    default void setChangedFlag(String key, Boolean value) {
        // 已变更
        if (BooleanUtil.isTrue(value)) {
            this.changedFlag().put(key, value);
        } else {// 未变更
            this.changedFlag().remove(key);
        }
        this.setChanged(!this.changedFlag().isEmpty());
    }

    /**
     * 清空变更标记
     */
    default void clearChangedFlag() {
        CollectionUtil.clear(this.changedFlag());
    }

    /**
     * 获取原始数据集合
     *
     * @return 变更标记集合
     */
    Map<String, Object> originalData();

    /**
     * 记录原始数据，首次记录不比较，后续记录时比较差异并更新变更标记
     *
     * @param key   键
     * @param value 值
     */
    default void putOriginalData(String key, Object value) {
        if (this.originalData().containsKey(key)) {
            Object val = this.getOriginalData(key);
            this.setChangedFlag(key, !Objects.equals(val, value));
        } else {
            this.originalData().put(key, value);
        }
    }

    /**
     * 获取指定键的原始数据
     *
     * @param key 键
     * @return 原始数据
     */
    default Object getOriginalData(String key) {
        if (this.originalData() == null) {
            return null;
        }
        return this.originalData().get(key);
    }

    /**
     * 比较指定键的原始数据与当前数据是否发生变更
     *
     * @param key         键
     * @param currentData 当前数据
     * @return 结果
     */
    default boolean checkOriginalData(String key, Object currentData) {
        if (!this.hasOriginalData(key)) {
            return false;
        }
        return !Objects.equals(this.getOriginalData(key), currentData);
    }

    /**
     * 是否有原始数据
     *
     * @param key 键
     * @return 结果
     */
    default boolean hasOriginalData(String key) {
        return CollectionUtil.containsKey(this.originalData(), key);
    }

    /**
     * 清空原始数据
     */
    default void clearOriginalData() {
        CollectionUtil.clear(this.originalData());
    }

    /**
     * 初始化状态
     */
    default void initStatus() {

    }

    /**
     * 设置变更。
     *
     * @param changed 是否变更
     */
    default void setChanged(boolean changed) {
        this.changedProperty().set(changed);
        this.updateStatus();
    }

    /**
     * 是否变更。
     *
     * @return 变更
     */
    default boolean isChanged() {
        return this.changedProperty() != null && this.changedProperty().get();
    }

    /**
     * 设置删除。
     *
     * @param deleted 删除
     */
    default void setDeleted(boolean deleted) {
        this.deletedProperty().set(deleted);
        this.updateStatus();
    }

    /**
     * 是否删除。
     *
     * @return 删除
     */
    default boolean isDeleted() {
        return this.deletedProperty() != null && this.deletedProperty().get();
    }

    /**
     * 设置创建。
     *
     * @param created 创建
     */
    default void setCreated(boolean created) {
        this.createdProperty().set(created);
        this.updateStatus();
    }

    /**
     * 是否创建。
     *
     * @return 创建
     */
    default boolean isCreated() {
        return this.createdProperty() != null && this.createdProperty().get();
    }

    /**
     * 清空状态
     */
    default void clearStatus() {
        this.setChanged(false);
        this.setCreated(false);
        this.setDeleted(false);
        this.updateStatus();
        this.clearChangedFlag();
    }

    /**
     * 根据新增、变更状态刷新状态标识
     */
    default void updateStatus() {
        if (this.isCreated()) {
            this.statusProperty().set("+");
        } else if (this.isChanged()) {
            this.statusProperty().set("*");
        } else {
            this.statusProperty().set("");
        }
    }

    /**
     * 获取状态属性
     *
     * @return 状态属性
     */
    SimpleStringProperty statusProperty();

    /**
     * 获取状态标识
     *
     * @return 状态标识
     */
    default String getStatus() {
        return this.statusProperty().get();
    }

}

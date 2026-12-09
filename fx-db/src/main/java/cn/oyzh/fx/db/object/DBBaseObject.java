package cn.oyzh.fx.db.object;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.CollectionUtil;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

import java.math.BigInteger;
import java.util.Map;
import java.util.Objects;

/**
 * 数据库对象基类，维护对象的变更、新增、删除状态及原始数据
 *
 * @author oyzh
 * @since 2026-11-30
 */
public interface DBBaseObject {

    /**
     * 临时数据键前缀，临时数据不进入原始数据快照。
     */
    String TRANSIENT_DATA_PREFIX = "$";

    /*
     * 获取变更属性
     *
     * @return 变更属性
     */
    /**
     * 获取changed属性
     *
     * @return 处理结果
     */
    default SimpleBooleanProperty changedProperty() {
        return null;
    }

    /**
     * 获取删除属性
     *
     * @return 删除属性
     */
    default SimpleBooleanProperty deletedProperty() {
        return null;
    }

    /**
     * 获取新增属性
     *
     * @return 新增属性
     */
    default SimpleBooleanProperty createdProperty() {
        return null;
    }

    /**
     * 获取变更标记集合
     *
     * @return 变更标记集合
     */
    default Map<String, Boolean> changedFlag() {
        return Map.of();
    }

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
     * 刷新指定键的变更标记，未建立原始快照时不做处理。
     *
     * @param key   键
     * @param value 当前值
     */
    default void refreshChangedFlag(String key, Object value) {
        if (this.hasOriginalData(key)) {
            this.setChangedFlag(key, !Objects.equals(this.getOriginalData(key), value));
        }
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
    default Map<String, Object> originalData() {
        return Map.of();
    }

    /**
     * 获取当前数据集合
     *
     * @return 当前数据集合
     */
    default Map<String, Object> currentData() {
        return Map.of();
    }

    /**
     * 获取指定键的当前数据
     *
     * @param key 键
     * @return 当前数据
     */
    default Object getData(String key) {
        if (this.currentData() == null) {
            return null;
        }
        return this.currentData().get(key);
    }

    /**
     * 设置指定键的当前数据，并记录首次赋值的原始数据。
     *
     * @param key   键
     * @param value 当前数据
     */
    default void putData(String key, Object value) {
        if (!this.hasOriginalData(key)) {
            this.originalData().put(key, value);
        }
        this.currentData().put(key, value);
        this.setChangedFlag(key, !Objects.equals(this.getOriginalData(key), value));
    }

    /**
     * 设置指定键的上下文数据。
     *
     * <p>库名、模式名、所属表名等归属信息由外部环境注入（例如设计页在加载后
     * 把当前库补进集合），用户在设计页并不能编辑它们，因此写入时同步原始快照，
     * 不参与变更判定；否则从数据库读出时缺失的归属信息一旦被补全，整行会被
     * 误标为已变更。</p>
     *
     * @param key   键
     * @param value 上下文数据
     */
    default void putContextData(String key, Object value) {
        this.currentData().put(key, value);
        if (this.originalData() != null) {
            this.originalData().put(key, value);
        }
        this.changedFlag().remove(key);
        this.setChanged(!this.changedFlag().isEmpty());
    }

    /**
     * 获取指定键的当前数据
     *
     * @param key 键
     * @return 当前数据
     */
    default Boolean getDataBoolean(String key) {
        return (Boolean) this.getData(key);
    }

    /**
     * 获取指定键的当前数据
     *
     * @param key 键
     * @return 当前数据
     */
    default Integer getDataInteger(String key) {
        return (Integer) this.getData(key);
    }

    /**
     * 获取指定键的当前数据
     *
     * @param key 键
     * @return 当前数据
     */
    default String getDataString(String key) {
        return (String) this.getData(key);
    }

    /**
     * 获取指定键的当前数据
     *
     * @param key 键
     * @return 当前数据
     */
    default Long getDataLong(String key) {
        Object value = this.getData(key);
        return value instanceof Number number ? number.longValue() : null;
    }

    /**
     * 获取指定键的当前数据
     *
     * @param key 键
     * @return 当前数据
     */
    default BigInteger getDataBigInteger(String key) {
        Object value = this.getData(key);
        return value instanceof BigInteger bigInteger ? bigInteger : null;
    }

    /**
     * 记录原始数据，首次记录不比较，后续记录时比较差异并更新变更标记
     *
     * @param key   键
     * @param value 值
     */
    default void putOriginalData(String key, Object value) {
        if (this.originalData() == null) {
            return;
        }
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
     * 获取指定键的原始数据
     *
     * @param key 键
     * @return 原始数据
     */
    default Boolean getOriginalDataBoolean(String key) {
        return (Boolean) this.getOriginalData(key);
    }

    /**
     * 获取指定键的原始数据
     *
     * @param key 键
     * @return 原始数据
     */
    default Integer getOriginalDataInteger(String key) {
        return (Integer) this.getOriginalData(key);
    }

    /**
     * 获取指定键的原始数据
     *
     * @param key 键
     * @return 原始数据
     */
    default String getOriginalDataString(String key) {
        return (String) this.getOriginalData(key);
    }

    /**
     * 获取指定键的原始数据
     *
     * @param key 键
     * @return 原始数据
     */
    default Long getOriginalDataLong(String key) {
        Object value = this.getOriginalData(key);
        return value instanceof Number number ? number.longValue() : null;
    }

    /**
     * 获取指定键的原始数据
     *
     * @param key 键
     * @return 原始数据
     */
    default BigInteger getOriginalDataBigInteger(String key) {
        Object value = this.getOriginalData(key);
        return value instanceof BigInteger bigInteger ? bigInteger : null;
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
     * 将当前数据提交为新的原始快照。
     */
    default void commitCurrentData() {
        this.originalData().clear();
        this.currentData().forEach((key, value) -> {
            if (!key.startsWith(TRANSIENT_DATA_PREFIX)) {
                this.originalData().put(key, value);
            }
        });
        this.clearChangedFlag();
        this.setChanged(false);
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
        if (this.changedProperty() == null) {
            return;
        }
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
        if (this.statusProperty() == null) {
            return;
        }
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
    default SimpleStringProperty statusProperty() {
        return null;
    }

    /**
     * 获取状态标识
     *
     * @return 状态标识
     */
    default String getStatus() {
        return this.statusProperty() == null ? null : this.statusProperty().get();
    }

}

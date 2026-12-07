package cn.oyzh.fx.db.sequence;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.math.BigInteger;

/**
 * 序列接口，统一维护序列属性、当前值、原始快照、变更状态及复制能力。
 *
 * <p>各数据库对缓存值的取值范围限制通过 {@link #minCacheSize()} 表达，
 * 公共读取逻辑统一完成最小值校正。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBSequence extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject {

    /**
     * 获取最小值。
     *
     * @return 最小值
     */
    default BigInteger getMinVal() {
        return this.getDataBigInteger("minVal");
    }

    /**
     * 设置最小值。
     *
     * @param minVal 最小值
     */
    default void setMinVal(BigInteger minVal) {
        DBObjectUtil.setObject(this, "minVal", minVal);
    }

    /**
     * 获取最小值原始值。
     *
     * @return 原始最小值
     */
    default BigInteger originalMinVal() {
        return this.getOriginalDataBigInteger("minVal");
    }

    /**
     * 最小值是否变更。
     *
     * @return 变更结果
     */
    default boolean isMinValChanged() {
        return this.checkOriginalData("minVal", this.getMinVal());
    }

    /**
     * 获取最大值。
     *
     * @return 最大值
     */
    default BigInteger getMaxVal() {
        return this.getDataBigInteger("maxVal");
    }

    /**
     * 设置最大值。
     *
     * @param maxVal 最大值
     */
    default void setMaxVal(BigInteger maxVal) {
        DBObjectUtil.setObject(this, "maxVal", maxVal);
    }

    /**
     * 获取最大值原始值。
     *
     * @return 原始最大值
     */
    default BigInteger originalMaxVal() {
        return this.getOriginalDataBigInteger("maxVal");
    }

    /**
     * 最大值是否变更。
     *
     * @return 变更结果
     */
    default boolean isMaxValChanged() {
        return this.checkOriginalData("maxVal", this.getMaxVal());
    }

    /**
     * 获取当前值。
     *
     * @return 当前值
     */
    default BigInteger getCurrentVal() {
        return this.getDataBigInteger("currentVal");
    }

    /**
     * 设置当前值。
     *
     * @param currentVal 当前值
     */
    default void setCurrentVal(BigInteger currentVal) {
        DBObjectUtil.setObject(this, "currentVal", currentVal);
    }

    /**
     * 获取当前值原始值。
     *
     * @return 原始当前值
     */
    default BigInteger originalCurrentVal() {
        return this.getOriginalDataBigInteger("currentVal");
    }

    /**
     * 当前值是否变更。
     *
     * @return 变更结果
     */
    default boolean isCurrentValChanged() {
        return this.checkOriginalData("currentVal", this.getCurrentVal());
    }

    /*
     * 缓存和递进
     */

    /**
     * 获取缓存值。
     *
     * @return 缓存值
     */
    default BigInteger getCacheSize() {
        BigInteger cacheSize = this.getDataBigInteger("cacheSize");
        BigInteger min = this.minCacheSize();
        if (cacheSize == null || min == null) {
            return cacheSize;
        }
        return cacheSize.max(min);
    }

    /**
     * 设置缓存值。
     *
     * @param cacheSize 缓存值
     */
    default void setCacheSize(BigInteger cacheSize) {
        DBObjectUtil.setObject(this, "cacheSize", cacheSize);
    }

    /**
     * 获取缓存值原始值。
     *
     * @return 原始缓存值
     */
    default BigInteger originalCacheSize() {
        return this.getOriginalDataBigInteger("cacheSize");
    }

    /**
     * 缓存值是否变更。
     *
     * @return 变更结果
     */
    default boolean isCacheSizeChanged() {
        return this.checkOriginalData("cacheSize", this.getCacheSize());
    }

    /**
     * 获取缓存值下限。
     *
     * <p>Oracle 等数据库要求缓存值不小于 2，DB2 允许 CACHE 1 及 NO CACHE，
     * 由各数据库覆盖本方法表达方言限制。</p>
     *
     * @return 缓存值下限，不限制时返回 {@code null}
     */
    default BigInteger minCacheSize() {
        return null;
    }

    /**
     * 获取递增值。
     *
     * @return 递增值
     */
    default BigInteger getIncrementBy() {
        return this.getDataBigInteger("incrementBy");
    }

    /**
     * 设置递增值。
     *
     * @param incrementBy 递增值
     */
    default void setIncrementBy(BigInteger incrementBy) {
        DBObjectUtil.setObject(this, "incrementBy", incrementBy);
    }

    /**
     * 获取递增值原始值。
     *
     * @return 原始递增值
     */
    default BigInteger originalIncrementBy() {
        return this.getOriginalDataBigInteger("incrementBy");
    }

    /**
     * 递增值是否变更。
     *
     * @return 变更结果
     */
    default boolean isIncrementByChanged() {
        return this.checkOriginalData("incrementBy", this.getIncrementBy());
    }

    /*
     * 循环和顺序
     */

    /**
     * 判断是否循环。
     *
     * @return 循环返回 {@code true}
     */
    default boolean isCycle() {
        return BooleanUtil.isTrue(this.getDataBoolean("cycle"));
    }

    /**
     * 获取循环属性。
     *
     * @return 循环属性
     */
    default SimpleBooleanProperty cycleProperty() {
        return DBObjectUtil.booleanProperty(this, "cycle");
    }

    /**
     * 设置是否循环。
     *
     * @param cycle 是否循环
     */
    default void setCycle(boolean cycle) {
        DBObjectUtil.setBoolean(this, "cycle", cycle);
    }

    /**
     * 获取循环状态原始值。
     *
     * @return 原始循环状态
     */
    default Boolean originalCycle() {
        return this.getOriginalDataBoolean("cycle");
    }

    /**
     * 循环状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isCycleChanged() {
        return this.checkOriginalData("cycle", this.getDataBoolean("cycle"));
    }

    /**
     * 判断是否顺序。
     *
     * @return 顺序返回 {@code true}
     */
    default boolean isOrder() {
        return BooleanUtil.isTrue(this.getDataBoolean("order"));
    }

    /**
     * 获取顺序属性。
     *
     * @return 顺序属性
     */
    default SimpleBooleanProperty orderProperty() {
        return DBObjectUtil.booleanProperty(this, "order");
    }

    /**
     * 设置是否顺序。
     *
     * @param order 是否顺序
     */
    default void setOrder(boolean order) {
        DBObjectUtil.setBoolean(this, "order", order);
    }

    /**
     * 获取顺序状态原始值。
     *
     * @return 原始顺序状态
     */
    default Boolean originalOrder() {
        return this.getOriginalDataBoolean("order");
    }

    /**
     * 顺序状态是否变更。
     *
     * @return 变更结果
     */
    default boolean isOrderChanged() {
        return this.checkOriginalData("order", this.getDataBoolean("order"));
    }

    /*
     * 创建定义
     */

    /**
     * 获取创建定义。
     *
     * @return 创建定义
     */
    default String getCreateDefinition() {
        return this.getDataString("createDefinition");
    }

    /**
     * 设置创建定义。
     *
     * @param createDefinition 创建定义
     */
    default void setCreateDefinition(String createDefinition) {
        this.putData("createDefinition", createDefinition);
    }

    /**
     * 获取创建定义原始值。
     *
     * @return 原始创建定义
     */
    default String originalCreateDefinition() {
        return this.getOriginalDataString("createDefinition");
    }

    /**
     * 创建定义是否变更。
     *
     * @return 变更结果
     */
    default boolean isCreateDefinitionChanged() {
        return this.checkOriginalData("createDefinition", this.getCreateDefinition());
    }

    /*
     * JavaFX 属性
     */

    /**
     * 获取当前值属性。
     *
     * @return 当前值属性
     */
    default SimpleObjectProperty<BigInteger> currentValProperty() {
        return DBObjectUtil.objectProperty(this, "currentVal", BigInteger.class);
    }

    /**
     * 获取最小值属性。
     *
     * @return 最小值属性
     */
    default SimpleObjectProperty<BigInteger> minValProperty() {
        return DBObjectUtil.objectProperty(this, "minVal", BigInteger.class);
    }

    /**
     * 获取最大值属性。
     *
     * @return 最大值属性
     */
    default SimpleObjectProperty<BigInteger> maxValProperty() {
        return DBObjectUtil.objectProperty(this, "maxVal", BigInteger.class);
    }

    /**
     * 获取缓存值属性。
     *
     * @return 缓存值属性
     */
    default SimpleObjectProperty<BigInteger> cacheSizeProperty() {
        return DBObjectUtil.objectProperty(this, "cacheSize", BigInteger.class);
    }

    /**
     * 获取递增值属性。
     *
     * @return 递增值属性
     */
    default SimpleObjectProperty<BigInteger> incrementByProperty() {
        return DBObjectUtil.objectProperty(this, "incrementBy", BigInteger.class);
    }

    /*
     * 聚合状态和复制
     */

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
        this.setSchema(this.getSchema());
        this.setMinVal(this.getMinVal());
        this.setMaxVal(this.getMaxVal());
        this.setOrder(this.isOrder());
        this.setCycle(this.isCycle());
        this.setCurrentVal(this.getCurrentVal());
        this.setCacheSize(this.getCacheSize());
        this.setIncrementBy(this.getIncrementBy());
        this.setCreateDefinition(this.getCreateDefinition());
    }

    /**
     * 将另一序列的公共当前值复制到当前序列。
     *
     * @param sequence 源序列，允许为 {@code null}
     */
    default void copySequence(DBSequence sequence) {
        if (sequence == null) {
            return;
        }
        this.setName(sequence.getName());
        this.setSchema(sequence.getSchema());
        this.setMinVal(sequence.getMinVal());
        this.setMaxVal(sequence.getMaxVal());
        this.setOrder(sequence.isOrder());
        this.setCycle(sequence.isCycle());
        this.setCacheSize(sequence.getCacheSize());
        this.setCurrentVal(sequence.getCurrentVal());
        this.setIncrementBy(sequence.getIncrementBy());
        this.setCreateDefinition(sequence.getCreateDefinition());
    }
}

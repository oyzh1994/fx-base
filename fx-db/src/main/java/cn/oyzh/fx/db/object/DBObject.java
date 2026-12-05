package cn.oyzh.fx.db.object;

import cn.oyzh.common.object.Destroyable;
import javafx.beans.property.Property;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据库对象基类，维护对象的变更、新增、删除状态及原始数据
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DBObject implements DBBaseObject, Destroyable {

    /**
     * 对象是否变更
     */
    private SimpleBooleanProperty changedProperty;

    /**
     * 对象是否删除
     */
    private SimpleBooleanProperty deletedProperty;

    /**
     * 对象是否新增
     */
    private SimpleBooleanProperty createdProperty;

    /**
     * 变更数据
     */
    private Map<String, Boolean> changedFlag;

    /**
     * 原始数据
     */
    private Map<String, Object> originalData;

    /**
     * 当前数据
     */
    private Map<String, Object> currentData;

    @Override
    public SimpleBooleanProperty changedProperty() {
        if (this.changedProperty == null) {
            this.changedProperty = new SimpleBooleanProperty();
        }
        return this.changedProperty;
    }

    @Override
    public SimpleBooleanProperty deletedProperty() {
        if (this.deletedProperty == null) {
            this.deletedProperty = new SimpleBooleanProperty();
        }
        return this.deletedProperty;
    }

    @Override
    public SimpleBooleanProperty createdProperty() {
        if (this.createdProperty == null) {
            this.createdProperty = new SimpleBooleanProperty();
        }
        return this.createdProperty;
    }

    @Override
    public Map<String, Boolean> changedFlag() {
        if (this.changedFlag == null) {
            this.changedFlag = new HashMap<>();
        }
        return this.changedFlag;
    }

    @Override
    public Map<String, Object> originalData() {
        if (this.originalData == null) {
            this.originalData = new HashMap<>();
        }
        return this.originalData;
    }

    @Override
    public Map<String, Object> currentData() {
        if (this.currentData == null) {
            this.currentData = new HashMap<>();
        }
        return this.currentData;
    }

    /**
     * 状态属性
     */
    private SimpleStringProperty statusProperty;

    @Override
    public SimpleStringProperty statusProperty() {
        if (this.statusProperty == null) {
            this.statusProperty = new SimpleStringProperty();
        }
        return statusProperty;
    }

    @Override
    public void destroy() {
        if (this.changedProperty != null) {
            this.changedProperty.unbind();
            this.changedProperty = null;
        }
        if (this.deletedProperty != null) {
            this.deletedProperty.unbind();
            this.deletedProperty = null;
        }
        if (this.createdProperty != null) {
            this.createdProperty.unbind();
            this.createdProperty = null;
        }
        if (this.statusProperty != null) {
            this.statusProperty.unbind();
            this.statusProperty = null;
        }
        if (this.changedFlag != null) {
            this.changedFlag.clear();
            this.changedFlag = null;
        }
        if (this.originalData != null) {
            this.originalData.clear();
            this.originalData = null;
        }
        if (this.currentData != null) {
            this.currentData.values().stream()
                    .filter(Property.class::isInstance)
                    .map(Property.class::cast)
                    .forEach(Property::unbind);
            this.currentData.clear();
            this.currentData = null;
        }
    }
}

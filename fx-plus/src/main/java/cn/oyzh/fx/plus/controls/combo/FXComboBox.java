package cn.oyzh.fx.plus.controls.combo;

import cn.oyzh.common.object.Destroyable;
import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.adapter.SelectAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.adapter.TipAdapter;
import cn.oyzh.fx.plus.flex.FlexAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.node.NodeGroup;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.validator.ValidatorUtil;
import cn.oyzh.fx.plus.validator.Verifiable;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.scene.Cursor;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.Collection;

/**
 * 下拉框控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXComboBox<T> extends ComboBox<T> implements FlexAdapter, NodeGroup, ThemeAdapter, Verifiable, SelectAdapter<T>, TipAdapter, StateAdapter, FontAdapter, LayoutAdapter, Destroyable {

    {
        NodeManager.init(this);
    }

    /**
     * 是否必须
     */
    private boolean require;

    /**
     * 是否必填。
     *
     * @return 必填
     */
    public boolean isRequire() {
        return require;
    }

    /**
     * 设置必填。
     *
     * @param require 是否必填
     */
    public void setRequire(boolean require) {
        this.require = require;
    }

    @Override
    public boolean validate() {
        if (this.require && this.getSelectedItem() == null) {
            ValidatorUtil.validFail(this);
            return false;
        }
        return Verifiable.super.validate();
    }

    /**
     * 选中内容变化事件
     *
     * @param listener 监听器
     */
    public void selectedItemChanged(ChangeListener<T> listener) {
        this.getSelectionModel().selectedItemProperty().addListener((observableValue, t, t1) -> {
            if (!this.isIgnoreChanged()) {
                listener.changed(observableValue, t, t1);
            }
        });
    }

    /**
     * 选中内容属性
     */
    public ReadOnlyObjectProperty<T> selectedItemProperty() {
        return this.getSelectionModel().selectedItemProperty();
    }

    /**
     * 是否包含数据
     *
     * @param item 数据
     */
    public boolean containsItem(T item) {
        return this.getItems().contains(item);
    }

    /**
     * 添加多个数据
     *
     * @param collection 数据集合
     */
    public void addItems(Collection<T> collection) {
        FXUtil.runWait(() -> this.getItems().addAll(collection));
    }

    /**
     * 添加多个数据
     *
     * @param items 数据数组
     */
    public void addItems(T[] items) {
        FXUtil.runWait(() -> this.getItems().addAll(items));
    }

    @Override
    public void initNode() {
        this.setPickOnBounds(true);
        this.setCursor(Cursor.HAND);
        FlexAdapter.super.initNode();
    }

    /**
     * 执行值处理
     *
     * @param value 值
     */
    public void value(T value) {
        FXUtil.runWait(() -> super.setValue(value));
    }

    /**
     * 获取值
     *
     * @return 处理结果
     */
    public T value() {
        return super.getValue();
    }

    /**
     * 设置提示文本
     *
     * @param promptText 提示文本
     */
    public void promptText(String promptText) {
        FXUtil.runWait(() -> super.setPromptText(promptText));
    }

    /**
     * 设置单元格工厂
     *
     * @param cellFactory 单元格工厂
     */
    public void cellFactory(Callback<ListView<T>, ListCell<T>> cellFactory) {
        FXUtil.runWait(() -> super.setCellFactory(cellFactory));
    }

    /**
     * 设置转换器
     *
     * @param converter 转换器
     */
    public void converter(StringConverter<T> converter) {
        FXUtil.runWait(() -> super.setConverter(converter));
    }

    @Override
    public void resize(double width, double height) {
        double[] size = this.computeSize(width, height);
        super.resize(size[0], size[1]);
        this.resizeNode();
    }

    @Override
    public void setTipText(String tipText) {
        TipAdapter.super.setTipText(tipText);
        if (this.getPromptText() == null || this.getPromptText().isEmpty()) {
            FXUtil.runWait(() -> this.setPromptText(tipText));
        }
    }

    @Override
    public void destroy() {
        //        this.clearItems();
        //        this.setContextMenu(null);
        //        if (this.getSkin() != null) {
        //            this.getSkin().dispose();
        //        }
        NodeDestroyUtil.destroyNode(this);
        NodeDestroyUtil.destroyObject(this);
    }
}

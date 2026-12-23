package cn.oyzh.fx.db.ui;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.column.DBColumnFieldManager;
import cn.oyzh.fx.plus.gui.text.field.SelectTextFiled;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * db字段类型选择框：既可输入自定义类型，也可从方言类型列表中选择。
 *
 * <p>底层复用 {@link SelectTextFiled} 的输入+候选弹窗能力，对外保留原下拉框的
 * 选择/取值接口，设计页与函数页无需改动。选项统一大写展示，但选中的原文
 * （如 {@code char}）会保留，避免仅大小写不同就被标记为已变更。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public class DBFiledTypeComboBox extends SelectTextFiled<String> {

    /**
     * 数据库方言
     */
    private DBDialect dialect;

    /**
     * 大写展示转换器
     */
    private StringConverter<String> converter;

    /**
     * 当前类型值，保留调用方原始大小写或用户输入文本
     */
    private String value;

    /**
     * 当前类型属性，供设计页监听未保存状态
     */
    private final SimpleObjectProperty<String> selectedItemProperty = new SimpleObjectProperty<>(this, "selectedItem");

    /**
     * 程序化回填标志，避免把回填文本当成用户输入
     */
    private boolean internal;

    /**
     * 类型变更监听器
     */
    private final List<ChangeListener<String>> listeners = new ArrayList<>();

    /**
     * 完整候选项，不受输入过滤影响
     */
    private List<String> allItems = new ArrayList<>();

    /**
     * 构造字段类型选择框：选项统一大写展示，但选中值保留调用方文本的大小写。
     */
    public DBFiledTypeComboBox() {
        this.converter = new StringConverter<>() {
            @Override
            public String toString(String item) {
                return item == null ? "" : item.toUpperCase(Locale.ROOT);
            }

            @Override
            public String fromString(String text) {
                return text;
            }
        };
        this.skin().setConverter(this.converter);
        // 弹窗中选中候选项时同步当前值
        super.selectedItemChanged(this::onSkinSelected);
        // 用户直接输入自定义类型时同步当前值
        this.textProperty().addListener((observable, oldText, newText) -> {
            if (this.internal) {
                return;
            }
            this.updateValue(StringUtil.isBlank(newText) ? null : newText.trim(), true);
        });
    }

    /**
     * 弹窗候选项被选中
     *
     * @param item 候选项
     */
    private void onSkinSelected(String item) {
        if (this.internal) {
            return;
        }
        this.updateValue(item, true);
    }

    /**
     * 用户输入文本时按关键字过滤候选类型。
     *
     * @param newValue 输入文本
     * @return 是否继续处理文本变化
     */
    @Override
    protected boolean onTextChanged(String newValue) {
        if (this.internal || this.skin().isTexting()) {
            return super.onTextChanged(newValue);
        }
        this.applyFilter(newValue);
        return super.onTextChanged(newValue);
    }

    /**
     * 按输入文本过滤候选项，并同步弹出层展示。
     *
     * <p>命中完整类型名称时恢复全部候选项，避免输入恰好等于候选类型后
     * 弹出层只剩单项，无法再改选其他类型。过滤仅影响展示，自定义类型仍可输入。</p>
     *
     * @param text 输入文本
     */
    private void applyFilter(String text) {
        String keyword = StringUtil.blankToDefault(text, "").trim();
        boolean showAll = keyword.isEmpty();
        if (!showAll) {
            for (String item : this.allItems) {
                if (StringUtil.equalsIgnoreCase(item, keyword)) {
                    showAll = true;
                    break;
                }
            }
        }
        List<String> filtered = new ArrayList<>();
        for (String item : this.allItems) {
            if (showAll || StringUtil.containsIgnoreCase(item, keyword)) {
                filtered.add(item);
            }
        }
        this.setItemList(filtered);
        if (!this.isFocused()) {
            return;
        }
        FXUtil.runLater(() -> {
            if (filtered.isEmpty()) {
                this.skin().hidePopup();
            } else {
                this.skin().showPopup();
            }
        });
    }

    /**
     * 更新当前值并通知监听器
     *
     * @param value  新值
     * @param notify 是否通知
     */
    private void updateValue(String value, boolean notify) {
        String oldValue = this.value;
        if (Objects.equals(oldValue, value)) {
            return;
        }
        this.value = value;
        this.selectedItemProperty.set(value);
        // 仅大小写不同不算变化，与原来的下拉框行为保持一致
        boolean caseOnly = StringUtil.equalsIgnoreCase(oldValue, value);
        if (notify && !caseOnly && !this.isIgnoreChanged()) {
            for (ChangeListener<String> listener : new ArrayList<>(this.listeners)) {
                listener.changed(this.textProperty(), oldValue, value);
            }
        }
    }

    /**
     * 设置数据库方言并加载对应方言的字段类型
     *
     * @param dialect 数据库方言
     */
    public void setDialect(DBDialect dialect) {
        this.dialect = dialect;
        this.allItems = new ArrayList<>(DBColumnFieldManager.fieldNames(dialect));
        this.setItemList(new ArrayList<>(this.allItems));
    }

    /**
     * 获取数据库方言
     *
     * @return 数据库方言
     */
    public DBDialect getDialect() {
        return dialect;
    }

    /**
     * 设置候选项
     *
     * @param items 候选项
     */
    public void setItem(Collection<String> items) {
        this.allItems = items == null ? new ArrayList<>() : new ArrayList<>(items);
        this.setItemList(new ArrayList<>(this.allItems));
    }

    /**
     * 获取候选项
     *
     * @return 候选项
     */
    public List<String> getItems() {
        List<String> items = this.getItemList();
        return items == null ? List.of() : items;
    }

    /**
     * 获取展示转换器
     *
     * @return 转换器
     */
    public StringConverter<String> getConverter() {
        return converter;
    }

    /**
     * 设置展示转换器
     *
     * @param converter 转换器
     */
    public void setConverter(StringConverter<String> converter) {
        this.converter = converter;
        this.skin().setConverter(converter);
    }

    /**
     * 选择类型：保留调用方文本的大小写作为当前值，展示仍统一大写。
     *
     * <p>服务端读到的类型可能是 {@code char}、{@code varchar} 这类原始写法，
     * 候选项统一大写。若直接选中大写项，监听器会把大写文本写回模型，
     * 仅因大小写不同就把字段标成「已变更」。这里把命中的候选项替换成调用方
     * 原文，再由转换器负责大写展示，使回填前后的文本完全一致。</p>
     *
     * @param type 类型文本，为空则清空选择
     */
    public void select(String type) {
        if (StringUtil.isBlank(type)) {
            this.internal = true;
            try {
                super.clearSelection();
                this.text(null);
            } finally {
                this.internal = false;
            }
            this.updateValue(null, true);
            return;
        }
        boolean matched = false;
        for (int i = 0; i < this.allItems.size(); i++) {
            if (StringUtil.equalsIgnoreCase(this.allItems.get(i), type)) {
                this.allItems.set(i, type);
                matched = true;
                break;
            }
        }
        if (!matched) {
            this.allItems.add(0, type);
        }
        List<String> items = this.getItemList();
        if (items != null) {
            boolean matchedVisible = false;
            for (int i = 0; i < items.size(); i++) {
                if (StringUtil.equalsIgnoreCase(items.get(i), type)) {
                    items.set(i, type);
                    matchedVisible = true;
                    break;
                }
            }
            if (!matchedVisible) {
                items.add(0, type);
            }
        }
        this.internal = true;
        try {
            super.selectItem(type);
        } finally {
            this.internal = false;
        }
        this.updateValue(type, true);
    }

    /**
     * 类型为空时选中首个候选，否则选中给定类型
     *
     * @param type 类型文本
     */
    public void selectFirstIfNull(String type) {
        if (StringUtil.isBlank(type)) {
            List<String> items = this.getItems();
            if (!items.isEmpty()) {
                this.select(items.get(0));
            }
        } else {
            this.select(type);
        }
    }

    /**
     * 获取完整候选类型列表，不受当前输入过滤影响。
     *
     * @return 候选类型
     */
    public List<String> getAllItems() {
        return new ArrayList<>(this.allItems);
    }

    /**
     * 类型变更监听：只有文本真正变化才回调，大小写差异不算变化。
     *
     * @param listener 变更监听
     */
    public void selectedItemChanged(ChangeListener<String> listener) {
        this.listeners.add(listener);
    }

    /**
     * 当前选中的类型：用户输入自定义类型时也返回输入文本。
     *
     * @return 类型文本
     */
    @Override
    public String getSelectedItem() {
        return this.value;
    }

    /**
     * 当前类型属性，供设计页监听未保存状态
     *
     * @return 类型属性
     */
    public ReadOnlyObjectProperty<String> selectedItemProperty() {
        return this.selectedItemProperty;
    }

    /**
     * 当前值：与选中的类型一致，保留原始大小写。
     *
     * @return 类型文本
     */
    @Override
    public String getValue() {
        return this.getSelectedItem();
    }

    /**
     * 是否支持长度
     *
     * @return 结果
     */
    public boolean supportSize() {
        return DBColumnFieldManager.supportSize(this.dialect, this.getSelectedItem());
    }

    /**
     * 是否支持小数
     *
     * @return 结果
     */
    public boolean supportDigits() {
        return DBColumnFieldManager.supportDigits(this.dialect, this.getSelectedItem());
    }

    /**
     * 是否支持自动递增
     *
     * @return 结果
     */
    public boolean supportAutoIncrement() {
        return DBColumnFieldManager.supportAutoIncrement(this.dialect, this.getSelectedItem());
    }

    /**
     * 是否支持默认值
     *
     * @return 结果
     */
    public boolean supportDefaultValue() {
        return DBColumnFieldManager.supportDefaultValue(this.dialect, this.getSelectedItem());
    }

    /**
     * 是否支持当前时间戳
     *
     * @return 结果
     */
    public boolean supportTimestamp() {
        return DBColumnFieldManager.supportTimestamp(this.dialect, this.getSelectedItem());
    }

    /**
     * 是否支持json
     *
     * @return 结果
     */
    public boolean supportJson() {
        return DBColumnFieldManager.supportJson(this.dialect, this.getSelectedItem());
    }

    /**
     * 是否支持值
     *
     * @return 结果
     */
    public boolean supportValue() {
        return DBColumnFieldManager.supportValue(this.dialect, this.getSelectedItem());
    }

    /**
     * 是否支持字符集及排序
     *
     * @return 结果
     */
    public boolean supportCharset() {
        return DBColumnFieldManager.supportCharset(this.dialect, this.getSelectedItem());
    }

    /**
     * 获取示例值
     *
     * @return 示例值
     */
    public Object exampleValue() {
        return DBColumnFieldManager.exampleValue(this.dialect, this.getSelectedItem());
    }
}

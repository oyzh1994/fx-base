package cn.oyzh.fx.db.ui;
import java.util.Locale;
import java.util.Objects;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.column.DBColumnFieldManager;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;
import javafx.beans.value.ChangeListener;
import javafx.util.StringConverter;

/**
 * db字段类型选择框
 *
 * @author oyzh
 * @since 2026-09-02
 */
public class DBFiledTypeComboBox extends FXComboBox<String> {

    /**
     * 数据库方言
     */
    private DBDialect dialect;

    /**
     * 构造字段类型选择框：选项统一大写展示，但选中值保留调用方文本的大小写。
     */
    public DBFiledTypeComboBox() {
        this.setConverter(new StringConverter<>() {
            @Override
            public String toString(String item) {
                return item == null ? "" : item.toUpperCase(Locale.ROOT);
            }

            @Override
            public String fromString(String text) {
                return text;
            }
        });
    }

    /**
     * 设置数据库方言并加载对应方言的字段类型
     *
     * @param dialect 数据库方言
     */
    public void setDialect(DBDialect dialect) {
        this.dialect = dialect;
        this.setItem(DBColumnFieldManager.fieldNames(dialect));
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

    /**
     * 类型变更监听：只有文本真正变化才回调，大小写差异不算变化。
     *
     * <p>字段类型在数据库里可能是 {@code char}、{@code varchar} 这类原始写法，
     * 下拉项统一大写展示。用户重新选中同一类型时，不能因为展示大小写不同就
     * 把模型标成「已变更」。</p>
     *
     * @param listener 变更监听
     */
    @Override
    public void selectedItemChanged(ChangeListener<String> listener) {
        super.selectedItemChanged((observable, oldValue, newValue) -> {
            if (StringUtil.equalsIgnoreCase(oldValue, newValue)) {
                return;
            }
            listener.changed(observable, oldValue, newValue);
        });
    }

    /**
     * 选择类型：保留调用方文本的大小写作为选中值，展示仍统一大写。
     *
     * <p>服务端读到的类型可能是 {@code char}、{@code varchar} 这类原始写法，
     * 选项列表统一大写。若直接选中大写项，监听器会把大写文本写回模型，
     * 仅因大小写不同就把字段标成「已变更」。这里把命中的选项替换成调用方
     * 原文，再由转换器负责大写展示，使回填前后的文本完全一致。</p>
     *
     * @param type 类型文本，为空则清空选择
     */
    @Override
    public void select(String type) {
        if (type == null) {
            super.clearSelection();
            return;
        }
        int index = -1;
        for (int i = 0; i < this.getItems().size(); i++) {
            if (StringUtil.equalsIgnoreCase(this.getItems().get(i), type)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            super.select(type);
            return;
        }
        if (!Objects.equals(this.getItems().get(index), type)) {
            this.setItem(index, type);
        }
        super.select(type);
    }
}

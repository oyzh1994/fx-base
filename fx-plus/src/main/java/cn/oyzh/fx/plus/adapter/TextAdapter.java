package cn.oyzh.fx.plus.adapter;

import cn.oyzh.fx.plus.util.FXUtil;
import javafx.beans.value.ChangeListener;
import javafx.scene.Node;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Labeled;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumnBase;
import javafx.scene.control.TextInputControl;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;

/**
 * 文本适配器
 *
 * @author oyzh
 * @since 2023-10-09
 */
public interface TextAdapter extends PropAdapter{

    /**
     * 设置文本
     *
     * @param text 文本
     */
    default void text(String text) {
        if (this instanceof Text textNode) {
            FXUtil.runWait(() -> textNode.setText(text));
        } else if (this instanceof Labeled labeled) {
            FXUtil.runWait(() -> labeled.setText(text));
        } else if (this instanceof TextInputControl inputControl) {
            FXUtil.runWait(() -> inputControl.setText(text));
        } else if (this instanceof MenuItem menuItem) {
            FXUtil.runWait(() -> menuItem.setText(text));
        }
    }

    /**
     * 设置图标
     *
     * @param node 节点
     */
    default void graphic(Node node) {
        if (this instanceof Labeled labeled) {
            FXUtil.runWait(() -> labeled.setGraphic(node));
        } else if (this instanceof MenuItem menuItem) {
            FXUtil.runWait(() -> menuItem.setGraphic(node));
        } else if (this instanceof TableColumnBase<?, ?> column) {
            FXUtil.runWait(() -> column.setGraphic(node));
        }
    }

    /**
     * 设置提示文本
     *
     * @param promptText 提示文本
     */
    default void promptText(String promptText) {
        if (this instanceof TextInputControl inputControl) {
            FXUtil.runWait(() -> inputControl.setPromptText(promptText));
        } else if (this instanceof ComboBoxBase<?> comboBox) {
            FXUtil.runWait(() -> comboBox.setPromptText(promptText));
        }
    }

    /**
     * 设置是否可编辑
     *
     * @param editable 是否可编辑
     */
    default void editable(boolean editable) {
        if (this instanceof TextInputControl inputControl) {
            FXUtil.runWait(() -> inputControl.setEditable(editable));
        } else if (this instanceof TableColumnBase<?, ?> column) {
            FXUtil.runWait(() -> column.setEditable(editable));
        }
    }

    /**
     * 设置文本颜色
     *
     * @param textFill 文本颜色
     */
    default void textFill(Paint textFill) {
        if (this instanceof Labeled labeled) {
            FXUtil.runWait(() -> labeled.setTextFill(textFill));
        }
    }

    /**
     * 设置是否自动换行
     *
     * @param wrapText 是否自动换行
     */
    default void wrapText(boolean wrapText) {
        if (this instanceof Labeled labeled) {
            FXUtil.runWait(() -> labeled.setWrapText(wrapText));
        }
    }

    /**
     * 解除文本变化监听器
     */
    default void unbindTextChangeListener() {
        if (this instanceof Text text) {
            text.textProperty().unbind();
        } else if (this instanceof Labeled labeled) {
            labeled.textProperty().unbind();
        } else if (this instanceof TextInputControl inputControl) {
            inputControl.textProperty().unbind();
        // } else if (this instanceof GenericStyledArea<?, ?, ?> area) {
        }
    }

    /**
     * 移除文本变化监听器
     *
     * @param listener 监听器
     */
    default void removeTextChangeListener(ChangeListener<String> listener) {
        if (listener == null) {
            return;
        }
        if (this instanceof Text text) {
            text.textProperty().removeListener(listener);
        } else if (this instanceof Labeled labeled) {
            labeled.textProperty().removeListener(listener);
        } else if (this instanceof TextInputControl inputControl) {
            inputControl.textProperty().removeListener(listener);
        // } else if (this instanceof GenericStyledArea<?, ?, ?> area) {
        //     area.textProperty().removeListener(listener);
        }
    }

    /**
     * 添加文本变化事件
     *
     * @param listener 监听器
     */
    default void addTextChangeListener(ChangeListener<String> listener) {
        if (listener != null) {
//            synchronized (this) {
                if (this instanceof Text text) {
                    text.textProperty().addListener(listener);
//                    text.textProperty().addListener(new WeakChangeListener<>(listener));
                } else if (this instanceof Labeled labeled) {
                    labeled.textProperty().addListener(listener);
//                    labeled.textProperty().addListener(new WeakChangeListener<>(listener));
                } else if (this instanceof TextInputControl inputControl) {
                    inputControl.textProperty().addListener(listener);
//                    inputControl.textProperty().addListener(new WeakChangeListener<>(listener));
//                 } else if (this instanceof GenericStyledArea<?, ?, ?> area) {
//                     area.textProperty().addListener(listener);
//                    area.textProperty().addListener(new WeakChangeListener<>(listener));
                }
//            }
        }
    }

    /**
     * 获取去除空格的文本
     *
     * @return 文本
     */
    default String getTextTrim() {
        String str = null;
        if (this instanceof Text text) {
            str = text.getText();
        } else if (this instanceof Labeled labeled) {
            str = labeled.getText();
        } else if (this instanceof TextInputControl inputControl) {
            str = inputControl.getText();
        // } else if (this instanceof GenericStyledArea<?, ?, ?> area) {
        //     str = area.getText();
        }
        return str == null ? null : str.trim();
    }

    /**
     * 是否忽略节点改变事件
     *
     * @return 结果
     */
    default boolean isIgnoreChanged() {
        Object _ignoreChanged = this.getProp("_ignoreChanged");
        return _ignoreChanged instanceof Boolean && (boolean) _ignoreChanged;
    }

    /**
     * 设置忽略节点改变事件
     *
     * @param ignoreChanged 忽略节点改变事件
     */
    default void setIgnoreChanged(boolean ignoreChanged) {
        this.setProp("_ignoreChanged", ignoreChanged);
    }
}

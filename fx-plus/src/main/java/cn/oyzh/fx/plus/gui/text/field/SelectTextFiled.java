package cn.oyzh.fx.plus.gui.text.field;

import cn.oyzh.common.thread.TaskManager;
import cn.oyzh.fx.plus.gui.skin.SelectTextFiledSkin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 可选择文本输入框
 *
 * @author oyzh
 * @since 2024-07-12
 */
public class SelectTextFiled<T> extends LimitTextField {

    @Override
    public SelectTextFiledSkin<T> skin() {
        return (SelectTextFiledSkin<T>) super.skin();
    }

    @Override
    protected SelectTextFiledSkin<T> createDefaultSkin() {
        return new SelectTextFiledSkin<>(this);
    }

    /**
     * 添加候选项
     *
     * @param item 候选项
     */
    public void addItem(T item) {
        if (this.getItemList() == null) {
            this.setItemList(new ArrayList<>());
        }
        this.getItemList().add(item);
    }

    /**
     * 设置候选项列表
     *
     * @param itemList 候选项列表
     */
    public void setItemList(List<T> itemList) {
        this.skin().setItemList(itemList);
    }

    /**
     * 获取候选项列表
     *
     * @return 候选项列表
     */
    public List<T> getItemList() {
        return this.skin().getItemList();
    }

    /**
     * 清空候选项列表
     */
    public void clearItemList() {
        this.skin().clearItemList();
    }

    /**
     * 获取候选项数量
     *
     * @return 候选项数量
     */
    public int getItemSize() {
        return this.skin().getItemSize();
    }

    /**
     * 设置行高
     *
     * @param lineHeight 行高
     */
    public void setLineHeight(double lineHeight) {
        this.skin().setLineHeight(lineHeight);
    }

    /**
     * 获取行高
     *
     * @return 行高
     */
    public double getLineHeight() {
        return this.skin().getLineHeight();
    }

    /**
     * 选中候选项
     *
     * @param item 候选项
     */
    public void selectItem(T item) {
        this.skin().selectItem(item);
        this.skin().setTexting();
        SelectTextFiledSkin<T> skin = this.skin();
        if (skin != null && skin.getConverter() != null) {
            this.text(skin.getConverter().toString(item));
        } else {
            this.text(item.toString());
        }
//        this.skin().clearTexting();
    }

    /**
     * 按下标选中候选项
     *
     * @param index 下标
     */
    public void selectIndex(int index) {
        this.skin().selectIndex(index);
    }

    /**
     * 获取选中项
     *
     * @return 选中项
     */
    public T getSelectedItem() {
        return this.skin().getSelectedItem();
    }

    /**
     * 设置选中项变更监听
     *
     * @param listener 选中项变更监听
     */
    public void selectedItemChanged(Consumer<T> listener) {
        this.skin().selectItemChanged(listener);
    }

    /**
     * 文本变更事件
     *
     * @param newValue 新文本
     * @return 结果
     */
    protected boolean onTextChanged(String newValue) {
        if (this.skin().isTexting()) {
            this.skin().clearTexting();
            this.skin().hidePopup();
            return false;
        }
        if (!this.isFocused()) {
            this.skin().hidePopup();
            return false;
        }
        if (this.isDisable()) {
            this.skin().hidePopup();
            return false;
        }
        // 移除选区
        this.clearSelection();
        return true;
    }

    @Override
    public void initNode() {
        this.addTextChangeListener((observableValue, s, t1) -> {
            TaskManager.startDelay(() -> this.onTextChanged(t1), 50);
        });
        //this.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
        //    if (event.getCode() == KeyCode.DOWN && !this.skin().isItemEmpty()) {
        //        this.skin().selectFirst();
        //        event.consume();
        //    }
        //});
        super.initNode();
    }

    /**
     * 清除选区
     */
    public void clearSelection() {
        this.skin().clearSelection();
    }

    /**
     * 选中首个
     */
    public void selectFirstItem() {
        this.skin().selectFirst();
    }

    @Override
    public void destroy() {
        this.clearItemList();
        super.destroy();
    }
}

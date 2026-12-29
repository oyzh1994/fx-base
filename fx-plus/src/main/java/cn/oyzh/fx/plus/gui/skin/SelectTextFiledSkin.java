package cn.oyzh.fx.plus.gui.skin;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.plus.controls.list.FXListView;
import cn.oyzh.fx.plus.controls.pane.FXScrollPane;
import cn.oyzh.fx.plus.controls.popup.FXPopup;
import cn.oyzh.fx.plus.controls.svg.SVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.SelectSVGGlyph;
import cn.oyzh.fx.plus.node.NodeUtil;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.util.ListViewUtil;
import cn.oyzh.fx.plus.util.PropertiesUtil;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.WindowEvent;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 可选择文本输入框皮肤，带下拉候选列表
 *
 * @author oyzh
 * @since 2024-07-12
 */
public class SelectTextFiledSkin<T> extends ActionTextFieldSkin {

    /**
     * 弹窗组件
     */
    protected FXPopup popup;

    /**
     * 行高
     */
    protected double lineHeight = 25;

    /**
     * 转换器
     */
    private StringConverter<T> converter;

    /**
     * 节点变更事件
     */
    protected Consumer<T> selectItemChanged;

    /**
     * 获取转换器
     *
     * @return 转换器
     */
    public StringConverter<T> getConverter() {
        return converter;
    }

    /**
     * 设置转换器
     *
     * @param converter 转换器
     */
    public void setConverter(StringConverter<T> converter) {
        this.converter = converter;
    }

    /**
     * 获取行高
     *
     * @return 行高
     */
    public double getLineHeight() {
        return lineHeight;
    }

    /**
     * 设置行高
     *
     * @param lineHeight 行高
     */
    public void setLineHeight(double lineHeight) {
        this.lineHeight = lineHeight;
    }

    /**
     * 获取选中项变更回调
     *
     * @return 选中项变更回调
     */
    public Consumer<T> selectItemChanged() {
        return selectItemChanged;
    }

    /**
     * 设置选中项变更回调
     *
     * @param selectItemChanged 选中项变更回调
     */
    public void selectItemChanged(Consumer<T> selectItemChanged) {
        this.selectItemChanged = selectItemChanged;
    }

    @Override
    protected void onButtonClick(MouseEvent event) {
        if (this.popup == null) {
            this.initPopup();
        }
        if (this.popup.isShowing() || this.isItemEmpty()) {
            this.hidePopup();
        } else {
            this.showPopup();
        }
    }

    /**
     * 隐藏弹窗
     */
    public void hidePopup() {
        if (this.popup != null && this.popup.isShowing()) {
            this.popup.hide();
        }
    }

    /**
     * 显示弹窗
     */
    public void showPopup() {
        if (this.isItemEmpty()) {
            this.hidePopup();
            return;
        }
        if (this.popup != null) {
            this.calcSize();
            TextField textField = this.getSkinnable();
            this.popup.showFixed(textField, -1, 0);
            // 设置数据
            FXListView<T> listView = this.listView();
            listView.setIgnoreChanged(true);
            listView.setItem(this.getItemList());
            listView.clearSelection();
            listView.setIgnoreChanged(false);
            // 同步布局
            if (NodeUtil.isOrientationRightToLeft(textField)) {
                listView.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
            } else {
                listView.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
            }
        }
    }

    /**
     * 执行预览
     */
    protected void doPreview() {
        // 选中数据
        T item = this.listView().getSelectedItem();
        // 设置数据中标志位
        this.setTexting();
        FXUtil.runWait(() -> {
            if (item == null) {
                this.getSkinnable().clear();
            } else if (this.converter != null) {
                this.getSkinnable().setText(this.converter.toString(item));
            } else {
                this.getSkinnable().setText(item.toString());
            }
        });
    }

    /**
     * 执行选中
     */
    protected void doSelected() {
        // 选中数据
        T item = this.listView().getSelectedItem();
        // 执行选中
        this.doSelected(item);
    }

    /**
     * 执行选中
     *
     * @param item 选中的节点
     */
    protected void doSelected(T item) {
        // 执行预览
        this.doPreview();
        // 设置数据中标志位
        if (item != null && this.selectItemChanged != null) {
            this.selectItemChanged.accept(item);
        }
        if (this.popup == null) {
            this.initPopup();
        }
        this.listView().select(item);
        this.hidePopup();
    }

    /**
     * 初始化弹窗
     */
    protected void initPopup() {
        this.popup = new FXPopup();
        this.popup.setAutoFix(true);
        this.popup.setOnHidden(this::onPopupHide);
        this.popup.setOnShowing(this::onPopupShowing);
        Color color = ThemeManager.currentBackgroundColor();
        this.popup.getScene().setFill(color);
        TextField textField = this.getSkinnable();
        FXListView<T> listView = new FXListView<>();
        // 设置数据
        listView.setItem(this.getItemList());
        //// 选中内容变化时仅预览（更新文本），不关闭弹窗、不触发selectItemChanged
        // listView.selectedItemChanged((observableValue, t, t1) -> {
        //    if (!listView.isIgnoreChanged()) {
        //        previewFunc.run();
        //        FXUtil.runPulse(this.popup::requestFocus);
        //    }
        //});
        // 鼠标点击时确认选择并关闭弹窗
        listView.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (this.popup != null && this.popup.isShowing()) {
                this.doSelected();
            }
        });
        // 键盘回车时确认选择并关闭弹窗
        listView.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ENTER) {
                this.doSelected();
            }
        });
        listView.setCellFactory(new Callback<>() {
            @Override
            public ListCell<T> call(ListView<T> param) {
                return new ListCell<>() {
                    @Override
                    protected void updateItem(T item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            this.setText(null);
                        } else {
                            if (converter != null) {
                                this.setText(converter.toString(item));
                            } else {
                                this.setText(item.toString());
                            }
                            this.setHeight(lineHeight);
                            this.setMaxHeight(lineHeight);
                            this.setMinHeight(lineHeight);
                            this.setPrefHeight(lineHeight);
                            ListViewUtil.highlightCell(this);
                        }
                    }
                };
            }
        });
        // 监听节点变化
        listView.setPadding(Insets.EMPTY);
        FXScrollPane scrollPane = new FXScrollPane(listView);
        scrollPane.setPadding(Insets.EMPTY);
        // 绑定大小
        scrollPane.prefWidthProperty().bind(textField.widthProperty());
        listView.prefWidthProperty().bind(textField.widthProperty());
        listView.prefHeightProperty().bind(scrollPane.heightProperty());
        this.popup.content(scrollPane);
    }

    /**
     * 构造选取文本字段皮肤对象。
     *
     * @param textField 文本框
     */
    public SelectTextFiledSkin(TextField textField) {
        super(textField);
    }

    @Override
    protected SVGGlyph getButton() {
        if (super.button == null) {
            super.button = new SelectSVGGlyph();
            super.initButton(super.button);
        }
        return super.button;
    }

    @Override
    protected void updateButtonVisibility() {
        boolean visible = this.getSkinnable().isVisible();
        boolean disable = this.getSkinnable().isDisable();
        boolean hasFocus = this.getSkinnable().isFocused();
        boolean shouldBeVisible = !disable && visible && hasFocus;
        this.button.setVisible(shouldBeVisible);
    }

    /**
     * 获取list列表组件
     *
     * @return list列表组件
     */
    public FXListView<T> listView() {
        FXScrollPane scrollPane = this.scrollPane();
        return (FXListView<T>) scrollPane.getContent();
    }

    /**
     * 获取滚动组件
     *
     * @return 滚动组件
     */
    protected FXScrollPane scrollPane() {
        if (this.popup == null) {
            this.initPopup();
        }
        return (FXScrollPane) this.popup.content();
    }

    /**
     * 计算大小
     */
    protected void calcSize() {
        FXScrollPane scrollPane = this.scrollPane();
        double height = this.getItemSize() * this.lineHeight + 4;
        if (height > 300) {
            height = 300;
        }
        scrollPane.setRealHeight(height);
    }

    /**
     * 选择内容
     *
     * @param item 内容
     */
    public void selectItem(T item) {
        if (item != null) {
//            if (this.popup == null) {
//                this.initPopup();
//            }
//            this.listView().select(item);
            // 执行选中
            this.doSelected(item);
        }
    }

    /**
     * 选择首个
     */
    public void selectFirst() {
        this.listView().selectFirst();
    }

    /**
     * 选择下标
     *
     * @param index 下标
     */
    public void selectIndex(int index) {
        this.listView().select(index);
    }

    /**
     * 内容列表
     */
    private List<T> itemList;

    /**
     * 获取内容列表
     *
     * @return 内容列表
     */
    public List<T> getItemList() {
        return this.itemList;
    }

    /**
     * 设置内容列表
     *
     * @param itemList 内容列表
     */
    public void setItemList(List<T> itemList) {
        this.itemList = itemList;
    }

    /**
     * 清除内容列表
     */
    public void clearItemList() {
        if (this.popup != null) {
            this.listView().clearItems();
        }
        try {
            if (this.itemList != null) {
                this.itemList.clear();
            }
        } catch (UnsupportedOperationException ignore) {

        }
    }

    /**
     * 获取内容大小
     *
     * @return 内容大小
     */
    public int getItemSize() {
        return this.getItemList().size();
    }

    /**
     * 内容是否为空
     *
     * @return 结果
     */
    public boolean isItemEmpty() {
        return CollectionUtil.isEmpty(this.getItemList());
    }

    /**
     * 弹窗是否显示中
     *
     * @return 结果
     */
    public boolean isPopupShowing() {
        return this.popup != null && this.popup.isShowing();
    }

    /**
     * 弹窗隐藏事件
     *
     * @param event 事件
     */
    protected void onPopupHide(WindowEvent event) {

    }

    /**
     * 弹窗显示中事件
     *
     * @param event 事件
     */
    protected void onPopupShowing(WindowEvent event) {
    }

    /**
     * 获取选中的节点
     *
     * @return 节点
     */
    public T getSelectedItem() {
        return this.listView().getSelectedItem();
    }

    /**
     * 移除选区
     */
    public void clearSelection() {
        this.listView().clearSelection();
    }

    /**
     * 获取选中的索引
     *
     * @return 索引
     */
    public int getSelectedIndex() {
        return this.listView().getSelectedIndex();
    }

    /**
     * 是否输入文本中
     *
     * @return 结果
     */
    public boolean isTexting() {
        return PropertiesUtil.has(this.getSkinnable(), "texting");
    }

    /**
     * 设置输入文本中
     */
    public void setTexting() {
        PropertiesUtil.set(this.getSkinnable(), "texting", true);
    }

    /**
     * 清除设置文本中
     */
    public void clearTexting() {
        PropertiesUtil.remove(this.getSkinnable(), "texting");
    }

    @Override
    protected double getButtonSizeMax() {
        return 12;
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        super.layoutChildren(x, y, w, h);
        // 通过 CSS 查找文本节点，并强制设为 LTR
        Set<Node> textNode = getSkinnable().lookupAll(".text");
        if (textNode != null) {
            for (Node node : textNode) {
                if (node instanceof Text text) {
                    text.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
                }
            }
        }
    }

    @Override
    public void dispose() {
        if (this.popup != null) {
            this.popup.setOnHidden(null);
            this.popup.setOnShowing(null);
            this.listView().prefWidthProperty().unbind();
            this.listView().prefHeightProperty().unbind();
            this.scrollPane().prefWidthProperty().unbind();
            this.popup = null;
        }
        this.converter = null;
        this.selectItemChanged = null;
        super.dispose();
    }
}

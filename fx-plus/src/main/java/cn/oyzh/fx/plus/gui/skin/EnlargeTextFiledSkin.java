package cn.oyzh.fx.plus.gui.skin;

import cn.oyzh.fx.plus.gui.svg.glyph.CancelSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.EnlargeSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.SubmitSVGGlyph;
import cn.oyzh.fx.plus.controls.box.FXHBox;
import cn.oyzh.fx.plus.controls.box.FXVBox;
import cn.oyzh.fx.plus.controls.svg.SVGGlyph;
import cn.oyzh.fx.plus.controls.text.area.FXTextArea;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.window.PopupExt;
import cn.oyzh.i18n.I18nHelper;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

/**
 * 展开文本输入框皮肤
 *
 * @author oyzh
 * @since 2024-07-09
 */
public class EnlargeTextFiledSkin extends ActionTextFieldSkin {

    /**
     * 展开宽
     */
    protected double enlargeWidth = 350;

    /**
     * 获取展开宽。
     *
     * @return 展开宽
     */
    public double getEnlargeWidth() {
        return enlargeWidth;
    }

    /**
     * 设置展开宽。
     *
     * @param enlargeWidth 展开宽
     */
    public void setEnlargeWidth(double enlargeWidth) {
        this.enlargeWidth = enlargeWidth;
    }

    /**
     * 获取展开高。
     *
     * @return 展开高
     */
    public double getEnlargeHeight() {
        return enlargeHeight;
    }

    /**
     * 设置展开高。
     *
     * @param enlargeHeight 展开高
     */
    public void setEnlargeHeight(double enlargeHeight) {
        this.enlargeHeight = enlargeHeight;
    }

    /**
     * 展开高
     */
    protected double enlargeHeight = 280;

    /**
     * 弹窗组件
     */
    protected PopupExt popup;

    @Override
    protected void onButtonClick(MouseEvent e) {
        if (this.popup == null) {
            this.popup = new PopupExt();
            this.popup.setWidth(this.enlargeWidth);
            this.popup.setHeight(this.enlargeHeight);
            this.popup.setOnHiding(windowEvent -> this.handleHide());
        }
        // 输入框
        TextField textField = this.getSkinnable();
        textField.setDisable(true);
        // 文本节点
        FXTextArea textArea = new FXTextArea();
        textArea.setPromptText(I18nHelper.pleaseInputContent());
        textArea.setText(this.getText());
        // 按钮
        SubmitSVGGlyph ok = new SubmitSVGGlyph();
        ok.setOnMousePrimaryClicked(event -> this.onSubmit(textArea.getTextTrim()));
        CancelSVGGlyph cancel = new CancelSVGGlyph();
        cancel.setOnMousePrimaryClicked(event -> this.handleHide());
        HBox.setMargin(ok, new Insets(5, 0, 0, 5));
        HBox.setMargin(cancel, new Insets(5, 0, 0, 15));
        FXHBox hBox = new FXHBox(ok, cancel);
        // 组装阶段
        FXVBox vBox = new FXVBox(textArea, hBox);
        this.popup.content(vBox);
        this.popup.setOnHiding(event -> this.onSubmit(textArea.getTextTrim()));
        this.popup.showPopup(textField);
    }

    /**
     * 隐藏弹窗并恢复控件状态
     */
    protected void handleHide() {
        this.popup.hide();
        this.getSkinnable().setDisable(false);
        this.resetButtonColor();
    }

    /**
     * 内容提交事件
     *
     * @param text 内容
     */
    protected void onSubmit(String text) {
        this.setText(text);
        this.handleHide();
    }

    /**
     * 以指定文本输入框构造展开文本输入框皮肤。
     *
     * @param textField 文本输入框
     */
    public EnlargeTextFiledSkin(TextField textField) {
        super(textField);
    }

    @Override
    protected SVGGlyph getButton() {
        if (this.button == null) {
            this.button = new EnlargeSVGGlyph();
            super.initButton(this.button);
        }
        return this.button;
    }

    @Override
    protected void updateButtonVisibility() {
        boolean visible = this.getSkinnable().isVisible();
        boolean disable = this.getSkinnable().isDisable();
        boolean hasFocus = this.getSkinnable().isFocused();
        boolean shouldBeVisible = !disable && visible && hasFocus;
        this.button.setVisible(shouldBeVisible);
    }

    @Override
    public void dispose() {
        NodeDestroyUtil.destroyObject(this.popup);
        this.popup = null;
        super.dispose();
    }
}

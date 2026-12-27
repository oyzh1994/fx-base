package cn.oyzh.fx.plus.gui.skin;

import atlantafx.base.controls.Calendar;
import cn.oyzh.common.date.LocalDateTimeUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.gui.text.field.DateTimeTextField;
import cn.oyzh.fx.plus.gui.svg.glyph.CancelSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.DateSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.SubmitSVGGlyph;
import cn.oyzh.fx.plus.controls.box.FXHBox;
import cn.oyzh.fx.plus.controls.box.FXVBox;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;
import cn.oyzh.fx.plus.controls.label.FXLabel;
import cn.oyzh.fx.plus.controls.svg.SVGGlyph;
import cn.oyzh.fx.plus.window.PopupExt;
import cn.oyzh.i18n.I18nHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 日期时间输入框皮肤
 *
 * @author oyzh
 * @since 2024-07-10
 */
public class DateTimeTextFieldSkin extends ActionTextFieldSkin {

    /**
     * 获取日期格式化器
     *
     * @return 日期格式化器
     */
    public DateTimeFormatter getFormatter() {
        return formatter;
    }

    /**
     * 设置日期格式化器
     *
     * @param formatter 日期格式化器
     */
    public void setFormatter(DateTimeFormatter formatter) {
        this.formatter = formatter;
    }

    /**
     * 日期格式化器
     */
    private DateTimeFormatter formatter;

    /**
     * 弹窗
     */
    private PopupExt popup;

    /**
     * 获取格式化器，未设置时使用默认格式 yyyy-MM-dd HH:mm:ss
     *
     * @return 日期格式化器
     */
    protected DateTimeFormatter formatter() {
        if (this.formatter == null) {
            this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        }
        return this.formatter;
    }

    @Override
    protected void onButtonClick(MouseEvent e) {
        // 文本输入框
        TextField textField = this.getSkinnable();
        textField.setDisable(true);

        // 日期组件
        Calendar calendar = new Calendar();
        calendar.setCursor(Cursor.HAND);
        // 初始化时间
        LocalDateTime dateTime = this.getLocalDateTime();
        if (dateTime == null) {
            dateTime = LocalDateTime.now();
        }
        calendar.setValue(dateTime.toLocalDate());

        // 小时文本框
        FXLabel labelHour = new FXLabel(I18nHelper.hour());
        // 小时下拉框
        FXComboBox<String> hour = new FXComboBox<>();
        hour.setRealWidth(70);

        // 分钟文本框
        FXLabel labelMinute = new FXLabel(I18nHelper.minute());
        // 分钟下拉框
        FXComboBox<String> minute = new FXComboBox<>();
        minute.setRealWidth(70);

        // 秒文本框
        FXLabel labelSecond = new FXLabel(I18nHelper.seconds());
        // 秒下拉框
        FXComboBox<String> second = new FXComboBox<>();
        second.setRealWidth(70);
        Insets insets1 = new Insets(0, 5, 0, 5);
        HBox.setMargin(labelHour, insets1);
        HBox.setMargin(labelMinute, insets1);
        HBox.setMargin(labelSecond, new Insets(0, 0, 0, 5));

        for (int i = 0; i < 24; i++) {
            hour.getItems().add(i < 10 ? "0" + i : i + "");
        }
        for (int i = 0; i < 60; i++) {
            minute.getItems().add(i < 10 ? "0" + i : i + "");
        }
        for (int i = 0; i < 60; i++) {
            second.getItems().add(i < 10 ? "0" + i : i + "");
        }

        // 选择时分秒
        hour.select(dateTime.getHour());
        minute.select(dateTime.getMinute());
        second.select(dateTime.getSecond());

        // 时间组件
        FXHBox timeBox = new FXHBox();
        timeBox.setAlignment(Pos.CENTER);
        timeBox.setRealHeight(30);
        timeBox.addChild(hour);
        timeBox.addChild(labelHour);
        timeBox.addChild(minute);
        timeBox.addChild(labelMinute);
        timeBox.addChild(second);
        timeBox.addChild(labelSecond);

        // 按钮组件
        SubmitSVGGlyph submit = new SubmitSVGGlyph();
        submit.setOnMousePrimaryClicked(mouseEvent -> {
            LocalDate date = calendar.getValue();
            if (date == null) {
                this.setText("");
            } else {
                LocalTime localTime = LocalTime.of(hour.getSelectedIndex(), minute.getSelectedIndex(), second.getSelectedIndex());
                LocalDateTime time = LocalDateTimeUtil.of(date, localTime);
                this.setText(this.formatter().format(time));
            }
            this.handleHide();
        });
        CancelSVGGlyph cancel = new CancelSVGGlyph();
        //        cancel.setSizeStr("11");
        cancel.setOnMousePrimaryClicked(mouseEvent -> this.handleHide());
        // 按钮组件
        FXHBox hBox = new FXHBox(submit, cancel);
        hBox.setRealHeight(30);
        HBox.setMargin(submit, new Insets(5, 0, 0, 3));
        HBox.setMargin(cancel, new Insets(5, 0, 0, 15));

        // 布局组件
        FXVBox vBox = new FXVBox();
        vBox.addChild(calendar);
        vBox.addChild(timeBox);
        vBox.addChild(hBox);

        // 监听时间变化
        calendar.valueProperty().addListener((observableValue, localDate1, t1) -> {
            if (t1 == null) {
                timeBox.disable();
            } else {
                timeBox.enable();
            }
        });

        // 初始化弹窗
        if (this.popup == null) {
            this.popup = new PopupExt();
            this.popup.setWidth(300);
            this.popup.setOnHiding(windowEvent -> this.handleHide());
        }
        this.popup.setContentNode(vBox);
        this.popup.showPopup(this.getSkinnable());
    }

    /**
     * 解析当前文本为日期时间
     *
     * @return 日期时间，解析失败返回 null
     */
    protected LocalDateTime getLocalDateTime() {
        String text = this.getText();
        if (StringUtil.isNotBlank(text)) {
            try {
                return LocalDateTime.parse(text, this.formatter());
            } catch (DateTimeParseException ignore) {
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
            return DateTimeTextField.parseDateTime(text);
        }
        return null;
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
     * 构造日期时间文本字段皮肤对象。
     *
     * @param textField 文本框
     */
    public DateTimeTextFieldSkin(TextField textField) {
        super(textField);
    }

    @Override
    protected SVGGlyph getButton() {
        if (super.button == null) {
            super.button = new DateSVGGlyph();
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
}

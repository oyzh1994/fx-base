package cn.oyzh.fx.plus.information;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.thread.ExecutorUtil;
import cn.oyzh.fx.plus.controls.button.FXButton;
import cn.oyzh.fx.plus.controls.svg.SVGGlyph;
import cn.oyzh.fx.plus.font.FontUtil;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.tooltip.TooltipUtil;
import cn.oyzh.fx.plus.util.ControlUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.util.PropertiesUtil;
import cn.oyzh.fx.plus.window.StageAdapter;
import cn.oyzh.fx.plus.window.StageManager;
import cn.oyzh.i18n.I18nHelper;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Window;

import javax.swing.*;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

/**
 * 消息盒子
 *
 * @author oyzh
 * @since 2023-10-25
 */
public class MessageBox {

    /**
     * 启用新式样式
     */
    public static boolean enableNewStyle = true;

    /**
     * 异常解析器
     */
    private static Function<Throwable, String> Exception_Parser;

    /**
     * 注册异常解析器
     *
     * @param exceptionParser 异常解析器
     */
    public static void registerExceptionParser(Function<Throwable, String> exceptionParser) {
        Exception_Parser = exceptionParser;
    }

    /**
     * 确认窗口
     *
     * @param content 文本信息
     */
    @Deprecated
    public static boolean confirm(String content) {
        return confirm(I18nHelper.tips(), content, null, StageManager.getFrontWindow());
    }

    /**
     * 确认窗口
     *
     * @param content 文本信息
     * @param owner   父窗口
     */
    public static boolean confirm(String content, Window owner) {
        return confirm(I18nHelper.tips(), content, null, owner);
    }

    /**
     * 确认窗口
     *
     * @param title   标题信息
     * @param content 文本信息
     */
    @Deprecated
    public static boolean confirm(String title, String content) {
        return confirm(title, content, null, StageManager.getFrontWindow());
    }

    /**
     * 确认窗口
     *
     * @param title   标题信息
     * @param content 文本信息
     * @param owner   父窗口
     */
    public static boolean confirm(String title, String content, Window owner) {
        return confirm(title, content, null, owner);
    }

    /**
     * 确认窗口
     *
     * @param title   标题信息
     * @param content 文本信息
     * @param header  头信息
     */
    @Deprecated
    public static boolean confirm(String title, String content, String header) {
        return confirm(title, content, header, StageManager.getFrontWindow());
    }

    /**
     * 确认窗口
     *
     * @param title      标题信息
     * @param content    文本信息
     * @param headerText 头信息
     * @param owner      父窗口
     */
    public static boolean confirm(String title, String content, String headerText, Window owner) {
        String finalContent = content == null ? "" : content;
        AtomicReference<Boolean> result = new AtomicReference<>();
        FXUtil.runWait(() -> {
            //            if (FXUtil.isEnablePreview()) {
            if (enableNewStyle) {
                FXButton button1 = new FXButton(I18nHelper.ok());
                button1.addClass("accent");
                FXButton button2 = new FXButton(I18nHelper.cancel());
                AlertStage stage = new AlertStage(Alert.AlertType.CONFIRMATION, finalContent, List.of(button1, button2));
                stage.title(title);
                stage.initOwner(StageManager.resolveDialogOwner(owner));
                result.set(button1.equals(stage.getResult()));
            } else {
                ButtonType button1 = new ButtonType(I18nHelper.ok());
                ButtonType button2 = new ButtonType(I18nHelper.cancel());
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, finalContent, button1, button2);
                alert.setTitle(title);
                alert.initOwner(StageManager.resolveDialogOwner(owner));
                alert.setHeaderText(headerText);
                //            // 监听回车，触发按钮
                //            Scene scene = alert.getDialogPane().getScene();
                //            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                //                if (event.getCode() == KeyCode.ENTER) {
                //                    // 获取当前选中的按钮
                //                    ButtonType selectedButton = alert.getResult();
                //                    if (selectedButton != null) {
                //                        // 模拟点击当前选中的按钮
                //                        alert.setResult(selectedButton);
                //                        alert.hide();
                //                    }
                //                }
                //            });
                Optional<ButtonType> optional = alert.showAndWait();
                result.set(optional.map(b -> b.equals(button1)).orElse(false));
            }
        });
        return result.get();
    }

    /**
     * 三选一确认窗口（返回按钮索引：0、1、2；未选择时返回 -1）
     *
     * @param content     文本信息
     * @param button1Text 按钮1文本（默认高亮）
     * @param button2Text 按钮2文本
     * @param button3Text 按钮3文本（取消项）
     * @param owner       父窗口
     * @return 按钮索引
     */
    public static int choose(String content, String button1Text, String button2Text, String button3Text, Window owner) {
        String finalContent = content == null ? "" : content;
        AtomicReference<Integer> result = new AtomicReference<>(-1);
        FXUtil.runWait(() -> {
            if (enableNewStyle) {
                FXButton button1 = new FXButton(button1Text);
                button1.addClass("accent");
                FXButton button2 = new FXButton(button2Text);
                FXButton button3 = new FXButton(button3Text);
                AlertStage stage = new AlertStage(Alert.AlertType.CONFIRMATION, finalContent,
                        List.of(button1, button2, button3));
                stage.title(I18nHelper.tips());
                stage.initOwner(StageManager.resolveDialogOwner(owner));
                Button clicked = stage.getResult();
                if (button1.equals(clicked)) {
                    result.set(0);
                } else if (button2.equals(clicked)) {
                    result.set(1);
                } else if (button3.equals(clicked)) {
                    result.set(2);
                }
            } else {
                ButtonType type1 = new ButtonType(button1Text);
                ButtonType type2 = new ButtonType(button2Text);
                ButtonType type3 = new ButtonType(button3Text);
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, finalContent, type1, type2, type3);
                alert.setTitle(I18nHelper.tips());
                alert.initOwner(StageManager.resolveDialogOwner(owner));
                alert.setHeaderText(null);
                Optional<ButtonType> optional = alert.showAndWait();
                if (optional.isPresent()) {
                    ButtonType selected = optional.get();
                    if (type1.equals(selected)) {
                        result.set(0);
                    } else if (type2.equals(selected)) {
                        result.set(1);
                    } else if (type3.equals(selected)) {
                        result.set(2);
                    }
                }
            }
        });
        return result.get();
    }

    /**
     * 警告窗口
     *
     * @param content 文本信息
     */
    @Deprecated
    public static void warn(String content) {
        alert(Alert.AlertType.WARNING, I18nHelper.tips(), null, content);
    }

    /**
     * 警告窗口
     *
     * @param content 文本信息
     * @param owner   父窗口
     */
    public static void warn(String content, Window owner) {
        alert(Alert.AlertType.WARNING, I18nHelper.tips(), null, content, owner);
    }

    /**
     * 警告窗口
     *
     * @param content 文本信息
     * @param adapter 父窗口
     */
    public static void warn(String content, StageAdapter adapter) {
        alert(Alert.AlertType.WARNING, I18nHelper.tips(), null, content, adapter.stage());
    }

    /**
     * 异常窗口
     *
     * @param ex 异常信息
     */
    @Deprecated
    public static void exception(Throwable ex) {
        JulLog.error("Exception caught", ex);
        JulLog.error("exception", ex);
        exception(ex, (String) null);
    }

    /**
     * 异常窗口
     *
     * @param ex    异常信息
     * @param title 标题
     */
    @Deprecated
    public static void exception(Throwable ex, String title) {
        String err;
        if (Exception_Parser != null) {
            err = Exception_Parser.apply(ex);
        } else {
            err = ex.getMessage();
        }
        title = title == null ? I18nHelper.exception() : title;
        alert(Alert.AlertType.WARNING, title, null, err);
    }

    /**
     * 异常窗口
     *
     * @param ex    异常信息
     * @param owner 父窗口
     */
    public static void exception(Throwable ex, Window owner) {
        ex.printStackTrace();
        exception(ex, null, owner);
    }

    /**
     * 异常窗口
     *
     * @param ex    异常信息
     * @param title 标题
     * @param owner 父窗口
     */
    public static void exception(Throwable ex, String title, Window owner) {
        String err;
        if (Exception_Parser != null) {
            err = Exception_Parser.apply(ex);
        } else {
            err = ex.getMessage();
        }
        title = title == null ? I18nHelper.exception() : title;
        alert(Alert.AlertType.WARNING, title, null, err, owner);
    }

    /**
     * 信息窗口
     *
     * @param content 文本信息
     */
    @Deprecated
    public static void info(String content) {
        alert(Alert.AlertType.INFORMATION, I18nHelper.tips(), null, content);
    }

    /**
     * 信息窗口
     *
     * @param content 文本信息
     * @param owner   父窗口
     */
    public static void info(String content, Window owner) {
        alert(Alert.AlertType.INFORMATION, I18nHelper.tips(), null, content, owner);
    }

    /**
     * 错误窗口
     *
     * @param content 文本信息
     */
    @Deprecated
    public static void error(String content) {
        alert(Alert.AlertType.ERROR, I18nHelper.tips(), null, content);
    }

    /**
     * 错误窗口
     *
     * @param content 文本信息
     * @param owner   父窗口
     */
    public static void error(String content, Window owner) {
        alert(Alert.AlertType.ERROR, I18nHelper.tips(), null, content, owner);
    }

    /**
     * 默认窗口
     *
     * @param content 文本信息
     */
    @Deprecated
    public static void none(String content) {
        alert(Alert.AlertType.NONE, I18nHelper.tips(), null, content);
    }

    /**
     * 默认窗口
     *
     * @param content 文本信息
     * @param owner   父窗口
     */
    public static void none(String content, Window owner) {
        alert(Alert.AlertType.NONE, I18nHelper.tips(), null, content, owner);
    }

    /**
     * 窗口控件
     *
     * @param type    类型
     * @param title   标题
     * @param header  提示头
     * @param content 文本信息
     */
    @Deprecated
    public static void alert(Alert.AlertType type, String title, String header, String content) {
        alert(type, title, header, content, StageManager.getFrontWindow());
    }

    /**
     * 窗口控件
     *
     * @param type    类型
     * @param title   标题
     * @param header  提示头
     * @param content 文本信息
     * @param owner   父窗口
     */
    public static void alert(Alert.AlertType type, String title, String header, String content, Window owner) {
        // 使用fx消息框
        if (FXUtil.isInitialized()) {
            FXUtil.runWait(() -> {
                if (enableNewStyle) {
                    //                if (FXUtil.isEnablePreview()) {
                    AlertStage stage = new AlertStage(type, content);
                    stage.title(title);
                    stage.initOwner(StageManager.resolveDialogOwner(owner));
                    stage.showAndWait();
                } else {
                    Alert alert = new Alert(type);
                    alert.setTitle(title);
                    alert.setHeaderText(header);
                    alert.setContentText(content);
                    alert.initOwner(StageManager.resolveDialogOwner(owner));
                    alert.showAndWait();
                }
            });
        } else {// 使用swing消息框
            int msgType = switch (type) {
                case NONE -> JOptionPane.PLAIN_MESSAGE;
                case INFORMATION -> JOptionPane.INFORMATION_MESSAGE;
                case WARNING -> JOptionPane.WARNING_MESSAGE;
                case CONFIRMATION -> JOptionPane.QUESTION_MESSAGE;
                case ERROR -> JOptionPane.ERROR_MESSAGE;
            };
            JOptionPane.showMessageDialog(null, content, title, msgType);
        }
    }

    ///**
    // * 窗口控件
    // *
    // * @param type        类型
    // * @param title       标题
    // * @param header      提示头
    // * @param content     文本信息
    // * @param buttonTypes 按钮
    // * @return 点击的按钮
    // */
    //public static ButtonType alert(Alert.AlertType type, String title, String header, String content, ButtonType... buttonTypes) {
    //    Alert alert = new Alert(type, content, buttonTypes);
    //    alert.setTitle(title);
    //    alert.setHeaderText(header);
    //    alert.setContentText(content);
    //    Optional<ButtonType> optional = alert.showAndWait();
    //    return optional.orElse(null);
    //}

    ///**
    // * 提示窗口
    // *
    // * @param content 文本信息
    // */
    //public static void dialog(String content) {
    //    dialog(I18nHelper.tips(), content);
    //}
    //
    ///**
    // * 提示窗口
    // *
    // * @param title   标题
    // * @param content 文本信息
    // */
    //public static void dialog(String title, String content) {
    //    String finalTitle = title == null ? "" : title;
    //    String finalContent = content == null ? "" : content;
    //    FXUtil.runWait(() -> {
    //        Dialog<String> dialog = new Dialog<>();
    //        dialog.setTitle(finalTitle);
    //        dialog.setContentText(finalContent);
    //        dialog.show();
    //    });
    //}

    /**
     * 输入窗口
     *
     * @param title 标题
     * @return 结果
     */
    @Deprecated
    public static String prompt(String title) {
        return prompt(title, null);
    }

    /**
     * 输入窗口
     *
     * @param title 标题
     * @param owner 父窗口
     * @return 结果
     */
    public static String prompt(String title, Window owner) {
        return prompt(title, null, owner);
    }

    /**
     * 输入窗口
     *
     * @param title    标题
     * @param initText 初始值
     * @param owner    父窗口
     * @return 结果
     */
    public static String prompt(String title, String initText, Window owner) {
        title = title == null ? I18nHelper.tips() : title;
        initText = initText == null ? "" : initText;
        String finalTitle = title;
        String finalInitText = initText;
        AtomicReference<String> ref = new AtomicReference<>();
        FXUtil.runWait(() -> {
            if (enableNewStyle) {
                //            if (FXUtil.isEnablePreview()) {
                InputStage stage = new InputStage(finalInitText);
                stage.initOwner(StageManager.resolveDialogOwner(owner));
                stage.title(finalTitle);
                ref.set(stage.getResult());
            } else {
                TextInputDialog dialog = new TextInputDialog(finalInitText);
                dialog.setTitle(finalTitle);
                dialog.setGraphic(null);
                dialog.initOwner(StageManager.resolveDialogOwner(owner));
                dialog.setHeaderText(null);
                Optional<String> result = dialog.showAndWait();
                result.ifPresent(ref::set);
            }
        });
        return ref.get();
    }

    /**
     * 提示消息
     *
     * @param tipMsg 提示消息
     * @param node   节点
     * @return FXTooltip
     */
    public static TooltipExt tipMsg(String tipMsg, Node node) {
        return tipMsg(tipMsg, node, 1500);
    }

    /**
     * 提示消息
     *
     * @param tipMsg   提示消息
     * @param node     节点
     * @param liveTime 存活时间
     * @return FXTooltip
     */
    public static TooltipExt tipMsg(String tipMsg, Node node, Integer liveTime) {
        TooltipExt tooltip = new TooltipExt();
        try {
            // 隐藏旧工具条
            TooltipExt old = (TooltipExt) PropertiesUtil.remove(node, "tipTool");
            if (old != null) {
                old.hide();
            }
            // 设置标志位
            PropertiesUtil.set(node, "tipTool", tooltip);
            // 获取字体
            Font font = FontUtil.getFont(node);
            // 初始化提示条
            TooltipUtil.initStyle(tooltip);
            // 安装提示条
            Tooltip.install(node, tooltip);
            // 设置消息内容
            tooltip.setText(tipMsg);
            // 设置字体
            tooltip.setFont(font);
            // 自动隐藏
            if (liveTime != null) {
                tooltip.setOnShown(e -> ExecutorUtil.start(tooltip::hide, liveTime));
            }
            // 提示条隐藏事件
            tooltip.setOnHidden(windowEvent -> {
                tooltip.hide();
                PropertiesUtil.remove(node, "tipTool");
                Tooltip.uninstall(node, tooltip);
            });
            FXUtil.runLater(() -> {
                // 使组件获取焦点
                node.requestFocus();
                // 显示提示条
                tooltip.show(node);
            });
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return tooltip;
    }

    /**
     * ok提示
     *
     * @param msg 消息
     */
    @Deprecated
    public static void okToast(String msg) {
        okToast(msg, StageManager.getFrontWindow());
        //        okToast(msg, null);
    }

    /**
     * ok提示
     *
     * @param msg   消息
     * @param owner 父窗口
     */
    public static void okToast(String msg, Window owner) {
        showToast(msg, new SVGGlyph("/fx-svg/check-circle.svg", Color.GREEN), owner);
    }

    /**
     * ok提示
     *
     * @param msg     消息
     * @param adapter 父窗口
     */
    public static void okToast(String msg, StageAdapter adapter) {
        okToast(msg, adapter.stage());
    }

    /**
     * 警告提示
     *
     * @param msg 消息
     */
    @Deprecated
    public static void warnToast(String msg) {
        warnToast(msg, null);
    }

    /**
     * 警告提示
     *
     * @param msg   消息
     * @param owner 父窗口
     */
    public static void warnToast(String msg, Window owner) {
        showToast(msg, new SVGGlyph("/fx-svg/warning-circle.svg", Color.ORANGE), owner);
    }

    /**
     * 询问提示
     *
     * @param msg 消息
     */
    @Deprecated
    public static void questionToast(String msg) {
        questionToast(msg, null);
    }

    /**
     * 询问提示
     *
     * @param msg   消息
     * @param owner 父窗口
     */
    public static void questionToast(String msg, Window owner) {
        showToast(msg, new SVGGlyph("/fx-svg/question-circle.svg", Color.ORANGE), owner);
    }

    /**
     * 显示提示
     *
     * @param msg   消息
     * @param icon  图标
     * @param owner 父窗口
     */
    private static void showToast(String msg, SVGGlyph icon, Window owner) {
        Toast toast = new Toast(msg);
        CornerRadii radii = new CornerRadii(3);
        Color color1 = ThemeManager.currentForegroundColor();
        Color color2 = ThemeManager.currentBackgroundColor();
        Color color3 = ThemeManager.currentAccentColor();
        // 边框
        Border border = new Border(new BorderStroke(color1, BorderStrokeStyle.SOLID, radii, ControlUtil.BW_HALF));
        // 背景
        Background background = new Background(new BackgroundFill(color2, radii, Insets.EMPTY));
        // 设置参数
        toast.setIcon(icon);
        toast.setBorder(border);
        toast.setTextFill(color3);
        toast.setBackground(background);
        // 显示组件
        FXUtil.runLater(() -> toast.show(owner));
    }
}

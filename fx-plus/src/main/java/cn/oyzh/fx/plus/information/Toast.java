package cn.oyzh.fx.plus.information;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.object.ObjectWatcherManager;
import cn.oyzh.common.thread.TaskManager;
import cn.oyzh.fx.plus.controls.svg.SVGGlyph;
import cn.oyzh.fx.plus.font.FontUtil;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

import java.awt.*;

/**
 * 消息提示
 *
 * @author oyzh
 * @since 2023-10-25
 */
public class Toast {

    /**
     * 消息
     */
    protected String msg;

    /**
     * 持续时间
     */
    protected int duration = 1500;

    /**
     * 字体
     */
    protected Font font = Font.getDefault();

    /**
     * 图标
     */
    protected SVGGlyph icon;

    /**
     * 边框
     */
    protected Border border;

    /**
     * 文本颜色
     */
    protected Paint textFill;

    /**
     * 背景
     */
    protected Background background;

    /**
     * 当前窗口
     */
    protected Stage window;

    /**
     * 构造消息提示
     *
     * @param msg 消息
     */
    public Toast(String msg) {
        this.msg = msg;
    }

    /**
     * 重置为默认参数
     */
    protected void resetDefault() {
        if (this.duration <= 0) {
            this.duration = 1500;
        }
    }

    /**
     * 显示组件
     *
     * @param owner 父窗口
     */
    public void show(Window owner) {
        // 重置默认参数
        this.resetDefault();
        // 创建组件
        HBox box = new HBox();
        // box.setCursor(Cursor.NONE);
        box.setFocusTraversable(false);
        // 设置间距等
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(3));
        // 边框
        if (this.border != null) {
            box.setBorder(this.border);
        }
        // 背景
        if (this.background != null) {
            box.setBackground(this.background);
        }
        // 字符度量
        FontMetrics fontMetrics = FontUtil.fontMetrics(this.font);
        // 节点的宽度
        double boxWidth = fontMetrics.stringWidth(this.msg);
        // 设置图标
        if (this.icon != null) {
            double iconSize = fontMetrics.getHeight() * 0.95;
            this.icon.setSize(iconSize);
            boxWidth += iconSize;
            box.getChildren().add(this.icon);
        }
        // 设置文字
        Text text = new Text();
        text.setText(this.msg);
        text.setFont(this.font);
        // 设置文字颜色
        if (this.textFill != null) {
            text.setFill(this.textFill);
        }
        // 设置边距
        HBox.setMargin(text, new Insets(0, 0, 0, 3));
        box.getChildren().add(text);
        // 设置宽度
        box.setMaxWidth(boxWidth + 20);
        box.setMinWidth(boxWidth + 20);
        box.setPrefWidth(boxWidth + 20);
        // 初始化面板
        // if (owner == null) {// Stage
        this.window = new Stage(StageStyle.TRANSPARENT);
        // this.window = stage;
        Scene scene = new Scene(box);
        // scene.setCursor(Cursor.NONE);
        scene.setFill(Color.TRANSPARENT);
        this.window.setScene(scene);
        this.window.initOwner(owner);
        this.window.setAlwaysOnTop(true);
        this.window.initModality(Modality.NONE);
        // } else {// Popup
        //     Popup popup = new FXPopup();
        //     this.window = popup;
        //     popup.setAutoFix(true);
        //     popup.setAutoHide(true);
        //     popup.getScene().setFill(Color.TRANSPARENT);
        //     popup.getScene().setCursor(Cursor.NONE);
        //     popup.getContent().setAll(box);
        // }
        // 设置透明度
        this.window.setOpacity(0.9);
        // 设置自动隐藏，位置定位
        if (this.duration > 0) {
            this.window.setOnShown(e -> {
                // 计算位置
                FXUtil.computePos(owner, this.window);
                // 执行延迟关闭
                TaskManager.startDelay(this::close, this.duration);
            });
            // // 强制抢走焦点
            // this.window.focusedProperty().addListener((v, o, n) -> {
            //     if (owner != null) {
            //         FXUtil.runLater(owner::requestFocus);
            //     }
            // });
            // // 强制抢走焦点
            // this.window.addEventFilter(WindowEvent.WINDOW_HIDING, (WindowEvent e) -> {
            //     if (owner != null) {
            //         FXUtil.runLater(owner::requestFocus);
            //     }
            // });
        }
        // 显示窗口
        // if (this.window instanceof FXPopup popup) {
        //     popup.changeTheme(ThemeManager.currentTheme());
        //     popup.show(owner);
        // } else if (this.window instanceof Stage stage) {
        this.window.show();
        // }
        if (owner != null) {
            owner.requestFocus();
        }
        ObjectWatcherManager.watch(this);
    }

    /**
     * 关闭组件
     */
    public void close() {
        try {
            this.msg = null;
            this.icon = null;
            this.font = null;
            this.border = null;
            this.textFill = null;
            this.background = null;
            if (this.window != null) {
                // Window owner = this.window.getOwner();
                FXUtil.runWait(this.window::hide);
                // if (owner != null && owner.getScene() != null) {
                //     owner.getScene().setCursor(Cursor.DEFAULT);
                // }
                this.window = null;
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        NodeDestroyUtil.destroyObject(this);
    }

    /**
     * 是否显示中
     *
     * @return 结果
     */
    public boolean isShowing() {
        return this.window != null && this.window.isShowing();
    }

    /**
     * 设置隐藏事件
     *
     * @param onHidden 隐藏事件
     */
    public void setOnHidden(EventHandler<WindowEvent> onHidden) {
        if (this.window != null && onHidden != null) {
            this.window.setOnHidden(onHidden);
        }
    }

    /**
     * 获取消息。
     *
     * @return 消息
     */
    public String getMsg() {
        return msg;
    }

    /**
     * 设置消息。
     *
     * @param msg 消息
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }

    /**
     * 获取时长。
     *
     * @return 时长
     */
    public int getDuration() {
        return duration;
    }

    /**
     * 设置时长。
     *
     * @param duration 时长
     */
    public void setDuration(int duration) {
        this.duration = duration;
    }

    /**
     * 获取字体。
     *
     * @return 字体
     */
    public Font getFont() {
        return font;
    }

    /**
     * 设置字体。
     *
     * @param font 字体
     */
    public void setFont(Font font) {
        this.font = font;
    }

    /**
     * 获取图标。
     *
     * @return 图标
     */
    public SVGGlyph getIcon() {
        return icon;
    }

    /**
     * 设置图标。
     *
     * @param icon 图标
     */
    public void setIcon(SVGGlyph icon) {
        this.icon = icon;
    }

    /**
     * 获取边框。
     *
     * @return 边框
     */
    public Border getBorder() {
        return border;
    }

    /**
     * 设置边框。
     *
     * @param border 边框
     */
    public void setBorder(Border border) {
        this.border = border;
    }

    /**
     * 获取文本填充。
     *
     * @return 文本填充
     */
    public Paint getTextFill() {
        return textFill;
    }

    /**
     * 设置文本填充。
     *
     * @param textFill 文本填充
     */
    public void setTextFill(Paint textFill) {
        this.textFill = textFill;
    }

    /**
     * 获取背景。
     *
     * @return 背景
     */
    public Background getBackground() {
        return background;
    }

    /**
     * 设置背景。
     *
     * @param background 背景
     */
    public void setBackground(Background background) {
        this.background = background;
    }

    /**
     * 获取窗口。
     *
     * @return 窗口
     */
    public Window getWindow() {
        return window;
    }
}

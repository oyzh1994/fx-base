package cn.oyzh.fx.plus.mouse;

import cn.oyzh.common.system.OSUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.geometry.Point2D;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;

/**
 * 鼠标工具类
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class MouseUtil {
    /**
     * 私有构造，禁止实例化
     */
    private MouseUtil() {
    }

    /**
     * 获取鼠标的x坐标
     *
     * @return 鼠标x坐标
     */
    public static double getMouseX() {
        return FXUtil.getRobot().getMouseX();
    }

    /**
     * 获取鼠标的y坐标
     *
     * @return 鼠标y坐标
     */
    public static double getMouseY() {
        return FXUtil.getRobot().getMouseY();
    }

    /**
     * 获取鼠标坐标
     *
     * @return 鼠标坐标数组，下标0为x坐标，下标1为y坐标
     */
    public static double[] getMousePosition() {
        double[] position = new double[2];
        FXUtil.runWait(() -> {
            position[0] = FXUtil.getRobot().getMouseX();
            position[1] = FXUtil.getRobot().getMouseY();
        });
        return position;
    }

    /**
     * 获取鼠标坐标点
     *
     * @return 鼠标坐标点
     */
    public static Point2D getMousePoint() {
        return new Point2D(getMouseX(), getMouseY());
    }

    /**
     * 是否单击
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isSingleClick(MouseEvent event) {
        return event != null && event.getClickCount() == 1;
    }

    /**
     * 是否双击
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isDubboClick(MouseEvent event) {
        return event != null && event.getClickCount() > 1;
    }

    /**
     * 是否鼠标主按钮
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isPrimaryButton(MouseEvent event) {
        return event != null && event.getButton() == MouseButton.PRIMARY;
    }

    /**
     * 是否鼠标中间按钮
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isMiddleButton(MouseEvent event) {
        return event != null && event.getButton() == MouseButton.MIDDLE;
    }

    /**
     * 是否鼠标次按钮
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isSecondButton(MouseEvent event) {
        return event != null && event.getButton() == MouseButton.SECONDARY;
    }

    /**
     * 是否鼠标回退按钮
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isBackButton(MouseEvent event) {
        return event != null && event.getButton() == MouseButton.BACK;
    }

    /**
     * 是否鼠标前进按钮
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isForwardButton(MouseEvent event) {
        return event != null && event.getButton() == MouseButton.FORWARD;
    }

    /**
     * 判断当前平台的“主要修饰键”是否按下（Ctrl for Windows/Linux，Command for macOS）
     *
     * @param event 事件
     * @return 结果
     */
    public static boolean isMainModifierDown(MouseEvent event) {
        if (OSUtil.isMacOS()) {
            // macOS 用 Command 键（对应 Meta 修饰符）
            return event.isMetaDown();
        } else {
            // Windows/Linux 用 Ctrl 键
            return event.isControlDown();
        }
    }

    /**
     * 转换为鼠标事件
     *
     * @param se 滚轮事件
     * @return 结果
     */
    public static MouseEvent toMouseEvent(ScrollEvent se) {
        return new MouseEvent(
                MouseEvent.MOUSE_MOVED,   // 事件类型（JavaFX 没有 MOUSE_WHEEL，选一个合适的）
                se.getX(), se.getY(),                 // 场景内坐标
                se.getScreenX(), se.getScreenY(),     // 屏幕坐标
                MouseButton.NONE,                     // 滚轮没有按下任何键
                0,                                    // clickCount
                se.isShiftDown(),
                se.isControlDown(),
                se.isAltDown(),
                se.isMetaDown(),
                false, false, false,                  // primary/middle/secondary 都没有按下
                true,                                 // synthesized = true（合成事件）
                false,                                // popupTrigger
                false,                                // stillSincePress
                se.getPickResult()                    // 复用 pick result，便于拿到目标节点
        );
    }

}

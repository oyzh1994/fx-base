package com.jediterm.terminal.ui.input;

import com.jediterm.core.input.MouseWheelEvent;
import com.jediterm.terminal.emulator.mouse.MouseButtonCodes;
import com.jediterm.terminal.emulator.mouse.MouseButtonModifierFlags;
import com.jediterm.terminal.ui.FXTerminalPanel;
import javafx.scene.input.ScrollEvent;
import org.jetbrains.annotations.NotNull;

public final class FXMouseWheelEvent extends MouseWheelEvent {
    private final ScrollEvent myFxMouseWheelEvent;

    /**
     * 构造FXMouseWheelEvent实例
     *
     * @param e 参数
     */
    public FXMouseWheelEvent(@NotNull ScrollEvent e) {
        super(createButtonCode(e), getModifierKeys(e), (int) FXTerminalPanel.getUnitsToScroll(e));
        myFxMouseWheelEvent = e;
    }

    @Override
    public String toString() {
        return myFxMouseWheelEvent.toString();
    }

    /**
     * 创建Button代码
     *
     * @param fxMouseEvent fx鼠标事件
     * @return 处理结果
     */
    private static int createButtonCode(@NotNull ScrollEvent fxMouseEvent) {
        // if (fxMouseEvent.getDeltaY() > 0) {
        //     return MouseButtonCodes.SCROLLUP;
        // } else {
        //     return MouseButtonCodes.SCROLLDOWN;
        // }
        if (fxMouseEvent.getDeltaY() < 0) {
            return MouseButtonCodes.SCROLLUP;
        } else if (fxMouseEvent.getDeltaY() > 0) {
            return MouseButtonCodes.SCROLLDOWN;
        } else {
            return MouseButtonCodes.NONE;
        }
    }

    /**
     * 获取ModifierKeys
     *
     * @param fxMouseEvent fx鼠标事件
     * @return 获取到的ModifierKeys
     */
    private static int getModifierKeys(@NotNull ScrollEvent fxMouseEvent) {
        int modifier = 0;
        if (fxMouseEvent.isControlDown()) {
            modifier |= MouseButtonModifierFlags.MOUSE_BUTTON_CTRL_FLAG;
        }
        if (fxMouseEvent.isShiftDown()) {
            modifier |= MouseButtonModifierFlags.MOUSE_BUTTON_SHIFT_FLAG;
        }
        if (fxMouseEvent.isMetaDown()) {
            modifier |= MouseButtonModifierFlags.MOUSE_BUTTON_META_FLAG;
        }
        return modifier;
    }
}

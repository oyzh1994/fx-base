package com.jediterm.terminal.ui.input;

import com.jediterm.core.input.MouseEvent;
import com.jediterm.terminal.emulator.mouse.MouseButtonCodes;
import com.jediterm.terminal.emulator.mouse.MouseButtonModifierFlags;
import javafx.scene.input.MouseButton;
import org.jetbrains.annotations.NotNull;

public final class FXMouseEvent extends MouseEvent {
    private final javafx.scene.input.MouseEvent myFxMouseEvent;

    /**
     * 构造FXMouseEvent实例
     *
     * @param e 参数
     */
    public FXMouseEvent(@NotNull javafx.scene.input.MouseEvent e) {
        super(createButtonType(e), createButtonCode(e), getModifierKeys(e));
        myFxMouseEvent = e;
    }

    @Override
    public String toString() {
        return myFxMouseEvent.toString();
    }

    /**
     * 创建Button类型
     *
     * @param fxMouseEvent fx鼠标事件
     * @return 处理结果
     */
    static Type createButtonType(@NotNull javafx.scene.input.MouseEvent fxMouseEvent) {
        if (fxMouseEvent.getEventType() == javafx.scene.input.MouseEvent.MOUSE_MOVED) {
            return Type.MOVED;
        }
        if (fxMouseEvent.getEventType() == javafx.scene.input.MouseEvent.MOUSE_DRAGGED) {
            return Type.DRAGGED;
        }
        if (fxMouseEvent.getEventType() == javafx.scene.input.MouseEvent.MOUSE_PRESSED) {
            return Type.PRESSED;
        }
        if (fxMouseEvent.getEventType() == javafx.scene.input.MouseEvent.MOUSE_RELEASED) {
            return Type.RELEASED;
        }
        return Type.WHEEL;
    }

    /**
     * 创建Button代码
     *
     * @param fxMouseEvent fx鼠标事件
     * @return 处理结果
     */
    static int createButtonCode(@NotNull javafx.scene.input.MouseEvent fxMouseEvent) {
        // for mouse dragged, button is stored in modifiers
        if (fxMouseEvent.getButton() == MouseButton.PRIMARY) {
            return MouseButtonCodes.LEFT;
        } else if (fxMouseEvent.getButton() == MouseButton.MIDDLE) {
            return MouseButtonCodes.MIDDLE;
        } else if (fxMouseEvent.getButton() == MouseButton.SECONDARY) {
            return MouseButtonCodes.NONE; //we don't handle right mouse button as it used for the context menu invocation
        }
        return MouseButtonCodes.NONE;
    }

    /**
     * 获取ModifierKeys
     *
     * @param fxMouseEvent fx鼠标事件
     * @return 获取到的ModifierKeys
     */
    static int getModifierKeys(@NotNull javafx.scene.input.MouseEvent fxMouseEvent) {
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

package cn.oyzh.fx.plus.test;

import cn.oyzh.common.log.JulLog;
import javafx.scene.input.KeyCode;

import java.awt.*;

/**
 * 键盘按键模拟测试，通过 Robot 模拟快捷键操作
 *
 * @author oyzh
 * @since 2026-04-17
 */
public class KeyboardTest {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        try {
            // 456
            Robot robot = new Robot();
            robot.delay(3000);
            robot.keyPress(KeyCode.SHIFT.getCode());
            robot.keyPress(KeyCode.LEFT.getCode());
            robot.keyRelease(KeyCode.LEFT.getCode());
            robot.keyPress(KeyCode.LEFT.getCode());
            robot.keyRelease(KeyCode.LEFT.getCode());
            robot.keyPress(KeyCode.LEFT.getCode());
            robot.keyRelease(KeyCode.LEFT.getCode());
            robot.keyRelease(KeyCode.SHIFT.getCode());
            robot.keyPress(KeyCode.META.getCode());
            robot.keyPress(KeyCode.V.getCode());
            robot.keyRelease(KeyCode.V.getCode());
            robot.keyRelease(KeyCode.META.getCode());

        }catch (Exception ex){
            JulLog.error("Exception caught", ex);
        }
    }
}

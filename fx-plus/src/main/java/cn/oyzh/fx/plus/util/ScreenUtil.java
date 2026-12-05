package cn.oyzh.fx.plus.util;

import javafx.stage.Screen;

/**
 * 屏幕工具类
 *
 * @author oyzh
 * @since 2025-08-20
 */
public class ScreenUtil {
    /**
     * 私有构造，禁止实例化
     */
    private ScreenUtil() {
    }

    /**
     * 获取所有屏幕的宽
     *
     * @return 所有屏幕的宽
     */
    public static double getAllWidth() {
        double width = 0;
        for (Screen screen : Screen.getScreens()) {
            width += screen.getVisualBounds().getWidth();
        }
        return width;
    }

    /**
     * 获取主屏幕的高
     *
     * @return 主屏幕的高
     */
    public static double getPrimaryHeight() {
         Screen screen = Screen.getPrimary();
        return screen.getVisualBounds().getHeight();
    }
}

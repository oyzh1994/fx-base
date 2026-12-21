package cn.oyzh.fx.plus.controls.svg;

import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * SVG 多彩图标配色测试
 *
 * @author oyzh
 * @since 2026-12-22
 */
public class SVGColorPaletteTest {

    /**
     * 2 条路径的图标（如 save）应有明显色相间隔，避免小尺寸下看起来仍是单色
     */
    @Test
    public void twoPathPaletteShouldBeDistinguishable() {
        Color first = SVGColorPalette.color(0, 2);
        Color second = SVGColorPalette.color(1, 2);
        assertTrue("2 条路径的色相间隔应不小于 100°", hueDiff(first.getHue(), second.getHue()) >= 100.0);
    }

    /**
     * 单路径图标（如 parallel/run）使用的渐变应有可辨识的色相跨度
     */
    @Test
    public void singlePathGradientShouldBeDistinguishable() {
        LinearGradient gradient = SVGColorPalette.gradient(4);
        assertTrue("渐变至少应有 2 个色标", gradient.getStops().size() >= 2);
        Color start = (Color) gradient.getStops().get(0).getColor();
        Color end = (Color) gradient.getStops().get(gradient.getStops().size() - 1).getColor();
        assertTrue("单路径渐变色相跨度应不小于 60°", hueDiff(start.getHue(), end.getHue()) >= 60.0);
    }

    /**
     * 计算两个色相之间的最短夹角
     *
     * @param a 色相 A
     * @param b 色相 B
     * @return 夹角，范围 0~180
     */
    private static double hueDiff(double a, double b) {
        double diff = Math.abs(a - b) % 360.0;
        return Math.min(diff, 360.0 - diff);
    }
}

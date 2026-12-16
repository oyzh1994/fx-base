package cn.oyzh.fx.plus.controls.svg;

import cn.oyzh.fx.plus.theme.ThemeManager;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import java.util.ArrayList;
import java.util.List;

/**
 * svg主题配色
 * 以当前主题的强调色为起点，沿色相环均匀展开生成配色，使同一图标内各路径颜色互不相同且整体与主题协调
 *
 * @author oyzh
 * @since 2026-12-16
 */
public final class SVGColorPalette {

    /**
     * 私有构造，禁止实例化
     */
    private SVGColorPalette() {
    }

    /**
     * 获取主题强调色
     *
     * @return 强调色
     */
    private static Color accent() {
        Color accent = ThemeManager.currentAccentColor();
        if (accent == null) {
            accent = Color.web("#0969da");
        }
        return accent;
    }

    /**
     * 获取指定序号的主题配色
     *
     * @param index 路径序号，从0开始
     * @param total 路径总数
     * @return 颜色
     */
    public static Color color(int index, int total) {
        Color accent = accent();
        // 首条路径直接使用主题强调色
        if (index <= 0) {
            return accent;
        }
        // 路径较少时收窄色相跨度，保证颜色相关且可区分；路径较多时铺满色相环形成渐变
        double step = 360.0 / Math.max(total, 6);
        double hue = (accent.getHue() + index * step) % 360.0;
        return tonal(hue, accent.getSaturation(), accent.getBrightness());
    }

    /**
     * 获取主题配色渐变
     * 用于单个path内包含多条子路径、无法拆分为独立路径分别着色的svg
     * 采用同色系双色渐变，避免跨色相彩虹渐变在暗色主题下刺眼
     *
     * @param count 渐变色数量
     * @return 渐变
     */
    public static LinearGradient gradient(int count) {
        if (count < 2) {
            count = 2;
        }
        Color accent = accent();
        Color start = tonal(accent.getHue(), accent.getSaturation(), accent.getBrightness());
        // 终点沿色相环偏移一定角度，形成同色系的柔和渐变
        Color end = tonal((accent.getHue() + 36.0) % 360.0, accent.getSaturation(), accent.getBrightness());
        List<Stop> stops = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double offset = i / (double) (count - 1);
            double hue = start.getHue() + (end.getHue() - start.getHue() + 360.0) % 360.0 * offset;
            stops.add(new Stop(offset, tonal(hue % 360.0, accent.getSaturation(), accent.getBrightness())));
        }
        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops);
    }

    /**
     * 按主题明暗模式调整饱和度与亮度，保证图标在对应背景上有足够对比度且不刺眼
     *
     * @param hue        色相
     * @param saturation 原始饱和度
     * @param brightness 原始亮度
     * @return 颜色
     */
    private static Color tonal(double hue, double saturation, double brightness) {
        if (ThemeManager.isDarkMode()) {
            // 暗色主题：提高亮度、收敛饱和度，避免霓虹感
            saturation = clamp(saturation, 0.42, 0.68);
            brightness = clamp(brightness, 0.72, 0.9);
        } else {
            // 亮色主题：降低亮度、收敛饱和度，避免过亮发白
            saturation = clamp(saturation, 0.5, 0.78);
            brightness = clamp(brightness, 0.5, 0.72);
        }
        return Color.hsb(hue, saturation, brightness);
    }

    /**
     * 限定取值范围
     *
     * @param value 值
     * @param min   最小值
     * @param max   最大值
     * @return 结果
     */
    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}

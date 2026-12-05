package com.jediterm.terminal.ui;

import com.jediterm.terminal.TextStyle;
import com.jediterm.terminal.ui.settings.SettingsProvider;
import org.jetbrains.annotations.NotNull;

public class FXBlinkingTextTracker {
    private final BlinkTracker slowBlinkTracker = new BlinkTracker();
    private final BlinkTracker rapidBlinkTracker = new BlinkTracker();

    /**
     * 更新状态
     *
     * @param settingsProvider settingsProvider
     * @param panel 参数
     */
    public void updateState(@NotNull SettingsProvider settingsProvider, @NotNull FXTerminalPanel panel) {
        if (settingsProvider.enableTextBlinking()) {
            long currentTime = System.currentTimeMillis();
            boolean slowBlinkStateChanged = slowBlinkTracker.update(currentTime, settingsProvider.slowTextBlinkMs());
            boolean rapidBlinkStateChanged = rapidBlinkTracker.update(currentTime, settingsProvider.rapidTextBlinkMs());
            if (slowBlinkStateChanged || rapidBlinkStateChanged) {
                panel.repaint();
            }
        }
    }

    /**
     * 判断是否应当BlinkNow
     *
     * @param style 参数
     * @return 是否满足条件
     */
    public boolean shouldBlinkNow(@NotNull TextStyle style) {
        return (style.hasOption(TextStyle.Option.SLOW_BLINK) && slowBlinkTracker.inverse) ||
                (style.hasOption(TextStyle.Option.RAPID_BLINK) && rapidBlinkTracker.inverse);
    }

    private static class BlinkTracker {
        private final long lastBlinkMillis = System.currentTimeMillis();
        private boolean inverse = false;

        /**
         * 更新
         *
         * @param currentTime 当前时间
         * @param period 参数
         * @return 是否满足条件
         */
        private boolean update(long currentTime, int period) {
            if (period <= 0) return false;
            boolean prevInverse = inverse;
            int blinks = (int) (currentTime - lastBlinkMillis) / period;
            inverse = blinks % 2 == 1;
            return prevInverse != inverse;
        }
    }
}

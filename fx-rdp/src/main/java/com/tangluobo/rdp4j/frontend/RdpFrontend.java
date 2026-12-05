package com.tangluobo.rdp4j.frontend;

import com.tangluobo.rdp4j.IContext;
import com.tangluobo.rdp4j.State;
import com.tangluobo.rdp4j.graphics.RdesktopCanvas;

/** Creates one toolkit-specific canvas/input pair for each connection attempt. */
public interface RdpFrontend {

    /**
     * 创建Canvas
     *
     * @param context 上下文
     * @param state 状态
     * @return 处理结果
     */
    RdesktopCanvas createCanvas(IContext context, State state);

    /**
     * 执行OnUi线程
     *
     * @param action 参数
     */
    default void executeOnUiThread(Runnable action) {
        action.run();
    }

    /**
     * Receives focus notifications from toolkit-native desktop controls.
     * Clipboard redirection uses this to re-announce local clipboard formats
     * whenever the user returns to the RDP view.
     *
     * @param listener 监听器
     */
    default void setFocusGainedListener(Runnable listener) {
    }

    /**
     * 执行disposeCanvas处理
     *
     * @param canvas 参数
     */
    default void disposeCanvas(RdesktopCanvas canvas) {
        if (canvas != null && canvas.getInput() != null) {
            canvas.getInput().dispose();
        }
    }
}

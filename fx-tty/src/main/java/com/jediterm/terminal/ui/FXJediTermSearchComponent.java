package com.jediterm.terminal.ui;

import cn.oyzh.fx.tty.TtyKeyListener;
import javafx.scene.layout.Pane;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.event.KeyListener;


public interface FXJediTermSearchComponent extends JediTermSearchComponent {

    @Override
    default JComponent getComponent() {
        return null;
    }

    /**
     * 获取ComponentFX
     *
     * @return 获取到的ComponentFX
     */
    @NotNull Pane getComponentFX();

    /**
     * 添加键监听器
     *
     * @param listener 监听器
     */
    default void addKeyListener(@NotNull KeyListener listener) {

    }

    /**
     * 添加键监听器
     *
     * @param listener 监听器
     */
    void addKeyListener(@NotNull TtyKeyListener listener);
}

package com.jediterm.terminal.ui;

import com.jediterm.terminal.TerminalDisplay;
import com.jediterm.terminal.TtyConnector;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import javax.swing.*;
import java.awt.*;

/**
 * @author traff
 */
public interface FXTerminalWidget extends TerminalWidget {

    @Override
    default JediTermWidget createTerminalSession(TtyConnector ttyConnector){
        return null;
    }

    /**
     * 创建终端会话FX
     *
     * @param ttyConnector ttyConnector
     * @return 处理结果
     */
    FXJediTermWidget createTerminalSessionFX(TtyConnector ttyConnector);

    @Override
   default JComponent getComponent(){
        return null;
    }

    /**
     * 获取ComponentFX
     *
     * @return 获取到的ComponentFX
     */
    Pane getComponentFX();

    /**
     * 获取PreferredFocusableComponentFX
     *
     * @return 获取到的PreferredFocusableComponentFX
     */
    default Pane getPreferredFocusableComponentFX() {
        return getComponentFX();
    }
}

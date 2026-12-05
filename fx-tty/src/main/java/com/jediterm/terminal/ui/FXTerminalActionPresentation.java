package com.jediterm.terminal.ui;

import javafx.scene.input.KeyCombination;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public class FXTerminalActionPresentation extends TerminalActionPresentation {

    private final List<KeyCombination> myKeyCombinations;

    /**
     * 构造FXTerminalActionPresentation实例
     *
     * @param name 名称
     */
    public FXTerminalActionPresentation(@NotNull String name) {
        this(name, List.of());
    }

    /**
     * 构造FXTerminalActionPresentation实例
     *
     * @param name 名称
     * @param keyCombination 键Combination
     */
    public FXTerminalActionPresentation(@NotNull String name, @NotNull KeyCombination keyCombination) {
        this(name, List.of(keyCombination));
    }

    /**
     * 构造FXTerminalActionPresentation实例
     *
     * @param name 名称
     * @param keyCombinations 键Combinations
     */
    public FXTerminalActionPresentation(@NotNull String name, @NotNull List<KeyCombination> keyCombinations) {
        super(name, Collections.emptyList());
        this.myKeyCombinations = keyCombinations;
    }

    /**
     * 获取键Combinations
     *
     * @return 获取到的键Combinations
     */
    public @NotNull List<KeyCombination> getKeyCombinations() {
        return this.myKeyCombinations;
    }
}

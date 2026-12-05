package com.jediterm.terminal.ui;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * @author traff
 */
public class FXTerminalAction extends TerminalAction {

    private final Predicate<KeyEvent> myRunnable;

    private KeyCode myMnemonicKeyCode = null;

    /**
     * 构造FXTerminalAction实例
     *
     * @param presentation 参数
     * @param runnable 参数
     */
    public FXTerminalAction(@NotNull FXTerminalActionPresentation presentation, @NotNull Predicate<KeyEvent> runnable) {
        super(presentation, keyEvent -> true);
        myRunnable = runnable;
    }

    /**
     * 获取FXMnemonic键代码
     *
     * @return 获取到的FXMnemonic键代码
     */
    public @Nullable KeyCode getFXMnemonicKeyCode() {
        return myMnemonicKeyCode;
    }

    @Override
    public @NotNull FXTerminalActionPresentation getPresentation() {
        return (FXTerminalActionPresentation) super.getPresentation();
    }

    /**
     * 判断是否matches
     *
     * @param e 参数
     * @return 是否满足条件
     */
    public boolean matches(KeyEvent e) {
        for (KeyCombination kc : this.getPresentation().getKeyCombinations()) {
            if (kc.match(e)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为Enabled
     *
     * @param e 参数
     * @return 是否满足条件
     */
    public boolean isEnabled(@Nullable KeyEvent e) {
        return super.isEnabled(null);
    }

    /**
     * 判断是否actionPerformed
     *
     * @param e 参数
     * @return 是否满足条件
     */
    public boolean actionPerformed(@Nullable KeyEvent e) {
        return myRunnable.test(e);
    }

    /**
     * 处理事件
     *
     * @param actionProvider actionProvider
     * @param e 参数
     * @return 是否满足条件
     */
    public static boolean processEvent(@NotNull TerminalActionProvider actionProvider, @NotNull KeyEvent e) {
        for (TerminalAction a : actionProvider.getActions()) {
            if (a instanceof FXTerminalAction action && action.matches(e)) {
                return action.isEnabled(e) && action.actionPerformed(e);
            }
        }

        if (actionProvider.getNextProvider() != null) {
            return processEvent(actionProvider.getNextProvider(), e);
        }

        return false;
    }

    /**
     * 获取Mnemonic键
     *
     * @param keyCode 键代码
     * @return 处理结果
     */
    public FXTerminalAction withMnemonicKey(KeyCode keyCode) {
        myMnemonicKeyCode = keyCode;
        return this;
    }

    /**
     * 转换为MenuItem
     *
     * @return 处理结果
     */
    private @NotNull MenuItem toMenuItem() {
        var itemText = this.getName();

        if (myMnemonicKeyCode != null) {
            var key = myMnemonicKeyCode.getName();
            itemText = itemText.replace(key, "_" + key);
        }

        FXTerminalActionPresentation myPresentation = this.getPresentation();
        MenuItem menuItem = new MenuItem(itemText);
        if (!myPresentation.getKeyCombinations().isEmpty()) {
            menuItem.setAccelerator(myPresentation.getKeyCombinations().getFirst());
        }

        menuItem.setOnAction(actionEvent -> actionPerformed((KeyEvent) null));
        menuItem.setDisable(!isEnabled((KeyEvent) null));

        return menuItem;
    }

    /**
     * 执行fillMenu处理
     *
     * @param menu 参数
     * @param actionProvider actionProvider
     */
    public static void fillMenu(@NotNull ContextMenu menu, @NotNull TerminalActionProvider actionProvider) {
        buildMenu(actionProvider, new TerminalActionMenuBuilder() {
            @Override
            public void addAction(@NotNull TerminalAction action) {
                if (action instanceof FXTerminalAction action1) {
                    menu.getItems().add(action1.toMenuItem());
                }
            }

            @Override
            public void addSeparator() {
                menu.getItems().add(new SeparatorMenuItem());
            }
        });
    }

    /**
     * 构建Menu
     *
     * @param provider 参数
     * @param builder 构建器
     */
    public static void buildMenu(@NotNull TerminalActionProvider provider, @NotNull TerminalActionMenuBuilder builder) {
        List<TerminalActionProvider> actionProviders = listActionProviders(provider);
        boolean emptyGroup = true;
        for (TerminalActionProvider actionProvider : actionProviders) {
            boolean addSeparator = !emptyGroup;
            emptyGroup = true;
            for (TerminalAction action : actionProvider.getActions()) {
                if (action.isHidden()) continue;
                if (addSeparator || action.isSeparated()) {
                    builder.addSeparator();
                    addSeparator = false;
                }
                builder.addAction(action);
                emptyGroup = false;
            }
        }
    }

    /**
     * 获取列表ActionProviders
     *
     * @param provider 参数
     * @return 结果集合
     */
    private static @NotNull List<TerminalActionProvider> listActionProviders(@NotNull TerminalActionProvider provider) {
        var providers = new ArrayList<TerminalActionProvider>();
        for (var p = provider; p != null; p = p.getNextProvider()) {
            providers.addFirst(p);
        }
        return providers;
    }
}

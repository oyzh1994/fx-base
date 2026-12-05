package com.jediterm.terminal.ui.hyperlinks;

import com.jediterm.terminal.model.hyperlinks.LinkInfo;
import com.jediterm.terminal.ui.TerminalAction;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseEvent;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class FXLinkInfoEx extends LinkInfo {

    private final PopupMenuGroupProvider myPopupMenuGroupProvider;
    private final HoverConsumer myHoverConsumer;

    /**
     * 构造FXLinkInfoEx实例
     *
     * @param navigateCallback navigate回调
     */
    public FXLinkInfoEx(@NotNull Runnable navigateCallback) {
        this(navigateCallback, null, null);
    }

    /**
     * 构造FXLinkInfoEx实例
     *
     * @param navigateCallback navigate回调
     * @param popupMenuGroupProvider popupMenu组Provider
     * @param hoverConsumer hoverConsumer
     */
    private FXLinkInfoEx(@NotNull Runnable navigateCallback,
                         @Nullable PopupMenuGroupProvider popupMenuGroupProvider,
                         @Nullable HoverConsumer hoverConsumer) {
        super(navigateCallback);
        myPopupMenuGroupProvider = popupMenuGroupProvider;
        myHoverConsumer = hoverConsumer;
    }

    /**
     * 获取PopupMenu组Provider
     *
     * @return 获取到的PopupMenu组Provider
     */
    public @Nullable PopupMenuGroupProvider getPopupMenuGroupProvider() {
        return myPopupMenuGroupProvider;
    }

    /**
     * 获取HoverConsumer
     *
     * @return 获取到的HoverConsumer
     */
    public @Nullable HoverConsumer getHoverConsumer() {
        return myHoverConsumer;
    }

    public interface PopupMenuGroupProvider {
        /**
         * 获取PopupMenu组
         *
         * @param event 事件
         * @return 获取到的PopupMenu组
         */
        @NotNull List<TerminalAction> getPopupMenuGroup(@NotNull MouseEvent event);
    }

    public interface HoverConsumer {
        /**
         * Gets called when the mouse cursor enters the link's bounds.
         *
         * @param hostComponent terminal/console component containing the link
         * @param linkBounds    link's bounds relative to {@code hostComponent}
         */
        void onMouseEntered(@NotNull Canvas hostComponent, @NotNull Rectangle2D linkBounds);

        /**
         * Gets called when the mouse cursor exits the link's bounds.
         */
        void onMouseExited();
    }

    public static final class Builder {
        private Runnable myNavigateCallback;
        private PopupMenuGroupProvider myPopupMenuGroupProvider;
        private HoverConsumer myHoverConsumer;

        /**
         * 设置Navigate回调
         *
         * @param navigateCallback navigate回调
         * @return 处理结果
         */
        public @NotNull Builder setNavigateCallback(@NotNull Runnable navigateCallback) {
            myNavigateCallback = navigateCallback;
            return this;
        }

        /**
         * 设置PopupMenu组Provider
         *
         * @param popupMenuGroupProvider popupMenu组Provider
         * @return 处理结果
         */
        public @NotNull Builder setPopupMenuGroupProvider(@Nullable PopupMenuGroupProvider popupMenuGroupProvider) {
            myPopupMenuGroupProvider = popupMenuGroupProvider;
            return this;
        }

        /**
         * 设置HoverConsumer
         *
         * @param hoverConsumer hoverConsumer
         * @return 处理结果
         */
        public @NotNull Builder setHoverConsumer(@Nullable HoverConsumer hoverConsumer) {
            myHoverConsumer = hoverConsumer;
            return this;
        }

        /**
         * 构建
         *
         * @return 处理结果
         */
        public @NotNull LinkInfo build() {
            return new FXLinkInfoEx(myNavigateCallback, myPopupMenuGroupProvider, myHoverConsumer);
        }
    }

    /**
     * 获取PopupMenu组Provider
     *
     * @param linkInfo link信息
     * @return 获取到的PopupMenu组Provider
     */
    public static @Nullable PopupMenuGroupProvider getPopupMenuGroupProvider(@Nullable LinkInfo linkInfo) {
        return linkInfo instanceof FXLinkInfoEx ? ((FXLinkInfoEx) linkInfo).getPopupMenuGroupProvider() : null;
    }

    /**
     * 获取HoverConsumer
     *
     * @param linkInfo link信息
     * @return 获取到的HoverConsumer
     */
    @Contract("null -> null")
    public static @Nullable HoverConsumer getHoverConsumer(@Nullable LinkInfo linkInfo) {
        return linkInfo instanceof FXLinkInfoEx ? ((FXLinkInfoEx) linkInfo).getHoverConsumer() : null;
    }
}

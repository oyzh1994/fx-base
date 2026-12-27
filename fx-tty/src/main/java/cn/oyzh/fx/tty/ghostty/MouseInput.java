package cn.oyzh.fx.tty.ghostty;

/**
 * MouseInput 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class MouseInput {
    /**
     * 构造MouseInput实例
     */
    private MouseInput() {}

    /**
     * 获取initial状态
     *
     * @return 处理结果
     */
    static State initialState() {
        return State.initial();
    }

    /**
     * 获取onFocusLost
     *
     * @param state 状态
     * @return 处理结果
     */
    static State onFocusLost(State state) {
        return State.initial();
    }

    /**
     * 启动ScrollGesture
     *
     * @param state 状态
     * @return 处理结果
     */
    static State startScrollGesture(State state) {
        return state.scrollGestureActive()
                ? state
                : state.withScrollGestureActive(true);
    }

    /**
     * 停止ScrollGesture
     *
     * @param state 状态
     * @return 处理结果
     */
    static State stopScrollGesture(State state) {
        return state.scrollGestureActive()
                ? state.withScrollGestureActive(false)
                : state;
    }

    /**
     * 启动ScrollbarDrag
     *
     * @param state 状态
     * @param thumbGrabRatio thumbGrab比率
     * @return 处理结果
     */
    static State startScrollbarDrag(State state, double thumbGrabRatio) {
        MouseInput.State nextState = state
                .withScrollbarThumbGrabRatio(Math.clamp(thumbGrabRatio, 0.0, 1.0))
                .withScrollbarDragging(true);
        return state.equals(nextState) ? state : nextState;
    }

    /**
     * 停止ScrollbarDrag
     *
     * @param state 状态
     * @return 处理结果
     */
    static State stopScrollbarDrag(State state) {
        return state.scrollbarDragging()
                ? state.withScrollbarDragging(false).withScrollbarThumbGrabRatio(0)
                : state;
    }

    /**
     * 设置ScrollbarHovered
     *
     * @param state 状态
     * @param scrollbarHovered scrollbarHovered
     * @return 处理结果
     */
    static State setScrollbarHovered(State state, boolean scrollbarHovered) {
        return state.scrollbarHovered() == scrollbarHovered
                ? state
                : state.withScrollbarHovered(scrollbarHovered);
    }

    /**
     * 获取accumulateDiscreteScroll
     *
     * @param state 状态
     * @param deltaTicks deltaTicks
     * @return 处理结果
     */
    static ScrollUpdate accumulateDiscreteScroll(State state, double deltaTicks) {
        if (deltaTicks == 0 || !Double.isFinite(deltaTicks)) {
            return new ScrollUpdate(state, 0);
        }

        double totalTicks = state.discreteScrollRemainder() + deltaTicks;
        int wholeTicks = (int) totalTicks;
        double remainderTicks = totalTicks - wholeTicks;
        return new ScrollUpdate(state.withDiscreteScrollRemainder(remainderTicks), wholeTicks);
    }

    /**
     * 获取accumulateSmoothScroll
     *
     * @param state 状态
     * @param deltaRows deltaRows
     * @return 处理结果
     */
    static ScrollUpdate accumulateSmoothScroll(State state, double deltaRows) {
        if (deltaRows == 0 || !Double.isFinite(deltaRows)) {
            return new ScrollUpdate(state, 0);
        }

        double totalRows = state.smoothScrollRemainderRows() + deltaRows;
        int wholeRows = (int) totalRows;
        double remainderRows = totalRows - wholeRows;
        return new ScrollUpdate(state.withSmoothScrollRemainderRows(remainderRows), wholeRows);
    }

    record State(
            double discreteScrollRemainder,
            double smoothScrollRemainderRows,
            boolean scrollGestureActive,
            boolean scrollbarDragging,
            boolean scrollbarHovered,
            double scrollbarThumbGrabRatio,
            PressGesture pressGesture) {
        /**
         * 获取initial
         *
         * @return 处理结果
         */
        static State initial() {
            return new State(0, 0, false, false, false, 0, null);
        }

        /**
         * 获取DiscreteScrollRemainder
         *
         * @param discreteScrollRemainder discreteScrollRemainder
         * @return 处理结果
         */
        State withDiscreteScrollRemainder(double discreteScrollRemainder) {
            return new State(discreteScrollRemainder, smoothScrollRemainderRows, scrollGestureActive, scrollbarDragging, scrollbarHovered, scrollbarThumbGrabRatio, pressGesture);
        }

        /**
         * 获取SmoothScrollRemainderRows
         *
         * @param smoothScrollRemainderRows smoothScrollRemainderRows
         * @return 处理结果
         */
        State withSmoothScrollRemainderRows(double smoothScrollRemainderRows) {
            return new State(discreteScrollRemainder, smoothScrollRemainderRows, scrollGestureActive, scrollbarDragging, scrollbarHovered, scrollbarThumbGrabRatio, pressGesture);
        }

        /**
         * 获取ScrollGestureActive
         *
         * @param scrollGestureActive scrollGestureActive
         * @return 处理结果
         */
        State withScrollGestureActive(boolean scrollGestureActive) {
            return new State(discreteScrollRemainder, smoothScrollRemainderRows, scrollGestureActive, scrollbarDragging, scrollbarHovered, scrollbarThumbGrabRatio, pressGesture);
        }

        /**
         * 获取ScrollbarDragging
         *
         * @param scrollbarDragging scrollbarDragging
         * @return 处理结果
         */
        State withScrollbarDragging(boolean scrollbarDragging) {
            return new State(discreteScrollRemainder, smoothScrollRemainderRows, scrollGestureActive, scrollbarDragging, scrollbarHovered, scrollbarThumbGrabRatio, pressGesture);
        }

        /**
         * 获取ScrollbarHovered
         *
         * @param scrollbarHovered scrollbarHovered
         * @return 处理结果
         */
        State withScrollbarHovered(boolean scrollbarHovered) {
            return new State(discreteScrollRemainder, smoothScrollRemainderRows, scrollGestureActive, scrollbarDragging, scrollbarHovered, scrollbarThumbGrabRatio, pressGesture);
        }

        /**
         * 获取ScrollbarThumbGrab比率
         *
         * @param scrollbarThumbGrabRatio scrollbarThumbGrab比率
         * @return 处理结果
         */
        State withScrollbarThumbGrabRatio(double scrollbarThumbGrabRatio) {
            return new State(discreteScrollRemainder, smoothScrollRemainderRows, scrollGestureActive, scrollbarDragging, scrollbarHovered, scrollbarThumbGrabRatio, pressGesture);
        }

        /**
         * 获取PressGesture
         *
         * @param pressGesture pressGesture
         * @return 处理结果
         */
        State withPressGesture(PressGesture pressGesture) {
            return new State(discreteScrollRemainder, smoothScrollRemainderRows, scrollGestureActive, scrollbarDragging, scrollbarHovered, scrollbarThumbGrabRatio, pressGesture);
        }
    }

    record ScrollUpdate(State state, int lineDelta) {
    }

    record PressGesture(
            TerminalSession.MouseButton button,
            Selection.ScreenPoint anchor,
            ActiveLink link) {
    }
}

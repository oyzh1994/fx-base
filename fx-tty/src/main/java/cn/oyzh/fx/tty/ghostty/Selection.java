package cn.oyzh.fx.tty.ghostty;

/**
 * Selection 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
record Selection(ScreenPoint from, ScreenPoint to, boolean rectangle) {
    Selection {
        if ((from == null) != (to == null)) {
            throw new IllegalArgumentException("selection endpoints must both be null or both be present");
        }
        if (from == null && rectangle) {
            throw new IllegalArgumentException("empty selection cannot be rectangular");
        }
    }

    /**
     * 获取empty
     *
     * @return 处理结果
     */
    static Selection empty() {
        return new Selection(null, null, false);
    }

    /**
     * 获取linear
     *
     * @param from 参数
     * @param to 参数
     * @return 处理结果
     */
    static Selection linear(ScreenPoint from, ScreenPoint to) {
        return new Selection(from, to, false);
    }

    /**
     * 判断是否为空
     *
     * @return 是否满足条件
     */
    boolean isEmpty() {
        return from == null;
    }

    /**
     * 获取normalized
     *
     * @return 处理结果
     */
    Selection normalized() {
        if (isEmpty()) {
            return this;
        }
        if (rectangle) {
            return new Selection(
                    new ScreenPoint(Math.min(from.x(), to.x()), Math.min(from.y(), to.y())),
                    new ScreenPoint(Math.max(from.x(), to.x()), Math.max(from.y(), to.y())),
                    true);
        }
        return compare(from, to) <= 0 ? this : new Selection(to, from, false);
    }

    /**
     * 比较大小
     *
     * @param left 参数
     * @param right 参数
     * @return 处理结果
     */
    private static int compare(ScreenPoint left, ScreenPoint right) {
        int byY = Integer.compare(left.y(), right.y());
        return byY != 0 ? byY : Integer.compare(left.x(), right.x());
    }

    record ScreenPoint(int x, int y) {
        ScreenPoint {
            if (x < 0 || x > 0xFFFF || y < 0) {
                throw new IllegalArgumentException("screen coordinates out of range");
            }
        }
    }
}

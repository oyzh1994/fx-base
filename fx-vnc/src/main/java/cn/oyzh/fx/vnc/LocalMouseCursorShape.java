package cn.oyzh.fx.vnc;

import cn.oyzh.common.util.StringUtil;

/**
 * VNC 本地鼠标光标形状（设置项枚举）。
 *
 * <p>取代原 com.glavsoft.viewer.settings.LocalMouseCursorShape：旧 TightVNC 实现已停用并整段注释，
 * 但连接配置页的光标下拉框仍需枚举值。这里重新定义，cursorName 与原枚举完全一致，
 * 保证已保存连接里 cursor 配置字符串通用、回显正常。</p>
 *
 * @author oyzh
 * @since 2026-12-22
 */
public enum LocalMouseCursorShape {
    DOT("dot"),
    SMALL_DOT("smalldot"),
    SYSTEM_DEFAULT("default"),
    NO_CURSOR("nocursor");

    private final String cursorName;

    LocalMouseCursorShape(String name) {
        this.cursorName = name;
    }

    /**
     * 获取光标名称。
     *
     * @return 处理结果。
     */
    public String getCursorName() {
        return this.cursorName;
    }

    /**
     * 根据参数创建光标名称。
     *
     * @param cursorName 光标名称。
     * @return 处理结果。
     */
    public static LocalMouseCursorShape ofCursorName(String cursorName) {
        for (LocalMouseCursorShape value : values()) {
            if (StringUtil.endsWithIgnoreCase(value.getCursorName(), cursorName)) {
                return value;
            }
        }
        return NO_CURSOR;
    }
}

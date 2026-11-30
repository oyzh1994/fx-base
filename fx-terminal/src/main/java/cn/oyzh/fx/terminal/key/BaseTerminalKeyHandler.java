package cn.oyzh.fx.terminal.key;

import cn.oyzh.fx.terminal.Terminal;
import cn.oyzh.fx.terminal.mouse.TerminalMouseHandler;

/**
 * 基础补全实现
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class BaseTerminalKeyHandler<T extends Terminal> implements TerminalKeyHandler<T> {

    /**
     * 创建处理器
     *
     * @param <T> 类型
     * @return 结果
     */
    public static <T extends Terminal> TerminalKeyHandler<T> of() {
        return new BaseTerminalKeyHandler<>() {
        };
    }
}

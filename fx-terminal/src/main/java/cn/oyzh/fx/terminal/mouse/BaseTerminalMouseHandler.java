package cn.oyzh.fx.terminal.mouse;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.util.TextUtil;
import cn.oyzh.fx.terminal.Terminal;
import cn.oyzh.fx.terminal.command.TerminalCommandHandler;
import cn.oyzh.fx.terminal.complete.TerminalCompleteHandler;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;
import cn.oyzh.fx.terminal.standard.HelpTerminalCommandHandler;
import cn.oyzh.fx.terminal.util.TerminalManager;

import java.util.List;

/**
 * 基础补全实现
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class BaseTerminalMouseHandler<T extends Terminal> implements TerminalMouseHandler<T> {

    /**
     * 创建处理器
     *
     * @param <T> 类型
     * @return 结果
     */
    public static <T extends Terminal> TerminalMouseHandler<T> of() {
        return new BaseTerminalMouseHandler<>() {
        };
    }
}

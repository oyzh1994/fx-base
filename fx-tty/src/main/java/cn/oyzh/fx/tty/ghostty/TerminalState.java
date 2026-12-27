package cn.oyzh.fx.tty.ghostty;

import java.util.Objects;

/// The lifecycle state of a [TerminalView]'s terminal backend.
/**
 * TerminalState 数据结构。
 *
 * @author oyzh
 * @since 2026-11-11
 */
public sealed interface TerminalState permits TerminalState.Running, TerminalState.Closed, TerminalState.Failed {

    /// The terminal backend is open.
/**
 * Running 测试类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
    record Running() implements TerminalState {
    }

    /// The terminal backend closed normally.
    record Closed() implements TerminalState {
    }

    /// The terminal backend failed.
    ///
    /// @param error the error that caused the backend to fail
    record Failed(Exception error) implements TerminalState {

        public Failed {
            Objects.requireNonNull(error, "error");
        }
    }
}

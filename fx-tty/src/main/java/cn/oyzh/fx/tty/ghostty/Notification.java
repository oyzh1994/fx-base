package cn.oyzh.fx.tty.ghostty;

import java.util.Objects;

/// A notification requested by the application running in the terminal.
///
/// Empty title and body values are valid.
///
/// @param title the notification title
/// @param body the notification body
/**
 * Notification 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
public record Notification(String title, String body) {

    public Notification {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(body, "body");
    }
}

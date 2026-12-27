package cn.oyzh.fx.tty.ghostty;

import java.util.List;
import java.util.Objects;
import javafx.scene.paint.Color;

/// Colors and rendering parameters used by [TerminalView].
///
/// The palette may be empty to use the terminal emulator defaults, or contain
/// exactly 16 or 256 colors.
///
/// @param background the default terminal background color
/// @param foreground the default terminal foreground color
/// @param palette the indexed terminal color palette
/// @param cursorColor the cursor color
/// @param cursorText the text color used for text covered by the cursor
/// @param selectionColor the selected text background color
/// @param selectionText the selected text foreground color
/// @param faintOpacity the opacity multiplier for faint text, from `0.0` to `1.0`
/// @param scrollbarColor the scrollbar thumb color
/// @param scrollbarActiveColor the scrollbar thumb color while hovered or dragged
/// @param searchMatchColor the background color for search matches
/// @param searchMatchBorderColor the border color for search matches
/// @param searchCurrentMatchColor the background color for the selected search match
/// @param searchCurrentMatchBorderColor the border color for the selected search match
/// @param matchedLinkUnderlineOpacity the opacity of matched link underlines when not hovered, from `0.0` to `1.0`
/// @param osc8LinkUnderlineOpacity the opacity of OSC8 link underlines when not hovered, from `0.0` to `1.0`
/// @param hoveredLinkUnderlineOpacity the opacity of link underlines while hovered, from `0.0` to `1.0`
/// @param linkColor the foreground color used for hyperlink text
/**
 * TerminalTheme 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
public record TerminalTheme(
        Color background,
        Color foreground,
        List<Color> palette,
        Color cursorColor,
        Color cursorText,
        Color selectionColor,
        Color selectionText,
        double faintOpacity,
        Color scrollbarColor,
        Color scrollbarActiveColor,
        Color searchMatchColor,
        Color searchMatchBorderColor,
        Color searchCurrentMatchColor,
        Color searchCurrentMatchBorderColor,
        double matchedLinkUnderlineOpacity,
        double osc8LinkUnderlineOpacity,
        double hoveredLinkUnderlineOpacity,
        Color linkColor) {

    private static final Color DEFAULT_LINK_COLOR = Color.web("#3B8EEA");
    private static final double DEFAULT_MATCHED_LINK_UNDERLINE_OPACITY = 0.45;
    private static final double DEFAULT_OSC8_LINK_UNDERLINE_OPACITY = 0.45;
    private static final double DEFAULT_HOVERED_LINK_UNDERLINE_OPACITY = 0.85;

    /**
     * 构造TerminalTheme实例
     *
     * @param background 参数
     * @param foreground 参数
     * @param palette 参数
     * @param cursorColor cursor颜色
     * @param cursorText cursor文本
     * @param selectionColor selection颜色
     * @param selectionText selection文本
     * @param faintOpacity faintOpacity
     * @param scrollbarColor scrollbar颜色
     * @param scrollbarActiveColor scrollbarActive颜色
     * @param searchMatchColor searchMatch颜色
     * @param searchMatchBorderColor searchMatchBorder颜色
     * @param searchCurrentMatchColor search当前Match颜色
     * @param searchCurrentMatchBorderColor search当前MatchBorder颜色
     */
    public TerminalTheme(
            Color background,
            Color foreground,
            List<Color> palette,
            Color cursorColor,
            Color cursorText,
            Color selectionColor,
            Color selectionText,
            double faintOpacity,
            Color scrollbarColor,
            Color scrollbarActiveColor,
            Color searchMatchColor,
            Color searchMatchBorderColor,
            Color searchCurrentMatchColor,
            Color searchCurrentMatchBorderColor) {
        this(
                background,
                foreground,
                palette,
                cursorColor,
                cursorText,
                selectionColor,
                selectionText,
                faintOpacity,
                scrollbarColor,
                scrollbarActiveColor,
                searchMatchColor,
                searchMatchBorderColor,
                searchCurrentMatchColor,
                searchCurrentMatchBorderColor,
                DEFAULT_MATCHED_LINK_UNDERLINE_OPACITY,
                DEFAULT_OSC8_LINK_UNDERLINE_OPACITY,
                DEFAULT_HOVERED_LINK_UNDERLINE_OPACITY,
                DEFAULT_LINK_COLOR);
    }

    /**
     * 构造TerminalTheme实例
     *
     * @param background 参数
     * @param foreground 参数
     * @param palette 参数
     * @param cursorColor cursor颜色
     * @param cursorText cursor文本
     * @param selectionColor selection颜色
     * @param selectionText selection文本
     * @param faintOpacity faintOpacity
     * @param scrollbarColor scrollbar颜色
     * @param scrollbarActiveColor scrollbarActive颜色
     * @param searchMatchColor searchMatch颜色
     * @param searchCurrentMatchColor search当前Match颜色
     */
    public TerminalTheme(
            Color background,
            Color foreground,
            List<Color> palette,
            Color cursorColor,
            Color cursorText,
            Color selectionColor,
            Color selectionText,
            double faintOpacity,
            Color scrollbarColor,
            Color scrollbarActiveColor,
            Color searchMatchColor,
            Color searchCurrentMatchColor) {
        this(
                background,
                foreground,
                palette,
                cursorColor,
                cursorText,
                selectionColor,
                selectionText,
                faintOpacity,
                scrollbarColor,
                scrollbarActiveColor,
                searchMatchColor,
                searchMatchColor,
                searchCurrentMatchColor,
                searchCurrentMatchColor,
                DEFAULT_MATCHED_LINK_UNDERLINE_OPACITY,
                DEFAULT_OSC8_LINK_UNDERLINE_OPACITY,
                DEFAULT_HOVERED_LINK_UNDERLINE_OPACITY,
                DEFAULT_LINK_COLOR);
    }

    /**
     * 构造TerminalTheme实例
     *
     * @param background 参数
     * @param foreground 参数
     * @param palette 参数
     * @param cursorColor cursor颜色
     * @param cursorText cursor文本
     * @param selectionColor selection颜色
     * @param selectionText selection文本
     * @param faintOpacity faintOpacity
     * @param scrollbarColor scrollbar颜色
     * @param searchMatchColor searchMatch颜色
     * @param searchCurrentMatchColor search当前Match颜色
     */
    public TerminalTheme(
            Color background,
            Color foreground,
            List<Color> palette,
            Color cursorColor,
            Color cursorText,
            Color selectionColor,
            Color selectionText,
            double faintOpacity,
            Color scrollbarColor,
            Color searchMatchColor,
            Color searchCurrentMatchColor) {
        this(
                background,
                foreground,
                palette,
                cursorColor,
                cursorText,
                selectionColor,
                selectionText,
                faintOpacity,
                scrollbarColor,
                scrollbarColor,
                searchMatchColor,
                searchMatchColor,
                searchCurrentMatchColor,
                searchCurrentMatchColor,
                DEFAULT_MATCHED_LINK_UNDERLINE_OPACITY,
                DEFAULT_OSC8_LINK_UNDERLINE_OPACITY,
                DEFAULT_HOVERED_LINK_UNDERLINE_OPACITY,
                DEFAULT_LINK_COLOR);
    }

    /**
     * 构造TerminalTheme实例
     *
     * @param background 参数
     * @param foreground 参数
     * @param palette 参数
     * @param cursorColor cursor颜色
     * @param cursorText cursor文本
     * @param selectionColor selection颜色
     * @param selectionText selection文本
     * @param faintOpacity faintOpacity
     * @param scrollbarColor scrollbar颜色
     * @param scrollbarActiveColor scrollbarActive颜色
     * @param searchMatchColor searchMatch颜色
     * @param searchMatchBorderColor searchMatchBorder颜色
     * @param searchCurrentMatchColor search当前Match颜色
     * @param searchCurrentMatchBorderColor search当前MatchBorder颜色
     * @param matchedLinkUnderlineOpacity matchedLinkUnderlineOpacity
     * @param osc8LinkUnderlineOpacity osc8LinkUnderlineOpacity
     * @param hoveredLinkUnderlineOpacity hoveredLinkUnderlineOpacity
     */
    public TerminalTheme(
            Color background,
            Color foreground,
            List<Color> palette,
            Color cursorColor,
            Color cursorText,
            Color selectionColor,
            Color selectionText,
            double faintOpacity,
            Color scrollbarColor,
            Color scrollbarActiveColor,
            Color searchMatchColor,
            Color searchMatchBorderColor,
            Color searchCurrentMatchColor,
            Color searchCurrentMatchBorderColor,
            double matchedLinkUnderlineOpacity,
            double osc8LinkUnderlineOpacity,
            double hoveredLinkUnderlineOpacity) {
        this(
                background,
                foreground,
                palette,
                cursorColor,
                cursorText,
                selectionColor,
                selectionText,
                faintOpacity,
                scrollbarColor,
                scrollbarActiveColor,
                searchMatchColor,
                searchMatchBorderColor,
                searchCurrentMatchColor,
                searchCurrentMatchBorderColor,
                matchedLinkUnderlineOpacity,
                osc8LinkUnderlineOpacity,
                hoveredLinkUnderlineOpacity,
                DEFAULT_LINK_COLOR);
    }

    public TerminalTheme {
        Objects.requireNonNull(background, "background");
        Objects.requireNonNull(foreground, "foreground");
        Objects.requireNonNull(palette, "palette");
        Objects.requireNonNull(cursorColor, "cursorColor");
        Objects.requireNonNull(cursorText, "cursorText");
        Objects.requireNonNull(selectionColor, "selectionColor");
        Objects.requireNonNull(selectionText, "selectionText");
        Objects.requireNonNull(scrollbarColor, "scrollbarColor");
        Objects.requireNonNull(scrollbarActiveColor, "scrollbarActiveColor");
        Objects.requireNonNull(searchMatchColor, "searchMatchColor");
        Objects.requireNonNull(searchMatchBorderColor, "searchMatchBorderColor");
        Objects.requireNonNull(searchCurrentMatchColor, "searchCurrentMatchColor");
        Objects.requireNonNull(searchCurrentMatchBorderColor, "searchCurrentMatchBorderColor");
        Objects.requireNonNull(linkColor, "linkColor");
        if (!Double.isFinite(faintOpacity) || faintOpacity < 0.0 || faintOpacity > 1.0) {
            throw new IllegalArgumentException("faintOpacity must be between 0 and 1");
        }
        if (!Double.isFinite(matchedLinkUnderlineOpacity) || matchedLinkUnderlineOpacity < 0.0 || matchedLinkUnderlineOpacity > 1.0) {
            throw new IllegalArgumentException("matchedLinkUnderlineOpacity must be between 0 and 1");
        }
        if (!Double.isFinite(osc8LinkUnderlineOpacity) || osc8LinkUnderlineOpacity < 0.0 || osc8LinkUnderlineOpacity > 1.0) {
            throw new IllegalArgumentException("osc8LinkUnderlineOpacity must be between 0 and 1");
        }
        if (!Double.isFinite(hoveredLinkUnderlineOpacity) || hoveredLinkUnderlineOpacity < 0.0 || hoveredLinkUnderlineOpacity > 1.0) {
            throw new IllegalArgumentException("hoveredLinkUnderlineOpacity must be between 0 and 1");
        }
        palette = List.copyOf(palette);
        for (Color color : palette) {
            Objects.requireNonNull(color, "palette color");
        }
        if (!palette.isEmpty() && palette.size() != 16 && palette.size() != 256) {
            throw new IllegalArgumentException("palette must be empty, 16 colors, or 256 colors");
        }
    }

    /// Returns a copy of this theme with a different default background color.
    ///
    /// The background color may be transparent so an application background can show through.
    ///
    /// @param background the new default background color
    /// @return the copied theme
    public TerminalTheme withBackground(Color background) {
        Objects.requireNonNull(background, "background");
        return new TerminalTheme(
                background,
                foreground,
                palette,
                cursorColor,
                cursorText,
                selectionColor,
                selectionText,
                faintOpacity,
                scrollbarColor,
                scrollbarActiveColor,
                searchMatchColor,
                searchMatchBorderColor,
                searchCurrentMatchColor,
                searchCurrentMatchBorderColor,
                matchedLinkUnderlineOpacity,
                osc8LinkUnderlineOpacity,
                hoveredLinkUnderlineOpacity,
                linkColor);
    }

    /// Returns a copy of this theme with a different hyperlink color.
    ///
    /// @param linkColor the new hyperlink text color
    /// @return the copied theme
    public TerminalTheme withLinkColor(Color linkColor) {
        Objects.requireNonNull(linkColor, "linkColor");
        return new TerminalTheme(
                background,
                foreground,
                palette,
                cursorColor,
                cursorText,
                selectionColor,
                selectionText,
                faintOpacity,
                scrollbarColor,
                scrollbarActiveColor,
                searchMatchColor,
                searchMatchBorderColor,
                searchCurrentMatchColor,
                searchCurrentMatchBorderColor,
                matchedLinkUnderlineOpacity,
                osc8LinkUnderlineOpacity,
                hoveredLinkUnderlineOpacity,
                linkColor);
    }

    /// Returns the default terminal theme.
    ///
    /// @return the default terminal theme
    public static TerminalTheme defaults() {
        Color background = Color.BLACK;
        Color foreground = Color.WHITE;
        Color scrollbarColor = foreground.deriveColor(0, 1, 1, 0.45);
        return new TerminalTheme(
                background,
                foreground,
                List.of(),
                foreground,
                background,
                foreground,
                background,
                0.5,
                scrollbarColor,
                scrollbarColor,
                foreground.deriveColor(0, 1, 1, 0.18),
                foreground,
                foreground.deriveColor(0, 1, 1, 0.35),
                foreground,
                DEFAULT_MATCHED_LINK_UNDERLINE_OPACITY,
                DEFAULT_OSC8_LINK_UNDERLINE_OPACITY,
                DEFAULT_HOVERED_LINK_UNDERLINE_OPACITY,
                DEFAULT_LINK_COLOR);
    }
}

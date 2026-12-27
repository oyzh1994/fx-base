package cn.oyzh.fx.tty.ghostty;

import java.util.Objects;
import java.util.regex.MatchResult;

/**
 * ActiveLink 数据结构。
 *
 * @author oyzh
 * @since 2026-11-11
 */
record ActiveLink(TerminalLink terminalLink, Selection selection, Runnable action) {
    /**
     * 判断是否same目标
     *
     * @param other 参数
     * @return 是否满足条件
     */
    boolean sameTarget(ActiveLink other) {
        if (other == null || !selection.equals(other.selection)) {
            return false;
        }
        return switch (terminalLink) {
            case TerminalLink.Osc8(String target) ->
                    other.terminalLink instanceof TerminalLink.Osc8(String otherTarget)
                            && target.equals(otherTarget);
            case TerminalLink.Regex(TerminalLinkMatcher matcher, MatchResult match) ->
                    other.terminalLink instanceof TerminalLink.Regex(TerminalLinkMatcher otherMatcher, MatchResult otherMatch)
                            && matcher.equals(otherMatcher)
                            && sameMatch(match, otherMatch);
        };
    }

    /**
     * 判断是否sameMatch
     *
     * @param match 参数
     * @param other 参数
     * @return 是否满足条件
     */
    private static boolean sameMatch(MatchResult match, MatchResult other) {
        if (match.groupCount() != other.groupCount()) {
            return false;
        }
        for (int i = 0; i <= match.groupCount(); i++) {
            if (match.start(i) != other.start(i)
                    || match.end(i) != other.end(i)
                    || !Objects.equals(match.group(i), other.group(i))) {
                return false;
            }
        }
        return true;
    }
}

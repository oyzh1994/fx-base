package cn.oyzh.fx.tty.ghostty;

import cn.oyzh.fx.tty.ghostty.bindings.ghostty_vt_h;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * KeyInput 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class KeyInput {
    /**
     * 构造KeyInput实例
     */
    private KeyInput() {}

    /**
     * 获取initial状态
     *
     * @return 处理结果
     */
    static State initialState() {
        return new State(Set.of(), Set.of(), List.of(), false, Preedit.empty());
    }

    /**
     * 获取on键Pressed
     *
     * @param state 状态
     * @param platform 参数
     * @param macOptionAsAlt mac选项AsAlt
     * @param event 事件
     * @return 处理结果
     */
    static Transition onKeyPressed(State state, HostPlatform platform, boolean macOptionAsAlt, KeySnapshot event) {
        KeyInput.KeyClassification classification = classify(event.code());
        EnumSet<KeyCode> pressed = copyKeys(state.pressedKeys());
        boolean repeat = !pressed.add(event.code());
        KeyInput.State nextState = state.withPressedKeys(pressed)
                .withAltGraphDown(state.altGraphDown() || event.code() == KeyCode.ALT_GRAPH);
        if (!state.preedit().text().isEmpty() && state.deferredPresses().isEmpty() && !classification.modifierOnly()) {
            nextState = nextState.withPreedit(Preedit.empty());
        }

        if (event.code() == KeyCode.ALT_GRAPH) {
            return new Transition(nextState, List.of(), false, false);
        }

        int action = repeat ? ghostty_vt_h.GHOSTTY_KEY_ACTION_REPEAT() : ghostty_vt_h.GHOSTTY_KEY_ACTION_PRESS();
        short mods = modifiers(event);
        if (classification.modifierOnly()) {
            return classification.bucket() != Bucket.PHYSICAL
                    ? new Transition(nextState, List.of(), false, false)
                    : emitImmediate(nextState, event.code(), action, classification.ghosttyKey(), mods, (short) 0, 0, "", false, false);
        }

        if (classification.textKind() == TextKind.NONE) {
            return classification.bucket() != Bucket.PHYSICAL
                    ? new Transition(nextState, List.of(), false, false)
                    : emitImmediate(nextState, event.code(), action, classification.ghosttyKey(), mods, (short) 0, 0, "", false, true);
        }

        boolean altGrText = state.altGraphDown();
        boolean macOptionText = platform.os() == HostPlatform.OS.MACOS
                && !macOptionAsAlt
                && event.altDown()
                && !event.controlDown()
                && !event.metaDown();
        boolean windowsAltNumpad = platform.os() == HostPlatform.OS.WINDOWS
                && event.altDown()
                && !event.controlDown()
                && !event.metaDown()
                && classification.keypad();
        short consumedMods = consumedModifiers(mods, altGrText, macOptionText);
        if (classification.bucket() == Bucket.PHYSICAL
                && shouldEncodeImmediately(mods, altGrText, macOptionText, windowsAltNumpad)) {
            return emitImmediate(
                    nextState,
                    event.code(),
                    action,
                    classification.ghosttyKey(),
                    mods,
                    (short) 0,
                    classification.unshiftedCodepoint(),
                    "",
                    false,
                    true);
        }

        KeyInput.PendingPress pending = new PendingPress(
                event.code(),
                action,
                classification.bucket() == Bucket.PHYSICAL && !windowsAltNumpad
                        ? classification.ghosttyKey()
                        : ghostty_vt_h.GHOSTTY_KEY_UNIDENTIFIED(),
                mods,
                consumedMods,
                classification.bucket() == Bucket.PHYSICAL && !windowsAltNumpad
                        ? classification.unshiftedCodepoint()
                        : 0,
                false,
                false);
        ArrayList<KeyInput.PendingPress> deferred = new ArrayList<>(nextState.deferredPresses());
        deferred.add(pending);
        return new Transition(nextState.withDeferredPresses(deferred), List.of(), false, true);
    }

    /**
     * 获取on键Released
     *
     * @param state 状态
     * @param event 事件
     * @return 处理结果
     */
    static Transition onKeyReleased(State state, KeySnapshot event) {
        EnumSet<KeyCode> pressed = copyKeys(state.pressedKeys());
        pressed.remove(event.code());
        List<KeyInput.PendingPress> deferred = markDeferredReleased(state.deferredPresses(), event.code());
        KeyInput.State nextState = state.withPressedKeys(pressed)
                .withDeferredPresses(deferred)
                .withAltGraphDown(event.code() == KeyCode.ALT_GRAPH ? false : state.altGraphDown());
        if (event.code() == KeyCode.ALT_GRAPH) {
            return new Transition(nextState, List.of(), false, false);
        }

        if (!state.emittedKeys().contains(event.code())) {
            return new Transition(nextState, List.of(), false, false);
        }

        KeyInput.KeyClassification classification = classify(event.code());
        if (classification.bucket() != Bucket.PHYSICAL) {
            return new Transition(nextState.withEmittedKeys(removeEmitted(state.emittedKeys(), event.code())), List.of(), false, false);
        }

        List<KeyInput.Output> outputs = List.<Output>of(new EncodeOutput(
                event.code(),
                ghostty_vt_h.GHOSTTY_KEY_ACTION_RELEASE(),
                classification.ghosttyKey(),
                modifiers(event),
                (short) 0,
                0,
                "",
                false));
        return new Transition(
                nextState.withEmittedKeys(removeEmitted(state.emittedKeys(), event.code())),
                outputs,
                false,
                false);
    }

    /**
     * 获取on键Typed
     *
     * @param state 状态
     * @param platform 参数
     * @param metaDown metaDown
     * @param text 文本
     * @return 处理结果
     */
    static Transition onKeyTyped(State state, HostPlatform platform, boolean metaDown, String text) {
        if (platform.os() == HostPlatform.OS.MACOS && metaDown) {
            return new Transition(state, List.of(), false, false);
        }

        if (shouldIgnoreTypedText(text)) {
            return new Transition(state, List.of(), false, false);
        }

        if (!state.deferredPresses().isEmpty()) {
            KeyInput.PendingPress pending = state.deferredPresses().getFirst();
            if (!pending.composingEmitted() && pending.ghosttyKey() != ghostty_vt_h.GHOSTTY_KEY_UNIDENTIFIED()) {
                ArrayList<KeyInput.Output> outputs = new ArrayList<Output>(2);
                outputs.add(new EncodeOutput(
                        pending.code(),
                        pending.action(),
                        pending.ghosttyKey(),
                        pending.mods(),
                        pending.consumedMods(),
                        pending.unshiftedCodepoint(),
                        text,
                        false));
                KeyInput.State nextState = state.withDeferredPresses(dropFirstDeferred(state.deferredPresses()));
                if (pending.released()) {
                    outputs.add(new EncodeOutput(
                            pending.code(),
                            ghostty_vt_h.GHOSTTY_KEY_ACTION_RELEASE(),
                            pending.ghosttyKey(),
                            pending.mods(),
                            (short) 0,
                            0,
                            "",
                            false));
                    return new Transition(nextState, outputs, false, false);
                }

                return new Transition(
                        nextState.withEmittedKeys(addEmitted(state.emittedKeys(), pending.code())),
                        outputs,
                        false,
                        false);
            }
        }

        return new Transition(
                state.withDeferredPresses(List.of()),
                List.of(new RawTextOutput(text)),
                false,
                false);
    }

    /**
     * 获取on输入方法文本Changed
     *
     * @param state 状态
     * @param composedText composed文本
     * @param caretPosition caret位置
     * @param committedText committed文本
     * @return 处理结果
     */
    static Transition onInputMethodTextChanged(State state, String composedText, int caretPosition, String committedText) {
        ArrayList<KeyInput.Output> outputs = new ArrayList<Output>(2);
        KeyInput.State nextState = state;
        if (!composedText.isEmpty() && !state.deferredPresses().isEmpty()) {
            KeyInput.PendingPress pending = state.deferredPresses().getFirst();
            if (!pending.released()
                    && !pending.composingEmitted()
                    && pending.ghosttyKey() != ghostty_vt_h.GHOSTTY_KEY_UNIDENTIFIED()) {
                outputs.add(new EncodeOutput(
                        pending.code(),
                        pending.action(),
                        pending.ghosttyKey(),
                        pending.mods(),
                        pending.consumedMods(),
                        pending.unshiftedCodepoint(),
                        "",
                        true));
                nextState = nextState.withDeferredPresses(List.of(pending.withComposingEmitted(true)))
                        .withEmittedKeys(addEmitted(nextState.emittedKeys(), pending.code()));
            }
        }

        boolean committed = !committedText.isEmpty();
        if (committed) {
            outputs.add(new RawTextOutput(committedText));
            nextState = nextState.withDeferredPresses(List.of());
        }

        KeyInput.Preedit preedit = committed || composedText.isEmpty()
                ? Preedit.empty()
                : new Preedit(composedText, caretPosition);
        boolean redraw = !nextState.preedit().equals(preedit);
        return new Transition(nextState.withPreedit(preedit), outputs, redraw, committed);
    }

    /**
     * 获取onFocusLost
     *
     * @param state 状态
     * @return 处理结果
     */
    static State onFocusLost(State state) {
        return new State(Set.of(), Set.of(), List.of(), false, Preedit.empty());
    }

    /**
     * 获取acknowledgeEncode
     *
     * @param state 状态
     * @param code 代码
     * @param action 参数
     * @param producedBytes produced字节数组
     * @return 处理结果
     */
    static State acknowledgeEncode(State state, KeyCode code, int action, boolean producedBytes) {
        if (action == ghostty_vt_h.GHOSTTY_KEY_ACTION_RELEASE() || producedBytes) {
            return state;
        }
        return state.withEmittedKeys(removeEmitted(state.emittedKeys(), code));
    }

    /**
     * 获取classify
     *
     * @param code 代码
     * @return 处理结果
     */
    static KeyClassification classify(KeyCode code) {
        return switch (code) {
            case A, B, C, D, E, F, G, H, I, J, K, L, M, N, O, P, Q, R, S, T, U, V, W, X, Y, Z ->
                    directText(ghostty_vt_h.GHOSTTY_KEY_A() + (code.ordinal() - KeyCode.A.ordinal()), 'a' + (code.ordinal() - KeyCode.A.ordinal()), false);
            case DIGIT0, DIGIT1, DIGIT2, DIGIT3, DIGIT4, DIGIT5, DIGIT6, DIGIT7, DIGIT8, DIGIT9 ->
                    directText(ghostty_vt_h.GHOSTTY_KEY_DIGIT_0() + (code.ordinal() - KeyCode.DIGIT0.ordinal()), '0' + (code.ordinal() - KeyCode.DIGIT0.ordinal()), false);
            case NUMPAD0, NUMPAD1, NUMPAD2, NUMPAD3, NUMPAD4, NUMPAD5, NUMPAD6, NUMPAD7, NUMPAD8, NUMPAD9 ->
                    directText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_0() + (code.ordinal() - KeyCode.NUMPAD0.ordinal()), '0' + (code.ordinal() - KeyCode.NUMPAD0.ordinal()), true);
            case F1, F2, F3, F4, F5, F6, F7, F8, F9, F10, F11, F12, F13, F14, F15, F16, F17, F18, F19, F20, F21, F22, F23, F24 ->
                    directNonText(ghostty_vt_h.GHOSTTY_KEY_F1() + (code.ordinal() - KeyCode.F1.ordinal()), false, false);
            case COMMA -> directText(ghostty_vt_h.GHOSTTY_KEY_COMMA(), ',', false);
            case MINUS -> directText(ghostty_vt_h.GHOSTTY_KEY_MINUS(), '-', false);
            case PERIOD -> directText(ghostty_vt_h.GHOSTTY_KEY_PERIOD(), '.', false);
            case SLASH -> directText(ghostty_vt_h.GHOSTTY_KEY_SLASH(), '/', false);
            case SEMICOLON -> directText(ghostty_vt_h.GHOSTTY_KEY_SEMICOLON(), ';', false);
            case EQUALS -> directText(ghostty_vt_h.GHOSTTY_KEY_EQUAL(), '=', false);
            case OPEN_BRACKET -> directText(ghostty_vt_h.GHOSTTY_KEY_BRACKET_LEFT(), '[', false);
            case BACK_SLASH -> directText(ghostty_vt_h.GHOSTTY_KEY_BACKSLASH(), '\\', false);
            case CLOSE_BRACKET -> directText(ghostty_vt_h.GHOSTTY_KEY_BRACKET_RIGHT(), ']', false);
            case BACK_QUOTE -> directText(ghostty_vt_h.GHOSTTY_KEY_BACKQUOTE(), '`', false);
            case QUOTE -> directText(ghostty_vt_h.GHOSTTY_KEY_QUOTE(), '\'', false);
            case SPACE -> directText(ghostty_vt_h.GHOSTTY_KEY_SPACE(), ' ', false);
            case MULTIPLY -> directText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_MULTIPLY(), '*', true);
            case ADD -> directText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_ADD(), '+', true);
            case SEPARATOR -> directText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_SEPARATOR(), 0, true);
            case SUBTRACT -> directText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_SUBTRACT(), '-', true);
            case DECIMAL -> directText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_DECIMAL(), 0, true);
            case DIVIDE -> directText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_DIVIDE(), '/', true);
            case ENTER -> directNonText(ghostty_vt_h.GHOSTTY_KEY_ENTER(), false, false);
            case BACK_SPACE -> directNonText(ghostty_vt_h.GHOSTTY_KEY_BACKSPACE(), false, false);
            case TAB -> directNonText(ghostty_vt_h.GHOSTTY_KEY_TAB(), false, false);
            case ESCAPE -> directNonText(ghostty_vt_h.GHOSTTY_KEY_ESCAPE(), false, false);
            case DELETE -> directNonText(ghostty_vt_h.GHOSTTY_KEY_DELETE(), false, false);
            case CLEAR -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_CLEAR(), false, true);
            case PAGE_UP -> directNonText(ghostty_vt_h.GHOSTTY_KEY_PAGE_UP(), false, false);
            case PAGE_DOWN -> directNonText(ghostty_vt_h.GHOSTTY_KEY_PAGE_DOWN(), false, false);
            case END -> directNonText(ghostty_vt_h.GHOSTTY_KEY_END(), false, false);
            case HOME -> directNonText(ghostty_vt_h.GHOSTTY_KEY_HOME(), false, false);
            case LEFT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_ARROW_LEFT(), false, false);
            case UP -> directNonText(ghostty_vt_h.GHOSTTY_KEY_ARROW_UP(), false, false);
            case RIGHT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_ARROW_RIGHT(), false, false);
            case DOWN -> directNonText(ghostty_vt_h.GHOSTTY_KEY_ARROW_DOWN(), false, false);
            case INSERT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_INSERT(), false, false);
            case HELP -> directNonText(ghostty_vt_h.GHOSTTY_KEY_HELP(), false, false);
            case PRINTSCREEN -> directNonText(ghostty_vt_h.GHOSTTY_KEY_PRINT_SCREEN(), false, false);
            case PAUSE -> directNonText(ghostty_vt_h.GHOSTTY_KEY_PAUSE(), false, false);
            case CAPS -> directNonText(ghostty_vt_h.GHOSTTY_KEY_CAPS_LOCK(), false, false);
            case NUM_LOCK -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NUM_LOCK(), false, false);
            case SCROLL_LOCK -> directNonText(ghostty_vt_h.GHOSTTY_KEY_SCROLL_LOCK(), false, false);
            case META, WINDOWS, COMMAND -> directModifier(ghostty_vt_h.GHOSTTY_KEY_META_LEFT());
            case SHIFT -> directModifier(ghostty_vt_h.GHOSTTY_KEY_SHIFT_LEFT());
            case CONTROL -> directModifier(ghostty_vt_h.GHOSTTY_KEY_CONTROL_LEFT());
            case ALT -> directModifier(ghostty_vt_h.GHOSTTY_KEY_ALT_LEFT());
            case CONTEXT_MENU -> directNonText(ghostty_vt_h.GHOSTTY_KEY_CONTEXT_MENU(), false, false);
            case CONVERT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_CONVERT(), false, false);
            case NONCONVERT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NON_CONVERT(), false, false);
            case KANA -> directNonText(ghostty_vt_h.GHOSTTY_KEY_KANA_MODE(), false, false);
            case COPY -> directNonText(ghostty_vt_h.GHOSTTY_KEY_COPY(), false, false);
            case CUT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_CUT(), false, false);
            case PASTE -> directNonText(ghostty_vt_h.GHOSTTY_KEY_PASTE(), false, false);
            case KP_UP -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_UP(), false, true);
            case KP_DOWN -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_DOWN(), false, true);
            case KP_LEFT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_LEFT(), false, true);
            case KP_RIGHT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_RIGHT(), false, true);
            case BEGIN -> directNonText(ghostty_vt_h.GHOSTTY_KEY_NUMPAD_BEGIN(), false, true);
            case EJECT_TOGGLE -> directNonText(ghostty_vt_h.GHOSTTY_KEY_EJECT(), false, false);
            case PLAY -> directNonText(ghostty_vt_h.GHOSTTY_KEY_MEDIA_PLAY_PAUSE(), false, false);
            case STOP -> directNonText(ghostty_vt_h.GHOSTTY_KEY_MEDIA_STOP(), false, false);
            case TRACK_PREV -> directNonText(ghostty_vt_h.GHOSTTY_KEY_MEDIA_TRACK_PREVIOUS(), false, false);
            case TRACK_NEXT -> directNonText(ghostty_vt_h.GHOSTTY_KEY_MEDIA_TRACK_NEXT(), false, false);
            case VOLUME_UP -> directNonText(ghostty_vt_h.GHOSTTY_KEY_AUDIO_VOLUME_UP(), false, false);
            case VOLUME_DOWN -> directNonText(ghostty_vt_h.GHOSTTY_KEY_AUDIO_VOLUME_DOWN(), false, false);
            case MUTE -> directNonText(ghostty_vt_h.GHOSTTY_KEY_AUDIO_VOLUME_MUTE(), false, false);
            case POWER -> directNonText(ghostty_vt_h.GHOSTTY_KEY_POWER(), false, false);
            case DEAD_GRAVE, DEAD_ACUTE, DEAD_CIRCUMFLEX, DEAD_TILDE, DEAD_MACRON, DEAD_BREVE, DEAD_ABOVEDOT,
                    DEAD_DIAERESIS, DEAD_ABOVERING, DEAD_DOUBLEACUTE, DEAD_CARON, DEAD_CEDILLA, DEAD_OGONEK,
                    DEAD_IOTA, DEAD_VOICED_SOUND, DEAD_SEMIVOICED_SOUND, AMPERSAND, ASTERISK, QUOTEDBL, LESS,
                    GREATER, BRACELEFT, BRACERIGHT, AT, COLON, CIRCUMFLEX, DOLLAR, EURO_SIGN, EXCLAMATION_MARK,
                    INVERTED_EXCLAMATION_MARK, LEFT_PARENTHESIS, NUMBER_SIGN, PLUS, RIGHT_PARENTHESIS, UNDERSCORE,
                    COMPOSE -> new KeyClassification(Bucket.SEMANTIC, ghostty_vt_h.GHOSTTY_KEY_UNIDENTIFIED(), 0, TextKind.COMMIT_ONLY, false, false);
            case STAR, POUND -> new KeyClassification(Bucket.UNSUPPORTED, ghostty_vt_h.GHOSTTY_KEY_UNIDENTIFIED(), 0, TextKind.COMMIT_ONLY, false, false);
            case ALT_GRAPH, SHORTCUT, CANCEL, FINAL, ACCEPT, MODECHANGE, KANJI, ALPHANUMERIC, KATAKANA, HIRAGANA,
                    FULL_WIDTH, HALF_WIDTH, ROMAN_CHARACTERS, ALL_CANDIDATES, PREVIOUS_CANDIDATE, CODE_INPUT,
                    JAPANESE_KATAKANA, JAPANESE_HIRAGANA, JAPANESE_ROMAN, KANA_LOCK, INPUT_METHOD_ON_OFF,
                    UNDEFINED, UNDO, AGAIN, FIND, PROPS, SOFTKEY_0, SOFTKEY_1, SOFTKEY_2, SOFTKEY_3, SOFTKEY_4,
                    SOFTKEY_5, SOFTKEY_6, SOFTKEY_7, SOFTKEY_8, SOFTKEY_9, GAME_A, GAME_B, GAME_C, GAME_D,
                    INFO, COLORED_KEY_0, COLORED_KEY_1, COLORED_KEY_2, COLORED_KEY_3, RECORD, FAST_FWD, REWIND,
                    CHANNEL_UP, CHANNEL_DOWN -> new KeyClassification(Bucket.SEMANTIC, ghostty_vt_h.GHOSTTY_KEY_UNIDENTIFIED(), 0, TextKind.NONE, false, false);
        };
    }

    enum Bucket {
        PHYSICAL,
        SEMANTIC,
        UNSUPPORTED
    }

    enum TextKind {
        NONE,
        DIRECT,
        COMMIT_ONLY
    }

    record KeySnapshot(KeyCode code, boolean shiftDown, boolean controlDown, boolean altDown, boolean metaDown) {
    }

    record KeyClassification(
            Bucket bucket,
            int ghosttyKey,
            int unshiftedCodepoint,
            TextKind textKind,
            boolean modifierOnly,
            boolean keypad) {
    }

    record Preedit(String text, int caretPosition) {
        /**
         * 获取empty
         *
         * @return 处理结果
         */
        static Preedit empty() {
            return new Preedit("", -1);
        }
    }

    record PendingPress(
            KeyCode code,
            int action,
            short mods,
            short consumedMods,
            int ghosttyKey,
            int unshiftedCodepoint,
            boolean released,
            boolean composingEmitted) {

        /**
         * 构造PendingPress实例
         *
         * @param code 代码
         * @param action 参数
         * @param ghosttyKey ghostty键
         * @param mods 参数
         * @param consumedMods consumedMods
         * @param unshiftedCodepoint unshiftedCodepoint
         * @param released 参数
         * @param composingEmitted composingEmitted
         */
        PendingPress(
                KeyCode code,
                int action,
                int ghosttyKey,
                short mods,
                short consumedMods,
                int unshiftedCodepoint,
                boolean released,
                boolean composingEmitted) {
            this(code, action, mods, consumedMods, ghosttyKey, unshiftedCodepoint, released, composingEmitted);
        }

        /**
         * 获取Released
         *
         * @param released 参数
         * @return 处理结果
         */
        PendingPress withReleased(boolean released) {
            return new PendingPress(code, action, mods, consumedMods, ghosttyKey, unshiftedCodepoint, released, composingEmitted);
        }

        /**
         * 获取ComposingEmitted
         *
         * @param composingEmitted composingEmitted
         * @return 处理结果
         */
        PendingPress withComposingEmitted(boolean composingEmitted) {
            return new PendingPress(code, action, mods, consumedMods, ghosttyKey, unshiftedCodepoint, released, composingEmitted);
        }
    }

    record State(
            Set<KeyCode> pressedKeys,
            Set<KeyCode> emittedKeys,
            List<PendingPress> deferredPresses,
            boolean altGraphDown,
            Preedit preedit) {

        /**
         * 获取PressedKeys
         *
         * @param pressedKeys pressedKeys
         * @return 处理结果
         */
        State withPressedKeys(Set<KeyCode> pressedKeys) {
            return new State(pressedKeys, emittedKeys, deferredPresses, altGraphDown, preedit);
        }

        /**
         * 获取EmittedKeys
         *
         * @param emittedKeys emittedKeys
         * @return 处理结果
         */
        State withEmittedKeys(Set<KeyCode> emittedKeys) {
            return new State(pressedKeys, emittedKeys, deferredPresses, altGraphDown, preedit);
        }

        /**
         * 获取DeferredPresses
         *
         * @param deferredPresses deferredPresses
         * @return 处理结果
         */
        State withDeferredPresses(List<PendingPress> deferredPresses) {
            return new State(pressedKeys, emittedKeys, deferredPresses, altGraphDown, preedit);
        }

        /**
         * 获取Alt图Down
         *
         * @param altGraphDown alt图Down
         * @return 处理结果
         */
        State withAltGraphDown(boolean altGraphDown) {
            return new State(pressedKeys, emittedKeys, deferredPresses, altGraphDown, preedit);
        }

        /**
         * 获取Preedit
         *
         * @param preedit 参数
         * @return 处理结果
         */
        State withPreedit(Preedit preedit) {
            return new State(pressedKeys, emittedKeys, deferredPresses, altGraphDown, preedit);
        }
    }

    sealed interface Output permits EncodeOutput, RawTextOutput {
    }

    record EncodeOutput(
            KeyCode code,
            int action,
            int ghosttyKey,
            short mods,
            short consumedMods,
            int unshiftedCodepoint,
            String utf8,
            boolean composing) implements Output {
    }

    record RawTextOutput(String text) implements Output {
    }

    record Transition(State state, List<Output> outputs, boolean redraw, boolean clearSelection) {
    }

    /**
     * 获取emitImmediate
     *
     * @param state 状态
     * @param code 代码
     * @param action 参数
     * @param ghosttyKey ghostty键
     * @param mods 参数
     * @param consumedMods consumedMods
     * @param unshiftedCodepoint unshiftedCodepoint
     * @param utf8 参数
     * @param composing 参数
     * @param clearSelection 清空Selection
     * @return 处理结果
     */
    private static Transition emitImmediate(
            State state,
            KeyCode code,
            int action,
            int ghosttyKey,
            short mods,
            short consumedMods,
            int unshiftedCodepoint,
            String utf8,
            boolean composing,
            boolean clearSelection) {
        return new Transition(
                state.withEmittedKeys(addEmitted(state.emittedKeys(), code)),
                List.of(new EncodeOutput(code, action, ghosttyKey, mods, consumedMods, unshiftedCodepoint, utf8, composing)),
                false,
                clearSelection);
    }

    /**
     * 获取dropFirstDeferred
     *
     * @param deferredPresses deferredPresses
     * @return 结果集合
     */
    private static List<PendingPress> dropFirstDeferred(List<PendingPress> deferredPresses) {
        return deferredPresses.size() == 1
                ? List.of()
                : deferredPresses.subList(1, deferredPresses.size());
    }

    /**
     * 判断是否应当EncodeImmediately
     *
     * @param mods 参数
     * @param altGrText altGr文本
     * @param macOptionText mac选项文本
     * @param windowsAltNumpad windowsAltNumpad
     * @return 是否满足条件
     */
    private static boolean shouldEncodeImmediately(short mods, boolean altGrText, boolean macOptionText, boolean windowsAltNumpad) {
        boolean hasNonShiftModifier = (mods & (ghostty_vt_h.GHOSTTY_MODS_CTRL()
                | ghostty_vt_h.GHOSTTY_MODS_ALT()
                | ghostty_vt_h.GHOSTTY_MODS_SUPER())) != 0;
        return hasNonShiftModifier && !altGrText && !macOptionText && !windowsAltNumpad;
    }

    /**
     * 获取modifiers
     *
     * @param event 事件
     * @return 处理结果
     */
    private static short modifiers(KeySnapshot event) {
        int mods = 0;
        if (event.shiftDown()) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_SHIFT();
        }
        if (event.controlDown()) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_CTRL();
        }
        if (event.altDown()) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_ALT();
        }
        if (event.metaDown()) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_SUPER();
        }
        return (short) mods;
    }

    /**
     * 获取consumedModifiers
     *
     * @param mods 参数
     * @param altGrText altGr文本
     * @param macOptionText mac选项文本
     * @return 处理结果
     */
    private static short consumedModifiers(short mods, boolean altGrText, boolean macOptionText) {
        int consumed = 0;
        if ((mods & ghostty_vt_h.GHOSTTY_MODS_SHIFT()) != 0) {
            consumed |= ghostty_vt_h.GHOSTTY_MODS_SHIFT();
        }
        if (altGrText) {
            consumed |= ghostty_vt_h.GHOSTTY_MODS_CTRL() | ghostty_vt_h.GHOSTTY_MODS_ALT();
        } else if (macOptionText && (mods & ghostty_vt_h.GHOSTTY_MODS_ALT()) != 0) {
            consumed |= ghostty_vt_h.GHOSTTY_MODS_ALT();
        }
        return (short) consumed;
    }

    /**
     * 判断是否应当IgnoreTyped文本
     *
     * @param text 文本
     * @return 是否满足条件
     */
    private static boolean shouldIgnoreTypedText(String text) {
        return text == null
                || text.isEmpty()
                || KeyEvent.CHAR_UNDEFINED.equals(text)
                || text.codePoints().allMatch(Character::isISOControl);
    }

    /**
     * 获取markDeferredReleased
     *
     * @param deferredPresses deferredPresses
     * @param code 代码
     * @return 结果集合
     */
    private static List<PendingPress> markDeferredReleased(List<PendingPress> deferredPresses, KeyCode code) {
        if (deferredPresses.isEmpty()) {
            return deferredPresses;
        }
        ArrayList<KeyInput.PendingPress> updated = new ArrayList<PendingPress>(deferredPresses.size());
        boolean changed = false;
        for (KeyInput.PendingPress pending : deferredPresses) {
            if (pending.code() == code && !pending.released()) {
                pending = pending.withReleased(true);
                changed = true;
            }
            updated.add(pending);
        }
        return changed ? updated : deferredPresses;
    }

    /**
     * 添加Emitted
     *
     * @param emittedKeys emittedKeys
     * @param code 代码
     * @return 结果集合
     */
    private static Set<KeyCode> addEmitted(Set<KeyCode> emittedKeys, KeyCode code) {
        EnumSet<KeyCode> emitted = copyKeys(emittedKeys);
        emitted.add(code);
        return Set.copyOf(emitted);
    }

    /**
     * 删除Emitted
     *
     * @param emittedKeys emittedKeys
     * @param code 代码
     * @return 结果集合
     */
    private static Set<KeyCode> removeEmitted(Set<KeyCode> emittedKeys, KeyCode code) {
        if (!emittedKeys.contains(code)) {
            return emittedKeys;
        }
        EnumSet<KeyCode> emitted = copyKeys(emittedKeys);
        emitted.remove(code);
        return Set.copyOf(emitted);
    }

    /**
     * 复制Keys
     *
     * @param keys 参数
     * @return 结果集合
     */
    private static EnumSet<KeyCode> copyKeys(Set<KeyCode> keys) {
        EnumSet<KeyCode> result = EnumSet.noneOf(KeyCode.class);
        result.addAll(keys);
        return result;
    }

    /**
     * 获取direct文本
     *
     * @param ghosttyKey ghostty键
     * @param unshiftedCodepoint unshiftedCodepoint
     * @param keypad 参数
     * @return 处理结果
     */
    private static KeyClassification directText(int ghosttyKey, int unshiftedCodepoint, boolean keypad) {
        return new KeyClassification(Bucket.PHYSICAL, ghosttyKey, unshiftedCodepoint, TextKind.DIRECT, false, keypad);
    }

    /**
     * 获取directNon文本
     *
     * @param ghosttyKey ghostty键
     * @param modifierOnly modifierOnly
     * @param keypad 参数
     * @return 处理结果
     */
    private static KeyClassification directNonText(int ghosttyKey, boolean modifierOnly, boolean keypad) {
        return new KeyClassification(Bucket.PHYSICAL, ghosttyKey, 0, TextKind.NONE, modifierOnly, keypad);
    }

    /**
     * 获取directModifier
     *
     * @param ghosttyKey ghostty键
     * @return 处理结果
     */
    private static KeyClassification directModifier(int ghosttyKey) {
        return directNonText(ghosttyKey, true, false);
    }
}

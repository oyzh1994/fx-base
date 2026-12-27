package cn.oyzh.fx.tty.ghostty;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.ArrayUtil;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.regex.MatchResult;

import cn.oyzh.fx.tty.TtyTerminalUtil;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyBuffer;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyColorRgb;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyDeviceAttributes;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyDeviceAttributesPrimary;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyDeviceAttributesSecondary;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyDeviceAttributesTertiary;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyGridRef;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyKittyGraphicsPlacementRenderInfo;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyMouseEncoderSize;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyMousePosition;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyPoint;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyPointCoordinate;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyPointValue;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyRenderStateColors;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyRenderStateCursor;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyRenderStateOverscan;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttySelection;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttySelectionBuffer;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttySelectionGestureGeometry;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttySizeReportSize;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyString;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyStyle;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyStyleColor;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyStyleColorValue;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttySurfacePosition;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalBellFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalColorSchemeFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalDesktopNotification;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalDesktopNotificationFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalDeviceAttributesFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalModeConfig;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalPwdChangedFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalProgressReport;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalProgressReportFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalRenderHoldFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalScrollViewport;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalScrollViewportValue;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalScrollbar;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalSemanticPrompt;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalSemanticPromptFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalSizeFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalTitleChangedFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalWritePtyFn;
import cn.oyzh.fx.tty.ghostty.bindings.GhosttyTerminalXtversionFn;
import cn.oyzh.fx.tty.ghostty.bindings.ghostty_vt_h;
import java.util.regex.Matcher;
import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * TerminalSession 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class TerminalSession implements AutoCloseable {

    private static final double CONTENT_INSET_LEFT_PX = TtyTerminalUtil.getTerminalContentInsetX();
    private static final int GHOSTTY_SUCCESS = 0;
    private static final int GHOSTTY_INVALID_VALUE = -2;
    private static final byte[] REPLACEMENT_GRAPHEME_BYTES = "\uFFFD".getBytes(StandardCharsets.UTF_8);
    private static final int MAX_GRAPHEME_CODEPOINTS = 16;
    private static final short GRAPHEME_CLUSTER_MODE = 2027;
    private static final short SYNCHRONIZED_OUTPUT_MODE = 2026;
    private static final int KEY_BUFFER_SIZE = 256;
    private static final int CURSOR_STYLE_BAR = 0;
    private static final int CURSOR_STYLE_UNDERLINE = 2;
    private static final int CURSOR_STYLE_BLOCK_HOLLOW = 3;
    private static final int PALETTE_SIZE = 256;
    private static final int MAX_GHOSTTY_DIMENSION = 0xFFFF;
    private static final long INITIAL_MAX_SCROLLBACK = 10_000_000;
    private static final Map<Integer, ShellState.PromptKind> PROMPT_KINDS = Map.of(
            ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_PROMPT_PRIMARY(), ShellState.PromptKind.PRIMARY,
            ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_PROMPT_RIGHT(), ShellState.PromptKind.RIGHT,
            ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_PROMPT_CONTINUATION(), ShellState.PromptKind.CONTINUATION,
            ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_PROMPT_SECONDARY(), ShellState.PromptKind.SECONDARY);
    private static final Map<Integer, Cursor> MOUSE_CURSORS = Map.ofEntries(
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_DEFAULT(), Cursor.DEFAULT),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_POINTER(), Cursor.HAND),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_TEXT(), Cursor.TEXT),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_CROSSHAIR(), Cursor.CROSSHAIR),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_WAIT(), Cursor.WAIT),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_GRAB(), Cursor.OPEN_HAND),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_GRABBING(), Cursor.CLOSED_HAND),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_MOVE(), Cursor.MOVE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_ALL_SCROLL(), Cursor.MOVE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_COL_RESIZE(), Cursor.H_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_ROW_RESIZE(), Cursor.V_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_EW_RESIZE(), Cursor.H_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_NS_RESIZE(), Cursor.V_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_N_RESIZE(), Cursor.N_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_E_RESIZE(), Cursor.E_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_S_RESIZE(), Cursor.S_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_W_RESIZE(), Cursor.W_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_NE_RESIZE(), Cursor.NE_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_NW_RESIZE(), Cursor.NW_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_SE_RESIZE(), Cursor.SE_RESIZE),
            Map.entry(ghostty_vt_h.GHOSTTY_MOUSE_SHAPE_SW_RESIZE(), Cursor.SW_RESIZE));
    private static final long KITTY_IMAGE_STORAGE_LIMIT = 128L * 1024 * 1024;
    private static final long KITTY_APC_MAX_BYTES = 65L * 1024 * 1024;
    private static final double BLOCK_CURSOR_ALPHA = 0.5;
    private static final int KITTY_BELOW_BACKGROUND_Z = Integer.MIN_VALUE / 2;
    private static final byte[] XTVERSION_BYTES = "ghosttyfx".getBytes(StandardCharsets.UTF_8);
    private static final Comparator<KittyPlacement> KITTY_PLACEMENT_ORDER = (left, right) -> {
        int z = Integer.compare(left.z(), right.z());
        return z != 0 ? z : Integer.compareUnsigned(left.imageId(), right.imageId());
    };
    private static final long SELECTION_REPEAT_INTERVAL_NS = 500_000_000L;
    private static final Allocator RENDER_STATE_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_render_state_new(allocator, out);
        }
    };
    private static final Allocator RENDER_STATE_ROW_ITERATOR_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_render_state_row_iterator_new(allocator, out);
        }
    };
    private static final Allocator RENDER_STATE_ROW_CELLS_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_render_state_row_cells_new(allocator, out);
        }
    };
    private static final Allocator KITTY_PLACEMENT_ITERATOR_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_kitty_graphics_placement_iterator_new(allocator, out);
        }
    };
    private static final Allocator KEY_ENCODER_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_key_encoder_new(allocator, out);
        }
    };
    private static final Allocator KEY_EVENT_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_key_event_new(allocator, out);
        }
    };
    private static final Allocator MOUSE_ENCODER_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_mouse_encoder_new(allocator, out);
        }
    };
    private static final Allocator MOUSE_EVENT_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_mouse_event_new(allocator, out);
        }
    };
    private static final Allocator SELECTION_GESTURE_ALLOCATOR = new Allocator() {
        @Override
        public int allocate(MemorySegment allocator, MemorySegment out) {
            return ghostty_vt_h.ghostty_selection_gesture_new(allocator, out);
        }
    };

    private final AtomicBoolean closed = new AtomicBoolean();
    private final Arena callbackArena = Arena.ofShared();
    private final MemorySegment cursorSnapshot = GhosttyRenderStateCursor.allocate(callbackArena);
    private final MemorySegment terminal;
    private final MemorySegment search;
    private final MemorySegment renderState;
    private final MemorySegment rowIterator;
    private final MemorySegment rowCells;
    private final MemorySegment linkRowIterator;
    private final MemorySegment linkRowCells;
    private final MemorySegment kittyPlacementIterator;
    private final MemorySegment keyEncoder;
    private final MemorySegment keyEvent;
    private final MemorySegment mouseEncoder;
    private final MemorySegment mouseEvent;
    private final MemorySegment selectionGesture;
    private final MemorySegment xtversionString;
    private final ArrayList<Color> builtInPalette = new ArrayList<>(PALETTE_SIZE);
    private final Map<Long, CachedKittyImage> kittyImageCache = new HashMap<>();
    private final Consumer<byte[]> terminalInput;
    private final Consumer<String> titleChanged;
    private final Consumer<String> pwdChanged;
    private final Consumer<Notification> notification;
    private final Consumer<Progress> progress;
    private final Consumer<ShellState> shellStateChanged;
    private final Runnable bell;
    private final Consumer<Boolean> renderHold;
    private Size size;
    private int physicalCellWidthPx;
    private int physicalCellHeightPx;
    private long kittyStorageGeneration;
    private CachedLinks cachedLinks;
    private boolean hyperlinksEnabled = true;
    private boolean backgroundTransparent;
    private Progress currentProgress;
    private boolean renderHeld;
    private boolean invalidGraphemeLogged;
    private boolean invalidRowCellsLogged;
    private double scrollOffsetRows;

    /**
     * 构造TerminalSession实例
     *
     * @param initialColumns initialColumns
     * @param initialRows initialRows
     * @param initialFontMetrics initial字体指标
     * @param terminalInput 终端输入
     * @param titleChanged titleChanged
     * @param pwdChanged pwdChanged
     * @param notification 参数
     * @param progress 参数
     * @param shellStateChanged Shell状态Changed
     * @param bell 参数
     * @param renderHold renderHold
     */
    TerminalSession(
            int initialColumns,
            int initialRows,
            TerminalView.FontMetrics initialFontMetrics,
            Consumer<byte[]> terminalInput,
            Consumer<String> titleChanged,
            Consumer<String> pwdChanged,
            Consumer<Notification> notification,
            Consumer<Progress> progress,
            Consumer<ShellState> shellStateChanged,
            Runnable bell,
            Consumer<Boolean> renderHold) {
        this.terminalInput = terminalInput;
        this.titleChanged = titleChanged;
        this.pwdChanged = pwdChanged;
        this.notification = notification;
        this.progress = progress;
        this.shellStateChanged = shellStateChanged;
        this.bell = bell;
        this.renderHold = renderHold;
        size = new Size(
                initialColumns,
                initialRows,
                initialColumns * initialFontMetrics.cellWidthPx(),
                initialRows * initialFontMetrics.cellHeightPx());
        physicalCellWidthPx = initialFontMetrics.cellWidthPx();
        physicalCellHeightPx = initialFontMetrics.cellHeightPx();
        xtversionString = GhosttyString.allocate(callbackArena);
        GhosttyString.ptr(xtversionString, callbackArena.allocateFrom(ValueLayout.JAVA_BYTE, XTVERSION_BYTES));
        GhosttyString.len(xtversionString, XTVERSION_BYTES.length);

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment terminalPointer = arena.allocate(ValueLayout.ADDRESS);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_new(
                            MemorySegment.NULL,
                            terminalPointer,
                            (short) initialColumns,
                            (short) initialRows),
                    "ghostty_terminal_new");
            terminal = terminalPointer.get(ValueLayout.ADDRESS, 0);
            MemorySegment searchPointer = arena.allocate(ValueLayout.ADDRESS);
            requireGhosttySuccess(ghostty_vt_h.ghostty_search_new(MemorySegment.NULL, searchPointer, terminal), "ghostty_search_new");
            search = searchPointer.get(ValueLayout.ADDRESS, 0);
            MemorySegment scrollbackLimit = arena.allocate(ValueLayout.JAVA_LONG);
            scrollbackLimit.set(ValueLayout.JAVA_LONG, 0, INITIAL_MAX_SCROLLBACK);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_SCROLLBACK_MAX_BYTES(),
                            scrollbackLimit),
                    "ghostty_terminal_set(scrollback_max_bytes)");
            MemorySegment mode = GhosttyTerminalModeConfig.allocate(arena);
            GhosttyTerminalModeConfig.mode(mode, GRAPHEME_CLUSTER_MODE);
            GhosttyTerminalModeConfig.value(mode, true);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_MODE(),
                            mode),
                    "ghostty_terminal_set(mode)");

            renderState = newAddress(arena, "ghostty_render_state_new", RENDER_STATE_ALLOCATOR);
            MemorySegment overscan = GhosttyRenderStateOverscan.allocate(arena);
            // A fractional Canvas remainder plus a fractional scroll can reveal two extra rows.
            GhosttyRenderStateOverscan.below(overscan, (short) 2);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_render_state_set(renderState, ghostty_vt_h.GHOSTTY_RENDER_STATE_OPT_OVERSCAN(), overscan),
                    "ghostty_render_state_set(overscan)");
            rowIterator = newAddress(arena, "ghostty_render_state_row_iterator_new", RENDER_STATE_ROW_ITERATOR_ALLOCATOR);
            rowCells = newAddress(arena, "ghostty_render_state_row_cells_new", RENDER_STATE_ROW_CELLS_ALLOCATOR);
            linkRowIterator = newAddress(arena, "ghostty_render_state_row_iterator_new", RENDER_STATE_ROW_ITERATOR_ALLOCATOR);
            linkRowCells = newAddress(arena, "ghostty_render_state_row_cells_new", RENDER_STATE_ROW_CELLS_ALLOCATOR);
            kittyPlacementIterator = newAddress(arena, "ghostty_kitty_graphics_placement_iterator_new", KITTY_PLACEMENT_ITERATOR_ALLOCATOR);
            keyEncoder = newAddress(arena, "ghostty_key_encoder_new", KEY_ENCODER_ALLOCATOR);
            keyEvent = newAddress(arena, "ghostty_key_event_new", KEY_EVENT_ALLOCATOR);
            mouseEncoder = newAddress(arena, "ghostty_mouse_encoder_new", MOUSE_ENCODER_ALLOCATOR);
            mouseEvent = newAddress(arena, "ghostty_mouse_event_new", MOUSE_EVENT_ALLOCATOR);
            selectionGesture = newAddress(arena, "ghostty_selection_gesture_new", SELECTION_GESTURE_ALLOCATOR);

            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_resize(
                            terminal,
                            (short) initialColumns,
                            (short) initialRows,
                            initialFontMetrics.cellWidthPx(),
                            initialFontMetrics.cellHeightPx()),
                    "ghostty_terminal_resize");
            configureKittyGraphics(arena);
            setDefaultCursorStyle(0);
            setCursorBlinking(true);
            MemorySegment palette = GhosttyColorRgb.allocateArray(PALETTE_SIZE, arena);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_get(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_DATA_COLOR_PALETTE_DEFAULT(),
                            palette),
                    "ghostty_terminal_get(color_palette_default)");
            for (int i = 0; i < PALETTE_SIZE; i++) {
                builtInPalette.add(toFxColor(GhosttyColorRgb.asSlice(palette, i)));
            }
        }
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_WRITE_PTY(),
                        GhosttyTerminalWritePtyFn.allocate(this::writePty, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_SIZE(),
                        GhosttyTerminalSizeFn.allocate(this::reportSize, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_DEVICE_ATTRIBUTES(),
                        GhosttyTerminalDeviceAttributesFn.allocate(this::reportDeviceAttributes, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_COLOR_SCHEME(),
                        GhosttyTerminalColorSchemeFn.allocate(this::reportColorScheme, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_XTVERSION(),
                        GhosttyTerminalXtversionFn.allocate(this::reportXtversion, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_TITLE_CHANGED(),
                        GhosttyTerminalTitleChangedFn.allocate(this::reportTitleChanged, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_PWD_CHANGED(),
                        GhosttyTerminalPwdChangedFn.allocate(this::reportPwdChanged, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_DESKTOP_NOTIFICATION(),
                        GhosttyTerminalDesktopNotificationFn.allocate(this::reportNotification, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_PROGRESS_REPORT(),
                        GhosttyTerminalProgressReportFn.allocate(this::reportProgress, callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_SEMANTIC_PROMPT(),
                        GhosttyTerminalSemanticPromptFn.allocate(this::reportShellState, callbackArena)),
                "ghostty_terminal_set(semantic_prompt)");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_BELL(),
                        GhosttyTerminalBellFn.allocate((_, _) -> this.bell.run(), callbackArena)),
                "ghostty_terminal_set");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_RENDER_HOLD(),
                        GhosttyTerminalRenderHoldFn.allocate(this::reportRenderHold, callbackArena)),
                "ghostty_terminal_set(render_hold)");
        updateRenderState();
    }

    /**
     * 判断是否renderHeld
     *
     * @return 是否满足条件
     */
    boolean renderHeld() {
        return renderHeld;
    }

    /**
     * 释放RenderHold
     */
    void releaseRenderHold() {
        if (!renderHeld) {
            return;
        }
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment mode = GhosttyTerminalModeConfig.allocate(arena);
            GhosttyTerminalModeConfig.mode(mode, SYNCHRONIZED_OUTPUT_MODE);
            GhosttyTerminalModeConfig.value(mode, false);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_OPT_MODE(), mode),
                    "ghostty_terminal_set(mode)");
        }
        // Setting the mode directly does not invoke the native callback.
        reportRenderHold(terminal, MemorySegment.NULL, false);
    }

    /**
     * 报告RenderHold
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param held 参数
     */
    private void reportRenderHold(MemorySegment terminal, MemorySegment userdata, boolean held) {
        try {
            renderHeld = false;
            clearLinkCache();
            updateRenderState();
            try {
                // Draw at this exact VT boundary, before later bytes can change images or links.
                renderHold.accept(held);
            } finally {
                renderHeld = held;
            }
        } catch (Throwable _) {
            // Exceptions must not escape an FFM upcall.
        }
    }

    /**
     * 应用Theme
     *
     * @param theme 参数
     */
    void applyTheme(TerminalTheme theme) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment background = toNativeColor(theme.background(), arena);
            MemorySegment foreground = toNativeColor(theme.foreground(), arena);
            MemorySegment cursor = toNativeColor(theme.cursorColor(), arena);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_COLOR_BACKGROUND(),
                            background),
                    "ghostty_terminal_set(color_background)");
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_COLOR_FOREGROUND(),
                            foreground),
                    "ghostty_terminal_set(color_foreground)");
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_COLOR_CURSOR(),
                            cursor),
                    "ghostty_terminal_set(color_cursor)");
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_COLOR_PALETTE(),
                            theme.palette().isEmpty() ? MemorySegment.NULL : nativePalette(theme, arena)),
                    "ghostty_terminal_set(color_palette)");
        }
        updateRenderState();
    }

    /**
     * 设置CursorBlinking
     *
     * @param value 值
     */
    void setCursorBlinking(boolean value) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment blink = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            blink.set(ValueLayout.JAVA_BOOLEAN, 0, value);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_DEFAULT_CURSOR_BLINK(),
                            blink),
                    "ghostty_terminal_set(default_cursor_blink)");
        }
        updateRenderState();
    }

    /**
     * 设置默认值CursorStyle
     *
     * @param shellStyle ShellStyle
     */
    void setDefaultCursorStyle(int shellStyle) {
        int nativeStyle = switch (shellStyle) {
            case 1 -> ghostty_vt_h.GHOSTTY_CURSOR_STYLE_UNDERLINE();
            case 2 -> ghostty_vt_h.GHOSTTY_CURSOR_STYLE_BAR();
            default -> ghostty_vt_h.GHOSTTY_CURSOR_STYLE_BLOCK();
        };
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment style = arena.allocate(ValueLayout.JAVA_INT);
            style.set(ValueLayout.JAVA_INT, 0, nativeStyle);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_DEFAULT_CURSOR_STYLE(),
                            style),
                    "ghostty_terminal_set(default_cursor_style)");
        }
        updateRenderState();
    }

    /**
     * 设置Scrollback最大值字节数组
     *
     * @param bytes 字节数组
     */
    void setScrollbackMaxBytes(long bytes) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment scrollbackLimit = arena.allocate(ValueLayout.JAVA_LONG);
            scrollbackLimit.set(ValueLayout.JAVA_LONG, 0, Math.max(0, bytes));
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_SCROLLBACK_MAX_BYTES(),
                            scrollbackLimit),
                    "ghostty_terminal_set(scrollback_max_bytes)");
        }
    }

    /**
     * 设置HyperlinksEnabled
     *
     * @param value 值
     */
    void setHyperlinksEnabled(boolean value) {
        this.hyperlinksEnabled = value;
    }

    /**
     * 设置BackgroundTransparent
     *
     * @param value 值
     */
    void setBackgroundTransparent(boolean value) {
        this.backgroundTransparent = value;
    }

    /**
     * 执行configureKittyGraphics处理
     *
     * @param arena 参数
     */
    private void configureKittyGraphics(Arena arena) {
        MemorySegment storageLimit = arena.allocate(ValueLayout.JAVA_LONG);
        storageLimit.set(ValueLayout.JAVA_LONG, 0, KITTY_IMAGE_STORAGE_LIMIT);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_KITTY_IMAGE_STORAGE_LIMIT(),
                        storageLimit),
                "ghostty_terminal_set(kitty_image_storage_limit)");

        MemorySegment disabled = arena.allocate(ValueLayout.JAVA_BOOLEAN);
        disabled.set(ValueLayout.JAVA_BOOLEAN, 0, false);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_KITTY_IMAGE_MEDIUM_FILE(),
                        disabled),
                "ghostty_terminal_set(kitty_image_medium_file)");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_KITTY_IMAGE_MEDIUM_TEMP_FILE(),
                        MemorySegment.NULL),
                "ghostty_terminal_set(kitty_image_medium_temp_file)");
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_KITTY_IMAGE_MEDIUM_SHARED_MEM(),
                        disabled),
                "ghostty_terminal_set(kitty_image_medium_shared_mem)");

        MemorySegment apcLimit = arena.allocate(ValueLayout.JAVA_LONG);
        apcLimit.set(ValueLayout.JAVA_LONG, 0, KITTY_APC_MAX_BYTES);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_APC_MAX_BYTES_KITTY(),
                        apcLimit),
                "ghostty_terminal_set(apc_max_bytes_kitty)");
    }

    /**
     * 恢复Kitty图片Storage限制
     */
    private void restoreKittyImageStorageLimit() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment storageLimit = arena.allocate(ValueLayout.JAVA_LONG);
            storageLimit.set(ValueLayout.JAVA_LONG, 0, KITTY_IMAGE_STORAGE_LIMIT);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_set(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_OPT_KITTY_IMAGE_STORAGE_LIMIT(),
                            storageLimit),
                    "ghostty_terminal_set(kitty_image_storage_limit)");
        }
    }

    /**
     * 写入Pty
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param data 数据
     * @param length 长度
     */
    private void writePty(MemorySegment terminal, MemorySegment userdata, MemorySegment data, long length) {
        if (length == 0) {
            return;
        }
        terminalInput.accept(data.reinterpret(length).toArray(ValueLayout.JAVA_BYTE));
    }

    /**
     * 报告大小
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param outSize out大小
     * @return 是否满足条件
     */
    private boolean reportSize(MemorySegment terminal, MemorySegment userdata, MemorySegment outSize) {
        MemorySegment sizeReport = outSize.reinterpret(GhosttySizeReportSize.sizeof());
        TerminalSession.Size currentSize = size;
        GhosttySizeReportSize.rows(sizeReport, (short) currentSize.rows());
        GhosttySizeReportSize.columns(sizeReport, (short) currentSize.columns());
        GhosttySizeReportSize.cell_width(sizeReport, physicalCellWidthPx);
        GhosttySizeReportSize.cell_height(sizeReport, physicalCellHeightPx);
        return true;
    }

    /**
     * 报告Device属性
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param outAttributes out属性
     * @return 是否满足条件
     */
    private boolean reportDeviceAttributes(MemorySegment terminal, MemorySegment userdata, MemorySegment outAttributes) {
        MemorySegment attributes = outAttributes.reinterpret(GhosttyDeviceAttributes.sizeof());
        MemorySegment primary = GhosttyDeviceAttributes.primary(attributes);
        GhosttyDeviceAttributesPrimary.conformance_level(primary, (short) ghostty_vt_h.GHOSTTY_DA_CONFORMANCE_VT220());
        GhosttyDeviceAttributesPrimary.features(primary, 0, (short) ghostty_vt_h.GHOSTTY_DA_FEATURE_COLUMNS_132());
        GhosttyDeviceAttributesPrimary.features(primary, 1, (short) ghostty_vt_h.GHOSTTY_DA_FEATURE_SELECTIVE_ERASE());
        GhosttyDeviceAttributesPrimary.features(primary, 2, (short) ghostty_vt_h.GHOSTTY_DA_FEATURE_ANSI_COLOR());
        GhosttyDeviceAttributesPrimary.num_features(primary, 3);

        MemorySegment secondary = GhosttyDeviceAttributes.secondary(attributes);
        GhosttyDeviceAttributesSecondary.device_type(secondary, (short) ghostty_vt_h.GHOSTTY_DA_DEVICE_TYPE_VT220());
        GhosttyDeviceAttributesSecondary.firmware_version(secondary, (short) 1);
        GhosttyDeviceAttributesSecondary.rom_cartridge(secondary, (short) 0);

        MemorySegment tertiary = GhosttyDeviceAttributes.tertiary(attributes);
        GhosttyDeviceAttributesTertiary.unit_id(tertiary, 0);
        return true;
    }

    /**
     * 报告颜色Scheme
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param outScheme outScheme
     * @return 是否满足条件
     */
    private boolean reportColorScheme(MemorySegment terminal, MemorySegment userdata, MemorySegment outScheme) {
        ColorScheme scheme = Platform.getPreferences().getColorScheme();
        if (scheme == null) {
            return false;
        }

        outScheme.set(
                ValueLayout.JAVA_INT,
                0,
                scheme == ColorScheme.DARK
                        ? ghostty_vt_h.GHOSTTY_COLOR_SCHEME_DARK()
                        : ghostty_vt_h.GHOSTTY_COLOR_SCHEME_LIGHT());
        return true;
    }

    /**
     * 报告Xtversion
     *
     * @param terminal 终端
     * @param userdata 参数
     * @return 处理结果
     */
    private MemorySegment reportXtversion(MemorySegment terminal, MemorySegment userdata) {
        return xtversionString;
    }

    /**
     * 报告TitleChanged
     *
     * @param terminal 终端
     * @param userdata 参数
     */
    private void reportTitleChanged(MemorySegment terminal, MemorySegment userdata) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment title = GhosttyString.allocate(arena);
            if (ghostty_vt_h.ghostty_terminal_get(
                    this.terminal,
                    ghostty_vt_h.GHOSTTY_TERMINAL_DATA_TITLE(),
                    title) == GHOSTTY_SUCCESS) {
                titleChanged.accept(toJavaString(title));
            }
        }
    }

    /**
     * 报告PwdChanged
     *
     * @param terminal 终端
     * @param userdata 参数
     */
    private void reportPwdChanged(MemorySegment terminal, MemorySegment userdata) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment pwd = GhosttyString.allocate(arena);
            if (ghostty_vt_h.ghostty_terminal_get(
                    this.terminal,
                    ghostty_vt_h.GHOSTTY_TERMINAL_DATA_PWD(),
                    pwd) == GHOSTTY_SUCCESS) {
                pwdChanged.accept(toJavaString(pwd));
            }
        }
    }

    /**
     * 报告Notification
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param notification 参数
     */
    private void reportNotification(MemorySegment terminal, MemorySegment userdata, MemorySegment notification) {
        MemorySegment value = notification.reinterpret(GhosttyTerminalDesktopNotification.sizeof());
        this.notification.accept(new Notification(
                toJavaString(GhosttyTerminalDesktopNotification.title(value)),
                toJavaString(GhosttyTerminalDesktopNotification.body(value))));
    }

    /**
     * 报告Progress
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param report 参数
     */
    private void reportProgress(MemorySegment terminal, MemorySegment userdata, MemorySegment report) {
        try {
            MemorySegment value = report.reinterpret(GhosttyTerminalProgressReport.sizeof());
            int nativeState = GhosttyTerminalProgressReport.state(value);
            Progress progress;
            if (nativeState == ghostty_vt_h.GHOSTTY_TERMINAL_PROGRESS_STATE_REMOVE()) {
                progress = null;
            } else {
                Progress.State state;
                if (nativeState == ghostty_vt_h.GHOSTTY_TERMINAL_PROGRESS_STATE_SET()
                        || nativeState == ghostty_vt_h.GHOSTTY_TERMINAL_PROGRESS_STATE_INDETERMINATE()) {
                    state = Progress.State.ACTIVE;
                } else if (nativeState == ghostty_vt_h.GHOSTTY_TERMINAL_PROGRESS_STATE_PAUSE()) {
                    state = Progress.State.PAUSED;
                } else if (nativeState == ghostty_vt_h.GHOSTTY_TERMINAL_PROGRESS_STATE_ERROR()) {
                    state = Progress.State.FAILED;
                } else {
                    return;
                }
                byte percentage = GhosttyTerminalProgressReport.progress(value);
                if (nativeState == ghostty_vt_h.GHOSTTY_TERMINAL_PROGRESS_STATE_PAUSE()
                        && percentage == -1
                        && currentProgress instanceof Progress.Determinate current) {
                    progress = new Progress.Determinate(Progress.State.PAUSED, current.percentage());
                } else if (nativeState == ghostty_vt_h.GHOSTTY_TERMINAL_PROGRESS_STATE_INDETERMINATE()
                        || percentage == -1) {
                    progress = new Progress.Indeterminate(state);
                } else if (percentage >= 0 && percentage <= 100) {
                    progress = new Progress.Determinate(state, percentage);
                } else {
                    return;
                }
            }
            currentProgress = progress;
            this.progress.accept(progress);
        } catch (Throwable _) {
            // Exceptions must not escape an FFM upcall.
        }
    }

    /**
     * 报告Shell状态
     *
     * @param terminal 终端
     * @param userdata 参数
     * @param event 事件
     */
    private void reportShellState(MemorySegment terminal, MemorySegment userdata, MemorySegment event) {
        try {
            MemorySegment value = event.reinterpret(GhosttyTerminalSemanticPrompt.sizeof());
            int kind = GhosttyTerminalSemanticPrompt.kind(value);
            if (kind == ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_PROMPT_START()) {
                ShellState.PromptKind promptKind = PROMPT_KINDS.get(GhosttyTerminalSemanticPrompt.prompt_kind(value));
                if (promptKind == null) {
                    return;
                }
                shellStateChanged.accept(new ShellState.Prompt(promptKind));
            } else if (kind == ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_INPUT_START()) {
                shellStateChanged.accept(new ShellState.InputReady());
            } else if (kind == ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_OUTPUT_START()) {
                shellStateChanged.accept(new ShellState.Running(toJavaString(GhosttyTerminalSemanticPrompt.command(value))));
            } else if (kind == ghostty_vt_h.GHOSTTY_SEMANTIC_PROMPT_COMMAND_END()) {
                shellStateChanged.accept(new ShellState.Finished(
                        GhosttyTerminalSemanticPrompt.has_exit_code(value) ? GhosttyTerminalSemanticPrompt.exit_code(value) : null,
                        toJavaString(GhosttyTerminalSemanticPrompt.error(value))));
            }
        } catch (Throwable _) {
            // Exceptions must not escape an FFM upcall.
        }
    }

    /**
     * 转换为Java字符串
     *
     * @param value 值
     * @return 结果字符串
     */
    private static String toJavaString(MemorySegment value) {
        long length = GhosttyString.len(value);
        if (length == 0) {
            return "";
        }
        MemorySegment pointer = GhosttyString.ptr(value);
        if (pointer.equals(MemorySegment.NULL)) {
            return "";
        }
        return new String(pointer.reinterpret(length).toArray(ValueLayout.JAVA_BYTE), StandardCharsets.UTF_8);
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }

        try (callbackArena) {
            ghostty_vt_h.ghostty_selection_gesture_free(selectionGesture, terminal);
            ghostty_vt_h.ghostty_mouse_event_free(mouseEvent);
            ghostty_vt_h.ghostty_mouse_encoder_free(mouseEncoder);
            ghostty_vt_h.ghostty_key_event_free(keyEvent);
            ghostty_vt_h.ghostty_key_encoder_free(keyEncoder);
            ghostty_vt_h.ghostty_render_state_row_cells_free(linkRowCells);
            ghostty_vt_h.ghostty_render_state_row_iterator_free(linkRowIterator);
            ghostty_vt_h.ghostty_render_state_row_cells_free(rowCells);
            ghostty_vt_h.ghostty_render_state_row_iterator_free(rowIterator);
            ghostty_vt_h.ghostty_kitty_graphics_placement_iterator_free(kittyPlacementIterator);
            ghostty_vt_h.ghostty_render_state_free(renderState);
            ghostty_vt_h.ghostty_search_free(search);
            ghostty_vt_h.ghostty_terminal_free(terminal);
            kittyImageCache.clear();
        }
    }

    /**
     * 获取resize
     *
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @param scaleX scaleX
     * @param scaleY scaleY
     * @return 处理结果
     */
    Size resize(
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx,
            double scaleX,
            double scaleY) {
        if (widthPx <= 0 || heightPx <= 0) {
            return null;
        }

        int cellWidthPx = Math.clamp((int) Math.round(metrics.cellWidthPx() * scaleX), 1, MAX_GHOSTTY_DIMENSION);
        int cellHeightPx = Math.clamp((int) Math.round(metrics.cellHeightPx() * scaleY), 1, MAX_GHOSTTY_DIMENSION);
        int columns = Math.clamp(
                (int) Math.floor(Math.max(0, widthPx - CONTENT_INSET_LEFT_PX - scrollbarReservedWidthPx) / metrics.cellWidthPx()),
                1,
                MAX_GHOSTTY_DIMENSION / cellWidthPx);
        int rows = Math.clamp(
                (int) Math.floor(heightPx / metrics.cellHeightPx()),
                1,
                MAX_GHOSTTY_DIMENSION / cellHeightPx);
        clearLinkCache();
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_resize(
                        terminal,
                        (short) columns,
                        (short) rows,
                        cellWidthPx,
                        cellHeightPx),
                "ghostty_terminal_resize");
        scrollOffsetRows = 0;
        size = new Size(columns, rows, columns * cellWidthPx, rows * cellHeightPx);
        physicalCellWidthPx = cellWidthPx;
        physicalCellHeightPx = cellHeightPx;
        updateRenderState();
        return size;
    }

    /**
     * 写入To终端
     *
     * @param bytes 字节数组
     */
    void writeToTerminal(byte[] bytes) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment nativeBytes = arena.allocateFrom(ValueLayout.JAVA_BYTE, bytes);
            try {
                ghostty_vt_h.ghostty_terminal_vt_write(terminal, nativeBytes, bytes.length);
            } finally {
                clearLinkCache();
            }
        }
        restoreKittyImageStorageLimit();
        updateRenderState();
    }

    /**
     * 编码Focus
     *
     * @param focused 参数
     * @return 结果集合
     */
    byte[] encodeFocus(boolean focused) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment buffer = arena.allocate(8);
            MemorySegment written = arena.allocate(ValueLayout.JAVA_LONG);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_focus_encode(
                            focused ? ghostty_vt_h.GHOSTTY_FOCUS_GAINED() : ghostty_vt_h.GHOSTTY_FOCUS_LOST(),
                            buffer,
                            buffer.byteSize(),
                            written),
                    "ghostty_focus_encode");
            int length = Math.toIntExact(written.get(ValueLayout.JAVA_LONG, 0));
            return length == 0
                    ? new byte[0]
                    : buffer.asSlice(0, length).toArray(ValueLayout.JAVA_BYTE);
        }
    }

    /**
     * 执行scrollViewportBy处理
     *
     * @param deltaRows deltaRows
     */
    void scrollViewportBy(long deltaRows) {
        scrollOffsetRows = 0;
        if (deltaRows == 0) {
            return;
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment behavior = GhosttyTerminalScrollViewport.allocate(arena);
            GhosttyTerminalScrollViewport.tag(behavior, ghostty_vt_h.GHOSTTY_TERMINAL_SCROLL_VIEWPORT_DELTA());
            GhosttyTerminalScrollViewportValue.delta(GhosttyTerminalScrollViewport.value(behavior), deltaRows);
            ghostty_vt_h.ghostty_terminal_scroll_viewport(terminal, behavior);
        }
        updateRenderState();
    }

    /**
     * 执行scrollViewportTo处理
     *
     * @param row 行
     */
    void scrollViewportTo(long row) {
        scrollOffsetRows = 0;
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment behavior = GhosttyTerminalScrollViewport.allocate(arena);
            GhosttyTerminalScrollViewport.tag(behavior, ghostty_vt_h.GHOSTTY_TERMINAL_SCROLL_VIEWPORT_ROW());
            GhosttyTerminalScrollViewportValue.row(GhosttyTerminalScrollViewport.value(behavior), row);
            ghostty_vt_h.ghostty_terminal_scroll_viewport(terminal, behavior);
        }
        updateRenderState();
    }

    /**
     * 将scrollViewport转换为Bottom
     */
    void scrollViewportToBottom() {
        scrollOffsetRows = 0;
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment behavior = GhosttyTerminalScrollViewport.allocate(arena);
            GhosttyTerminalScrollViewport.tag(behavior, ghostty_vt_h.GHOSTTY_TERMINAL_SCROLL_VIEWPORT_BOTTOM());
            ghostty_vt_h.ghostty_terminal_scroll_viewport(terminal, behavior);
        }
        updateRenderState();
    }

    /**
     * 判断是否鼠标TrackingEnabled
     *
     * @return 是否满足条件
     */
    boolean mouseTrackingEnabled() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment mouseTracking = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            return ghostty_vt_h.ghostty_terminal_get(
                    terminal,
                    ghostty_vt_h.GHOSTTY_TERMINAL_DATA_MOUSE_TRACKING(),
                    mouseTracking) == GHOSTTY_SUCCESS && mouseTracking.get(ValueLayout.JAVA_BOOLEAN, 0);
        }
    }

    /**
     * 获取鼠标Cursor
     *
     * @return 处理结果
     */
    Cursor mouseCursor() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment shape = arena.allocate(ValueLayout.JAVA_INT);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_MOUSE_SHAPE(), shape),
                    "ghostty_terminal_get(mouse_shape)");
            return MOUSE_CURSORS.getOrDefault(shape.get(ValueLayout.JAVA_INT, 0), Cursor.TEXT);
        }
    }

    /**
     * 执行scrollViewportSmoothlyBy处理
     *
     * @param deltaRows deltaRows
     */
    void scrollViewportSmoothlyBy(double deltaRows) {
        if (!Double.isFinite(deltaRows) || deltaRows == 0) {
            return;
        }
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment scrollbar = GhosttyTerminalScrollbar.allocate(arena);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(), scrollbar),
                    "ghostty_terminal_get(scrollbar)");
            long offset = GhosttyTerminalScrollbar.offset(scrollbar);
            double target = Math.clamp(offset + scrollOffsetRows + deltaRows,
                    0.0, Math.max(0, GhosttyTerminalScrollbar.total(scrollbar) - GhosttyTerminalScrollbar.len(scrollbar)));
            long row = (long) Math.floor(target);
            scrollOffsetRows = target - row;
            if (row != offset) {
                MemorySegment behavior = GhosttyTerminalScrollViewport.allocate(arena);
                GhosttyTerminalScrollViewport.tag(behavior, ghostty_vt_h.GHOSTTY_TERMINAL_SCROLL_VIEWPORT_ROW());
                GhosttyTerminalScrollViewportValue.row(GhosttyTerminalScrollViewport.value(behavior), row);
                ghostty_vt_h.ghostty_terminal_scroll_viewport(terminal, behavior);
            }
        }
        updateRenderState();
    }

    /**
     * 判断是否alternateScreenActive
     *
     * @return 是否满足条件
     */
    boolean alternateScreenActive() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment activeScreen = arena.allocate(ValueLayout.JAVA_INT);
            return ghostty_vt_h.ghostty_terminal_get(
                    terminal,
                    ghostty_vt_h.GHOSTTY_TERMINAL_DATA_ACTIVE_SCREEN(),
                    activeScreen) == GHOSTTY_SUCCESS
                    && activeScreen.get(ValueLayout.JAVA_INT, 0) == ghostty_vt_h.GHOSTTY_TERMINAL_SCREEN_ALTERNATE();
        }
    }

    /**
     * 编码鼠标Press
     *
     * @param button 参数
     * @param x 参数
     * @param y 参数
     * @param mods 参数
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @param anyButtonPressed anyButtonPressed
     * @return 结果集合
     */
    byte[] encodeMousePress(
            MouseButton button,
            double x,
            double y,
            short mods,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx,
            boolean anyButtonPressed) {
        refreshMouseEncoder(anyButtonPressed, widthPx, heightPx, metrics, scrollbarReservedWidthPx);
        return encodeMouseButton(ghostty_vt_h.GHOSTTY_MOUSE_ACTION_PRESS(), button.ghosttyButton(), x, y + scrollOffsetRows * metrics.cellHeightPx(), mods);
    }

    /**
     * 编码鼠标Release
     *
     * @param button 参数
     * @param x 参数
     * @param y 参数
     * @param mods 参数
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @param anyButtonPressed anyButtonPressed
     * @return 结果集合
     */
    byte[] encodeMouseRelease(
            MouseButton button,
            double x,
            double y,
            short mods,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx,
            boolean anyButtonPressed) {
        refreshMouseEncoder(anyButtonPressed, widthPx, heightPx, metrics, scrollbarReservedWidthPx);
        return encodeMouseButton(ghostty_vt_h.GHOSTTY_MOUSE_ACTION_RELEASE(), button.ghosttyButton(), x, y + scrollOffsetRows * metrics.cellHeightPx(), mods);
    }

    /**
     * 编码鼠标Motion
     *
     * @param button 参数
     * @param x 参数
     * @param y 参数
     * @param mods 参数
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @param anyButtonPressed anyButtonPressed
     * @return 结果集合
     */
    byte[] encodeMouseMotion(
            MouseButton button,
            double x,
            double y,
            short mods,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx,
            boolean anyButtonPressed) {
        refreshMouseEncoder(anyButtonPressed, widthPx, heightPx, metrics, scrollbarReservedWidthPx);
        return encodeMouseButton(ghostty_vt_h.GHOSTTY_MOUSE_ACTION_MOTION(), button.ghosttyButton(), x, y + scrollOffsetRows * metrics.cellHeightPx(), mods);
    }

    /**
     * 编码鼠标Scroll
     *
     * @param x 参数
     * @param y 参数
     * @param lineDelta 行Delta
     * @param mods 参数
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @return 结果集合
     */
    byte[] encodeMouseScroll(
            double x,
            double y,
            int lineDelta,
            short mods,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx) {
        int button = lineDelta > 0
                ? ghostty_vt_h.GHOSTTY_MOUSE_BUTTON_FOUR()
                : ghostty_vt_h.GHOSTTY_MOUSE_BUTTON_FIVE();
        int count = Math.abs(lineDelta);
        byte[][] chunks = new byte[count * 2][];
        int chunkCount = 0;
        int totalLength = 0;
        refreshMouseEncoder(false, widthPx, heightPx, metrics, scrollbarReservedWidthPx);
        double mouseY = y + scrollOffsetRows * metrics.cellHeightPx();
        for (int i = 0; i < count; i++) {
            byte[] press = encodeMouseButton(
                    ghostty_vt_h.GHOSTTY_MOUSE_ACTION_PRESS(),
                    button,
                    x,
                    mouseY,
                    mods);
            if (ArrayUtil.isNotEmpty(press)) {
                chunks[chunkCount++] = press;
                totalLength += press.length;
            }

            byte[] release = encodeMouseButton(
                    ghostty_vt_h.GHOSTTY_MOUSE_ACTION_RELEASE(),
                    button,
                    x,
                    mouseY,
                    mods);
            if (ArrayUtil.isNotEmpty(release)) {
                chunks[chunkCount++] = release;
                totalLength += release.length;
            }
        }
        if (totalLength == 0) {
            return new byte[0];
        }

        byte[] bytes = new byte[totalLength];
        int offset = 0;
        for (int i = 0; i < chunkCount; i++) {
            byte[] chunk = chunks[i];
            System.arraycopy(chunk, 0, bytes, offset, chunk.length);
            offset += chunk.length;
        }
        return bytes;
    }

    /**
     * 获取viewport行数量
     *
     * @param fallback 参数
     * @param cellHeightPx 单元格高度Px
     * @param heightPx 高度Px
     * @return 处理结果
     */
    int viewportRowCount(int fallback, int cellHeightPx, double heightPx) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment rows = arena.allocate(ValueLayout.JAVA_SHORT);
            if (ghostty_vt_h.ghostty_terminal_get(
                    terminal,
                    ghostty_vt_h.GHOSTTY_TERMINAL_DATA_ROWS(),
                    rows) != GHOSTTY_SUCCESS) {
                return Math.max(1, fallback > 0 ? fallback : (int) Math.floor(heightPx / cellHeightPx));
            }
            return Math.max(1, Short.toUnsignedInt(rows.get(ValueLayout.JAVA_SHORT, 0)));
        }
    }

    /**
     * 获取scrollbar信息
     *
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @param minScrollbarHeightPx 最小值Scrollbar高度Px
     * @return 处理结果
     */
    ScrollbarInfo scrollbarInfo(double widthPx, double heightPx, double scrollbarReservedWidthPx, double minScrollbarHeightPx) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment scrollbar = GhosttyTerminalScrollbar.allocate(arena);
            if (ghostty_vt_h.ghostty_terminal_get(
                    terminal,
                    ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(),
                    scrollbar) != GHOSTTY_SUCCESS) {
                return null;
            }

            long total = GhosttyTerminalScrollbar.total(scrollbar);
            long visible = GhosttyTerminalScrollbar.len(scrollbar);
            if (visible <= 0) {
                return null;
            }

            long scrollableRows = Math.max(0, total - visible);
            double thumbHeight = scrollableRows == 0
                    ? 0
                    : Math.max(minScrollbarHeightPx, heightPx * ((double) visible / total));
            double thumbY = scrollableRows == 0
                    ? 0
                    : (heightPx - thumbHeight) * ((GhosttyTerminalScrollbar.offset(scrollbar) + scrollOffsetRows) / scrollableRows);
            return new ScrollbarInfo(
                    total,
                    visible,
                    GhosttyTerminalScrollbar.offset(scrollbar),
                    Math.max(0, widthPx - scrollbarReservedWidthPx),
                    Math.max(0, heightPx),
                    thumbY,
                    thumbHeight);
        }
    }

    /**
     * 获取prompt行Before
     *
     * @param row 行
     * @return 处理结果
     */
    int promptRowBefore(long row) {
        int rows = totalRowCount();
        if (rows <= 0 || row <= 0) {
            return -1;
        }

        try (Arena arena = Arena.ofConfined()) {
            for (int currentRow = Math.toIntExact(Math.min(row - 1, rows - 1L)); currentRow >= 0; currentRow--) {
                if (rowSemanticPrompt(currentRow, arena) == ghostty_vt_h.GHOSTTY_ROW_SEMANTIC_PROMPT()) {
                    return currentRow;
                }
            }
            return -1;
        }
    }

    /**
     * 获取prompt行After
     *
     * @param row 行
     * @return 处理结果
     */
    int promptRowAfter(long row) {
        int rows = totalRowCount();
        if (rows <= 0 || row >= rows - 1L) {
            return -1;
        }

        try (Arena arena = Arena.ofConfined()) {
            for (int currentRow = Math.toIntExact(Math.max(0, row + 1)); currentRow < rows; currentRow++) {
                if (rowSemanticPrompt(currentRow, arena) == ghostty_vt_h.GHOSTTY_ROW_SEMANTIC_PROMPT()) {
                    return currentRow;
                }
            }
            return -1;
        }
    }

    /**
     * 判断是否为Prompt行
     *
     * @param row 行
     * @return 是否满足条件
     */
    boolean isPromptRow(long row) {
        int rows = totalRowCount();
        if (row < 0 || row >= rows) {
            return false;
        }

        try (Arena arena = Arena.ofConfined()) {
            return rowSemanticPrompt(Math.toIntExact(row), arena) == ghostty_vt_h.GHOSTTY_ROW_SEMANTIC_PROMPT();
        }
    }

    /**
     * 判断是否包含Selection
     *
     * @return 是否满足条件
     */
    boolean hasSelection() {
        try (Arena arena = Arena.ofConfined()) {
            return !activeSelection(arena).equals(MemorySegment.NULL);
        }
    }

    /**
     * 清空Selection
     *
     * @return 是否满足条件
     */
    boolean clearSelection() {
        if (!hasSelection()) {
            return false;
        }

        setActiveSelection(MemorySegment.NULL);
        updateRenderState();
        return true;
    }

    /**
     * 查询All
     *
     * @return 是否满足条件
     */
    boolean selectAll() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment selection = GhosttySelection.allocate(arena);
            int result = ghostty_vt_h.ghostty_terminal_select_all(terminal, selection);
            if (result == ghostty_vt_h.GHOSTTY_NO_VALUE()) {
                setActiveSelection(MemorySegment.NULL);
                updateRenderState();
                return false;
            }

            requireGhosttySuccess(result, "ghostty_terminal_select_all");
            setActiveSelection(selection);
        }
        updateRenderState();
        return true;
    }

    /**
     * 判断是否adjustSelection
     *
     * @param adjustment 参数
     * @return 是否满足条件
     */
    boolean adjustSelection(int adjustment) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment selection = activeSelection(arena);
            if (selection.equals(MemorySegment.NULL)) {
                return false;
            }

            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_terminal_selection_adjust(terminal, selection, adjustment),
                    "ghostty_terminal_selection_adjust");
            setActiveSelection(selection);
        }
        updateRenderState();
        return true;
    }

    /**
     * 获取selectionFocus
     *
     * @return 处理结果
     */
    Selection.ScreenPoint selectionFocus() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment selection = activeSelection(arena);
            if (selection.equals(MemorySegment.NULL)) {
                return null;
            }

            return screenPoint(GhosttySelection.end(selection), arena);
        }
    }

    /**
     * 获取selected文本
     *
     * @return 结果字符串
     */
    String selectedText() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment selection = activeSelection(arena);
            if (selection.equals(MemorySegment.NULL)) {
                return "";
            }
            MemorySegment formatterPointer = arena.allocate(ValueLayout.ADDRESS);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_formatter_terminal_new(MemorySegment.NULL, formatterPointer, terminal),
                    "ghostty_formatter_terminal_new");
            MemorySegment formatter = formatterPointer.get(ValueLayout.ADDRESS, 0);
            try {
                MemorySegment unwrap = arena.allocate(ValueLayout.JAVA_BOOLEAN);
                unwrap.set(ValueLayout.JAVA_BOOLEAN, 0, true);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_formatter_set(formatter, ghostty_vt_h.GHOSTTY_FORMATTER_OPT_UNWRAP(), unwrap),
                        "ghostty_formatter_set(unwrap)");
                MemorySegment trim = arena.allocate(ValueLayout.JAVA_BOOLEAN);
                trim.set(ValueLayout.JAVA_BOOLEAN, 0, true);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_formatter_set(formatter, ghostty_vt_h.GHOSTTY_FORMATTER_OPT_TRIM(), trim),
                        "ghostty_formatter_set(trim)");
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_formatter_set(formatter, ghostty_vt_h.GHOSTTY_FORMATTER_OPT_SELECTION(), selection),
                        "ghostty_formatter_set(selection)");

                MemorySegment outputPointer = arena.allocate(ValueLayout.ADDRESS);
                MemorySegment outputLength = arena.allocate(ValueLayout.JAVA_LONG);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_formatter_format_alloc(formatter, MemorySegment.NULL, outputPointer, outputLength),
                        "ghostty_formatter_format_alloc");
                long length = outputLength.get(ValueLayout.JAVA_LONG, 0);
                if (length == 0) {
                    return "";
                }

                MemorySegment output = outputPointer.get(ValueLayout.ADDRESS, 0);
                try {
                    return new String(output.reinterpret(length).toArray(ValueLayout.JAVA_BYTE), StandardCharsets.UTF_8);
                } finally {
                    ghostty_vt_h.ghostty_free(MemorySegment.NULL, output, length);
                }
            } finally {
                ghostty_vt_h.ghostty_formatter_free(formatter);
            }
        }
    }

    /**
     * 判断是否selectionGesturePress
     *
     * @param hit 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @return 是否满足条件
     */
    boolean selectionGesturePress(
            CellHit hit,
            double x,
            double y,
            TerminalView.FontMetrics metrics) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment event = selectionGestureEvent(arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_TYPE_PRESS());
            try {
                MemorySegment ref = gridRef(hit.screenPoint(), arena);
                if (ref == null) {
                    return false;
                }

                setSelectionGestureRef(event, ref);
                setSelectionGesturePosition(event, arena, x, y);
                setSelectionGestureDouble(event, arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_REPEAT_DISTANCE(), metrics.cellWidthPx());
                setSelectionGestureLong(event, arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_TIME_NS(), SelectionGestureClock.now());
                setSelectionGestureLong(event, arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_REPEAT_INTERVAL_NS(), SELECTION_REPEAT_INTERVAL_NS);
                return applySelectionGestureEvent(arena, event, true);
            } finally {
                ghostty_vt_h.ghostty_selection_gesture_event_free(event);
            }
        }
    }

    /**
     * 判断是否selectionGestureDrag
     *
     * @param hit 参数
     * @param x 参数
     * @param y 参数
     * @param rectangle 参数
     * @param metrics 指标
     * @param heightPx 高度Px
     * @return 是否满足条件
     */
    boolean selectionGestureDrag(
            CellHit hit,
            double x,
            double y,
            boolean rectangle,
            TerminalView.FontMetrics metrics,
            double heightPx) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment event = selectionGestureEvent(arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_TYPE_DRAG());
            try {
                MemorySegment ref = gridRef(hit.screenPoint(), arena);
                if (ref == null) {
                    return false;
                }

                setSelectionGestureRef(event, ref);
                setSelectionGesturePosition(event, arena, x, y);
                setSelectionGestureBoolean(event, arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_RECTANGLE(), rectangle);
                setSelectionGestureGeometry(event, arena, metrics, heightPx);
                return applySelectionGestureEvent(arena, event, false);
            } finally {
                ghostty_vt_h.ghostty_selection_gesture_event_free(event);
            }
        }
    }

    /**
     * 判断是否selectionGestureAutoscrollTick
     *
     * @param hit 参数
     * @param x 参数
     * @param y 参数
     * @param rectangle 参数
     * @param metrics 指标
     * @param heightPx 高度Px
     * @return 是否满足条件
     */
    boolean selectionGestureAutoscrollTick(
            CellHit hit,
            double x,
            double y,
            boolean rectangle,
            TerminalView.FontMetrics metrics,
            double heightPx) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment event = selectionGestureEvent(arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_TYPE_AUTOSCROLL_TICK());
            try {
                int viewportY = hit.viewportY();
                MemorySegment scrollbar = GhosttyTerminalScrollbar.allocate(arena);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(), scrollbar),
                        "ghostty_terminal_get(scrollbar)");
                TerminalSession.SelectionAutoscroll direction = selectionGestureAutoscroll();
                long offset = GhosttyTerminalScrollbar.offset(scrollbar);
                long bottom = GhosttyTerminalScrollbar.total(scrollbar) - GhosttyTerminalScrollbar.len(scrollbar);
                if (scrollOffsetRows != 0) {
                    if ((direction == SelectionAutoscroll.UP && offset == 0)
                            || (direction == SelectionAutoscroll.DOWN && offset + 1 >= bottom)) {
                        // The native tick scrolls before resolving the endpoint. At a boundary the grid snaps to whole rows.
                        scrollOffsetRows = 0;
                        viewportY = Math.min(viewportY, size.rows() - 1);
                    }
                }
                // A downward tick removes one available row before resolving the endpoint.
                long nextOffset = direction == SelectionAutoscroll.DOWN ? Math.min(offset + 1, bottom) : offset;
                viewportY = Math.min(viewportY, Math.toIntExact(GhosttyTerminalScrollbar.total(scrollbar) - nextOffset - 1));
                MemorySegment viewport = GhosttyPointCoordinate.allocate(arena);
                GhosttyPointCoordinate.x(viewport, (short) hit.viewportX());
                GhosttyPointCoordinate.y(viewport, viewportY);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_selection_gesture_event_set(
                                event,
                                ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_VIEWPORT(),
                                viewport),
                        "ghostty_selection_gesture_event_set(viewport)");
                setSelectionGesturePosition(event, arena, x, y);
                setSelectionGestureBoolean(event, arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_RECTANGLE(), rectangle);
                setSelectionGestureGeometry(event, arena, metrics, heightPx);
                return applySelectionGestureEvent(arena, event, false);
            } finally {
                ghostty_vt_h.ghostty_selection_gesture_event_free(event);
            }
        }
    }

    /**
     * 执行selectionGestureRelease处理
     *
     * @param hit 参数
     */
    void selectionGestureRelease(CellHit hit) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment event = selectionGestureEvent(arena, ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_TYPE_RELEASE());
            try {
                if (hit != null) {
                    MemorySegment ref = gridRef(hit.screenPoint(), arena);
                    if (ref != null) {
                        setSelectionGestureRef(event, ref);
                    }
                }
                applySelectionGestureEvent(arena, event, false);
            } finally {
                ghostty_vt_h.ghostty_selection_gesture_event_free(event);
            }
        }
    }

    /**
     * 重置SelectionGesture
     */
    void resetSelectionGesture() {
        ghostty_vt_h.ghostty_selection_gesture_reset(selectionGesture, terminal);
    }

    /**
     * 判断是否selectionGestureDragged
     *
     * @return 是否满足条件
     */
    boolean selectionGestureDragged() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment dragged = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_selection_gesture_get(
                            selectionGesture,
                            terminal,
                            ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_DATA_DRAGGED(),
                            dragged),
                    "ghostty_selection_gesture_get(dragged)");
            return dragged.get(ValueLayout.JAVA_BOOLEAN, 0);
        }
    }

    /**
     * 获取selectionGestureClick数量
     *
     * @return 处理结果
     */
    int selectionGestureClickCount() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment clickCount = arena.allocate(ValueLayout.JAVA_BYTE);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_selection_gesture_get(
                            selectionGesture,
                            terminal,
                            ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_DATA_CLICK_COUNT(),
                            clickCount),
                    "ghostty_selection_gesture_get(click_count)");
            return Byte.toUnsignedInt(clickCount.get(ValueLayout.JAVA_BYTE, 0));
        }
    }

    /**
     * 获取selectionGestureAutoscroll
     *
     * @return 处理结果
     */
    SelectionAutoscroll selectionGestureAutoscroll() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment autoscroll = arena.allocate(ValueLayout.JAVA_INT);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_selection_gesture_get(
                            selectionGesture,
                            terminal,
                            ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_DATA_AUTOSCROLL(),
                            autoscroll),
                    "ghostty_selection_gesture_get(autoscroll)");
            int value = autoscroll.get(ValueLayout.JAVA_INT, 0);
            if (value == ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_AUTOSCROLL_UP()) {
                return SelectionAutoscroll.UP;
            }
            if (value == ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_AUTOSCROLL_DOWN()) {
                return SelectionAutoscroll.DOWN;
            }
            return SelectionAutoscroll.NONE;
        }
    }

    /**
     * 设置SearchNeedle
     *
     * @param query 查询
     */
    void setSearchNeedle(String query) {
        try (Arena arena = Arena.ofConfined()) {
            byte[] bytes = query.getBytes(StandardCharsets.UTF_8);
            MemorySegment needle = GhosttyString.allocate(arena);
            GhosttyString.ptr(needle, ArrayUtil.isEmpty(bytes) ? MemorySegment.NULL : arena.allocateFrom(ValueLayout.JAVA_BYTE, bytes));
            GhosttyString.len(needle, bytes.length);
            requireGhosttySuccess(ghostty_vt_h.ghostty_search_set(search, ghostty_vt_h.GHOSTTY_SEARCH_OPT_NEEDLE(), needle), "ghostty_search_set(needle)");
        }
    }

    /**
     * 执行advanceSearch处理
     *
     * @param budgetNs budgetNs
     */
    void advanceSearch(long budgetNs) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment status = arena.allocate(ValueLayout.JAVA_INT);
            long start = System.nanoTime();
            do {
                requireGhosttySuccess(ghostty_vt_h.ghostty_search_tick(search, status), "ghostty_search_tick");
                int value = status.get(ValueLayout.JAVA_INT, 0);
                if (value == ghostty_vt_h.GHOSTTY_SEARCH_STATUS_COMPLETE()) {
                    break;
                }
                if (value == ghostty_vt_h.GHOSTTY_SEARCH_STATUS_FEED_REQUIRED()) {
                    requireGhosttySuccess(ghostty_vt_h.ghostty_search_feed(search), "ghostty_search_feed");
                }
            } while (System.nanoTime() - start < budgetNs);
        }
    }

    /**
     * 查询SearchMatch
     *
     * @param next 下一个
     * @return 是否满足条件
     */
    boolean selectSearchMatch(boolean next) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment scrollbar = GhosttyTerminalScrollbar.allocate(arena);
            requireGhosttySuccess(ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(), scrollbar), "ghostty_terminal_get(scrollbar)");
            long previousOffset = GhosttyTerminalScrollbar.offset(scrollbar);
            int result = next
                    ? ghostty_vt_h.ghostty_search_select_next(search)
                    : ghostty_vt_h.ghostty_search_select_prev(search);
            if (result == ghostty_vt_h.GHOSTTY_NO_VALUE()) {
                return false;
            }
            requireGhosttySuccess(result, "ghostty_search_set(select)");
            requireGhosttySuccess(ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(), scrollbar), "ghostty_terminal_get(scrollbar)");
            if (GhosttyTerminalScrollbar.offset(scrollbar) != previousOffset) {
                scrollOffsetRows = 0;
                updateRenderState();
            }
            return true;
        }
    }

    /**
     * 搜索快照
     *
     * @return 处理结果
     */
    SearchSnapshot searchSnapshot() {
        requireGhosttySuccess(ghostty_vt_h.ghostty_search_feed(search), "ghostty_search_feed");
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment total = arena.allocate(ValueLayout.JAVA_LONG);
            requireGhosttySuccess(ghostty_vt_h.ghostty_search_get(search, ghostty_vt_h.GHOSTTY_SEARCH_DATA_TOTAL_MATCHES(), total), "ghostty_search_get(total_matches)");
            MemorySegment index = arena.allocate(ValueLayout.JAVA_LONG);
            int selectedIndex = ghostty_vt_h.ghostty_search_get(search, ghostty_vt_h.GHOSTTY_SEARCH_DATA_SELECTED_INDEX(), index);
            if (selectedIndex != ghostty_vt_h.GHOSTTY_NO_VALUE()) {
                requireGhosttySuccess(selectedIndex, "ghostty_search_get(selected_index)");
            }
            int selected = selectedIndex == GHOSTTY_SUCCESS ? Math.toIntExact(index.get(ValueLayout.JAVA_LONG, 0)) : -1;
            Selection selectedMatch = Selection.empty();
            if (selected >= 0) {
                MemorySegment match = GhosttySelection.allocate(arena);
                requireGhosttySuccess(ghostty_vt_h.ghostty_search_get(search, ghostty_vt_h.GHOSTTY_SEARCH_DATA_SELECTED_MATCH(), match), "ghostty_search_get(selected_match)");
                selectedMatch = searchSelection(match, arena);
            }
            ArrayList<Selection> matches = searchMatches(ghostty_vt_h.GHOSTTY_SEARCH_DATA_VIEWPORT_MATCHES(), arena);
            // Give the selected match priority where highlights overlap.
            int highlightedMatch = matches.indexOf(selectedMatch);
            if (highlightedMatch >= 0) {
                matches.remove(highlightedMatch);
                matches.addFirst(selectedMatch);
                highlightedMatch = 0;
            }
            ArrayList<Integer> markerRows = new ArrayList<Integer>();
            for (Selection match : searchMatches(ghostty_vt_h.GHOSTTY_SEARCH_DATA_MATCHES(), arena)) {
                if (!match.isEmpty()) {
                    markerRows.add(match.normalized().from().y());
                }
            }
            MemorySegment status = arena.allocate(ValueLayout.JAVA_INT);
            requireGhosttySuccess(ghostty_vt_h.ghostty_search_get(search, ghostty_vt_h.GHOSTTY_SEARCH_DATA_STATUS(), status), "ghostty_search_get(status)");
            return new SearchSnapshot(SearchResult.append(SearchResult.empty(), matches, columnCount(), markerRows),
                    highlightedMatch, selected,
                    Math.toIntExact(total.get(ValueLayout.JAVA_LONG, 0)),
                    status.get(ValueLayout.JAVA_INT, 0) == ghostty_vt_h.GHOSTTY_SEARCH_STATUS_COMPLETE());
        }
    }

    /**
     * 搜索Matches
     *
     * @param data 数据
     * @param arena 参数
     * @return 结果集合
     */
    private ArrayList<Selection> searchMatches(int data, Arena arena) {
        MemorySegment buffer = GhosttySelectionBuffer.allocate(arena);
        int capacityResult = ghostty_vt_h.ghostty_search_get(search, data, buffer);
        if (capacityResult != ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
            requireGhosttySuccess(capacityResult, "ghostty_search_get(matches capacity)");
        }
        long capacity = GhosttySelectionBuffer.len(buffer);
        MemorySegment storage = GhosttySelection.allocateArray(capacity, arena);
        GhosttySelectionBuffer.ptr(buffer, storage);
        GhosttySelectionBuffer.cap(buffer, capacity);
        requireGhosttySuccess(ghostty_vt_h.ghostty_search_get(search, data, buffer), "ghostty_search_get(matches)");
        ArrayList<Selection> matches = new ArrayList<Selection>();
        for (int i = 0; i < GhosttySelectionBuffer.len(buffer); i++) {
            Selection match = searchSelection(storage.asSlice(i * GhosttySelection.sizeof(), GhosttySelection.sizeof()), arena);
            if (!match.isEmpty()) {
                matches.add(match);
            }
        }
        return matches;
    }

    /**
     * 搜索Selection
     *
     * @param match 参数
     * @param arena 参数
     * @return 处理结果
     */
    private Selection searchSelection(MemorySegment match, Arena arena) {
        Selection.ScreenPoint from = screenPoint(GhosttySelection.start(match), arena);
        Selection.ScreenPoint to = screenPoint(GhosttySelection.end(match), arena);
        return from == null || to == null ? Selection.empty() : Selection.linear(from, to);
    }

    record SearchSnapshot(SearchResult result, int highlightedMatch, int selectedIndex, int totalMatches, boolean complete) {
        /**
         * 获取empty
         *
         * @return 处理结果
         */
        static SearchSnapshot empty() {
            return new SearchSnapshot(SearchResult.empty(), -1, -1, 0, true);
        }
    }

    /**
     * 获取linkMatcher位置
     *
     * @param point 点
     * @param linkMatchers linkMatchers
     * @return 处理结果
     */
    MatchedLinkMatcher linkMatcherAt(Selection.ScreenPoint point, List<TerminalLinkMatcher> linkMatchers) {
        if (linkMatchers.isEmpty()) {
            return null;
        }

        TerminalSession.LogicalLine line = logicalLine(point);
        if (line.text().isEmpty()) {
            return null;
        }

        for (int i = 0; i < linkMatchers.size(); i++) {
            TerminalLinkMatcher linkMatcher = linkMatchers.get(i);
            Matcher matcher = linkMatcher.pattern().matcher(line.text());
            while (matcher.find()) {
                Selection selection = line.selection(matcher.start(), matcher.end());
                if (!selection.isEmpty() && contains(selection, point)) {
                    return new MatchedLinkMatcher(i, linkMatcher, matcher.toMatchResult(), selection);
                }
            }
        }
        return null;
    }

    /**
     * 获取linkMatcherSelections
     *
     * @param linkMatchers linkMatchers
     * @param startRow start行
     * @param endRow end行
     * @param arena 参数
     * @return 结果集合
     */
    private List<Selection> linkMatcherSelections(
            List<TerminalLinkMatcher> linkMatchers,
            int startRow,
            int endRow,
            Arena arena) {
        if (linkMatchers.isEmpty()) {
            return List.of();
        }

        int rows = totalRowCount();
        if (rows <= 0) {
            return List.of();
        }

        startRow = Math.clamp(startRow, 0, rows - 1);
        endRow = Math.clamp(endRow, startRow, rows - 1);

        ArrayList<Selection> selections = new ArrayList<Selection>();
        for (TerminalSession.LogicalLine line : renderStateLogicalLines(startRow, endRow, arena)) {
            if (line.text().isEmpty()) {
                continue;
            }

            for (TerminalLinkMatcher linkMatcher : linkMatchers) {
                Matcher matcher = linkMatcher.pattern().matcher(line.text());
                while (matcher.find()) {
                    Selection selection = line.selection(matcher.start(), matcher.end());
                    if (!selection.isEmpty()) {
                        selections.add(selection);
                    }
                }
            }
        }
        return selections;
    }

    /**
     * 获取render状态LogicalLines
     *
     * @param viewportTop viewportTop
     * @param endRow end行
     * @param arena 参数
     * @return 结果集合
     */
    private List<LogicalLine> renderStateLogicalLines(int viewportTop, int endRow, Arena arena) {
        MemorySegment rowCellsPointer = arena.allocate(ValueLayout.ADDRESS);
        rowCellsPointer.set(ValueLayout.ADDRESS, 0, linkRowCells);
        MemorySegment rawRow = arena.allocate(ValueLayout.JAVA_LONG);
        MemorySegment wrap = arena.allocate(ValueLayout.JAVA_BOOLEAN);
        MemorySegment wrapContinuation = arena.allocate(ValueLayout.JAVA_BOOLEAN);
        MemorySegment rawCell = arena.allocate(ValueLayout.JAVA_LONG);
        MemorySegment wide = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment graphemeBuffer = GhosttyBuffer.allocate(arena);
        int graphemeBytesCapacity = MAX_GRAPHEME_CODEPOINTS * 4;
        MemorySegment graphemeBytes = arena.allocate(graphemeBytesCapacity);
        int[] pendingEmptyColumns = new int[Math.max(0, columnCount())];
        ArrayList<TerminalSession.LogicalLine> lines = new ArrayList<LogicalLine>();
        StringBuilder text = new StringBuilder();
        ArrayList<Selection.ScreenPoint> points = new ArrayList<Selection.ScreenPoint>();
        int lineStartRow = viewportTop;
        boolean lineStartsOutsideViewport = false;
        boolean lineOpen = false;
        int viewportRow = 0;

        while (viewportTop + viewportRow <= endRow
                && ghostty_vt_h.ghostty_render_state_row_iterator_next(linkRowIterator)) {
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_render_state_row_get(
                            linkRowIterator,
                            ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_DATA_RAW(),
                            rawRow),
                    "ghostty_render_state_row_get(raw)");
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_row_get(
                            rawRow.get(ValueLayout.JAVA_LONG, 0),
                            ghostty_vt_h.GHOSTTY_ROW_DATA_WRAP(),
                            wrap),
                    "ghostty_row_get(wrap)");
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_row_get(
                            rawRow.get(ValueLayout.JAVA_LONG, 0),
                            ghostty_vt_h.GHOSTTY_ROW_DATA_WRAP_CONTINUATION(),
                            wrapContinuation),
                    "ghostty_row_get(wrap_continuation)");

            if (!lineOpen) {
                lineStartRow = viewportTop + viewportRow;
                lineStartsOutsideViewport = viewportRow == 0
                        && wrapContinuation.get(ValueLayout.JAVA_BOOLEAN, 0);
                lineOpen = true;
            }
            if (!lineStartsOutsideViewport) {
                int cellsResult = ghostty_vt_h.ghostty_render_state_row_get(
                        linkRowIterator,
                        ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_DATA_CELLS(),
                        rowCellsPointer);
                if (cellsResult == GHOSTTY_INVALID_VALUE) {
                    logInvalidRowCells("cells");
                } else {
                    requireGhosttySuccess(cellsResult, "ghostty_render_state_row_get(cells)");
                    int pendingEmptyCount = 0;
                    int column = 0;
                    while (ghostty_vt_h.ghostty_render_state_row_cells_next(linkRowCells)) {
                        GhosttyBuffer.ptr(graphemeBuffer, graphemeBytes);
                        GhosttyBuffer.cap(graphemeBuffer, graphemeBytesCapacity);
                        GhosttyBuffer.len(graphemeBuffer, 0);
                        int graphemeResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                linkRowCells,
                                ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_GRAPHEMES_UTF8(),
                                graphemeBuffer);
                        if (graphemeResult == ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
                            graphemeBytesCapacity = Math.toIntExact(GhosttyBuffer.len(graphemeBuffer));
                            graphemeBytes = arena.allocate(graphemeBytesCapacity);
                            GhosttyBuffer.ptr(graphemeBuffer, graphemeBytes);
                            GhosttyBuffer.cap(graphemeBuffer, graphemeBytesCapacity);
                            GhosttyBuffer.len(graphemeBuffer, 0);
                            graphemeResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                    linkRowCells,
                                    ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_GRAPHEMES_UTF8(),
                                    graphemeBuffer);
                        }
                        if (graphemeResult == GHOSTTY_INVALID_VALUE) {
                            degradeInvalidGrapheme(graphemeBuffer, graphemeBytes, graphemeBytesCapacity);
                        } else {
                            requireGhosttySuccess(graphemeResult, "ghostty_render_state_row_cells_get(graphemes_utf8)");
                        }

                        int graphemeByteLength = Math.toIntExact(GhosttyBuffer.len(graphemeBuffer));
                        if (graphemeByteLength == 0) {
                            int rawResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                    linkRowCells,
                                    ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_RAW(),
                                    rawCell);
                            if (rawResult == GHOSTTY_INVALID_VALUE) {
                                logInvalidRowCells("raw");
                                break;
                            }
                            requireGhosttySuccess(rawResult, "ghostty_render_state_row_cells_get(raw)");
                            requireGhosttySuccess(
                                    ghostty_vt_h.ghostty_cell_get(
                                            rawCell.get(ValueLayout.JAVA_LONG, 0),
                                            ghostty_vt_h.GHOSTTY_CELL_DATA_WIDE(),
                                            wide),
                                    "ghostty_cell_get(wide)");
                            if (wide.get(ValueLayout.JAVA_INT, 0) != ghostty_vt_h.GHOSTTY_CELL_WIDE_SPACER_TAIL()) {
                                // 缩放/字体变更时原生网格列数可能短暂大于快照的columnCount()，按需扩容避免越界
                                if (pendingEmptyCount == pendingEmptyColumns.length) {
                                    pendingEmptyColumns = Arrays.copyOf(pendingEmptyColumns, Math.max(16, pendingEmptyCount * 2));
                                }
                                pendingEmptyColumns[pendingEmptyCount++] = column;
                            }
                        } else {
                            int row = viewportTop + viewportRow;
                            for (int i = 0; i < pendingEmptyCount; i++) {
                                text.append(' ');
                                points.add(new Selection.ScreenPoint(pendingEmptyColumns[i], row));
                            }
                            pendingEmptyCount = 0;
                            Selection.ScreenPoint point = new Selection.ScreenPoint(column, row);
                            for (int offset = 0; offset < graphemeByteLength;) {
                                int firstByte = Byte.toUnsignedInt(graphemeBytes.get(ValueLayout.JAVA_BYTE, offset));
                                int byteCount = firstByte < 0x80 ? 1 : firstByte < 0xE0 ? 2 : firstByte < 0xF0 ? 3 : 4;
                                int codePoint = switch (byteCount) {
                                    case 1 ->
                                        firstByte;
                                    case 2 ->
                                        firstByte & 0x1F;
                                    case 3 ->
                                        firstByte & 0x0F;
                                    case 4 ->
                                        firstByte & 0x07;
                                    default ->
                                        throw new AssertionError();
                                };
                                for (int i = 1; i < byteCount; i++) {
                                    codePoint = codePoint << 6
                                            | Byte.toUnsignedInt(graphemeBytes.get(ValueLayout.JAVA_BYTE, offset + i)) & 0x3F;
                                }
                                int start = text.length();
                                text.appendCodePoint(Character.isValidCodePoint(codePoint) ? codePoint : 0xFFFD);
                                for (int i = start; i < text.length(); i++) {
                                    points.add(point);
                                }
                                offset += byteCount;
                            }
                        }
                        column++;
                    }
                }
            }

            viewportRow++;
            if (!wrap.get(ValueLayout.JAVA_BOOLEAN, 0)) {
                lines.add(lineStartsOutsideViewport
                        ? logicalLine(new Selection.ScreenPoint(0, lineStartRow))
                        : new LogicalLine(text.toString(), List.copyOf(points)));
                text = new StringBuilder();
                points = new ArrayList<>();
                lineOpen = false;
            }
        }
        if (lineOpen) {
            lines.add(logicalLine(new Selection.ScreenPoint(0, lineStartRow)));
        }
        return lines;
    }

    /**
     * 获取linkMatcher结果
     *
     * @param linkMatchers linkMatchers
     * @param viewportTop viewportTop
     * @param viewportBottom viewportBottom
     * @return 处理结果
     */
    private SearchResult linkMatcherResult(
            List<TerminalLinkMatcher> linkMatchers,
            int viewportTop,
            int viewportBottom) {
        if (linkMatchers.isEmpty()) {
            clearLinkCache();
            return SearchResult.empty();
        }

        TerminalSession.CachedLinks result = cachedLinks;
        if (result != null
                && result.viewportTop() == viewportTop
                && result.viewportBottom() == viewportBottom) {
            return result.result();
        }
        return rebuildLinkMatcherResult(linkMatchers, viewportTop, viewportBottom);
    }

    /**
     * 获取rebuildLinkMatcher结果
     *
     * @param linkMatchers linkMatchers
     * @param viewportTop viewportTop
     * @param viewportBottom viewportBottom
     * @return 处理结果
     */
    private SearchResult rebuildLinkMatcherResult(
            List<TerminalLinkMatcher> linkMatchers,
            int viewportTop,
            int viewportBottom) {
        int columns = columnCount();
        ArrayList<Selection> visibleSelections = new ArrayList<Selection>();
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment rowIteratorPointer = arena.allocate(ValueLayout.ADDRESS);
            rowIteratorPointer.set(ValueLayout.ADDRESS, 0, linkRowIterator);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_render_state_get(
                            renderState,
                            ghostty_vt_h.GHOSTTY_RENDER_STATE_DATA_ROW_ITERATOR(),
                            rowIteratorPointer),
                    "ghostty_render_state_get(row_iterator)");
            for (Selection selection : linkMatcherSelections(linkMatchers, viewportTop, viewportBottom, arena)) {
                Selection normalized = selection.normalized();
                if (normalized.to().y() < viewportTop || normalized.from().y() > viewportBottom) {
                    continue;
                }
                int fromRow = Math.max(viewportTop, normalized.from().y());
                int toRow = Math.min(viewportBottom, normalized.to().y());
                visibleSelections.add(Selection.linear(
                        new Selection.ScreenPoint(
                                fromRow == normalized.from().y() ? normalized.from().x() : 0,
                                fromRow),
                        new Selection.ScreenPoint(
                                toRow == normalized.to().y() ? normalized.to().x() : Math.max(0, columns - 1),
                                toRow)));
            }
        }
        TerminalSession.CachedLinks result = new CachedLinks(
                viewportTop,
                viewportBottom,
                SearchResult.append(
                        SearchResult.empty(),
                        visibleSelections,
                        columns));
        cachedLinks = result;
        return result.result();
    }

    /**
     * 清空Link缓存
     */
    void clearLinkCache() {
        cachedLinks = null;
    }

    /**
     * 获取列数量
     *
     * @return 处理结果
     */
    int columnCount() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment cols = arena.allocate(ValueLayout.JAVA_SHORT);
            if (ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_COLS(), cols) != GHOSTTY_SUCCESS) {
                return 0;
            }
            return Short.toUnsignedInt(cols.get(ValueLayout.JAVA_SHORT, 0));
        }
    }

    /**
     * 获取总数行数量
     *
     * @return 处理结果
     */
    int totalRowCount() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment rows = arena.allocate(ValueLayout.JAVA_LONG);
            if (ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_TOTAL_ROWS(), rows) != GHOSTTY_SUCCESS) {
                return 0;
            }
            return Math.toIntExact(rows.get(ValueLayout.JAVA_LONG, 0));
        }
    }

    /**
     * 获取hitTest
     *
     * @param x 参数
     * @param y 参数
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @return 处理结果
     */
    CellHit hitTest(
            double x,
            double y,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx) {
        return hitTest(x, y, widthPx, heightPx, metrics, scrollbarReservedWidthPx, false);
    }

    /**
     * 获取clampedHitTest
     *
     * @param x 参数
     * @param y 参数
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @return 处理结果
     */
    CellHit clampedHitTest(
            double x,
            double y,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx) {
        return hitTest(x, y, widthPx, heightPx, metrics, scrollbarReservedWidthPx, true);
    }

    /**
     * 获取hitTest
     *
     * @param x 参数
     * @param y 参数
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @param clamp 参数
     * @return 处理结果
     */
    private CellHit hitTest(
            double x,
            double y,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx,
            boolean clamp) {
        double contentWidth = Math.max(0, widthPx - CONTENT_INSET_LEFT_PX - scrollbarReservedWidthPx);
        if (contentWidth <= 0 || heightPx <= 0) {
            return null;
        }
        if (!clamp && (x < CONTENT_INSET_LEFT_PX || y < 0
                || x >= CONTENT_INSET_LEFT_PX + contentWidth || y >= heightPx)) {
            return null;
        }

        double localX = x - CONTENT_INSET_LEFT_PX;
        double hitX = clamp ? Math.clamp(localX, 0.0, Math.max(0.0, contentWidth - 1.0)) : localX;
        double hitY = (clamp ? Math.clamp(y, 0.0, Math.max(0.0, heightPx - 1.0)) : y)
                + scrollOffsetRows * metrics.cellHeightPx();
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment point = GhosttyPoint.allocate(arena);
            GhosttyPoint.tag(point, ghostty_vt_h.GHOSTTY_POINT_TAG_VIEWPORT());
            MemorySegment coordinate = GhosttyPointCoordinate.allocate(arena);
            GhosttyPointCoordinate.x(coordinate, (short) Math.clamp((int) Math.floor(hitX / metrics.cellWidthPx()), 0, Math.max(0, columnCount() - 1)));
            int viewportY = Math.max(0, (int) Math.floor(hitY / metrics.cellHeightPx()));
            if (clamp) {
                MemorySegment scrollbar = GhosttyTerminalScrollbar.allocate(arena);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(), scrollbar),
                        "ghostty_terminal_get(scrollbar)");
                viewportY = Math.min(viewportY, Math.toIntExact(GhosttyTerminalScrollbar.total(scrollbar) - GhosttyTerminalScrollbar.offset(scrollbar) - 1));
            }
            GhosttyPointCoordinate.y(coordinate, viewportY);
            GhosttyPointValue.coordinate(GhosttyPoint.value(point), coordinate);

            MemorySegment gridRef = GhosttyGridRef.allocate(arena);
            if (ghostty_vt_h.ghostty_terminal_grid_ref(terminal, point, gridRef) != GHOSTTY_SUCCESS) {
                return null;
            }

            MemorySegment screenCoordinate = GhosttyPointCoordinate.allocate(arena);
            if (ghostty_vt_h.ghostty_terminal_point_from_grid_ref(
                    terminal,
                    gridRef,
                    ghostty_vt_h.GHOSTTY_POINT_TAG_SCREEN(),
                    screenCoordinate) != GHOSTTY_SUCCESS) {
                return null;
            }

            MemorySegment cell = arena.allocate(ValueLayout.JAVA_LONG);
            if (ghostty_vt_h.ghostty_grid_ref_cell(gridRef, cell) != GHOSTTY_SUCCESS) {
                return null;
            }

            MemorySegment hasText = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_cell_get(cell.get(ValueLayout.JAVA_LONG, 0), ghostty_vt_h.GHOSTTY_CELL_DATA_HAS_TEXT(), hasText),
                    "ghostty_cell_get(has_text)");
            String hyperlinkUri = hyperlinkUri(gridRef, arena);
            return new CellHit(
                    new Selection.ScreenPoint(
                            Short.toUnsignedInt(GhosttyPointCoordinate.x(screenCoordinate)),
                            GhosttyPointCoordinate.y(screenCoordinate)),
                    Short.toUnsignedInt(GhosttyPointCoordinate.x(coordinate)),
                    GhosttyPointCoordinate.y(coordinate),
                    hitX % metrics.cellWidthPx(),
                    hasText.get(ValueLayout.JAVA_BOOLEAN, 0),
                    hyperlinkUri);
        }
    }

    /**
     * 获取logical行
     *
     * @param point 点
     * @return 处理结果
     */
    LogicalLine logicalLine(Selection.ScreenPoint point) {
        int columns = columnCount();
        int rows = totalRowCount();
        if (columns <= 0 || rows <= 0 || point.y() >= rows) {
            return LogicalLine.empty();
        }

        try (Arena arena = Arena.ofConfined()) {
            Selection.ScreenPoint current = point;
            while (current.y() > 0 && rowWrapContinuation(current, arena)) {
                current = new Selection.ScreenPoint(current.x(), current.y() - 1);
            }

            int startRow = current.y();
            int endRow = current.y();
            while (endRow + 1 < rows && rowWrap(new Selection.ScreenPoint(columns - 1, endRow), arena)) {
                endRow++;
            }

            StringBuilder text = new StringBuilder();
            ArrayList<Selection.ScreenPoint> points = new ArrayList<Selection.ScreenPoint>();
            for (int row = startRow; row <= endRow; row++) {
                appendLogicalLineRow(text, points, row, columns, arena);
            }
            return new LogicalLine(text.toString(), List.copyOf(points));
        }
    }

    /**
     * 获取hyperlinkSelection
     *
     * @param point 点
     * @param uri URI
     * @return 处理结果
     */
    Selection hyperlinkSelection(Selection.ScreenPoint point, String uri) {
        if (uri.isEmpty()) {
            return Selection.empty();
        }

        int columns = columnCount();
        if (columns <= 0) {
            return Selection.empty();
        }

        try (Arena arena = Arena.ofConfined()) {
            if (!uri.equals(cellHyperlink(point, arena))) {
                return Selection.empty();
            }

            Selection.ScreenPoint start = point;
            while (true) {
                Selection.ScreenPoint previous = previous(start, columns);
                if (previous.equals(start) || !isSoftWrappedBoundary(previous, start, columns, arena) || !uri.equals(cellHyperlink(previous, arena))) {
                    break;
                }
                start = previous;
            }

            Selection.ScreenPoint end = point;
            while (true) {
                Selection.ScreenPoint next = next(end, columns);
                if (next.equals(end) || !isSoftWrappedBoundary(end, next, columns, arena) || !uri.equals(cellHyperlink(next, arena))) {
                    break;
                }
                end = next;
            }

            return Selection.linear(start, end);
        }
    }

    /**
     * 读取模式
     *
     * @param mode 模式
     * @return 是否满足条件
     */
    boolean readMode(short mode) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment config = GhosttyTerminalModeConfig.allocate(arena);
            GhosttyTerminalModeConfig.mode(config, mode);
            return ghostty_vt_h.ghostty_terminal_get(
                            terminal,
                            ghostty_vt_h.GHOSTTY_TERMINAL_DATA_MODE(),
                            config) == GHOSTTY_SUCCESS
                    && GhosttyTerminalModeConfig.value(config);
        }
    }

    /**
     * 编码
     *
     * @param output 输出
     * @param macOptionAsAlt mac选项AsAlt
     * @return 结果集合
     */
    byte[] encode(KeyInput.EncodeOutput output, boolean macOptionAsAlt) {
        refreshKeyEncoder(macOptionAsAlt);
        try (Arena arena = Arena.ofConfined()) {
            ghostty_vt_h.ghostty_key_event_set_action(keyEvent, output.action());
            ghostty_vt_h.ghostty_key_event_set_key(keyEvent, output.ghosttyKey());
            ghostty_vt_h.ghostty_key_event_set_mods(keyEvent, output.mods());
            ghostty_vt_h.ghostty_key_event_set_consumed_mods(keyEvent, output.consumedMods());
            ghostty_vt_h.ghostty_key_event_set_unshifted_codepoint(keyEvent, output.unshiftedCodepoint());
            ghostty_vt_h.ghostty_key_event_set_composing(keyEvent, output.composing());

            MemorySegment utf8String = GhosttyString.allocate(arena);
            if (!output.utf8().isEmpty()) {
                byte[] utf8 = output.utf8().getBytes(StandardCharsets.UTF_8);
                GhosttyString.ptr(utf8String, arena.allocateFrom(ValueLayout.JAVA_BYTE, utf8));
                GhosttyString.len(utf8String, utf8.length);
            }
            ghostty_vt_h.ghostty_key_event_set_utf8(keyEvent, utf8String);
            try {
                return encodeKeyEvent(arena);
            } finally {
                // libghostty-vt borrows the UTF-8 buffer until the event's text is cleared.
                ghostty_vt_h.ghostty_key_event_set_utf8(keyEvent, GhosttyString.allocate(arena));
            }
        }
    }

    /**
     * 编码KeyEvent
     *
     * @param arena arena
     * @return 结果集合
     */
    private byte[] encodeKeyEvent(Arena arena) {
        MemorySegment written = arena.allocate(ValueLayout.JAVA_LONG);
        MemorySegment buffer = arena.allocate(KEY_BUFFER_SIZE);
        int result = ghostty_vt_h.ghostty_key_encoder_encode(
                keyEncoder,
                keyEvent,
                buffer,
                buffer.byteSize(),
                written);
        if (result == ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
            long required = written.get(ValueLayout.JAVA_LONG, 0);
            buffer = arena.allocate(required);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_key_encoder_encode(
                            keyEncoder,
                            keyEvent,
                            buffer,
                            buffer.byteSize(),
                            written),
                    "ghostty_key_encoder_encode");
        } else {
            requireGhosttySuccess(result, "ghostty_key_encoder_encode");
        }

        int length = Math.toIntExact(written.get(ValueLayout.JAVA_LONG, 0));
        if (length == 0) {
            return new byte[0];
        }
        return buffer.asSlice(0, length).toArray(ValueLayout.JAVA_BYTE);
    }

    /**
     * 编码Paste
     *
     * @param text 文本
     * @param bracketed 参数
     * @return 结果集合
     */
    byte[] encodePaste(String text, boolean bracketed) {
        byte[] input = text.getBytes(StandardCharsets.UTF_8);
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment data = arena.allocateFrom(ValueLayout.JAVA_BYTE, input);
            MemorySegment written = arena.allocate(ValueLayout.JAVA_LONG);
            int result = ghostty_vt_h.ghostty_paste_encode(
                    data,
                    input.length,
                    bracketed,
                    MemorySegment.NULL,
                    0,
                    written);
            if (result != GHOSTTY_SUCCESS && result != ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
                requireGhosttySuccess(result, "ghostty_paste_encode");
            }

            MemorySegment buffer = arena.allocate(Math.max(1, written.get(ValueLayout.JAVA_LONG, 0)));
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_paste_encode(
                            data,
                            input.length,
                            bracketed,
                            buffer,
                            buffer.byteSize(),
                            written),
                    "ghostty_paste_encode");
            int length = Math.toIntExact(written.get(ValueLayout.JAVA_LONG, 0));
            return buffer.asSlice(0, length).toArray(ValueLayout.JAVA_BYTE);
        }
    }

    /**
     * 获取kittyPlacements
     *
     * @param arena 参数
     * @param canvasWidth canvas宽度
     * @param canvasHeight canvas高度
     * @param metrics 指标
     * @return 结果集合
     */
    private ArrayList<KittyPlacement> kittyPlacements(
            Arena arena,
            double canvasWidth,
            double canvasHeight,
            TerminalView.FontMetrics metrics) {
        ArrayList<TerminalSession.KittyPlacement> placements = new ArrayList<KittyPlacement>();
        MemorySegment graphicsPointer = arena.allocate(ValueLayout.ADDRESS);
        if (ghostty_vt_h.ghostty_terminal_get(
                terminal,
                ghostty_vt_h.GHOSTTY_TERMINAL_DATA_KITTY_GRAPHICS(),
                graphicsPointer) != GHOSTTY_SUCCESS) {
            kittyImageCache.clear();
            kittyStorageGeneration = 0;
            return placements;
        }
        MemorySegment graphics = graphicsPointer.get(ValueLayout.ADDRESS, 0);
        if (graphics.equals(MemorySegment.NULL)) {
            kittyImageCache.clear();
            kittyStorageGeneration = 0;
            return placements;
        }

        MemorySegment storageGenerationValue = arena.allocate(ValueLayout.JAVA_LONG);
        if (ghostty_vt_h.ghostty_kitty_graphics_get(
                graphics,
                ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_DATA_GENERATION(),
                storageGenerationValue) != GHOSTTY_SUCCESS) {
            return placements;
        }
        long storageGeneration = storageGenerationValue.get(ValueLayout.JAVA_LONG, 0);

        MemorySegment iteratorPointer = arena.allocate(ValueLayout.ADDRESS);
        iteratorPointer.set(ValueLayout.ADDRESS, 0, kittyPlacementIterator);
        if (ghostty_vt_h.ghostty_kitty_graphics_get(
                graphics,
                ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_DATA_PLACEMENT_ITERATOR(),
                iteratorPointer) != GHOSTTY_SUCCESS) {
            return placements;
        }

        MemorySegment placementKeys = arena.allocate(MemoryLayout.sequenceLayout(4, ValueLayout.JAVA_INT));
        placementKeys.setAtIndex(ValueLayout.JAVA_INT, 0, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_PLACEMENT_DATA_IMAGE_ID());
        placementKeys.setAtIndex(ValueLayout.JAVA_INT, 1, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_PLACEMENT_DATA_X_OFFSET());
        placementKeys.setAtIndex(ValueLayout.JAVA_INT, 2, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_PLACEMENT_DATA_Y_OFFSET());
        placementKeys.setAtIndex(ValueLayout.JAVA_INT, 3, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_PLACEMENT_DATA_Z());
        MemorySegment imageIdValue = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment xOffsetValue = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment yOffsetValue = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment zValue = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment placementValues = arena.allocate(MemoryLayout.sequenceLayout(4, ValueLayout.ADDRESS));
        placementValues.setAtIndex(ValueLayout.ADDRESS, 0, imageIdValue);
        placementValues.setAtIndex(ValueLayout.ADDRESS, 1, xOffsetValue);
        placementValues.setAtIndex(ValueLayout.ADDRESS, 2, yOffsetValue);
        placementValues.setAtIndex(ValueLayout.ADDRESS, 3, zValue);

        MemorySegment imageKeys = arena.allocate(MemoryLayout.sequenceLayout(5, ValueLayout.JAVA_INT));
        imageKeys.setAtIndex(ValueLayout.JAVA_INT, 0, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_IMAGE_DATA_WIDTH());
        imageKeys.setAtIndex(ValueLayout.JAVA_INT, 1, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_IMAGE_DATA_HEIGHT());
        imageKeys.setAtIndex(ValueLayout.JAVA_INT, 2, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_IMAGE_DATA_FORMAT());
        imageKeys.setAtIndex(ValueLayout.JAVA_INT, 3, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_IMAGE_DATA_GENERATION());
        imageKeys.setAtIndex(ValueLayout.JAVA_INT, 4, ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_IMAGE_DATA_PIXELS());
        MemorySegment imageWidthValue = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment imageHeightValue = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment imageFormatValue = arena.allocate(ValueLayout.JAVA_INT);
        MemorySegment imageGenerationValue = arena.allocate(ValueLayout.JAVA_LONG);
        MemorySegment imagePixelsValue = GhosttyString.allocate(arena);
        MemorySegment imageValues = arena.allocate(MemoryLayout.sequenceLayout(5, ValueLayout.ADDRESS));
        imageValues.setAtIndex(ValueLayout.ADDRESS, 0, imageWidthValue);
        imageValues.setAtIndex(ValueLayout.ADDRESS, 1, imageHeightValue);
        imageValues.setAtIndex(ValueLayout.ADDRESS, 2, imageFormatValue);
        imageValues.setAtIndex(ValueLayout.ADDRESS, 3, imageGenerationValue);
        imageValues.setAtIndex(ValueLayout.ADDRESS, 4, imagePixelsValue);

        MemorySegment renderInfo = GhosttyKittyGraphicsPlacementRenderInfo.allocate(arena);
        while (ghostty_vt_h.ghostty_kitty_graphics_placement_next(kittyPlacementIterator)) {
            if (ghostty_vt_h.ghostty_kitty_graphics_placement_get_multi(
                    kittyPlacementIterator,
                    4,
                    placementKeys,
                    placementValues,
                    MemorySegment.NULL) != GHOSTTY_SUCCESS) {
                continue;
            }
            int imageId = imageIdValue.get(ValueLayout.JAVA_INT, 0);
            MemorySegment image = ghostty_vt_h.ghostty_kitty_graphics_image(graphics, imageId);
            if (image.equals(MemorySegment.NULL)) {
                continue;
            }

            GhosttyKittyGraphicsPlacementRenderInfo.size(renderInfo, GhosttyKittyGraphicsPlacementRenderInfo.sizeof());
            if (ghostty_vt_h.ghostty_kitty_graphics_placement_render_info(
                    kittyPlacementIterator,
                    image,
                    terminal,
                    renderInfo) != GHOSTTY_SUCCESS) {
                continue;
            }
            if (!GhosttyKittyGraphicsPlacementRenderInfo.viewport_visible(renderInfo)) {
                // Ghostty c320 resolves offscreen pinned/relative origins here; invalid origins have row 0.
                // Recheck on native updates: offscreen coordinates aren't guaranteed by the C API.
                int column = GhosttyKittyGraphicsPlacementRenderInfo.viewport_col(renderInfo);
                int row = GhosttyKittyGraphicsPlacementRenderInfo.viewport_row(renderInfo);
                if (row < size.rows() || row >= size.rows() + 2
                        || column >= size.columns()
                        || column + Integer.toUnsignedLong(GhosttyKittyGraphicsPlacementRenderInfo.grid_cols(renderInfo)) <= 0) {
                    continue;
                }
            }

            if (ghostty_vt_h.ghostty_kitty_graphics_image_get_multi(
                    image,
                    5,
                    imageKeys,
                    imageValues,
                    MemorySegment.NULL) != GHOSTTY_SUCCESS) {
                continue;
            }
            long imageGeneration = imageGenerationValue.get(ValueLayout.JAVA_LONG, 0);
            TerminalSession.CachedKittyImage cachedImage = kittyImageCache.get(imageGeneration);
            if (cachedImage == null) {
                Image copiedImage = copyKittyImage(
                        imageWidthValue.get(ValueLayout.JAVA_INT, 0),
                        imageHeightValue.get(ValueLayout.JAVA_INT, 0),
                        imageFormatValue.get(ValueLayout.JAVA_INT, 0),
                        GhosttyString.ptr(imagePixelsValue),
                        GhosttyString.len(imagePixelsValue));
                if (copiedImage == null) {
                    continue;
                }
                cachedImage = new CachedKittyImage(imageId, copiedImage);
                kittyImageCache.put(imageGeneration, cachedImage);
            }

            long sourceX = Integer.toUnsignedLong(GhosttyKittyGraphicsPlacementRenderInfo.source_x(renderInfo));
            long sourceY = Integer.toUnsignedLong(GhosttyKittyGraphicsPlacementRenderInfo.source_y(renderInfo));
            long sourceWidth = Integer.toUnsignedLong(GhosttyKittyGraphicsPlacementRenderInfo.source_width(renderInfo));
            long sourceHeight = Integer.toUnsignedLong(GhosttyKittyGraphicsPlacementRenderInfo.source_height(renderInfo));
            long destinationWidthPx = Integer.toUnsignedLong(GhosttyKittyGraphicsPlacementRenderInfo.pixel_width(renderInfo));
            long destinationHeightPx = Integer.toUnsignedLong(GhosttyKittyGraphicsPlacementRenderInfo.pixel_height(renderInfo));
            if (sourceWidth == 0 || sourceHeight == 0 || destinationWidthPx == 0 || destinationHeightPx == 0) {
                continue;
            }
            double terminalScaleX = physicalCellWidthPx / (double) metrics.cellWidthPx();
            double terminalScaleY = physicalCellHeightPx / (double) metrics.cellHeightPx();
            double destinationX = GhosttyKittyGraphicsPlacementRenderInfo.viewport_col(renderInfo) * metrics.cellWidthPx()
                    + Integer.toUnsignedLong(xOffsetValue.get(ValueLayout.JAVA_INT, 0)) / terminalScaleX;
            double destinationY = GhosttyKittyGraphicsPlacementRenderInfo.viewport_row(renderInfo) * metrics.cellHeightPx()
                    + Integer.toUnsignedLong(yOffsetValue.get(ValueLayout.JAVA_INT, 0)) / terminalScaleY
                    - scrollOffsetRows * metrics.cellHeightPx();
            double destinationWidth = destinationWidthPx / terminalScaleX;
            double destinationHeight = destinationHeightPx / terminalScaleY;
            if (destinationX >= canvasWidth
                    || destinationY >= canvasHeight
                    || destinationX + destinationWidth <= 0
                    || destinationY + destinationHeight <= 0) {
                continue;
            }
            placements.add(new KittyPlacement(
                    imageId,
                    zValue.get(ValueLayout.JAVA_INT, 0),
                    sourceX,
                    sourceY,
                    sourceWidth,
                    sourceHeight,
                    destinationX,
                    destinationY,
                    destinationWidth,
                    destinationHeight,
                    cachedImage.image()));
        }

        if (storageGeneration != kittyStorageGeneration) {
            kittyImageCache.entrySet().removeIf(entry -> {
                MemorySegment image = ghostty_vt_h.ghostty_kitty_graphics_image(graphics, entry.getValue().imageId());
                if (image.equals(MemorySegment.NULL)
                        || ghostty_vt_h.ghostty_kitty_graphics_image_get(
                                image,
                                ghostty_vt_h.GHOSTTY_KITTY_GRAPHICS_IMAGE_DATA_GENERATION(),
                                imageGenerationValue) != GHOSTTY_SUCCESS) {
                    return true;
                }
                return imageGenerationValue.get(ValueLayout.JAVA_LONG, 0) != entry.getKey();
            });
            kittyStorageGeneration = storageGeneration;
        }
        placements.sort(KITTY_PLACEMENT_ORDER);
        return placements;
    }

    /**
     * 复制Kitty图片
     *
     * @param widthValue 宽度值
     * @param heightValue 高度值
     * @param format 格式
     * @param data 数据
     * @param dataLength 数据长度
     * @return 处理结果
     */
    private static Image copyKittyImage(int widthValue, int heightValue, int format, MemorySegment data, long dataLength) {
        long width = Integer.toUnsignedLong(widthValue);
        long height = Integer.toUnsignedLong(heightValue);
        int bytesPerPixel = format == ghostty_vt_h.GHOSTTY_KITTY_IMAGE_FORMAT_RGB()
                ? 3
                : format == ghostty_vt_h.GHOSTTY_KITTY_IMAGE_FORMAT_RGBA() ? 4 : 0;
        if (width == 0
                || height == 0
                || width > Integer.MAX_VALUE
                || height > Integer.MAX_VALUE
                || bytesPerPixel == 0
                || dataLength < 0
                || data.equals(MemorySegment.NULL)) {
            return null;
        }

        final long expectedLength;
        try {
            expectedLength = Math.multiplyExact(Math.multiplyExact(width, height), bytesPerPixel);
        } catch (ArithmeticException _) {
            return null;
        }
        if (dataLength != expectedLength || expectedLength > Integer.MAX_VALUE) {
            return null;
        }

        int pixelWidth = (int) width;
        int pixelHeight = (int) height;
        byte[] source = data.reinterpret(dataLength).toArray(ValueLayout.JAVA_BYTE);
        WritableImage image = new WritableImage(pixelWidth, pixelHeight);
        if (bytesPerPixel == 3) {
            image.getPixelWriter().setPixels(
                    0,
                    0,
                    pixelWidth,
                    pixelHeight,
                    PixelFormat.getByteRgbInstance(),
                    source,
                    0,
                    Math.multiplyExact(pixelWidth, 3));
            return image;
        }

        byte[] bgra = new byte[source.length];
        for (int i = 0; i < source.length; i += 4) {
            bgra[i] = source[i + 2];
            bgra[i + 1] = source[i + 1];
            bgra[i + 2] = source[i];
            bgra[i + 3] = source[i + 3];
        }
        image.getPixelWriter().setPixels(
                0,
                0,
                pixelWidth,
                pixelHeight,
                PixelFormat.getByteBgraInstance(),
                bgra,
                0,
                Math.multiplyExact(pixelWidth, 4));
        return image;
    }

    /**
     * 执行drawKittyPlacements处理
     *
     * @param graphics 参数
     * @param placements 参数
     * @param minimumZ minimumZ
     * @param maximumZ maximumZ
     */
    private static void drawKittyPlacements(
            GraphicsContext graphics,
            List<KittyPlacement> placements,
            long minimumZ,
            long maximumZ) {
        for (TerminalSession.KittyPlacement placement : placements) {
            if (placement.z() < minimumZ || placement.z() >= maximumZ) {
                continue;
            }
            graphics.drawImage(
                    placement.image(),
                    placement.sourceX(),
                    placement.sourceY(),
                    placement.sourceWidth(),
                    placement.sourceHeight(),
                    placement.destinationX() + CONTENT_INSET_LEFT_PX,
                    placement.destinationY(),
                    placement.destinationWidth(),
                    placement.destinationHeight());
        }
    }

    /**
     * 获取render
     *
     * @param graphics 参数
     * @param width 宽度
     * @param height 高度
     * @param metrics 指标
     * @param preedit 参数
     * @param hoveredLink hoveredLink
     * @param linkMatchers linkMatchers
     * @param searchResult search结果
     * @param selectedSearchMatch selectedSearchMatch
     * @param focused 参数
     * @param theme 参数
     * @param cursorBlinkVisible cursorBlinkVisible
     * @param textBlinkVisible 文本BlinkVisible
     * @param scrollbarActive scrollbarActive
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     * @param minScrollbarHeightPx 最小值Scrollbar高度Px
     * @param promptNavigationHighlightRow promptNavigationHighlight行
     * @return 处理结果
     */
    BlinkState render(
            GraphicsContext graphics,
            double width,
            double height,
            TerminalView.FontMetrics metrics,
            KeyInput.Preedit preedit,
            Selection hoveredLink,
            List<TerminalLinkMatcher> linkMatchers,
            SearchResult searchResult,
            int selectedSearchMatch,
            boolean focused,
            TerminalTheme theme,
            boolean cursorBlinkVisible,
            boolean textBlinkVisible,
            boolean scrollbarActive,
            double scrollbarReservedWidthPx,
            double minScrollbarHeightPx,
            int promptNavigationHighlightRow) {
        graphics.setFont(metrics.regular());

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment colors = GhosttyRenderStateColors.allocate(arena);
            GhosttyRenderStateColors.size(colors, GhosttyRenderStateColors.sizeof());
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_render_state_get(
                            renderState,
                            ghostty_vt_h.GHOSTTY_RENDER_STATE_DATA_COLORS(),
                            colors),
                    "ghostty_render_state_get(colors)");

            // 背景可能需要透明以透出宿主窗口的背景图。Canvas 必须先清除上一帧，
            // 否则从“不透明背景”切到“透明背景”时旧像素会残留。
            Color themeBackground = theme.background();
            Color defaultBackground = themeBackground.getOpacity() < 1
                    ? themeBackground
                    : toFxColor(GhosttyRenderStateColors.background(colors));
            graphics.clearRect(0, 0, width, height);
            if (defaultBackground.getOpacity() > 0) {
                graphics.setFill(defaultBackground);
                graphics.fillRect(0, 0, width, height);
            }

            ArrayList<TerminalSession.KittyPlacement> kittyPlacements = kittyPlacements(arena, width, height, metrics);
            drawKittyPlacements(graphics, kittyPlacements, Long.MIN_VALUE, KITTY_BELOW_BACKGROUND_Z);

            MemorySegment rowIteratorPointer = arena.allocate(ValueLayout.ADDRESS);
            rowIteratorPointer.set(ValueLayout.ADDRESS, 0, rowIterator);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_render_state_get(
                            renderState,
                            ghostty_vt_h.GHOSTTY_RENDER_STATE_DATA_ROW_ITERATOR(),
                            rowIteratorPointer),
                    "ghostty_render_state_get(row_iterator)");

            MemorySegment rowCellsPointer = arena.allocate(ValueLayout.ADDRESS);
            rowCellsPointer.set(ValueLayout.ADDRESS, 0, rowCells);
            MemorySegment style = GhosttyStyle.allocate(arena);
            MemorySegment foreground = GhosttyColorRgb.allocate(arena);
            MemorySegment background = GhosttyColorRgb.allocate(arena);
            MemorySegment swappedColor = GhosttyColorRgb.allocate(arena);
            MemorySegment selectedValue = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            MemorySegment graphemeBuffer = GhosttyBuffer.allocate(arena);
            int graphemeBytesCapacity = MAX_GRAPHEME_CODEPOINTS * 4;
            MemorySegment graphemeBytes = arena.allocate(graphemeBytesCapacity);
            MemorySegment rawRow = arena.allocate(ValueLayout.JAVA_LONG);
            MemorySegment rowHasHyperlink = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            MemorySegment rawCell = arena.allocate(ValueLayout.JAVA_LONG);
            MemorySegment cellHasHyperlink = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            MemorySegment scrollbar = GhosttyTerminalScrollbar.allocate(arena);
            int viewportTop = ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(), scrollbar) == GHOSTTY_SUCCESS
                    ? Math.toIntExact(GhosttyTerminalScrollbar.offset(scrollbar))
                    : 0;
            int visibleRows = Math.max(1, (int) Math.ceil(height / metrics.cellHeightPx()));
            TerminalSession.SearchResult linkResult = hyperlinksEnabled
                    ? linkMatcherResult(linkMatchers, viewportTop, viewportTop + visibleRows)
                    : SearchResult.empty();
            int highlightedViewportRow = promptNavigationHighlightRow >= viewportTop
                    && promptNavigationHighlightRow < viewportTop + visibleRows
                            ? promptNavigationHighlightRow - viewportTop
                            : -1;
            MemorySegment cursor = renderStateCursor(metrics, height);
            int cursorX = cursor == null
                    ? -1
                    : Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_x(cursor));
            int cursorY = cursor == null
                    ? -1
                    : Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_y(cursor));
            int preeditCellCount = preedit.text().codePointCount(0, preedit.text().length());
            String cursorText = "";
            boolean cursorBold = false;
            boolean cursorItalic = false;
            boolean hasCursorBlink = focused && cursor != null && GhosttyRenderStateCursor.blinking(cursor);
            boolean hasTextBlink = false;

            boolean splitCellRendering = false;
            for (TerminalSession.KittyPlacement placement : kittyPlacements) {
                if (placement.z() >= KITTY_BELOW_BACKGROUND_Z && placement.z() < 0) {
                    splitCellRendering = true;
                    break;
                }
            }
            for (int pass = 0; pass < (splitCellRendering ? 2 : 1); pass++) {
                boolean backgroundOnly = splitCellRendering && pass == 0;
                if (pass > 0) {
                    drawKittyPlacements(graphics, kittyPlacements, KITTY_BELOW_BACKGROUND_Z, 0);
                    rowIteratorPointer.set(ValueLayout.ADDRESS, 0, rowIterator);
                    requireGhosttySuccess(
                            ghostty_vt_h.ghostty_render_state_get(
                                    renderState,
                                    ghostty_vt_h.GHOSTTY_RENDER_STATE_DATA_ROW_ITERATOR(),
                                    rowIteratorPointer),
                            "ghostty_render_state_get(row_iterator)");
                }

                // Overscan is requested only below, so iterator indices still equal viewport rows.
                double y = -scrollOffsetRows * metrics.cellHeightPx();
                int viewportY = 0;
                while (ghostty_vt_h.ghostty_render_state_row_iterator_next(rowIterator)) {
                    requireGhosttySuccess(
                            ghostty_vt_h.ghostty_render_state_row_get(
                                    rowIterator,
                                    ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_DATA_RAW(),
                                    rawRow),
                            "ghostty_render_state_row_get(raw)");
                    requireGhosttySuccess(
                            ghostty_vt_h.ghostty_row_get(
                                    rawRow.get(ValueLayout.JAVA_LONG, 0),
                                    ghostty_vt_h.GHOSTTY_ROW_DATA_HYPERLINK(),
                                    rowHasHyperlink),
                            "ghostty_row_get(hyperlink)");
                    boolean rowMayHaveHyperlink = hyperlinksEnabled
                            && rowHasHyperlink.get(ValueLayout.JAVA_BOOLEAN, 0);
                    if ((!splitCellRendering || backgroundOnly) && viewportY == highlightedViewportRow) {
                        graphics.setFill(applyOpacity(theme.foreground(), 0.16));
                        graphics.fillRect(CONTENT_INSET_LEFT_PX, y,
                                Math.max(0.0, width - CONTENT_INSET_LEFT_PX - scrollbarReservedWidthPx),
                                metrics.cellHeightPx());
                    }

                    requireGhosttySuccess(
                            ghostty_vt_h.ghostty_render_state_row_get(
                                    rowIterator,
                                    ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_DATA_CELLS(),
                                    rowCellsPointer),
                            "ghostty_render_state_row_get(cells)");

                    double x = CONTENT_INSET_LEFT_PX;
                    int viewportX = 0;
                    while (ghostty_vt_h.ghostty_render_state_row_cells_next(rowCells)) {
                        Selection.ScreenPoint screenPoint = new Selection.ScreenPoint(viewportX, viewportTop + viewportY);
                        int selectedResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                rowCells,
                                ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_SELECTED(),
                                selectedValue);
                        if (selectedResult == GHOSTTY_INVALID_VALUE) {
                            // 渲染状态行数据与迭代位置偶发不同步时，仅跳过该行，避免中断整帧绘制。
                            logInvalidRowCells("selected");
                            break;
                        }
                        requireGhosttySuccess(selectedResult, "ghostty_render_state_row_cells_get(selected)");
                        boolean selected = selectedValue.get(ValueLayout.JAVA_BOOLEAN, 0);
                        boolean hovered = contains(hoveredLink, screenPoint);
                        boolean matchedLink = linkResult.matchIndex(screenPoint) >= 0;
                        int searchMatch = searchResult.matchIndex(screenPoint);
                        boolean searchHighlighted = searchMatch >= 0;
                        boolean currentSearchMatch = searchMatch == selectedSearchMatch;
                        boolean preeditCell = cursor != null
                                && preeditCellCount > 0
                                && viewportY == cursorY
                                && viewportX >= cursorX
                                && viewportX < cursorX + preeditCellCount;
                        GhosttyBuffer.ptr(graphemeBuffer, graphemeBytes);
                        GhosttyBuffer.cap(graphemeBuffer, graphemeBytesCapacity);
                        GhosttyBuffer.len(graphemeBuffer, 0);
                        int graphemeResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                rowCells,
                                ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_GRAPHEMES_UTF8(),
                                graphemeBuffer);
                        if (graphemeResult == ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
                            graphemeBytesCapacity = Math.toIntExact(GhosttyBuffer.len(graphemeBuffer));
                            graphemeBytes = arena.allocate(graphemeBytesCapacity);
                            GhosttyBuffer.ptr(graphemeBuffer, graphemeBytes);
                            GhosttyBuffer.cap(graphemeBuffer, graphemeBytesCapacity);
                            GhosttyBuffer.len(graphemeBuffer, 0);
                            graphemeResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                    rowCells,
                                    ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_GRAPHEMES_UTF8(),
                                    graphemeBuffer);
                        }
                        if (graphemeResult == GHOSTTY_INVALID_VALUE) {
                            degradeInvalidGrapheme(graphemeBuffer, graphemeBytes, graphemeBytesCapacity);
                        } else {
                            requireGhosttySuccess(graphemeResult, "ghostty_render_state_row_cells_get(graphemes_utf8)");
                        }
                        long graphemeByteLength = GhosttyBuffer.len(graphemeBuffer);
                        if (graphemeByteLength == 0) {
                            if (!splitCellRendering || backgroundOnly) {
                                if (selected) {
                                    graphics.setFill(theme.selectionColor());
                                    graphics.fillRect(x, y, metrics.cellWidthPx(), metrics.cellHeightPx());
                                } else if (ghostty_vt_h.ghostty_render_state_row_cells_get(
                                        rowCells,
                                        ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_BG_COLOR(),
                                        background) == GHOSTTY_SUCCESS) {
                                    graphics.setFill(toFxColor(background));
                                    graphics.fillRect(x, y, metrics.cellWidthPx(), metrics.cellHeightPx());
                                }
                                if (!selected && searchHighlighted) {
                                    drawSearchHighlightBackground(
                                            graphics,
                                            x,
                                            y,
                                            metrics,
                                            theme,
                                            currentSearchMatch);
                                }
                            }
                            x += metrics.cellWidthPx();
                            viewportX++;
                            continue;
                        }

                        int styleResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                rowCells,
                                ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_STYLE(),
                                style);
                        if (styleResult == GHOSTTY_INVALID_VALUE) {
                            logInvalidRowCells("style");
                            break;
                        }
                        requireGhosttySuccess(styleResult, "ghostty_render_state_row_cells_get(style)");

                        MemorySegment.copy(
                                GhosttyRenderStateColors.foreground(colors),
                                0,
                                foreground,
                                0,
                                GhosttyColorRgb.sizeof());
                        ghostty_vt_h.ghostty_render_state_row_cells_get(
                                rowCells,
                                ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_FG_COLOR(),
                                foreground);

                        boolean hasBackground = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                rowCells,
                                ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_BG_COLOR(),
                                background) == GHOSTTY_SUCCESS;
                        if (!hasBackground) {
                            MemorySegment.copy(
                                    GhosttyRenderStateColors.background(colors),
                                    0,
                                    background,
                                    0,
                                    GhosttyColorRgb.sizeof());
                        }

                        if (styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_INVERSE())) {
                            MemorySegment.copy(background, 0, swappedColor, 0, GhosttyColorRgb.sizeof());
                            MemorySegment.copy(foreground, 0, background, 0, GhosttyColorRgb.sizeof());
                            MemorySegment.copy(swappedColor, 0, foreground, 0, GhosttyColorRgb.sizeof());
                            hasBackground = true;
                        }

                        if (!splitCellRendering || backgroundOnly) {
                            if (selected || hasBackground) {
                                graphics.setFill(selected ? theme.selectionColor() : toFxColor(background));
                                graphics.fillRect(x, y, metrics.cellWidthPx(), metrics.cellHeightPx());
                            }
                            if (!selected && searchHighlighted) {
                                drawSearchHighlightBackground(
                                        graphics,
                                        x,
                                        y,
                                        metrics,
                                        theme,
                                        currentSearchMatch);
                            }
                            if (backgroundOnly) {
                                x += metrics.cellWidthPx();
                                viewportX++;
                                continue;
                            }
                        }

                        boolean osc8Link = false;
                        if (rowMayHaveHyperlink) {
                            int rawResult = ghostty_vt_h.ghostty_render_state_row_cells_get(
                                    rowCells,
                                    ghostty_vt_h.GHOSTTY_RENDER_STATE_ROW_CELLS_DATA_RAW(),
                                    rawCell);
                            if (rawResult == GHOSTTY_INVALID_VALUE) {
                                logInvalidRowCells("raw");
                                break;
                            }
                            requireGhosttySuccess(rawResult, "ghostty_render_state_row_cells_get(raw)");
                            requireGhosttySuccess(
                                    ghostty_vt_h.ghostty_cell_get(
                                            rawCell.get(ValueLayout.JAVA_LONG, 0),
                                            ghostty_vt_h.GHOSTTY_CELL_DATA_HAS_HYPERLINK(),
                                            cellHasHyperlink),
                                    "ghostty_cell_get(has_hyperlink)");
                            osc8Link = cellHasHyperlink.get(ValueLayout.JAVA_BOOLEAN, 0);
                        }
                        boolean linkCell = matchedLink || osc8Link;
                        // 链接单元格可能仍携带切换前主题/旧调色板的默认背景色。
                        // 透明背景下清除，让宿主背景图透出；不透明时恢复当前主题背景。
                        if (linkCell && !selected && !searchHighlighted) {
                            if (backgroundTransparent || themeBackground.getOpacity() < 1) {
                                graphics.clearRect(x, y, metrics.cellWidthPx(), metrics.cellHeightPx());
                            } else {
                                graphics.setFill(themeBackground);
                                graphics.fillRect(x, y, metrics.cellWidthPx(), metrics.cellHeightPx());
                            }
                        }

                        boolean faint = styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_FAINT());
                        boolean textBlinking = !styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_INVISIBLE()) && styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_BLINK());
                        hasTextBlink |= textBlinking;
                        boolean textBlinkHidden = textBlinking && !textBlinkVisible && faint;
                        double faintFactor = faint || (textBlinking && !textBlinkVisible) ? theme.faintOpacity() : 1.0;

                        if (!styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_INVISIBLE()) && !textBlinkHidden) {
                            String renderedText = new String(
                                    GhosttyBuffer.ptr(graphemeBuffer)
                                            .reinterpret(graphemeByteLength)
                                            .toArray(ValueLayout.JAVA_BYTE),
                                    StandardCharsets.UTF_8);
                            if (renderedText.codePointAt(0) == 0x10EEEE) {
                                x += metrics.cellWidthPx();
                                viewportX++;
                                continue;
                            }
                            if (cursor != null && viewportX == cursorX && viewportY == cursorY) {
                                cursorText = renderedText;
                                cursorBold = styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_BOLD());
                                cursorItalic = styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_ITALIC());
                            }
                            double baseline = y + metrics.baselineOffsetPx();
                            if (!preeditCell) {
                                Color baseTextColor = selected ? theme.selectionText()
                                        : linkCell ? (hovered ? theme.linkColor().brighter() : theme.linkColor())
                                        : toFxColor(foreground);
                                Color textColor = applyOpacity(baseTextColor, faintFactor);
                                graphics.setFill(textColor);
                                int codePoint = renderedText.codePointAt(0);
                                if (Character.charCount(codePoint) == renderedText.length() && codePoint >= 0x2580 && codePoint <= 0x259F) {
                                    drawBlockElement(graphics, codePoint, x, y, metrics, textColor);
                                } else {
                                    graphics.setFont(metrics.forStyle(styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_BOLD()), styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_ITALIC())));
                                    graphics.fillText(renderedText, x, baseline);
                                }
                                drawTextDecorations(graphics, x, y, metrics, style, selected, baseTextColor, textColor, theme, faintFactor);
                                if (styleUnderline(style) == ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_NONE()
                                        && !styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_STRIKETHROUGH())
                                        && !styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_OVERLINE())) {
                                    if (linkCell) {
                                        double linkUnderlineOpacity = hovered
                                                ? theme.hoveredLinkUnderlineOpacity()
                                                : (osc8Link ? theme.osc8LinkUnderlineOpacity() : theme.matchedLinkUnderlineOpacity());
                                        if (linkUnderlineOpacity > 0.0) {
                                            graphics.setStroke(applyOpacity(baseTextColor, faintFactor * linkUnderlineOpacity));
                                            drawUnderline(graphics, x, y + metrics.cellHeightPx() - 2.5, metrics.cellWidthPx(), ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_DOTTED());
                                        }
                                    }
                                }
                            }
                        }
                        x += metrics.cellWidthPx();
                        viewportX++;
                    }

                    if (!backgroundOnly) {
                        drawSearchHighlightBorders(
                                graphics,
                                y,
                                metrics,
                                theme,
                                searchResult,
                                selectedSearchMatch,
                                viewportTop + viewportY);
                    }
                    y += metrics.cellHeightPx();
                    viewportY++;
                }
            }

            renderCursor(graphics, metrics, colors, focused, theme, cursorBlinkVisible, cursor, cursorText, cursorBold, cursorItalic);
            graphics.setFont(metrics.regular());
            renderPreedit(graphics, metrics, preedit, cursor, theme);
            drawKittyPlacements(graphics, kittyPlacements, 0, Long.MAX_VALUE);

            TerminalSession.ScrollbarInfo scrollbarInfo = scrollbarInfo(width, height, scrollbarReservedWidthPx, minScrollbarHeightPx);
            if (scrollbarInfo != null && scrollbarInfo.scrollable()) {
                graphics.setFill(scrollbarActive ? theme.scrollbarActiveColor() : theme.scrollbarColor());
                graphics.fillRoundRect(
                        scrollbarInfo.thumbX(),
                        scrollbarInfo.thumbY(),
                        TerminalView.SCROLLBAR_WIDTH_PX,
                        scrollbarInfo.thumbHeight(),
                        TerminalView.SCROLLBAR_ARC_PX,
                        TerminalView.SCROLLBAR_ARC_PX);
            }
            drawSearchResultMarkers(graphics, theme, searchResult, scrollbarInfo,
                    width, height, scrollbarReservedWidthPx);
            return new BlinkState(hasCursorBlink, hasTextBlink);
        }
    }

    /**
     * 获取当前CursorLocation
     *
     * @param metrics 指标
     * @param height 高度
     * @return 处理结果
     */
    TerminalView.CursorLocation currentCursorLocation(TerminalView.FontMetrics metrics, double height) {
        MemorySegment cursor = renderStateCursor(metrics, height);
        if (cursor == null) {
            return null;
        }

        int cellX = Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_x(cursor));
        int cellY = Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_y(cursor));
        return new TerminalView.CursorLocation(
                cellX,
                cellY,
                CONTENT_INSET_LEFT_PX + cellX * (double) metrics.cellWidthPx(),
                (cellY - scrollOffsetRows) * metrics.cellHeightPx());
    }

    /**
     * 编码鼠标Button
     *
     * @param action 参数
     * @param button 参数
     * @param x 参数
     * @param y 参数
     * @param mods 参数
     * @return 结果集合
     */
    private byte[] encodeMouseButton(int action, int button, double x, double y, short mods) {
        try (Arena arena = Arena.ofConfined()) {
            ghostty_vt_h.ghostty_mouse_event_set_action(mouseEvent, action);
            ghostty_vt_h.ghostty_mouse_event_set_button(mouseEvent, button);
            ghostty_vt_h.ghostty_mouse_event_set_mods(mouseEvent, mods);
            MemorySegment position = GhosttyMousePosition.allocate(arena);
            GhosttyMousePosition.x(position, (float) x);
            GhosttyMousePosition.y(position, (float) y);
            ghostty_vt_h.ghostty_mouse_event_set_position(mouseEvent, position);

            MemorySegment written = arena.allocate(ValueLayout.JAVA_LONG);
            MemorySegment buffer = arena.allocate(KEY_BUFFER_SIZE);
            int result = ghostty_vt_h.ghostty_mouse_encoder_encode(
                    mouseEncoder,
                    mouseEvent,
                    buffer,
                    buffer.byteSize(),
                    written);
            if (result == ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
                long required = written.get(ValueLayout.JAVA_LONG, 0);
                buffer = arena.allocate(required);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_mouse_encoder_encode(
                                mouseEncoder,
                                mouseEvent,
                                buffer,
                                buffer.byteSize(),
                                written),
                        "ghostty_mouse_encoder_encode");
            } else {
                requireGhosttySuccess(result, "ghostty_mouse_encoder_encode");
            }

            int length = Math.toIntExact(written.get(ValueLayout.JAVA_LONG, 0));
            if (length == 0) {
                return new byte[0];
            }
            return buffer.asSlice(0, length).toArray(ValueLayout.JAVA_BYTE);
        }
    }

    /**
     * 刷新鼠标Encoder
     *
     * @param anyButtonPressed anyButtonPressed
     * @param widthPx 宽度Px
     * @param heightPx 高度Px
     * @param metrics 指标
     * @param scrollbarReservedWidthPx scrollbarReserved宽度Px
     */
    private void refreshMouseEncoder(
            boolean anyButtonPressed,
            double widthPx,
            double heightPx,
            TerminalView.FontMetrics metrics,
            double scrollbarReservedWidthPx) {
        ghostty_vt_h.ghostty_mouse_encoder_set_from_terminal(mouseEncoder, terminal);
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment size = GhosttyMouseEncoderSize.allocate(arena);
            GhosttyMouseEncoderSize.size(size, GhosttyMouseEncoderSize.sizeof());
            GhosttyMouseEncoderSize.screen_width(size, Math.max(1, (int) Math.ceil(widthPx)));
            GhosttyMouseEncoderSize.screen_height(size, Math.max(1, (int) Math.ceil(heightPx)));
            GhosttyMouseEncoderSize.cell_width(size, metrics.cellWidthPx());
            GhosttyMouseEncoderSize.cell_height(size, metrics.cellHeightPx());
            GhosttyMouseEncoderSize.padding_top(size, 0);
            GhosttyMouseEncoderSize.padding_bottom(size, 0);
            GhosttyMouseEncoderSize.padding_right(size, (int) Math.ceil(scrollbarReservedWidthPx));
            GhosttyMouseEncoderSize.padding_left(size, (int) Math.ceil(CONTENT_INSET_LEFT_PX));
            ghostty_vt_h.ghostty_mouse_encoder_set(
                    mouseEncoder,
                    ghostty_vt_h.GHOSTTY_MOUSE_ENCODER_OPT_SIZE(),
                    size);

            MemorySegment anyPressed = arena.allocate(ValueLayout.JAVA_BOOLEAN);
            anyPressed.set(ValueLayout.JAVA_BOOLEAN, 0, anyButtonPressed);
            ghostty_vt_h.ghostty_mouse_encoder_set(
                    mouseEncoder,
                    ghostty_vt_h.GHOSTTY_MOUSE_ENCODER_OPT_ANY_BUTTON_PRESSED(),
                    anyPressed);
        }
    }

    /**
     * 刷新键Encoder
     *
     * @param macOptionAsAlt mac选项AsAlt
     */
    private void refreshKeyEncoder(boolean macOptionAsAlt) {
        ghostty_vt_h.ghostty_key_encoder_set_from_terminal(keyEncoder, terminal);
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment option = arena.allocate(ValueLayout.JAVA_INT);
            option.set(
                    ValueLayout.JAVA_INT,
                    0,
                    macOptionAsAlt
                            ? ghostty_vt_h.GHOSTTY_OPTION_AS_ALT_TRUE()
                            : ghostty_vt_h.GHOSTTY_OPTION_AS_ALT_FALSE());
            ghostty_vt_h.ghostty_key_encoder_set(
                    keyEncoder,
                    ghostty_vt_h.GHOSTTY_KEY_ENCODER_OPT_MACOS_OPTION_AS_ALT(),
                    option);
        }
    }

    /**
     * 获取activeSelection
     *
     * @param arena 参数
     * @return 处理结果
     */
    private MemorySegment activeSelection(Arena arena) {
        MemorySegment selection = GhosttySelection.allocate(arena);
        int result = ghostty_vt_h.ghostty_terminal_get(
                terminal,
                ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SELECTION(),
                selection);
        if (result == ghostty_vt_h.GHOSTTY_NO_VALUE()) {
            return MemorySegment.NULL;
        }

        requireGhosttySuccess(result, "ghostty_terminal_get(selection)");
        return selection;
    }

    /**
     * 设置ActiveSelection
     *
     * @param selection 参数
     */
    private void setActiveSelection(MemorySegment selection) {
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_terminal_set(
                        terminal,
                        ghostty_vt_h.GHOSTTY_TERMINAL_OPT_SELECTION(),
                        selection),
                "ghostty_terminal_set(selection)");
    }

    /**
     * 获取selectionGesture事件
     *
     * @param arena 参数
     * @param type 类型
     * @return 处理结果
     */
    private MemorySegment selectionGestureEvent(Arena arena, int type) {
        MemorySegment eventPointer = arena.allocate(ValueLayout.ADDRESS);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_selection_gesture_event_new(MemorySegment.NULL, eventPointer, type),
                "ghostty_selection_gesture_event_new");
        return eventPointer.get(ValueLayout.ADDRESS, 0);
    }

    /**
     * 应用SelectionGesture事件
     *
     * @param arena 参数
     * @param event 事件
     * @param clearOnNoSelection 清空OnNoSelection
     * @return 是否满足条件
     */
    private boolean applySelectionGestureEvent(Arena arena, MemorySegment event, boolean clearOnNoSelection) {
        MemorySegment selection = GhosttySelection.allocate(arena);
        int result = ghostty_vt_h.ghostty_selection_gesture_event(selectionGesture, terminal, event, selection);
        if (result == GHOSTTY_SUCCESS) {
            setActiveSelection(selection);
            updateRenderState();
            return true;
        }

        if (result == ghostty_vt_h.GHOSTTY_NO_VALUE()) {
            if (clearOnNoSelection) {
                setActiveSelection(MemorySegment.NULL);
            }
            updateRenderState();
            return false;
        }

        requireGhosttySuccess(result, "ghostty_selection_gesture_event");
        return false;
    }

    /**
     * 设置SelectionGestureRef
     *
     * @param event 事件
     * @param ref 参数
     */
    private void setSelectionGestureRef(MemorySegment event, MemorySegment ref) {
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_selection_gesture_event_set(
                        event,
                        ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_REF(),
                        ref),
                "ghostty_selection_gesture_event_set(ref)");
    }

    /**
     * 设置SelectionGesture位置
     *
     * @param event 事件
     * @param arena 参数
     * @param x 参数
     * @param y 参数
     */
    private static void setSelectionGesturePosition(MemorySegment event, Arena arena, double x, double y) {
        MemorySegment position = GhosttySurfacePosition.allocate(arena);
        GhosttySurfacePosition.x(position, x);
        GhosttySurfacePosition.y(position, y);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_selection_gesture_event_set(
                        event,
                        ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_POSITION(),
                        position),
                "ghostty_selection_gesture_event_set(position)");
    }

    /**
     * 设置SelectionGestureDouble
     *
     * @param event 事件
     * @param arena 参数
     * @param option 选项
     * @param value 值
     */
    private static void setSelectionGestureDouble(MemorySegment event, Arena arena, int option, double value) {
        MemorySegment nativeValue = arena.allocate(ValueLayout.JAVA_DOUBLE);
        nativeValue.set(ValueLayout.JAVA_DOUBLE, 0, value);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_selection_gesture_event_set(event, option, nativeValue),
                "ghostty_selection_gesture_event_set(double)");
    }

    /**
     * 设置SelectionGestureLong
     *
     * @param event 事件
     * @param arena 参数
     * @param option 选项
     * @param value 值
     */
    private static void setSelectionGestureLong(MemorySegment event, Arena arena, int option, long value) {
        MemorySegment nativeValue = arena.allocate(ValueLayout.JAVA_LONG);
        nativeValue.set(ValueLayout.JAVA_LONG, 0, value);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_selection_gesture_event_set(event, option, nativeValue),
                "ghostty_selection_gesture_event_set(long)");
    }

    /**
     * 设置SelectionGestureBoolean
     *
     * @param event 事件
     * @param arena 参数
     * @param option 选项
     * @param value 值
     */
    private static void setSelectionGestureBoolean(MemorySegment event, Arena arena, int option, boolean value) {
        MemorySegment nativeValue = arena.allocate(ValueLayout.JAVA_BOOLEAN);
        nativeValue.set(ValueLayout.JAVA_BOOLEAN, 0, value);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_selection_gesture_event_set(event, option, nativeValue),
                "ghostty_selection_gesture_event_set(boolean)");
    }

    /**
     * 设置SelectionGestureGeometry
     *
     * @param event 事件
     * @param arena 参数
     * @param metrics 指标
     * @param heightPx 高度Px
     */
    private void setSelectionGestureGeometry(
            MemorySegment event,
            Arena arena,
            TerminalView.FontMetrics metrics,
            double heightPx) {
        MemorySegment geometry = GhosttySelectionGestureGeometry.allocate(arena);
        GhosttySelectionGestureGeometry.columns(geometry, Math.max(1, columnCount()));
        GhosttySelectionGestureGeometry.cell_width(geometry, Math.max(1, metrics.cellWidthPx()));
        GhosttySelectionGestureGeometry.padding_left(geometry, (int) Math.ceil(CONTENT_INSET_LEFT_PX));
        GhosttySelectionGestureGeometry.screen_height(geometry, Math.max(1, (int) Math.ceil(heightPx)));
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_selection_gesture_event_set(
                        event,
                        ghostty_vt_h.GHOSTTY_SELECTION_GESTURE_EVENT_OPT_GEOMETRY(),
                        geometry),
                "ghostty_selection_gesture_event_set(geometry)");
    }

    /**
     * 写入GridRef
     *
     * @param arena 参数
     * @param point 点
     * @param outGridRef outGridRef
     * @return 是否满足条件
     */
    private boolean writeGridRef(Arena arena, Selection.ScreenPoint point, MemorySegment outGridRef) {
        MemorySegment coordinate = GhosttyPointCoordinate.allocate(arena);
        GhosttyPointCoordinate.x(coordinate, (short) point.x());
        GhosttyPointCoordinate.y(coordinate, point.y());
        MemorySegment ghosttyPoint = GhosttyPoint.allocate(arena);
        GhosttyPoint.tag(ghosttyPoint, ghostty_vt_h.GHOSTTY_POINT_TAG_SCREEN());
        GhosttyPointValue.coordinate(GhosttyPoint.value(ghosttyPoint), coordinate);
        return ghostty_vt_h.ghostty_terminal_grid_ref(terminal, ghosttyPoint, outGridRef) == GHOSTTY_SUCCESS;
    }

    /**
     * 获取screen点
     *
     * @param gridRef gridRef
     * @param arena 参数
     * @return 处理结果
     */
    private Selection.ScreenPoint screenPoint(MemorySegment gridRef, Arena arena) {
        MemorySegment coordinate = GhosttyPointCoordinate.allocate(arena);
        if (ghostty_vt_h.ghostty_terminal_point_from_grid_ref(
                terminal,
                gridRef,
                ghostty_vt_h.GHOSTTY_POINT_TAG_SCREEN(),
                coordinate) != GHOSTTY_SUCCESS) {
            return null;
        }

        return new Selection.ScreenPoint(
                Short.toUnsignedInt(GhosttyPointCoordinate.x(coordinate)),
                GhosttyPointCoordinate.y(coordinate));
    }

    /**
     * 追加Logical行行
     *
     * @param text 文本
     * @param points 参数
     * @param row 行
     * @param columns 参数
     * @param arena 参数
     */
    private void appendLogicalLineRow(
            StringBuilder text,
            ArrayList<Selection.ScreenPoint> points,
            int row,
            int columns,
            Arena arena) {
        int lastTextColumn = lastTextColumn(row, columns, arena);
        for (int column = 0; column <= lastTextColumn; column++) {
            Selection.ScreenPoint point = new Selection.ScreenPoint(column, row);
            TerminalSession.CellGrapheme grapheme = cellGrapheme(point, arena);
            if (grapheme.spacerCell()) {
                continue;
            }
            if (grapheme.text().isEmpty()) {
                text.append(' ');
                points.add(point);
            } else {
                int start = text.length();
                text.append(grapheme.text());
                for (int i = start; i < text.length(); i++) {
                    points.add(point);
                }
            }
        }
    }

    /**
     * 获取last文本列
     *
     * @param row 行
     * @param columns 参数
     * @param arena 参数
     * @return 处理结果
     */
    private int lastTextColumn(int row, int columns, Arena arena) {
        for (int column = columns - 1; column >= 0; column--) {
            if (cellCodePoint(new Selection.ScreenPoint(column, row), arena) != null) {
                return column;
            }
        }
        return -1;
    }

    /**
     * 获取单元格代码点
     *
     * @param point 点
     * @param arena 参数
     * @return 处理结果
     */
    private Integer cellCodePoint(Selection.ScreenPoint point, Arena arena) {
        MemorySegment gridRef = gridRef(point, arena);
        if (gridRef == null) {
            return null;
        }

        MemorySegment cell = arena.allocate(ValueLayout.JAVA_LONG);
        if (ghostty_vt_h.ghostty_grid_ref_cell(gridRef, cell) != GHOSTTY_SUCCESS) {
            return null;
        }

        MemorySegment hasText = arena.allocate(ValueLayout.JAVA_BOOLEAN);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_cell_get(cell.get(ValueLayout.JAVA_LONG, 0), ghostty_vt_h.GHOSTTY_CELL_DATA_HAS_TEXT(), hasText),
                "ghostty_cell_get(has_text)");
        if (!hasText.get(ValueLayout.JAVA_BOOLEAN, 0)) {
            return null;
        }

        MemorySegment codePoint = arena.allocate(ValueLayout.JAVA_INT);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_cell_get(cell.get(ValueLayout.JAVA_LONG, 0), ghostty_vt_h.GHOSTTY_CELL_DATA_CODEPOINT(), codePoint),
                "ghostty_cell_get(codepoint)");
        return codePoint.get(ValueLayout.JAVA_INT, 0);
    }

    /**
     * 获取单元格Grapheme
     *
     * @param point 点
     * @param arena 参数
     * @return 处理结果
     */
    private CellGrapheme cellGrapheme(Selection.ScreenPoint point, Arena arena) {
        MemorySegment gridRef = gridRef(point, arena);
        if (gridRef == null) {
            return CellGrapheme.empty();
        }

        MemorySegment cell = arena.allocate(ValueLayout.JAVA_LONG);
        if (ghostty_vt_h.ghostty_grid_ref_cell(gridRef, cell) != GHOSTTY_SUCCESS) {
            return CellGrapheme.empty();
        }

        MemorySegment hasText = arena.allocate(ValueLayout.JAVA_BOOLEAN);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_cell_get(cell.get(ValueLayout.JAVA_LONG, 0), ghostty_vt_h.GHOSTTY_CELL_DATA_HAS_TEXT(), hasText),
                "ghostty_cell_get(has_text)");
        if (!hasText.get(ValueLayout.JAVA_BOOLEAN, 0)) {
            MemorySegment wide = arena.allocate(ValueLayout.JAVA_INT);
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_cell_get(cell.get(ValueLayout.JAVA_LONG, 0), ghostty_vt_h.GHOSTTY_CELL_DATA_WIDE(), wide),
                    "ghostty_cell_get(wide)");
            return wide.get(ValueLayout.JAVA_INT, 0) == ghostty_vt_h.GHOSTTY_CELL_WIDE_SPACER_TAIL()
                    ? CellGrapheme.spacer()
                    : CellGrapheme.empty();
        }

        MemorySegment length = arena.allocate(ValueLayout.JAVA_LONG);
        MemorySegment buffer = arena.allocate(MemoryLayout.sequenceLayout(MAX_GRAPHEME_CODEPOINTS, ValueLayout.JAVA_INT));
        int result = ghostty_vt_h.ghostty_grid_ref_graphemes(gridRef, buffer, MAX_GRAPHEME_CODEPOINTS, length);
        if (result == ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
            buffer = arena.allocate(MemoryLayout.sequenceLayout(length.get(ValueLayout.JAVA_LONG, 0), ValueLayout.JAVA_INT));
            requireGhosttySuccess(
                    ghostty_vt_h.ghostty_grid_ref_graphemes(gridRef, buffer, length.get(ValueLayout.JAVA_LONG, 0), length),
                    "ghostty_grid_ref_graphemes");
        } else {
            requireGhosttySuccess(result, "ghostty_grid_ref_graphemes");
        }

        StringBuilder text = new StringBuilder(Math.toIntExact(length.get(ValueLayout.JAVA_LONG, 0)) * 2);
        for (long i = 0L; i < length.get(ValueLayout.JAVA_LONG, 0); i++) {
            int codePoint = buffer.get(ValueLayout.JAVA_INT, i * Integer.BYTES);
            text.appendCodePoint(Character.isValidCodePoint(codePoint) ? codePoint : 0xFFFD);
        }
        return new CellGrapheme(text.toString(), false);
    }

    /**
     * 获取单元格Hyperlink
     *
     * @param point 点
     * @param arena 参数
     * @return 结果字符串
     */
    private String cellHyperlink(Selection.ScreenPoint point, Arena arena) {
        MemorySegment gridRef = gridRef(point, arena);
        return gridRef == null ? null : hyperlinkUri(gridRef, arena);
    }

    /**
     * 获取行SemanticPrompt
     *
     * @param row 行
     * @param arena 参数
     * @return 处理结果
     */
    private int rowSemanticPrompt(int row, Arena arena) {
        MemorySegment gridRef = gridRef(new Selection.ScreenPoint(0, row), arena);
        if (gridRef == null) {
            return ghostty_vt_h.GHOSTTY_ROW_SEMANTIC_NONE();
        }

        MemorySegment nativeRow = arena.allocate(ValueLayout.JAVA_LONG);
        if (ghostty_vt_h.ghostty_grid_ref_row(gridRef, nativeRow) != GHOSTTY_SUCCESS) {
            return ghostty_vt_h.GHOSTTY_ROW_SEMANTIC_NONE();
        }

        MemorySegment semanticPrompt = arena.allocate(ValueLayout.JAVA_INT);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_row_get(
                        nativeRow.get(ValueLayout.JAVA_LONG, 0),
                        ghostty_vt_h.GHOSTTY_ROW_DATA_SEMANTIC_PROMPT(),
                        semanticPrompt),
                "ghostty_row_get(semantic_prompt)");
        return semanticPrompt.get(ValueLayout.JAVA_INT, 0);
    }

    /**
     * 判断是否行Wrap
     *
     * @param point 点
     * @param arena 参数
     * @return 是否满足条件
     */
    private boolean rowWrap(Selection.ScreenPoint point, Arena arena) {
        return rowFlag(point, ghostty_vt_h.GHOSTTY_ROW_DATA_WRAP(), arena);
    }

    /**
     * 判断是否行WrapContinuation
     *
     * @param point 点
     * @param arena 参数
     * @return 是否满足条件
     */
    private boolean rowWrapContinuation(Selection.ScreenPoint point, Arena arena) {
        return rowFlag(point, ghostty_vt_h.GHOSTTY_ROW_DATA_WRAP_CONTINUATION(), arena);
    }

    /**
     * 判断是否行标志
     *
     * @param point 点
     * @param flag 标志
     * @param arena 参数
     * @return 是否满足条件
     */
    private boolean rowFlag(Selection.ScreenPoint point, int flag, Arena arena) {
        MemorySegment gridRef = gridRef(point, arena);
        if (gridRef == null) {
            return false;
        }

        MemorySegment row = arena.allocate(ValueLayout.JAVA_LONG);
        if (ghostty_vt_h.ghostty_grid_ref_row(gridRef, row) != GHOSTTY_SUCCESS) {
            return false;
        }

        MemorySegment out = arena.allocate(ValueLayout.JAVA_BOOLEAN);
        requireGhosttySuccess(ghostty_vt_h.ghostty_row_get(row.get(ValueLayout.JAVA_LONG, 0), flag, out), "ghostty_row_get");
        return out.get(ValueLayout.JAVA_BOOLEAN, 0);
    }

    /**
     * 获取hyperlinkURI
     *
     * @param gridRef gridRef
     * @param arena 参数
     * @return 结果字符串
     */
    private String hyperlinkUri(MemorySegment gridRef, Arena arena) {
        MemorySegment length = arena.allocate(ValueLayout.JAVA_LONG);
        int result = ghostty_vt_h.ghostty_grid_ref_hyperlink_uri(gridRef, MemorySegment.NULL, 0, length);
        if (result == GHOSTTY_SUCCESS && length.get(ValueLayout.JAVA_LONG, 0) == 0) {
            return null;
        }
        if (result != GHOSTTY_SUCCESS && result != ghostty_vt_h.GHOSTTY_OUT_OF_SPACE()) {
            requireGhosttySuccess(result, "ghostty_grid_ref_hyperlink_uri");
        }

        int byteLength = Math.toIntExact(length.get(ValueLayout.JAVA_LONG, 0));
        if (byteLength == 0) {
            return null;
        }

        MemorySegment buffer = arena.allocate(byteLength);
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_grid_ref_hyperlink_uri(gridRef, buffer, byteLength, length),
                "ghostty_grid_ref_hyperlink_uri");
        return new String(buffer.asSlice(0, byteLength).toArray(ValueLayout.JAVA_BYTE), StandardCharsets.UTF_8);
    }

    /**
     * 获取gridRef
     *
     * @param point 点
     * @param arena 参数
     * @return 处理结果
     */
    private MemorySegment gridRef(Selection.ScreenPoint point, Arena arena) {
        MemorySegment gridRef = GhosttyGridRef.allocate(arena);
        return writeGridRef(arena, point, gridRef) ? gridRef : null;
    }

    /**
     * 判断是否为SoftWrappedBoundary
     *
     * @param left 参数
     * @param right 参数
     * @param columns 参数
     * @param arena 参数
     * @return 是否满足条件
     */
    private boolean isSoftWrappedBoundary(
            Selection.ScreenPoint left,
            Selection.ScreenPoint right,
            int columns,
            Arena arena) {
        if (left.y() == right.y()) {
            return Math.abs(left.x() - right.x()) == 1;
        }
        if (left.y() + 1 == right.y() && left.x() == columns - 1 && right.x() == 0) {
            return rowWrap(left, arena);
        }
        if (right.y() + 1 == left.y() && right.x() == columns - 1 && left.x() == 0) {
            return rowWrap(right, arena);
        }
        return false;
    }

    /**
     * 获取nearestMapped点
     *
     * @param points 参数
     * @param index 索引
     * @param direction 参数
     * @return 处理结果
     */
    private static Selection.ScreenPoint nearestMappedPoint(List<Selection.ScreenPoint> points, int index, int direction) {
        for (int i = Math.clamp(index, 0, Math.max(0, points.size() - 1)); i >= 0 && i < points.size(); i += direction) {
            Selection.ScreenPoint point = points.get(i);
            if (point != null) {
                return point;
            }
        }
        return null;
    }

    /**
     * 获取下一个
     *
     * @param point 点
     * @param columns 参数
     * @return 处理结果
     */
    private static Selection.ScreenPoint next(Selection.ScreenPoint point, int columns) {
        return point.x() + 1 < columns
                ? new Selection.ScreenPoint(point.x() + 1, point.y())
                : new Selection.ScreenPoint(0, point.y() + 1);
    }

    /**
     * 获取前一个
     *
     * @param point 点
     * @param columns 参数
     * @return 处理结果
     */
    private static Selection.ScreenPoint previous(Selection.ScreenPoint point, int columns) {
        if (point.x() > 0) {
            return new Selection.ScreenPoint(point.x() - 1, point.y());
        }
        return point.y() > 0
                ? new Selection.ScreenPoint(columns - 1, point.y() - 1)
                : point;
    }

    /**
     * 判断是否操作
     *
     * @param selection 参数
     * @param point 点
     * @return 是否满足条件
     */
    private static boolean contains(Selection selection, Selection.ScreenPoint point) {
        Selection normalized = selection.normalized();
        if (normalized.isEmpty()) {
            return false;
        }

        Selection.ScreenPoint from = normalized.from();
        Selection.ScreenPoint to = normalized.to();
        if (normalized.rectangle()) {
            return point.y() >= from.y()
                    && point.y() <= to.y()
                    && point.x() >= from.x()
                    && point.x() <= to.x();
        }
        if (point.y() < from.y() || point.y() > to.y()) {
            return false;
        }
        if (point.y() == from.y() && point.x() < from.x()) {
            return false;
        }
        return point.y() != to.y() || point.x() <= to.x();
    }

    /// Draws search hit markers on the right-side scrollbar, matching JediTerm's find result overlay.
    private void drawSearchResultMarkers(
            GraphicsContext graphics,
            TerminalTheme theme,
            SearchResult searchResult,
            ScrollbarInfo scrollbar,
            double width,
            double height,
            double scrollbarReservedWidthPx) {
        if (searchResult.markerRows().isEmpty() || width <= 0 || height <= 0) {
            return;
        }
        // 搜索标记不依赖滚动条是否显示；没有滚动条时也使用右侧预留槽位绘制。
        long total = scrollbar != null ? scrollbar.total() : totalRowCount();
        double trackHeight = scrollbar != null ? scrollbar.height() : height;
        double gutterLeft = scrollbar != null
                ? scrollbar.gutterLeft()
                : Math.max(0, width - scrollbarReservedWidthPx);
        if (total <= 0 || trackHeight <= 0 || gutterLeft >= width) {
            return;
        }
        double markerHeight = Math.max(2.0, trackHeight / total);
        double markerWidth = Math.max(1.0, Math.min(TerminalView.SCROLLBAR_WIDTH_PX, width - gutterLeft));
        graphics.setFill(theme.searchMatchColor());
        for (Integer row : searchResult.markerRows()) {
            double markerY = Math.clamp(trackHeight * row / total, 0.0, Math.max(0.0, trackHeight - markerHeight));
            graphics.fillRect(gutterLeft, markerY, markerWidth, markerHeight);
        }
    }

    /**
     * 执行drawSearchHighlightBackground处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param theme 参数
     * @param selected 参数
     */
    private static void drawSearchHighlightBackground(
            GraphicsContext graphics,
            double x,
            double y,
            TerminalView.FontMetrics metrics,
            TerminalTheme theme,
            boolean selected) {
        int width = metrics.cellWidthPx();
        graphics.setFill(selected ? theme.searchCurrentMatchColor() : theme.searchMatchColor());
        graphics.fillRect(x, y, width, metrics.cellHeightPx());
    }

    /**
     * 执行drawSearchHighlightBorders处理
     *
     * @param graphics 参数
     * @param y 参数
     * @param metrics 指标
     * @param theme 参数
     * @param searchResult search结果
     * @param selectedSearchMatch selectedSearchMatch
     * @param row 行
     */
    private static void drawSearchHighlightBorders(
            GraphicsContext graphics,
            double y,
            TerminalView.FontMetrics metrics,
            TerminalTheme theme,
            SearchResult searchResult,
            int selectedSearchMatch,
            int row) {
        List<TerminalSession.SearchSpan> spans = searchResult.rows().get(row);
        if (spans == null) {
            return;
        }
        graphics.setLineWidth(1.0);
        for (TerminalSession.SearchSpan span : spans) {
            boolean selected = span.matchIndex() == selectedSearchMatch;
            double x = CONTENT_INSET_LEFT_PX + span.fromX() * metrics.cellWidthPx();
            int width = (span.toX() - span.fromX() + 1) * metrics.cellWidthPx();
            graphics.setStroke(selected ? theme.searchCurrentMatchBorderColor() : theme.searchMatchBorderColor());
            graphics.strokeRect(x + 0.5, y + 0.5, width, metrics.cellHeightPx());
        }
    }

    /**
     * 执行drawBlock元素处理
     *
     * @param graphics 参数
     * @param codePoint 代码点
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param color 颜色
     */
    private static void drawBlockElement(
            GraphicsContext graphics,
            int codePoint,
            double x,
            double y,
            TerminalView.FontMetrics metrics,
            Color color) {
        switch (codePoint) {
            case 0x2580 ->
                drawUpperBlock(graphics, x, y, metrics, 0.5);
            case 0x2581 ->
                drawLowerBlock(graphics, x, y, metrics, 0.125);
            case 0x2582 ->
                drawLowerBlock(graphics, x, y, metrics, 0.25);
            case 0x2583 ->
                drawLowerBlock(graphics, x, y, metrics, 0.375);
            case 0x2584 ->
                drawLowerBlock(graphics, x, y, metrics, 0.5);
            case 0x2585 ->
                drawLowerBlock(graphics, x, y, metrics, 0.625);
            case 0x2586 ->
                drawLowerBlock(graphics, x, y, metrics, 0.75);
            case 0x2587 ->
                drawLowerBlock(graphics, x, y, metrics, 0.875);
            case 0x2588 ->
                drawFullBlock(graphics, x, y, metrics);
            case 0x2589 ->
                drawLeftBlock(graphics, x, y, metrics, 0.875);
            case 0x258A ->
                drawLeftBlock(graphics, x, y, metrics, 0.75);
            case 0x258B ->
                drawLeftBlock(graphics, x, y, metrics, 0.625);
            case 0x258C ->
                drawLeftBlock(graphics, x, y, metrics, 0.5);
            case 0x258D ->
                drawLeftBlock(graphics, x, y, metrics, 0.375);
            case 0x258E ->
                drawLeftBlock(graphics, x, y, metrics, 0.25);
            case 0x258F ->
                drawLeftBlock(graphics, x, y, metrics, 0.125);
            case 0x2590 ->
                drawRightBlock(graphics, x, y, metrics, 0.5);
            case 0x2591 ->
                drawShadeBlock(graphics, x, y, metrics, color, 0.25);
            case 0x2592 ->
                drawShadeBlock(graphics, x, y, metrics, color, 0.5);
            case 0x2593 ->
                drawShadeBlock(graphics, x, y, metrics, color, 0.75);
            case 0x2594 ->
                drawUpperBlock(graphics, x, y, metrics, 0.125);
            case 0x2595 ->
                drawRightBlock(graphics, x, y, metrics, 0.125);
            case 0x2596 ->
                drawQuadrants(graphics, x, y, metrics, true, false, false, false);
            case 0x2597 ->
                drawQuadrants(graphics, x, y, metrics, false, true, false, false);
            case 0x2598 ->
                drawQuadrants(graphics, x, y, metrics, false, false, true, false);
            case 0x2599 ->
                drawQuadrants(graphics, x, y, metrics, true, true, true, false);
            case 0x259A ->
                drawQuadrants(graphics, x, y, metrics, false, true, true, false);
            case 0x259B ->
                drawQuadrants(graphics, x, y, metrics, true, false, true, true);
            case 0x259C ->
                drawQuadrants(graphics, x, y, metrics, false, true, true, true);
            case 0x259D ->
                drawQuadrants(graphics, x, y, metrics, false, false, false, true);
            case 0x259E ->
                drawQuadrants(graphics, x, y, metrics, true, false, false, true);
            case 0x259F ->
                drawQuadrants(graphics, x, y, metrics, true, true, false, true);
            default ->
                throw new IllegalArgumentException("Expected block element codepoint: " + codePoint);
        }
    }

    /**
     * 执行drawUpperBlock处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param fraction 参数
     */
    private static void drawUpperBlock(GraphicsContext graphics, double x, double y, TerminalView.FontMetrics metrics, double fraction) {
        graphics.fillRect(x, y, metrics.cellWidthPx(), blockSize(metrics.cellHeightPx(), fraction));
    }

    /**
     * 执行drawLowerBlock处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param fraction 参数
     */
    private static void drawLowerBlock(GraphicsContext graphics, double x, double y, TerminalView.FontMetrics metrics, double fraction) {
        int height = blockSize(metrics.cellHeightPx(), fraction);
        graphics.fillRect(x, y + metrics.cellHeightPx() - height, metrics.cellWidthPx(), height);
    }

    /**
     * 执行drawLeftBlock处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param fraction 参数
     */
    private static void drawLeftBlock(GraphicsContext graphics, double x, double y, TerminalView.FontMetrics metrics, double fraction) {
        graphics.fillRect(x, y, blockSize(metrics.cellWidthPx(), fraction), metrics.cellHeightPx());
    }

    /**
     * 执行drawRightBlock处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param fraction 参数
     */
    private static void drawRightBlock(GraphicsContext graphics, double x, double y, TerminalView.FontMetrics metrics, double fraction) {
        int width = blockSize(metrics.cellWidthPx(), fraction);
        graphics.fillRect(x + metrics.cellWidthPx() - width, y, width, metrics.cellHeightPx());
    }

    /**
     * 执行drawFullBlock处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     */
    private static void drawFullBlock(GraphicsContext graphics, double x, double y, TerminalView.FontMetrics metrics) {
        graphics.fillRect(x, y, metrics.cellWidthPx(), metrics.cellHeightPx());
    }

    /**
     * 执行drawShadeBlock处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param color 颜色
     * @param opacity 参数
     */
    private static void drawShadeBlock(
            GraphicsContext graphics,
            double x,
            double y,
            TerminalView.FontMetrics metrics,
            Color color,
            double opacity) {
        graphics.setFill(color.deriveColor(0, 1, 1, color.getOpacity() * opacity));
        graphics.fillRect(x, y, metrics.cellWidthPx(), metrics.cellHeightPx());
    }

    /**
     * 执行drawQuadrants处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param bottomLeft bottomLeft
     * @param bottomRight bottomRight
     * @param topLeft topLeft
     * @param topRight topRight
     */
    private static void drawQuadrants(
            GraphicsContext graphics,
            double x,
            double y,
            TerminalView.FontMetrics metrics,
            boolean bottomLeft,
            boolean bottomRight,
            boolean topLeft,
            boolean topRight) {
        int leftWidth = metrics.cellWidthPx() - blockSize(metrics.cellWidthPx(), 0.5);
        int rightWidth = blockSize(metrics.cellWidthPx(), 0.5);
        int topHeight = metrics.cellHeightPx() - blockSize(metrics.cellHeightPx(), 0.5);
        int bottomHeight = blockSize(metrics.cellHeightPx(), 0.5);
        double rightX = x + leftWidth;
        double bottomY = y + topHeight;
        if (topLeft) {
            graphics.fillRect(x, y, leftWidth, topHeight);
        }
        if (topRight) {
            graphics.fillRect(rightX, y, rightWidth, topHeight);
        }
        if (bottomLeft) {
            graphics.fillRect(x, bottomY, leftWidth, bottomHeight);
        }
        if (bottomRight) {
            graphics.fillRect(rightX, bottomY, rightWidth, bottomHeight);
        }
    }

    /**
     * 获取block大小
     *
     * @param cellSize 单元格大小
     * @param fraction 参数
     * @return 处理结果
     */
    private static int blockSize(int cellSize, double fraction) {
        return Math.max(1, (int) Math.round(cellSize * fraction));
    }

    /**
     * 执行draw文本Decorations处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param metrics 指标
     * @param style 参数
     * @param selected 参数
     * @param baseTextColor base文本颜色
     * @param textColor 文本颜色
     * @param theme 参数
     * @param faintFactor faint因子
     */
    private void drawTextDecorations(
            GraphicsContext graphics,
            double x,
            double y,
            TerminalView.FontMetrics metrics,
            MemorySegment style,
            boolean selected,
            Color baseTextColor,
            Color textColor,
            TerminalTheme theme,
            double faintFactor) {
        int underline = styleUnderline(style);
        if (underline == ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_NONE()
                && !styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_STRIKETHROUGH())
                && !styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_OVERLINE())) {
            return;
        }

        graphics.setLineWidth(1.0);
        graphics.setLineDashes(null);
        if (underline != ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_NONE()) {
            Color underlineBaseColor = selected
                    ? theme.selectionText()
                    : decorationColor(GhosttyStyle.underline_color(style), baseTextColor, theme);
            graphics.setStroke(applyOpacity(underlineBaseColor, faintFactor));
            drawUnderline(graphics, x, y + metrics.cellHeightPx() - 2.5, metrics.cellWidthPx(), underline);
        }
        graphics.setStroke(textColor);
        if (styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_STRIKETHROUGH())) {
            double strikeY = y + Math.round(metrics.cellHeightPx() * 0.55);
            graphics.strokeLine(x, strikeY, x + metrics.cellWidthPx(), strikeY);
        }
        if (styleFlag(style, ghostty_vt_h.GHOSTTY_STYLE_FLAG_OVERLINE())) {
            graphics.strokeLine(x, y + 1.5, x + metrics.cellWidthPx(), y + 1.5);
        }
        graphics.setLineWidth(1.0);
        graphics.setLineDashes(null);
    }

    /**
     * 执行drawUnderline处理
     *
     * @param graphics 参数
     * @param x 参数
     * @param y 参数
     * @param width 宽度
     * @param underline 参数
     */
    private static void drawUnderline(GraphicsContext graphics, double x, double y, double width, int underline) {
        if (underline == ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_DOUBLE()) {
            graphics.strokeLine(x, y, x + width, y);
            graphics.strokeLine(x, y + 2, x + width, y + 2);
            return;
        }
        if (underline == ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_CURLY()) {
            int points = Math.max(8, (int) Math.ceil(width) + 1);
            double[] xs = new double[points];
            double[] ys = new double[points];
            for (int i = 0; i < points; i++) {
                double progress = points == 1 ? 0.0 : i / (double) (points - 1);
                xs[i] = x + width * progress;
                ys[i] = y + 0.5 + Math.sin(progress * Math.PI * 4.0) * 1.0;
            }
            graphics.strokePolyline(xs, ys, points);
            return;
        }
        if (underline == ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_DOTTED()) {
            graphics.setFill(graphics.getStroke());
            long dotY = Math.round(y);
            double spacing = 3.0;
            double phase = 1.0;
            double endX = x + width - 1;
            for (double dotX = Math.ceil((x - phase) / spacing) * spacing + phase; dotX <= endX; dotX += spacing) {
                graphics.fillRect(dotX, dotY, 1, 1);
            }
            return;
        }
        if (underline == ghostty_vt_h.GHOSTTY_SGR_UNDERLINE_DASHED()) {
            graphics.setLineDashes(4.0, 3.0);
            graphics.strokeLine(x, y, x + width, y);
            graphics.setLineDashes(null);
            return;
        }
        graphics.strokeLine(x, y, x + width, y);
    }

    /**
     * 应用Opacity
     *
     * @param color 颜色
     * @param factor 因子
     * @return 处理结果
     */
    private static Color applyOpacity(Color color, double factor) {
        if (factor >= 1.0) {
            return color;
        }

        return color.deriveColor(0, 1, 1, color.getOpacity() * factor);
    }

    record MatchedLinkMatcher(int index, TerminalLinkMatcher link, MatchResult match, Selection selection) {

    }

    record LogicalLine(String text, List<Selection.ScreenPoint> points) {

        private static final LogicalLine EMPTY = new LogicalLine("", List.of());

        /**
         * 获取empty
         *
         * @return 处理结果
         */
        static LogicalLine empty() {
            return EMPTY;
        }

        /**
         * 获取selection
         *
         * @param start 参数
         * @param end 参数
         * @return 处理结果
         */
        Selection selection(int start, int end) {
            if (start >= end || points.isEmpty()) {
                return Selection.empty();
            }

            Selection.ScreenPoint from = nearestMappedPoint(points, start, 1);
            Selection.ScreenPoint to = nearestMappedPoint(points, end - 1, -1);
            return from == null || to == null ? Selection.empty() : Selection.linear(from, to);
        }
    }

    record SearchResult(List<Selection> matches, Map<Integer, List<SearchSpan>> rows, List<Integer> markerRows) {

        private static final SearchResult EMPTY = new SearchResult(List.of(), Map.of(), List.of());

        /**
         * 获取empty
         *
         * @return 处理结果
         */
        static SearchResult empty() {
            return EMPTY;
        }

        /**
         * 追加
         *
         * @param result 结果
         * @param matches 参数
         * @param columns 参数
         * @return 处理结果
         */
        static SearchResult append(SearchResult result, List<Selection> matches, int columns) {
            return append(result, matches, columns, List.of());
        }

        /**
         * 追加
         *
         * @param result 结果
         * @param matches 参数
         * @param columns 参数
         * @param markerRows markerRows
         * @return 处理结果
         */
        static SearchResult append(SearchResult result, List<Selection> matches, int columns,
                                   List<Integer> markerRows) {
            if (matches.isEmpty() && markerRows.isEmpty()) {
                return result;
            }

            ArrayList<Selection> allMatches = result.matches instanceof ArrayList<Selection> mutableMatches
                    ? mutableMatches
                    : new ArrayList<>(result.matches);
            HashMap<Integer, List<TerminalSession.SearchSpan>> rows = result.rows instanceof HashMap<Integer, List<SearchSpan>> mutableRows
                    ? mutableRows
                    : new HashMap<>(result.rows);
            int firstMatchIndex = allMatches.size();
            allMatches.addAll(matches);
            appendRows(rows, matches, firstMatchIndex, columns);
            return new SearchResult(allMatches, rows, List.copyOf(markerRows));
        }

        /**
         * 追加Rows
         *
         * @param rows 参数
         * @param matches 参数
         * @param firstMatchIndex firstMatch索引
         * @param columns 参数
         */
        private static void appendRows(
                Map<Integer, List<SearchSpan>> rows,
                List<Selection> matches,
                int firstMatchIndex,
                int columns) {
            for (int i = 0; i < matches.size(); i++) {
                Selection normalized = matches.get(i).normalized();
                int matchIndex = firstMatchIndex + i;
                for (int y = normalized.from().y(); y <= normalized.to().y(); y++) {
                    int fromX = y == normalized.from().y() ? normalized.from().x() : 0;
                    int toX = y == normalized.to().y() ? normalized.to().x() : Math.max(0, columns - 1);
                    rows.computeIfAbsent(y, _ -> new ArrayList<>()).add(new SearchSpan(fromX, toX, matchIndex));
                }
            }
        }

        /**
         * 匹配索引
         *
         * @param point 点
         * @return 处理结果
         */
        private int matchIndex(Selection.ScreenPoint point) {
            List<TerminalSession.SearchSpan> spans = rows.get(point.y());
            if (spans == null) {
                return -1;
            }
            for (TerminalSession.SearchSpan span : spans) {
                if (point.x() >= span.fromX() && point.x() <= span.toX()) {
                    return span.matchIndex();
                }
            }
            return -1;
        }

    }

    private record SearchSpan(int fromX, int toX, int matchIndex) {

    }

    private record CachedLinks(int viewportTop, int viewportBottom, SearchResult result) {

    }

    private record CellGrapheme(String text, boolean spacerCell) {

        /**
         * 获取empty
         *
         * @return 处理结果
         */
        private static CellGrapheme empty() {
            return new CellGrapheme("", false);
        }

        /**
         * 获取spacer
         *
         * @return 处理结果
         */
        private static CellGrapheme spacer() {
            return new CellGrapheme("", true);
        }

    }

    /**
     * 获取decoration颜色
     *
     * @param color 颜色
     * @param fallback 参数
     * @param theme 参数
     * @return 处理结果
     */
    private Color decorationColor(MemorySegment color, Color fallback, TerminalTheme theme) {
        byte tag = GhosttyStyleColor.tag(color);
        if (tag == ghostty_vt_h.GHOSTTY_STYLE_COLOR_RGB()) {
            return toFxColor(GhosttyStyleColorValue.rgb(GhosttyStyleColor.value(color)));
        }
        if (tag == ghostty_vt_h.GHOSTTY_STYLE_COLOR_PALETTE()) {
            int index = Byte.toUnsignedInt(GhosttyStyleColorValue.palette(GhosttyStyleColor.value(color)));
            List<Color> palette = theme.palette();
            return index < palette.size() ? palette.get(index) : builtInPalette.get(index);
        }
        return fallback;
    }

    /**
     * 执行renderPreedit处理
     *
     * @param graphics 参数
     * @param metrics 指标
     * @param preedit 参数
     * @param cursor 参数
     * @param theme 参数
     */
    private void renderPreedit(
            GraphicsContext graphics,
            TerminalView.FontMetrics metrics,
            KeyInput.Preedit preedit,
            MemorySegment cursor,
            TerminalTheme theme) {
        if (cursor == null || preedit.text().isEmpty()) {
            return;
        }

        int codePointCount = preedit.text().codePointCount(0, preedit.text().length());
        double x = CONTENT_INSET_LEFT_PX
                + Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_x(cursor)) * (double) metrics.cellWidthPx();
        double y = (Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_y(cursor)) - scrollOffsetRows) * metrics.cellHeightPx();
        graphics.setFont(metrics.regular());
        graphics.setFill(theme.foreground());
        graphics.fillText(preedit.text(), x, y + metrics.baselineOffsetPx());
        graphics.setStroke(theme.foreground());
        for (int i = 0; i < codePointCount; i++) {
            double cellX = x + i * (double) metrics.cellWidthPx();
            graphics.strokeLine(
                    cellX,
                    y + metrics.cellHeightPx() - 1,
                    cellX + metrics.cellWidthPx(),
                    y + metrics.cellHeightPx() - 1);
        }
        int caret = Math.clamp(preedit.caretPosition(), 0, codePointCount);
        double caretX = x + caret * (double) metrics.cellWidthPx();
        graphics.strokeLine(caretX, y + 2, caretX, y + metrics.cellHeightPx() - 2);
    }

    /**
     * 执行renderCursor处理
     *
     * @param graphics 参数
     * @param metrics 指标
     * @param colors 参数
     * @param focused 参数
     * @param theme 参数
     * @param blinkVisible blinkVisible
     * @param cursor 参数
     * @param cursorText cursor文本
     * @param cursorBold cursorBold
     * @param cursorItalic cursorItalic
     */
    private void renderCursor(
            GraphicsContext graphics,
            TerminalView.FontMetrics metrics,
            MemorySegment colors,
            boolean focused,
            TerminalTheme theme,
            boolean blinkVisible,
            MemorySegment cursor,
            String cursorText,
            boolean cursorBold,
            boolean cursorItalic) {
        if (cursor == null) {
            return;
        }
        if (focused && GhosttyRenderStateCursor.blinking(cursor) && !blinkVisible) {
            return;
        }

        Color cursorColor = GhosttyRenderStateColors.cursor_has_value(colors)
                ? toFxColor(GhosttyRenderStateColors.cursor(colors))
                : theme.cursorColor();
        double cursorPixelX = CONTENT_INSET_LEFT_PX
                + Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_x(cursor)) * (double) metrics.cellWidthPx();
        double cursorPixelY = (Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_y(cursor)) - scrollOffsetRows) * metrics.cellHeightPx();
        int cursorWidth = metrics.cellWidthPx();
        int cursorHeight = metrics.cellHeightPx();
        int cursorStyle = focused
                ? GhosttyRenderStateCursor.visual_style(cursor)
                : CURSOR_STYLE_BLOCK_HOLLOW;

        switch (cursorStyle) {
            case CURSOR_STYLE_BAR -> {
                graphics.setFill(cursorColor);
                graphics.fillRect(cursorPixelX, cursorPixelY, Math.max(1, Math.ceil(cursorWidth / 6.0)), cursorHeight);
            }
            case CURSOR_STYLE_UNDERLINE -> {
                graphics.setFill(cursorColor);
                graphics.fillRect(
                        cursorPixelX,
                        cursorPixelY + cursorHeight - Math.max(1, cursorHeight / 8.0),
                        cursorWidth,
                        Math.max(1, cursorHeight / 8.0));
            }
            case CURSOR_STYLE_BLOCK_HOLLOW -> {
                graphics.setStroke(cursorColor);
                graphics.strokeRect(
                        cursorPixelX + 0.5,
                        cursorPixelY + 0.5,
                        Math.max(0, cursorWidth - 1),
                        Math.max(0, cursorHeight - 1));
            }
            default -> {
                graphics.setFill(cursorColor.deriveColor(0, 1, 1, BLOCK_CURSOR_ALPHA));
                graphics.fillRect(cursorPixelX, cursorPixelY, cursorWidth, cursorHeight);
                if (!cursorText.isEmpty()) {
                    graphics.setFill(theme.cursorText());
                    graphics.setFont(metrics.forStyle(cursorBold, cursorItalic));
                    graphics.fillText(cursorText, cursorPixelX, cursorPixelY + metrics.baselineOffsetPx());
                }
            }
        }
    }

    /**
     * 更新Render状态
     */
    private void updateRenderState() {
        if (renderHeld) {
            return;
        }
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_render_state_update(renderState, terminal),
                "ghostty_render_state_update");
        GhosttyRenderStateCursor.size(cursorSnapshot, GhosttyRenderStateCursor.sizeof());
        requireGhosttySuccess(
                ghostty_vt_h.ghostty_render_state_get(renderState, ghostty_vt_h.GHOSTTY_RENDER_STATE_DATA_CURSOR(), cursorSnapshot),
                "ghostty_render_state_get(cursor)");
        if (GhosttyRenderStateCursor.visible(cursorSnapshot) && !GhosttyRenderStateCursor.viewport_has_value(cursorSnapshot)) {
            // Native cursor coordinates exclude overscan. Capture them at the same VT boundary as the rows.
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment x = arena.allocate(ValueLayout.JAVA_SHORT);
                MemorySegment y = arena.allocate(ValueLayout.JAVA_SHORT);
                MemorySegment scrollbar = GhosttyTerminalScrollbar.allocate(arena);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_CURSOR_X(), x),
                        "ghostty_terminal_get(cursor_x)");
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_CURSOR_Y(), y),
                        "ghostty_terminal_get(cursor_y)");
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_terminal_get(terminal, ghostty_vt_h.GHOSTTY_TERMINAL_DATA_SCROLLBAR(), scrollbar),
                        "ghostty_terminal_get(scrollbar)");
                long viewportY = Short.toUnsignedInt(y.get(ValueLayout.JAVA_SHORT, 0))
                        + GhosttyTerminalScrollbar.total(scrollbar) - GhosttyTerminalScrollbar.len(scrollbar) - GhosttyTerminalScrollbar.offset(scrollbar);
                if (viewportY >= size.rows() && viewportY < size.rows() + 2L) {
                    GhosttyRenderStateCursor.viewport_x(cursorSnapshot, x.get(ValueLayout.JAVA_SHORT, 0));
                    GhosttyRenderStateCursor.viewport_y(cursorSnapshot, (short) viewportY);
                    GhosttyRenderStateCursor.wide_tail(cursorSnapshot, false);
                    GhosttyRenderStateCursor.viewport_has_value(cursorSnapshot, true);
                }
            }
        }
        if (scrollOffsetRows != 0) {
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment overscan = GhosttyRenderStateOverscan.allocate(arena);
                requireGhosttySuccess(
                        ghostty_vt_h.ghostty_render_state_get(renderState, ghostty_vt_h.GHOSTTY_RENDER_STATE_DATA_OVERSCAN(), overscan),
                        "ghostty_render_state_get(overscan)");
                if (GhosttyRenderStateOverscan.below(overscan) == 0 || alternateScreenActive()) {
                    scrollOffsetRows = 0;
                }
            }
        }
    }

    /**
     * 获取render状态Cursor
     *
     * @param metrics 指标
     * @param height 高度
     * @return 处理结果
     */
    private MemorySegment renderStateCursor(TerminalView.FontMetrics metrics, double height) {
        if (!GhosttyRenderStateCursor.visible(cursorSnapshot)
                || !GhosttyRenderStateCursor.viewport_has_value(cursorSnapshot)
                || (Short.toUnsignedInt(GhosttyRenderStateCursor.viewport_y(cursorSnapshot)) - scrollOffsetRows) * metrics.cellHeightPx() >= height) {
            return null;
        }

        return cursorSnapshot;
    }

    /**
     * 创建地址
     *
     * @param arena 参数
     * @param operation 参数
     * @param allocator 参数
     * @return 处理结果
     */
    private static MemorySegment newAddress(Arena arena, String operation, Allocator allocator) {
        MemorySegment pointer = arena.allocate(ValueLayout.ADDRESS);
        requireGhosttySuccess(allocator.allocate(MemorySegment.NULL, pointer), operation);
        return pointer.get(ValueLayout.ADDRESS, 0);
    }

    /**
     * 转换为Fx颜色
     *
     * @param color 颜色
     * @return 处理结果
     */
    private static Color toFxColor(MemorySegment color) {
        return Color.rgb(
                Byte.toUnsignedInt(GhosttyColorRgb.r(color)),
                Byte.toUnsignedInt(GhosttyColorRgb.g(color)),
                Byte.toUnsignedInt(GhosttyColorRgb.b(color)));
    }

    /**
     * 转换为Native颜色
     *
     * @param color 颜色
     * @param allocator 参数
     * @return 处理结果
     */
    private static MemorySegment toNativeColor(Color color, SegmentAllocator allocator) {
        MemorySegment result = GhosttyColorRgb.allocate(allocator);
        GhosttyColorRgb.r(result, toNativeColorChannel(color.getRed()));
        GhosttyColorRgb.g(result, toNativeColorChannel(color.getGreen()));
        GhosttyColorRgb.b(result, toNativeColorChannel(color.getBlue()));
        return result;
    }

    /**
     * 获取nativePalette
     *
     * @param theme 参数
     * @param arena 参数
     * @return 处理结果
     */
    private MemorySegment nativePalette(TerminalTheme theme, Arena arena) {
        MemorySegment result = GhosttyColorRgb.allocateArray(PALETTE_SIZE, arena);
        List<Color> palette = theme.palette();
        for (int i = 0; i < PALETTE_SIZE; i++) {
            Color color = i < palette.size() ? palette.get(i) : builtInPalette.get(i);
            MemorySegment.copy(
                    toNativeColor(color, arena),
                    0,
                    GhosttyColorRgb.asSlice(result, i),
                    0,
                    GhosttyColorRgb.sizeof());
        }
        return result;
    }

    /**
     * 转换为Native颜色通道
     *
     * @param value 值
     * @return 处理结果
     */
    private static byte toNativeColorChannel(double value) {
        return (byte) Math.clamp((int) Math.round(value * 255), 0, 255);
    }

    /**
     * 校验GhosttySuccess
     *
     * @param result 结果
     * @param operation 参数
     */
    private static void requireGhosttySuccess(int result, String operation) {
        if (result != GHOSTTY_SUCCESS) {
            throw new IllegalStateException(operation + " failed with result=" + result);
        }
    }

    /**
     * 校验样式标志位
     *
     * @param style 样式
     * @param flag 标志位
     * @return 是否满足条件
     */
    private static boolean styleFlag(MemorySegment style, short flag) {
        return (GhosttyStyle.flags(style) & flag) != 0;
    }

    /**
     * 获取样式下划线类型
     *
     * @param style 样式
     * @return 处理结果
     */
    private static int styleUnderline(MemorySegment style) {
        return (GhosttyStyle.flags(style) & ghostty_vt_h.GHOSTTY_STYLE_UNDERLINE_MASK()) >>> 8;
    }

    /**
     * 记录行单元格数据失效；渲染状态与迭代位置偶发不同步时会导致
     * ghostty_render_state_row_cells_get系列调用返回GHOSTTY_INVALID_VALUE。
     *
     * @param data 数据字段名
     */
    private void logInvalidRowCells(String data) {
        if (!invalidRowCellsLogged) {
            invalidRowCellsLogged = true;
            JulLog.warn("ghostty_render_state_row_cells_get({}) returned GHOSTTY_INVALID_VALUE; skipping the affected row for this frame", data);
        }
    }

    /**
     * 将非法grapheme单元格降级显示为U+FFFD
     *
     * @param graphemeBuffer grapheme缓冲区
     * @param graphemeBytes grapheme字节
     * @param graphemeBytesCapacity grapheme字节容量
     */
    private void degradeInvalidGrapheme(
            MemorySegment graphemeBuffer,
            MemorySegment graphemeBytes,
            int graphemeBytesCapacity) {
        if (!invalidGraphemeLogged) {
            invalidGraphemeLogged = true;
            JulLog.warn("ghostty_render_state_row_cells_get(graphemes_utf8) returned GHOSTTY_INVALID_VALUE; rendering invalid grapheme cell as U+FFFD");
        }
        int length = Math.min(graphemeBytesCapacity, REPLACEMENT_GRAPHEME_BYTES.length);
        MemorySegment.copy(REPLACEMENT_GRAPHEME_BYTES, 0, graphemeBytes, ValueLayout.JAVA_BYTE, 0, length);
        GhosttyBuffer.ptr(graphemeBuffer, graphemeBytes);
        GhosttyBuffer.cap(graphemeBuffer, graphemeBytesCapacity);
        GhosttyBuffer.len(graphemeBuffer, length);
    }

    private static final class SelectionGestureClock {

        /**
         * 构造SelectionGestureClock实例
         */
        private SelectionGestureClock() {
        }

        /**
         * 获取now
         *
         * @return 处理结果
         */
        private static long now() {
            return HostPlatform.CURRENT.os() == HostPlatform.OS.WINDOWS
                    ? WindowsPerformanceCounter.now()
                    : System.nanoTime();
        }
    }

    private static final class WindowsPerformanceCounter {

        private static final MethodHandle QUERY_PERFORMANCE_COUNTER = Linker.nativeLinker().downcallHandle(
                SymbolLookup.libraryLookup("kernel32", Arena.global()).findOrThrow("QueryPerformanceCounter"),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));

        /**
         * 构造WindowsPerformanceCounter实例
         */
        private WindowsPerformanceCounter() {
        }

        /**
         * 获取now
         *
         * @return 处理结果
         */
        private static long now() {
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment counter = arena.allocate(ValueLayout.JAVA_LONG);
                int result = (int) QUERY_PERFORMANCE_COUNTER.invokeExact(counter);
                if (result == 0) {
                    throw new IllegalStateException("QueryPerformanceCounter failed");
                }
                return counter.get(ValueLayout.JAVA_LONG, 0);
            } catch (RuntimeException | Error exception) {
                throw exception;
            } catch (Throwable throwable) {
                throw new IllegalStateException("QueryPerformanceCounter failed", throwable);
            }
        }
    }

    @FunctionalInterface
    private interface Allocator {

        /**
         * 分配
         *
         * @param allocator 参数
         * @param out 参数
         * @return 处理结果
         */
        int allocate(MemorySegment allocator, MemorySegment out);
    }

    record ScrollbarInfo(
            long total,
            long visible,
            long offset,
            double gutterLeft,
            double height,
            double thumbY,
            double thumbHeight) {

        /**
         * 判断是否scrollable
         *
         * @return 是否满足条件
         */
        boolean scrollable() {
            return total > visible && visible > 0 && height > 0;
        }

        /**
         * 获取scrollableRows
         *
         * @return 处理结果
         */
        long scrollableRows() {
            return Math.max(0, total - visible);
        }

        /**
         * 获取movable高度
         *
         * @return 处理结果
         */
        double movableHeight() {
            return Math.max(0, height - thumbHeight);
        }

        /**
         * 判断是否包含Thumb
         *
         * @param y 参数
         * @return 是否满足条件
         */
        boolean containsThumb(double y) {
            return thumbHeight > 0 && y >= thumbY && y <= thumbY + thumbHeight;
        }

        /**
         * 获取thumbGrab比率
         *
         * @param y 参数
         * @return 处理结果
         */
        double thumbGrabRatio(double y) {
            if (thumbHeight <= 0) {
                return 0;
            }
            return Math.clamp((y - thumbY) / thumbHeight, 0.0, 1.0);
        }

        /**
         * 获取目标偏移量ForTrackPress
         *
         * @param y 参数
         * @return 处理结果
         */
        long targetOffsetForTrackPress(double y) {
            if (!scrollable()) {
                return offset;
            }

            double movableHeight = movableHeight();
            if (movableHeight == 0) {
                return 0;
            }

            double thumbTop = Math.clamp(y - thumbHeight / 2.0, 0.0, movableHeight);
            return (long) ((thumbTop / movableHeight) * scrollableRows());
        }

        /**
         * 获取目标偏移量ForDrag
         *
         * @param y 参数
         * @param thumbGrabRatio thumbGrab比率
         * @return 处理结果
         */
        long targetOffsetForDrag(double y, double thumbGrabRatio) {
            if (!scrollable()) {
                return offset;
            }

            double movableHeight = movableHeight();
            if (movableHeight == 0) {
                return 0;
            }

            double grabOffset = Math.clamp(thumbGrabRatio, 0.0, 1.0) * thumbHeight;
            double thumbTop = Math.clamp(y - grabOffset, 0.0, movableHeight);
            return (long) ((thumbTop / movableHeight) * scrollableRows());
        }

        /**
         * 获取thumbX
         *
         * @return 处理结果
         */
        double thumbX() {
            return gutterLeft + TerminalView.SCROLLBAR_MARGIN_PX;
        }
    }

    enum MouseButton {
        UNKNOWN(ghostty_vt_h.GHOSTTY_MOUSE_BUTTON_UNKNOWN()),
        LEFT(ghostty_vt_h.GHOSTTY_MOUSE_BUTTON_LEFT()),
        RIGHT(ghostty_vt_h.GHOSTTY_MOUSE_BUTTON_RIGHT()),
        MIDDLE(ghostty_vt_h.GHOSTTY_MOUSE_BUTTON_MIDDLE());

        private final int ghosttyButton;

        /**
         * 构造MouseButton实例
         *
         * @param ghosttyButton ghosttyButton
         */
        MouseButton(int ghosttyButton) {
            this.ghosttyButton = ghosttyButton;
        }

        /**
         * 获取ghosttyButton
         *
         * @return 处理结果
         */
        int ghosttyButton() {
            return ghosttyButton;
        }
    }

    enum SelectionAutoscroll {
        NONE,
        UP,
        DOWN
    }

    record BlinkState(boolean cursor, boolean text) {

        /**
         * 获取none
         *
         * @return 处理结果
         */
        static BlinkState none() {
            return new BlinkState(false, false);
        }

    }

    private record CachedKittyImage(int imageId, Image image) {

    }

    private record KittyPlacement(
            int imageId,
            int z,
            double sourceX,
            double sourceY,
            double sourceWidth,
            double sourceHeight,
            double destinationX,
            double destinationY,
            double destinationWidth,
            double destinationHeight,
            Image image) {

    }

    record CellHit(
            Selection.ScreenPoint screenPoint,
            int viewportX,
            int viewportY,
            double cellOffsetX,
            boolean hasText,
            String hyperlinkUri) {

    }

    record Size(int columns, int rows, int widthPx, int heightPx) {

    }
}

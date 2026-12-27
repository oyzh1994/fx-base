package cn.oyzh.fx.tty.ghostty;

import cn.oyzh.common.util.ArrayUtil;
import java.awt.Desktop;
import java.lang.ref.Cleaner;
import java.lang.ref.WeakReference;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.regex.Pattern;

import cn.oyzh.fx.tty.TtyTerminalUtil;
import cn.oyzh.fx.tty.ghostty.bindings.ghostty_vt_h;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.InputMethodEvent;
import javafx.scene.input.InputMethodRequests;
import javafx.scene.input.InputMethodTextRun;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.input.ScrollEvent.VerticalTextScrollUnits;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontSmoothingType;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import javafx.stage.Window;
import javafx.util.Duration;

/// A JavaFX terminal control backed by Ghostty's terminal emulator.
///
/// `TerminalView` starts a [Terminal] through a [TerminalFactory], renders its
/// output, and sends keyboard, mouse, paste, and resize input back to the
/// terminal backend.
/**
 * TerminalView 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
public final class TerminalView extends AnchorPane implements AutoCloseable {

    private static final Cleaner CLEANER = Cleaner.create();
    private static final int INITIAL_COLUMNS = 80;
    private static final int INITIAL_ROWS = 24;
    private static final short FOCUS_EVENT_MODE = 1004;
    private static final short MOUSE_ALTERNATE_SCROLL_MODE = 1007;
    private static final short BRACKETED_PASTE_MODE = 2004;
    private static final double DEFAULT_SCROLL_MULTIPLIER_Y = 40;
    static final double SCROLLBAR_WIDTH_PX = 8;
    static final double SCROLLBAR_MARGIN_PX = 1;
    private static final double MIN_SCROLLBAR_HEIGHT_PX = 30;
    static final double SCROLLBAR_ARC_PX = SCROLLBAR_WIDTH_PX;
    private static final double SCROLL_TOTAL_DELTA_EPSILON = 1e-6;
    private static final Duration BLINK_INTERVAL = Duration.millis(600);
    private static final Duration PROMPT_NAVIGATION_HIGHLIGHT_DURATION = Duration.millis(700);
    private static final Duration RENDER_HOLD_TIMEOUT = Duration.seconds(1);
    private static final Font DEFAULT_FONT = Font.font("Monospaced", 14);
    private static final TerminalLinkMatcher BUILT_IN_LINK_MATCHER = new TerminalLinkMatcher(
            Pattern.compile("(?i)\\bhttps?://(?:\\[[0-9a-f:]++\\](?::[0-9]++)?|[\\w\\-.~:/?#@!$&*+,;=%]++(?:[\\(\\[]\\w*+[\\)\\]])?+)(?<![,.])"),
            match -> openBuiltInWebPageUrl(match.group()));

    private final TerminalSession terminalSession;
    private final PtySession ptySession;
    private final ProcessOutputDrain processOutputDrain;
    private final AnimationTimer selectionAutoscroll;
    private final Timeline cursorBlinkTimeline;
    private final Timeline textBlinkTimeline;
    private final Timeline promptNavigationHighlightTimeline;
    private final Timeline renderHoldTimeout;
    private KeyInput.State keyInputState = KeyInput.initialState();
    private MouseInput.State mouseInputState = MouseInput.initialState();
    private SelectionDrag selectionDrag;
    private PointerPosition pointerPosition;
    private ActiveLink hoveredActiveLink;
    private ActiveLink renderedHoveredLink;
    private final ReadOnlyObjectWrapper<TerminalLink> hoveredLink = new ReadOnlyObjectWrapper<>(this, "hoveredLink", null);
    private int promptNavigationRow = -1;
    private int promptNavigationHighlightRow = -1;
    private boolean cursorBlinkVisible = true;
    private boolean textBlinkVisible = true;
    private TerminalSession.BlinkState blinkState = TerminalSession.BlinkState.none();
    private final SearchUi searchUi;
    private final ReadOnlyStringWrapper title;
    private final ReadOnlyStringWrapper currentDirectory;
    private final ReadOnlyObjectWrapper<Progress> progress = new ReadOnlyObjectWrapper<>(this, "progress");
    private final ReadOnlyObjectWrapper<ShellState> shellState = new ReadOnlyObjectWrapper<>(this, "shellState");
    private final ObjectProperty<Runnable> onBell = new SimpleObjectProperty<>(this, "onBell");
    private final ObjectProperty<Consumer<Notification>> onNotification = new SimpleObjectProperty<>(this, "onNotification");
    private final ObjectProperty<TerminalTheme> theme = new SimpleObjectProperty<>(this, "theme", TerminalTheme.defaults()) {
        @Override
        public void set(TerminalTheme value) {
            super.set(Objects.requireNonNull(value, "theme"));
        }
    };

    private final ObjectProperty<Font> font = new SimpleObjectProperty<>(this, "font", DEFAULT_FONT) {
        @Override
        public void set(Font value) {
            super.set(java.util.Objects.requireNonNull(value, "font"));
        }
    };
    private final BooleanProperty cursorBlinking = new SimpleBooleanProperty(this, "cursorBlinking", true);
    private final BooleanProperty copyOnSelect = new SimpleBooleanProperty(this, "copyOnSelect", false);
    private final BooleanProperty hyperlinksEnabled = new SimpleBooleanProperty(this, "hyperlinksEnabled", true);
    private final PauseTransition renderThrottle = new PauseTransition();
    private int maxRefreshRate = -1;
    private boolean useAntialiasing = true;
    private boolean renderScheduled;
    private long nextRenderNanos;
    private final StringProperty searchPromptText = new SimpleStringProperty(this, "searchPromptText", "Type to search...") {
        @Override
        public void set(String value) {
            super.set(Objects.requireNonNull(value, "searchPromptText"));
        }
    };
    private final BooleanProperty macOptionAsAlt = new SimpleBooleanProperty(this, "macOptionAsAlt", false);
    private final ObservableList<TerminalShortcut> terminalShortcuts = FXCollections.observableArrayList();
    private final ObjectProperty<Consumer<String>> osc8LinkAction = new SimpleObjectProperty<>(this, "osc8LinkAction", TerminalView::openHyperlink) {
        @Override
        public void set(Consumer<String> value) {
            super.set(Objects.requireNonNull(value, "osc8LinkAction"));
        }
    };
    private final ObservableList<TerminalLinkMatcher> linkMatchers = FXCollections.observableArrayList();
    private final ReadOnlyObjectWrapper<TerminalState> terminalState =
            new ReadOnlyObjectWrapper<>(this, "terminalState", new TerminalState.Running());
    private final ReadOnlyObjectWrapper<TerminalSize> terminalSize =
            new ReadOnlyObjectWrapper<>(this, "terminalSize", new TerminalSize(INITIAL_COLUMNS, INITIAL_ROWS));
    private final ObservableValue<Window> outputScaleWindow = sceneProperty().flatMap(Scene::windowProperty);
    private final ObservableValue<Number> outputScaleX =
            outputScaleWindow.flatMap(Window::outputScaleXProperty).orElse(1.0);
    private final ObservableValue<Number> outputScaleY =
            outputScaleWindow.flatMap(Window::outputScaleYProperty).orElse(1.0);
    private final ChangeListener<Number> outputScaleListener = (_, _, _) -> scheduleOutputScaleResize();
    private boolean outputScaleResizeScheduled;

    private final ObjectBinding<FontMetrics> fontMetrics = Bindings.createObjectBinding(() -> {
        Font font = this.font.get();
        Text text = new Text();
        text.setBoundsType(TextBoundsType.LOGICAL);
        text.setFont(font);

        double minWidth = Double.POSITIVE_INFINITY;
        double maxWidth = 0.0;
        for (int c = 32; c < 127; c++) {
            text.setText(Character.toString((char) c));
            double width = text.getLayoutBounds().getWidth();
            minWidth = Math.min(minWidth, width);
            maxWidth = Math.max(maxWidth, width);
        }

        text.setText("M_");
        Bounds bounds = text.getLayoutBounds();
        int cellWidthPx = Math.max(1, (int) Math.round(maxWidth));
        int cellHeightPx = Math.max(1, (int) Math.round(bounds.getHeight()));
        int baselineOffsetPx = (int) Math.round(-bounds.getMinY());
        baselineOffsetPx = Math.max(0, Math.min(cellHeightPx, baselineOffsetPx));
        boolean monospace = maxWidth > 0 && maxWidth - minWidth <= 0.01;
        double fontSize = monospace ? font.getSize() * cellWidthPx / maxWidth : font.getSize();
        Font regular = new Font(font.getName(), fontSize);
        List<String> lookupFamilies = Font.getFontNames(font.getFamily()).contains(font.getName())
                ? List.of(font.getFamily())
                : FontIndex.lookupFamilies(font.getName());
        Font bold = regular;
        Font italic = regular;
        Font boldItalic = regular;
        for (String lookupFamily : lookupFamilies) {
            List<String> faceNames = Font.getFontNames(lookupFamily);
            if (bold.equals(regular)) {
                Font match = Font.font(lookupFamily, FontWeight.BOLD, fontSize);
                if (faceNames.contains(match.getName())) {
                    bold = match;
                }
            }
            if (italic.equals(regular)) {
                Font match = Font.font(lookupFamily, FontPosture.ITALIC, fontSize);
                if (faceNames.contains(match.getName())) {
                    italic = match;
                }
            }
            if (boldItalic.equals(regular)) {
                Font match = Font.font(lookupFamily, FontWeight.BOLD, FontPosture.ITALIC, fontSize);
                if (faceNames.contains(match.getName())) {
                    boldItalic = match;
                }
            }
        }
        return new FontMetrics(
                regular,
                bold,
                italic,
                boldItalic,
                cellWidthPx,
                cellHeightPx,
                baselineOffsetPx);
    }, font);
    private final Canvas canvas = new ResizableCanvas(
            () -> TtyTerminalUtil.getTerminalContentInsetX()
                    + INITIAL_COLUMNS * fontMetrics.get().cellWidthPx()
                    + scrollbarReservedWidthPx(),
            () -> INITIAL_ROWS * fontMetrics.get().cellHeightPx());

    /// Creates a terminal view and opens its terminal backend.
    ///
    /// The supplied factory is invoked on a background thread.
    ///
    /// @param terminalFactory the factory used to open the terminal backend
    /// @throws NullPointerException if `terminalFactory` is `null`
    public TerminalView(TerminalFactory terminalFactory) {
        NativeLibrary.ensureLoaded();
        title = new ReadOnlyStringWrapper(this, "title", "Terminal");
        currentDirectory = new ReadOnlyStringWrapper(this, "currentDirectory", "");
        processOutputDrain = new ProcessOutputDrain(this);
        Objects.requireNonNull(terminalFactory, "terminalFactory");
        selectionAutoscroll = new AnimationTimer() {
            @Override
            public void handle(long now) {
                handleSelectionAutoscroll();
            }
        };
        cursorBlinkTimeline = new Timeline(new KeyFrame(BLINK_INTERVAL, _ -> tickCursorBlink()));
        cursorBlinkTimeline.setCycleCount(Animation.INDEFINITE);
        textBlinkTimeline = new Timeline(new KeyFrame(BLINK_INTERVAL, _ -> tickTextBlink()));
        textBlinkTimeline.setCycleCount(Animation.INDEFINITE);
        renderThrottle.setOnFinished(_ -> {
            renderScheduled = false;
            nextRenderNanos = System.nanoTime() + frameIntervalNanos();
            render();
        });
        promptNavigationHighlightTimeline = new Timeline(new KeyFrame(PROMPT_NAVIGATION_HIGHLIGHT_DURATION, _ -> clearPromptNavigationHighlight()));
        TerminalView.FontMetrics initialFontMetrics = fontMetrics.get();
        WeakReference<TerminalView> viewRef = new WeakReference<>(this);
        Consumer<Consumer<TerminalView>> withView = withView(viewRef);
        terminalSession = new TerminalSession(
                INITIAL_COLUMNS,
                INITIAL_ROWS,
                initialFontMetrics,
                bytes -> {
                    TerminalView view = viewRef.get();
                    if (view != null) {
                        view.writeBytes(bytes);
                    }
                },
                newTitle -> withView.accept(view -> view.title.set(newTitle)),
                newCurrentDirectory -> withView.accept(view -> view.currentDirectory.set(newCurrentDirectory)),
                notification -> withView.accept(view -> {
                    Consumer<Notification> handler = view.onNotification.get();
                    if (handler != null) {
                        handler.accept(notification);
                    }
                }),
                progress -> withView.accept(view -> {
                    if (view.terminalState.get() instanceof TerminalState.Running) {
                        view.progress.set(progress);
                    }
                }),
                state -> withView.accept(view -> view.shellState.set(state)),
                () -> withView.accept(view -> {
                    Runnable handler = view.onBell.get();
                    if (handler != null) {
                        handler.run();
                    }
                }),
                held -> {
                    TerminalView view = viewRef.get();
                    if (view != null) {
                        view.handleRenderHold(held);
                    }
                });
        renderHoldTimeout = new Timeline(new KeyFrame(RENDER_HOLD_TIMEOUT, _ -> terminalSession.releaseRenderHold()));
        terminalShortcuts.addAll(defaultTerminalShortcuts());
        linkMatchers.addAll(defaultLinkMatchers());

        setFocusTraversable(true);
        searchUi = new SearchUi(
                terminalSession,
                font,
                searchPromptText,
                widthProperty(),
                () -> refreshHover(false),
                this::render,
                this::closeSearch);
        applySearchTheme();
        getChildren().add(canvas);
        AnchorPane.setTopAnchor(canvas, 0.0);
        AnchorPane.setRightAnchor(canvas, 0.0);
        AnchorPane.setBottomAnchor(canvas, 0.0);
        AnchorPane.setLeftAnchor(canvas, 0.0);
        getChildren().add(searchUi.view());
        AnchorPane.setTopAnchor(searchUi.view(), 8.0);
        AnchorPane.setRightAnchor(searchUi.view(), 8.0);
        widthProperty().addListener((_, _, _) -> handleResize());
        heightProperty().addListener((_, _, _) -> handleResize());
        outputScaleX.addListener(outputScaleListener);
        outputScaleY.addListener(outputScaleListener);
        fontMetrics.addListener((_, oldMetrics, newMetrics) -> {
            if (oldMetrics == null
                    || oldMetrics.cellWidthPx() != newMetrics.cellWidthPx()
                    || oldMetrics.cellHeightPx() != newMetrics.cellHeightPx()) {
                handleResize();
            } else {
                redrawNow();
            }
        });
        linkMatchers.addListener((ListChangeListener<TerminalLinkMatcher>) _ -> {
            terminalSession.clearLinkCache();
            refreshHover(false);
            redrawNow();
        });
        cursorBlinking.addListener((_, _, value) -> {
            terminalSession.setCursorBlinking(value);
            cursorBlinkVisible = true;
            updateBlinkTimelines();
            redraw();
        });
        theme.addListener((_, _, value) -> {
            terminalSession.applyTheme(value);
            applySearchTheme();
            redrawNow();
        });
        focusedProperty().addListener((_, _, focused) -> handleFocusChange(focused));
        setOnMousePressed(this::handleMousePressed);
        setOnMouseDragged(this::handleMouseDragged);
        setOnMouseMoved(this::handleMouseMoved);
        setOnMouseReleased(this::handleMouseReleased);
        setOnMouseExited(this::handleMouseExited);
        setOnMouseClicked(this::handleMouseClicked);
        addEventHandler(ScrollEvent.SCROLL_STARTED, this::handleScrollStarted);
        addEventHandler(ScrollEvent.SCROLL_FINISHED, this::handleScrollFinished);
        setOnScroll(this::handleScroll);
        addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (!event.isConsumed() && handleTerminalShortcut(event)) {
                event.consume();
            }
        });
        setOnKeyPressed(this::handleKeyPressed);
        setOnKeyReleased(this::handleKeyReleased);
        setOnKeyTyped(this::handleKeyTyped);
        setOnInputMethodTextChanged(this::handleInputMethodTextChanged);
        setInputMethodRequests(new TerminalInputMethodRequests());
        setCursor(terminalSession.mouseCursor());
        sceneProperty().addListener((_, _, _) -> {
            updateBlinkTimelines();
            updatePromptNavigationHighlightTimeline();
        });
        terminalSession.applyTheme(getTheme());
        ptySession = new PtySession(
                terminalFactory,
                INITIAL_COLUMNS,
                INITIAL_ROWS,
                processOutputDrain::requestDrain);
        resize(prefWidth(-1), prefHeight(-1));
        redraw();
        processOutputDrain.start();

        // The view only owns the process lifecycle directly. Native terminal resources stay alive as long as the
        // terminal view is reachable so an already-rendered view can still be queried/filtered/interacted with
        // after close().
        CLEANER.register(this, new Cleanup(terminalSession, ptySession));
    }

    /// Returns the font used to measure and render terminal cells.
    ///
    /// @return the terminal font
    public Font getFont() {
        return font.get();
    }

    /// Sets the font used to measure and render terminal cells.
    ///
    /// @param value the terminal font
    /// @throws NullPointerException if `value` is `null`
    public void setFont(Font value) {
        font.set(value);
    }

    /// The font used to measure and render terminal cells.
    ///
    /// @return the font property
    public ObjectProperty<Font> fontProperty() {
        return font;
    }

    /// Returns whether the cursor may blink when the terminal requests blinking.
    ///
    /// @return whether cursor blinking is enabled
    public boolean isCursorBlinking() {
        return cursorBlinking.get();
    }

    /// Sets whether the cursor may blink when the terminal requests blinking.
    ///
    /// @param value whether cursor blinking is enabled
    public void setCursorBlinking(boolean value) {
        cursorBlinking.set(value);
    }

    /// Whether the cursor may blink when the terminal requests blinking.
    ///
    /// @return the cursor blinking property
    public BooleanProperty cursorBlinkingProperty() {
        return cursorBlinking;
    }

    /// Returns the placeholder text shown in the search field.
    ///
    /// @return the search prompt text
    public String getSearchPromptText() {
        return searchPromptText.get();
    }

    /// Sets the placeholder text shown in the search field.
    ///
    /// @param value the search prompt text
    /// @throws NullPointerException if `value` is `null`
    public void setSearchPromptText(String value) {
        searchPromptText.set(value);
    }

    /// The placeholder text shown in the search field.
    ///
    /// @return the search prompt text property
    public StringProperty searchPromptTextProperty() {
        return searchPromptText;
    }

    /// Returns the terminal theme.
    ///
    /// @return the terminal theme
    public TerminalTheme getTheme() {
        return theme.get();
    }

    /// Sets the terminal theme.
    ///
    /// @param value the terminal theme
    /// @throws NullPointerException if `value` is `null`
    public void setTheme(TerminalTheme value) {
        theme.set(value);
    }

    /// The terminal theme.
    ///
    /// @return the theme property
    public ObjectProperty<TerminalTheme> themeProperty() {
        return theme;
    }

    /// Returns whether Option is sent as Alt on macOS.
    ///
    /// @return whether Option is sent as Alt on macOS
    public boolean isMacOptionAsAlt() {
        return macOptionAsAlt.get();
    }

    /// Sets whether Option is sent as Alt on macOS.
    ///
    /// @param value whether Option is sent as Alt on macOS
    public void setMacOptionAsAlt(boolean value) {
        macOptionAsAlt.set(value);
    }

    /// Whether Option is sent as Alt on macOS.
    ///
    /// @return the macOS Option-as-Alt property
    public BooleanProperty macOptionAsAltProperty() {
        return macOptionAsAlt;
    }

    /// Returns whether the terminal application has enabled mouse tracking.
    ///
    /// @return whether mouse tracking is enabled
    public boolean isMouseTrackingEnabled() {
        return terminalSession.mouseTrackingEnabled();
    }

    /// Returns the default terminal shortcuts for this view.
    ///
    /// The returned list is immutable. Shortcut actions are bound to this
    /// `TerminalView` instance.
    ///
    /// @return the immutable default terminal shortcut list
    public List<TerminalShortcut> defaultTerminalShortcuts() {
        if (HostPlatform.CURRENT.os() == HostPlatform.OS.MACOS) {
            return List.of(
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.ENTER), this::searchNextInField),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.ENTER, KeyCombination.SHIFT_DOWN), this::searchPreviousInField),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.UP), this::searchNextInField),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.DOWN), this::searchPreviousInField),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.ESCAPE), this::closeSearch),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.C, KeyCombination.META_DOWN), () -> isTerminalFocused() && copySelection()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.V, KeyCombination.META_DOWN), () -> isTerminalFocused() && pasteClipboard()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.A, KeyCombination.META_DOWN), () -> isTerminalFocused() && selectAll()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.F, KeyCombination.META_DOWN), this::openSearch),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.G, KeyCombination.META_DOWN), this::searchNext),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.G, KeyCombination.META_DOWN, KeyCombination.SHIFT_DOWN), this::searchPrevious),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.LEFT, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionLeft()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.RIGHT, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionRight()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.UP, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionUp()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionDown()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_UP, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionPageUp()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionPageDown()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.HOME, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionHome()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.END, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionEnd()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_UP, KeyCombination.META_DOWN), () -> isTerminalFocused() && scrollViewportPageUp()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_DOWN, KeyCombination.META_DOWN), () -> isTerminalFocused() && scrollViewportPageDown()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.HOME, KeyCombination.META_DOWN), () -> isTerminalFocused() && scrollViewportToTop()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.END, KeyCombination.META_DOWN), () -> isTerminalFocused() && scrollViewportToBottom()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.UP, KeyCombination.META_DOWN), () -> isTerminalFocused() && scrollViewportToPreviousPrompt()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.DOWN, KeyCombination.META_DOWN), () -> isTerminalFocused() && scrollViewportToNextPrompt()),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.LEFT, KeyCombination.ALT_DOWN), () -> isTerminalFocused() && sendEsc("b")),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.RIGHT, KeyCombination.ALT_DOWN), () -> isTerminalFocused() && sendEsc("f")),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.LEFT, KeyCombination.META_DOWN), () -> isTerminalFocused() && sendText("\u0001")),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.RIGHT, KeyCombination.META_DOWN), () -> isTerminalFocused() && sendText("\u0005")),
                    new TerminalShortcut(new KeyCodeCombination(KeyCode.BACK_SPACE, KeyCombination.META_DOWN), () -> isTerminalFocused() && sendText("\u0015")));
        }
        return List.of(
                new TerminalShortcut(new KeyCodeCombination(KeyCode.ENTER), this::searchNextInField),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.ENTER, KeyCombination.SHIFT_DOWN), this::searchPreviousInField),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.UP), this::searchNextInField),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.DOWN), this::searchPreviousInField),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.ESCAPE), this::closeSearch),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN), () -> isTerminalFocused() && copySelection()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_DOWN), () -> isTerminalFocused() && pasteClipboard()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.A, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && selectAll()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN), this::openSearch),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.LEFT, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionLeft()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.RIGHT, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionRight()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.UP, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionUp()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionDown()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_UP, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionPageUp()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionPageDown()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.HOME, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionHome()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.END, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && extendSelectionEnd()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_UP, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && scrollViewportPageUp()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.PAGE_DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && scrollViewportPageDown()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.HOME, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && scrollViewportToTop()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.END, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && scrollViewportToBottom()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.UP, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && scrollViewportToPreviousPrompt()),
                new TerminalShortcut(new KeyCodeCombination(KeyCode.DOWN, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN), () -> isTerminalFocused() && scrollViewportToNextPrompt()));
    }

    /// Returns the default terminal link matchers for this view.
    ///
    /// The returned list is immutable. The default list includes the built-in
    /// web URL matcher.
    ///
    /// @return the immutable default terminal link matcher list
    public List<TerminalLinkMatcher> defaultLinkMatchers() {
        return List.of(BUILT_IN_LINK_MATCHER);
    }

    /// Returns the terminal shortcuts.
    ///
    /// The list is mutable. Shortcuts are tried in list order.
    ///
    /// @return the mutable terminal shortcut list
    public ObservableList<TerminalShortcut> getTerminalShortcuts() {
        return terminalShortcuts;
    }

    /// Returns the OSC 8 link action handler.
    ///
    /// This handler is invoked when the user activates an OSC 8 hyperlink.
    /// The default handler opens the URI in the system browser.
    ///
    /// @return the OSC 8 link action handler
    public Consumer<String> getOsc8LinkAction() {
        return osc8LinkAction.get();
    }

    /// Sets the OSC 8 link action handler.
    ///
    /// @param action the handler that receives the hyperlink URI
    /// @throws NullPointerException if {@code action} is {@code null}
    public void setOsc8LinkAction(Consumer<String> action) {
        osc8LinkAction.set(action);
    }

    /// The OSC 8 link action property.
    ///
    /// @return the OSC 8 link action property
    public ObjectProperty<Consumer<String>> osc8LinkActionProperty() {
        return osc8LinkAction;
    }

    /// Returns the currently hovered terminal link, or {@code null} if no link is hovered.
    ///
    /// @return the hovered terminal link, or {@code null}
    public TerminalLink getHoveredLink() {
        return hoveredLink.get();
    }

    /// The hovered terminal link property. Becomes non-null when the mouse hovers over a link
    /// and returns to {@code null} when the mouse leaves.
    ///
    /// @return the read-only hovered terminal link property
    public ReadOnlyObjectProperty<TerminalLink> hoveredLinkProperty() {
        return hoveredLink.getReadOnlyProperty();
    }

    /// Returns the terminal link matchers.
    ///
    /// The list is mutable. Matchers are tried in list order. The default list
    /// includes the built-in web URL matcher.
    ///
    /// @return the mutable terminal link matcher list
    public ObservableList<TerminalLinkMatcher> getLinkMatchers() {
        return linkMatchers;
    }

    /// Returns the terminal title.
    ///
    /// @return the terminal title
    public String getTitle() {
        return title.get();
    }

    /// The terminal title reported by the terminal backend.
    ///
    /// @return the read-only title property
    public ReadOnlyStringProperty titleProperty() {
        return title.getReadOnlyProperty();
    }

    /// Returns the terminal current directory reported by OSC 7/9/1337.
    ///
    /// The value is the raw string stored by Ghostty. OSC 7 usually reports a
    /// `file://` URI, while OSC 9 and OSC 1337 usually report a bare path.
    ///
    /// @return the terminal current directory, or an empty string when unset
    public String getCurrentDirectory() {
        return currentDirectory.get();
    }

    /// The raw terminal current directory reported by OSC 7/9/1337.
    ///
    /// @return the read-only current directory property
    public ReadOnlyStringProperty currentDirectoryProperty() {
        return currentDirectory.getReadOnlyProperty();
    }

    /// Returns the handler invoked when the terminal rings the bell.
    ///
    /// @return the bell handler, or `null`
    public Runnable getOnBell() {
        return onBell.get();
    }

    /// Sets the handler invoked when the terminal rings the bell.
    ///
    /// @param value the bell handler, or `null`
    public void setOnBell(Runnable value) {
        onBell.set(value);
    }

    /// The handler invoked when the terminal rings the bell.
    ///
    /// @return the bell handler property
    public ObjectProperty<Runnable> onBellProperty() {
        return onBell;
    }

    /// Returns the handler invoked when the terminal application requests a notification.
    ///
    /// @return the notification handler, or `null`
    public Consumer<Notification> getOnNotification() {
        return onNotification.get();
    }

    /// Sets the handler invoked when the terminal application requests a notification.
    ///
    /// The handler runs on the JavaFX application thread. GhosttyFX does not
    /// prescribe how the notification is presented.
    ///
    /// @param value the notification handler, or `null`
    public void setOnNotification(Consumer<Notification> value) {
        onNotification.set(value);
    }

    /// The handler invoked when the terminal application requests a notification.
    ///
    /// @return the notification handler property
    public ObjectProperty<Consumer<Notification>> onNotificationProperty() {
        return onNotification;
    }

    /// Returns the current progress indication.
    ///
    /// @return the progress indication, or `null` when none is active
    public Progress getProgress() {
        return progress.get();
    }

    /// The current progress indication.
    ///
    /// @return the read-only progress property
    public ReadOnlyObjectProperty<Progress> progressProperty() {
        return progress.getReadOnlyProperty();
    }

    /// Returns the latest command lifecycle step reported by shell integration.
    ///
    /// @return the reported shell state, or `null` until the first marker arrives
    public ShellState getShellState() {
        return shellState.get();
    }

    /// The latest command lifecycle step reported by shell integration.
    ///
    /// The initial value is `null`. Updates run on the JavaFX application thread.
    /// Shells may omit steps or repeat prompts; the property reflects the latest reported
    /// step without inferring command history. The terminal backend's lifecycle is
    /// available separately through [#terminalStateProperty()].
    ///
    /// @return the read-only shell state property
    public ReadOnlyObjectProperty<ShellState> shellStateProperty() {
        return shellState.getReadOnlyProperty();
    }

    /// Returns the terminal backend state.
    ///
    /// @return the terminal backend state
    public TerminalState getTerminalState() {
        return terminalState.get();
    }

    /// The terminal backend state.
    ///
    /// @return the read-only terminal state property
    public ReadOnlyObjectProperty<TerminalState> terminalStateProperty() {
        return terminalState.getReadOnlyProperty();
    }

    /// Returns the terminal grid size.
    ///
    /// @return the terminal grid size
    public TerminalSize getTerminalSize() {
        return terminalSize.get();
    }

    /// The terminal grid size measured in character cells.
    ///
    /// @return the read-only terminal size property
    public ReadOnlyObjectProperty<TerminalSize> terminalSizeProperty() {
        return terminalSize.getReadOnlyProperty();
    }

    @Override
    public void close() {
        // Closing the view is a process-lifecycle operation only. Native terminal state stays available until the
        // view itself becomes unreachable so the last rendered view can still be queried or shown.
        ptySession.close();
    }

    /**
     * 调度输出ScaleResize
     */
    private void scheduleOutputScaleResize() {
        if (outputScaleResizeScheduled) {
            return;
        }
        outputScaleResizeScheduled = true;
        Platform.runLater(() -> {
            outputScaleResizeScheduled = false;
            handleResize();
        });
    }

    /**
     * 处理Resize
     */
    private void handleResize() {
        TerminalView.FontMetrics metrics = fontMetrics.get();
        TerminalSession.Size size = terminalSession.resize(
                getWidth(),
                getHeight(),
                metrics,
                scrollbarReservedWidthPx(),
                outputScaleX.getValue().doubleValue(),
                outputScaleY.getValue().doubleValue());
        if (size == null) {
            refreshHover(true);
            return;
        }

        TerminalSize currentTerminalSize = terminalSize.get();
        if (currentTerminalSize.columns() != size.columns() || currentTerminalSize.rows() != size.rows()) {
            terminalSize.set(new TerminalSize(size.columns(), size.rows()));
        }
        writeCommand(new PtySession.ResizePty(
                size.columns(),
                size.rows(),
                size.widthPx(),
                size.heightPx()));
        refreshHover(false);
        if (searchUi.visible()) {
            searchUi.refresh();
            return;
        }
        redraw();
    }

    /**
     * 处理FocusChange
     *
     * @param focused 参数
     */
    private void handleFocusChange(boolean focused) {
        if (!focused) {
            KeyInput.State nextKeyInputState = KeyInput.onFocusLost(keyInputState);
            MouseInput.State nextMouseInputState = MouseInput.onFocusLost(mouseInputState);
            pointerPosition = null;
            clearHover(false);
            terminalSession.resetSelectionGesture();
            stopSelectionAutoscroll();
            if (!nextKeyInputState.equals(keyInputState) || !nextMouseInputState.equals(mouseInputState)) {
                keyInputState = nextKeyInputState;
                mouseInputState = nextMouseInputState;
            }
        }
        redraw();

        if (!terminalSession.readMode(FOCUS_EVENT_MODE)) {
            return;
        }

        writeBytes(terminalSession.encodeFocus(focused));
    }

    /**
     * 处理键Pressed
     *
     * @param event 事件
     */
    private void handleKeyPressed(KeyEvent event) {
        if (event.isConsumed() || event.getTarget() != this) {
            return;
        }
        if (applyTransition(KeyInput.onKeyPressed(
                keyInputState,
                HostPlatform.CURRENT,
                isMacOptionAsAlt(),
                snapshot(event)))) {
            event.consume();
        }
    }

    /**
     * 处理键Released
     *
     * @param event 事件
     */
    private void handleKeyReleased(KeyEvent event) {
        if (event.getTarget() != this) {
            return;
        }
        if (applyTransition(KeyInput.onKeyReleased(keyInputState, snapshot(event)))) {
            event.consume();
        }
    }

    /**
     * 处理键Typed
     *
     * @param event 事件
     */
    private void handleKeyTyped(KeyEvent event) {
        if (event.getTarget() != this) {
            return;
        }
        if (applyTransition(KeyInput.onKeyTyped(
                keyInputState,
                HostPlatform.CURRENT,
                event.isMetaDown(),
                event.getCharacter()))) {
            event.consume();
        }
    }

    /**
     * 处理输入方法文本Changed
     *
     * @param event 事件
     */
    private void handleInputMethodTextChanged(InputMethodEvent event) {
        if (event.getTarget() != this) {
            return;
        }
        StringBuilder composedText = new StringBuilder();
        for (InputMethodTextRun run : event.getComposed()) {
            composedText.append(run.getText());
        }
        if (applyTransition(KeyInput.onInputMethodTextChanged(
                keyInputState,
                composedText.toString(),
                event.getCaretPosition(),
                event.getCommitted()))) {
            event.consume();
        }
    }

    /**
     * 处理鼠标Pressed
     *
     * @param event 事件
     */
    private void handleMousePressed(MouseEvent event) {
        requestFocus();
        event.consume();
        pointerPosition = new PointerPosition(event.getX(), event.getY());
        refreshHover(false);
        if (event.getButton() == MouseButton.PRIMARY && isInScrollbar(event.getX())) {
            handleScrollbarPress(event.getY());
            return;
        }

        if (isMouseTrackingEnabled() && !isInScrollbar(event.getX())) {
            setScrollbarHovered(false);
            clearHover(true);
            clearSelection();
            terminalSession.resetSelectionGesture();
            stopSelectionAutoscroll();
            mouseInputState = mouseInputState.withPressGesture(null);
            writeReportedMousePress(event);
            return;
        }

        if (event.getButton() != MouseButton.PRIMARY || isInScrollbar(event.getX())) {
            return;
        }

        TerminalSession.CellHit hit = contentHit(event);
        if (hit == null) {
            mouseInputState = mouseInputState.withPressGesture(null);
            clearHover(true);
            terminalSession.resetSelectionGesture();
            stopSelectionAutoscroll();
            return;
        }

        mouseInputState = mouseInputState.withPressGesture(new MouseInput.PressGesture(
                TerminalSession.MouseButton.LEFT,
                hit.screenPoint(),
                activeLink(hit)));
        clearRenderedHover(false);
        selectionDrag = null;
        terminalSession.selectionGesturePress(hit, event.getX(), event.getY(), fontMetrics.get());
        updateSelectionAutoscroll();
        redraw();
    }

    /**
     * 处理鼠标Dragged
     *
     * @param event 事件
     */
    private void handleMouseDragged(MouseEvent event) {
        event.consume();
        pointerPosition = new PointerPosition(event.getX(), event.getY());
        refreshHover(false);
        if (mouseInputState.scrollbarDragging()) {
            if (!event.isPrimaryButtonDown()) {
                stopScrollbarDrag();
                refreshHover(event);
                return;
            }

            dragScrollbarTo(event.getY());
            return;
        }

        if (isMouseTrackingEnabled() && !isInScrollbar(event.getX())) {
            setScrollbarHovered(false);
            writeReportedMouseMotion(event);
            return;
        }

        MouseInput.PressGesture pressGesture = mouseInputState.pressGesture();
        if (!event.isPrimaryButtonDown() || pressGesture == null || pressGesture.button() != TerminalSession.MouseButton.LEFT) {
            return;
        }

        TerminalSession.CellHit hit = selectionHit(event);
        if (hit == null) {
            clearRenderedHover(true);
            return;
        }

        clearRenderedHover(false);
        boolean rectangle = isRectangleSelection(event);
        selectionDrag = new SelectionDrag(event.getX(), event.getY(), rectangle);
        terminalSession.selectionGestureDrag(hit, event.getX(), event.getY(), rectangle, fontMetrics.get(), getHeight());
        updateSelectionAutoscroll();
        redraw();
    }

    /**
     * 处理鼠标Moved
     *
     * @param event 事件
     */
    private void handleMouseMoved(MouseEvent event) {
        event.consume();
        refreshHover(event);
        if (isMouseTrackingEnabled() && !isInScrollbar(event.getX())) {
            setScrollbarHovered(false);
            writeReportedMouseMotion(event);
            return;
        }
    }

    /**
     * 处理鼠标Released
     *
     * @param event 事件
     */
    private void handleMouseReleased(MouseEvent event) {
        event.consume();
        pointerPosition = new PointerPosition(event.getX(), event.getY());
        stopScrollbarDrag();

        if (isMouseTrackingEnabled() && !isInScrollbar(event.getX())) {
            setScrollbarHovered(false);
            clearHover(true);
            writeReportedMouseRelease(event);
            mouseInputState = mouseInputState.withPressGesture(null);
            terminalSession.resetSelectionGesture();
            stopSelectionAutoscroll();
            return;
        }

        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }

        MouseInput.PressGesture releasedGesture = mouseInputState.pressGesture();
        mouseInputState = mouseInputState.withPressGesture(null);
        stopSelectionAutoscroll();
        if (releasedGesture == null) {
            refreshHover(event);
            return;
        }

        TerminalSession.CellHit hit = contentHit(event);
        terminalSession.selectionGestureRelease(hit);
        if (copyOnSelect.get() && terminalSession.hasSelection()) {
            copySelection(false);
        }
        if (terminalSession.selectionGestureClickCount() == 1
                && !terminalSession.selectionGestureDragged()
                && hit != null
                && releasedGesture.link() != null
                && releasedGesture.anchor().equals(hit.screenPoint())
                && releasedGesture.link().sameTarget(activeLink(hit))
                && isLinkOpenModifierDown(event)) {
            releasedGesture.link().action().run();
        }
        refreshHover(event);
    }

    /**
     * 处理鼠标Exited
     *
     * @param event 事件
     */
    private void handleMouseExited(MouseEvent event) {
        event.consume();
        pointerPosition = null;
        setScrollbarHovered(false);
        clearHover(true);
        if (isMouseTrackingEnabled() && anyMouseButtonDown(event)) {
            writeReportedMouseMotion(event);
        }
    }

    /**
     * 处理鼠标Clicked
     *
     * @param event 事件
     */
    private void handleMouseClicked(MouseEvent event) {
        event.consume();
    }

    /**
     * 处理ScrollStarted
     *
     * @param event 事件
     */
    private void handleScrollStarted(ScrollEvent event) {
        mouseInputState = MouseInput.startScrollGesture(mouseInputState);
        event.consume();
    }

    /**
     * 处理ScrollFinished
     *
     * @param event 事件
     */
    private void handleScrollFinished(ScrollEvent event) {
        mouseInputState = MouseInput.stopScrollGesture(mouseInputState);
        event.consume();
    }

    /**
     * 处理Scroll
     *
     * @param event 事件
     */
    private void handleScroll(ScrollEvent event) {
        event.consume();
        pointerPosition = new PointerPosition(event.getX(), event.getY());
        refreshHover(false);
        boolean overContent = !isInScrollbar(event.getX());
        boolean discrete = isDiscreteWheelScroll(mouseInputState.scrollGestureActive(), event);
        if (discrete) {
            double tickDelta = discreteScrollDeltaTicks(event);
            if (tickDelta == 0) {
                return;
            }

            MouseInput.ScrollUpdate scrollUpdate = MouseInput.accumulateDiscreteScroll(mouseInputState, tickDelta);
            mouseInputState = scrollUpdate.state();
            int wholeTicks = scrollUpdate.lineDelta();
            if (wholeTicks == 0) {
                return;
            }

            boolean mouseTrackingEnabled = overContent && isMouseTrackingEnabled();
            boolean wroteToApplication = false;
            if (mouseTrackingEnabled) {
                wroteToApplication = writeBytes(terminalSession.encodeMouseScroll(
                        event.getX(),
                        event.getY(),
                        wholeTicks,
                        eventModifiers(event),
                        getWidth(),
                        getHeight(),
                        fontMetrics.get(),
                        scrollbarReservedWidthPx()));
            }
            if (!wroteToApplication && alternateScrollEnabled(overContent)) {
                wroteToApplication = writeAlternateScrollKeys(wholeTicks, eventModifiers(event));
            }
            if (!wroteToApplication) {
                scrollViewportBy(-wholeTicks);
            }
            return;
        }

        double deltaRows = smoothScrollDeltaRows(event);
        if (!Double.isFinite(deltaRows) || deltaRows == 0) {
            return;
        }

        boolean mouseTrackingEnabled = overContent && isMouseTrackingEnabled();
        if (!mouseTrackingEnabled && !alternateScrollEnabled(overContent)) {
            promptNavigationRow = -1;
            terminalSession.scrollViewportSmoothlyBy(-deltaRows);
            refreshHover(false);
            redraw();
            return;
        }

        MouseInput.ScrollUpdate scrollUpdate = MouseInput.accumulateSmoothScroll(mouseInputState, deltaRows);
        mouseInputState = scrollUpdate.state();
        int wholeRows = scrollUpdate.lineDelta();
        if (wholeRows == 0) {
            return;
        }

        boolean wroteToApplication = false;
        if (mouseTrackingEnabled) {
            wroteToApplication = writeBytes(terminalSession.encodeMouseScroll(
                    event.getX(),
                    event.getY(),
                    wholeRows,
                    eventModifiers(event),
                    getWidth(),
                    getHeight(),
                    fontMetrics.get(),
                    scrollbarReservedWidthPx()));
        }
        if (!wroteToApplication && alternateScrollEnabled(overContent)) {
            wroteToApplication = writeAlternateScrollKeys(wholeRows, eventModifiers(event));
        }
        if (!wroteToApplication) {
            scrollViewportBy(-wholeRows);
        }
    }

    /**
     * 判断是否alternateScrollEnabled
     *
     * @param overContent overContent
     * @return 是否满足条件
     */
    private boolean alternateScrollEnabled(boolean overContent) {
        return overContent
                && terminalSession.alternateScreenActive()
                && terminalSession.readMode(MOUSE_ALTERNATE_SCROLL_MODE);
    }

    /**
     * 写入AlternateScrollKeys
     *
     * @param deltaRows deltaRows
     * @param mods 参数
     * @return 是否满足条件
     */
    private boolean writeAlternateScrollKeys(int deltaRows, short mods) {
        KeyCode code = deltaRows > 0 ? KeyCode.UP : KeyCode.DOWN;
        KeyInput.KeyClassification classification = KeyInput.classify(code);
        KeyInput.EncodeOutput output = new KeyInput.EncodeOutput(
                code,
                ghostty_vt_h.GHOSTTY_KEY_ACTION_PRESS(),
                classification.ghosttyKey(),
                mods,
                (short) 0,
                classification.unshiftedCodepoint(),
                "",
                false);
        boolean wroteToPty = false;
        for (int i = 0; i < Math.abs(deltaRows); i++) {
            wroteToPty |= writeBytes(terminalSession.encode(output, isMacOptionAsAlt()));
        }
        if (wroteToPty) {
            clearSelection();
            terminalSession.scrollViewportToBottom();
            refreshHover(false);
            redraw();
        }
        return wroteToPty;
    }

    /**
     * 处理ScrollbarPress
     *
     * @param y 参数
     * @return 是否满足条件
     */
    private boolean handleScrollbarPress(double y) {
        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        if (scrollbar == null || !scrollbar.scrollable()) {
            return false;
        }

        if (scrollbar.containsThumb(y)) {
            mouseInputState = MouseInput.startScrollbarDrag(mouseInputState, scrollbar.thumbGrabRatio(y));
            return true;
        }

        scrollViewportTo(scrollbar.targetOffsetForTrackPress(y));
        TerminalSession.ScrollbarInfo updatedScrollbar = scrollbarInfo();
        if (updatedScrollbar != null && updatedScrollbar.scrollable()) {
            mouseInputState = MouseInput.startScrollbarDrag(mouseInputState, updatedScrollbar.thumbGrabRatio(y));
        }
        return true;
    }

    /**
     * 判断是否dragScrollbarTo
     *
     * @param y 参数
     * @return 是否满足条件
     */
    private boolean dragScrollbarTo(double y) {
        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        if (scrollbar == null || !scrollbar.scrollable()) {
            mouseInputState = MouseInput.stopScrollbarDrag(mouseInputState);
            return false;
        }

        scrollViewportTo(scrollbar.targetOffsetForDrag(y, mouseInputState.scrollbarThumbGrabRatio()));
        return true;
    }

    /**
     * 执行scrollViewportTo处理
     *
     * @param row 行
     */
    private void scrollViewportTo(long row) {
        promptNavigationRow = -1;
        terminalSession.scrollViewportTo(row);
        refreshHover(false);
        redraw();
    }

    /**
     * 执行scrollViewportBy处理
     *
     * @param deltaRows deltaRows
     */
    private void scrollViewportBy(long deltaRows) {
        if (deltaRows == 0) {
            return;
        }

        promptNavigationRow = -1;
        terminalSession.scrollViewportBy(deltaRows);
        refreshHover(false);
        redraw();
    }

    /**
     * 判断是否为DiscreteWheelScroll
     *
     * @param scrollGestureActive scrollGestureActive
     * @param event 事件
     * @return 是否满足条件
     */
    private static boolean isDiscreteWheelScroll(boolean scrollGestureActive, ScrollEvent event) {
        if (scrollGestureActive || event.getTouchCount() != 0 || event.isInertia()) {
            return false;
        }

        if (event.getTextDeltaYUnits() != VerticalTextScrollUnits.NONE) {
            return Math.abs(event.getTextDeltaY()) >= 1;
        }

        if (Math.abs(event.getTotalDeltaY() - event.getDeltaY()) <= SCROLL_TOTAL_DELTA_EPSILON) {
            return true;
        }

        return Math.abs(event.getTotalDeltaY()) <= SCROLL_TOTAL_DELTA_EPSILON;
    }

    /**
     * 获取discreteScrollDeltaTicks
     *
     * @param event 事件
     * @return 处理结果
     */
    private static double discreteScrollDeltaTicks(ScrollEvent event) {
        if (event.getDeltaY() == 0) {
            return 0;
        }

        double multiplierY = event.getMultiplierY();
        double deltaTicks = multiplierY != 0
                ? event.getDeltaY() / multiplierY
                : event.getDeltaY() / DEFAULT_SCROLL_MULTIPLIER_Y;
        if (!Double.isFinite(deltaTicks) || deltaTicks == 0) {
            return 0;
        }

        return deltaTicks > 0
                ? Math.max(deltaTicks, 1.0)
                : Math.min(deltaTicks, -1.0);
    }

    /**
     * 获取smoothScrollDeltaRows
     *
     * @param event 事件
     * @return 处理结果
     */
    private double smoothScrollDeltaRows(ScrollEvent event) {
        if (event.getTextDeltaYUnits() == VerticalTextScrollUnits.LINES && event.getTextDeltaY() != 0) {
            return event.getTextDeltaY();
        }
        if (event.getTextDeltaYUnits() == VerticalTextScrollUnits.PAGES && event.getTextDeltaY() != 0) {
            return event.getTextDeltaY() * viewportRowCount();
        }
        if (event.getDeltaY() == 0) {
            return 0;
        }
        return event.getDeltaY() / fontMetrics.get().cellHeightPx();
    }

    /**
     * 获取事件Modifiers
     *
     * @param event 事件
     * @return 处理结果
     */
    private static short eventModifiers(MouseEvent event) {
        return eventModifiers(event.isShiftDown(), event.isControlDown(), event.isAltDown(), event.isMetaDown());
    }

    /**
     * 获取事件Modifiers
     *
     * @param event 事件
     * @return 处理结果
     */
    private static short eventModifiers(ScrollEvent event) {
        return eventModifiers(event.isShiftDown(), event.isControlDown(), event.isAltDown(), event.isMetaDown());
    }

    /**
     * 获取事件Modifiers
     *
     * @param shiftDown shiftDown
     * @param controlDown 控件Down
     * @param altDown altDown
     * @param metaDown metaDown
     * @return 处理结果
     */
    private static short eventModifiers(boolean shiftDown, boolean controlDown, boolean altDown, boolean metaDown) {
        int mods = 0;
        if (shiftDown) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_SHIFT();
        }
        if (controlDown) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_CTRL();
        }
        if (altDown) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_ALT();
        }
        if (metaDown) {
            mods |= ghostty_vt_h.GHOSTTY_MODS_SUPER();
        }
        return (short) mods;
    }

    /**
     * 判断是否为InScrollbar
     *
     * @param x 参数
     * @return 是否满足条件
     */
    private boolean isInScrollbar(double x) {
        return x >= Math.max(0, getWidth() - scrollbarReservedWidthPx());
    }

    /**
     * 获取scrollbarReserved宽度Px
     *
     * @return 处理结果
     */
    private static double scrollbarReservedWidthPx() {
        return SCROLLBAR_WIDTH_PX + 2 * SCROLLBAR_MARGIN_PX;
    }

    /**
     * 获取scrollbar信息
     *
     * @return 处理结果
     */
    private TerminalSession.ScrollbarInfo scrollbarInfo() {
        return terminalSession.scrollbarInfo(getWidth(), getHeight(), scrollbarReservedWidthPx(), MIN_SCROLLBAR_HEIGHT_PX);
    }

    /**
     * 获取viewport行数量
     *
     * @return 处理结果
     */
    private int viewportRowCount() {
        return terminalSession.viewportRowCount(0, fontMetrics.get().cellHeightPx(), getHeight());
    }

    /**
     * 获取contentHit
     *
     * @param event 事件
     * @return 处理结果
     */
    private TerminalSession.CellHit contentHit(MouseEvent event) {
        return contentHit(event.getX(), event.getY());
    }

    /**
     * 获取contentHit
     *
     * @param x 参数
     * @param y 参数
     * @return 处理结果
     */
    private TerminalSession.CellHit contentHit(double x, double y) {
        return terminalSession.hitTest(
                x,
                y,
                getWidth(),
                getHeight(),
                fontMetrics.get(),
                scrollbarReservedWidthPx());
    }

    /**
     * 获取selectionHit
     *
     * @param event 事件
     * @return 处理结果
     */
    private TerminalSession.CellHit selectionHit(MouseEvent event) {
        return terminalSession.clampedHitTest(
                event.getX(),
                event.getY(),
                getWidth(),
                getHeight(),
                fontMetrics.get(),
                scrollbarReservedWidthPx());
    }

    /**
     * 获取activeLink
     *
     * @param hit 参数
     * @return 处理结果
     */
    private ActiveLink activeLink(TerminalSession.CellHit hit) {
        if (!hyperlinksEnabled.get()) {
            return null;
        }
        if (hit.hyperlinkUri() != null && !hit.hyperlinkUri().isEmpty()) {
            Selection selection = terminalSession.hyperlinkSelection(hit.screenPoint(), hit.hyperlinkUri());
            if (selection.isEmpty()) {
                return null;
            }
            return new ActiveLink(
                    new TerminalLink.Osc8(hit.hyperlinkUri()),
                    selection,
                    () -> getOsc8LinkAction().accept(hit.hyperlinkUri()));
        }

        TerminalSession.MatchedLinkMatcher match = terminalSession.linkMatcherAt(hit.screenPoint(), getLinkMatchers());
        if (match == null || match.selection().isEmpty()) {
            return null;
        }

        return new ActiveLink(
                new TerminalLink.Regex(match.link(), match.match()),
                match.selection(),
                () -> match.link().action().accept(match.match()));
    }

    /**
     * 刷新Hover
     *
     * @param event 事件
     */
    private void refreshHover(MouseEvent event) {
        pointerPosition = new PointerPosition(event.getX(), event.getY());
        refreshHover(true);
    }

    /**
     * 刷新Hover
     *
     * @param redraw 参数
     */
    private void refreshHover(boolean redraw) {
        TerminalView.PointerPosition pointer = pointerPosition;
        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        setScrollbarHovered(pointer != null
                && isInScrollbar(pointer.x())
                && pointer.y() >= 0
                && pointer.y() <= getHeight()
                && scrollbar != null
                && scrollbar.scrollable());

        ActiveLink nextHover = null;
        if (pointer != null && !(isMouseTrackingEnabled() && !isInScrollbar(pointer.x()))) {
            TerminalSession.CellHit hit = contentHit(pointer.x(), pointer.y());
            if (hit != null) {
                nextHover = activeLink(hit);
            }
        }

        if (!sameTarget(hoveredActiveLink, nextHover)) {
            hoveredActiveLink = nextHover;
            hoveredLink.set(nextHover == null ? null : nextHover.terminalLink());
        }

        MouseInput.PressGesture pressGesture = mouseInputState.pressGesture();
        boolean suppressRendering = mouseInputState.scrollbarDragging()
                || pressGesture != null && pressGesture.button() == TerminalSession.MouseButton.LEFT;
        ActiveLink nextRenderedHover = suppressRendering ? null : hoveredActiveLink;
        Cursor nextCursor = nextRenderedHover == null ? terminalSession.mouseCursor() : Cursor.HAND;
        boolean changed = !sameTarget(renderedHoveredLink, nextRenderedHover)
                || getCursor() != nextCursor;
        renderedHoveredLink = nextRenderedHover;
        setCursor(nextCursor);
        if (changed && redraw) {
            redraw();
        }
    }

    /**
     * 判断是否same目标
     *
     * @param link 参数
     * @param other 参数
     * @return 是否满足条件
     */
    private static boolean sameTarget(ActiveLink link, ActiveLink other) {
        return link == null ? other == null : link.sameTarget(other);
    }

    /**
     * 设置ScrollbarHovered
     *
     * @param scrollbarHovered scrollbarHovered
     */
    private void setScrollbarHovered(boolean scrollbarHovered) {
        MouseInput.State nextMouseInputState = MouseInput.setScrollbarHovered(mouseInputState, scrollbarHovered);
        if (!nextMouseInputState.equals(mouseInputState)) {
            mouseInputState = nextMouseInputState;
            redraw();
        }
    }

    /**
     * 停止ScrollbarDrag
     */
    private void stopScrollbarDrag() {
        MouseInput.State nextMouseInputState = MouseInput.stopScrollbarDrag(mouseInputState);
        if (!nextMouseInputState.equals(mouseInputState)) {
            mouseInputState = nextMouseInputState;
            redraw();
        }
    }

    /**
     * 清空Hover
     *
     * @param redraw 参数
     */
    private void clearHover(boolean redraw) {
        Cursor applicationCursor = terminalSession.mouseCursor();
        boolean changed = hoveredActiveLink != null || renderedHoveredLink != null || getCursor() != applicationCursor;
        hoveredActiveLink = null;
        hoveredLink.set(null);
        renderedHoveredLink = null;
        setCursor(applicationCursor);
        if (changed && redraw) {
            redraw();
        }
    }

    /**
     * 清空RenderedHover
     *
     * @param redraw 参数
     */
    private void clearRenderedHover(boolean redraw) {
        Cursor applicationCursor = terminalSession.mouseCursor();
        boolean changed = renderedHoveredLink != null || getCursor() != applicationCursor;
        renderedHoveredLink = null;
        setCursor(applicationCursor);
        if (changed && redraw) {
            redraw();
        }
    }

    /**
     * 更新SelectionAutoscroll
     */
    private void updateSelectionAutoscroll() {
        if (selectionDrag == null || terminalSession.selectionGestureAutoscroll() == TerminalSession.SelectionAutoscroll.NONE) {
            selectionAutoscroll.stop();
            return;
        }

        selectionAutoscroll.start();
    }

    /**
     * 停止SelectionAutoscroll
     */
    private void stopSelectionAutoscroll() {
        selectionDrag = null;
        selectionAutoscroll.stop();
    }

    /**
     * 处理SelectionAutoscroll
     */
    private void handleSelectionAutoscroll() {
        TerminalView.SelectionDrag drag = selectionDrag;
        if (drag == null) {
            selectionAutoscroll.stop();
            return;
        }

        TerminalSession.CellHit hit = terminalSession.clampedHitTest(
                drag.x(),
                drag.y(),
                getWidth(),
                getHeight(),
                fontMetrics.get(),
                scrollbarReservedWidthPx());
        if (hit == null) {
            selectionAutoscroll.stop();
            return;
        }

        terminalSession.selectionGestureAutoscrollTick(hit, drag.x(), drag.y(), drag.rectangle(), fontMetrics.get(), getHeight());
        if (terminalSession.selectionGestureAutoscroll() == TerminalSession.SelectionAutoscroll.NONE) {
            selectionAutoscroll.stop();
        }
        redraw();
    }

    /**
     * 写入Reported鼠标Press
     *
     * @param event 事件
     */
    private void writeReportedMousePress(MouseEvent event) {
        writeBytes(terminalSession.encodeMousePress(
                toTerminalMouseButton(event.getButton()),
                event.getX(),
                event.getY(),
                eventModifiers(event),
                getWidth(),
                getHeight(),
                fontMetrics.get(),
                scrollbarReservedWidthPx(),
                anyMouseButtonDown(event)));
    }

    /**
     * 写入Reported鼠标Release
     *
     * @param event 事件
     */
    private void writeReportedMouseRelease(MouseEvent event) {
        writeBytes(terminalSession.encodeMouseRelease(
                toTerminalMouseButton(event.getButton()),
                event.getX(),
                event.getY(),
                eventModifiers(event),
                getWidth(),
                getHeight(),
                fontMetrics.get(),
                scrollbarReservedWidthPx(),
                anyMouseButtonDown(event)));
    }

    /**
     * 写入Reported鼠标Motion
     *
     * @param event 事件
     */
    private void writeReportedMouseMotion(MouseEvent event) {
        writeBytes(terminalSession.encodeMouseMotion(
                currentPressedMouseButton(event),
                event.getX(),
                event.getY(),
                eventModifiers(event),
                getWidth(),
                getHeight(),
                fontMetrics.get(),
                scrollbarReservedWidthPx(),
                anyMouseButtonDown(event)));
    }

    /**
     * 转换为终端鼠标Button
     *
     * @param button 参数
     * @return 处理结果
     */
    private static TerminalSession.MouseButton toTerminalMouseButton(MouseButton button) {
        return switch (button) {
            case PRIMARY -> TerminalSession.MouseButton.LEFT;
            case SECONDARY -> TerminalSession.MouseButton.RIGHT;
            case MIDDLE -> TerminalSession.MouseButton.MIDDLE;
            default -> TerminalSession.MouseButton.UNKNOWN;
        };
    }

    /**
     * 获取当前Pressed鼠标Button
     *
     * @param event 事件
     * @return 处理结果
     */
    private static TerminalSession.MouseButton currentPressedMouseButton(MouseEvent event) {
        if (event.isPrimaryButtonDown()) {
            return TerminalSession.MouseButton.LEFT;
        }
        if (event.isSecondaryButtonDown()) {
            return TerminalSession.MouseButton.RIGHT;
        }
        if (event.isMiddleButtonDown()) {
            return TerminalSession.MouseButton.MIDDLE;
        }
        return TerminalSession.MouseButton.UNKNOWN;
    }

    /**
     * 判断是否any鼠标ButtonDown
     *
     * @param event 事件
     * @return 是否满足条件
     */
    private static boolean anyMouseButtonDown(MouseEvent event) {
        return event.isPrimaryButtonDown() || event.isSecondaryButtonDown() || event.isMiddleButtonDown();
    }

    /**
     * 判断是否为LinkOpenModifierDown
     *
     * @param event 事件
     * @return 是否满足条件
     */
    private static boolean isLinkOpenModifierDown(MouseEvent event) {
        // 与 JediTerm 一致：macOS 使用 Command，其他平台使用 Control。
        return HostPlatform.CURRENT.os() == HostPlatform.OS.MACOS
                ? event.isMetaDown()
                : event.isControlDown();
    }

    /**
     * 判断是否为RectangleSelection
     *
     * @param event 事件
     * @return 是否满足条件
     */
    private boolean isRectangleSelection(MouseEvent event) {
        return HostPlatform.CURRENT.os() == HostPlatform.OS.MACOS
                ? event.isAltDown()
                : event.isAltDown() && (event.isControlDown() || event.isMetaDown());
    }

    /**
     * 打开Hyperlink
     *
     * @param hyperlinkUri hyperlinkURI
     */
    private static void openHyperlink(String hyperlinkUri) {
        try {
            openHyperlink(URI.create(hyperlinkUri));
        } catch (Exception _) {
        }
    }

    /**
     * 打开Hyperlink
     *
     * @param hyperlinkUri hyperlinkURI
     */
    private static void openHyperlink(URI hyperlinkUri) {
        Thread.ofPlatform().daemon().name("ghosttyfx-open-hyperlink").start(() -> {
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(hyperlinkUri);
                }
            } catch (Exception _) {
            }
        });
    }

    /**
     * 打开BuiltInWebPageURL
     *
     * @param text 文本
     */
    private static void openBuiltInWebPageUrl(String text) {
        try {
            URI uri = URI.create(text);
            String scheme = uri.getScheme();
            if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                openHyperlink(uri);
            }
        } catch (Exception _) {
        }
    }

    /**
     * 处理终端Shortcut
     *
     * @param event 事件
     * @return 是否满足条件
     */
    private boolean handleTerminalShortcut(KeyEvent event) {
        for (TerminalShortcut shortcut : getTerminalShortcuts()) {
            if (shortcut.combination().match(event) && shortcut.action().getAsBoolean()) {
                return true;
            }
        }
        return false;
    }

    /// Returns whether the current selection can be copied.
    ///
    /// @return `true` if there is a selection to copy; otherwise `false`
    public boolean canCopySelection() {
        return terminalSession.hasSelection();
    }

    /// Copies the current selection to the system clipboard.
    ///
    /// @return `true` if there was a selection to copy; otherwise `false`
    public boolean copySelection() {
        return copySelection(true);
    }

    /**
     * 复制Selection
     *
     * @param clear 清空
     * @return 是否满足条件
     */
    private boolean copySelection(boolean clear) {
        if (!canCopySelection()) {
            return false;
        }

        ClipboardContent content = new ClipboardContent();
        content.putString(selectedText());
        if (Clipboard.getSystemClipboard().setContent(content) && clear) {
            clearSelection();
        }
        return true;
    }

    /// Returns whether selecting text copies it to the system clipboard.
    ///
    /// @return whether copy-on-select is enabled
    public boolean isCopyOnSelect() {
        return copyOnSelect.get();
    }

    /// Sets whether selecting text copies it to the system clipboard.
    ///
    /// @param value whether copy-on-select is enabled
    public void setCopyOnSelect(boolean value) {
        copyOnSelect.set(value);
    }

    /// Whether selecting text copies it to the system clipboard.
    ///
    /// @return the copy-on-select property
    public BooleanProperty copyOnSelectProperty() {
        return copyOnSelect;
    }

    /// Returns whether text hyperlinks are parsed and rendered.
    ///
    /// @return whether hyperlink parsing is enabled
    public boolean isHyperlinksEnabled() {
        return hyperlinksEnabled.get();
    }

    /// Sets whether text hyperlinks are parsed and rendered.
    ///
    /// @param value whether hyperlink parsing is enabled
    public void setHyperlinksEnabled(boolean value) {
        if (hyperlinksEnabled.get() == value) {
            terminalSession.setHyperlinksEnabled(value);
            return;
        }
        hyperlinksEnabled.set(value);
        terminalSession.setHyperlinksEnabled(value);
        clearHover(true);
        refreshHover(false);
        redrawNow();
    }

    /// Whether text hyperlinks are parsed and rendered.
    ///
    /// @return the hyperlink parsing property
    public BooleanProperty hyperlinksEnabledProperty() {
        return hyperlinksEnabled;
    }

    /// Sets the default cursor style.
    ///
    /// @param style `0` for block, `1` for underline, `2` for vertical bar
    public void setDefaultCursorStyle(int style) {
        terminalSession.setDefaultCursorStyle(style);
        redrawNow();
    }

    /// Sets the cursor blink half-period in milliseconds.
    ///
    /// A non-positive value disables cursor blinking.
    ///
    /// @param millis the blink interval in milliseconds
    public void setCursorBlinkInterval(int millis) {
        if (millis <= 0) {
            setCursorBlinking(false);
            return;
        }
        setCursorBlinking(true);
        double rate = BLINK_INTERVAL.toMillis() / (double) millis;
        cursorBlinkTimeline.setRate(rate);
        textBlinkTimeline.setRate(rate);
        resetCursorBlink();
        textBlinkVisible = true;
        updateBlinkTimelines();
        redrawNow();
    }

    /// Marks whether the host window background is transparent behind this terminal.
    ///
    /// @param value whether the host background is transparent
    public void setBackgroundTransparent(boolean value) {
        terminalSession.setBackgroundTransparent(value);
        redrawNow();
    }

    /// Sets the scrollback memory limit in bytes.
    ///
    /// @param bytes the maximum scrollback size in bytes
    public void setScrollbackMaxBytes(long bytes) {
        terminalSession.setScrollbackMaxBytes(bytes);
    }

    /// Sets the maximum rendering refresh rate.
    ///
    /// A non-positive value renders immediately without throttling.
    ///
    /// @param fps the maximum frames per second
    public void setMaxRefreshRate(int fps) {
        maxRefreshRate = Math.max(0, fps);
    }

    /// Returns whether image smoothing/antialiasing is enabled.
    ///
    /// @return whether antialiasing is enabled
    public boolean isUseAntialiasing() {
        return useAntialiasing;
    }

    /// Sets whether image smoothing/antialiasing is enabled.
    ///
    /// @param value whether antialiasing is enabled
    public void setUseAntialiasing(boolean value) {
        useAntialiasing = value;
        redrawNow();
    }

    /// Returns whether the system clipboard contains text that can be pasted.
    ///
    /// @return `true` if there is non-empty clipboard text; otherwise `false`
    public boolean canPasteClipboard() {
        return pasteableClipboardText() != null;
    }

    /// Pastes the system clipboard text into the terminal.
    ///
    /// @return `true` if clipboard text was sent; otherwise `false`
    public boolean pasteClipboard() {
        String text = pasteableClipboardText();
        if (text == null) {
            return false;
        }

        writeBytes(terminalSession.encodePaste(text, terminalSession.readMode(BRACKETED_PASTE_MODE)));
        clearSelection();
        return true;
    }

    /**
     * 获取pasteableClipboard文本
     *
     * @return 结果字符串
     */
    private static String pasteableClipboardText() {
        String text = Clipboard.getSystemClipboard().getString();
        return text == null || text.isEmpty() ? null : text;
    }

    /// Sends an escape-prefixed text sequence to the terminal.
    ///
    /// @param text the text to send after the escape character
    /// @return `true` if bytes were sent; otherwise `false`
    /// @throws NullPointerException if `text` is `null`
    public boolean sendEsc(String text) {
        Objects.requireNonNull(text, "text");
        return sendText("\u001B" + text);
    }

    /// Sends text to the terminal as UTF-8 bytes.
    ///
    /// @param text the text to send
    /// @return `true` if bytes were sent; otherwise `false`
    /// @throws NullPointerException if `text` is `null`
    public boolean sendText(String text) {
        Objects.requireNonNull(text, "text");
        if (!writeBytes(text.getBytes(StandardCharsets.UTF_8))) {
            return false;
        }
        clearSelection();
        terminalSession.scrollViewportToBottom();
        refreshHover(false);
        redraw();
        return true;
    }

    /// Writes local output directly into the terminal emulator without sending it to the backend.
    ///
    /// This is useful for host-side effects such as ZModem transfer progress, where the bytes
    /// must be rendered by the terminal but must not reach the remote process.
    ///
    /// @param text the local text or VT sequence to render
    /// @throws NullPointerException if `text` is `null`
    public void writeLocalOutput(String text) {
        Objects.requireNonNull(text, "text");
        this.writeLocalOutput(text.getBytes(StandardCharsets.UTF_8));
    }

    /// Writes local output directly into the terminal emulator without sending it to the backend.
    ///
    /// Safe to call from any thread; the write is scheduled onto the JavaFX application thread.
    ///
    /// @param bytes the local UTF-8/VT bytes to render
    /// @throws NullPointerException if `bytes` is `null`
    public void writeLocalOutput(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        if (ArrayUtil.isEmpty(bytes)) {
            return;
        }
        if (!Platform.isFxApplicationThread()) {
            byte[] copy = bytes.clone();
            Platform.runLater(() -> this.writeLocalOutput(copy));
            return;
        }
        if (!(this.terminalState.get() instanceof TerminalState.Running)) {
            return;
        }
        try {
            this.terminalSession.writeToTerminal(bytes);
            this.refreshHover(false);
            this.redraw();
        } catch (RuntimeException _) {
            // 会话正在关闭时忽略本地输出
        }
    }

    /// Returns the currently selected text.
    ///
    /// @return the selected text, or an empty string when nothing is selected
    public String getSelectedText() {
        return selectedText();
    }

    /// Returns whether the current selection is an absolute HTTP(S) URL.
    ///
    /// @return `true` if the selection can be opened as a URL
    public boolean isSelectionUrl() {
        String text = selectedText();
        if (text == null || text.isBlank()) {
            return false;
        }
        try {
            String scheme = URI.create(text.trim()).getScheme();
            return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        } catch (RuntimeException _) {
            return false;
        }
    }

    /// Opens the current selection as a URL.
    ///
    /// @return `true` if a URL was opened
    public boolean openSelectedUrl() {
        String text = selectedText();
        if (text == null || text.isBlank()) {
            return false;
        }
        try {
            URI uri = URI.create(text.trim());
            String scheme = uri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                return false;
            }
            openHyperlink(uri);
            return true;
        } catch (RuntimeException _) {
            return false;
        }
    }

    /// Returns whether the terminal is currently using the alternate screen buffer.
    ///
    /// @return `true` when a full-screen application is active
    public boolean isAlternateScreenBufferActive() {
        return terminalSession.alternateScreenActive();
    }

    /// Clears the scrollback and asks the running shell to redraw the screen.
    ///
    /// @return `true` if the clear request was sent
    public boolean clearBuffer() {
        if (terminalSession.alternateScreenActive()) {
            return false;
        }
        // ED 3 clears saved scrollback locally; Ctrl+L lets the shell repaint its prompt.
        writeLocalOutput("\u001B[3J");
        return sendText("\u000C");
    }

    /// Selects all terminal text.
    ///
    /// @return `true`
    public boolean selectAll() {
        clearRenderedHover(false);
        terminalSession.selectAll();
        redraw();
        return true;
    }

    /// Returns whether the current selection can be extended.
    ///
    /// @return `true` if there is a selection to extend; otherwise `false`
    public boolean canExtendSelection() {
        return terminalSession.hasSelection();
    }

    /// Extends the current selection one cell to the left.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionLeft() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_LEFT());
    }

    /// Extends the current selection one cell to the right.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionRight() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_RIGHT());
    }

    /// Extends the current selection one row up.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionUp() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_UP());
    }

    /// Extends the current selection one row down.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionDown() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_DOWN());
    }

    /// Extends the current selection one viewport page up.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionPageUp() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_PAGE_UP());
    }

    /// Extends the current selection one viewport page down.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionPageDown() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_PAGE_DOWN());
    }

    /// Extends the current selection to the top-left cell of the terminal screen.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionHome() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_HOME());
    }

    /// Extends the current selection to the right edge of the last non-blank terminal row.
    ///
    /// @return `true` if there was a selection to extend; otherwise `false`
    public boolean extendSelectionEnd() {
        return adjustSelection(ghostty_vt_h.GHOSTTY_SELECTION_ADJUST_END());
    }

    /// Returns whether the viewport has scrollback that can be navigated.
    ///
    /// @return `true` if viewport scrolling is available; otherwise `false`
    public boolean canScrollViewport() {
        return canScrollViewport(scrollbarInfo());
    }

    /// Scrolls the viewport one page up.
    ///
    /// @return `true` if scrolling was available; otherwise `false`
    public boolean scrollViewportPageUp() {
        return scrollViewportByRows(-viewportRowCount());
    }

    /// Scrolls the viewport one page down.
    ///
    /// @return `true` if scrolling was available; otherwise `false`
    public boolean scrollViewportPageDown() {
        return scrollViewportByRows(viewportRowCount());
    }

    /// Scrolls the viewport up by one line.
    ///
    /// @return `true` if scrolling was available; otherwise `false`
    public boolean scrollViewportLineUp() {
        return scrollViewportByRows(-1);
    }

    /// Scrolls the viewport down by one line.
    ///
    /// @return `true` if scrolling was available; otherwise `false`
    public boolean scrollViewportLineDown() {
        return scrollViewportByRows(1);
    }

    /// Scrolls the viewport to the top of the scrollback.
    ///
    /// @return `true` if scrolling was available; otherwise `false`
    public boolean scrollViewportToTop() {
        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        if (!canScrollViewport(scrollbar)) {
            return false;
        }
        scrollViewportTo(0);
        return true;
    }

    /// Scrolls the viewport to the bottom of the scrollback.
    ///
    /// @return `true` if scrolling was available; otherwise `false`
    public boolean scrollViewportToBottom() {
        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        if (!canScrollViewport(scrollbar)) {
            return false;
        }
        if (scrollbar.offset() == scrollbar.scrollableRows()) {
            return true;
        }
        scrollViewportTo(scrollbar.scrollableRows());
        return true;
    }

    /// Returns whether there is a previous shell prompt to navigate to.
    ///
    /// A visible prompt is a valid target even when the viewport has no scrollback.
    ///
    /// @return `true` if a previous prompt target exists; otherwise `false`
    public boolean canNavigateToPreviousPrompt() {
        return promptNavigationTarget(-1) >= 0;
    }

    /// Scrolls the viewport to the previous shell prompt.
    ///
    /// @return `true` if a prompt target was found; otherwise `false`
    public boolean scrollViewportToPreviousPrompt() {
        return scrollViewportToPrompt(-1);
    }

    /// Returns whether there is a next shell prompt to navigate to.
    ///
    /// A visible prompt is a valid target even when the viewport has no scrollback.
    ///
    /// @return `true` if a next prompt target exists; otherwise `false`
    public boolean canNavigateToNextPrompt() {
        return promptNavigationTarget(1) >= 0;
    }

    /// Scrolls the viewport to the next shell prompt.
    ///
    /// @return `true` if a prompt target was found; otherwise `false`
    public boolean scrollViewportToNextPrompt() {
        return scrollViewportToPrompt(1);
    }

    /// Returns whether the terminal itself is the scene's focus owner.
    ///
    /// This excludes the find field and does not require the window to be active.
    ///
    /// @return `true` if the terminal itself owns focus; otherwise `false`
    public boolean isTerminalFocused() {
        return getScene() != null && getScene().getFocusOwner() == this;
    }

    /// Returns whether the visible find field is the scene's focus owner.
    ///
    /// This does not require the window to be active.
    ///
    /// @return `true` if the visible find field owns focus; otherwise `false`
    public boolean isSearchFieldFocused() {
        return searchUi.fieldFocused();
    }

    /// Opens search, or closes it if it is already open.
    ///
    /// @return `true`
    public boolean toggleSearch() {
        if (searchUi.visible()) {
            closeSearch();
            return true;
        }

        return openSearch();
    }

    /// Opens search or focuses its field if already open, using the current terminal selection as the query.
    ///
    /// Without a selection, an already open search keeps its query and a newly opened search starts empty.
    /// The terminal selection is preserved.
    ///
    /// @return `true`
    public boolean openSearch() {
        searchUi.open(terminalSession.hasSelection() ? selectedText() : null);
        return true;
    }

    /// Closes search.
    ///
    /// @return `true` if search was open; otherwise `false`
    public boolean closeSearch() {
        if (!searchUi.visible()) {
            return false;
        }
        searchUi.close();
        requestFocus();
        redraw();
        return true;
    }

    /// Selects the next search match toward older content, stopping at the oldest match.
    ///
    /// @return `true` if search is open, including without matches or at the boundary; otherwise `false`
    public boolean searchNext() {
        return searchUi.selectNext();
    }

    /// Selects the previous search match toward newer content, stopping at the newest match.
    ///
    /// @return `true` if search is open, including without matches or at the boundary; otherwise `false`
    public boolean searchPrevious() {
        return searchUi.selectPrevious();
    }

    /// Selects the next search match toward older content when the find field has focus.
    ///
    /// @return `true` if the find field has focus, even without matches; otherwise `false`
    public boolean searchNextInField() {
        return isSearchFieldFocused() && searchNext();
    }

    /// Selects the previous search match toward newer content when the find field has focus.
    ///
    /// @return `true` if the find field has focus, even without matches; otherwise `false`
    public boolean searchPreviousInField() {
        return isSearchFieldFocused() && searchPrevious();
    }

    /**
     * 搜索文本
     *
     * @return 结果字符串
     */
    String searchText() {
        return searchUi.text();
    }

    /**
     * 搜索Match数量
     *
     * @return 处理结果
     */
    int searchMatchCount() {
        return searchUi.matchCount();
    }

    /**
     * 获取selectedSearchMatch索引
     *
     * @return 处理结果
     */
    int selectedSearchMatchIndex() {
        return searchUi.selectedIndex();
    }

    /**
     * 判断是否scrollViewportByRows
     *
     * @param deltaRows deltaRows
     * @return 是否满足条件
     */
    private boolean scrollViewportByRows(long deltaRows) {
        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        if (!canScrollViewport(scrollbar) || deltaRows == 0) {
            return false;
        }

        long nextOffset = Math.clamp(scrollbar.offset() + deltaRows, 0, scrollbar.scrollableRows());
        scrollViewportTo(nextOffset);
        return true;
    }

    /**
     * 将scrollViewport转换为Prompt
     *
     * @param direction 参数
     * @return 是否满足条件
     */
    private boolean scrollViewportToPrompt(int direction) {
        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        int target = promptNavigationTarget(direction, scrollbar);
        if (target < 0) {
            return false;
        }

        if (!rowDisplayed(target, scrollbar) && scrollbar.scrollable()) {
            scrollViewportTo(target);
        }
        promptNavigationRow = target;
        showPromptNavigationHighlight(target);
        return true;
    }

    /**
     * 获取promptNavigation目标
     *
     * @param direction 参数
     * @return 处理结果
     */
    private int promptNavigationTarget(int direction) {
        return promptNavigationTarget(direction, scrollbarInfo());
    }

    /**
     * 获取promptNavigation目标
     *
     * @param direction 参数
     * @param scrollbar 参数
     * @return 处理结果
     */
    private int promptNavigationTarget(int direction, TerminalSession.ScrollbarInfo scrollbar) {
        if (scrollbar == null || scrollbar.visible() <= 0) {
            return -1;
        }

        long anchor = promptNavigationAnchor(direction, scrollbar);
        if (anchor < 0 && direction < 0) {
            return -1;
        }

        int target = direction < 0
                ? terminalSession.promptRowBefore(anchor)
                : terminalSession.promptRowAfter(anchor);
        if (target >= 0) {
            return target;
        }
        return terminalSession.isPromptRow(anchor) ? Math.toIntExact(anchor) : -1;
    }

    /**
     * 获取promptNavigationAnchor
     *
     * @param direction 参数
     * @param scrollbar 参数
     * @return 处理结果
     */
    private long promptNavigationAnchor(int direction, TerminalSession.ScrollbarInfo scrollbar) {
        if (promptNavigationRow >= 0 && rowDisplayed(promptNavigationRow, scrollbar)) {
            return promptNavigationRow;
        }
        if (promptNavigationHighlightRow >= 0 && rowDisplayed(promptNavigationHighlightRow, scrollbar)) {
            return promptNavigationHighlightRow;
        }

        long cursorPromptRow = cursorPromptRow(scrollbar);
        if (cursorPromptRow < 0) {
            return initialPromptNavigationAnchor(direction, scrollbar);
        }
        return cursorPromptRow;
    }

    /**
     * 获取cursorPrompt行
     *
     * @param scrollbar 参数
     * @return 处理结果
     */
    private long cursorPromptRow(TerminalSession.ScrollbarInfo scrollbar) {
        TerminalView.CursorLocation cursorLocation = currentCursorLocation();
        if (cursorLocation == null) {
            return -1;
        }

        long row = scrollbar.offset() + cursorLocation.cellY();
        return terminalSession.isPromptRow(row) ? row : -1;
    }

    /**
     * 获取initialPromptNavigationAnchor
     *
     * @param direction 参数
     * @param scrollbar 参数
     * @return 处理结果
     */
    private static long initialPromptNavigationAnchor(int direction, TerminalSession.ScrollbarInfo scrollbar) {
        return direction < 0
                ? scrollbar.offset() + scrollbar.visible()
                : scrollbar.offset() - 1;
    }

    /**
     * 判断是否行Displayed
     *
     * @param row 行
     * @param scrollbar 参数
     * @return 是否满足条件
     */
    private static boolean rowDisplayed(long row, TerminalSession.ScrollbarInfo scrollbar) {
        return row >= scrollbar.offset() && row < scrollbar.offset() + scrollbar.visible();
    }

    /**
     * 执行showPromptNavigationHighlight处理
     *
     * @param row 行
     */
    private void showPromptNavigationHighlight(int row) {
        promptNavigationHighlightRow = row;
        updatePromptNavigationHighlightTimeline();
        redraw();
    }

    /**
     * 清空PromptNavigationHighlight
     */
    private void clearPromptNavigationHighlight() {
        if (promptNavigationHighlightRow < 0) {
            return;
        }
        promptNavigationHighlightRow = -1;
        redraw();
    }

    /**
     * 判断是否可以ScrollViewport
     *
     * @param scrollbar 参数
     * @return 是否满足条件
     */
    private static boolean canScrollViewport(TerminalSession.ScrollbarInfo scrollbar) {
        return scrollbar != null && scrollbar.scrollable();
    }

    /**
     * 判断是否adjustSelection
     *
     * @param adjustment 参数
     * @return 是否满足条件
     */
    private boolean adjustSelection(int adjustment) {
        if (!canExtendSelection()) {
            return false;
        }

        terminalSession.adjustSelection(adjustment);
        clearRenderedHover(false);
        scrollSelectionFocusIntoView();
        redraw();
        return true;
    }

    /**
     * 执行scrollSelectionFocusInto视图处理
     */
    private void scrollSelectionFocusIntoView() {
        Selection.ScreenPoint nextFocus = terminalSession.selectionFocus();
        if (nextFocus == null) {
            return;
        }

        TerminalSession.ScrollbarInfo scrollbar = scrollbarInfo();
        if (scrollbar == null || scrollbar.visible() <= 0) {
            return;
        }

        long viewportTop = scrollbar.offset();
        long viewportBottom = viewportTop + scrollbar.visible() - 1;
        if (nextFocus.y() < viewportTop) {
            scrollViewportTo(nextFocus.y());
        } else if (nextFocus.y() > viewportBottom) {
            scrollViewportTo(nextFocus.y() - scrollbar.visible() + 1);
        }
    }

    /**
     * 清空Selection
     */
    private void clearSelection() {
        if (terminalSession.clearSelection()) {
            clearRenderedHover(false);
            terminalSession.resetSelectionGesture();
            stopSelectionAutoscroll();
            redraw();
        }
    }

    /**
     * 应用SearchTheme
     */
    private void applySearchTheme() {
        searchUi.applyTheme(getTheme());
    }

    /**
     * 应用Transition
     *
     * @param transition 参数
     * @return 是否满足条件
     */
    private boolean applyTransition(KeyInput.Transition transition) {
        KeyInput.State previousKeyInputState = keyInputState;
        boolean hadSelection = terminalSession.hasSelection();
        keyInputState = transition.state();
        if (transition.clearSelection()) {
            clearSelection();
        }

        boolean wroteToPty = false;
        for (KeyInput.Output output : transition.outputs()) {
            switch (output) {
                case KeyInput.EncodeOutput encodeOutput -> {
                    boolean producedBytes = writeBytes(terminalSession.encode(encodeOutput, isMacOptionAsAlt()));
                    keyInputState = KeyInput.acknowledgeEncode(
                            keyInputState,
                            encodeOutput.code(),
                            encodeOutput.action(),
                            producedBytes);
                    wroteToPty |= producedBytes;
                }
                case KeyInput.RawTextOutput(String text) -> {
                    if (!text.isEmpty()) {
                        wroteToPty |= writeBytes(text.getBytes(StandardCharsets.UTF_8));
                    }
                }
            }
        }

        if (wroteToPty) {
            resetCursorBlink();
            terminalSession.scrollViewportToBottom();
            refreshHover(false);
        }

        boolean redraw = transition.redraw()
                || wroteToPty
                || hadSelection != terminalSession.hasSelection()
                || !previousKeyInputState.preedit().equals(keyInputState.preedit());
        if (redraw) {
            redraw();
        }
        return wroteToPty || redraw || !previousKeyInputState.equals(keyInputState) || hadSelection != terminalSession.hasSelection();
    }

    /**
     * 获取selected文本
     *
     * @return 结果字符串
     */
    private String selectedText() {
        return terminalSession.selectedText();
    }

    /**
     * 获取快照
     *
     * @param event 事件
     * @return 处理结果
     */
    private KeyInput.KeySnapshot snapshot(KeyEvent event) {
        return new KeyInput.KeySnapshot(event.getCode(), event.isShiftDown(), event.isControlDown(), event.isAltDown(), event.isMetaDown());
    }

    /**
     * 处理RenderHold
     *
     * @param held 参数
     */
    private void handleRenderHold(boolean held) {
        redraw();
        if (held) {
            renderHoldTimeout.playFromStart();
        } else {
            renderHoldTimeout.stop();
        }
    }

    /**
     * 执行redrawNow处理
     */
    private void redrawNow() {
        searchUi.refreshResults();
        render();
    }

    /**
     * 执行redraw处理
     */
    private void redraw() {
        searchUi.refreshResults();
        if (maxRefreshRate <= 0) {
            render();
            return;
        }
        long now = System.nanoTime();
        long interval = frameIntervalNanos();
        if (now >= nextRenderNanos) {
            nextRenderNanos = now + interval;
            render();
            return;
        }
        if (!renderScheduled) {
            renderScheduled = true;
            double delayMs = Math.max(1.0, (nextRenderNanos - now) / 1_000_000.0);
            renderThrottle.setDuration(Duration.millis(delayMs));
            renderThrottle.playFromStart();
        }
    }

    /**
     * 获取帧间隔Nanos
     *
     * @return 处理结果
     */
    private long frameIntervalNanos() {
        return maxRefreshRate > 0 ? 1_000_000_000L / maxRefreshRate : 0L;
    }

    /**
     * 执行render处理
     */
    private void render() {
        if (terminalSession.renderHeld()) {
            return;
        }
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        canvas.resize(width, height);

        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFontSmoothingType(FontSmoothingType.GRAY);
        graphics.setImageSmoothing(useAntialiasing);
        blinkState = terminalSession.render(
                graphics,
                width,
                height,
                fontMetrics.get(),
                keyInputState.preedit(),
                renderedHoveredLink == null ? Selection.empty() : renderedHoveredLink.selection(),
                getLinkMatchers(),
                searchUi.visible() ? searchUi.result() : TerminalSession.SearchResult.empty(),
                searchUi.visible() ? searchUi.selectedMatch() : -1,
                isFocused(),
                getTheme(),
                cursorBlinkVisible,
                textBlinkVisible,
                mouseInputState.scrollbarHovered() || mouseInputState.scrollbarDragging(),
                scrollbarReservedWidthPx(),
                MIN_SCROLLBAR_HEIGHT_PX,
                promptNavigationHighlightRow);
    }

    /**
     * 重置CursorBlink
     */
    private void resetCursorBlink() {
        cursorBlinkVisible = true;
        updateCursorBlinkTimeline();
    }

    /**
     * 重置PromptNavigation
     */
    private void resetPromptNavigation() {
        promptNavigationRow = -1;
        promptNavigationHighlightRow = -1;
        promptNavigationHighlightTimeline.stop();
    }

    /**
     * 更新CursorBlinkTimeline
     */
    private void updateCursorBlinkTimeline() {
        if (getScene() != null && isCursorBlinking()) {
            cursorBlinkTimeline.playFromStart();
        } else {
            cursorBlinkTimeline.stop();
        }
    }

    /**
     * 更新BlinkTimelines
     */
    private void updateBlinkTimelines() {
        if (getScene() == null) {
            cursorBlinkTimeline.stop();
            textBlinkTimeline.stop();
            return;
        }

        updateCursorBlinkTimeline();
        textBlinkTimeline.play();
    }

    /**
     * 更新PromptNavigationHighlightTimeline
     */
    private void updatePromptNavigationHighlightTimeline() {
        if (getScene() != null && promptNavigationHighlightRow >= 0) {
            promptNavigationHighlightTimeline.playFromStart();
        } else {
            promptNavigationHighlightTimeline.stop();
        }
    }

    /**
     * 执行tickCursorBlink处理
     */
    private void tickCursorBlink() {
        if (!blinkState.cursor()) {
            if (!cursorBlinkVisible) {
                cursorBlinkVisible = true;
                redraw();
            }
            return;
        }

        cursorBlinkVisible = !cursorBlinkVisible;
        redraw();
    }

    /**
     * 执行tick文本Blink处理
     */
    private void tickTextBlink() {
        if (!blinkState.text()) {
            if (!textBlinkVisible) {
                textBlinkVisible = true;
                redraw();
            }
            return;
        }

        textBlinkVisible = !textBlinkVisible;
        redraw();
    }

    /**
     * 获取当前CursorLocation
     *
     * @return 处理结果
     */
    private CursorLocation currentCursorLocation() {
        return terminalSession.currentCursorLocation(fontMetrics.get(), getHeight());
    }

    private record Cleanup(TerminalSession terminalSession, PtySession ptySession) implements Runnable {
        @Override
        public void run() {
            try (terminalSession; ptySession) {
                ptySession.stopInput();
            }
        }
    }

    private static final class ProcessOutputDrain extends AnimationTimer {

        private final WeakReference<TerminalView> terminalRef;
        private final AtomicBoolean drainScheduled = new AtomicBoolean();
        private boolean redrawPending;
        private boolean closed;

        /**
         * 构造ProcessOutputDrain实例
         *
         * @param terminal 终端
         */
        private ProcessOutputDrain(TerminalView terminal) {
            terminalRef = new WeakReference<>(terminal);
        }

        /**
         * 执行请求Drain处理
         *
         * @param ptySession pty会话
         */
        private void requestDrain(PtySession ptySession) {
            if (drainScheduled.compareAndSet(false, true)) {
                Platform.runLater(() -> drain(ptySession));
            }
        }

        /**
         * 清空
         *
         * @param ptySession pty会话
         */
        private void drain(PtySession ptySession) {
            // Output arriving during this drain schedules one follow-up; everything already queued is drained below.
            drainScheduled.set(false);
            TerminalView terminal = terminalRef.get();
            if (terminal == null) {
                return;
            }

            List<PtySession.ProcessOutput> outputs = ptySession.pollProcessOutputs();
            if (outputs.isEmpty()) {
                return;
            }

            int totalBytes = 0;
            for (PtySession.ProcessOutput output : outputs) {
                if (output instanceof PtySession.Chunk(byte[] bytes)) {
                    totalBytes += bytes.length;
                }
            }

            if (totalBytes != 0) {
                byte[] bytes = new byte[totalBytes];
                int offset = 0;
                for (PtySession.ProcessOutput output : outputs) {
                    if (output instanceof PtySession.Chunk(byte[] chunk)) {
                        System.arraycopy(chunk, 0, bytes, offset, chunk.length);
                        offset += chunk.length;
                    }
                }
                terminal.resetCursorBlink();
                terminal.resetPromptNavigation();
                terminal.terminalSession.writeToTerminal(bytes);
                terminal.refreshHover(false);
                redrawPending = true;
            }

            if (outputs.getLast() instanceof PtySession.Closed(TerminalState state)) {
                terminal.progress.set(null);
                terminal.terminalState.set(state);
                closed = true;
            }
        }

        @Override
        public void handle(long now) {
            TerminalView terminal = terminalRef.get();
            if (terminal == null) {
                stop();
                return;
            }

            if (redrawPending) {
                redrawPending = false;
                if (terminal.searchUi.visible()) {
                    terminal.searchUi.refresh();
                } else {
                    terminal.redraw();
                }
            }

            if (closed) {
                stop();
            }
        }
    }

    /**
     * 写入命令
     *
     * @param command 命令
     */
    private void writeCommand(PtySession.Command command) {
        try {
            ptySession.putCommand(command);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    private final class TerminalInputMethodRequests implements InputMethodRequests {

        @Override
        public Point2D getTextLocation(int offset) {
            TerminalView.CursorLocation cursorLocation = currentCursorLocation();
            if (cursorLocation == null) {
                return new Point2D(0, 0);
            }

            int codePointCount = keyInputState.preedit().text().codePointCount(0, keyInputState.preedit().text().length());
            int clampedOffset = Math.clamp(offset, 0, codePointCount);
            TerminalView.FontMetrics metrics = fontMetrics.get();
            Point2D screenPoint = localToScreen(
                    cursorLocation.pixelX() + clampedOffset * (double) metrics.cellWidthPx(),
                    cursorLocation.pixelY() + metrics.cellHeightPx());
            return screenPoint != null
                    ? screenPoint
                    : new Point2D(cursorLocation.pixelX(), cursorLocation.pixelY() + metrics.cellHeightPx());
        }

        @Override
        public int getLocationOffset(int x, int y) {
            TerminalView.CursorLocation cursorLocation = currentCursorLocation();
            if (cursorLocation == null) {
                return 0;
            }

            Point2D localPoint = screenToLocal(x, y);
            double dx = Math.max(0, localPoint.getX() - cursorLocation.pixelX());
            int codePointCount = keyInputState.preedit().text().codePointCount(0, keyInputState.preedit().text().length());
            return Math.clamp((int) Math.floor(dx / fontMetrics.get().cellWidthPx()), 0, codePointCount);
        }

        @Override
        public void cancelLatestCommittedText() {
        }

        @Override
        public String getSelectedText() {
            return selectedText();
        }
    }

    // A nested holder keeps installed-font enumeration lazy: the JVM initializes it only when a reported family
    // cannot be used and reverse lookup is first needed.
    private static final class FontIndex {

        private static final Map<String, List<String>> LOOKUP_FAMILIES_BY_FACE_NAME = build();

        /**
         * 构造FontIndex实例
         */
        private FontIndex() {
        }

        /**
         * 获取lookupFamilies
         *
         * @param faceName face名称
         * @return 结果字符串
         */
        private static List<String> lookupFamilies(String faceName) {
            return LOOKUP_FAMILIES_BY_FACE_NAME.getOrDefault(faceName, List.of());
        }

        /**
         * 构建
         *
         * @return 结果字符串
         */
        private static Map<String, List<String>> build() {
            HashMap<String, List<String>> index = new HashMap<String, List<String>>();
            for (String family : Font.getFamilies()) {
                for (String faceName : Font.getFontNames(family)) {
                    index.computeIfAbsent(faceName, _ -> new ArrayList<>()).add(family);
                }
            }
            return index;
        }
    }

    static record FontMetrics(
            Font regular,
            Font bold,
            Font italic,
            Font boldItalic,
            int cellWidthPx,
            int cellHeightPx,
            int baselineOffsetPx) {

        /**
         * 获取forStyle
         *
         * @param bold 参数
         * @param italic 参数
         * @return 处理结果
         */
        Font forStyle(boolean bold, boolean italic) {
            if (bold && italic) {
                return boldItalic;
            }
            if (bold) {
                return this.bold;
            }
            return italic ? this.italic : regular;
        }

    }

    static record CursorLocation(int cellX, int cellY, double pixelX, double pixelY) {

    }

    private record SelectionDrag(double x, double y, boolean rectangle) {

    }

    private record PointerPosition(double x, double y) {

    }

    private static final class ResizableCanvas extends Canvas {

        private final DoubleSupplier prefWidth;
        private final DoubleSupplier prefHeight;

        /**
         * 构造ResizableCanvas实例
         *
         * @param prefWidth pref宽度
         * @param prefHeight pref高度
         */
        private ResizableCanvas(DoubleSupplier prefWidth, DoubleSupplier prefHeight) {
            this.prefWidth = prefWidth;
            this.prefHeight = prefHeight;
        }

        @Override
        public boolean isResizable() {
            return true;
        }

        @Override
        public double prefWidth(double height) {
            return prefWidth.getAsDouble();
        }

        @Override
        public double minWidth(double height) {
            return 0;
        }

        @Override
        public double maxWidth(double height) {
            return Double.MAX_VALUE;
        }

        @Override
        public double prefHeight(double width) {
            return prefHeight.getAsDouble();
        }

        @Override
        public double minHeight(double width) {
            return 0;
        }

        @Override
        public double maxHeight(double width) {
            return Double.MAX_VALUE;
        }

        @Override
        public void resize(double width, double height) {
            setWidth(width);
            setHeight(height);
        }

    }

    /**
     * 写入字节数组
     *
     * @param bytes 字节数组
     * @return 是否满足条件
     */
    private boolean writeBytes(byte[] bytes) {
        if (ArrayUtil.isEmpty(bytes)) {
            return false;
        }
        writeCommand(new PtySession.WriteInput(bytes));
        return true;
    }

    /**
     * 获取视图
     *
     * @param viewRef 视图Ref
     * @return 处理结果
     */
    private static Consumer<Consumer<TerminalView>> withView(WeakReference<TerminalView> viewRef) {
        return action -> {
            try {
                Platform.runLater(() -> {
                    TerminalView view = viewRef.get();
                    if (view != null) {
                        action.accept(view);
                    }
                });
            } catch (Throwable _) {
                // Exceptions must not escape an FFM upcall.
            }
        };
    }

}

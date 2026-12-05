package com.jediterm.terminal.ui;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.object.Destroyable;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.fx.plus.FXConst;
import cn.oyzh.fx.plus.controls.box.FXHBox;
import cn.oyzh.fx.plus.font.FontUtil;
import cn.oyzh.fx.plus.keyboard.KeyboardUtil;
import cn.oyzh.fx.plus.menu.ContextMenuManager;
import cn.oyzh.fx.plus.mouse.MouseUtil;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.theme.ThemeStyle;
import cn.oyzh.fx.tty.TtyFontMetrics;
import cn.oyzh.fx.tty.TtyKeyListener;
import cn.oyzh.fx.tty.TtyRepaintGate;
import cn.oyzh.fx.tty.TtyScrollBarUtils;
import cn.oyzh.fx.tty.TtyTermSettingsProvider;
import cn.oyzh.fx.tty.TtyTerminalCanvas;
import cn.oyzh.fx.tty.TtyTerminalCopyPasteHandler;
import cn.oyzh.fx.tty.TtyTerminalUtil;
import com.jediterm.core.TerminalCoordinates;
import com.jediterm.core.input.KeyInputEvent;
import com.jediterm.core.typeahead.TerminalTypeAheadManager;
import com.jediterm.core.util.TermSize;
import com.jediterm.terminal.CursorShape;
import com.jediterm.terminal.HyperlinkStyle;
import com.jediterm.terminal.RequestOrigin;
import com.jediterm.terminal.StyledTextConsumer;
import com.jediterm.terminal.SubstringFinder;
import com.jediterm.terminal.TerminalColor;
import com.jediterm.terminal.TerminalCopyPasteHandler;
import com.jediterm.terminal.TerminalDisplay;
import com.jediterm.terminal.TerminalOutputStream;
import com.jediterm.terminal.TerminalStarter;
import com.jediterm.terminal.TextStyle;
import com.jediterm.terminal.emulator.ColorPalette;
import com.jediterm.terminal.emulator.charset.CharacterSets;
import com.jediterm.terminal.emulator.keyboard.KeyEventProcessingResult;
import com.jediterm.terminal.emulator.keyboard.KeyEventProcessingSettings;
import com.jediterm.terminal.emulator.keyboard.TerminalKeyEventProcessor;
import com.jediterm.terminal.emulator.mouse.MouseEventProcessingSettings;
import com.jediterm.terminal.emulator.mouse.MouseFormat;
import com.jediterm.terminal.emulator.mouse.MouseMode;
import com.jediterm.terminal.emulator.mouse.TerminalMouseListener;
import com.jediterm.terminal.model.CharBuffer;
import com.jediterm.terminal.model.JediTerminal;
import com.jediterm.terminal.model.LinesBuffer;
import com.jediterm.terminal.model.LinesStorage;
import com.jediterm.terminal.model.SelectionUtil;
import com.jediterm.terminal.model.StyleState;
import com.jediterm.terminal.model.TerminalLine;
import com.jediterm.terminal.model.TerminalLineIntervalHighlighting;
import com.jediterm.terminal.model.TerminalModelListener;
import com.jediterm.terminal.model.TerminalSelection;
import com.jediterm.terminal.model.TerminalSelectionChangesListener;
import com.jediterm.terminal.model.TerminalTextBuffer;
import com.jediterm.terminal.model.hyperlinks.LinkInfo;
import com.jediterm.terminal.model.hyperlinks.TextProcessing;
import com.jediterm.terminal.ui.hyperlinks.FXLinkInfoEx;
import com.jediterm.terminal.ui.input.FXMouseEvent;
import com.jediterm.terminal.ui.input.FXMouseWheelEvent;
import com.jediterm.terminal.ui.settings.FXDefaultSettingsProvider;
import com.jediterm.terminal.ui.settings.SettingsProvider;
import com.jediterm.terminal.util.CharUtils;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Dimension2D;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.InputMethodEvent;
import javafx.scene.input.InputMethodRequests;
import javafx.scene.input.InputMethodTextRun;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontSmoothingType;
import javafx.scene.text.FontWeight;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import kotlin.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Point;
import java.awt.Toolkit;
import java.lang.ref.WeakReference;
import java.net.URI;
import java.text.AttributedCharacterIterator;
import java.text.BreakIterator;
import java.text.CharacterIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;


public class FXTerminalPanel extends FXHBox implements Destroyable, TerminalDisplay, TerminalActionProvider {

    private final TtyTerminalCanvas canvas = new TtyTerminalCanvas();

    // we scroll a window [0, terminal_height] in the range [-history_lines_count, terminal_height]
    private ScrollBar scrollBar;

    //private boolean scrollBarThumbVisible = true;

    //    private final HBox pane = new HBox(canvasPane, scrollBar);

    private ContextMenu popup;

    private final ReadOnlyStringWrapper selectedText = new ReadOnlyStringWrapper(null);

    //private static final long serialVersionUID = -1048763516632093014L;

    public static final double SCROLL_SPEED = 0.05;

    /**
     * The value of the selection property has two types: 1)The user selects text with the mouse. 2) The value is set
     * programmatically by a client of this class. In the first case, selectedText is updated only when the user
     * has finished selecting text with the mouse. In the second case, selectedText changes immediately after the
     * selection property is modified. The value of this variable is used to control the timing of the selectedText
     * update.
     */
    private boolean updateSelectedText = true;

    /*font related*/
    private Font myNormalFont;
    private Font myItalicFont;
    private Font myBoldFont;
    private Font myBoldItalicFont;
    private double myDescent = 0;
    private double mySpaceBetweenLines = 0;
    protected Dimension2D myCharSize;
    //    private boolean myMonospaced;
    private TermSize myTermSize;
    private boolean myInitialSizeSyncDone = false;

    private TerminalStarter myTerminalStarter = null;

    private MouseMode myMouseMode = MouseMode.MOUSE_REPORTING_NONE;
    private com.jediterm.core.compatibility.Point mySelectionStartPoint = null;
    private final ObjectProperty<TerminalSelection> mySelection = new SimpleObjectProperty<>();

    private final TerminalCopyPasteHandler myCopyPasteHandler;

    private final SettingsProvider mySettingsProvider;
    private final TerminalTextBuffer myTerminalTextBuffer;

    final private StyleState myStyleState;

    /*scroll and cursor*/
    final private TerminalCursor myCursor = new TerminalCursor();

    private final FXBlinkingTextTracker myTextBlinkingTracker = new FXBlinkingTextTracker();

    /// /we scroll a window [0, terminal_height] in the range [-history_lines_count, terminal_height]
    //private final BoundedRangeModel myBoundedRangeModel = new DefaultBoundedRangeModel(0, 80, 0, 80);

    private boolean myScrollingEnabled = false;
    protected int myClientScrollOrigin;
    private final List<TtyKeyListener> myCustomKeyListeners = new CopyOnWriteArrayList<>();

    private final List<TerminalSelectionChangesListener> selectionChangesListeners = new CopyOnWriteArrayList<>();

    private String myWindowTitle = "Terminal";

    private TerminalActionProvider myNextActionProvider;
    private String myInputMethodUncommittedChars;

    private Timeline myRepaintTimer;

    /**
     * 重绘开关
     */
    private @Nullable TtyRepaintGate repaintGate;
    private final AtomicInteger scrollDy = new AtomicInteger(0);
    private final AtomicBoolean myHistoryBufferLineCountChanged = new AtomicBoolean(false);
    private final AtomicBoolean needRepaint = new AtomicBoolean(true);

    private int myMaxFPS = 50;
    private int myBlinkingPeriod = 500;
    private TerminalCoordinates myCoordsAccessor;

    private SubstringFinder.FindResult myFindResult;

    /**
     * 查找结果在滚动条上的命中标记覆盖层，不参与布局且不接收鼠标事件。
     */
    private final Canvas myFindResultScrollBar = new Canvas();

    private LinkInfo myHoveredHyperlink = null;

    private Cursor myCursorType = Cursor.DEFAULT;
    private final TerminalKeyHandler myTerminalKeyHandler = new TerminalKeyHandler();
    private FXLinkInfoEx.HoverConsumer myLinkHoverConsumer;
    private TerminalTypeAheadManager myTypeAheadManager;
    private volatile boolean myBracketedPasteMode;
    private boolean myUsingAlternateBuffer = false;
    private boolean myFillCharacterBackgroundIncludingLineSpacing;

    /**
     * 终端默认背景不透明度，用于让窗口背景图透出；文本始终使用不透明前景色
     */
    private double backgroundOpacity = 1.0;
    private @Nullable TextStyle myCachedSelectionColor;
    private @Nullable TextStyle myCachedFoundPatternColor;
    private @Nullable TextStyle myCachedHyperlinkColor;
    private Point2D myLastMousePosition;

    /**
     * 构造FXTerminalPanel实例
     *
     * @param settingsProvider settingsProvider
     * @param terminalTextBuffer 终端文本缓冲区
     * @param styleState style状态
     */
    public FXTerminalPanel(@NotNull SettingsProvider settingsProvider, @NotNull TerminalTextBuffer terminalTextBuffer, @NotNull StyleState styleState) {
        mySettingsProvider = settingsProvider;
        myTerminalTextBuffer = terminalTextBuffer;
        myStyleState = styleState;
        myTermSize = new TermSize(terminalTextBuffer.getWidth(), terminalTextBuffer.getHeight());
        myMaxFPS = mySettingsProvider.maxRefreshRate();
        myCopyPasteHandler = createCopyPasteHandler();
        this.myFindResultScrollBar.setManaged(false);
        this.myFindResultScrollBar.setMouseTransparent(true);

        updateScrolling(true);

        // // TODO: 滚动条样式
        // String css = FXTerminalPanel.class.getResource("/css/terminal-panel.css").toExternalForm();
        // this.getStylesheets().add(css);
        setScrollBarRangeProperties(0, 80, 0, 80);
        mySelection.addListener((ov) -> updateSelectedText());

        terminalTextBuffer.addModelListener(this::repaint);
        terminalTextBuffer.addHistoryBufferListener(() -> myHistoryBufferLineCountChanged.set(true));
        TextProcessing textProcessing = terminalTextBuffer.getTextProcessing();
        if (textProcessing != null) {
            textProcessing.addHyperlinkListener(this::repaint);
        }
    }

    /**
     * 设置类型AheadManager
     *
     * @param typeAheadManager 类型AheadManager
     */
    void setTypeAheadManager(@NotNull TerminalTypeAheadManager typeAheadManager) {
        myTypeAheadManager = typeAheadManager;
    }

    /**
     * 创建复制Paste处理器
     *
     * @return 处理结果
     */
    @NotNull
    protected TerminalCopyPasteHandler createCopyPasteHandler() {
        return new TtyTerminalCopyPasteHandler();
    }

    /**
     * 执行repaint处理
     */
    public void repaint() {
        needRepaint.set(true);
    }

    /**
     * 设置重绘开关
     *
     * @param repaintGate 重绘开关
     */
    public void setRepaintGate(@Nullable TtyRepaintGate repaintGate) {
        this.repaintGate = repaintGate;
    }

    /**
     * 判断是否为RepaintPaused
     *
     * @return 是否满足条件
     */
    private boolean isRepaintPaused() {
        return this.repaintGate != null && this.repaintGate.isPaused();
    }

    /**
     * 执行Repaint
     */
    private void doRepaint() {
        this.paintComponent(this.canvas.getGraphicsContext2D());
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        this.layoutFindResultScrollBar();
    }

    /**
     * 执行reinit字体Resize处理
     */
    protected void reinitFontAndResize() {
        initFont();

        sizeTerminalFromComponent();
    }

    /**
     * 初始化字体
     */
    protected void initFont() {
        myNormalFont = createFont();
        // myBoldFont = Font.font(myNormalFont.getFamily(), FontWeight.BOLD, myNormalFont.getSize());
        // myItalicFont = Font.font(myNormalFont.getFamily(), FontPosture.ITALIC, myNormalFont.getSize());
        // myBoldItalicFont = Font.font(myNormalFont.getFamily(), FontWeight.BOLD, FontPosture.ITALIC, myNormalFont.getSize());
        myBoldFont = FontUtil.newFont(myNormalFont.getFamily(), FontWeight.BOLD, myNormalFont.getSize());
        myItalicFont = FontUtil.newFont(myNormalFont.getFamily(), FontPosture.ITALIC, myNormalFont.getSize());
        myBoldItalicFont = FontUtil.newFont(myNormalFont.getFamily(), FontWeight.BOLD, FontPosture.ITALIC, myNormalFont.getSize());

        establishFontMetrics();
    }

    /**
     * 最后的滚动条值
     */
    private final DoubleAdder lastScrollValue = new DoubleAdder();

    /**
     * 是否禁用自动滚动
     */
    private final AtomicBoolean disableAutoScroll = new AtomicBoolean();

    /**
     * 初始化
     *
     * @param scrollBar scrollBar
     */
    public void init(@NotNull ScrollBar scrollBar) {
        initFont();

        this.setFocusTraversable(true);

        this.canvas.inputMethodRequestsProperty().set(new MyInputMethodRequests());
        this.canvas.setOnInputMethodTextChanged(this::processInputMethodEvent);

        this.scrollBar = scrollBar;
        // 默认只保留右侧槽位用于搜索标记，不显示滚动条本身。
        this.scrollBar.setVisible(false);
        this.scrollBar.valueProperty().addListener((observableValue, number, t1) -> {
            if (t1.doubleValue() == this.scrollBar.getMax()) {
                this.disableAutoScroll.set(false);
            } else if (t1.doubleValue() != this.lastScrollValue.doubleValue()) {
                this.disableAutoScroll.set(true);
                this.lastScrollValue.reset();
                this.lastScrollValue.add(this.scrollBar.getMin());
            }
        });

        this.canvas.prefHeightProperty().bind(this.heightProperty().subtract(2));
        this.canvas.prefWidthProperty().bind(this.widthProperty().subtract(this.scrollBar.widthProperty()));
        HBox.setHgrow(this.canvas, Priority.ALWAYS);
        this.setChild(this.canvas, scrollBar, this.myFindResultScrollBar);
        scrollBar.setOrientation(Orientation.VERTICAL);
        this.myFindResultScrollBar.setOpacity(scrollBar.getOpacity());
        scrollBar.opacityProperty().addListener((observable, oldValue, newValue) ->
                this.myFindResultScrollBar.setOpacity(newValue.doubleValue()));
        scrollBar.widthProperty().addListener(observable -> this.updateFindResultScrollBar());
        scrollBar.heightProperty().addListener(observable -> this.updateFindResultScrollBar());
        scrollBar.minProperty().addListener(observable -> this.updateFindResultScrollBar());
        scrollBar.maxProperty().addListener(observable -> this.updateFindResultScrollBar());

        this.canvas.addEventFilter(MouseEvent.MOUSE_MOVED, (e) -> {
            myLastMousePosition = createPoint(e);
            handleHyperlinks(myLastMousePosition);
        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            if (!isLocalMouseAction(e)) {
                return;
            }

            final com.jediterm.core.compatibility.Point charCoords = panelToCharCoords(createPoint(e));

            if (mySelection.get() == null) {
                // prevent unlikely case where drag started outside terminal panel
                if (mySelectionStartPoint == null) {
                    mySelectionStartPoint = charCoords;
                }
                updateSelection(new TerminalSelection(new com.jediterm.core.compatibility.Point(mySelectionStartPoint)), false);
            }
            repaint();
            updateSelectionEnd(charCoords);
            if (mySettingsProvider.copyOnSelect()) {
                handleCopyOnSelect();
            }

            if (e.getY() < 0) {
                moveScrollBar((int) ((e.getY()) * SCROLL_SPEED));
            }
            if (e.getY() > getPixelHeight()) {
                moveScrollBar((int) ((e.getY() - getPixelHeight()) * SCROLL_SPEED));
            }
        });

        this.canvas.addEventFilter(ScrollEvent.SCROLL, e -> {
            if (isLocalMouseAction(e)) {
                handleMouseWheelEvent(e, scrollBar);
            }
        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_EXITED, e -> {
            if (myLinkHoverConsumer != null) {
                myLinkHoverConsumer.onMouseExited();
                myLinkHoverConsumer = null;
            }
            updateHoveredHyperlink(null);
        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                if (e.getClickCount() == 1) {
                    mySelectionStartPoint = panelToCharCoords(createPoint(e));
                    updateSelection(null);
                    repaint();
                }
                // TODO: 隐藏并清理旧菜单
                disposePopupMenu();
            }
        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            this.requestFocus();
            repaint();
            // TODO: 更新选中内容，解决可能出现多个选区的问题
            if (mySelection.get() != null) {
                updateSelectedText();
            }
        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            this.requestFocus();
            // TODO: 隐藏并清理右键菜单
            if (this.popup != null && e.getButton() == MouseButton.PRIMARY) {
                disposePopupMenu();
            }
            Point2D point = createPoint(e);
            HyperlinkStyle hyperlink = isFollowLinkEvent(e) ? findHyperlink(point) : null;
            if (hyperlink != null) {
                hyperlink.getLinkInfo().navigate();
            } else if (e.getButton() == MouseButton.PRIMARY && isLocalMouseAction(e)) {
                int count = e.getClickCount();
                if (count == 1) {
                    // do nothing
                } else if (count == 2) {
                    // select word
                    final com.jediterm.core.compatibility.Point charCoords = panelToCharCoords(point);
                    com.jediterm.core.compatibility.Point start = SelectionUtil.getPreviousSeparator(charCoords, myTerminalTextBuffer);
                    com.jediterm.core.compatibility.Point stop = SelectionUtil.getNextSeparator(charCoords, myTerminalTextBuffer);
                    updateSelection(new TerminalSelection(start));
                    updateSelectionEnd(stop);
                    if (mySettingsProvider.copyOnSelect()) {
                        handleCopyOnSelect();
                    }
                } else if (count == 3) {
                    // select line
                    final com.jediterm.core.compatibility.Point charCoords = panelToCharCoords(point);
                    int startLine = charCoords.y;
                    while (startLine > -getScrollLinesStorage().getSize()
                            && myTerminalTextBuffer.getLine(startLine - 1).isWrapped()) {
                        startLine--;
                    }
                    int endLine = charCoords.y;
                    while (endLine < myTerminalTextBuffer.getHeight()
                            && myTerminalTextBuffer.getLine(endLine).isWrapped()) {
                        endLine++;
                    }
                    updateSelection(new TerminalSelection(new com.jediterm.core.compatibility.Point(0, startLine)));
                    updateSelectionEnd(new com.jediterm.core.compatibility.Point(myTermSize.getColumns(), endLine));
                    if (mySettingsProvider.copyOnSelect()) {
                        handleCopyOnSelect();
                    }
                }
            } else if (e.getButton() == MouseButton.MIDDLE && mySettingsProvider.pasteOnMiddleMouseClick() && isLocalMouseAction(e)) {
                handlePasteSelection();
            } else if (e.getButton() == MouseButton.SECONDARY) {
                HyperlinkStyle contextHyperlink = findHyperlink(point);
                TerminalActionProvider provider = getTerminalActionProvider(contextHyperlink != null ? contextHyperlink.getLinkInfo() : null, e);
                // 上下文事件
                this.showPopupMenu(provider, this.canvas, e);
            }
            repaint();
        });

        // 上下文事件
        this.canvas.setOnContextMenuRequested(event -> {
            event.consume();
            if (event.isKeyboardTrigger()) {
                Point2D point = createPoint(event);
                HyperlinkStyle contextHyperlink = findHyperlink(point);
                TerminalActionProvider provider = getTerminalActionProvider(contextHyperlink != null ? contextHyperlink.getLinkInfo() : null, null);
                this.showPopupMenu(provider, this.canvas, event);
            }
        });

        this.widthProperty().addListener((ov) -> {
            sizeTerminalFromComponent();
        });
        this.heightProperty().addListener((ov) -> {
            sizeTerminalFromComponent();
        });

        myFillCharacterBackgroundIncludingLineSpacing = mySettingsProvider.shouldFillCharacterBackgroundIncludingLineSpacing();
        this.canvas.focusedProperty().addListener((ov, oldV, newV) -> {
            if (newV) {
                myFillCharacterBackgroundIncludingLineSpacing = mySettingsProvider.shouldFillCharacterBackgroundIncludingLineSpacing();
                myCursor.cursorChanged();
            } else {
                myCursor.cursorChanged();

                handleHyperlinks(this.canvas);
            }
        });

        this.scrollBar.valueProperty().addListener((ov) -> {
            myClientScrollOrigin = resolveSwingScrollBarValue();
            repaint();
        });

        createRepaintTimer();

        // 事件处理
        this.canvas.addEventFilter(KeyEvent.ANY, this::handleKeyEvent);
    }

    /**
     * 判断是否为FollowLink事件
     *
     * @param e 参数
     * @return 是否满足条件
     */
    private boolean isFollowLinkEvent(@NotNull MouseEvent e) {
        // TODO: 仅按下主修饰键才触发
        if (!MouseUtil.isMainModifierDown(e)) {
            return false;
        }
        // TODO: 修复可能出现超链接无法点击事件
        return e.getClickCount() == 1 && e.getButton() == MouseButton.PRIMARY;
        //        return myCursorType == Cursor.HAND && e.getButton() == MouseButton.PRIMARY;
    }

    /**
     * 处理鼠标Wheel事件
     *
     * @param e 参数
     * @param scrollBar scrollBar
     */
    protected void handleMouseWheelEvent(@NotNull ScrollEvent e, @NotNull ScrollBar scrollBar) {
        double unitsToScroll = getUnitsToScroll(e);
        if (e.isShiftDown() || unitsToScroll == 0 || Math.abs(e.getDeltaY()) < 0.01) {
            return;
        }
        moveScrollBar(unitsToScroll);
        e.consume();
    }

    /**
     * 处理Hyperlinks
     *
     * @param panelPoint panel点
     */
    private void handleHyperlinks(@NotNull Point2D panelPoint) {
        Cell cell = panelPointToCell(panelPoint);
        HyperlinkStyle linkStyle = findHyperlink(cell);
        LinkInfo linkInfo = linkStyle != null ? linkStyle.getLinkInfo() : null;
        FXLinkInfoEx.HoverConsumer linkHoverConsumer = FXLinkInfoEx.getHoverConsumer(linkInfo);
        if (linkHoverConsumer != myLinkHoverConsumer) {
            if (myLinkHoverConsumer != null) {
                myLinkHoverConsumer.onMouseExited();
            }
            if (linkHoverConsumer != null) {
                LineCellInterval lineCellInterval = findIntervalWithStyle(cell, linkStyle);
                linkHoverConsumer.onMouseEntered(this.canvas.getCanvas(), getBounds(lineCellInterval));
            }
        }
        myLinkHoverConsumer = linkHoverConsumer;
        if (linkStyle != null && linkStyle.getHighlightMode() != HyperlinkStyle.HighlightMode.NEVER) {
            updateHoveredHyperlink(linkStyle.getLinkInfo());
        }
        else {
            updateHoveredHyperlink(null);
        }
    }

    /**
     * 更新HoveredHyperlink
     *
     * @param hoveredHyperlink hoveredHyperlink
     */
    private void updateHoveredHyperlink(@Nullable LinkInfo hoveredHyperlink) {
        if (myHoveredHyperlink != hoveredHyperlink) {
            updateCursor(hoveredHyperlink != null ? Cursor.HAND : Cursor.DEFAULT);
            myHoveredHyperlink = hoveredHyperlink;
            repaint();
        }
    }

    /**
     * 查找间隔Style
     *
     * @param initialCell initial单元格
     * @param style 参数
     * @return 处理结果
     */
    private @NotNull LineCellInterval findIntervalWithStyle(@NotNull Cell initialCell, @NotNull HyperlinkStyle style) {
//        int startColumn = initialCell.getColumn();
//        while (startColumn > 0 && style == myTerminalTextBuffer.getStyleAt(startColumn - 1, initialCell.getLine())) {
//            startColumn--;
//        }
//        int endColumn = initialCell.getColumn();
//        while (endColumn < myTerminalTextBuffer.getWidth() - 1 && style == myTerminalTextBuffer.getStyleAt(endColumn + 1, initialCell.getLine())) {
//            endColumn++;
//        }
//        return new LineCellInterval(initialCell.getLine(), startColumn, endColumn);
        int line = initialCell.getLine();
        int column = initialCell.getColumn();
        TerminalTextBuffer buffer = myTerminalTextBuffer;
        if (buffer == null || !buffer.tryLock()) {
            return new LineCellInterval(line, column, column);
        }
        try {
            if (!isValidCell(buffer, line, column)) {
                return new LineCellInterval(line, column, column);
            }
            int startColumn = column;
            while (startColumn > 0 && style == buffer.getStyleAt(startColumn - 1, line)) {
                startColumn--;
            }
            int endColumn = column;
            while (endColumn < buffer.getWidth() - 1 && style == buffer.getStyleAt(endColumn + 1, line)) {
                endColumn++;
            }
            return new LineCellInterval(line, startColumn, endColumn);
        } catch (Exception ex) {
            JulLog.debug("findIntervalWithStyle error", ex);
            return new LineCellInterval(line, column, column);
        } finally {
            buffer.unlock();
        }
    }

    /**
     * 处理Hyperlinks
     *
     * @param component 参数
     */
    private void handleHyperlinks(Node component) {
        try {
            Point2D a = myLastMousePosition != null ? myLastMousePosition : component.localToScreen(0, 0);
            if (a != null) {
                handleHyperlinks(a);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JulLog.error("handleHyperlinks error", ex);
        }
    }

    /**
     * 查找Hyperlink
     *
     * @param p 参数
     * @return 处理结果
     */
    private @Nullable HyperlinkStyle findHyperlink(@NotNull Point2D p) {
        return findHyperlink(panelPointToCell(p));
    }

    /**
     * 查找Hyperlink
     *
     * @param cell 单元格
     * @return 处理结果
     */
    private @Nullable HyperlinkStyle findHyperlink(@Nullable Cell cell) {
        TerminalTextBuffer buffer = myTerminalTextBuffer;
        if (cell == null || buffer == null || !buffer.tryLock()) {
            return null;
        }
        try {
            int line = cell.getLine();
            int column = cell.getColumn();
            if (isValidCell(buffer, line, column)) {
                TextStyle style = buffer.getStyleAt(column, line);
                if (style instanceof HyperlinkStyle) {
                    return (HyperlinkStyle) style;
                }
            }
        } catch (Exception ex) {
            JulLog.debug("findHyperlink error", ex);
        } finally {
            buffer.unlock();
        }
//        try {
//            if (cell != null && cell.getColumn() >= 0 && cell.getColumn() < myTerminalTextBuffer.getWidth() && cell.getLine() >= -myTerminalTextBuffer.getHistoryLinesCount() &&
//                    cell.getLine() <= myTerminalTextBuffer.getHeight()) {
//                TextStyle style = myTerminalTextBuffer.getStyleAt(cell.getColumn(), cell.getLine());
//                if (style instanceof HyperlinkStyle) {
//                    return (HyperlinkStyle) style;
//                }
//            }
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
        return null;
    }

    /**
     * 校验终端单元格是否位于有效的历史行或屏幕行范围内。
     *
     * @param buffer 缓冲区
     * @param line 行
     * @param column 列
     */
    private static boolean isValidCell(@NotNull TerminalTextBuffer buffer, int line, int column) {
        return line >= -buffer.getHistoryLinesCount()
                && line < buffer.getHeight()
                && column >= 0
                && column < buffer.getWidth();
    }

    /**
     * 更新Cursor
     *
     * @param cursorType cursor类型
     */
    private void updateCursor(Cursor cursorType) {
        if (cursorType != myCursorType) {
            myCursorType = cursorType;
            setCursor(myCursorType);
        }
    }

    /**
     * 创建RepaintTimer
     */
    private void createRepaintTimer() {
        if (myRepaintTimer != null) {
            myRepaintTimer.stop();
        }
        myRepaintTimer = new Timeline(new KeyFrame(Duration.millis(1000 / myMaxFPS), new WeakRedrawTimer(this)));
        myRepaintTimer.setCycleCount(Timeline.INDEFINITE);
        myRepaintTimer.play();
    }

    /**
     * 判断是否为Local鼠标Action
     *
     * @param e 参数
     * @return 是否满足条件
     */
    public boolean isLocalMouseAction(MouseEvent e) {
        return mySettingsProvider.forceActionOnMouseReporting() || (isMouseReporting() == e.isShiftDown());
    }

    /**
     * 判断是否为Local鼠标Action
     *
     * @param e 参数
     * @return 是否满足条件
     */
    public boolean isLocalMouseAction(ScrollEvent e) {
        return mySettingsProvider.forceActionOnMouseReporting() || (isMouseReporting() == e.isShiftDown());
    }

    /**
     * 判断是否为Remote鼠标Action
     *
     * @param e 参数
     * @return 是否满足条件
     */
    public boolean isRemoteMouseAction(MouseEvent e) {
        return isMouseReporting() && !e.isShiftDown();
    }

    /**
     * 判断是否为Remote鼠标Action
     *
     * @param e 参数
     * @return 是否满足条件
     */
    public boolean isRemoteMouseAction(ScrollEvent e) {
        return isMouseReporting() && !e.isShiftDown();
    }

    /**
     * 设置BlinkingPeriod
     *
     * @param blinkingPeriod blinkingPeriod
     */
    public void setBlinkingPeriod(int blinkingPeriod) {
        myBlinkingPeriod = blinkingPeriod;
    }

    /**
     * 设置CoordAccessor
     *
     * @param coordAccessor coordAccessor
     */
    public void setCoordAccessor(TerminalCoordinates coordAccessor) {
        myCoordsAccessor = coordAccessor;
    }

    /**
     * 设置Find结果
     *
     * @param findResult find结果
     */
    public void setFindResult(@Nullable SubstringFinder.FindResult findResult) {
        myFindResult = findResult;
        this.updateFindResultScrollBar();
        repaint();
    }

    /**
     * 获取Find结果
     *
     * @return 获取到的Find结果
     */
    public SubstringFinder.FindResult getFindResult() {
        return myFindResult;
    }

    /**
     * 是否显示滚动条。默认隐藏，仅保留右侧搜索标记槽位。
     *
     * @return 是否显示
     */
    public boolean isScrollBarVisible() {
        return this.scrollBar != null && this.scrollBar.isVisible();
    }

    /**
     * 设置滚动条是否显示。
     *
     * @param visible 是否显示
     */
    public void setScrollBarVisible(boolean visible) {
        if (this.scrollBar == null) {
            return;
        }
        this.scrollBar.setVisible(visible);
        this.updateFindResultScrollBar();
    }

    /**
     * 将命中标记覆盖层对齐到滚动条，并按照当前查找结果重绘。
     */
    private void layoutFindResultScrollBar() {
        if (this.scrollBar == null) {
            return;
        }
        // 标记覆盖层固定在面板右侧预留槽位，不依赖滚动条是否可见或是否可滚动。
        double gutterWidth = this.scrollBar.getWidth() > 0 ? this.scrollBar.getWidth() : 8;
        gutterWidth = Math.min(gutterWidth, this.getWidth());
        double height = this.getHeight();
        if (gutterWidth <= 0 || height <= 0) {
            this.clearFindResultScrollBar();
            return;
        }
        double x = Math.max(0, this.getWidth() - gutterWidth);
        this.myFindResultScrollBar.setLayoutX(x);
        this.myFindResultScrollBar.setLayoutY(0);
        this.myFindResultScrollBar.setWidth(gutterWidth);
        this.myFindResultScrollBar.setHeight(height);
        this.paintFindResultScrollBar();
    }

    /**
     * 更新Find结果ScrollBar
     */
    private void updateFindResultScrollBar() {
        if (Platform.isFxApplicationThread()) {
            this.layoutFindResultScrollBar();
        } else {
            Platform.runLater(this::layoutFindResultScrollBar);
        }
    }

    /**
     * 清空Find结果ScrollBar
     */
    private void clearFindResultScrollBar() {
        this.myFindResultScrollBar.getGraphicsContext2D().clearRect(0, 0,
                this.myFindResultScrollBar.getWidth(), this.myFindResultScrollBar.getHeight());
    }

    /**
     * 按照 Swing FindResultScrollBarUI 的算法绘制命中标记。
     */
    private void paintFindResultScrollBar() {
        this.clearFindResultScrollBar();
        if (this.scrollBar == null || this.myFindResult == null || this.myFindResult.getItems().isEmpty()) {
            return;
        }
        int modelHeight = (int) (this.scrollBar.getMax() - this.scrollBar.getMin());
        int trackHeight = (int) this.myFindResultScrollBar.getHeight();
        double trackWidth = this.myFindResultScrollBar.getWidth();
        if (modelHeight <= 0 || trackHeight <= 0 || trackWidth <= 0) {
            return;
        }
        int anchorHeight = Math.max(2, trackHeight / modelHeight);
        TextStyle foundPatternColor = this.mySettingsProvider.getFoundPatternColor();
        com.jediterm.core.Color color = foundPatternColor.getBackground() != null
                ? this.toBackground(foundPatternColor.getBackground()) : this.getWindowBackground();
        Color markerColor = FXTransformers.toFxColor(color);
        if (markerColor == null) {
            return;
        }
        GraphicsContext gfx = this.myFindResultScrollBar.getGraphicsContext2D();
        gfx.setFill(markerColor);
        for (SubstringFinder.FindResult.FindItem item : this.myFindResult.getItems()) {
            int where = trackHeight * item.getStart().y / modelHeight;
            gfx.fillRect(0, where, trackWidth, anchorHeight);
        }
    }

    /**
     * 查询前一个Find结果Item
     *
     * @return 处理结果
     */
    public @Nullable SubstringFinder.FindResult selectPrevFindResultItem() {
        return selectPrevOrNextFindResultItem(false);
    }

    /**
     * 查询下一个Find结果Item
     *
     * @return 处理结果
     */
    public @Nullable SubstringFinder.FindResult selectNextFindResultItem() {
        return selectPrevOrNextFindResultItem(true);
    }

    /**
     * 查询前一个Or下一个Find结果Item
     *
     * @param next 下一个
     * @return 处理结果
     */
    protected @Nullable SubstringFinder.FindResult selectPrevOrNextFindResultItem(boolean next) {
        if (myFindResult != null && !myFindResult.getItems().isEmpty()) {
            SubstringFinder.FindResult.FindItem item = next ? myFindResult.nextFindItem() : myFindResult.prevFindItem();
            selectFindResultItem(item);
            repaint();
            return myFindResult;
        }
        return null;
    }

    /**
     * 查询Find结果Item
     *
     * @param item 参数
     */
    protected void selectFindResultItem(SubstringFinder.FindResult.FindItem item) {
        int historyLineCount = getTerminalTextBuffer().getHistoryLinesCount();
        int screenLineCount = getTerminalTextBuffer().getScreenLinesCount();
        TerminalSelection selection = new TerminalSelection(new com.jediterm.core.compatibility.Point(item.getStart().x,
                item.getStart().y - myTerminalTextBuffer.getHistoryLinesCount()),
                new com.jediterm.core.compatibility.Point(item.getEnd().x, item.getEnd().y - myTerminalTextBuffer.getHistoryLinesCount()));
        updateSelection(selection);
        if (JulLog.isDebugEnabled()) {
            JulLog.debug("Find selection start: {} / {}, end: {} / {}", item.getStart().x, item.getStart().y,
                    item.getEnd().x, item.getEnd().y);
        }
        if (mySelection.get().getStart().y < getTerminalTextBuffer().getHeight() / 2) {
            double value = TtyScrollBarUtils.getValueFor(item.getStart().y, historyLineCount + screenLineCount,
                    scrollBar.getMin(), scrollBar.getMax());
            this.scrollBar.setValue(value);
        } else {
            this.scrollBar.setValue(this.scrollBar.getMax());
        }
    }

    static class WeakRedrawTimer implements EventHandler<ActionEvent> {

        private final WeakReference<FXTerminalPanel> ref;

        /**
         * 构造WeakRedrawTimer实例
         *
         * @param terminalPanel 终端Panel
         */
        public WeakRedrawTimer(FXTerminalPanel terminalPanel) {
            this.ref = new WeakReference<>(terminalPanel);
        }

        @Override
        public void handle(ActionEvent e) {
            FXTerminalPanel terminalPanel = ref.get();
            if (terminalPanel != null) {
                terminalPanel.myCursor.changeStateIfNeeded();
                terminalPanel.myTextBlinkingTracker.updateState(terminalPanel.mySettingsProvider, terminalPanel);
                terminalPanel.updateScrolling(false);
                if (terminalPanel.needRepaint.get() && !terminalPanel.isRepaintPaused()) {
                    terminalPanel.needRepaint.set(false);
                    try {
                        terminalPanel.doRepaint();
                    } catch (Exception ex) {
                        JulLog.error("Error while terminal panel redraw", ex);
                    }
                }
            } else if (e.getSource() instanceof Timeline timeline) { // terminalPanel was garbage collected
                //                Timeline timeline = (Timeline) e.getSource();
                // TODO???
                //                timeline.removeActionListener(this);
                timeline.stop();
                timeline.getKeyFrames().clear();
            }
        }
    }

    @Override
    public void terminalMouseModeSet(@NotNull MouseMode mouseMode) {
        myMouseMode = mouseMode;
    }

    @Override
    public void setMouseFormat(@NotNull MouseFormat mouseFormat) {}

    /**
     * 判断是否为鼠标Reporting
     *
     * @return 是否满足条件
     */
    private boolean isMouseReporting() {
        return myMouseMode != MouseMode.MOUSE_REPORTING_NONE;
    }

    /**
     * Scroll to bottom to ensure the cursor will be visible.
     */
    private void scrollToBottom() {
        // Scroll to bottom even if the cursor is on the last line, i.e. it's currently visible.
        // This will address the cases when the scroll is fixed to show some history lines, Enter is hit and after
        // Enter processing, the cursor will be pushed out of visible area unless scroll is reset to screen buffer.
        int delta = 1;
        int zeroBasedCursorY = myCursor.myCursorCoordinates.y - 1;
        if (zeroBasedCursorY + delta >= myClientScrollOrigin + myTermSize.getRows()) {
            scrollBar.setValue(scrollBar.getMax());
        }
    }

    /**
     * 执行pageUp处理
     */
    private void pageUp() {
        moveScrollBar(-myTermSize.getRows());
    }

    /**
     * 执行pageDown处理
     */
    private void pageDown() {
        moveScrollBar(myTermSize.getRows());
    }

    /**
     * 执行scrollUp处理
     */
    private void scrollUp() {
        moveScrollBar(-1);
    }

    /**
     * 执行scrollDown处理
     */
    private void scrollDown() {
        moveScrollBar(1);
    }

    /**
     * 移动滚动条到指定位置
     *
     * @param k 位置
     */
    private void moveScrollBar(double k) {
        var newValue = resolveJavaFxScrollBarValue(myClientScrollOrigin + k);
        if (newValue < this.scrollBar.getMin()) {
            this.scrollBar.setValue(scrollBar.getMin());
        } else if (newValue > this.scrollBar.getMax()) {
            this.scrollBar.setValue(this.scrollBar.getMax());
        } else {
            this.scrollBar.setValue(newValue);
        }
    }

    /**
     * 创建字体
     *
     * @return 处理结果
     */
    protected Font createFont() {
        if (this.mySettingsProvider instanceof FXDefaultSettingsProvider settingsProvider) {
            return settingsProvider.getFXTerminalFont();
        }
        return Font.getDefault();
    }

    /**
     * 将panel转换为字符Coords
     *
     * @param p 参数
     * @return 处理结果
     */
    private @NotNull com.jediterm.core.compatibility.Point panelToCharCoords(final Point2D p) {
        Cell cell = panelPointToCell(p);
        return new com.jediterm.core.compatibility.Point(cell.getColumn(), cell.getLine());
    }

    /**
     * 将panel点转换为单元格
     *
     * @param p 参数
     * @return 处理结果
     */
    private @NotNull Cell panelPointToCell(@NotNull Point2D p) {
        try {
            int xDiff = (int) p.getX() - getInsetX();
            int x = Math.min(xDiff / (int) myCharSize.getWidth(), getColumnCount() - 1);
            x = Math.max(0, x);
            int y = Math.min((int) p.getY() / (int) myCharSize.getHeight(), getRowCount() - 1) + myClientScrollOrigin;
            return new Cell(y, x);
        } catch (Exception ex) {
            ex.printStackTrace();
            JulLog.error("panelPointToCell error", ex);
        }
        return new Cell(0, 0);
    }

    /**
     * 复制Selection
     *
     * @param selectionStart selectionStart
     * @param selectionEnd selectionEnd
     * @param useSystemSelectionClipboardIfAvailable useSystemSelectionClipboardIfAvailable
     */
    private void copySelection(@Nullable com.jediterm.core.compatibility.Point selectionStart,
                               @Nullable com.jediterm.core.compatibility.Point selectionEnd,
                               boolean useSystemSelectionClipboardIfAvailable) {
        if (selectionStart == null || selectionEnd == null) {
            return;
        }
        String selectionText = SelectionUtil.getSelectionText(selectionStart, selectionEnd, myTerminalTextBuffer);
        if (selectionText.length() != 0) {
            myCopyPasteHandler.setContents(selectionText, useSystemSelectionClipboardIfAvailable);
        }
    }

    /**
     * 执行pasteFromClipboard处理
     *
     * @param useSystemSelectionClipboardIfAvailable useSystemSelectionClipboardIfAvailable
     */
    private void pasteFromClipboard(boolean useSystemSelectionClipboardIfAvailable) {
        String text = myCopyPasteHandler.getContents(useSystemSelectionClipboardIfAvailable);

        if (text == null) {
            return;
        }

        try {
            // Sanitize clipboard text to use CR as the line separator.
            // See https://github.com/JetBrains/jediterm/issues/136.
            // On Windows, Java automatically does this CRLF->LF sanitization, but
            // other terminals on Unix typically also do this sanitization, so
            // maybe JediTerm also should.
            if (!OSUtil.isWindows()) {
                text = text.replace("\r\n", "\n");
            }
            text = text.replace('\n', '\r');

            // TODO: 禁用此处特性（暂时保留此功能）
            if (myBracketedPasteMode) {
                text = "\u001b[200~" + text + "\u001b[201~";
            }
            myTerminalStarter.sendString(text, true);
        } catch (RuntimeException e) {
            JulLog.info("", e);
        }
    }

    /**
     * 获取Clipboard字符串
     *
     * @return 获取到的Clipboard字符串
     */
    @Nullable
    private String getClipboardString() {
        return myCopyPasteHandler.getContents(false);
    }

    /**
     * 从Component获取终端大小
     *
     * @return 获取到的终端大小
     */
    public @Nullable TermSize getTerminalSizeFromComponent() {
        int columns = ((int) this.canvas.getWidth() - getInsetX()) / (int) myCharSize.getWidth();
        int rows = (int) this.canvas.getHeight() / (int) myCharSize.getHeight();
        return rows > 0 && columns > 0 ? new TermSize(columns, rows) : null;
    }

    /**
     * 执行大小终端FromComponent处理
     */
    private void sizeTerminalFromComponent() {
        if (myTerminalStarter != null) {
            TermSize newSize = getTerminalSizeFromComponent();
            if (newSize != null) {
                newSize = JediTerminal.ensureTermMinimumSize(newSize);
                if (!myTermSize.equals(newSize) || !myInitialSizeSyncDone) {
                    myTermSize = newSize;
                    myInitialSizeSyncDone = true;
                    myTypeAheadManager.onResize();
                    myTerminalStarter.postResize(newSize, RequestOrigin.User);
                }
            }
        }
    }

    /**
     * 设置终端Starter
     *
     * @param terminalStarter 终端Starter
     */
    public void setTerminalStarter(final TerminalStarter terminalStarter) {
        myTerminalStarter = terminalStarter;
        sizeTerminalFromComponent();
    }

    /**
     * 添加Custom键监听器
     *
     * @param keyListener 键监听器
     */
    public void addCustomKeyListener(@NotNull TtyKeyListener keyListener) {
        myCustomKeyListeners.add(keyListener);
    }

    /**
     * 删除Custom键监听器
     *
     * @param keyListener 键监听器
     */
    public void removeCustomKeyListener(@NotNull TtyKeyListener keyListener) {
        myCustomKeyListeners.remove(keyListener);
    }

    /**
     * 添加Selection监听器
     *
     * @param selectionListener selection监听器
     */
    public void addSelectionListener(@NotNull TerminalSelectionChangesListener selectionListener) {
        selectionChangesListeners.add(selectionListener);
    }

    /**
     * 删除Selection监听器
     *
     * @param selectionListener selection监听器
     */
    public void removeSelectionListener(@NotNull TerminalSelectionChangesListener selectionListener) {
        selectionChangesListeners.remove(selectionListener);
    }

    @Override
    public void onResize(@NotNull TermSize newTermSize, @NotNull RequestOrigin origin) {
        myTermSize = newTermSize;
        //        this.canvas.setPrefWidth(getPixelHeight());
        //        this.canvas.setPrefHeight(getPixelWidth());
        Platform.runLater(() -> updateScrolling(true));
    }

    // TODO: 优化版字体度量
    private void establishFontMetrics() {
        final float lineSpacing = getLineSpacing();
        com.sun.javafx.tk.FontMetrics fontMetrics = getFXFontMetrics(myNormalFont);
        // Deliberately ascent + descent and not getLineHeight(): the line height also contains the font's
        // leading (Consolas has leading = 2.4px at size 14, line height 16.4 vs 14.0), which would make every
        // row ~3px taller and cost roughly 18% of the rows. For most fonts leading is 0 and both are equal.
        double fontMetricsHeight = fontMetrics.getAscent() + fontMetrics.getDescent();

        myCharSize = new Dimension2D(Math.round(fontMetrics.getCharWidth('W')), Math.round(Math.ceil(fontMetricsHeight * lineSpacing)));
        mySpaceBetweenLines = Math.max(0, (int) Math.round(((myCharSize.getHeight() - fontMetricsHeight) / 2) * 2));
        myDescent = fontMetrics.getDescent();
        if (JulLog.isDebugEnabled()) {
            JulLog.debug("font=" + myNormalFont.getName()
                    + ", ascent=" + fontMetrics.getAscent()
                    + ", descent=" + fontMetrics.getDescent()
                    + ", leading=" + fontMetrics.getLeading()
                    + ", lineHeight=" + fontMetrics.getLineHeight()
                    + " -> charSize=" + myCharSize.getWidth() + "x" + myCharSize.getHeight()
                    + ", spaceBetweenLines=" + mySpaceBetweenLines);
        }
    }

    //private void establishFontMetrics() {
    //    TtyFontMetrics fontMetrics = TtyFontMetrics.create(myNormalFont, "W");
    //    final float lineSpacing = getLineSpacing();
    //    double fontMetricsHeight = fontMetrics.getHeight();
    //
    //    myCharSize = new Dimension2D(Math.round(fontMetrics.getWidth()), Math.round(Math.ceil(fontMetricsHeight * lineSpacing)));
    //    mySpaceBetweenLines = Math.max(0, (int) Math.round(((myCharSize.getHeight() - fontMetricsHeight) / 2) * 2));
    //    myDescent = fontMetrics.getDescent();
    //    if (JulLog.isDebugEnabled()) {
    //        // The magic +2 here is to give lines a tiny bit of extra height to avoid clipping when rendering some Apple
    //        // emoji, which are slightly higher than the font metrics reported character height :(
    //        double oldCharHeight = fontMetricsHeight + (int) (lineSpacing * 2) + 2;
    //        double oldDescent = fontMetrics.getDescent() + (int) lineSpacing;
    //        if (JulLog.isDebugEnabled()) {
    //            JulLog.debug("charHeight=" + oldCharHeight + "->" + myCharSize.getHeight() +
    //                    ", descent=" + oldDescent + "->" + myDescent);
    //        }
    //    }
    //    // TODO
    //    //    var myMonospaced = isMonospaced(fo);
    //    //    if (!myMonospaced) {
    //    //      JulLog.info("WARNING: Font " + myNormalFont.getName() + " is non-monospaced");
    //    //    }
    //}

    /**
     * JavaFX 的字体度量（ascent/descent/leading/lineHeight/charWidth），直接取自平台字体，
     * 而不是用 Text 节点反推。
     *
     * @param font 字体
     */
    private static com.sun.javafx.tk.FontMetrics getFXFontMetrics(@NotNull Font font) {
        return com.sun.javafx.tk.Toolkit.getToolkit().getFontLoader().getFontMetrics(font);
    }

    /**
     * 获取行Spacing
     *
     * @return 获取到的行Spacing
     */
    private float getLineSpacing() {
        if (myTerminalTextBuffer.isUsingAlternateBuffer() && mySettingsProvider.shouldDisableLineSpacingForAlternateScreenBuffer()) {
            return 1.0f;
        }
        return mySettingsProvider.getLineSpacing();
    }

    //  private static boolean isMonospaced(FontMetrics fontMetrics) {
    //    boolean isMonospaced = true;
    //    int charWidth = -1;
    //    for (int codePoint = 0; codePoint < 128; codePoint++) {
    //      if (Character.isValidCodePoint(codePoint)) {
    //        char character = (char) codePoint;
    //        if (isWordCharacter(character)) {
    //          int w = fontMetrics.charWidth(character);
    //          if (charWidth != -1) {
    //            if (w != charWidth) {
    //              isMonospaced = false;
    //              break;
    //            }
    //          } else {
    //            charWidth = w;
    //          }
    //        }
    //      }
    //    }
    //    return isMonospaced;
    //  }

//    private static boolean isWordCharacter(char character) {
//        return Character.isLetterOrDigit(character);
//    }

    /**
     * 初始化Antialiasing
     *
     * @param gfx 参数
     */
    protected void setupAntialiasing(GraphicsContext gfx) {
        if (this.mySettingsProvider.useAntialiasing()) {
            // Important! FontSmoothingType.LCD is very slow
            gfx.setFontSmoothingType(FontSmoothingType.GRAY);
            gfx.setImageSmoothing(true);
        } else {
            gfx.setImageSmoothing(false);
        }
    }

    /**
     * 获取FXBackground
     *
     * @return 获取到的FXBackground
     */
    public @NotNull javafx.scene.paint.Color getFXBackground() {
        return this.applyBackgroundOpacity(FXTransformers.toFxColor(getWindowBackground()));
    }

    /**
     * 获取终端默认背景不透明度
     *
     * @return 不透明度，1表示完全不透明
     */
    public double getBackgroundOpacity() {
        return this.backgroundOpacity;
    }

    /**
     * 设置终端背景不透明度。背景色统一按该透明度绘制，文本前景色保持不透明。
     *
     * @param backgroundOpacity 不透明度，范围0-1
     */
    public void setBackgroundOpacity(double backgroundOpacity) {
        double value = Math.max(0, Math.min(1, backgroundOpacity));
        if (Double.compare(this.backgroundOpacity, value) == 0) {
            return;
        }
        this.backgroundOpacity = value;
        this.repaint();
    }

    /**
     * 应用BackgroundOpacity
     *
     * @param color 颜色
     * @return 处理结果
     */
    private @NotNull javafx.scene.paint.Color applyBackgroundOpacity(@NotNull javafx.scene.paint.Color color) {
        if (this.backgroundOpacity >= 1 || color.getOpacity() <= 0) {
            return color;
        }
        return new javafx.scene.paint.Color(color.getRed(), color.getGreen(), color.getBlue(), color.getOpacity() * this.backgroundOpacity);
    }

    /**
     * 是否为终端默认背景。只有默认背景跟随窗口透出，ANSI/选中背景保持不透明。
     *
     * @param style 参数
     */
    private boolean isDefaultBackgroundStyle(@NotNull TextStyle style) {
        if (style.hasOption(TextStyle.Option.INVERSE)) {
            return false;
        }
        // HyperlinkStyle 的背景由 provider 按当前主题动态生成，不是终端内容里的 ANSI 背景；
        // 它必须和终端默认背景一样受 backgroundOpacity 控制，否则主题切换后会留下色块。
        if (style instanceof HyperlinkStyle) {
            return true;
        }
        TerminalColor background = style.getBackground();
        if (background == null) {
            return true;
        }
        javafx.scene.paint.Color color = FXTransformers.toFxColor(this.toBackground(background));
        javafx.scene.paint.Color window = FXTransformers.toFxColor(this.getWindowBackground());
        return color.equals(window);
    }

    /**
     * 获取FXForeground
     *
     * @return 获取到的FXForeground
     */
    public @NotNull javafx.scene.paint.Color getFXForeground() {
        return FXTransformers.toFxColor(getWindowForeground());
    }

    /**
     * 执行paintComponent处理
     *
     * @param gfx 参数
     */
    public void paintComponent(GraphicsContext gfx) {
        resetColorCache();

        setupAntialiasing(gfx);

        // 半透明背景时需要先清空上一帧，避免文字和背景叠加产生残影
        gfx.clearRect(0, 0, this.getTermWidth(), this.getTermHeight());
        if (this.backgroundOpacity >= 1) {
            gfx.setFill(getFXBackground());
            gfx.fillRect(0, 0, this.getTermWidth(), this.getTermHeight());
        }
        this.fixScrollBarThumbVisibility();

        try {
            myTerminalTextBuffer.lock();
            // update myClientScrollOrigin as scrollArea might have been invoked after last WeakRedrawTimer action
            updateScrolling(false);
            myTerminalTextBuffer.processHistoryAndScreenLines(myClientScrollOrigin, myTermSize.getRows(), new StyledTextConsumer() {
                final int columnCount = getColumnCount();

                @Override
                public void consume(int x, int y, @NotNull TextStyle style, @NotNull CharBuffer characters, int startRow) {
                    int row = y - startRow;
                    drawCharacters(x, row, style, characters, gfx, myFillCharacterBackgroundIncludingLineSpacing);

                    if (myFindResult != null) {
                        List<Pair<Integer, Integer>> ranges = myFindResult.getRanges(characters);
                        if (ranges != null && !ranges.isEmpty()) {
                            TextStyle foundPatternStyle = getFoundPattern(style);
                            for (Pair<Integer, Integer> range : ranges) {
                                CharBuffer foundPatternChars = characters.subBuffer(range);
                                drawCharacters(x + range.getFirst(), row, foundPatternStyle, foundPatternChars, gfx);
                            }
                        }
                    }

                    if (mySelection.get() != null) {
                        Pair<Integer, Integer> interval = mySelection.get().intersect(x, row + myClientScrollOrigin, characters.length());
                        if (interval != null) {
                            TextStyle selectionStyle = getSelectionStyle(style);
                            CharBuffer selectionChars = characters.subBuffer(interval.getFirst() - x, interval.getSecond());

                            drawCharacters(interval.getFirst(), row, selectionStyle, selectionChars, gfx);
                        }
                    }
                }

                @Override
                public void consumeNul(int x, int y, int nulIndex, @NotNull TextStyle style, @NotNull CharBuffer characters, int startRow) {
                    int row = y - startRow;
                    if (mySelection.get() != null) {
                        // compute intersection with all NUL areas, non-breaking
                        Pair<Integer, Integer> interval = mySelection.get().intersect(nulIndex, row + myClientScrollOrigin, columnCount - nulIndex);
                        if (interval != null) {
                            TextStyle selectionStyle = getSelectionStyle(style);
                            drawCharacters(x, row, selectionStyle, characters, gfx);
                            return;
                        }
                    }
                    drawCharacters(x, row, style, characters, gfx);
                }

                @Override
                public void consumeQueue(int x, int y, int nulIndex, int startRow) {
                    if (x < columnCount) {
                        consumeNul(x, y, nulIndex, TextStyle.EMPTY, new CharBuffer(CharUtils.EMPTY_CHAR, columnCount - x), startRow);
                    }
                }
            });

            int cursorY = myCursor.getCoordY();
            if (cursorY < getRowCount() && !hasUncommittedChars()) {
                int cursorX = myCursor.getCoordX();
                Pair<Character, TextStyle> sc = myTerminalTextBuffer.getStyledCharAt(cursorX, cursorY);
                String cursorChar = "" + sc.getFirst();
                if (Character.isHighSurrogate(sc.getFirst())) {
                    cursorChar += myTerminalTextBuffer.getStyledCharAt(cursorX + 1, cursorY).getFirst();
                }
                TextStyle normalStyle = sc.getSecond() != null ? sc.getSecond() : myStyleState.getCurrent();
                TextStyle cursorStyle;
                if (inSelection(cursorX, cursorY)) {
                    cursorStyle = getSelectionStyle(normalStyle);
                }
                else {
                    cursorStyle = normalStyle;
                }
                myCursor.drawCursor(cursorChar, gfx, cursorStyle);
            }
        } finally {
            myTerminalTextBuffer.unlock();
        }
        resetColorCache();
        drawInputMethodUncommitedChars(gfx);

        drawMargins(gfx, getTermWidth(), getTermHeight());
    }

    /**
     * 重置颜色缓存
     */
    private void resetColorCache() {
        // TODO: 修复超链接颜色不符合预期
        myCachedHyperlinkColor = null;
        myCachedSelectionColor = null;
        myCachedFoundPatternColor = null;
    }

    /**
     * 获取SelectionStyle
     *
     * @param style 参数
     * @return 获取到的SelectionStyle
     */
    @NotNull
    private TextStyle getSelectionStyle(@NotNull TextStyle style) {
        if (mySettingsProvider.useInverseSelectionColor()) {
            return getInversedStyle(style);
        }
        TextStyle.Builder builder = style.toBuilder();
        TextStyle selectionStyle = getSelectionColor();
        builder.setBackground(selectionStyle.getBackground());
        builder.setForeground(selectionStyle.getForeground());
        return builder.build();
    }

    /**
     * 获取Selection颜色
     *
     * @return 获取到的Selection颜色
     */
    private @NotNull TextStyle getSelectionColor() {
        TextStyle selectionColor = myCachedSelectionColor;
        if (selectionColor == null) {
            selectionColor = mySettingsProvider.getSelectionColor();
            myCachedSelectionColor = selectionColor;
        }
        return selectionColor;
    }

    /**
     * 获取Found模式颜色
     *
     * @return 获取到的Found模式颜色
     */
    private @NotNull TextStyle getFoundPatternColor() {
        TextStyle foundPatternColor = myCachedFoundPatternColor;
        if (foundPatternColor == null) {
            foundPatternColor = mySettingsProvider.getFoundPatternColor();
            myCachedFoundPatternColor = foundPatternColor;
        }
        return foundPatternColor;
    }

    // TODO: 修复超链接颜色不符合预期
    private @NotNull TextStyle getCurrentHyperlinkColor() {
        TextStyle hyperlinkColor = myCachedHyperlinkColor;
        if (hyperlinkColor == null) {
            hyperlinkColor = mySettingsProvider.getHyperlinkColor();
            myCachedHyperlinkColor = hyperlinkColor;
        }
        return hyperlinkColor;
    }

    /**
     * 获取Found模式
     *
     * @param style 参数
     * @return 获取到的Found模式
     */
    @NotNull
    private TextStyle getFoundPattern(@NotNull TextStyle style) {
        TextStyle.Builder builder = style.toBuilder();
        TextStyle foundPattern = getFoundPatternColor();
        builder.setBackground(foundPattern.getBackground());
        builder.setForeground(foundPattern.getForeground());
        return builder.build();
    }

    /**
     * 执行draw输入方法UncommitedChars处理
     *
     * @param gfx 参数
     */
    private void drawInputMethodUncommitedChars(GraphicsContext gfx) {
        if (hasUncommittedChars()) {
            double xCoord = (myCursor.getCoordX() + 1) * myCharSize.getWidth() + getInsetX();

            double y = myCursor.getCoordY() + 1;

            double yCoord = y * myCharSize.getHeight() - 3;

            double len = (myInputMethodUncommittedChars.length()) * myCharSize.getWidth();

            gfx.setFill(getFXBackground());
            gfx.fillRect(xCoord, (y - 1) * myCharSize.getHeight() - 3, len, myCharSize.getHeight());

            gfx.setFill(getFXForeground());
            gfx.setFont(myNormalFont);

            gfx.fillText(myInputMethodUncommittedChars, xCoord, yCoord);
            gfx.save();
            gfx.setLineWidth(1);
            gfx.setLineCap(StrokeLineCap.ROUND);
            gfx.setLineJoin(StrokeLineJoin.ROUND);
            gfx.setMiterLimit(0);
            gfx.setLineDashes(0, 2, 0, 2);
            gfx.setLineDashOffset(0);

            gfx.strokeLine(xCoord, yCoord, xCoord + len, yCoord);
            gfx.restore();
        }
    }

    /**
     * 判断是否包含UncommittedChars
     *
     * @return 是否满足条件
     */
    private boolean hasUncommittedChars() {
        return myInputMethodUncommittedChars != null && !myInputMethodUncommittedChars.isEmpty();
    }

    /**
     * 判断是否inSelection
     *
     * @param x 参数
     * @param y 参数
     * @return 是否满足条件
     */
    private boolean inSelection(int x, int y) {
        return mySelection.get() != null && mySelection.get().contains(new com.jediterm.core.compatibility.Point(x, y));
    }

    // also called from com.intellij.terminal.JBTerminalPanel
    public void handleKeyEvent(@NotNull KeyEvent e) {
        if (e.getEventType() == KeyEvent.KEY_PRESSED) {
            for (TtyKeyListener keyListener : myCustomKeyListeners) {
                keyListener.keyPressed(e);
            }
        } else if (e.getEventType() == KeyEvent.KEY_TYPED) {
            for (TtyKeyListener keyListener : myCustomKeyListeners) {
                keyListener.keyTyped(e);
            }
        }
    }

    /**
     * 更新SelectionEnd
     *
     * @param selectionEnd selectionEnd
     */
    private void updateSelectionEnd(com.jediterm.core.compatibility.Point selectionEnd) {
        mySelection.get().updateEnd(selectionEnd);
        updateSelection(mySelection.get());
    }

    /**
     * 更新Selection
     *
     * @param selection 参数
     * @param updateSelectedText 更新Selected文本
     */
    private void updateSelection(@Nullable TerminalSelection selection, boolean updateSelectedText) {
        try {
            this.mySelection.set(selection);
            for (TerminalSelectionChangesListener selectionListener : selectionChangesListeners) {
                selectionListener.selectionChanged(selection);
            }
            this.updateSelectedText = updateSelectedText;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取Pixel宽度
     *
     * @return 获取到的Pixel宽度
     */
    public double getPixelWidth() {
        return myCharSize.getWidth() * myTermSize.getColumns() + getInsetX();
    }

    /**
     * 获取Pixel高度
     *
     * @return 获取到的Pixel高度
     */
    public double getPixelHeight() {
        return myCharSize.getHeight() * myTermSize.getRows();
    }

    /**
     * 获取列数量
     *
     * @return 获取到的列数量
     */
    private int getColumnCount() {
        return myTermSize.getColumns();
    }

    /**
     * 获取行数量
     *
     * @return 获取到的行数量
     */
    private int getRowCount() {
        return myTermSize.getRows();
    }

    /**
     * 获取窗口Title
     *
     * @return 获取到的窗口Title
     */
    public String getWindowTitle() {
        return myWindowTitle;
    }

    @Override
    public @NotNull com.jediterm.core.Color getWindowForeground() {
        return toForeground(mySettingsProvider.getDefaultForeground());
    }

    @Override
    public @NotNull com.jediterm.core.Color getWindowBackground() {
        return toBackground(mySettingsProvider.getDefaultBackground());
    }

    /**
     * 获取EffectiveForeground
     *
     * @param style 参数
     * @return 获取到的EffectiveForeground
     */
    private @NotNull javafx.scene.paint.Color getEffectiveForeground(@NotNull TextStyle style) {
        return style.hasOption(TextStyle.Option.INVERSE) ? getBackground(style) : getForeground(style);
    }

    /**
     * 获取EffectiveBackground
     *
     * @param style 参数
     * @return 获取到的EffectiveBackground
     */
    private @NotNull javafx.scene.paint.Color getEffectiveBackground(@NotNull TextStyle style) {
        return style.hasOption(TextStyle.Option.INVERSE) ? getForeground(style) : getBackground(style);
    }

    /**
     * 获取Foreground
     *
     * @param style 参数
     * @return 获取到的Foreground
     */
    private @NotNull Color getForeground(@NotNull TextStyle style) {
        TerminalColor foreground;
        if (style instanceof HyperlinkStyle) {
            // TODO: 修复超链接颜色不符合预期
            foreground = getCurrentHyperlinkColor().getForeground();
        } else {
            foreground = style.getForeground();
        }
        com.jediterm.core.Color color = foreground != null ? toForeground(foreground) : getWindowForeground();
        return FXTransformers.toFxColor(color);
    }

    /**
     * 转换为Foreground
     *
     * @param terminalColor 终端颜色
     * @return 处理结果
     */
    private @NotNull com.jediterm.core.Color toForeground(@NotNull TerminalColor terminalColor) {
        if (terminalColor.isIndexed()) {
            return getPalette().getForeground(terminalColor);
        }
        return terminalColor.toColor();
    }

    /**
     * 获取Background
     *
     * @param style 参数
     * @return 获取到的Background
     */
    private @NotNull Color getBackground(@NotNull TextStyle style) {
        TerminalColor background;
        if (style instanceof HyperlinkStyle) {
            // TODO: 修复超链接颜色不符合预期
            background = getCurrentHyperlinkColor().getBackground();
        } else {
            background = style.getBackground();
        }
        com.jediterm.core.Color color = background != null ? toBackground(background) : getWindowBackground();
        return FXTransformers.toFxColor(color);
    }

    /**
     * 转换为Background
     *
     * @param terminalColor 终端颜色
     * @return 处理结果
     */
    private @NotNull com.jediterm.core.Color toBackground(@NotNull TerminalColor terminalColor) {
        if (terminalColor.isIndexed()) {
            return getPalette().getBackground(terminalColor);
        }
        return terminalColor.toColor();
    }

    /**
     * 获取InsetX
     *
     * @return 获取到的InsetX
     */
    protected int getInsetX() {
        return TtyTerminalUtil.getTerminalContentInsetX();
    }

    /**
     * 添加终端鼠标监听器
     *
     * @param listener 监听器
     */
    public void addTerminalMouseListener(final TerminalMouseListener listener) {
        this.canvas.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            com.jediterm.core.compatibility.Point p = panelToCharCoords(createPoint(e));
            listener.onMouseEvent(p.x, p.y, new FXMouseEvent(e), createMouseEventProcessingSettings(e));

        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            com.jediterm.core.compatibility.Point p = panelToCharCoords(createPoint(e));
            listener.onMouseEvent(p.x, p.y, new FXMouseEvent(e), createMouseEventProcessingSettings(e));
        });

        this.canvas.addEventFilter(ScrollEvent.SCROLL, e -> {
            com.jediterm.core.compatibility.Point p = panelToCharCoords(createPoint(e));
            if(listener.onMouseEvent(p.x, p.y, new FXMouseWheelEvent(e), createMouseEventProcessingSettings(null))) e.consume();
            if (mySettingsProvider.enableMouseReporting() && isRemoteMouseAction(e)) updateSelection(null);
        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_MOVED, e -> {
            com.jediterm.core.compatibility.Point p = panelToCharCoords(createPoint(e));
            listener.onMouseEvent(p.x, p.y, new FXMouseEvent(e), createMouseEventProcessingSettings(e));
        });

        this.canvas.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            com.jediterm.core.compatibility.Point p = panelToCharCoords(createPoint(e));
            listener.onMouseEvent(p.x, p.y, new FXMouseEvent(e), createMouseEventProcessingSettings(e));
        });
    }
    /**
     * 创建鼠标事件ProcessingSettings
     *
     * @param e 参数
     * @return 结果集合
     */
    private MouseEventProcessingSettings createMouseEventProcessingSettings(MouseEvent e) {
        return new MouseEventProcessingSettings(
                mySettingsProvider.enableMouseReporting(),
                myTerminalTextBuffer.isUsingAlternateBuffer(),
                mySettingsProvider.simulateMouseScrollWithArrowKeysInAlternativeScreen()
        );
    }

    /**
     * 获取终端键监听器
     *
     * @return 获取到的终端键监听器
     */
    @NotNull
    TerminalKeyHandler getTerminalKeyListener() {
        return myTerminalKeyHandler;
    }

    private enum TerminalCursorState {
        SHOWING, HIDDEN, NO_FOCUS;
    }

    private class TerminalCursor {

        // cursor state
        private boolean myCursorIsShown; // blinking state
        private final Point myCursorCoordinates = new Point();
        private @NotNull CursorShape myDefaultCursorShape = CursorShape.BLINK_BLOCK;
        private @Nullable CursorShape myShape;

        // terminal modes
        private boolean myShouldDrawCursor = true;

        private long myLastCursorChange;
        private boolean myCursorHasChanged;

        /**
         * 设置X
         *
         * @param x 参数
         */
        public void setX(int x) {
            myCursorCoordinates.x = x;
            cursorChanged();
        }

        /**
         * 设置Y
         *
         * @param y 参数
         */
        public void setY(int y) {
            myCursorCoordinates.y = y;
            cursorChanged();
        }

        /**
         * 获取CoordX
         *
         * @return 获取到的CoordX
         */
        public int getCoordX() {
            if (myTypeAheadManager != null) {
                return myTypeAheadManager.getCursorX() - 1;
            }
            return myCursorCoordinates.x;
        }

        /**
         * 获取CoordY
         *
         * @return 获取到的CoordY
         */
        public int getCoordY() {
            return myCursorCoordinates.y - 1 - myClientScrollOrigin;
        }

        /**
         * 设置ShouldDrawCursor
         *
         * @param shouldDrawCursor shouldDrawCursor
         */
        public void setShouldDrawCursor(boolean shouldDrawCursor) {
            myShouldDrawCursor = shouldDrawCursor;
        }

        /**
         * 判断是否为Blinking
         *
         * @return 是否满足条件
         */
        public boolean isBlinking() {
            return getEffectiveShape().isBlinking() && (getBlinkingPeriod() > 0);
        }

        /**
         * 执行cursorChanged处理
         */
        public void cursorChanged() {
            myCursorHasChanged = true;
            myLastCursorChange = System.currentTimeMillis();
            repaint();
        }

        /**
         * 判断是否cursorShouldChangeBlink状态
         *
         * @param currentTime 当前时间
         * @return 是否满足条件
         */
        private boolean cursorShouldChangeBlinkState(long currentTime) {
            return currentTime - myLastCursorChange > getBlinkingPeriod();
        }

        /**
         * 执行change状态IfNeeded处理
         */
        public void changeStateIfNeeded() {
            if (!canvas.isFocused()) {
                return;
            }
            long currentTime = System.currentTimeMillis();
            if (cursorShouldChangeBlinkState(currentTime)) {
                myCursorIsShown = !myCursorIsShown;
                myLastCursorChange = currentTime;
                myCursorHasChanged = false;
                repaint();
            }
        }

        /**
         * 计算Blinking状态
         *
         * @return 处理结果
         */
        private TerminalCursorState computeBlinkingState() {
            if (!isBlinking() || myCursorHasChanged || myCursorIsShown) {
                return TerminalCursorState.SHOWING;
            }
            return TerminalCursorState.HIDDEN;
        }

        /**
         * 计算Cursor状态
         *
         * @return 处理结果
         */
        private TerminalCursorState computeCursorState() {
            if (!myShouldDrawCursor) {
                return TerminalCursorState.HIDDEN;
            }
            if (!canvas.isFocused()) {
                return TerminalCursorState.NO_FOCUS;
            }
            return computeBlinkingState();
        }

        /**
         * 执行drawCursor处理
         *
         * @param c 参数
         * @param gfx 参数
         * @param style 参数
         */
        void drawCursor(String c, GraphicsContext gfx, TextStyle style) {
            TerminalCursorState state = computeCursorState();

            // hidden: do nothing
            if (state == TerminalCursorState.HIDDEN) {
                return;
            }

            final int x = getCoordX();
            final int y = getCoordY();
            // Outside bounds of window: do nothing
            if (y < 0 || y >= myTermSize.getRows()) {
                return;
            }

            CharBuffer buf = new CharBuffer(c);
            double xCoord = x * myCharSize.getWidth() + getInsetX();
            double yCoord = y * myCharSize.getHeight();
            double textLength = CharUtils.getTextLengthDoubleWidthAware(buf.getBuf(), buf.getStart(), buf.length(), mySettingsProvider.ambiguousCharsAreDoubleWidth());
            double height = Math.min(myCharSize.getHeight(), getTermHeight() - yCoord);
            double width = Math.min(textLength * FXTerminalPanel.this.myCharSize.getWidth(), FXTerminalPanel.this.getTermWidth() - xCoord);
            int lineStrokeSize = 2;

            javafx.scene.paint.Color fgColor = getEffectiveForeground(style);
            TextStyle inversedStyle = getInversedStyle(style);
            javafx.scene.paint.Color inverseBg = getEffectiveBackground(inversedStyle);

            switch (getEffectiveShape()) {
                case BLINK_BLOCK:
                case STEADY_BLOCK:
                    if (state == TerminalCursorState.SHOWING) {
                        gfx.setFill(inverseBg);
                        gfx.fillRect(xCoord, yCoord, width, height);
                        drawCharacters(x, y, inversedStyle, buf, gfx);
                    } else {
                        gfx.setFill(fgColor);
                        gfx.setLineWidth(1.0);
                        gfx.strokeRect(xCoord, yCoord, width, height);
                    }
                    break;

                case BLINK_UNDERLINE:
                case STEADY_UNDERLINE:
                    gfx.setFill(fgColor);
                    gfx.fillRect(xCoord, yCoord + height, width, lineStrokeSize);
                    break;

                case BLINK_VERTICAL_BAR:
                case STEADY_VERTICAL_BAR:
                    gfx.setFill(fgColor);
                    gfx.fillRect(xCoord, yCoord, lineStrokeSize, height);
                    break;
            }
        }

        /**
         * 设置Shape
         *
         * @param shape 参数
         */
        void setShape(@Nullable CursorShape shape) {
            myShape = shape;
        }

        /**
         * 获取EffectiveShape
         *
         * @return 获取到的EffectiveShape
         */
        @NotNull CursorShape getEffectiveShape() {
            return Objects.requireNonNullElse(myShape, myDefaultCursorShape);
        }

        /**
         * 设置默认值Shape
         *
         * @param defaultShape 默认值Shape
         */
        private void setDefaultShape(@NotNull CursorShape defaultShape) {
            myDefaultCursorShape = defaultShape;
        }
    }

    /**
     * 获取BlinkingPeriod
     *
     * @return 获取到的BlinkingPeriod
     */
    private int getBlinkingPeriod() {
        if (myBlinkingPeriod != mySettingsProvider.caretBlinkingMs()) {
            setBlinkingPeriod(mySettingsProvider.caretBlinkingMs());
        }
        return myBlinkingPeriod;
    }

    /**
     * 获取InversedStyle
     *
     * @param style 参数
     * @return 获取到的InversedStyle
     */
    @NotNull
    private TextStyle getInversedStyle(@NotNull TextStyle style) {
        TextStyle.Builder builder = new TextStyle.Builder(style);
        builder.setOption(TextStyle.Option.INVERSE, !style.hasOption(TextStyle.Option.INVERSE));
        if (style.getForeground() == null) {
            builder.setForeground(myStyleState.getDefaultForeground());
        }
        if (style.getBackground() == null) {
            builder.setBackground(myStyleState.getDefaultBackground());
        }
        return builder.build();
    }

    /**
     * 执行drawCharacters处理
     *
     * @param x 参数
     * @param y 参数
     * @param style 参数
     * @param buf 参数
     * @param gfx 参数
     */
    private void drawCharacters(int x, int y, TextStyle style, CharBuffer buf, GraphicsContext gfx) {
        drawCharacters(x, y, style, buf, gfx, true);
    }

    /**
     * 执行drawCharacters处理
     *
     * @param x 参数
     * @param y 参数
     * @param style 参数
     * @param buf 参数
     * @param gfx 参数
     * @param includeSpaceBetweenLines includeSpaceBetweenLines
     */
    private void drawCharacters(int x, int y, TextStyle style, CharBuffer buf, GraphicsContext gfx,
                                boolean includeSpaceBetweenLines) {
        if (myTextBlinkingTracker.shouldBlinkNow(style)) {
            style = getInversedStyle(style);
        }

        double xCoord = x * myCharSize.getWidth() + getInsetX();
        double yCoord = y * myCharSize.getHeight() + (includeSpaceBetweenLines ? 0 : mySpaceBetweenLines / 2.0);

        if (xCoord < 0 || xCoord > getTermWidth() || yCoord < 0 || yCoord > getTermHeight()) {
            return;
        }

        int textLength = CharUtils.getTextLengthDoubleWidthAware(buf.getBuf(), buf.getStart(), buf.length(), mySettingsProvider.ambiguousCharsAreDoubleWidth());
        double height = Math.min(myCharSize.getHeight() - (includeSpaceBetweenLines ? 0 : mySpaceBetweenLines), getTermHeight() - yCoord);
        double width = Math.min(textLength * this.myCharSize.getWidth(), FXTerminalPanel.this.getTermWidth() - xCoord);

        // 默认背景跟随窗口背景透出，ANSI/选中背景保持不透明，避免 TUI 界面失去色块
        javafx.scene.paint.Color backgroundColor = getEffectiveBackground(style);
        if (this.isDefaultBackgroundStyle(style)) {
            backgroundColor = this.applyBackgroundOpacity(backgroundColor);
        }
        gfx.setFill(backgroundColor);
        gfx.fillRect(xCoord, yCoord, width, height);

        if (buf.isNul()) {
            return; // nothing more to do
        }
        // TODO: 修复超链接下划线颜色不符合预期
        javafx.scene.paint.Color foregroundColor = getStyleForeground(style);
        gfx.setFill(foregroundColor);

        drawChars(x, y, buf, style, gfx);

        if (hasUnderline(style)) {
            double baseLine = (y + 1) * myCharSize.getHeight() - mySpaceBetweenLines / 2.0 - myDescent;
            double lineY = baseLine + 3;
            gfx.setLineWidth(1.0);
            // TODO: 修复超链接下划线颜色不符合预期
            gfx.setStroke(foregroundColor);
            gfx.strokeLine(xCoord, lineY, (x + textLength) * myCharSize.getWidth() + getInsetX(), lineY);
        }
    }

    /**
     * 判断是否包含Underline
     *
     * @param style 参数
     * @return 是否满足条件
     */
    private boolean hasUnderline(@NotNull TextStyle style) {
        if (style.hasOption(TextStyle.Option.UNDERLINED)) {
            return true;
        }
        if (style instanceof HyperlinkStyle) {
            HyperlinkStyle hyperlinkStyle = (HyperlinkStyle) style;
            HyperlinkStyle.HighlightMode highlightMode = hyperlinkStyle.getHighlightMode();
            return highlightMode == HyperlinkStyle.HighlightMode.ALWAYS ||
                    (highlightMode == HyperlinkStyle.HighlightMode.HOVER && isHoveredHyperlink(hyperlinkStyle));
        }
        return false;
    }

    /**
     * 判断是否为HoveredHyperlink
     *
     * @param link 参数
     * @return 是否满足条件
     */
    private boolean isHoveredHyperlink(@NotNull HyperlinkStyle link) {
        return myHoveredHyperlink == link.getLinkInfo();
    }

    /**
     * Draw every char in separate terminal cell to guaranty equal width for different lines.
     * Nevertheless, to improve kerning we draw word characters as one block for monospaced fonts.
     *
     * @param x 参数
     * @param y 参数
     * @param buf 参数
     * @param style 参数
     * @param gfx 参数
     */
    private void drawChars(int x, int y, @NotNull CharBuffer buf, @NotNull TextStyle style, @NotNull GraphicsContext gfx) {
        // workaround to fix Swing bad rendering of bold special chars on Linux
        // TODO required for italic?
        CharBuffer renderingBuffer;
        if (mySettingsProvider.DECCompatibilityMode() && style.hasOption(TextStyle.Option.BOLD)) {
            renderingBuffer = CharUtils.heavyDecCompatibleBuffer(buf);
        } else {
            renderingBuffer = buf;
        }

        BreakIterator iterator = BreakIterator.getCharacterInstance();
        char[] text = renderingBuffer.clone().getBuf();
        iterator.setText(new String(text));
        int endOffset;
        int startOffset = 0;
        double charWidth = myCharSize.getWidth();
        //double yCoord = y * myCharSize.getHeight() + mySpaceBetweenLines / 2.0;
        //double yCoord1 = Math.round(yCoord);
        while ((endOffset = iterator.next()) != BreakIterator.DONE) {
            endOffset = extendEndOffset(text, iterator, startOffset, endOffset);
            int effectiveEndOffset = shiftDwcToEnd(text, startOffset, endOffset);
            if (effectiveEndOffset == startOffset) {
                startOffset = endOffset;
                continue; // nothing to draw
            }
            Font font = getFontToDisplay(text, startOffset, effectiveEndOffset, style);
            gfx.setFont(font);
            com.sun.javafx.tk.FontMetrics fm = getFontMetrics(font);
            double descent = fm.getDescent();
            double baseLine = (y + 1) * myCharSize.getHeight() - mySpaceBetweenLines / 2.0 - descent;
            double baseLine1 = Math.round(baseLine);
            double xCoord = (x + startOffset) * charWidth + getInsetX();
            gfx.save();
            gfx.beginPath();
            //gfx.rect(Math.round(xCoord), yCoord1, Math.round(this.getTermWidth() - xCoord), Math.round(this.getTermHeight() - yCoord));
            // TODO: 解决中文被裁剪的问题
            // Clip the left edge only: a glyph must not bleed into the cell on its left.
            // The top edge must NOT be the cell top: glyphs rendered through font fallback (CJK, emoji)
            // have ink that rises above the line box of the primary font (measured ~0.5-0.9px on Windows
            // with Consolas + the Chinese fallback), and clipping at the cell top cuts their top strokes off.
            gfx.rect(Math.round(xCoord), 0, Math.round(this.getTermWidth() - xCoord), Math.round(this.getTermHeight()));
            gfx.closePath();
            gfx.clip();

            int emptyCells = endOffset - startOffset;
            if (emptyCells >= 2) {
                String str = new String(text, startOffset, effectiveEndOffset - startOffset);
                //double drawnWidth = str.isEmpty() ? myCharSize.getWidth() : fm.getWidth();
                // TODO: 解决中文被裁剪的问题
                // Measure the characters actually drawn. Using the font's "W" advance here (upstream used
                // the real chars width) makes a double-width glyph look much narrower than its cells, so
                // the centering below would push it ~half a cell to the right, overflowing its own cell.
                double drawnWidth = str.isEmpty() ? myCharSize.getWidth() : getStringWidth(font, str);
                double emptySpace = Math.max(0, emptyCells * charWidth - drawnWidth);
                // paint a Unicode symbol closer to the center
                xCoord += emptySpace / 2;
            }
            xCoord = Math.round(xCoord);
            // JulLog.debug("Drawing {} at {}:{}", str, xCoord, baseLine);
            String str = new String(text, startOffset, effectiveEndOffset - startOffset);
            gfx.fillText(str, xCoord, baseLine1);
            gfx.restore();

            startOffset = endOffset;
        }
    }

    /**
     * 将shiftDwc转换为End
     *
     * @param text 文本
     * @param startOffset start偏移量
     * @param endOffset end偏移量
     * @return 处理结果
     */
    private static int shiftDwcToEnd(char[] text, int startOffset, int endOffset) {
        int ind = startOffset;
        for (int i = startOffset; i < endOffset; i++) {
            if (text[i] != CharUtils.DWC) {
                text[ind++] = text[i];
            }
        }
        Arrays.fill(text, ind, endOffset, CharUtils.DWC);
        return ind;
    }

    /**
     * 获取extendEnd偏移量
     *
     * @param text 文本
     * @param iterator 参数
     * @param startOffset start偏移量
     * @param endOffset end偏移量
     * @return 处理结果
     */
    private static int extendEndOffset(char[] text, @NotNull BreakIterator iterator, int startOffset, int endOffset) {
        while (shouldExtend(text, startOffset, endOffset)) {
            int newEndOffset = iterator.next();
            if (newEndOffset == BreakIterator.DONE) {
                break;
            }
            if (newEndOffset - endOffset == 1 && !isUnicodePart(text, endOffset)) {
                iterator.previous(); // do not eat a plain char following Unicode symbol
                break;
            }
            startOffset = endOffset;
            endOffset = newEndOffset;
        }
        return endOffset;
    }

    /**
     * 判断是否应当Extend
     *
     * @param text 文本
     * @param startOffset start偏移量
     * @param endOffset end偏移量
     * @return 是否满足条件
     */
    private static boolean shouldExtend(char[] text, int startOffset, int endOffset) {
        if (endOffset - startOffset > 1) {
            return true;
        }
        if (isFormatChar(text, startOffset, endOffset)) {
            return true;
        }
        return endOffset < text.length && text[endOffset] == CharUtils.DWC;
    }

    /**
     * 判断是否为UnicodePart
     *
     * @param text 文本
     * @param ind 参数
     * @return 是否满足条件
     */
    private static boolean isUnicodePart(char[] text, int ind) {
        if (isFormatChar(text, ind, ind + 1)) {
            return true;
        }
        if (text[ind] == CharUtils.DWC) {
            return true;
        }
        return Character.UnicodeBlock.of(text[ind]) == Character.UnicodeBlock.MISCELLANEOUS_SYMBOLS_AND_ARROWS;
    }

    /**
     * 判断是否为格式字符
     *
     * @param text 文本
     * @param start 参数
     * @param end 参数
     * @return 是否满足条件
     */
    private static boolean isFormatChar(char[] text, int start, int end) {
        if (end - start == 1) {
            int charCode = text[start];
            // From CMap#getFormatCharGlyph
            if (charCode >= 0x200c) {
                // noinspection RedundantIfStatement
                if ((charCode <= 0x200f) ||
                        (charCode >= 0x2028 && charCode <= 0x202e) ||
                        (charCode >= 0x206a && charCode <= 0x206f)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 获取StyleForeground
     *
     * @param style 参数
     * @return 获取到的StyleForeground
     */
    private @NotNull Color getStyleForeground(@NotNull TextStyle style) {
        javafx.scene.paint.Color foreground = getEffectiveForeground(style);
        if (style.hasOption(TextStyle.Option.DIM)) {
            javafx.scene.paint.Color background = getEffectiveBackground(style);
            foreground = new Color((foreground.getRed() + background.getRed()) / 2,
                    (foreground.getGreen() + background.getGreen()) / 2,
                    (foreground.getBlue() + background.getBlue()) / 2,
                    foreground.getOpacity());
        }
        return foreground;
    }

    /**
     * 获取字体ToDisplay
     *
     * @param text 文本
     * @param start 参数
     * @param end 参数
     * @param style 参数
     * @return 获取到的字体ToDisplay
     */
    protected @NotNull Font getFontToDisplay(char[] text, int start, int end, @NotNull TextStyle style) {
        boolean bold = style.hasOption(TextStyle.Option.BOLD);
        boolean italic = style.hasOption(TextStyle.Option.ITALIC);
        // workaround to fix Swing bad rendering of bold special chars on Linux
        if (bold && mySettingsProvider.DECCompatibilityMode() && CharacterSets.isDecBoxChar(text[start])) {
            return myNormalFont;
        }
        return bold ? (italic ? myBoldItalicFont : myBoldFont)
                : (italic ? myItalicFont : myNormalFont);
    }

    /**
     * 获取Palette
     *
     * @return 获取到的Palette
     */
    private ColorPalette getPalette() {
        return mySettingsProvider.getTerminalColorPalette();
    }

    /**
     * 执行drawMargins处理
     *
     * @param gfx 参数
     * @param width 宽度
     * @param height 高度
     */
    private void drawMargins(GraphicsContext gfx, double width, double height) {
        gfx.setFill(getFXBackground());
        gfx.fillRect(0, height, getTermWidth(), getTermHeight() - height);
        gfx.fillRect(width, 0, getTermWidth() - width, getTermHeight());
    }

    @Override
    public void scrollArea(final int scrollRegionTop, final int scrollRegionSize, int dy) {
        scrollDy.addAndGet(dy);
        updateSelection(null);
    }

    // should be called on EDT
    public void scrollToShowAllOutput() {
        myTerminalTextBuffer.lock();
        try {
            int historyLines = myTerminalTextBuffer.getHistoryLinesCount();
            if (historyLines > 0) {
                int termHeight = myTermSize.getRows();
                setScrollBarRangeProperties(-historyLines, historyLines + termHeight, -historyLines,
                        termHeight);
                TerminalModelListener modelListener = new TerminalModelListener() {
                    @Override
                    public void modelChanged() {
                        int zeroBasedCursorY = myCursor.myCursorCoordinates.y - 1;
                        if (zeroBasedCursorY + historyLines >= termHeight) {
                            myTerminalTextBuffer.removeModelListener(this);
                            Platform.runLater(() -> {
                                myTerminalTextBuffer.lock();
                                try {
                                    setScrollBarRangeProperties(0, myTermSize.getRows(),
                                            -myTerminalTextBuffer.getHistoryLinesCount(), myTermSize.getRows());
                                } finally {
                                    myTerminalTextBuffer.unlock();
                                }
                            });
                        }
                    }
                };
                myTerminalTextBuffer.addModelListener(modelListener);
                scrollBar.valueProperty().addListener(new InvalidationListener() {
                    @Override
                    public void invalidated(Observable observable) {
                        scrollBar.valueProperty().removeListener(this);
                        myTerminalTextBuffer.removeModelListener(modelListener);
                    }
                });
            }
        } finally {
            myTerminalTextBuffer.unlock();
        }
    }

    /**
     * 更新Scrolling
     *
     * @param forceUpdate force更新
     */
    private void updateScrolling(boolean forceUpdate) {
        int dy = scrollDy.getAndSet(0);
        boolean historyBufferLineCountChanged = myHistoryBufferLineCountChanged.getAndSet(false);
        if (dy == 0 && !forceUpdate && !historyBufferLineCountChanged) {
            return;
        }
        if (myScrollingEnabled) {
            int value = myClientScrollOrigin;
            int historyLineCount = myTerminalTextBuffer.getHistoryLinesCount();
            if (value == 0) {
                setScrollBarRangeProperties(myTermSize.getRows(), myTermSize.getRows(), -historyLineCount, myTermSize.getRows());
            } else {
                // if scrolled to a specific area, update scroll to keep showing this area
                setScrollBarRangeProperties(
                        Math.min(Math.max(value + dy, -historyLineCount), myTermSize.getRows()),
                        myTermSize.getRows(),
                        -historyLineCount,
                        myTermSize.getRows());
            }
        } else {
            setScrollBarRangeProperties(myTermSize.getRows(), myTermSize.getRows(), 0, myTermSize.getRows());
        }
    }

    /**
     * 设置Cursor
     *
     * @param x 参数
     * @param y 参数
     */
    public void setCursor(final int x, final int y) {
        myCursor.setX(x);
        myCursor.setY(y);
    }

    @Override
    public void setCursorShape(@Nullable CursorShape cursorShape) {
        myCursor.setShape(cursorShape);
    }

    /**
     * 设置默认值CursorShape
     *
     * @param defaultCursorShape 默认值CursorShape
     */
    public void setDefaultCursorShape(@NotNull CursorShape defaultCursorShape) {
        myCursor.setDefaultShape(defaultCursorShape);
    }

    /**
     * 执行beep处理
     */
    public void beep() {
        if (mySettingsProvider.audibleBell()) {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    /**
     * 获取Bounds
     *
     * @param highlighting 参数
     * @return 获取到的Bounds
     */
    public @Nullable Rectangle2D getBounds(@NotNull TerminalLineIntervalHighlighting highlighting) {
        TerminalLine line = highlighting.getLine();
        int index = myTerminalTextBuffer.findScreenLineIndex(line);
        if (index >= 0 && !highlighting.isDisposed()) {
            return getBounds(new LineCellInterval(index, highlighting.getStartOffset(), highlighting.getEndOffset() + 1));
        }
        return null;
    }

    /**
     * 获取Bounds
     *
     * @param cellInterval 单元格间隔
     * @return 获取到的Bounds
     */
    private @NotNull Rectangle2D getBounds(@NotNull LineCellInterval cellInterval) {
        double x = cellInterval.getStartColumn() * myCharSize.getWidth() + getInsetX();
        double y = cellInterval.getLine() * myCharSize.getHeight();
        return new Rectangle2D(x, y, myCharSize.getWidth() * cellInterval.getCellCount(), myCharSize.getHeight());
    }

    /// **
    // * @deprecated use {@link #getVerticalScrollModel()} instead
    // */
    //@Deprecated
    //public BoundedRangeModel getBoundedRangeModel() {
    //    return myBoundedRangeModel;
    //}
    //
    //public @NotNull BoundedRangeModel getVerticalScrollModel() {
    //    return myBoundedRangeModel;
    //}
    /**
     * 获取终端文本缓冲区
     *
     * @return 获取到的终端文本缓冲区
     */
    public TerminalTextBuffer getTerminalTextBuffer() {
        return myTerminalTextBuffer;
    }

    @Override
    public @Nullable TerminalSelection getSelection() {
        return mySelection.get();
    }

    @Override
    public boolean ambiguousCharsAreDoubleWidth() {
        return mySettingsProvider.ambiguousCharsAreDoubleWidth();
    }

    @Override
    public void setBracketedPasteMode(boolean bracketedPasteModeEnabled) {
        myBracketedPasteMode = bracketedPasteModeEnabled;
    }

    // Use getScrollLinesStorage instead
    @SuppressWarnings("removal")
    @Deprecated(forRemoval = true)
    public LinesBuffer getScrollBuffer() {
        return myTerminalTextBuffer.getHistoryBuffer();
    }

    /**
     * 获取ScrollLinesStorage
     *
     * @return 获取到的ScrollLinesStorage
     */
    public LinesStorage getScrollLinesStorage() {
        return myTerminalTextBuffer.getHistoryLinesStorage();
    }

    @Override
    public void setCursorVisible(boolean isCursorVisible) {
        myCursor.setShouldDrawCursor(isCursorVisible);
    }

    /**
     * 创建PopupMenu
     *
     * @param actionProvider actionProvider
     * @return 处理结果
     */
    protected @NotNull ContextMenu createPopupMenu(@NotNull TerminalActionProvider actionProvider) {
        ContextMenu menu = ContextMenuManager.createNewContextMenu(Collections.emptyList());
        FXTerminalAction.fillMenu(menu, actionProvider);
        return menu;
    }

    /**
     * 执行showPopupMenu处理
     *
     * @param actionProvider actionProvider
     * @param node 节点
     * @param event 事件
     */
    private void showPopupMenu(@NotNull TerminalActionProvider actionProvider, @NotNull Node node, @NotNull MouseEvent event) {
        this.disposePopupMenu();
        this.popup = this.createPopupMenu(actionProvider);
        ContextMenuManager.showContextMenu(this.popup, node, event);
    }

    /**
     * 执行showPopupMenu处理
     *
     * @param actionProvider actionProvider
     * @param node 节点
     * @param event 事件
     */
    private void showPopupMenu(@NotNull TerminalActionProvider actionProvider, @NotNull Node node, @NotNull ContextMenuEvent event) {
        this.disposePopupMenu();
        this.popup = this.createPopupMenu(actionProvider);
        ContextMenuManager.showContextMenu(this.popup, node, event);
    }

    /**
     * 执行disposePopupMenu处理
     */
    private void disposePopupMenu() {
        ContextMenu menu = this.popup;
        this.popup = null;
        if (menu != null) {
            menu.hide();
            ContextMenuManager.clearContextMenu(menu, false);
        }
    }

    /**
     * 获取终端ActionProvider
     *
     * @param linkInfo link信息
     * @param e 参数
     * @return 获取到的终端ActionProvider
     */
    private @NotNull TerminalActionProvider getTerminalActionProvider(@Nullable LinkInfo linkInfo, MouseEvent e) {
        FXLinkInfoEx.PopupMenuGroupProvider popupMenuGroupProvider = FXLinkInfoEx.getPopupMenuGroupProvider(linkInfo);
        if (popupMenuGroupProvider != null && e != null) {
            return new TerminalActionProvider() {
                @Override
                public List<TerminalAction> getActions() {
                    return popupMenuGroupProvider.getPopupMenuGroup(e);
                }

                @Override
                public TerminalActionProvider getNextProvider() {
                    return FXTerminalPanel.this;
                }

                @Override
                public void setNextProvider(TerminalActionProvider provider) {
                }
            };
        }
        return this;
    }

    @Override
    public void useAlternateScreenBuffer(boolean useAlternateScreenBuffer) {
        myScrollingEnabled = !useAlternateScreenBuffer;
        Platform.runLater(() -> {
            updateScrolling(true);
            if (myUsingAlternateBuffer != myTerminalTextBuffer.isUsingAlternateBuffer()) {
                myUsingAlternateBuffer = myTerminalTextBuffer.isUsingAlternateBuffer();
                if (mySettingsProvider.shouldDisableLineSpacingForAlternateScreenBuffer()) {
                    Timeline timeline = new Timeline(new KeyFrame(Duration.millis(10), e -> {
                        reinitFontAndResize();
                    }));
                    timeline.setCycleCount(1);
                    timeline.play();
                }
            }
        });
    }

    /**
     * 获取终端输出流
     *
     * @return 获取到的终端输出流
     */
    public TerminalOutputStream getTerminalOutputStream() {
        return myTerminalStarter;
    }

    @Override
    public void setWindowTitle(@NotNull String windowTitle) {
        myWindowTitle = windowTitle;
    }

    @Override
    public List<TerminalAction> getActions() {
        List<TerminalAction> list = new ArrayList<>();
        TerminalAction openUrlActionPresentation;
        if (this.mySettingsProvider.getOpenUrlActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            openUrlActionPresentation = new FXTerminalAction(presentation, input -> openSelectionAsURL());
            openUrlActionPresentation.withEnabledSupplier(this::selectionTextIsUrl);
        } else {
            openUrlActionPresentation = new TerminalAction(this.mySettingsProvider.getOpenUrlActionPresentation(), input -> openSelectionAsURL());
            openUrlActionPresentation.withEnabledSupplier(this::selectionTextIsUrl);
        }
        list.add(openUrlActionPresentation);

        TerminalAction copyActionPresentation;
        if (this.mySettingsProvider.getCopyActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            copyActionPresentation = new FXTerminalAction(presentation, this::handleCopy) {
                @Override
                public boolean isEnabled(@Nullable KeyEvent e) {
                    return e != null || mySelection.get() != null;
                }
            }.withMnemonicKey(KeyCode.C);
        } else {
            copyActionPresentation = new TerminalAction(this.mySettingsProvider.getCopyActionPresentation(), this::handleCopy) {
                @Override
                public boolean isEnabled(@Nullable java.awt.event.KeyEvent e) {
                    return e != null || mySelection.get() != null;
                }
            }.withMnemonicKey(KeyCode.C.getCode());
        }
        list.add(copyActionPresentation);

        TerminalAction pasteActionPresentation;
        if (this.mySettingsProvider.getPasteActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            pasteActionPresentation = new FXTerminalAction(presentation, input -> {
                handlePaste();
                return true;
            }).withMnemonicKey(KeyCode.P).withEnabledSupplier(() -> getClipboardString() != null);
        } else {
            pasteActionPresentation = new TerminalAction(mySettingsProvider.getPasteActionPresentation(), input -> {
                handlePaste();
                return true;
            }).withMnemonicKey(KeyCode.P.getCode()).withEnabledSupplier(() -> getClipboardString() != null);
        }
        list.add(pasteActionPresentation);

        TerminalAction selectAllActionPresentation;
        if (this.mySettingsProvider.getSelectAllActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            selectAllActionPresentation = new FXTerminalAction(presentation, input -> {
                selectAll();
                return true;
            });
        } else {
            selectAllActionPresentation = new TerminalAction(this.mySettingsProvider.getSelectAllActionPresentation(), input -> {
                selectAll();
                return true;
            });
        }
        list.add(selectAllActionPresentation);

        TerminalAction clearBufferActionPresentation;
        if (this.mySettingsProvider.getClearBufferActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            clearBufferActionPresentation = new FXTerminalAction(presentation, input -> {
                clearBuffer();
                return true;
            }).withMnemonicKey(KeyCode.K).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer()).separatorBefore(true);
        } else {
            clearBufferActionPresentation = new TerminalAction(this.mySettingsProvider.getClearBufferActionPresentation(), input -> {
                clearBuffer();
                return true;
            }).withMnemonicKey(KeyCode.K.getCode()).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer()).separatorBefore(true);
        }
        list.add(clearBufferActionPresentation);

        TerminalAction pageUpActionPresentation;
        if (this.mySettingsProvider.getPageUpActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            pageUpActionPresentation = new FXTerminalAction(presentation, input -> {
                pageUp();
                return true;
            }).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer()).separatorBefore(true);
        } else {
            pageUpActionPresentation = new TerminalAction(this.mySettingsProvider.getPageUpActionPresentation(), input -> {
                pageUp();
                return true;
            }).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer()).separatorBefore(true);
        }
        list.add(pageUpActionPresentation);

        TerminalAction pageDownActionPresentation;
        if (this.mySettingsProvider.getPageDownActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            pageDownActionPresentation = new FXTerminalAction(presentation, input -> {
                pageDown();
                return true;
            }).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer());
        } else {
            pageDownActionPresentation = new TerminalAction(this.mySettingsProvider.getPageDownActionPresentation(), input -> {
                pageDown();
                return true;
            }).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer());
        }
        list.add(pageDownActionPresentation);

        TerminalAction lineUpActionPresentation;
        if (this.mySettingsProvider.getLineUpActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            lineUpActionPresentation = new FXTerminalAction(presentation, input -> {
                scrollUp();
                return true;
            }).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer()).separatorBefore(true);
        } else {
            lineUpActionPresentation = new TerminalAction(this.mySettingsProvider.getLineUpActionPresentation(), input -> {
                scrollUp();
                return true;
            }).withEnabledSupplier(() -> !myTerminalTextBuffer.isUsingAlternateBuffer()).separatorBefore(true);
        }
        list.add(lineUpActionPresentation);

        TerminalAction lineDownActionPresentation;
        if (this.mySettingsProvider.getLineDownActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            lineDownActionPresentation = new FXTerminalAction(presentation, input -> {
                scrollDown();
                return true;
            });
        } else {
            lineDownActionPresentation = new TerminalAction(this.mySettingsProvider.getLineDownActionPresentation(), input -> {
                scrollDown();
                return true;
            });
        }
        list.add(lineDownActionPresentation);

        // 扩展功能
        if (mySettingsProvider instanceof TtyTermSettingsProvider provider) {
            list = new ArrayList<>(list);
            list.add(new FXTerminalAction((FXTerminalActionPresentation) provider.getIncrTermSizePresentation(), input -> {
                this.incrTermSize();
                return true;
            }));
            list.add(new FXTerminalAction((FXTerminalActionPresentation) provider.getDecrTermSizePresentation(), input -> {
                this.decrTermSize();
                return true;
            }));
            list.add(new FXTerminalAction((FXTerminalActionPresentation) provider.getResetTermSizePresentation(), input -> {
                this.resetTermSize();
                return true;
            }));
        }
        return list;
    }

    /**
     * 查询All
     */
    public void selectAll() {
        updateSelection(new TerminalSelection(new com.jediterm.core.compatibility.Point(0, -myTerminalTextBuffer.getHistoryLinesCount()),
                new com.jediterm.core.compatibility.Point(myTermSize.getColumns(), myTerminalTextBuffer.getScreenLinesCount())));
    }

    /**
     * 判断是否selection文本IsURL
     *
     * @return 是否满足条件
     */
    @NotNull
    private Boolean selectionTextIsUrl() {
        String selectionText = getSelectionText();
        if (selectionText != null) {
            try {
                URI uri = new URI(selectionText);
                // noinspection ResultOfMethodCallIgnored
                uri.toURL();
                return true;
            } catch (Exception e) {
                // pass
            }
        }
        return false;
    }

    /**
     * 获取Selection文本
     *
     * @return 获取到的Selection文本
     */
    @Nullable
    private String getSelectionText() {
        TerminalSelection selection = this.mySelection.get();
        if (selection != null && selection.getStart() != null && selection.getEnd() != null) {
            try {
                Pair<com.jediterm.core.compatibility.Point, com.jediterm.core.compatibility.Point> points = mySelection.get().pointsForRun(myTermSize.getColumns());
                if (points.getFirst() != null || points.getSecond() != null) {
                    return SelectionUtil
                            .getSelectionText(points.getFirst(), points.getSecond(), myTerminalTextBuffer);

                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 打开SelectionAsURL
     *
     * @return 是否满足条件
     */
    protected boolean openSelectionAsURL() {
        if (FXConst.getHostServices() != null) {
            try {
                String selectionText = getSelectionText();

                if (selectionText != null) {
                    FXConst.getHostServices().showDocument(selectionText);
                }
            } catch (Exception e) {
                // ok then
            }
        }
        return false;
    }

    /**
     * 清空缓冲区
     */
    public void clearBuffer() {
        // TODO: 解决提示符后面有内容，清屏无法输入的问题
        // 将清屏委托给 shell 处理（发送 ^L），而非本地清屏。
        // clearBuffer 是 UI 触发的本地操作，本地清屏会导致终端与 shell 光标状态不一致，
        // 特别是当提示符后有用户输入时，会造成无法正常输入。
        // shell 收到 ^L 后会清屏并重绘提示符+用户输入，终端自动同步。
        if (!myTerminalTextBuffer.isUsingAlternateBuffer()) {
            myTerminalTextBuffer.clearHistory();
            if (myTerminalStarter != null) {
                try {
                    myTerminalStarter.sendBytes(new byte[]{0x0C}, true);
                } catch (Exception ignored) {
                }
            }
        }
        //        clearBuffer(true);
    }

    /**
     *
     * @param keepLastLine true to keep last line (e.g. to keep terminal prompt)
     *                     false to clear entire terminal panel (relevant for terminal console)
     */
    protected void clearBuffer(boolean keepLastLine) {
        if (!myTerminalTextBuffer.isUsingAlternateBuffer()) {
            myTerminalTextBuffer.clearHistory();

            if (myCoordsAccessor != null) {
                if (keepLastLine) {
                    if (myCoordsAccessor.getY() > 0) {
                        TerminalLine lastLine = myTerminalTextBuffer.getLine(myCoordsAccessor.getY() - 1);
                        myTerminalTextBuffer.clearScreenBuffer();
                        myCoordsAccessor.setY(0);
                        myCursor.setY(1);
                        myTerminalTextBuffer.addLine(lastLine);
                    }
                }
                else {
                    myTerminalTextBuffer.clearScreenBuffer();
                    myCoordsAccessor.setX(0);
                    myCoordsAccessor.setY(1);
                    myCursor.setX(0);
                    myCursor.setY(1);
                }
            }

            scrollBar.setValue(scrollBar.getMin());
            updateScrolling(true);

            myClientScrollOrigin = resolveSwingScrollBarValue();
        }
    }

    @Override
    public TerminalActionProvider getNextProvider() {
        return myNextActionProvider;
    }

    @Override
    public void setNextProvider(TerminalActionProvider provider) {
        myNextActionProvider = provider;
    }

    private class TerminalKeyHandler implements TtyKeyListener {

        private boolean myIgnoreNextKeyTypedEvent;

        /**
         * 构造TerminalKeyHandler实例
         */
        public TerminalKeyHandler() {
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.isConsumed()) {
                return;
            }
            myIgnoreNextKeyTypedEvent = false;
            if (FXTerminalAction.processEvent(FXTerminalPanel.this, e) || processTerminalKeyEvent(e)) {
                myIgnoreNextKeyTypedEvent = true;
                e.consume();
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {

        }

        @Override
        public void keyTyped(KeyEvent e) {
            if (e.isConsumed()) {
                return;
            }
            if (myIgnoreNextKeyTypedEvent || processTerminalKeyEvent(e)) {
                e.consume();
            }
        }
    }

    /**
     * 处理终端键事件
     *
     * @param e 参数
     * @return 是否满足条件
     */
    private boolean processTerminalKeyEvent(KeyEvent e) {
        if (hasUncommittedChars()) {
            return false;
        }
        KeyInputEvent.Type type;
        if (e.getEventType() == KeyEvent.KEY_PRESSED) {
            type = KeyInputEvent.Type.PRESSED;
        } else if (e.getEventType() == KeyEvent.KEY_TYPED) {
            type = KeyInputEvent.Type.TYPED;
        } else {
            return false;
        }

        KeyInputEvent event = new KeyInputEvent(type, e.getCode().getCode(),  TtyTerminalUtil.getKeyChar(e), KeyboardUtil.getModifiersEx(e));
        KeyEventProcessingSettings settings = new KeyEventProcessingSettings(
                mySettingsProvider.shiftEnterSendsEscCR(),
                mySettingsProvider.scrollToBottomOnTyping(),
                mySettingsProvider.altSendsEscape()
        );
        try {
            return processKeyProcessorResult(TerminalKeyEventProcessor.processKey(event, myTerminalStarter.getTerminal(), settings));
        }
        catch (Exception ex) {
            JulLog.error("Error processing terminal key event", ex);
            return false;
        }
    }

    /**
     * 处理键Processor结果
     *
     * @param result 结果
     * @return 是否满足条件
     */
    private boolean processKeyProcessorResult(KeyEventProcessingResult result) {
        boolean isConsumed = false;
        if (result instanceof KeyEventProcessingResult.Unhandled) return false;
        if (result instanceof KeyEventProcessingResult.StringResult) {
            String command = ((KeyEventProcessingResult.StringResult) result).getString();
            myTerminalStarter.sendString(command, true);
            isConsumed = true;
        }
        if (result instanceof KeyEventProcessingResult.BytesResult) {
            byte[] bytes = ((KeyEventProcessingResult.BytesResult) result).getBytes();
            myTerminalStarter.sendBytes(bytes, true);
            isConsumed = true;
        }
        if (result.getShouldScrollToBottom()) scrollToBottom();
        return isConsumed;
    }

    /**
     * 处理Paste
     */
    private void handlePaste() {
        pasteFromClipboard(false);
    }

    /**
     * 处理PasteSelection
     */
    private void handlePasteSelection() {
        pasteFromClipboard(true);
    }

    /**
     * Copies selected text to clipboard.
     *
     * @param unselect                               true to unselect currently selected text
     * @param useSystemSelectionClipboardIfAvailable true to use {@link Toolkit#getSystemSelection()} if available
     */
    private void handleCopy(boolean unselect, boolean useSystemSelectionClipboardIfAvailable) {
        if (mySelection.get() != null) {
            Pair<com.jediterm.core.compatibility.Point, com.jediterm.core.compatibility.Point> points = mySelection.get().pointsForRun(myTermSize.getColumns());
            copySelection(points.getFirst(), points.getSecond(), useSystemSelectionClipboardIfAvailable);
            if (unselect) {
                updateSelection(null);
                repaint();
            }
        }
    }

    /**
     * 处理复制
     *
     * @param e 参数
     * @return 是否满足条件
     */
    private boolean handleCopy(@Nullable KeyEvent e) {
        boolean ctrlC = e != null && e.getCode() == KeyCode.C && e.isControlDown() && !e.isAltDown() && !e.isMetaDown() && !e.isShiftDown();
        boolean sendCtrlC = ctrlC && mySelection.get() == null;
        handleCopy(ctrlC, false);
        return !sendCtrlC;
    }

    /**
     * 处理复制
     *
     * @param e 参数
     * @return 是否满足条件
     */
    private boolean handleCopy(java.awt.event.KeyEvent e) {
        boolean ctrlC = e != null
                && e.getID() == java.awt.event.KeyEvent.KEY_PRESSED          // AWT 需要区分事件类型
                && e.getKeyCode() == java.awt.event.KeyEvent.VK_C
                && e.isControlDown()
                && !e.isAltDown()
                && !e.isMetaDown()
                && !e.isShiftDown();

        boolean sendCtrlC = ctrlC && mySelection.get() == null;
        handleCopy(ctrlC, false);
        return !sendCtrlC;
    }

    /**
     * 处理复制On选择
     */
    private void handleCopyOnSelect() {
        handleCopy(false, true);
    }

    /**
     * InputMethod implementation
     * For details read http://docs.oracle.com/javase/7/docs/technotes/guides/imf/api-tutorial.html
     *
     * @param e 参数
     */
    protected void processInputMethodEvent(InputMethodEvent e) {
        String committedText = e.getCommitted();
        if (committedText == null) {
            committedText = "";
        }
        if (!committedText.isEmpty()) {
            myInputMethodUncommittedChars = null;
            StringBuilder sb = new StringBuilder();

            // noinspection ForLoopThatDoesntUseLoopVariable
            for (char c : committedText.toCharArray()) {
                if (c >= 0x20 && c != 0x7F) { // Filtering characters
                    sb.append(c);
                }
            }

            if (!sb.isEmpty()) {
                myTerminalStarter.sendString(sb.toString(), true);
            }
        } else {
            // Handling uncommitted text (in-progress input)
            ObservableList<InputMethodTextRun> composedTextRuns = e.getComposed();
            if (!composedTextRuns.isEmpty()) {
                StringBuilder uncommittedTextBuilder = new StringBuilder();
                for (InputMethodTextRun run : composedTextRuns) {
                    uncommittedTextBuilder.append(run.getText()); // Extracting text from the run
                }
                myInputMethodUncommittedChars = uncommittedTextBuilder.toString();
            } else {
                myInputMethodUncommittedChars = null;
            }
        }
    }

    /**
     * 获取uncommittedChars
     *
     * @param text 文本
     * @return 结果字符串
     */
    private static String uncommittedChars(@Nullable AttributedCharacterIterator text) {
        if (text == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();

        for (char c = text.first(); c != CharacterIterator.DONE; c = text.next()) {
            if (c >= 0x20 && c != 0x7F) { // Hack just like in javax.swing.text.DefaultEditorKit.DefaultKeyTypedAction
                sb.append(c);
            }
        }

        return sb.toString();
    }

    private class MyInputMethodRequests implements InputMethodRequests {
        @Override
        public Point2D getTextLocation(int i) {
            double x = myCursor.getCoordX() * myCharSize.getWidth() + getInsetX();
            double y = (myCursor.getCoordY() + 1) * myCharSize.getHeight();
            Bounds screenBounds = canvas.localToScreen(canvas.getBoundsInLocal());
            double screenX = screenBounds.getMinX();
            double screenY = screenBounds.getMinY();
            // if user enables screen scaling in his operating system we must correct x and y
            Screen screen = resolveScreen();
            Point2D point = new Point2D((x + screenX) * screen.getOutputScaleX(), (y + screenY) * screen.getOutputScaleY());
            return point;
        }

        @Override
        public int getLocationOffset(int i, int i1) {
            return 0;
        }

        @Override
        public void cancelLatestCommittedText() {

        }

        @Override
        public String getSelectedText() {
            return null;
        }

        /**
         * Returns the screen that shows the top left corner of the window.
         *
         * @return
         */
        private Screen resolveScreen() {
            Stage stage = (Stage) canvas.getScene().getWindow();
            Rectangle2D stageBounds = new Rectangle2D(stage.getX(), stage.getY(), 0, 0);
            ObservableList<Screen> screens = Screen.getScreensForRectangle(stageBounds);
            if (!screens.isEmpty()) {
                return screens.getFirst();
            } else {
                return Screen.getPrimary();
            }
        }
    }

    /**
     * 执行dispose处理
     */
    public void dispose() {
        this.disposePopupMenu();
        myRepaintTimer.stop();
        this.myBoldFont = null;
        this.myFindResult = null;
        this.updateFindResultScrollBar();
        this.myItalicFont = null;
        this.myNormalFont = null;
        this.mySelection.set(null);
        this.selectedText.set(null);
        this.myCustomKeyListeners.clear();
        this.myInputMethodUncommittedChars = null;
    }

    /**
     * 更新Selected文本
     */
    private void updateSelectedText() {
        if (this.updateSelectedText || this.mySelection.get() == null) {
            this.selectedText.set(this.getSelectionText());
        }
        this.updateSelectedText = true;
    }

    /**
     * 创建点
     *
     * @param e 参数
     * @return 处理结果
     */
    private Point2D createPoint(ContextMenuEvent e) {
        return new Point2D(e.getX(), e.getY());
    }

    /**
     * 创建点
     *
     * @param e 参数
     * @return 处理结果
     */
    private Point2D createPoint(MouseEvent e) {
        return new Point2D(e.getX(), e.getY());
    }

    /**
     * 创建点
     *
     * @param e 参数
     * @return 处理结果
     */
    private Point2D createPoint(ScrollEvent e) {
        return new Point2D(e.getX(), e.getY());
    }

    @Override
    public void requestFocus() {
        super.requestFocus();
        this.canvas.requestFocus();
    }

    /**
     * 获取UnitsToScroll
     *
     * @param event 事件
     * @return 获取到的UnitsToScroll
     */
    public static double getUnitsToScroll(ScrollEvent event) {
        // Assume that each scroll unit corresponds to 40.0 pixels, which is a typical value.
        double unitsToScroll = Math.round(event.getDeltaY() / 40.0);
        return unitsToScroll * -1;
    }

    /**
     * 设置滚动条相关属性
     *
     * @param value  当前值
     * @param extent 可视区
     * @param min    最小值
     * @param max    最大值
     */
    private void setScrollBarRangeProperties(int value, int extent, int min, int max) {
        if (this.scrollBar == null) {
            return;
        }
        this.scrollBar.setVisibleAmount(extent);
        this.scrollBar.setMin(min);
        this.scrollBar.setMax(max);
        // 与 Ghostty 一致：内容超过一屏（存在历史行）时才显示滚动条。
        this.scrollBar.setVisible(max - min > extent);
        this.updateFindResultScrollBar();
        // TODO: 取消自动滚动，则手动更新滚动条的值
        if (this.disableAutoScroll.get()) {
            this.moveScrollBar(min - this.lastScrollValue.doubleValue());
        } else {
            // value is updated in the end, because we have listener on value.
            this.scrollBar.setValue(value);
        }
    }

    @Override
    public void changeTheme(ThemeStyle style) {
        super.changeTheme(style);
        this.updateFindResultScrollBar();
        // 执行重绘
        this.repaint();
    }

    /**
     * There is a difference between JavaFX ScrollBar.value Swing JScrollBar.value. In JavaFX value is calculated
     * in range [min, max], but in Swing in range [min, max - extent]
     */
    private int resolveSwingScrollBarValue() {
        var normalizedValue = (scrollBar.getValue() - scrollBar.getMin())
                / (scrollBar.getMax() - scrollBar.getMin());
        var swingValue = scrollBar.getMin()
                + normalizedValue * (scrollBar.getMax() - scrollBar.getVisibleAmount() - scrollBar.getMin());
        return (int) Math.round(swingValue);
    }

    /**
     * 解析JavaFxScrollBar值
     *
     * @param swingValue swing值
     * @return 处理结果
     */
    private double resolveJavaFxScrollBarValue(double swingValue) {
        var normalizedValue = (swingValue - scrollBar.getMin())
                / ((scrollBar.getMax() - scrollBar.getVisibleAmount()) - scrollBar.getMin());
        var fxValue = scrollBar.getMin() + normalizedValue * (scrollBar.getMax() - scrollBar.getMin());
        return fxValue;
    }

    /**
     * Hides/shows thumb in scroll bar.
     */
    private void fixScrollBarThumbVisibility() {
        // if (scrollBarThumbVisible && myTerminalTextBuffer.getHistoryLinesCount() == 0) {
        //     this.scrollBar.getStyleClass().add("no-thumb");
        //     scrollBarThumbVisible = false;
        // } else if (!scrollBarThumbVisible && myTerminalTextBuffer.getHistoryLinesCount() != 0) {
        //     this.scrollBar.getStyleClass().remove("no-thumb");
        //     scrollBarThumbVisible = true;
        // }
    }

    /**
     * 获取终端宽
     *
     * @return 结果
     */
    public double getTermWidth() {
        return this.canvas.getWidth();
    }

    /**
     * 获取终端高
     *
     * @return 结果
     */
    public double getTermHeight() {
        return this.canvas.getHeight();
    }

    @Override
    public void changeFont(Font font) {
        super.changeFont(font);
        if (this.canvas != null) {
            float fontSize = this.mySettingsProvider.getTerminalFontSize();
            this.setTermFontSize(fontSize);
        }
        if (this.fontMetricsCache != null) {
            this.fontMetricsCache.clear();
        }
        if (this.stringWidthCache != null) {
            this.stringWidthCache.clear();
        }
    }

    // /**
    //  * 一直显示滚动条
    //  */
    // private boolean alwaysShowThumbs = false;
    //
    // public void setAlwaysShowThumbs(boolean alwaysShowThumbs) {
    //     this.alwaysShowThumbs = alwaysShowThumbs;
    // }
    //
    // public boolean isAlwaysShowThumbs() {
    //     return alwaysShowThumbs;
    // }

    // TODO: 字体度量优化
    private Map<Font, com.sun.javafx.tk.FontMetrics> fontMetricsCache;

    // TODO: 解决中文被裁剪的问题
    /** Advance width of a drawn string, cached per font because measuring allocates a text node. */
    private Map<Font, Map<String, Double>> stringWidthCache;

    /**
     * 获取字符串宽度
     *
     * @param font 字体
     * @param str 字符串
     * @return 获取到的字符串宽度
     */
    private double getStringWidth(@NotNull Font font, @NotNull String str) {
        if (this.stringWidthCache == null) {
            synchronized (this) {
                this.stringWidthCache = new ConcurrentHashMap<>();
            }
        }
        return this.stringWidthCache.computeIfAbsent(font, f -> new HashMap<>())
                .computeIfAbsent(str, s -> TtyFontMetrics.create(font, s).getWidth());
    }

    //private TtyFontMetrics getFontMetrics(Font font) {
    //    return fontMetricsCache.computeIfAbsent(font, f -> TtyFontMetrics.create(f, "W"));
    //}

    /**
     * 获取字体指标
     *
     * @param font 字体
     * @return 获取到的字体指标
     */
    private com.sun.javafx.tk.FontMetrics getFontMetrics(Font font) {
        if (this.fontMetricsCache == null) {
            synchronized (this) {
                this.fontMetricsCache = new ConcurrentHashMap<>();
            }
        }
        return this.fontMetricsCache.computeIfAbsent(font, FXTerminalPanel::getFXFontMetrics);
    }

    /**
     * 更新Selection
     *
     * @param selection 参数
     */
    private void updateSelection(@Nullable TerminalSelection selection) {
        this.updateSelection(selection, true);
    }

//    /**
//     * ctrl按键处理
//     *
//     * @param keycode 按键编码
//     * @param keychar 按键字符
//     * @return 结果
//     */
//    private boolean handleCtrlKeyPressed(KeyCode keycode, char keychar) {
//
//        // TODO: 补充
//        // CTRL + A is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.A) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_A}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + B is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.B) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_B}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + C is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.C) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_C}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + D is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.D) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_D}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + E is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.E) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_E}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + F is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.F) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_F}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + G is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.G) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_G}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + H is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.H) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_H}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + I is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.I) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_I}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + J is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.J) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_J}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + K is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.K) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_K}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + L is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.L) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_L}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + M is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.M) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_M}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + N is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.N) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_N}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + O is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.O) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_O}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + P is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.P) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_P}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + Q is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.Q) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_Q}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + R is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.R) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_R}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + S is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.S) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_S}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + T is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.T) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_T}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + U is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.U) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_U}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + V is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.V) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_V}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + W is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.W) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_W}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + X is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.X) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_X}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + X is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.Y) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_Y}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + X is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.Z) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_Z}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 0 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT0 || keycode == KeyCode.NUMPAD0 || keycode == KeyCode.SOFTKEY_0) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_NUL}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 1 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT1 || keycode == KeyCode.NUMPAD1 || keycode == KeyCode.SOFTKEY_1) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_A}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 2 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT2 || keycode == KeyCode.NUMPAD2 || keycode == KeyCode.SOFTKEY_2) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_B}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 3 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT3 || keycode == KeyCode.NUMPAD3 || keycode == KeyCode.SOFTKEY_3) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_C}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 4 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT4 || keycode == KeyCode.NUMPAD4 || keycode == KeyCode.SOFTKEY_4) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_D}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 5 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT5 || keycode == KeyCode.NUMPAD5 || keycode == KeyCode.SOFTKEY_5) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_E}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 6 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT6 || keycode == KeyCode.NUMPAD6 || keycode == KeyCode.SOFTKEY_6) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_F}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 7 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT7 || keycode == KeyCode.NUMPAD7 || keycode == KeyCode.SOFTKEY_7) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_G}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 8 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT8 || keycode == KeyCode.NUMPAD8 || keycode == KeyCode.SOFTKEY_8) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_H}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + 9 is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.DIGIT9 || keycode == KeyCode.NUMPAD9 || keycode == KeyCode.SOFTKEY_9) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_I}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + / is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.SLASH) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_SLASH}, true);
//            return true;
//        }
//
//        // TODO: 补充
//        // CTRL + \ is not handled in KeyEvent; handle it manually
//        if (keycode == KeyCode.BACK_SLASH) {
//            this.myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_CTRL_BACK_SLASH}, true);
//            return true;
//        }
//
//        // CTRL + Space is not handled in KeyEvent; handle it manually
//        if (keychar == ' ') {
//            myTerminalStarter.sendBytes(new byte[]{TtyAscii.ASCII_NUL}, true);
//            return true;
//        }
//
//        return false;
//    }

    /**
     * 终端字体
     */
    private Float termSize;

    /**
     * 获取终端字体
     *
     * @return 终端字体
     */
    public Float getTermSize() {
        if (this.termSize == null) {
            this.termSize = this.mySettingsProvider.getTerminalFontSize();
        }
        return this.mySettingsProvider.getTerminalFontSize();
    }

    /**
     * 增加终端字体
     */
    public void incrTermSize() {
        float size = this.getTermSize();
        if (size < 30) {
            this.reinitFontAndResize();
            this.setTermFontSize(size + 1);
        }
    }

    /**
     * 减少终端字体
     */
    public void decrTermSize() {
        float size = this.getTermSize();
        if (size >= 10) {
            this.setTermFontSize(size - 1);
        }
    }

    /**
     * 恢复终端字体
     */
    public void resetTermSize() {
        this.setTermFontSize(this.termSize);
    }

    /**
     * 设置Term字体大小
     *
     * @param termSize term大小
     */
    protected void setTermFontSize(Float termSize) {
        if (termSize != null && this.mySettingsProvider instanceof TtyTermSettingsProvider provider) {
            provider.setTerminalFontSize(termSize);
            this.reinitFontAndResize();
        }
    }

    /**
     * 获取SettingsProvider
     *
     * @return 获取到的SettingsProvider
     */
    public SettingsProvider getSettingsProvider() {
        return mySettingsProvider;
    }

    @Override
    public void destroy() {
        this.disposePopupMenu();
        this.canvas.destroy();
        if (this.fontMetricsCache != null) {
            this.fontMetricsCache.clear();
        }
        if (this.stringWidthCache != null) {
            this.stringWidthCache.clear();
        }
        NodeDestroyUtil.destroyObject(this);
    }
}

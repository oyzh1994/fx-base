package com.jediterm.terminal.ui;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.object.Destroyable;
import cn.oyzh.fx.plus.controls.pane.FXStackPane;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.tty.TtyBufferedArrayDataStream;
import cn.oyzh.fx.tty.TtyJediTermEmulator;
import cn.oyzh.fx.tty.TtyKeyListener;
import cn.oyzh.fx.tty.TtyRepaintGate;
import cn.oyzh.fx.tty.TtyTerminalUtil;
import com.jediterm.core.typeahead.TerminalTypeAheadManager;
import com.jediterm.core.typeahead.TypeAheadTerminalModel;
import com.jediterm.terminal.ProcessTtyConnector;
import com.jediterm.terminal.SubstringFinder;
import com.jediterm.terminal.Terminal;
import com.jediterm.terminal.TerminalDataStream;
import com.jediterm.terminal.TerminalDisplay;
import com.jediterm.terminal.TerminalExecutorServiceManager;
import com.jediterm.terminal.TerminalMode;
import com.jediterm.terminal.TerminalStarter;
import com.jediterm.terminal.TtyBasedArrayDataStream;
import com.jediterm.terminal.TtyConnector;
import com.jediterm.terminal.model.JediTermDebouncerImpl;
import com.jediterm.terminal.model.JediTermTypeAheadModel;
import com.jediterm.terminal.model.JediTerminal;
import com.jediterm.terminal.model.StyleState;
import com.jediterm.terminal.model.TerminalModelListener;
import com.jediterm.terminal.model.TerminalTextBuffer;
import com.jediterm.terminal.model.hyperlinks.AsyncHyperlinkFilter;
import com.jediterm.terminal.model.hyperlinks.HyperlinkFilter;
import com.jediterm.terminal.model.hyperlinks.TextProcessing;
import com.jediterm.terminal.ui.settings.SettingsProvider;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * JediTermFX terminal widget with UI implemented in JavaFX.
 */
public class FXJediTermWidget extends FXStackPane implements Destroyable, TerminalSession, FXTerminalWidget, TerminalActionProvider {

    protected final FXTerminalPanel myTerminalPanel;

    private final ScrollBar myScrollBar;
    protected final JediTerminal myTerminal;
    private final AtomicReference<Session> myRunningSession = new AtomicReference<>();
    private final JediTermTypeAheadModel myTypeAheadTerminalModel;
    private final TerminalTypeAheadManager myTypeAheadManager;
    private FXJediTermSearchComponent myFindComponent;
    private PauseTransition myFindRefreshDelay;
    private final TerminalModelListener myFindModelListener = this::scheduleFindResultUpdate;
    private final AtomicBoolean myFindActive = new AtomicBoolean();
    private final AtomicBoolean myFindResultDirty = new AtomicBoolean();
    private final AtomicBoolean myFindRefreshScheduled = new AtomicBoolean();
    private String myFindText = "";
    private volatile boolean myFindTextPresent;
    private boolean myFindIgnoreCase = true;
    private boolean myFindModelListenerInstalled;
    @SuppressWarnings("removal")
    private final FXPreConnectHandler myPreConnectHandler;
    private TtyConnector myTtyConnector;
    private TerminalStarter myTerminalStarter;
    private final CompletableFuture<TerminalStarter> myTerminalStarterFuture = new CompletableFuture<>();
    protected final SettingsProvider mySettingsProvider;
    private TerminalActionProvider myNextActionProvider;
    //    private final StackPane myInnerPanel;
    private final TextProcessing myTextProcessing;
    private final List<TerminalWidgetListener> myListeners = new CopyOnWriteArrayList<>();
    private final Object myExecutorServiceManagerLock = new Object();
    private volatile TerminalExecutorServiceManager myExecutorServiceManager;
    private final TtyRepaintGate myRepaintGate = new TtyRepaintGate();

    /**
     * 构造FXJediTermWidget实例
     *
     * @param settingsProvider settingsProvider
     */
    public FXJediTermWidget(@NotNull SettingsProvider settingsProvider) {
        this(80, 24, settingsProvider);
    }

    /**
     * 构造FXJediTermWidget实例
     *
     * @param columns 参数
     * @param lines 参数
     * @param settingsProvider settingsProvider
     */
    public FXJediTermWidget(int columns, int lines, SettingsProvider settingsProvider) {

        mySettingsProvider = settingsProvider;

        StyleState styleState = createDefaultStyle();

        myTextProcessing = new TextProcessing(settingsProvider.getHyperlinkColor(),
                settingsProvider.getHyperlinkHighlightingMode());

        TerminalTextBuffer terminalTextBuffer = new TerminalTextBuffer(columns, lines, styleState, settingsProvider.getBufferMaxLinesCount(), myTextProcessing);
        myTextProcessing.setTerminalTextBuffer(terminalTextBuffer);

        myTerminalPanel = createTerminalPanel(mySettingsProvider, styleState, terminalTextBuffer);
        myTerminalPanel.setRepaintGate(myRepaintGate);
        myTerminal = createTerminal(myTerminalPanel, terminalTextBuffer, styleState);

        myTypeAheadTerminalModel = new JediTermTypeAheadModel(myTerminal, terminalTextBuffer, settingsProvider);
        myTypeAheadManager = new TerminalTypeAheadManager(myTypeAheadTerminalModel);
        JediTermDebouncerImpl typeAheadDebouncer =
                new JediTermDebouncerImpl(myTypeAheadManager::debounce, TerminalTypeAheadManager.MAX_TERMINAL_DELAY, getExecutorServiceManager());
        myTypeAheadManager.setClearPredictionsDebouncer(typeAheadDebouncer);
        myTerminalPanel.setTypeAheadManager(myTypeAheadManager);
        myTypeAheadTerminalModel.addTypeAheadModelListener(myTerminalPanel::repaint);

        myTerminal.setModeEnabled(TerminalMode.AltSendsEscape, mySettingsProvider.altSendsEscape());

        myTerminalPanel.addTerminalMouseListener(myTerminal);
        myTerminalPanel.setNextProvider(this);
        myTerminalPanel.setCoordAccessor(myTerminal);

        myPreConnectHandler = createPreConnectHandler(myTerminal);
        myTerminalPanel.addCustomKeyListener(myPreConnectHandler);
        myScrollBar = createScrollBar();

        VBox.setVgrow(myTerminalPanel, Priority.ALWAYS);
        this.addChild(myTerminalPanel);
        this.setFocusTraversable(false);

        myScrollBar.setOrientation(Orientation.VERTICAL);

        myTerminalPanel.init(myScrollBar);
    }

    @Override
    public Pane getPreferredFocusableComponentFX() {
        return this.myTerminalPanel;
    }

    /**
     * 创建ScrollBar
     *
     * @return 处理结果
     */
    protected ScrollBar createScrollBar() {
        ScrollBar scrollBar = new ScrollBar();
        return scrollBar;
    }

    /**
     * 创建默认值Style
     *
     * @return 处理结果
     */
    protected StyleState createDefaultStyle() {
        StyleState styleState = new StyleState();
        styleState.setDefaultStyle(mySettingsProvider.getDefaultStyle());
        return styleState;
    }

    /**
     * 创建终端Panel
     *
     * @param settingsProvider settingsProvider
     * @param styleState style状态
     * @param terminalTextBuffer 终端文本缓冲区
     * @return 处理结果
     */
    protected FXTerminalPanel createTerminalPanel(@NotNull SettingsProvider settingsProvider, @NotNull StyleState styleState, @NotNull TerminalTextBuffer terminalTextBuffer) {
        return new FXTerminalPanel(settingsProvider, terminalTextBuffer, styleState);
    }

    /**
     * 创建终端
     *
     * @param display 参数
     * @param textBuffer 文本缓冲区
     * @param initialStyleState initialStyle状态
     * @return 处理结果
     */
    protected @NotNull JediTerminal createTerminal(@NotNull TerminalDisplay display,
                                                   @NotNull TerminalTextBuffer textBuffer,
                                                   @NotNull StyleState initialStyleState) {
        return new JediTerminal(display, textBuffer, initialStyleState);
    }

    /**
     * 创建PreConnect处理器
     *
     * @param terminal 终端
     * @return 处理结果
     */
    @SuppressWarnings({"removal", "DeprecatedIsStillUsed"})
    @Deprecated(forRemoval = true)
    private FXPreConnectHandler createPreConnectHandler(JediTerminal terminal) {
        return new FXPreConnectHandler(terminal);
    }

    /**
     * 获取终端Display
     *
     * @return 获取到的终端Display
     */
    public TerminalDisplay getTerminalDisplay() {
        return getTerminalPanel();
    }

    /**
     * 获取终端Panel
     *
     * @return 获取到的终端Panel
     */
    public FXTerminalPanel getTerminalPanel() {
        return myTerminalPanel;
    }

    /**
     * 获取执行器ServiceManager
     *
     * @return 获取到的执行器ServiceManager
     */
    public final @NotNull TerminalExecutorServiceManager getExecutorServiceManager() {
        TerminalExecutorServiceManager manager = myExecutorServiceManager;
        if (manager != null) {
            return manager;
        }
        synchronized (myExecutorServiceManagerLock) {
            manager = myExecutorServiceManager;
            if (manager == null) {
                manager = createExecutorServiceManager();
                myExecutorServiceManager = manager;
            }
            return manager;
        }
    }

    /**
     * 创建执行器ServiceManager
     *
     * @return 处理结果
     */
    protected @NotNull TerminalExecutorServiceManager createExecutorServiceManager() {
        return new JediTermExecutorServiceManager();
    }

    /**
     * 获取类型AheadManager
     *
     * @return 获取到的类型AheadManager
     */
    @SuppressWarnings("unused")
    public TerminalTypeAheadManager getTypeAheadManager() {
        return myTypeAheadManager;
    }

    /**
     * 设置TtyConnector
     *
     * @param ttyConnector ttyConnector
     */
    public void setTtyConnector(@NotNull TtyConnector ttyConnector) {
        myTtyConnector = ttyConnector;

        TypeAheadTerminalModel.ShellType shellType;
        if (ttyConnector instanceof ProcessTtyConnector) {
            List<String> commandLine = ((ProcessTtyConnector) myTtyConnector).getCommandLine();
            shellType = TypeAheadTerminalModel.commandLineToShellType(commandLine);
        } else {
            shellType = TypeAheadTerminalModel.ShellType.Unknown;
        }
        myTypeAheadTerminalModel.setShellType(shellType);
        myTerminalStarter = createTerminalStarter(myTerminal, myTtyConnector);
        myTerminalStarterFuture.complete(myTerminalStarter);
        myTerminalPanel.setTerminalStarter(myTerminalStarter);
    }

    /**
     * 创建终端Starter
     *
     * @param terminal 终端
     * @param connector 参数
     * @return 处理结果
     */
    protected TerminalStarter createTerminalStarter(@NotNull JediTerminal terminal, @NotNull TtyConnector connector) {
        if (!TtyTerminalUtil.isFirstScreenBufferEnabled()) {
            return this.createJediTermTerminalStarter(terminal, connector,
                    new TtyBasedArrayDataStream(connector, myTypeAheadManager::onTerminalStateChanged));
        }
        return this.createJediTermTerminalStarter(terminal, connector,
                new TtyBufferedArrayDataStream(connector, myTypeAheadManager::onTerminalStateChanged, myRepaintGate));
    }

    /**
     * 创建JediTerm终端Starter
     *
     * @param terminal 终端
     * @param connector 参数
     * @param dataStream 数据流
     * @return 处理结果
     */
    private TerminalStarter createJediTermTerminalStarter(@NotNull JediTerminal terminal,
                                                          @NotNull TtyConnector connector,
                                                          @NotNull TerminalDataStream dataStream) {
        return new TerminalStarter(terminal, connector, dataStream, myTypeAheadManager, getExecutorServiceManager()) {
            @Override
            protected TtyJediTermEmulator createEmulator(TerminalDataStream dataStream, Terminal terminal) {
                return new TtyJediTermEmulator(dataStream, terminal);
            }

            @Override
            public void sendBytes(byte[] bytes, boolean userInput) {
                if (userInput) {
                    FXJediTermWidget.this.onUserInputBytes(bytes);
                }
                super.sendBytes(bytes, userInput);
            }

            @Override
            public void sendString(String string, boolean userInput) {
                if (userInput) {
                    FXJediTermWidget.this.onUserInputString(string);
                }
                super.sendString(string, userInput);
            }
        };
    }

    /**
     * 用户输入字节发送前回调，默认空实现。
     *
     * @param bytes 用户输入字节
     */
    protected void onUserInputBytes(byte[] bytes) {
    }

    /**
     * 用户输入文本发送前回调，默认空实现。
     *
     * @param string 用户输入文本
     */
    protected void onUserInputString(String string) {
    }

    @Override
    public TtyConnector getTtyConnector() {
        return myTtyConnector;
    }

    @Override
    public Terminal getTerminal() {
        return myTerminal;
    }

    /**
     * 启动
     */
    public void start() {
        synchronized (myRunningSession) {
            if (myRunningSession.get() == null) {
                EmulatorTask task = new EmulatorTask(() -> {
                    synchronized (myRunningSession) {
                        myRunningSession.set(null);
                    }
                });
                Future<?> future = getExecutorServiceManager().getUnboundedExecutorService().submit(task);
                myRunningSession.set(new Session(task, future));
            } else {
                JulLog.error("Should not try to start session again at this point... ");
            }
        }
    }

    /**
     *
     * @deprecated use {@link #close()} instead
     */
    @Deprecated
    public void stop() {
        stopRunningSession();
    }

    /**
     * 停止Running会话
     */
    private void stopRunningSession() {
        Session session = myRunningSession.get();
        if (session != null) {
            session.stop();
        }
    }

    /**
     * 判断是否为会话Running
     *
     * @return 是否满足条件
     */
    public boolean isSessionRunning() {
        return myRunningSession.get() != null;
    }

    @Override
    public TerminalTextBuffer getTerminalTextBuffer() {
        return myTerminalPanel.getTerminalTextBuffer();
    }

    //    @Override
    //    public boolean requestFocusInWindow() {
    //        myTerminalPanel.requestFocus();
    //        return true;
    //    }

    @Override
    public void requestFocus() {
        FXUtil.runWait(myTerminalPanel::requestFocus);
    }

    /**
     * 判断是否可以Open会话
     *
     * @return 是否满足条件
     */
    public boolean canOpenSession() {
        return !isSessionRunning();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension((int) this.getWidth(), (int) this.getHeight());
    }

    @Override
    public FXJediTermWidget createTerminalSessionFX(TtyConnector ttyConnector) {
        setTtyConnector(ttyConnector);
        return this;
    }

    @Override
    public Pane getComponentFX() {
        return this;
    }

    @Override
    public void close() {
        disposeFindResultUpdates();
        try {
            stopRunningSession();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (myTerminalStarter != null) {
            try {
                myTerminalStarter.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        try {
            myTerminalPanel.dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        try {
            getExecutorServiceManager().shutdownWhenAllExecuted();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        // 额外代码，清除监听器
        this.myListeners.clear();
    }

    @Override
    public List<TerminalAction> getActions() {
        TerminalAction findActionPresentation;
        if (this.mySettingsProvider.getFindActionPresentation() instanceof FXTerminalActionPresentation presentation) {
            findActionPresentation = new FXTerminalAction(presentation,
                    keyEvent -> {
                        showFindText();
                        return true;
                    }).withMnemonicKey(KeyCode.F);
        } else {
            findActionPresentation = new TerminalAction(this.mySettingsProvider.getFindActionPresentation(),
                    keyEvent -> {
                        showFindText();
                        return true;
                    }).withMnemonicKey(KeyCode.F.getCode());
        }
        return List.of(findActionPresentation);
    }

    /**
     * 执行showFind文本处理
     */
    private void showFindText() {
        if (myFindComponent == null) {
            myFindComponent = createSearchComponent();
            installFindResultUpdates();

            final Pane component = myFindComponent.getComponentFX();
            this.addChild(component);
            StackPane.setAlignment(component, Pos.TOP_RIGHT);
            ScrollBar scrollBar = (ScrollBar) myTerminalPanel.getChildren().get(1);
            StackPane.setMargin(component, new Insets(0, scrollBar.getWidth(), 0, 0));
            component.requestFocus();

            JediTermSearchComponentListener listener = new JediTermSearchComponentListener() {
                @Override
                public void searchSettingsChanged(@NotNull String textToFind, boolean ignoreCase) {
                    findText(textToFind, ignoreCase);
                }

                @Override
                public void hideSearchComponent() {
                    disposeFindResultUpdates();
                    component.getChildren().clear();
                    removeChild(component);
                    myFindComponent = null;
                    myTerminalPanel.setFindResult(null);
                    myTerminalPanel.requestFocus();
                }

                @Override
                public void selectNextFindResult() {
                    myFindComponent.onResultUpdated(myTerminalPanel.selectNextFindResultItem());
                }

                @Override
                public void selectPrevFindResult() {
                    myFindComponent.onResultUpdated(myTerminalPanel.selectPrevFindResultItem());
                }
            };
            myFindComponent.addListener(listener);

            myFindComponent.addKeyListener(new TtyKeyListener() {
                @Override
                public void keyTyped(KeyEvent e) {

                }

                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getCode() == KeyCode.ESCAPE) {
                        listener.hideSearchComponent();
                    } else if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.DOWN) {
                        listener.selectNextFindResult();
                    } else if (e.getCode() == KeyCode.UP) {
                        listener.selectPrevFindResult();
                    }
                }

                @Override
                public void keyReleased(KeyEvent e) {

                }
            });
        } else {
            myFindComponent.getComponentFX().requestFocus();
        }
    }

    /**
     * 创建SearchComponent
     *
     * @return 处理结果
     */
    protected @NotNull FXJediTermSearchComponent createSearchComponent() {
        return new FXJediTermDefaultSearchComponent(this);
    }

    /**
     * 查找文本
     *
     * @param text 文本
     * @param ignoreCase ignoreCase
     */
    private void findText(String text, boolean ignoreCase) {
        myFindText = text;
        myFindTextPresent = !text.isEmpty();
        myFindIgnoreCase = ignoreCase;
        myFindResultDirty.set(false);
        if (myFindRefreshDelay != null) {
            myFindRefreshDelay.stop();
        }
        updateFindResult();
    }

    /**
     * 执行installFind结果Updates处理
     */
    private void installFindResultUpdates() {
        myFindActive.set(true);
        if (myFindRefreshDelay == null) {
            myFindRefreshDelay = new PauseTransition(Duration.millis(100));
            myFindRefreshDelay.setOnFinished(event -> {
                if (myFindActive.get() && myFindResultDirty.get()) {
                    updateFindResult();
                }
            });
        }
        if (!myFindModelListenerInstalled) {
            getTerminalTextBuffer().addModelListener(myFindModelListener);
            myFindModelListenerInstalled = true;
        }
    }

    /**
     * 执行disposeFind结果Updates处理
     */
    private void disposeFindResultUpdates() {
        myFindActive.set(false);
        myFindResultDirty.set(false);
        myFindRefreshScheduled.set(false);
        if (myFindRefreshDelay != null && Platform.isFxApplicationThread()) {
            myFindRefreshDelay.stop();
        }
        if (myFindModelListenerInstalled) {
            getTerminalTextBuffer().removeModelListener(myFindModelListener);
            myFindModelListenerInstalled = false;
        }
        myFindText = "";
        myFindTextPresent = false;
    }

    /**
     * 调度Find结果更新
     */
    private void scheduleFindResultUpdate() {
        if (!myFindActive.get() || !myFindTextPresent) {
            return;
        }
        myFindResultDirty.set(true);
        if (!myFindRefreshScheduled.compareAndSet(false, true)) {
            return;
        }
        Platform.runLater(() -> {
            myFindRefreshScheduled.set(false);
            if (myFindActive.get() && myFindResultDirty.get() && myFindRefreshDelay != null) {
                myFindRefreshDelay.playFromStart();
            }
        });
    }

    /**
     * 更新Find结果
     */
    private void updateFindResult() {
        if (!myFindActive.get() || myFindComponent == null) {
            myFindResultDirty.set(false);
            return;
        }
        SubstringFinder.FindResult results = null;
        if (!myFindText.isEmpty()) {
            TerminalTextBuffer textBuffer = getTerminalTextBuffer();
            if (!textBuffer.tryLock()) {
                scheduleFindResultUpdate();
                return;
            }
            try {
                results = TerminalSearchUtil.searchInTerminalTextBuffer(textBuffer, myFindText, myFindIgnoreCase);
            } finally {
                textBuffer.unlock();
            }
        }
        myFindResultDirty.set(false);
        myTerminalPanel.setFindResult(results);
        myFindComponent.onResultUpdated(results);
        myScrollBar.requestLayout();
    }

    @Override
    public TerminalActionProvider getNextProvider() {
        return myNextActionProvider;
    }

    /**
     * 设置下一个Provider
     *
     * @param actionProvider actionProvider
     */
    public void setNextProvider(TerminalActionProvider actionProvider) {
        this.myNextActionProvider = actionProvider;
    }

    private static class Session {
        private final EmulatorTask myEmulatorTask;
        private final Future<?> mySessionFuture;

        /**
         * 构造Session实例
         *
         * @param emulatorTask emulator任务
         * @param sessionFuture 会话Future
         */
        public Session(@NotNull EmulatorTask emulatorTask, @NotNull Future<?> sessionFuture) {
            myEmulatorTask = emulatorTask;
            mySessionFuture = sessionFuture;
        }

        /**
         * 停止
         */
        void stop() {
            myEmulatorTask.requestStop();
            mySessionFuture.cancel(true);
        }
    }

    private class EmulatorTask implements Runnable {
        private final TerminalStarter myStarter;
        private final Runnable myOnDone;

        /**
         * 构造EmulatorTask实例
         *
         * @param onDone onDone
         */
        public EmulatorTask(@NotNull Runnable onDone) {
            myStarter = Objects.requireNonNull(myTerminalStarter);
            myOnDone = onDone;
        }

        /**
         * 执行运行逻辑
         */
        @SuppressWarnings("removal")
        public void run() {
            TtyConnector ttyConnector = myStarter.getTtyConnector();
            try {
                if (ttyConnector.init(myPreConnectHandler)) {
                    myTerminalPanel.addCustomKeyListener(myTerminalPanel.getTerminalKeyListener());
                    myTerminalPanel.removeCustomKeyListener(myPreConnectHandler);
                    myStarter.start();
                }
            } catch (Exception e) {
                JulLog.error("Exception running terminal", e);
            } finally {
                try {
                    ttyConnector.close();
                } catch (Exception ignored) {
                }
                try {
                    for (TerminalWidgetListener listener : myListeners) {
                        listener.allSessionsClosed(FXJediTermWidget.this);
                    }
                } catch (Exception e) {
                    JulLog.error("Unhandled exception when closing terminal", e);
                }
                try {
                    myOnDone.run();
                } catch (Exception e) {
                    JulLog.error("Unhandled exception when closing terminal", e);
                }
            }
        }

        /**
         * 执行请求Stop处理
         */
        void requestStop() {
            myStarter.requestEmulatorStop();
        }
    }

    /**
     *
     * @deprecated use {@link #getTtyConnector()} to figure out if session started
     */
    @Deprecated
    public @Nullable TerminalStarter getTerminalStarter() {
        return myTerminalStarter;
    }

    /**
     * 执行终端Starter
     *
     * @param consumer 参数
     */
    protected void doWithTerminalStarter(@NotNull Consumer<TerminalStarter> consumer) {
        myTerminalStarterFuture.thenAccept(consumer);
    }

    /**
     * 添加HyperlinkFilter
     *
     * @param filter 参数
     */
    public void addHyperlinkFilter(HyperlinkFilter filter) {
        myTextProcessing.addHyperlinkFilter(filter);
    }

    /**
     * 添加AsyncHyperlinkFilter
     *
     * @param filter 参数
     */
    public void addAsyncHyperlinkFilter(@NotNull AsyncHyperlinkFilter filter) {
        myTextProcessing.addAsyncHyperlinkFilter(filter);
    }

    @Override
    public void addListener(TerminalWidgetListener listener) {
        myListeners.add(listener);
    }

    @Override
    public void removeListener(TerminalWidgetListener listener) {
        myListeners.remove(listener);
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
        disposeFindResultUpdates();
        this.myTerminalPanel.destroy();
        this.myTerminal.disconnected();
        this.myListeners.clear();
        NodeDestroyUtil.destroyObject(this);
    }
}

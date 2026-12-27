package cn.oyzh.fx.terminal;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.thread.ExecutorUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.util.TextUtil;
import cn.oyzh.fx.editor.incubator.Editor;
import cn.oyzh.fx.plus.keyboard.KeyboardUtil;
import cn.oyzh.fx.plus.menu.MenuItemManager;
import cn.oyzh.fx.plus.util.ClipboardUtil;
import cn.oyzh.fx.terminal.command.TerminalCommand;
import cn.oyzh.fx.terminal.command.TerminalCommandHandler;
import cn.oyzh.fx.terminal.complete.TerminalCompleteHandler;
import cn.oyzh.fx.terminal.execute.TerminalExecuteResult;
import cn.oyzh.fx.terminal.help.TerminalHelpHandler;
import cn.oyzh.fx.terminal.histroy.TerminalHistoryHandler;
import cn.oyzh.fx.terminal.key.TerminalKeyHandler;
import cn.oyzh.fx.terminal.mouse.TerminalMouseHandler;
import cn.oyzh.fx.terminal.util.TerminalManager;
import cn.oyzh.i18n.I18nHelper;
import javafx.beans.InvalidationListener;
import javafx.event.EventHandler;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 命令行组件
 *
 * @author oyzh
 * @since 2025-02-19
 */
public abstract class TerminalPane extends Editor implements Terminal {

    /**
     * 不可操作边界
     */
    private final AtomicInteger NOP = new AtomicInteger(0);

    /**
     * 提示符号
     */
    private String prompt;

    /**
     * 键盘按键实现
     */
    private TerminalKeyHandler<?> keyHandler;

    /**
     * 命令帮助实现
     */
    private TerminalHelpHandler helpHandler;

    /**
     * 鼠标按键实现
     */
    private TerminalMouseHandler mouseHandler;

    /**
     * 命令历史实现
     */
    private TerminalHistoryHandler historyHandler;

    /**
     * 命令补全实现
     */
    private TerminalCompleteHandler completeHandler;

    /**
     * 光标位置事件
     */
    private InvalidationListener caretPositionListener = observable -> {
        int nop = this.getNOP();
        int len = this.contentLength();
        int caretPosition = this.caretPosition();
        // 对边界做检查
        if (nop > len) {
            this.flushNOP();
            nop = this.getNOP();
        }
        if (JulLog.isDebugEnabled()) {
            JulLog.debug("nop:{}, length:{}", nop, len);
        }
        if (caretPosition < nop) {
            this.disableInput();
        } else {
            this.enableInput();
        }
    };

    {
        this.caretPositionProperty().addListener(this.caretPositionListener);
    }

    /**
     * 键盘按下事件
     */
    private EventHandler<? super KeyEvent> keyPressedHandler;

    @Override
    public void keyHandler(TerminalKeyHandler keyHandler) {
        // 先移除旧的事件过滤器，防止累积泄漏
        if (this.keyPressedHandler != null) {
            this.removeEventFilter(KeyEvent.KEY_PRESSED, this.keyPressedHandler);
            this.keyPressedHandler = null;
        }
        this.keyHandler = keyHandler;
        if (keyHandler != null) {
            KeyCombination keyCombination1 = OSUtil.isMacOS()
                    ? new KeyCodeCombination(KeyCode.ADD, KeyCombination.META_DOWN)
                    : new KeyCodeCombination(KeyCode.ADD, KeyCombination.CONTROL_DOWN);
            KeyCombination keyCombination2 = OSUtil.isMacOS()
                    ? new KeyCodeCombination(KeyCode.EQUALS, KeyCombination.META_DOWN)
                    : new KeyCodeCombination(KeyCode.EQUALS, KeyCombination.CONTROL_DOWN);
            KeyCombination keyCombination3 = OSUtil.isMacOS()
                    ? new KeyCodeCombination(KeyCode.SUBTRACT, KeyCombination.META_DOWN)
                    : new KeyCodeCombination(KeyCode.SUBTRACT, KeyCombination.CONTROL_DOWN);
            KeyCombination keyCombination4 = OSUtil.isMacOS()
                    ? new KeyCodeCombination(KeyCode.MINUS, KeyCombination.META_DOWN)
                    : new KeyCodeCombination(KeyCode.MINUS, KeyCombination.CONTROL_DOWN);
            List<KeyCombination> incrFontCombinations = List.of(keyCombination1, keyCombination2);
            List<KeyCombination> decrFontCombinations = List.of(keyCombination3, keyCombination4);
            this.keyPressedHandler = event -> {
                try {
                    if (KeyboardUtil.match(decrFontCombinations, event)) {
                        this.fontSizeDecr();
                    } else if (KeyboardUtil.match(incrFontCombinations, event)) {
                        this.fontSizeIncr();
                    } else if (event.getCode() == KeyCode.ENTER) {
                        if (!keyHandler.onEnterKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.TAB) {
                        if (!keyHandler.onTabKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.BACK_SPACE) {
                        if (!keyHandler.onBackspaceKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.UP) {
                        if (!keyHandler.onUpKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.DOWN) {
                        if (!keyHandler.onDownKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.LEFT) {
                        if (!keyHandler.onLeftKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.PAGE_UP) {
                        if (!keyHandler.onPageUpKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.PAGE_DOWN) {
                        if (!keyHandler.onPageDownKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (KeyboardUtil.selectAll_keyCombination.match(event)) {
                        if (!keyHandler.onCtrlAKeyPressed(this)) {
                            event.consume();
                        }
                        // } else if (OSUtil.isMacOS() && event.getCode() == KeyCode.A && event.isControlDown()) {
                        //     if (!keyHandler.onHomeKeyPressed(this)) {
                        //         event.consume();
                        //     }
                    } else if (event.getCode() == KeyCode.E && event.isControlDown()) {
                        if (!keyHandler.onCtrlEKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (KeyboardUtil.undo_keyCombination.match(event)) {
                        if (!keyHandler.onCtrlZKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (KeyboardUtil.redo_keyCombination.match(event)) {
                        if (!keyHandler.onCtrlYKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (KeyboardUtil.cut_keyCombination.match(event)) {
                        if (!keyHandler.onCtrlXKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (KeyboardUtil.paste_keyCombination.match(event)) {
                        if (!keyHandler.onCtrlVKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (KeyboardUtil.copy_keyCombination.match(event)) {
                        if (!keyHandler.onCtrlCKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.HOME) {
                        if (!keyHandler.onHomeKeyPressed(this)) {
                            event.consume();
                        }
                    } else if (event.getCode() == KeyCode.END) {
                        if (!keyHandler.onEndKeyPressed(this)) {
                            event.consume();
                        }
                    }
                } catch (Exception ex) {
                    JulLog.error("Exception caught", ex);
                    this.onError(ex);
                }
            };
            this.addEventFilter(KeyEvent.KEY_PRESSED, this.keyPressedHandler);
        }
    }

    @Override
    public TerminalMouseHandler mouseHandler() {
        return this.mouseHandler;
    }

    /**
     * 鼠标按下事件
     */
    private EventHandler<? super MouseEvent> mousePressedHandler;

    @Override
    public void mouseHandler(TerminalMouseHandler mouseHandler) {
        // 先移除旧的事件过滤器，防止累积泄漏
        if (this.mousePressedHandler != null) {
            this.removeEventFilter(MouseEvent.MOUSE_PRESSED, this.mousePressedHandler);
            this.mousePressedHandler = null;
        }
        this.mouseHandler = mouseHandler;
        if (mouseHandler != null) {
            this.mousePressedHandler = event -> {
                try {
                    if (event.getButton() == MouseButton.PRIMARY) {
                        if (!mouseHandler.onPrimaryMousePressed(this)) {
                            event.consume();
                        }
                    } else if (event.getButton() == MouseButton.SECONDARY) {
                        if (!mouseHandler.onSecondMousePressed(this)) {
                            event.consume();
                        }
                    }
                } catch (Exception ex) {
                    this.onError(ex);
                }
            };
            this.addEventFilter(MouseEvent.MOUSE_PRESSED, this.mousePressedHandler);
        }
    }

    @Override
    public TerminalHistoryHandler historyHandler() {
        return this.historyHandler;
    }

    @Override
    public void historyHandler(TerminalHistoryHandler handler) {
        this.historyHandler = handler;
    }

    @Override
    public boolean checkNop() {
        int pos = this.caretPosition();
        return pos <= this.getNOP();
    }

    @Override
    public void flushNOP() {
        this.NOP.set(this.contentLength());
        super.moveCaretEnd();
    }

    @Override
    public String getInput() {
        String text = TextUtil.getLastLine(this.getText(), this.lineEndingText());
        //String text = CollectionUtil.getLast(this.getText().lines().toList());
        if (text == null || text.isEmpty() || text.equals(this.prompt())) {
            return "";
        }
        if (!text.startsWith(this.prompt()) || text.length() <= this.promptLength()) {
            return text;
        }
        return text.substring(this.promptLength());
    }

    @Override
    public void clearInput() {
        this.deleteText(this.getNOP(), this.getLength());
    }

    @Override
    public void coverInput(String input) {
        this.replaceText(this.getNOP(), this.getLength(), input);
    }

    @Override
    public void output(String output) {
        if (output != null) {
            this.replaceText(this.getNOP(), this.getLength(), output);
            this.scrollToEnd();
        }
    }

    @Override
    public void outputLine(String output) {
        if (output != null) {
            this.appendLine(output);
        }
    }

    /**
     * 输出行
     *
     * @param output  输出内容
     * @param endLine 是否换行
     */
    public void outputLine(String output, boolean endLine) {
        if (output != null) {
            this.appendLine(output, endLine);
        }
    }

    @Override
    public void outputByPrompt(String output) {
        if (output != null) {
            this.outputLine(output);
            this.outputPrompt();
        }
    }

    @Override
    public void outputByAppend(String output) {
        if (output != null) {
            this.appendContent(output);
        }
    }

    @Override
    public void appendByPrompt(String output) {
        this.outputPrompt();
        //this.flushNOP();
        if (output != null) {
            this.appendText(output);
        }
    }

    @Override
    public void enableInput() {
        if (!this.isEditable()) {
            this.setEditable(true);
        }
    }

    @Override
    public void disableInput() {
        if (this.isEditable()) {
            this.setEditable(false);
        }
    }

    @Override
    public String prompt() {
        return StringUtil.nullToDefault(this.prompt, "");
    }

    @Override
    public void prompt(String prompt) {
        if (!StringUtil.equals(prompt, this.prompt)) {
            if (prompt != null) {
                prompt = prompt.replace("\r\n", "")
//                        .replace("\r", "")
                        .replace("\n", "")
                        .replace(this.lineEndingText(), "")
                ;
            }
            this.prompt = prompt;
        }
    }

    @Override
    public void outputPrompt() {
        String text = this.getText();
        String prompt = this.prompt();
        if (StringUtil.equals(text, this.lineEndingText())) {
            this.text(prompt);
        } else if (!StringUtil.endsWith(text, prompt)) {
            this.appendContent(prompt);
        }
        //FXUtil.runWait(this::flushNOP);
        this.flushNOP();
    }

    @Override
    public void flushPrompt() {

    }

    // @Override
    // public int caretPosition() {
    //     return super.caretPosition();
    // }

    @Override
    public void caretPosition(int caretPosition) {
        this.positionCaret(caretPosition);
    }

    @Override
    public String fontFamily() {
        return super.getFontFamily();
    }

    @Override
    public void fontFamily(String fontFamily) {
        super.setFontFamily(fontFamily);
    }

    @Override
    public double fontSize() {
        return super.getFontSize();
    }

    @Override
    public void fontSize(double fontSize) {
        super.setFontSize(fontSize);
    }

    @Override
    public String content() {
        return this.getText();
    }

    @Override
    public int contentLength() {
        return this.getLength();
    }

    @Override
    public void cutContent() {
        if (!this.checkNop()) {
            this.cut();
        }
    }

    @Override
    public void pasteContent() {
        if (this.caretPosition() >= this.getNOP()) {
            this.paste();
        }
    }

    @Override
    public void selectContent(int start, int end) {
        this.selectRange(start, end);
    }

    @Override
    public void onCommand(String input) throws Exception {
        TerminalCommandHandler handler = this.findHandler(input);
        if (handler != null) {
            TerminalCommand command = handler.parseCommand(input);
            TerminalExecuteResult result = handler.execute(command, this);
            if (result == null) {
                this.outputByPrompt("");
            } else if (!result.isSuccess()) {
                this.outputByPrompt(result.getErrMsg());
            } else if (!result.isIgnoreOutput()) {
                this.outputByPrompt(result.result());
            }
        }
    }

    @Override
    public TerminalHelpHandler helpHandler() {
        return this.helpHandler;
    }

    @Override
    public void helpHandler(TerminalHelpHandler handler) {
        this.helpHandler = handler;
    }

    @Override
    public TerminalCompleteHandler completeHandler() {
        return this.completeHandler;
    }

    @Override
    public void completeHandler(TerminalCompleteHandler handler) {
        this.completeHandler = handler;
    }

    @Override
    public TerminalKeyHandler keyHandler() {
        return this.keyHandler;
    }

    /**
     * 寻找处理器
     *
     * @param input 输入
     * @return 命令处理器
     */
    protected TerminalCommandHandler findHandler(String input) {
        return TerminalManager.findHandler(this.terminalName(), input);
    }

    @Override
    public void flushCaret() {
        this.caretPosition(this.getNOP());
    }

    /**
     * 刷新光标并移动到尾部
     */
    public void flushAndMoveCaretEnd() {
        ExecutorUtil.start(() -> {
            this.flushCaret();
            this.moveCaretEnd();
        }, 50);
    }

    @Override
    public void fontSizeIncr() {
        super.fontSizeIncr();
        this.flushCaret();
    }

    @Override
    public void fontSizeDecr() {
        super.fontSizeDecr();
        this.flushCaret();
    }

    /// **
    // * 字体
    // */
    // private Font font;
    //
    //@Override
    // public void changeFont(Font font) {
    //    this.font = font;
    //    this.setFont(font);
    //}
    @Override
    public Set<String> getPrompts() {
        if (super.getPrompts() == null) {
            // 设置内容提示符
            Collection<TerminalCommandHandler<?, ?>> handlers = TerminalManager.listHandler(this.terminalName());
            Set<String> set = new HashSet<>();
            for (TerminalCommandHandler<?, ?> handler : handlers) {
                if (StringUtil.isNotBlank(handler.commandName())) {
                    set.add(handler.commandName());
                }
                if (StringUtil.isNotBlank(handler.commandSubName())) {
                    set.add(handler.commandSubName());
                }
                if (StringUtil.isNotBlank(handler.commandFullName())) {
                    set.add(handler.commandFullName());
                }
            }
            this.setPrompts(set);
        }
        return super.getPrompts();
    }

    @Override
    public int getNOP() {
        return this.NOP.get();
    }

    @Override
    public List<? extends MenuItem> getMenuItems() {
        List<MenuItem> items = new ArrayList<>();

        // 复制
        MenuItem copy = MenuItemManager.getMenuItem(I18nHelper.copy(), this::copy);
        copy.setDisable(!this.isSelectedText() || this.isDisable());
        items.add(copy);

        // 粘贴
        MenuItem paste = MenuItemManager.getMenuItem(I18nHelper.paste(), this::pasteContent);
        paste.setDisable(!this.isEditable() || this.isDisable() || !ClipboardUtil.hasString());
        items.add(paste);

        items.add(MenuItemManager.getSeparatorMenuItem());

        // 全选
        MenuItem selectAll = MenuItemManager.getMenuItem(I18nHelper.selectAll(), this::selectAll);
        selectAll.setDisable(this.isDisable());
        items.add(selectAll);

        items.add(MenuItemManager.getSeparatorMenuItem());

        // 清除
        MenuItem clear = MenuItemManager.getMenuItem(I18nHelper.clear(), this::clearAll);
        clear.setDisable(this.isDisable());
        items.add(clear);

        return items;
    }

    //@Override
    // public void initNode() {
    //    super.initNode();
    //    // 监听字体，防止被样式修改
    //    this.fontProperty().addListener((observable, oldValue, newValue) -> {
    //        System.out.println(newValue);
    //        if (this.font != null && !FontUtil.isSameFont(this.font, newValue)) {
    //            this.setFont(this.font);
    //        }
    //    });
    //}

    //@Override
    // public void setFontSize(double fontSize) {
    //    this.changeFont(FontUtil.newFontBySize(this.font, fontSize));
    //}
    //
    //@Override
    // public double getFontSize() {
    //    return this.font.getSize();
    //}
    //
    //@Override
    // public void setFontFamily(String fontFamily) {
    //    this.changeFont(FontUtil.newFontByFamily(this.font, fontFamily));
    //}
    //
    //@Override
    // public String getFontFamily() {
    //    return this.font.getFamily();
    //}
    //
    //@Override
    // public void setFontWeight(FontWeight fontWeight) {
    //    this.changeFont(FontUtil.newFontByWeight(this.font, fontWeight));
    //}
    //
    //@Override
    // public FontWeight getFontWeight() {
    //    return FontUtil.getWeight(this.font);
    //}

    @Override
    public void destroy() {
        this.caretPositionProperty().removeListener(this.caretPositionListener);
        //        this.caretPositionListener = null;
        //        if (this.keyPressedHandler != null) {
        this.removeEventFilter(KeyEvent.KEY_PRESSED, this.keyPressedHandler);
        //            this.keyPressedHandler = null;
        //        }
        //        if (this.mousePressedHandler != null) {
        this.removeEventFilter(MouseEvent.MOUSE_PRESSED, this.mousePressedHandler);
        //            this.mousePressedHandler = null;
        //        }
        super.destroy();
    }

    @Override
    public void clearAll() {
        this.clear();
        this.outputPrompt();
    }
}

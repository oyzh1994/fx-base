package cn.oyzh.fx.db.query;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.NumberUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.sql.DBSqlEditor;
import cn.oyzh.fx.plus.keyboard.KeyboardUtil;
import javafx.scene.control.IndexRange;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * SQL 查询编辑器基类，负责按键交互、注释操作与查询提示弹窗的联动
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBQueryEditor extends DBSqlEditor {

    /**
     * 获取提示弹窗
     *
     * @return 提示弹窗
     */
    protected abstract DBQueryPromptPopup<?, ?> promptPopup();

    @Override
    public void initNode() {
        this.setOnMouseReleased(e -> this.promptPopup().hide());
        this.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                this.promptPopup().hide();
            }
        });
        this.setOnKeyReleased(event -> {
            if (KeyboardUtil.isCtrlSlash(event)) {
                this.doComment();
                event.consume();
            } else {
                this.promptPopup().prompt(this, event);
            }
        });
        super.initNode();
    }

    /**
     * 执行注释
     */
    protected void doComment() {
        this.doComment("-- ");
    }

    /**
     * 执行注释
     *
     * @param flag 标志
     */
    protected void doComment(String flag) {
        try {
            // 选区
            IndexRange range = this.getSelectionRange();
            if (range == null) {
                return;
            }
            // 选区范围
            int end = range.getEnd();
            int start = range.getStart();
            // 内容
            String text = this.getText();
            // 变更标志位
            AtomicBoolean changed = new AtomicBoolean(false);
            // 修正的选区开始、结束
            int fixedStart, fixedEnd;
            // 新内容
            StringBuilder textNew = new StringBuilder();
            // 无内容
            if (StringUtil.isEmpty(text)) {
                textNew.append(flag).append(System.lineSeparator());
                changed.set(true);
                fixedStart = fixedEnd = -3;
            } else {
                // 获取选区行
                Map<Integer, String> lines = super.getSelectionLines();
                // 反注释标志位
                AtomicBoolean undoComment = new AtomicBoolean(true);
                for (String value : lines.values()) {
                    // 如果有内容不是以注释开头，则执行反注释
                    if (!value.stripLeading().startsWith(flag)) {
                        undoComment.set(false);
                        break;
                    }
                }
                fixedStart = undoComment.get() ? -3 : 3;
                fixedEnd = lines.size() * fixedStart;
                // 文字长度
                AtomicLong textLen = new AtomicLong();
                // 遍历行
                text.lines().forEach(str -> {
                    int len = str.length();
                    // 行开始
                    long lineStart = textLen.get();
                    // 行结束
                    long lineEnd = textLen.get() + len + 1;
                    // 判断边距
                    if (NumberUtil.checkBound(lineStart, lineEnd, start, end)) {
                        if (undoComment.get()) {
                            str = str.stripLeading().substring(3);
                        } else {
                            str = flag + str;
                        }
                        changed.set(true);
                    }
                    // 追加内容
                    textNew.append(str).append("\n");
                    // 追加长度
                    textLen.addAndGet(len + 1);
                });
            }
            // 判断是否变更
            if (changed.get()) {
                // 设置内容
                this.setText(textNew.substring(0, textNew.length() - 1));
                // 修正选区
                this.selectRange(start + fixedStart, end + fixedEnd);
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }

}

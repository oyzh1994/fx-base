package cn.oyzh.fx.plus.controls;

import cn.oyzh.fx.plus.util.FXUtil;
import javafx.scene.control.ListCell;

/**
 * 列表单元
 *
 * @author oyzh
 * @since 2026-12-31
 */
public class FXListCell<T> extends ListCell<T> {

    /**
     * 设置文本内容（在 JavaFX 线程中执行）
     *
     * @param text 文本内容
     */
    public void text(String text) {
        FXUtil.runWait(() -> super.setText(text));
    }
}

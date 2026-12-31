package cn.oyzh.fx.plus.adapter;

import cn.oyzh.fx.plus.tooltip.TooltipUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.event.EventTarget;
import javafx.scene.input.KeyCombination;

/**
 * 提示适配器
 *
 * @author oyzh
 * @since 2023-10-09
 */
public interface TipAdapter extends EventTarget, PropAdapter {

    /**
     * 获取提示标题
     *
     * @return 提示标题
     */
    default String getTipText() {
        String text = this.getTipTextValue();
        if (text == null) {
            return this.getProp("_tipText");
        }
        return text;
    }

    /**
     * 获取提示标题实现
     *
     * @return 提示标题
     */
    private String getTipTextValue() {
        return TooltipUtil.getTipText(this);
    }

    /**
     * 设置提示标题
     *
     * @param tipText 提示标题
     */
    default void setTipText(String tipText) {
        FXUtil.runWait(() -> {
            this.setProp("_tipText", tipText);
            if (tipText == null) {
                this.applyTipText(null);
            } else {
                KeyCombination combination = this.getTipKeyCombination();
                if (combination != null) {
                    this.applyTipText(tipText + "(" + combination + ")");
                } else {
                    this.applyTipText(tipText);
                }
            }
        });
    }

    /**
     * 设置提示标题
     *
     * @param tipText 提示标题
     */
    default void tipText(String tipText) {
        this.setTipText(tipText);
    }

    /**
     * 设置提示标题实现
     *
     * @param tipText 提示标题
     */
    private void applyTipText(String tipText) {
        FXUtil.runWait(() -> TooltipUtil.setTipText(this, tipText));
    }

    /**
     * 设置追加提示标题
     *
     * @param appendTipText 追加提示标题
     */
    @Deprecated
    default void setAppendTipText(String appendTipText) {
        String tipText = this.getTipText();
        this.applyTipText(tipText == null ? appendTipText : tipText + appendTipText);
    }

    /**
     * 获取追加提示标题（已废弃，固定返回null）
     *
     * @return 结果
     */
    @Deprecated
    default String getAppendTipText() {
        return null;
    }

    /**
     * 设置提示快捷键
     *
     * @param combination 快捷键
     */
    default void setTipKeyCombination(KeyCombination combination) {
        this.setProp("keyCombination", combination);
        String tipText = this.getTipText();
        String text = combination.toString();
        this.applyTipText(tipText == null ? text : tipText + "(" + text + ")");
    }

    /**
     * 设置提示快捷键
     *
     * @param combination 快捷键
     */
    default void tipKeyCombination(KeyCombination combination) {
        this.setTipKeyCombination(combination);
    }

    /**
     * 获取提示快捷键
     *
     * @return 提示快捷键
     */
    default KeyCombination getTipKeyCombination() {
        return this.getProp("keyCombination");
    }

}

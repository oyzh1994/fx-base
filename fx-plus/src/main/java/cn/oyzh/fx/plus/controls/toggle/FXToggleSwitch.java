package cn.oyzh.fx.plus.controls.toggle;

import atlantafx.base.controls.ToggleSwitch;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.adapter.TextAdapter;
import cn.oyzh.fx.plus.adapter.TipAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.mouse.MouseUtil;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeGroup;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.beans.value.ChangeListener;
import javafx.geometry.HorizontalDirection;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Font;

/**
 * 开关控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXToggleSwitch extends ToggleSwitch implements NodeAdapter, LayoutAdapter, NodeGroup, TextAdapter, TipAdapter, StateAdapter, FontAdapter {

    {
        NodeManager.init(this);
        // this.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
        //     // if (MouseUtil.isPrimaryButton(event) && MouseUtil.isSingleClick(event)) {
        //     //     this.setSelected(!this.isSelected());
        //     //     event.consume();
        //     // }
        //     System.out.println("-----");
        // });
        // this.selectedProperty().addListener(new ChangeListener<Boolean>() {
        //     @Override
        //     public void changed(ObservableValue<? extends Boolean> observableValue, Boolean aBoolean, Boolean t1) {
        //         System.out.println("-----1");
        //
        //     }
        // });
    }

//    /**
//     * 开启鼠标事件选中功能
//     * TODO: 临时解决方案，解决部分情况下，点击选中可能异常问题
//     */
//    public void setEnableSelectOnClick(boolean enableSelectOnClick) {
//        if (enableSelectOnClick) {
//            this.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
//                if (MouseUtil.isPrimaryButton(event) && MouseUtil.isSingleClick(event)) {
//                    this.setSelected(!this.isSelected());
//                    event.consume();
//                }
//            });
//        }
//        this.setProp("enableSelectOnClick", enableSelectOnClick);
//    }
//
//    public boolean isEnableSelectOnClick() {
//        Boolean enableSelectOnClick = this.getProp("enableSelectOnClick");
//        return enableSelectOnClick != null && enableSelectOnClick;
//    }

    /**
     * 选中时显示的文字
     */
    private String selectedText;

    /**
     * 未选中时显示的文字
     */
    private String unselectedText;

    /**
     * 获取选中文本。
     *
     * @return 选中文本
     */
    public String getSelectedText() {
        return selectedText;
    }

    /**
     * 获取未选中文本。
     *
     * @return 未选中文本
     */
    public String getUnselectedText() {
        return unselectedText;
    }

//    {
////        this.setCache(false);
//        this.setCursor(Cursor.HAND);
//        // 设置文字靠右
//        this.setLabelPosition(HorizontalDirection.RIGHT);
//        // 选中变化事件
//        this.selectedChanged((observable, oldValue, t1) -> {
//            if (t1) {
//                if (StringUtil.isNotBlank(this.selectedText)) {
//                    this.setText(this.selectedText);
//                }
//            } else {
//                if (StringUtil.isNotBlank(this.unselectedText)) {
//                    this.setText(this.unselectedText);
//                }
//            }
//        });
//    }

    /**
     * 设置选中文字
     *
     * @param selectedText 选中文字
     */
    public void setSelectedText(String selectedText) {
        FXUtil.runWait(() -> {
            this.selectedText = selectedText;
            if (this.isSelected()) {
                this.text(this.selectedText);
            }
        });
    }

    /**
     * 设置未选中文字
     *
     * @param unselectedText 未选中文字
     */
    public void setUnselectedText(String unselectedText) {
        FXUtil.runWait(() -> {
            this.unselectedText = unselectedText;
            if (!this.isSelected()) {
                this.text(this.unselectedText);
            }
        });
    }

    /**
     * 设置选中
     *
     * @param selected 选中
     */
    public void selected(boolean selected) {
        FXUtil.runWait(() -> super.setSelected(selected));
    }

    /**
     * 选中变化事件
     *
     * @param listener 监听器
     */
    public void selectedChanged(ChangeListener<Boolean> listener) {
        this.selectedProperty().addListener(listener);
//        this.selectedProperty().addListener(new WeakChangeListener<>(listener));
    }

    @Override
    public void initNode() {
        this.setPickOnBounds(true);
        this.setCursor(Cursor.HAND);
        this.setPadding(Insets.EMPTY);
        // 设置文字靠右
        this.setLabelPosition(HorizontalDirection.RIGHT);
        // 选中变化事件
        this.selectedChanged((observable, oldValue, t1) -> {
            if (t1) {
                if (StringUtil.isNotBlank(this.selectedText)) {
                    this.text(this.selectedText);
                }
            } else {
                if (StringUtil.isNotBlank(this.unselectedText)) {
                    this.text(this.unselectedText);
                }
            }
        });
        NodeAdapter.super.initNode();
    }

    @Override
    public void setTipText(String tipText) {
        FXUtil.runWait(() -> {
            TipAdapter.super.setTipText(tipText);
            if (this.getText() == null || this.getText().isEmpty()) {
                this.text(tipText);
            }
        });
    }
}

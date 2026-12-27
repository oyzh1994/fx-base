package cn.oyzh.fx.plus.controls.picker;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.adapter.TipAdapter;
import cn.oyzh.fx.plus.flex.FlexAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.util.FXColorUtil;
import javafx.scene.Cursor;
import javafx.scene.control.ColorPicker;
import javafx.scene.paint.Color;

/**
 * 颜色选择器控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXColorPicker extends ColorPicker implements FlexAdapter, TipAdapter, FontAdapter, ThemeAdapter {

    {
        NodeManager.init(this);
    }

    @Override
    public void resize(double width, double height) {
        double[] size = this.computeSize(width, height);
        super.resize(size[0], size[1]);
        this.resizeNode();
    }

    /**
     * 设置颜色
     *
     * @param color 颜色值，如 #FFFFFF
     */
    public void setColor(String color) {
        if (StringUtil.isNotEmpty(color)) {
            try {
                this.setValue(Color.valueOf(color));
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
    }

    /**
     * 获取颜色
     *
     * @return 颜色十六进制值，获取失败时返回 null
     */
    public String getColor() {
        try {
            return FXColorUtil.getColorHex(this.getValue());
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    @Override
    public void initNode() {
        FlexAdapter.super.initNode();
        this.setPickOnBounds(true);
        this.setCursor(Cursor.HAND);
//        this.setFocusTraversable(false);
    }
}

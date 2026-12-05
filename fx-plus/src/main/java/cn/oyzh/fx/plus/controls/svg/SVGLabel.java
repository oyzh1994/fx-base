package cn.oyzh.fx.plus.controls.svg;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.controls.label.FXLabel;
import cn.oyzh.fx.plus.font.FontUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;

/**
 * svg标签控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class SVGLabel extends FXLabel {

    /**
     * 构造标签对象。
     */
    public SVGLabel() {
        super("");
    }

    /**
     * 构造标签对象。
     *
     * @param text 文本
     */
    public SVGLabel(String text) {
        super(text);
    }

    /**
     * 构造标签对象。
     *
     * @param text    文本
     * @param graphic 图形
     */
    public SVGLabel(String text, SVGGlyph graphic) {
        super(text, graphic);
    }

    /**
     * 获取图标
     *
     * @return 图标
     */
    public SVGGlyph graphic() {
        return (SVGGlyph) this.getGraphic();
    }

    /**
     * 执行graphic处理
     *
     * @param graphic 参数
     */
    public void graphic(SVGGlyph graphic) {
        FXUtil.runWait(() -> this.setGraphic(graphic));
    }

    /**
     * 设置URL地址
     *
     * @param url 图标URL地址
     */
    public void setUrl(String url) {
        //if (this.graphic() == null) {
        this.graphic(new SVGGlyph(url));
        //}
    }

    /**
     * 获取URL地址
     *
     * @return URL地址，如果图形对象为空则返回null
     */
    public String getUrl() {
        if (this.graphic() != null) {
            return this.graphic().getUrl();
        }
        return null;
    }

    /**
     * 设置尺寸
     *
     * @param size 尺寸
     */
    public void setSize(double size) {
        if (this.graphic() != null) {
            this.graphic().setSize(size);
            this.syncHeight();
        }
    }

    /**
     * 获取尺寸
     *
     * @return 尺寸大小，图形对象为空时返回 0
     */
    public double getSize() {
        if (this.graphic() != null) {
            return this.graphic().getSize();
        }
        return 0.d;
    }

    /**
     * 设置尺寸
     *
     * @param size 尺寸
     */
    public void setSizeStr(String size) {
        if (this.graphic() != null) {
            this.graphic().setSizeStr(size);
            this.syncHeight();
        }
    }

    /**
     * 获取尺寸字符串
     *
     * @return 尺寸字符串，图形对象为空时返回 null
     */
    public String getSizeStr() {
        if (this.graphic() != null) {
            return this.graphic().getSizeStr();
        }
        return null;
    }

    /**
     * 获取颜色
     *
     * @return 颜色对象，如果图形为空，则返回null
     */
    public Paint getColor() {
        if (this.graphic() != null) {
            return this.graphic().getColor();
        }
        return null;
    }

    /**
     * 设置颜色
     *
     * @param color 颜色对象
     */
    public void setColor(Paint color) {
        if (this.graphic() != null) {
            this.graphic().setColor(color);
        }
    }

    @Override
    public void changeFont(Font font) {
        super.changeFont(font);
    }

    @Override
    public void initNode() {
        this.setCursor(Cursor.HAND);
        this.setPadding(Insets.EMPTY);
        this.textProperty().addListener((observable, oldValue, newValue) -> this.syncHeight());
        this.graphicProperty().addListener((observable, oldValue, newValue) -> this.syncHeight());
        this.syncHeight();
        super.initNode();
    }

    private SyncHeightType syncHeightType = SyncHeightType.AUTO;

    /**
     * 获取Sync高度类型
     *
     * @return 获取到的Sync高度类型
     */
    public SyncHeightType getSyncHeightType() {
        return syncHeightType;
    }

    /**
     * 设置Sync高度类型
     *
     * @param syncHeightType sync高度类型
     */
    public void setSyncHeightType(SyncHeightType syncHeightType) {
        this.syncHeightType = syncHeightType;
        this.syncHeight();
    }

    public enum SyncHeightType {
        AUTO,
        TEXT,
        GRAPHIC
    }

    /**
     * 同步标签高度与图标高度
     */
    private void syncHeight() {
        String text = this.getText();
        SyncHeightType type = this.getSyncHeightType();
        double height = -1;
        boolean syncText = (type == SyncHeightType.AUTO && StringUtil.isNotBlank(text)) || type == SyncHeightType.TEXT;
        if (syncText) {
            height = FontUtil.textHeight(text, this.getFont());
            this.setMinHeight(height);
            this.setPrefHeight(height);
            this.setMaxHeight(height);
        } else {
            SVGGlyph graphic = this.graphic();
            if (graphic != null) {
                height = graphic.prefHeight(-1);
            }
        }
        if (height > 0) {
            this.setMinHeight(height);
            this.setPrefHeight(height);
            this.setMaxHeight(height);
        }
    }
}

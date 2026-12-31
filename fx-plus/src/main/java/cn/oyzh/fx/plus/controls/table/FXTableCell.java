package cn.oyzh.fx.plus.controls.table;

import cn.oyzh.fx.plus.adapter.TextAdapter;
import cn.oyzh.fx.plus.node.NodeAdapter;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.TableCell;

/**
 * 表格单元格
 *
 * @author oyzh
 * @since 2024-10-12
 */
public class FXTableCell<S, T> extends TableCell<S, T> implements NodeAdapter, TextAdapter, ThemeAdapter {

    {
        NodeManager.init(this);
    }

    /**
     * 行高
     */
    protected double lineHeight;

    /**
     * 获取行高。
     *
     * @return 行高
     */
    public double getLineHeight() {
        return lineHeight;
    }

    /**
     * 设置行高。
     *
     * @param lineHeight 行高
     */
    public void setLineHeight(double lineHeight) {
        this.lineHeight = lineHeight;
    }

    /**
     * 设置图标
     *
     * @param node 节点
     */
    public void graphic(Node node) {
        FXUtil.runWait(() -> super.setGraphic(node));
    }

    /**
     * 获取表格行数据
     *
     * @return 表格行数据
     */
    public S getTableItem() {
        return this.getTableRow() == null ? null : this.getTableRow().getItem();
    }

    @Override
    protected void updateItem(T item, boolean empty) {
        if (item == getItem()) {
            return;
        }
        super.updateItem(item, empty);
        if (item == null) {
            super.setText(null);
            super.setGraphic(null);
        } else {
            if (item instanceof Node) {
                super.setText(null);
                super.setGraphic((Node) item);
            } else {
                super.setText(item.toString());
                super.setGraphic(null);
            }
            // 设置行高
            this.initLineHeight();
        }
    }

    /**
     * 初始化行高
     */
    protected void initLineHeight() {
        if (this.lineHeight > 0) {
            this.getTableRow().setMinHeight(this.lineHeight);
            this.getTableRow().setMaxHeight(this.lineHeight);
            this.getTableRow().setPrefHeight(this.lineHeight);
        }
    }

//    @Override
//    public void initNode() {
//        this.setPadding(Insets.EMPTY);
//        NodeAdapter.super.initNode();
//    }
}

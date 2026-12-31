package cn.oyzh.fx.plus.controls.list;

import cn.oyzh.common.object.Destroyable;
import cn.oyzh.fx.plus.adapter.LayoutAdapter;
import cn.oyzh.fx.plus.adapter.SelectAdapter;
import cn.oyzh.fx.plus.adapter.StateAdapter;
import cn.oyzh.fx.plus.adapter.TipAdapter;
import cn.oyzh.fx.plus.flex.FlexAdapter;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.menu.ContextMenuAdapter;
import cn.oyzh.fx.plus.menu.MenuItemAdapter;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.fx.plus.node.NodeManager;
import cn.oyzh.fx.plus.theme.ThemeAdapter;
import cn.oyzh.fx.plus.theme.ThemeStyle;
import cn.oyzh.fx.plus.util.FXUtil;
import javafx.beans.value.ChangeListener;
import javafx.scene.Cursor;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.Callback;

/**
 * 列表控件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXListView<T> extends ListView<T> implements MenuItemAdapter, ContextMenuAdapter, Destroyable, FlexAdapter, TipAdapter, StateAdapter, ThemeAdapter, LayoutAdapter, FontAdapter, SelectAdapter<T> {

    {
        NodeManager.init(this);
    }

    @Override
    public void initNode() {
//        this.setCache(false);
        this.setCursor(Cursor.HAND);
        FlexAdapter.super.initNode();
        // this.getItems().addListener((ListChangeListener<T>) c -> {
        //     if (c.next()) {
        //         c.getRemoved().forEach(NodeDestroyUtil::destroy);
        //     }
        // });
    }

    /**
     * 选中内容变化事件
     *
     * @param listener 监听器
     */
    public void selectedItemChanged(ChangeListener<T> listener) {
        this.getSelectionModel().selectedItemProperty().addListener((observableValue, t, t1) -> {
            if (!this.isIgnoreChanged()) {
                listener.changed(observableValue, t, t1);
            }
        });
    }

    /**
     * 选中指定索引项
     *
     * @param index 索引
     */
    public void selectIndex(int index) {
        this.getSelectionModel().select(index);
    }

    /**
     * 设置单元格工厂
     *
     * @param cellFactory 单元格工厂
     */
    public void cellFactory(Callback<ListView<T>, ListCell<T>> cellFactory) {
        FXUtil.runWait(() -> super.setCellFactory(cellFactory));
    }

    @Override
    public void resize(double width, double height) {
        double[] size = this.computeSize(width, height);
        super.resize(size[0], size[1]);
        this.resizeNode();
    }

    @Override
    public void changeTheme(ThemeStyle style) {
        ThemeAdapter.super.changeTheme(style);
        this.refresh();
    }

    @Override
    public void destroy() {
        NodeDestroyUtil.destroyObject(this);
    }
}

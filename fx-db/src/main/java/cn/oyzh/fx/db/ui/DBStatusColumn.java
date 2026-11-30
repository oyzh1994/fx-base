package cn.oyzh.fx.db.ui;

import cn.oyzh.fx.db.object.DBObject;
import cn.oyzh.fx.plus.controls.table.FXTableColumn;
import cn.oyzh.i18n.I18nHelper;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * 状态列，以图标形式展示数据库对象的状态
 *
 * @author oyzh
 * @since 2026-09-01
 */
public class DBStatusColumn<S extends DBObject> extends FXTableColumn<S, Object> {

    /**
     * 构造数据库状态列对象。
     */
    public DBStatusColumn() {
        this.setCellValueFactory(new PropertyValueFactory<>("status"));
        this.setMaxWidth(25);
        this.setRealWidth(25);
        this.setSortable(false);
        this.setResizable(false);
        this.setReorderable(false);
        this.text(I18nHelper.status());
    }

    @Override
    public void initNode() {
        // 仅显示图标
        this.showGraphicOnlyLater();
        super.initNode();
    }
}

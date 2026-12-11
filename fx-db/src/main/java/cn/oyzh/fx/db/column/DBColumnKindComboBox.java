package cn.oyzh.fx.db.column;

import cn.oyzh.i18n.I18nHelper;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;
import javafx.util.StringConverter;

/**
 * 数据库字段种类下拉框
 *
 * @author oyzh
 * @since 2026-11-03
 */
public class DBColumnKindComboBox extends FXComboBox<String> {

    @Override
    public void initNode() {
        this.addItem(DBColumn.KIND_NORMAL);
        this.addItem(DBColumn.KIND_GENERATED);
        this.setConverter(new StringConverter<>() {
            @Override
            public String toString(String value) {
                if (value == null) {
                    return "";
                }
                return switch (value) {
                    case DBColumn.KIND_NORMAL -> I18nHelper.normalColumn();
                    case DBColumn.KIND_GENERATED -> I18nHelper.generatedColumn();
                    default -> value;
                };
            }

            @Override
            public String fromString(String value) {
                return value;
            }
        });
        super.initNode();
    }
}

package cn.oyzh.fx.db.sql;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.editor.incubator.EditorFormatType;
import cn.oyzh.fx.editor.incubator.control.SqlEditor;

/**
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DBSqlEditor extends SqlEditor implements DBDialectObject {

    /**
     * 方言
     */
    private DBDialect dialect;

    public DBSqlEditor() {
    }

    public DBSqlEditor(DBDialect dialect) {
        this.dialect = dialect;
    }

    /**
     * 设置Dialect
     *
     * @param dialect 参数
     */
    public void setDialect(DBDialect dialect) {
        this.dialect = dialect;
    }

    /**
     * 获取Dialect
     *
     * @return 获取到的Dialect
     */
    public final DBDialect getDialect() {
        return dialect;
    }

    @Override
    public void formatting() {
        if (this.getDialect() != null && this.getFormatType() == EditorFormatType.SQL) {
            String text = this.plainText();
            String text1 = DBSqlParser.prettySql(text, this.getDialect());
            if (StringUtil.notEquals(text, text1)) {
                this.setText(text1);
            }
        } else {
            super.formatting();
        }
    }
}

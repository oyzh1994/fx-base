package cn.oyzh.fx.db.index;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;

/**
 * 数据库索引类型下拉选择框
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBIndexTypeComboBox extends FXComboBox<String> implements DBDialectObject {

    /**
     * 数据库方言
     */
    private final DBDialect dialect;

    /**
     * 构造索引类型下拉选择框
     *
     * @param dialect 数据库方言
     */
    public DBIndexTypeComboBox(DBDialect dialect) {
        this.dialect = dialect;
        switch (this.dialect) {
            // MySQL/MariaDB/OceanBase/TiDB/GreatSQL/PolarDB-X：普通、全文、空间
            case MYSQL, TDSQL, MARIADB, POLARDBX, OCEANBASE, TIDB, GREATSQL -> {
                this.addItem("NORMAL");
                this.addItem("FULLTEXT");
                this.addItem("SPATIAL");
            }
            // Dolt：普通、空间（FULLTEXT 会被静默改写为普通 BTREE 索引，不提供）
            case DOLT -> {
                this.addItem("NORMAL");
                this.addItem("SPATIAL");
            }
            // H2：普通、哈希、空间
            case H2 -> {
                this.addItem("NORMAL");
                this.addItem("HASH");
                this.addItem("SPATIAL");
            }
            // DB2/Oracle/PostgreSQL/SQLServer/SQLite/DuckDB/ClickHouse/达梦：仅普通
            default -> this.addItem("NORMAL");
        }
    }

    @Override
    public final DBDialect getDialect() {
        return dialect;
    }

//    @Override
//    public void initNode() {
//        super.initNode();
//    }
}

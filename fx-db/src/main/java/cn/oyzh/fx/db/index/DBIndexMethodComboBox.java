package cn.oyzh.fx.db.index;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;

import java.util.List;

/**
 * 数据库索引方法下拉选择框
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBIndexMethodComboBox extends FXComboBox<String> {

    /**
     * 构造索引方法下拉选择框
     */
    public DBIndexMethodComboBox() {
    }

    /**
     * 构造并初始化索引方法下拉选择框
     *
     * @param dialect 数据库方言
     */
    public DBIndexMethodComboBox(DBDialect dialect) {
        this.init(dialect);
    }

    /**
     * 初始化索引方法下拉选项
     *
     * @param dialect 数据库方言
     */
    public void init(DBDialect dialect) {
        List<String> items;
        if (dialect == null) {
            items = List.of("");
        } else {
            items = switch (dialect) {
                // MySQL/MariaDB/OceanBase/TiDB/GreatSQL/PolarDB-X：BTREE、HASH
                case MYSQL, TDSQL, MARIADB, POLARDBX, OCEANBASE, TIDB, GREATSQL -> List.of("", "BTREE", "HASH");
                // Dolt：仅 BTREE，USING HASH 会被静默改写为 BTREE
                case DOLT -> List.of("", "BTREE");
                // Oracle/DB2：BTREE、位图、函数索引
                case ORACLE, DB2 -> List.of("", "BTREE", "BITMAP", "FUNCTION");
                // PostgreSQL：BTREE、HASH、GIN、GIST、BRIN、SPGIST
                case POSTGRESQL, KINGBASE, OPENGAUSS -> List.of("", "BTREE", "HASH", "GIN", "GIST", "BRIN", "SPGIST");
                // CockroachDB：pg_am 使用内部名 prefix 表示默认有序索引，DDL 只接受 USING BTREE；GIN/GIST/HASH 等语法不支持
                case COCKROACHDB -> List.of("", "BTREE");
                // SQLServer：聚集、非聚集、列存储等
                case SQLSERVER -> List.of("", "CLUSTERED", "NONCLUSTERED", "COLUMNSTORE", "CLUSTERED COLUMNSTORE", "NONCLUSTERED COLUMNSTORE");
            case IRIS -> List.of("", "BTREE", "BITMAP");
                // CrateDB：普通索引（PLAIN）与全文索引（FULLTEXT）
                case CRATEDB -> List.of("", "PLAIN", "FULLTEXT");
                // Phoenix：全局/本地索引，可附加 ASYNC
                case PHOENIX -> List.of("", "GLOBAL", "LOCAL", "GLOBAL ASYNC", "LOCAL ASYNC");
                // 达梦：BTREE、HASH、位图、聚集、全文、空间、函数
                case DAMENG -> List.of("", "BTREE", "HASH", "BITMAP", "CLUSTER", "FULLTEXT", "SPATIAL", "FUNCTION");
                // H2/SQLite：仅 BTREE
                default -> List.of("BTREE");
            };
        }
        this.clearItems();
        this.addItems(items);
    }
}

package cn.oyzh.fx.db.foreignKey;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;

import java.util.List;

/**
 * 数据库外键删除策略（ON DELETE）下拉选择框。
 *
 * <p>按方言真实能力给出选项，与 {@link DBForeignKeyUpdatePolicyComboBox} 分开维护：
 * 多数数据库的 ON DELETE 与 ON UPDATE 支持的引用动作并不相同，例如 Oracle 只支持
 * ON DELETE CASCADE / SET NULL、DB2 只支持 ON DELETE 级联动作而 ON UPDATE 仅
 * RESTRICT / NO ACTION、MySQL 的 InnoDB 拒绝 SET DEFAULT。</p>
 *
 * <p>各方言的 ON DELETE 支持：</p>
 * <ul>
 *     <li>Oracle：CASCADE / SET NULL / NO ACTION（无 RESTRICT、无 SET DEFAULT）</li>
 *     <li>DB2：CASCADE / RESTRICT / SET NULL / NO ACTION（无 SET DEFAULT）</li>
 *     <li>SQL Server：CASCADE / SET NULL / SET DEFAULT / NO ACTION（无 RESTRICT）</li>
 *     <li>MySQL / MariaDB：CASCADE / RESTRICT / SET NULL / NO ACTION（InnoDB 拒绝 SET DEFAULT）</li>
 *     <li>PostgreSQL / SQLite / H2：CASCADE / RESTRICT / SET NULL / SET DEFAULT / NO ACTION</li>
 *     <li>达梦：实测 CASCADE / RESTRICT / SET NULL / SET DEFAULT / NO ACTION（SET DEFAULT 要求列有默认值）</li>
 * </ul>
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBForeignKeyDeletePolicyComboBox extends FXComboBox<String> implements DBDialectObject {

    private final DBDialect dialect;

    /**
     * 构造并初始化外键删除策略下拉选择框
     *
     * @param dialect 数据库方言
     */
    public DBForeignKeyDeletePolicyComboBox(DBDialect dialect) {
        this.dialect = dialect;
        this.init();
    }

    /**
     * 初始化外键删除策略下拉选项
     */
    public void init() {
        List<String> items = switch (this.getDialect()) {
            // Oracle: 无 RESTRICT、无 SET DEFAULT
            case ORACLE -> List.of("CASCADE", "NO ACTION", "SET NULL");
            // Firebird: 无 RESTRICT，支持 SET DEFAULT
            case FIREBIRD -> List.of("CASCADE", "NO ACTION", "SET NULL", "SET DEFAULT");
            // Access/Jet: 关系仅持久化级联标记，只支持 CASCADE；RESTRICT/SET NULL/SET DEFAULT
            // 驱动镜像虽可接受，但写回 .accdb/.mdb 后重连会退化为 NO ACTION，故不提供
            case ACCESS -> List.of("CASCADE", "NO ACTION");
            // SQL Server: 无 RESTRICT，支持 SET DEFAULT
            case SQLSERVER -> List.of("CASCADE", "NO ACTION", "SET NULL", "SET DEFAULT");
            // InterSystems IRIS: CASCADE, NO ACTION, SET NULL, SET DEFAULT (no RESTRICT)
            case IRIS -> List.of("CASCADE", "NO ACTION", "SET NULL", "SET DEFAULT");
            // CrateDB：不支持外键约束
            case CRATEDB -> List.of("NO ACTION");
            // Apache Derby: CASCADE, NO ACTION/RESTRICT, SET NULL (no SET DEFAULT)
            case DERBY -> List.of("CASCADE", "NO ACTION", "RESTRICT", "SET NULL");
            // DB2 / MySQL / MariaDB / OceanBase / TiDB / GreatSQL / PolarDB-X: 支持 RESTRICT，无 SET DEFAULT
            case DB2, MYSQL, TDSQL, MARIADB, POLARDBX, OCEANBASE, TIDB, GREATSQL, DOLT -> List.of("CASCADE", "NO ACTION", "RESTRICT", "SET NULL");
            // PostgreSQL / SQLite / H2 / 达梦 / openGauss: 五种动作齐全
            case POSTGRESQL, KINGBASE, OPENGAUSS, COCKROACHDB, SQLITE, H2, HSQLDB, DAMENG ->
                    List.of("CASCADE", "NO ACTION", "RESTRICT", "SET NULL", "SET DEFAULT");
            // MongoDB 等无外键概念的方言回落常规集合
            default -> List.of("CASCADE", "NO ACTION", "RESTRICT", "SET NULL");
        };
        this.clearItems();
        this.addItems(items);
    }

    @Override
    public final DBDialect getDialect() {
        return this.dialect;
    }
}

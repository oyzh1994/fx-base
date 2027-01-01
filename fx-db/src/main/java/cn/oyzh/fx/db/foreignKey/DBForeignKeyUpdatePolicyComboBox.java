package cn.oyzh.fx.db.foreignKey;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;

import java.util.List;

/**
 * 数据库外键更新策略（ON UPDATE）下拉选择框。
 *
 * <p>ON UPDATE 的级联能力在各方言间差异比 ON DELETE 更大，因此与
 * {@link DBForeignKeyDeletePolicyComboBox} 分开维护：</p>
 * <ul>
 *     <li>Oracle：根本不支持 ON UPDATE 级联，仅 NO ACTION（默认值，无对应子句），下拉只给 NO ACTION</li>
 *     <li>DB2：ON UPDATE 仅 RESTRICT / NO ACTION，不支持 CASCADE / SET NULL / SET DEFAULT</li>
 *     <li>SQL Server：CASCADE / SET NULL / SET DEFAULT / NO ACTION（无 RESTRICT）</li>
 *     <li>MySQL / MariaDB：CASCADE / RESTRICT / SET NULL / NO ACTION（InnoDB 拒绝 SET DEFAULT）</li>
 *     <li>PostgreSQL / SQLite / H2：五种动作齐全</li>
 *     <li>达梦：实测与 ON DELETE 一致，五种齐全（SET DEFAULT 要求列有默认值）</li>
 * </ul>
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class DBForeignKeyUpdatePolicyComboBox extends FXComboBox<String> implements DBDialectObject {

    private final DBDialect dialect;

    /**
     * 构造并初始化外键更新策略下拉选择框
     *
     * @param dialect 数据库方言
     */
    public DBForeignKeyUpdatePolicyComboBox(DBDialect dialect) {
        this.dialect = dialect;
        this.init();
    }

    /**
     * 初始化外键更新策略下拉选项
     */
    public void init() {
        List<String> items = switch (this.getDialect()) {
            // Oracle 不支持 ON UPDATE 级联，只留默认的 NO ACTION
            case ORACLE -> List.of("NO ACTION");
            // Firebird: ON UPDATE 支持 CASCADE / SET NULL / SET DEFAULT / NO ACTION
            case FIREBIRD -> List.of("CASCADE", "NO ACTION", "SET NULL", "SET DEFAULT");
            // Access/Jet: 关系仅持久化级联标记，只支持 CASCADE；其余动作重连后退化为 NO ACTION
            case ACCESS -> List.of("CASCADE", "NO ACTION");
            // DB2 的 ON UPDATE 仅 RESTRICT / NO ACTION
            case DB2 -> List.of("NO ACTION", "RESTRICT");
            // SQL Server: 无 RESTRICT，支持 SET DEFAULT
            case SQLSERVER -> List.of("CASCADE", "NO ACTION", "SET NULL", "SET DEFAULT");
            // InterSystems IRIS: CASCADE, NO ACTION, SET NULL, SET DEFAULT (no RESTRICT)
            case IRIS -> List.of("CASCADE", "NO ACTION", "SET NULL", "SET DEFAULT");
            // CrateDB：不支持外键约束
            case CRATEDB -> List.of("NO ACTION");
            // Apache Derby: ON UPDATE 仅支持 NO ACTION / RESTRICT
            case DERBY -> List.of("NO ACTION", "RESTRICT");
            // MySQL / MariaDB / OceanBase / TiDB / GreatSQL / PolarDB-X: 支持 RESTRICT，无 SET DEFAULT
            case MYSQL, TDSQL, MARIADB, POLARDBX, OCEANBASE, TIDB, GREATSQL, DOLT -> List.of("CASCADE", "NO ACTION", "RESTRICT", "SET NULL");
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

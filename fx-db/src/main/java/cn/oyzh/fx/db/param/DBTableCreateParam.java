package cn.oyzh.fx.db.param;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.db.check.DBCheck;
import cn.oyzh.fx.db.check.DBChecks;
import cn.oyzh.fx.db.foreignKey.DBForeignKey;
import cn.oyzh.fx.db.foreignKey.DBForeignKeys;
import cn.oyzh.fx.db.index.DBIndex;
import cn.oyzh.fx.db.index.DBIndexs;
import cn.oyzh.fx.db.DBScopeBase;
import cn.oyzh.fx.db.table.DBTable;
import cn.oyzh.fx.db.trigger.DBTrigger;
import cn.oyzh.fx.db.trigger.DBTriggers;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.column.DBColumns;

import java.util.List;

/**
 * 表创建参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBTableCreateParam<T extends DBTable> extends DBScopeBase {

    /**
     * 表
     */
    private T table;

    /**
     * 检查约束集合
     */
    private DBChecks<? extends DBCheck> checks;

    /**
     * 字段集合
     */
    private DBColumns<? extends DBColumn> columns;

    /**
     * 索引集合
     */
    private DBIndexs<? extends DBIndex> indexes;

    /**
     * 触发器集合
     */
    private DBTriggers<? extends DBTrigger> triggers;

    /**
     * 外键集合
     */
    private DBForeignKeys<? extends DBForeignKey> foreignKeys;

    /**
     * 构造DBTableCreateParam实例
     *
     * @param table 表
     */
    public DBTableCreateParam(T table) {
        super(table.getDbName(), table.getSchema());
        this.table=table;
    }

    /**
     * 获取库名称
     *
     * @return 库名称
     */
    public String dbName() {
        return this.table.getDbName();
    }

    /**
     * 获取模式名称
     *
     * @return 模式名称
     */
    public String schema() {
        return this.getSchema();
    }

    /**
     * 获取表名称
     *
     * @return 表名称
     */
    public String tableName() {
        return this.table.getName();
    }

    /**
     * 设置表名称
     *
     * @param tableName 表名称
     */
    public void setTableName(String tableName) {
        this.table.setName(tableName);
    }

    /**
     * 是否包含字段
     *
     * @return 结果
     */
    public boolean hasColumns() {
        return CollectionUtil.isNotEmpty(this.columns);
    }

    /**
     * 获取主键字段列表
     *
     * @return 主键字段列表
     */
    public List<? extends DBColumn> primaryKeys() {
        return this.columns.primaryKeys();
    }

    /**
     * 是否包含索引
     *
     * @return 结果
     */
    public boolean hasIndex() {
        return CollectionUtil.isNotEmpty(this.indexes);
    }

    /**
     * 是否包含外键
     *
     * @return 结果
     */
    public boolean hasForeignKey() {
        return CollectionUtil.isNotEmpty(this.foreignKeys);
    }

    /**
     * 是否包含检查约束
     *
     * @return 结果
     */
    public boolean hasCheck() {
        return CollectionUtil.isNotEmpty(this.checks);
    }

    /**
     * 是否包含触发器
     *
     * @return 结果
     */
    public boolean hasTrigger() {
        return CollectionUtil.isNotEmpty(this.triggers);
    }

    /**
     * 获取表
     *
     * @return 表
     */
    public T getTable() {
        return this.table;
    }

    /**
     * 设置表
     *
     * @param table 表
     */
    public void setTable(T table) {
        this.table = table;
    }

    /**
     * 获取检查约束集合
     *
     * @return 检查约束集合
     */
    public DBChecks<? extends DBCheck> getChecks() {
        return this.checks;
    }

    /**
     * 设置检查约束集合
     *
     * @param checks 检查约束集合
     */
    public void setChecks(DBChecks<? extends DBCheck> checks) {
        this.checks = checks;
    }

    /**
     * 获取字段集合
     *
     * @return 字段集合
     */
    public DBColumns<? extends DBColumn> getColumns() {
        return this.columns;
    }

    /**
     * 设置字段集合
     *
     * @param columns 字段集合
     */
    public void setColumns(DBColumns<? extends DBColumn> columns) {
        this.columns = columns;
    }

    /**
     * 获取索引集合
     *
     * @return 索引集合
     */
    public DBIndexs<? extends DBIndex> getIndexes() {
        return this.indexes;
    }

    /**
     * 设置索引集合
     *
     * @param indexes 索引集合
     */
    public void setIndexes(DBIndexs<? extends DBIndex> indexes) {
        this.indexes = indexes;
    }

    /**
     * 获取触发器集合
     *
     * @return 触发器集合
     */
    public DBTriggers<? extends DBTrigger> getTriggers() {
        return this.triggers;
    }

    /**
     * 设置触发器集合
     *
     * @param triggers 触发器集合
     */
    public void setTriggers(DBTriggers<? extends DBTrigger> triggers) {
        this.triggers = triggers;
    }

    /**
     * 获取外键集合
     *
     * @return 外键集合
     */
    public DBForeignKeys<? extends DBForeignKey> getForeignKeys() {
        return this.foreignKeys;
    }

    /**
     * 设置外键集合
     *
     * @param foreignKeys 外键集合
     */
    public void setForeignKeys(DBForeignKeys<? extends DBForeignKey> foreignKeys) {
        this.foreignKeys = foreignKeys;
    }

    /**
     * 是否支持IDENTITY，默认支持
     */
    private boolean identitySupported = true;

    /**
     * 设置IdentitySupported
     *
     * @param identitySupported identitySupported
     */
    public void setIdentitySupported(boolean identitySupported) {
        this.identitySupported = identitySupported;
    }

    /**
     * 判断是否为IdentitySupported
     *
     * @return 是否满足条件
     */
    public boolean isIdentitySupported() {
        return identitySupported;
    }
}

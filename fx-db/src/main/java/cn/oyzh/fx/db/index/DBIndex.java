package cn.oyzh.fx.db.index;

import java.util.Locale;

import cn.oyzh.common.util.BooleanUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBTableNameObject;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 数据库索引通用接口
 * <p>
 * 各数据库的索引模型实现此接口后，即可复用同一套索引树节点与索引设计页面。
 * 索引类型、访问方式、唯一性联动规则与创建定义统一在此维护；
 * H2、SQLite 的唯一性由创建定义 SQL 动态解析，由对应实现覆盖。
 *
 * @author oyzh
 * @since 2026-11-28
 */
public interface DBIndex extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject, DBTableNameObject {

    /**
     * 普通索引类型。
     */
    String TYPE_NORMAL = "NORMAL";

    /**
     * 唯一索引类型。
     */
    String TYPE_UNIQUE = "UNIQUE";

    /**
     * 获取唯一标识。
     *
     * @return 唯一标识
     */
    default Boolean getUnique() {
        return this.getDataBoolean("unique");
    }

    /**
     * 是否唯一索引。
     *
     * <p>唯一标识为真或索引类型为 UNIQUE 时视为唯一索引。</p>
     *
     * @return 结果
     */
    default boolean isUnique() {
        return BooleanUtil.isTrue(this.getUnique())
                || StringUtil.equalsIgnoreCase(this.getType(), TYPE_UNIQUE);
    }

    /**
     * 设置是否唯一索引。
     *
     * @param unique 是否唯一
     */
    default void setUnique(boolean unique) {
        if (StringUtil.equalsIgnoreCase(this.getType(), TYPE_UNIQUE)) {
            this.setType(TYPE_NORMAL);
        }
        DBObjectUtil.setBoolean(this, "unique", unique);
    }

    /**
     * 获取唯一标识属性。
     *
     * @return 唯一标识属性
     */
    default SimpleBooleanProperty uniqueProperty() {
        return DBObjectUtil.booleanProperty(this, "unique");
    }

    /**
     * 获取唯一标识原始值。
     *
     * @return 原始唯一标识
     */
    default Boolean originalUnique() {
        return this.getOriginalDataBoolean("unique");
    }

    /**
     * 唯一标识是否变更。
     *
     * @return 变更结果
     */
    default boolean isUniqueChanged() {
        return this.checkOriginalData("unique", this.getUnique());
    }

    /**
     * 获取索引类型。
     *
     * @return 索引类型
     */
    default String getType() {
        return this.getDataString("type");
    }

    /**
     * 设置索引类型。
     *
     * <p>类型为 UNIQUE 时统一归一为普通索引并置唯一标识，避免出现双重唯一来源。</p>
     *
     * @param type 索引类型
     */
    default void setType(String type) {
        type = StringUtil.trim(type);
        if (StringUtil.equalsIgnoreCase(type, TYPE_UNIQUE)) {
            DBObjectUtil.setBoolean(this, "unique", true);
            type = TYPE_NORMAL;
        }
        DBObjectUtil.setString(this, "type", type);
    }

    /**
     * 获取索引类型属性。
     *
     * @return 索引类型属性
     */
    default SimpleStringProperty typeProperty() {
        return DBObjectUtil.stringProperty(this, "type");
    }

    /**
     * 获取索引类型原始值。
     *
     * @return 原始索引类型
     */
    default String originalType() {
        return this.getOriginalDataString("type");
    }

    /**
     * 索引类型是否变更。
     *
     * @return 变更结果
     */
    default boolean isTypeChanged() {
        return this.checkOriginalData("type", this.getType());
    }

    /**
     * 获取用于 SQL 生成类型名称。
     *
     * @return 类型名称，普通或唯一索引返回 {@code null}
     */
    default String typeName() {
        if (this.getType() == null
                || StringUtil.equalsIgnoreCase(this.getType(), TYPE_NORMAL)
                || StringUtil.equalsIgnoreCase(this.getType(), TYPE_UNIQUE)) {
            return null;
        }
        return this.getType().toUpperCase(Locale.ROOT);
    }

    /**
     * 获取访问方式。
     *
     * @return 访问方式
     */
    default String getMethod() {
        return this.getDataString("method");
    }

    /**
     * 设置访问方式。
     *
     * @param method 访问方式
     */
    default void setMethod(String method) {
        this.putData("method", method);
    }

    /**
     * 获取访问方式原始值。
     *
     * @return 原始访问方式
     */
    default String originalMethod() {
        return this.getOriginalDataString("method");
    }

    /**
     * 访问方式是否变更。
     *
     * @return 变更结果
     */
    default boolean isMethodChanged() {
        return this.checkOriginalData("method", this.getMethod());
    }

    /**
     * 获取用于 SQL 生成的访问方式名称。
     *
     * @return 访问方式名称，为空时返回 {@code null}
     */
    default String methodName() {
        return StringUtil.emptyToNull(this.getMethod());
    }

    /**
     * 获取索引顺序。
     *
     * @return 索引顺序
     */
    default int getSeqIndex() {
        Integer seqIndex = this.getDataInteger("seqIndex");
        return seqIndex == null ? 0 : seqIndex;
    }

    /**
     * 设置索引顺序。
     *
     * @param seqIndex 索引顺序
     */
    default void setSeqIndex(int seqIndex) {
        this.putData("seqIndex", seqIndex);
    }

    /**
     * 索引顺序是否变更。
     *
     * @return 变更结果
     */
    default boolean isSeqIndexChanged() {
        return this.checkOriginalData("seqIndex", this.getSeqIndex());
    }

    /*
     * 字段列表
     */

    /**
     * 获取字段列表。
     *
     * @return 字段列表，未设置时返回 {@code null}
     */
    @SuppressWarnings("unchecked")
    default List<DBIndexColumn> getColumns() {
        Object columns = this.getData("columns");
        return columns instanceof List<?> list ? (List<DBIndexColumn>) list : null;
    }

    /**
     * 设置字段列表。
     *
     * @param columns 字段列表
     */
    default void setColumns(List<DBIndexColumn> columns) {
        this.currentData().put("columns", columns);
        this.putOriginalData("columns", columns == null ? null : new ArrayList<>(columns));
        this.setChangedFlag("columns", !Objects.equals(this.getOriginalData("columns"), columns));
    }

    /**
     * 获取可写的字段列表，不存在时创建空列表。
     *
     * @return 字段列表
     */
    default List<DBIndexColumn> columns() {
        List<DBIndexColumn> columns = this.getColumns();
        if (columns == null) {
            columns = new ArrayList<>();
            this.currentData().put("columns", columns);
        }
        return columns;
    }

    /**
     * 是否包含字段。
     *
     * @return 结果
     */
    default boolean hasColumns() {
        List<DBIndexColumn> columns = this.getColumns();
        return columns != null && !columns.isEmpty();
    }

    /**
     * 添加字段。
     *
     * @param column 字段名
     */
    default void addColumn(String column) {
        this.addColumn(column, null);
    }

    /**
     * 添加带子部分的字段。
     *
     * @param column  字段名
     * @param subPart 子部分
     */
    default void addColumn(String column, Integer subPart) {
        this.columns().add(new DBIndexColumn(column, subPart));
        this.refreshChangedFlag("columns", this.getColumns());
    }

    /**
     * 移除字段。
     *
     * @param column 字段名
     */
    default void removeColumn(String column) {
        List<DBIndexColumn> columns = this.getColumns();
        if (columns == null) {
            return;
        }
        columns.removeIf(item -> item != null && StringUtil.equals(item.getColumnName(), column));
        this.refreshChangedFlag("columns", columns);
    }

    /**
     * 获取字段列表原始值。
     *
     * @return 原始字段列表
     */
    @SuppressWarnings("unchecked")
    default List<DBIndexColumn> originalColumns() {
        Object columns = this.getOriginalData("columns");
        return columns instanceof List<?> list ? (List<DBIndexColumn>) list : null;
    }

    /**
     * 设置字段列表原始值。
     *
     * @param columns 原始字段列表
     */
    default void setOriginalColumns(List<DBIndexColumn> columns) {
        this.originalData().put("columns", columns == null ? null : new ArrayList<>(columns));
    }

    /**
     * 字段列表是否变更。
     *
     * @return 变更结果
     */
    default boolean isColumnsChanged() {
        return this.checkOriginalData("columns", this.getColumns());
    }

    /*
     * 注释
     */

    /**
     * 获取注释。
     *
     * @return 注释
     */
    default String getComment() {
        return this.getDataString("comment");
    }

    /**
     * 设置注释。
     *
     * @param comment 注释
     */
    default void setComment(String comment) {
        this.putData("comment", comment);
    }

    /**
     * 获取注释原始值。
     *
     * @return 原始注释
     */
    default String originalComment() {
        return this.getOriginalDataString("comment");
    }

    /**
     * 注释是否变更。
     *
     * @return 变更结果
     */
    default boolean isCommentChanged() {
        return this.checkOriginalData("comment", this.getComment());
    }

    /*
     * 创建定义
     */

    /**
     * 获取索引定义语句。
     *
     * @return 索引定义语句，无定义语句的数据库返回 {@code null}
     */
    default String getDefinition() {
        return this.getDataString("definition");
    }

    /**
     * 设置索引定义语句。
     *
     * @param definition 索引定义语句
     */
    default void setDefinition(String definition) {
        DBObjectUtil.setString(this, "definition", definition);
    }

    /**
     * 获取索引定义语句属性。
     *
     * @return 索引定义语句属性
     */
    default SimpleStringProperty definitionProperty() {
        return DBObjectUtil.stringProperty(this, "definition");
    }

    /**
     * 获取索引定义语句原始值。
     *
     * @return 原始索引定义语句
     */
    default String getOriginalDefinition() {
        return this.getOriginalDataString("definition");
    }

    /**
     * 设置索引定义语句原始值。
     *
     * @param originalDefinition 原始索引定义语句
     */
    default void setOriginalDefinition(String originalDefinition) {
        this.originalData().put("definition", originalDefinition);
    }

    /**
     * 索引定义语句是否变更。
     *
     * @return 变更结果
     */
    default boolean isDefinitionChanged() {
        return this.checkOriginalData("definition", this.getDefinition());
    }

    /**
     * 获取创建定义。
     *
     * @return 创建定义
     */
    default String getCreateDefinition() {
        return this.getDataString("createDefinition");
    }

    /**
     * 设置创建定义。
     *
     * @param createDefinition 创建定义
     */
    default void setCreateDefinition(String createDefinition) {
        this.putData("createDefinition", createDefinition);
    }

    /**
     * 获取创建定义原始值。
     *
     * @return 原始创建定义
     */
    default String originalCreateDefinition() {
        return this.getOriginalDataString("createDefinition");
    }

    /**
     * 创建定义是否变更。
     *
     * @return 变更结果
     */
    default boolean isCreateDefinitionChanged() {
        return this.checkOriginalData("createDefinition", this.getCreateDefinition());
    }

    /**
     * 索引定义或名称是否变更。
     *
     * @return 变更结果
     */
    default boolean isChangedDefinition() {
        return this.isDefinitionChanged() || this.isNameChanged();
    }

    /**
     * 获取索引条件（部分索引 WHERE 表达式）。
     *
     * @return 索引条件
     */
    default String getWhere() {
        return this.getDataString("where");
    }

    /**
     * 设置索引条件（部分索引 WHERE 表达式）。
     *
     * @param where 索引条件
     */
    default void setWhere(String where) {
        this.putData("where", where);
    }

    /**
     * 获取索引条件原始值。
     *
     * @return 原始索引条件
     */
    default String originalWhere() {
        return this.getOriginalDataString("where");
    }

    /**
     * 索引条件是否变更。
     *
     * @return 变更结果
     */
    default boolean isWhereChanged() {
        return this.checkOriginalData("where", this.getWhere());
    }

    /*
     * 聚合状态和复制
     */

    /**
     * 是否无效。
     *
     * <p>名称、索引类型与字段列表均为必填项；H2、SQLite 等由创建定义语句
     * 表达索引结构的数据库由对应实现覆盖。</p>
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName())
                || StringUtil.isBlank(this.getType())
                || !this.hasColumns();
    }

    /**
     * 方言是否支持索引条件（部分索引）。
     *
     * @return 支持时返回 true
     */
    default boolean supportIndexWhere() {
        return this.getDialect() == DBDialect.POSTGRESQL || this.getDialect() == DBDialect.KINGBASE || this.getDialect() == DBDialect.OPENGAUSS || this.getDialect() == DBDialect.COCKROACHDB || this.getDialect() == DBDialect.SQLITE;
    }

    /**
     * 将另一索引的公共当前值复制到当前索引。
     *
     * @param index 源索引，允许为 {@code null}
     */
    default void copyIndex(DBIndex index) {
        if (index == null) {
            return;
        }
        this.setName(index.getName());
        this.setWhere(index.getWhere());
        this.setSchema(index.getSchema());
        this.setDbName(index.getDbName());
        this.setTableName(index.getTableName());
        this.setType(index.getType());
        this.setUnique(index.isUnique());
        this.setMethod(index.getMethod());
        this.setComment(index.getComment());
        this.setSeqIndex(index.getSeqIndex());
        this.setDefinition(index.getDefinition());
        this.setCreateDefinition(index.getCreateDefinition());
        List<DBIndexColumn> columns = index.getColumns();
        this.setColumns(columns == null ? null : new ArrayList<>(columns));
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setWhere(this.getWhere());
        this.setSchema(this.getSchema());
        this.setDbName(this.getDbName());
        this.setType(this.getType());
        this.setMethod(this.getMethod());
        this.setComment(this.getComment());
        this.setUnique(this.isUnique());
        this.setTableName(this.getTableName());
        this.setSeqIndex(this.getSeqIndex());
        this.setDefinition(this.getDefinition());
        this.setCreateDefinition(this.getCreateDefinition());
        this.setColumns(this.getColumns());
    }
}

package cn.oyzh.fx.db.query;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.column.DBColumns;
import cn.oyzh.fx.db.record.DBRecord;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库查询执行结果基类。
 * <p>
 * 统一查询结果的读取、来源恢复、元数据补齐和记录构造流程。数据库差异通过字段解析、
 * 值读取、元数据补齐、值规整和记录构造等钩子实现。
 *
 * @param <X> 字段类型
 * @param <C> 字段列表类型
 * @param <R> 记录类型
 * @author oyzh
 * @since 2026-11-30
 */
public abstract class DBExecuteResult<
        X extends DBColumn,
        C extends DBColumns<X>,
        R extends DBRecord> extends DBQueryResult {

    /**
     * 解析字段列表
     *
     * @param resultSet 结果集
     * @return 字段列表
     * @throws Exception 异常
     */
    protected abstract C parseColumns(ResultSet resultSet) throws Exception;

    /**
     * 构造记录
     *
     * @param columns  字段列表
     * @param readonly 是否只读
     * @return 记录
     */
    protected abstract R createRecord(C columns, boolean readonly);

    /**
     * 读取字段值
     *
     * @param resultSet 结果集
     * @param column    字段
     * @param index     索引
     * @return 字段值
     * @throws Exception 异常
     */
    protected Object readValue(ResultSet resultSet, X column, int index) throws Exception {
        return resultSet.getObject(index);
    }

    /**
     * 解析结果集来源
     *
     * @param metaData 结果集元数据
     * @return 来源
     * @throws Exception 异常
     */
    protected DBQuerySource readSource(ResultSetMetaData metaData) throws Exception {
        if (metaData.getColumnCount() == 0) {
            return new DBQuerySource(null, null);
        }
        return new DBQuerySource(metaData.getSchemaName(1), metaData.getTableName(1));
    }

    /**
     * 补齐字段元数据
     *
     * @param connection 连接
     * @param schema     模式或数据库
     * @param tableName  表
     * @throws Exception 异常
     */
    protected void enrichColumnMetadata(Connection connection, String schema,
                                        String tableName) throws Exception {
    }

    /**
     * 规整字段值
     *
     * @param connection 连接
     * @param column     字段
     * @param value      值
     * @return 规整后的值
     * @throws Exception 异常
     */
    protected Object normalizeValue(Connection connection, X column, Object value) throws Exception {
        return value;
    }

    /**
     * 是否准备结果元数据
     *
     * @return 结果
     */
    protected boolean prepareMetadata() {
        return true;
    }

    /**
     * 是否规整字段值
     *
     * @return 结果
     */
    protected boolean standardizeValues() {
        return true;
    }

    @Override
    public final void parseResult(ResultSet resultSet, Connection connection,
                                  boolean readonly) throws Exception {
        this.readonly = readonly;
        C columns = this.parseColumns(resultSet);
        this.columns = columns;
        this.records = new ArrayList<>();
        ResultSetMetaData metaData = resultSet.getMetaData();
        DBQuerySource source = this.readSource(metaData);
        List<Object[]> rows = new ArrayList<>();
        while (resultSet.next()) {
            Object[] row = new Object[columns.size()];
            for (int index = 0; index < columns.size(); index++) {
                row[index] = this.readValue(resultSet, columns.get(index), index + 1);
            }
            rows.add(row);
        }
        if (this.prepareMetadata()) {
            String schema = source.schema();
            String tableName = source.name();
            if (StringUtil.isBlank(tableName)) {
                DBQuerySource resolved = this.resolveSourceName(this.content, schema);
                if (resolved != null) {
                    schema = resolved.schema();
                    tableName = resolved.name();
                }
            }
            if (StringUtil.isBlank(schema)) {
                schema = this.currentSchema(connection);
            }
            this.fillColumnSource(schema, tableName);
            this.enrichColumnMetadata(connection, schema, tableName);
            this.initPrimaryKeys(connection, schema, tableName);
        }
        boolean standardize = this.standardizeValues();
        for (Object[] row : rows) {
            R record = this.createRecord(columns, readonly);
            for (int index = 0; index < columns.size(); index++) {
                X column = columns.get(index);
                Object value = standardize
                        ? this.normalizeValue(connection, column, row[index]) : row[index];
                record.putValue(column, value);
            }
            this.addRecord(record);
        }
    }
}

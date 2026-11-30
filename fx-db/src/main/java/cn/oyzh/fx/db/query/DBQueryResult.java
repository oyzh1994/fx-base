package cn.oyzh.fx.db.query;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.column.DBColumn;
import cn.oyzh.fx.db.column.DBColumns;
import cn.oyzh.fx.db.record.DBRecord;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Collections;
import java.util.List;

/**
 * 查询结果基类，封装查询内容、耗时、变更数量与执行状态等信息
 *
 * @author oyzh
 * @since 2026-09-02
 */
public abstract class DBQueryResult {

    /**
     * 内容
     */
    protected String content;

    /**
     * 耗时，纳秒
     */
    protected long used;

    /**
     * 消息
     */
    protected String msg;

    /**
     * 变更总数
     */
    protected long updateCount;

    /**
     * 是否成功
     */
    protected boolean success;

    /**
     * 获取数量
     *
     * @return 结果
     */
    public int getCount() {
        return this.records == null ? 0 : this.records.size();
    }

    /**
     * 是否有结果
     *
     * @return 结果
     */
    public boolean hasResult() {
        return this.updateCount <= 0 && this.getCount() > 0;
    }

    /**
     * 解析结果
     *
     * @param resultSet  结果集
     * @param connection 连接
     * @throws Exception 异常
     */
    public void parseResult(ResultSet resultSet, Connection connection) throws Exception {
        this.parseResult(resultSet, connection, true);
    }

    /**
     * 解析结果
     *
     * @param resultSet  结果集
     * @param connection 连接
     * @param readonly   只读模式
     * @throws Exception 异常
     */
    public abstract void parseResult(ResultSet resultSet, Connection connection, boolean readonly) throws Exception;

    /**
     * 获取耗时
     *
     * @return 耗时，毫秒
     */
    public long getUsedMs() {
        return this.used / 1_000_000L;
    }

    /**
     * 获取内容。
     *
     * @return 内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置内容。
     *
     * @param content 内容
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取已用。
     *
     * @return 已用
     */
    public long getUsed() {
        return used;
    }

    /**
     * 设置已用。
     *
     * @param used 已用
     */
    public void setUsed(long used) {
        this.used = used;
    }

    /**
     * 获取消息。
     *
     * @return 消息
     */
    public String getMsg() {
        return msg;
    }

    /**
     * 设置消息。
     *
     * @param msg 消息
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }

    /**
     * 获取更新数量。
     *
     * @return 更新数量
     */
    public long getUpdateCount() {
        return updateCount;
    }

    /**
     * 设置更新数量。
     *
     * @param updateCount 更新数量
     */
    public void setUpdateCount(long updateCount) {
        this.updateCount = updateCount;
    }

    /**
     * 是否成功。
     *
     * @return 成功
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 设置成功。
     *
     * @param success 成功
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * 字段列表
     */
    protected DBColumns<? extends DBColumn> columns;

    /**
     * 获取字段列表
     *
     * @return 结果
     */
    public <T extends DBColumn> List<T> getColumns() {
        return (List<T>) List.copyOf(columns);
    }

    /**
     * 设置字段列表
     */
    public void setColumns(DBColumns<? extends DBColumn> columns) {
        this.columns = columns;
    }

    /**
     * 记录列表
     */
    protected List<? extends DBRecord> records;

    /**
     * 获取记录
     *
     * @return 结果
     */
    public <T extends DBRecord> List<T> getRecords() {
        return (List<T>) records;
    }

    /**
     * 设置记录列表
     */
    public void setRecords(List<? extends DBRecord> records) {
        this.records = records;
    }

    public void addRecord(DBRecord record) {
        List l = this.getRecords();
        l.add(record);
    }

    /**
     * 获取数据库名
     *
     * @return 数据库名
     */
    public String schema() {
        if (this.columns != null) {
            for (DBColumn column : this.columns) {
                return column.getSchema();
            }
        }
        return null;
    }

    /**
     * 获取表名
     *
     * @return 表名
     */
    public String tableName() {
        if (this.columns != null) {
            for (DBColumn column : this.columns) {
                return column.getTableName();
            }
        }
        return null;
    }

    /**
     * 获取主键字段
     *
     * @return 主键字段
     */
    public <T extends DBColumn> T getPrimaryKey() {
        if (this.columns != null) {
            for (DBColumn column : this.columns) {
                if (column.isPrimaryKey() && column.isAutoIncrement()) {
                    return (T) column;
                }
            }
            for (DBColumn column : this.columns) {
                if (column.isPrimaryKey()) {
                    return (T) column;
                }
            }
            for (DBColumn column : this.columns) {
                if (column.isAutoIncrement()) {
                    return (T) column;
                }
            }
        }
        return null;
    }

    /**
     * 是否可更新
     *
     * @return 是否可更新
     */
    public boolean isUpdatable() {
        return this.getPrimaryKey() != null;
    }

    /**
     * 获取字段列表
     *
     * @return 字段列表
     */
    public <T extends DBColumn> List<T> columnList() {
        if (this.columns == null) {
            return Collections.emptyList();
        }
        return (List<T>) List.copyOf(this.columns);
    }

    /**
     * 回填字段所属模式
     * Db2表达式、聚合等结果的元数据通常不返回模式，使用执行SQL时的当前模式补充
     *
     * @param schema 模式名称
     */
    public void fillSchema(String schema) {
        if (StringUtil.isBlank(schema) || this.columns == null) {
            return;
        }
        for (DBColumn column : this.getColumns()) {
            column.setSchema(schema);
        }
    }

    /**
     * 获取数据库名称
     *
     * @return 数据库名称
     */
    public String dbName() {
        if (this.columns != null) {
            for (DBColumn column : this.columns) {
                return column.getDbName();
            }
        }
        return null;
    }
}

package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;
import cn.oyzh.fx.db.data.DataBatchInsertable;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据库数据传输处理器抽象基类，负责在来源与目标作用域之间传输数据。
 * 库型数据库使用 dbName（sourceDatabase/targetDatabase），模式型数据库使用 schema（sourceSchema/targetSchema）。
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DBDataTransportHandler<D> extends DataTransportHandler implements DataBatchInsertable<D> {

    /**
     * 来源库名称，库型数据库（MySQL、MariaDB、MongoDB、SQLite、H2 等）使用；
     * 模式型数据库（PostgreSQL、Oracle、DB2、SQL Server、达梦等）使用 {@link #sourceSchema}
     */
    protected String sourceDatabase;

    /**
     * 目标库名称，库型数据库（MySQL、MariaDB、MongoDB、SQLite、H2 等）使用；
     * 模式型数据库（PostgreSQL、Oracle、DB2、SQL Server、达梦等）使用 {@link #targetSchema}
     */
    protected String targetDatabase;

    /**
     * 来源模式名称，模式型数据库使用
     */
    protected String sourceSchema;

    /**
     * 目标模式名称，模式型数据库使用
     */
    protected String targetSchema;

    /**
     * 插入限制，insertLimit/batchLimit=连接数，mysql默认是151，尽量不要超过连接数
     */
    protected int insertLimit = 5000;

    /**
     * 查询限制，selectLimit/batchLimit=连接数，mysql默认是151，尽量不要超过连接数
     */
    protected int selectLimit = 5000;

    /**
     * 批量限制
     */
    protected int batchLimit = 50;

    /**
     * 插入集合
     */
    protected List<D> insertList;

    /**
     * 数据类型
     * 0 数据和结构
     * 1 仅结构
     */
    protected int dataType;

    /**
     * 获取数据类型
     *
     * @return 获取到的数据类型
     */
    public int getDataType() {
        return dataType;
    }

    /**
     * 设置数据类型
     *
     * @param dataType 数据类型
     */
    public void setDataType(int dataType) {
        this.dataType = dataType;
    }

    @Override
    public List<D> getInsertList() {
        if (this.insertList == null) {
            this.insertList = new ArrayList<>();
        }
        return this.insertList;
    }

    /**
     * 构造数据库数据传输处理器
     *
     * @param dialect 数据库方言
     */
    public DBDataTransportHandler(DBDialect dialect) {
        super(dialect);
    }

    /**
     * 获取源数据库。
     *
     * @return 源数据库
     */
    public String getSourceDatabase() {
        return sourceDatabase;
    }

    /**
     * 设置源数据库。
     *
     * @param sourceDatabase 源数据库
     */
    public void setSourceDatabase(String sourceDatabase) {
        this.sourceDatabase = sourceDatabase;
    }

    /**
     * 获取目标数据库。
     *
     * @return 目标数据库
     */
    public String getTargetDatabase() {
        return targetDatabase;
    }

    /**
     * 设置目标数据库。
     *
     * @param targetDatabase 目标数据库
     */
    public void setTargetDatabase(String targetDatabase) {
        this.targetDatabase = targetDatabase;
    }

    /**
     * 获取来源模式。
     *
     * @return 来源模式
     */
    public String getSourceSchema() {
        return sourceSchema;
    }

    /**
     * 设置来源模式。
     *
     * @param sourceSchema 来源模式
     */
    public void setSourceSchema(String sourceSchema) {
        this.sourceSchema = sourceSchema;
    }

    /**
     * 获取目标模式。
     *
     * @return 目标模式
     */
    public String getTargetSchema() {
        return targetSchema;
    }

    /**
     * 设置目标模式。
     *
     * @param targetSchema 目标模式
     */
    public void setTargetSchema(String targetSchema) {
        this.targetSchema = targetSchema;
    }

    /**
     * 获取选取限制。
     *
     * @return 选取限制
     */
    public int getSelectLimit() {
        return selectLimit;
    }

    /**
     * 设置选取限制。
     *
     * @param selectLimit 查询限制
     */
    public void setSelectLimit(int selectLimit) {
        this.selectLimit = selectLimit;
    }

    @Override
    public int getInsertLimit() {
        return insertLimit;
    }

    /**
     * 设置插入限制。
     *
     * @param insertLimit 插入限制
     */
    public void setInsertLimit(int insertLimit) {
        this.insertLimit = insertLimit;
    }

    @Override
    public int getBatchLimit() {
        return batchLimit;
    }

    /**
     * 设置批量限制。
     *
     * @param batchLimit 批量限制
     */
    public void setBatchLimit(int batchLimit) {
        this.batchLimit = batchLimit;
    }

}


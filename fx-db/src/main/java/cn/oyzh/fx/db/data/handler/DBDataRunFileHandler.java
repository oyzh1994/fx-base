package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;

import cn.oyzh.fx.db.data.DataBatchInsertable;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库文件运行处理器抽象基类，负责执行 SQL 文件等
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DBDataRunFileHandler<D> extends DataRunFileHandler implements DataBatchInsertable<D> {

    /**
     * 构造数据处理器
     *
     * @param dialect 数据库方言
     */
    public DBDataRunFileHandler(DBDialect dialect) {
        super(dialect);
    }

    /**
     * 文件
     */
    protected File file;

    /**
     * 插入限制，insertLimit/batchLimit=连接数，mysql默认是151，尽量不要超过连接数
     */
    protected int insertLimit = 5000;

    /**
     * 批量限制
     */
    protected int batchLimit = 50;

    /**
     * 设置文件
     *
     * @param file sql文件
     * @return 当前对象
     */
    public DBDataRunFileHandler<D> file(File file) {
        this.file = file;
        return this;
    }

    /**
     * 插入集合
     */
    protected List<D> insertList;

    @Override
    public List<D> getInsertList() {
        if (this.insertList == null) {
            this.insertList = new ArrayList<>();
        }
        return this.insertList;
    }

    /**
     * 获取文件。
     *
     * @return 文件
     */
    public File getFile() {
        return file;
    }

    /**
     * 设置文件。
     *
     * @param file 文件
     */
    public void setFile(File file) {
        this.file = file;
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

}


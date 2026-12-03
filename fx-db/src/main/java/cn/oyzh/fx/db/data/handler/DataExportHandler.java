package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;

/**
 * 数据导出处理器抽象基类，定义导出执行入口
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DataExportHandler extends DataHandler {

    /**
     * 构造数据处理器
     *
     * @param dialect 数据库方言
     */
    public DataExportHandler(DBDialect dialect) {
        super(dialect);
    }
}


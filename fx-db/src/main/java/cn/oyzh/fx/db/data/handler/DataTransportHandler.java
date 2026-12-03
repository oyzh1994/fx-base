package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;

/**
 * 数据传输处理器抽象基类，定义传输执行入口
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DataTransportHandler extends DataHandler {

    /**
     * 构造数据处理器
     *
     * @param dialect 数据库方言
     */
    public DataTransportHandler(DBDialect dialect) {
        super(dialect);
    }
}


package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;

/**
 * 数据转储处理器抽象基类，定义转储执行入口
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DataDumpHandler extends DataHandler {

    /**
     * 构造数据处理器
     *
     * @param dialect 数据库方言
     */
    public DataDumpHandler(DBDialect dialect) {
        super(dialect);
    }
}


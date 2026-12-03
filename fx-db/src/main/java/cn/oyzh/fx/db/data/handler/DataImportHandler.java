package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;

/**
 * 数据导入处理器抽象基类，定义导入执行入口
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DataImportHandler extends DataHandler {

    public DataImportHandler(DBDialect dialect) {
        super(dialect);
    }
}


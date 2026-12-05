package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;

/**
 * 文件运行处理器抽象基类，定义文件执行入口
 *
 * @author oyzh
 * @since 2026-09-01
 */
public abstract class DataRunFileHandler extends DataHandler {

    /**
     * 构造DataRunFileHandler实例
     *
     * @param dialect 参数
     */
    public DataRunFileHandler(DBDialect dialect) {
        super(dialect);
    }
}


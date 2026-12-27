package cn.oyzh.fx.db.data.handler;

/**
 * 数据处理动作。
 *
 * @since 2026-11-29
 *
 * @author oyzh
 */
public interface DataAction {

    /**
     * 执行数据处理动作。
     *
     * @throws Exception 异常
     */
    void doAction() throws Exception;
}

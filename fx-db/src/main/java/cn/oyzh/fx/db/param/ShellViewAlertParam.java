package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBName;
import cn.oyzh.fx.db.DBView;

/**
 * 视图修改参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class ShellViewAlertParam<T extends DBView> extends ShellViewCreateParam<T> {

    /**
     * 构造视图修改参数
     *
     * @param view 视图
     */
    public ShellViewAlertParam(T view) {
        super(view);
    }
}

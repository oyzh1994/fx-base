package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.view.DBView;

/**
 * 视图修改参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBViewAlertParam<T extends DBView> extends DBViewCreateParam<T> {

    /**
     * 构造视图修改参数
     *
     * @param view 视图
     */
    public DBViewAlertParam(T view) {
        super(view);
    }
}

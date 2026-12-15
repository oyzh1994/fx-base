package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBScopeBase;
import cn.oyzh.fx.db.view.DBView;

/**
 * 视图创建参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBViewCreateParam<T extends DBView> extends DBScopeBase {

    /**
     * 视图
     */
    private T view;

    /**
     * 构造视图创建参数
     *
     * @param view 视图
     */
    public DBViewCreateParam(T view) {
        super(view.getDbName(), view.getSchema());
        this.view = view;
    }

    /**
     * 获取视图
     *
     * @return 视图
     */
    public T getView() {
        return this.view;
    }

    /**
     * 获取视图
     *
     * @param <V> 泛型类型
     * @return 视图
     */
    public <V extends DBView> V view() {
        return (V) this.view;
    }

    /**
     * 设置视图
     *
     * @param view 视图
     */
    public void setView(T view) {
        this.view = view;
    }

    /**
     * 获取视图名称
     *
     * @return 视图名称
     */
    public String getViewName() {
        return this.view.getName();
    }

    /**
     * 是否包含安全类型子句（如 Oracle BEQUEATH），默认包含
     */
    private boolean includeSecurityType = true;

    /**
     * 判断是否包含安全类型子句
     *
     * @return 是否包含
     */
    public boolean isIncludeSecurityType() {
        return this.includeSecurityType;
    }

    /**
     * 设置是否包含安全类型子句
     *
     * @param includeSecurityType 是否包含
     */
    public void setIncludeSecurityType(boolean includeSecurityType) {
        this.includeSecurityType = includeSecurityType;
    }

    /**
     * 设置视图名称
     *
     * @param viewName 视图名称
     */
    public void setViewName(String viewName) {
        this.view.setName(viewName);
    }
}

package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.DBFunction;
import cn.oyzh.fx.db.DBName;
import cn.oyzh.fx.db.DBScope;
import cn.oyzh.fx.db.DBScopeBase;

/**
 * 函数创建参数
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class ShellFunctionCreateParam<T extends DBFunction> extends DBScopeBase {

    /**
     * 函数
     */
    private T function;

    public ShellFunctionCreateParam(String dbName, String schema) {
        super(dbName, schema);
    }

    /**
     * 获取函数
     *
     * @return 函数
     */
    public T getFunction() {
        return this.function;
    }

    public <F extends DBFunction > F function(){
        return (F) this.function;
    }

    /**
     * 设置函数
     *
     * @param function 函数
     */
    public void setFunction(T function) {
        this.function = function;
    }

    /**
     * 获取函数名称
     *
     * @return 函数名称
     */
    public String getFunctionName() {
        return this.function.getName();
    }

    /**
     * 设置函数名称
     *
     * @param functionName 函数名称
     */
    public void setFunctionName(String functionName) {
        this.function.setName(functionName);
    }
}

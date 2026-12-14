package cn.oyzh.fx.db.param;

import cn.oyzh.fx.db.routine.DBFunction;
import cn.oyzh.fx.db.DBScopeBase;

/**
 * 函数创建参数
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class DBFunctionCreateParam<T extends DBFunction> extends DBScopeBase {

    /**
     * 函数
     */
    private T function;

    /**
     * 具体名称，方言创建后回写的重载定位标识
     */
    private String specificName;

    /**
     * 构造DBFunctionCreateParam实例
     *
     * @param dbName 数据库名称
     * @param schema 参数
     */
    public DBFunctionCreateParam(String dbName, String schema) {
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

    /**
     * 获取function
     *
     * @param <F> 泛型类型
     * @return 处理结果
     */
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

    /**
     * 获取具体名称。
     *
     * @return 具体名称
     */
    public String getSpecificName() {
        return this.specificName;
    }

    /**
     * 设置具体名称。
     *
     * @param specificName 具体名称
     */
    public void setSpecificName(String specificName) {
        this.specificName = specificName;
    }
}

package cn.oyzh.fx.db.routine;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.db.DBClient;
import cn.oyzh.fx.db.object.DBObjectUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 函数对象
 * <p>
 * 仅约束名称契约，供 {@link DBClient} 的例程查询模版统一返回值类型；
 * 各数据库的函数模型可自由扩展字段。
 *
 * @author oyzh
 * @since 2026-12-04
 */
public interface DBFunction extends DBRoutine {

    /**
     * 获取返回参数
     *
     * @return 返回参数
     */
    default <T extends DBRoutineParam> T getReturnParam() {
        return (T) this.getData("returnParam");
    }

    /**
     * 设置返回参数
     *
     * @param returnParam 返回参数
     */
    default <T extends DBRoutineParam> void setReturnParam(T returnParam) {
        DBObjectUtil.setObject(this, "returnParam", returnParam);
    }


    /**
     * 获取修改前的返回参数
     *
     * @return 返回参数
     */
    default <T extends DBRoutineParam> T getOriginalReturnParam() {
        return (T) this.getData("originalReturnParam");
    }

    /**
     * 设置修改前的返回参数
     *
     * @param originalReturnParam 返回参数
     */
    default <T extends DBRoutineParam> void setOriginalReturnParam(T originalReturnParam) {
        DBObjectUtil.setObject(this, "originalReturnParam", originalReturnParam);
    }

    /**
     * 获取返回类型
     *
     * @return 返回类型
     */
    default String getReturnType() {
        return this.getReturnParam() == null ? null : this.getReturnParam().getType();
    }

    @Override
    default <T extends DBRoutineParam> void setParams(List<T> params) {
        List<DBRoutineParam> paramsList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(params)) {
            for (DBRoutineParam param : params) {
                if (param.isReturnParam()) {
                    this.setReturnParam(param);
                } else {
                    paramsList.add(param);
                }
            }
        }
        DBRoutine.super.setParams(paramsList);
    }

    /**
     * 将另一程序结构的公共可变属性复制到当前对象。
     *
     * <p>名称、模式和库名标识对象身份，参数列表由对应实现自行复制。</p>
     *
     * @param function 源程序结构，允许为 {@code null}
     */
    default void copyFunction(DBFunction function) {
        if (function == null) {
            return;
        }
        DBRoutine.super.copyRoutine(function);
        this.setReturnParam(function.getReturnParam());
        this.setOriginalReturnParam(function.getOriginalReturnParam());
    }
}

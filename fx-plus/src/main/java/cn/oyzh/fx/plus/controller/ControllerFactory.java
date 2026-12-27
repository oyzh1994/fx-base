package cn.oyzh.fx.plus.controller;

import cn.oyzh.common.log.JulLog;
import javafx.util.Callback;

/**
 * fx Controller 工厂
 *
 * @author oyzh
 * @since 2024-09-28
 */
public class ControllerFactory implements Callback<Class<?>, Object> {

    @Override
    public Object call(Class<?> clazz) {
        try {
            Object controller = clazz.getConstructor().newInstance();
            return controller;
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            throw new RuntimeException(ex.getMessage());
        }
    }
}

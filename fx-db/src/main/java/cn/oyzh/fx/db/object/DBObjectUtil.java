package cn.oyzh.fx.db.object;

import cn.oyzh.common.util.BooleanUtil;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import java.util.Map;
import java.util.Objects;

/**
 * 数据库对象属性工具，统一处理 JavaFX 属性的懒加载与业务数据同步。
 *
 * <p>属性实例以 {@link DBBaseObject#TRANSIENT_DATA_PREFIX} 开头的前缀缓存到
 * {@link DBBaseObject#currentData()} 中，因此不会进入
 * {@link DBBaseObject#commitCurrentData()} 生成的原始业务快照。</p>
 *
 * <p>属性监听器会把界面上的直接赋值同步回业务数据，保证
 * {@code xxxProperty().set(...)} 与 {@code setXxx(...)} 具有相同效果。</p>
 *
 * @author oyzh
 * @since 2026-12-02
 */
public final class DBObjectUtil {

    /**
     * 列属性在数据集合中的特殊前缀。
     */
    public static final String PROPERTY_DATA_PREFIX = "$property.";

    /**
     * 构造DBObjectUtil实例
     */
    private DBObjectUtil() {
    }

    /**
     * 获取属性缓存键。
     *
     * @param prefix 对象属性前缀
     * @param key    属性键
     * @return 缓存键
     */
    public static String cacheKey(String prefix, String key) {
        return prefix + key;
    }

    /**
     * 获取字符串属性，不存在时创建并缓存。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @return 字符串属性
     */
    public static SimpleStringProperty stringProperty(DBBaseObject object, String key) {
        String cacheKey = cacheKey(PROPERTY_DATA_PREFIX, key);
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey);
        if (cached instanceof SimpleStringProperty property) {
            return property;
        }
        SimpleStringProperty property = new SimpleStringProperty(object.getDataString(key));
        property.addListener((observable, oldValue, newValue) -> {
            if (!Objects.equals(object.getData(key), newValue)) {
                object.putData(key, newValue);
            }
        });
        if (currentData != null) {
            currentData.put(cacheKey, property);
        }
        return property;
    }

    /**
     * 设置字符串属性值，属性已创建时同步属性，否则直接写入业务数据。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @param value  属性值
     */
    public static void setString(DBBaseObject object, String key, String value) {
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey(PROPERTY_DATA_PREFIX, key));
        if (cached instanceof SimpleStringProperty property) {
            property.set(value);
        }
        object.putData(key, value);
    }

    /**
     * 获取布尔属性，不存在时创建并缓存。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @return 布尔属性
     */
    public static SimpleBooleanProperty booleanProperty(DBBaseObject object, String key) {
        String cacheKey = cacheKey(PROPERTY_DATA_PREFIX, key);
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey);
        if (cached instanceof SimpleBooleanProperty property) {
            return property;
        }
        SimpleBooleanProperty property = new SimpleBooleanProperty(
                BooleanUtil.isTrue(object.getDataBoolean(key)));
        property.addListener((observable, oldValue, newValue) -> {
            if (!Objects.equals(object.getData(key), newValue)) {
                object.putData(key, newValue);
            }
        });
        if (currentData != null) {
            currentData.put(cacheKey, property);
        }
        return property;
    }

    /**
     * 设置布尔属性值，属性已创建时同步属性，否则直接写入业务数据。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @param value  属性值
     */
    public static void setBoolean(DBBaseObject object, String key, Boolean value) {
        boolean bool = BooleanUtil.isTrue(value);
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey(PROPERTY_DATA_PREFIX, key));
        if (cached instanceof SimpleBooleanProperty property) {
            property.set(bool);
        }
        object.putData(key, value);
    }

    /**
     * 获取整数属性，不存在时创建并缓存。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @return 整数属性
     */
    public static SimpleIntegerProperty integerProperty(DBBaseObject object, String key) {
        String cacheKey = cacheKey(PROPERTY_DATA_PREFIX, key);
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey);
        if (cached instanceof SimpleIntegerProperty property) {
            return property;
        }
        Integer value = object.getDataInteger(key);
        SimpleIntegerProperty property = new SimpleIntegerProperty(value == null ? 0 : value);
        property.addListener((observable, oldValue, newValue) -> {
            if (!Objects.equals(object.getData(key), newValue.intValue())) {
                object.putData(key, newValue.intValue());
            }
        });
        if (currentData != null) {
            currentData.put(cacheKey, property);
        }
        return property;
    }

    /**
     * 设置整数属性值，属性已创建时同步属性，否则直接写入业务数据。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @param value  属性值
     */
    public static void setInteger(DBBaseObject object, String key, Integer value) {
        int val = value == null ? 0 : value;
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey(PROPERTY_DATA_PREFIX, key));
        if (cached instanceof SimpleIntegerProperty property) {
            property.set(val);
        }
        object.putData(key, value);
    }

    /**
     * 获取对象属性，不存在时创建并缓存。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @param type   属性值类型
     * @param <T>    属性值类型
     * @return 对象属性
     */
    @SuppressWarnings("unchecked")
    public static <T> SimpleObjectProperty<T> objectProperty(DBBaseObject object, String key, Class<T> type) {
        String cacheKey = cacheKey(PROPERTY_DATA_PREFIX, key);
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey);
        if (cached instanceof SimpleObjectProperty<?> property) {
            return (SimpleObjectProperty<T>) property;
        }
        Object value = object.getData(key);
        SimpleObjectProperty<T> property = new SimpleObjectProperty<>(
                type.isInstance(value) ? type.cast(value) : null);
        property.addListener((observable, oldValue, newValue) -> {
            if (!Objects.equals(object.getData(key), newValue)) {
                object.putData(key, newValue);
            }
        });
        if (currentData != null) {
            currentData.put(cacheKey, property);
        }
        return property;
    }

    /**
     * 设置对象属性值，属性已创建时同步属性，否则直接写入业务数据。
     *
     * @param object 数据库对象
     * @param key    属性键
     * @param value  属性值
     * @param <T>    属性值类型
     */
    public static <T> void setObject(DBBaseObject object, String key, T value) {
        Map<String, Object> currentData = object.currentData();
        Object cached = currentData == null ? null : currentData.get(cacheKey(PROPERTY_DATA_PREFIX, key));
        if (cached instanceof ObjectProperty<?> property) {
            ((ObjectProperty<T>) property).set(value);
        }
        object.putData(key, value);
    }
}

package cn.oyzh.fx.db.driver;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.Set;

/**
 * 单个驱动独占的子优先 ClassLoader。
 *
 * <p>JDK 与 JavaFX 接口必须回落父加载器，否则 {@code java.sql.Driver}
 * 强转会抛 ClassCastException；其余类先查本加载器，再委派父加载器。</p>
 *
 * <p>少数驱动会在运行时编译用户提交的 Java 源码（例如 H2 的
 * {@code CREATE TRIGGER ... AS '...'}、{@code CREATE AGGREGATE}）。这些驱动
 * 编译源码时固定使用系统 ClassLoader 解析依赖，因此源码中引用的驱动 API 接口
 * 必须与驱动运行时是同一个类，否则会出现「同一接口来自两份驱动 jar」的
 * ClassCastException。这类接口通过构造参数 {@code sharedWithParentClasses}
 * 声明：父加载器能加载就用父加载器的副本，加载不到再回退到驱动自带副本。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverClassLoader extends URLClassLoader {

    private static final String[] PARENT_FIRST_PREFIXES = {
            "java.", "javax.", "jdk.", "sun.", "com.sun.",
            "org.w3c.", "org.xml.", "javafx.", "cn.oyzh."
    };

    private final Set<String> childFirstClasses;

    private final Set<String> sharedWithParentClasses;

    /**
     * 构造JdbcDriverClassLoader实例
     *
     * @param urls 参数
     */
    public JdbcDriverClassLoader(URL[] urls) {
        this(urls, Set.of(), Set.of());
    }

    /**
     * 构造JdbcDriverClassLoader实例
     *
     * @param urls 参数
     * @param childFirstClasses 子级FirstClasses
     */
    public JdbcDriverClassLoader(URL[] urls, Set<String> childFirstClasses) {
        this(urls, childFirstClasses, Set.of());
    }

    /**
     * 构造JdbcDriverClassLoader实例
     *
     * @param urls 参数
     * @param childFirstClasses 子级FirstClasses
     * @param sharedWithParentClasses shared父级Classes
     */
    public JdbcDriverClassLoader(URL[] urls, Set<String> childFirstClasses,
                                 Set<String> sharedWithParentClasses) {
        super(urls, JdbcDriverClassLoader.class.getClassLoader());
        this.childFirstClasses = childFirstClasses == null ? Set.of() : Set.copyOf(childFirstClasses);
        this.sharedWithParentClasses = sharedWithParentClasses == null
                ? Set.of() : Set.copyOf(sharedWithParentClasses);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (isParentFirst(name) && !this.childFirstClasses.contains(name)) {
            return super.loadClass(name, resolve);
        }
        synchronized (this.getClassLoadingLock(name)) {
            Class<?> loaded = this.findLoadedClass(name);
            if (loaded == null && this.sharedWithParentClasses.contains(name)) {
                loaded = this.loadFromParentOptional(name);
            }
            if (loaded == null) {
                try {
                    loaded = this.findClass(name);
                } catch (ClassNotFoundException ex) {
                    loaded = this.loadFromParent(name);
                }
            }
            if (resolve) {
                this.resolveClass(loaded);
            }
            return loaded;
        }
    }

    /**
     * 尝试从父加载器加载，加载不到返回 {@code null}。
     *
     * @param name 类名
     * @return 已加载的类，可为 {@code null}
     */
    private Class<?> loadFromParentOptional(String name) {
        try {
            return this.loadFromParent(name);
        } catch (ClassNotFoundException ex) {
            return null;
        }
    }

    /**
     * 从父加载器加载。
     *
     * @param name 类名
     * @return 已加载的类
     * @throws ClassNotFoundException 父加载器无法加载
     */
    private Class<?> loadFromParent(String name) throws ClassNotFoundException {
        ClassLoader parent = this.getParent();
        if (parent == null) {
            return Class.forName(name, false, null);
        }
        return parent.loadClass(name);
    }

    /**
     * 判断是否为父级First
     *
     * @param name 名称
     * @return 是否满足条件
     */
    private static boolean isParentFirst(String name) {
        for (String prefix : PARENT_FIRST_PREFIXES) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}

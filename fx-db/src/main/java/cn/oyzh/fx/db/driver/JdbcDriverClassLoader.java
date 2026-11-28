package cn.oyzh.fx.db.driver;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * 单个驱动独占的子优先 ClassLoader。
 *
 * <p>JDK 与 JavaFX 接口必须回落父加载器，否则 {@code java.sql.Driver}
 * 强转会抛 ClassCastException；其余类先查本加载器，再委派父加载器。</p>
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverClassLoader extends URLClassLoader {

    private static final String[] PARENT_FIRST_PREFIXES = {
            "java.", "javax.", "jdk.", "sun.", "com.sun.",
            "org.w3c.", "org.xml.", "javafx.", "cn.oyzh."
    };

    public JdbcDriverClassLoader(URL[] urls) {
        super(urls, JdbcDriverClassLoader.class.getClassLoader());
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (isParentFirst(name)) {
            return super.loadClass(name, resolve);
        }
        synchronized (this.getClassLoadingLock(name)) {
            Class<?> loaded = this.findLoadedClass(name);
            if (loaded == null) {
                try {
                    loaded = this.findClass(name);
                } catch (ClassNotFoundException ex) {
                    ClassLoader parent = this.getParent();
                    loaded = parent == null
                            ? Class.forName(name, false, null)
                            : parent.loadClass(name);
                }
            }
            if (resolve) {
                this.resolveClass(loaded);
            }
            return loaded;
        }
    }

    private static boolean isParentFirst(String name) {
        for (String prefix : PARENT_FIRST_PREFIXES) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}

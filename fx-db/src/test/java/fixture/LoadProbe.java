package fixture;

/**
 * 类加载器卸载测试用的独立类，仅依赖 JDK，供子优先加载器从测试类目录重复定义。
 */
public class LoadProbe {

    /**
     * 标记值。
     */
    public static final String MARKER = "load-probe";

    /**
     * 创建一个实例。
     *
     * @return 实例
     */
    public static Object create() {
        return new LoadProbe();
    }
}

package cn.oyzh.fx.plus.test;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 字符串分割与数值处理的测试用例
 *
 * @author oyzh
 * @since 2024-09-20
 */
public class Test2 {

    /**
     * 获取Map1
     *
     * @return 获取到的Map1
     */
    public Map<String, Double> getMap1() {
        Map map = new HashMap();
        map.put("a", new BigDecimal("1.0"));
        map.put("b", new BigDecimal("2.0"));
        return map;
    }

    /**
     * 获取Map2
     *
     * @return 获取到的Map2
     */
    public Map<String, Double> getMap2() {
        Map<String, BigDecimal> map = new HashMap<>();
        map.put("a", new BigDecimal("1.0"));
        map.put("b", new BigDecimal("2.0"));
        return (Map) map;
    }

    /**
     * 获取Map3
     *
     * @return 获取到的Map3
     */
    public Map<String, Double> getMap3() {
        Map<String, Number> map = new HashMap<>();
        map.put("a", new BigDecimal("1.0"));
        map.put("b", new BigDecimal("2.0"));
        return (Map) map;
    }

    /**
     * 执行test3处理
     */
    @Test
    public void test3() {
        String str = "1a2a3a";
        String[] arr = str.split("a");
        System.out.println(Arrays.toString(arr));
    }

    /**
     * 执行test4处理
     */
    @Test
    public void test4() {
        String str = "/112";
        String reg = "112";
        String[] arr = str.split(reg, -1);
        System.out.println(Arrays.toString(arr));
        StringBuilder builder = new StringBuilder();
        for (String s : arr) {
            if (s.isEmpty()) {
                builder.append(reg);
            } else {
                builder.append(s);
            }
        }
        System.out.println(builder.toString());

    }

    /**
     * 执行test5处理
     */
    @Test
    public void test5() {
//        String str = "/11111234111ads";
//        String reg = "(?i)A";
        String str = "/aaaccc/suspendMonitor ";
        String reg = "(?i)dm";
        String[] arr = str.splitWithDelimiters(reg, -1);
        System.out.println(Arrays.toString(arr));
        StringBuilder builder = new StringBuilder();
        for (String s : arr) {
            builder.append(s);
        }
        System.out.println(builder);
    }
}

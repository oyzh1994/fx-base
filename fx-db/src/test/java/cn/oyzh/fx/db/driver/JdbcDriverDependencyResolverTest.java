package cn.oyzh.fx.db.driver;

import cn.oyzh.common.driver.DriverDependencyResolver;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * POM 依赖解析边界测试。
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class JdbcDriverDependencyResolverTest {

    /**
     * 执行nearestDependencyWinsBreadthFirstResolution处理
     *
     * @throws Exception 异常
     */
    @Test
    public void nearestDependencyWinsBreadthFirstResolution() throws Exception {
        JdbcDriver driver = driver("com.example:root:1.0");
        Map<String, String> poms = Map.of(
                "com.example:root:1.0", pom("""
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>near</artifactId>
                            <version>1.0</version>
                          </dependency>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>far</artifactId>
                            <version>1.0</version>
                          </dependency>
                        </dependencies>
                        """),
                "com.example:near:1.0", pom("""
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>shared</artifactId>
                            <version>2.0</version>
                          </dependency>
                        </dependencies>
                        """),
                "com.example:far:1.0", pom("""
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>shared</artifactId>
                            <version>1.0</version>
                          </dependency>
                        </dependencies>
                        """),
                "com.example:shared:2.0", pom(""));

        List<String> dependencies = DriverDependencyResolver.resolve(
                driver, "1.0", poms::get);
        assertTrue(dependencies.contains("com.example:near:1.0"));
        assertTrue(dependencies.contains("com.example:far:1.0"));
        assertTrue(dependencies.contains("com.example:shared:2.0"));
        assertTrue(!dependencies.contains("com.example:shared:1.0"));
    }

    /**
     * 执行classifierActive性能分析CommonJarTypesAreResolved处理
     *
     * @throws Exception 异常
     */
    @Test
    public void classifierActiveProfileAndCommonJarTypesAreResolved() throws Exception {
        JdbcDriver driver = driver("com.example:root:1.0");
        Map<String, String> poms = Map.of(
                "com.example:root:1.0", pom("""
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>classified</artifactId>
                            <version>1.0</version>
                            <classifier>all</classifier>
                          </dependency>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>bundle-artifact</artifactId>
                            <version>1.0</version>
                            <type>bundle</type>
                          </dependency>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>test-only</artifactId>
                            <version>1.0</version>
                            <type>test-jar</type>
                          </dependency>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>provided-only</artifactId>
                            <version>1.0</version>
                            <scope>provided</scope>
                          </dependency>
                        </dependencies>
                        <profiles>
                          <profile>
                            <id>default-runtime</id>
                            <activation>
                              <activeByDefault>true</activeByDefault>
                            </activation>
                            <dependencies>
                              <dependency>
                                <groupId>com.example</groupId>
                                <artifactId>profile-runtime</artifactId>
                                <version>1.0</version>
                              </dependency>
                            </dependencies>
                          </profile>
                        </profiles>
                        """),
                "com.example:classified:1.0", pom(""),
                "com.example:bundle-artifact:1.0", pom(""),
                "com.example:profile-runtime:1.0", pom(""));

        List<String> dependencies = DriverDependencyResolver.resolve(
                driver, "1.0", poms::get);
        assertEquals(List.of(
                "com.example:classified:1.0@all",
                "com.example:bundle-artifact:1.0",
                "com.example:profile-runtime:1.0"
        ), dependencies);
    }

    /**
     * 执行importedBomProvidesManagedDependency版本处理
     *
     * @throws Exception 异常
     */
    @Test
    public void importedBomProvidesManagedDependencyVersion() throws Exception {
        JdbcDriver driver = driver("com.example:root:1.0");
        Map<String, String> poms = Map.of(
                "com.example:root:1.0", pom("""
                        <dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>com.example</groupId>
                              <artifactId>bom</artifactId>
                              <version>1.0</version>
                              <type>pom</type>
                              <scope>import</scope>
                            </dependency>
                          </dependencies>
                        </dependencyManagement>
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>managed</artifactId>
                          </dependency>
                        </dependencies>
                        """),
                "com.example:bom:1.0", pom("""
                        <dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>com.example</groupId>
                              <artifactId>managed</artifactId>
                              <version>2.5</version>
                            </dependency>
                          </dependencies>
                        </dependencyManagement>
                        """),
                "com.example:managed:2.5", pom(""));
        assertEquals(List.of("com.example:managed:2.5"),
                DriverDependencyResolver.resolve(driver, "1.0", poms::get));
    }

    /**
     * 执行relocationIsFollowedMissingPomReportsDependency路径处理
     *
     * @throws Exception 异常
     */
    @Test
    public void relocationIsFollowedAndMissingPomReportsDependencyPath() throws Exception {
        JdbcDriver relocated = driver("com.example:old-root:1.0");
        Map<String, String> relocatedPoms = Map.of(
                "com.example:old-root:1.0", pom("""
                        <distributionManagement>
                          <relocation>
                            <groupId>com.example</groupId>
                            <artifactId>new-root</artifactId>
                            <version>2.0</version>
                          </relocation>
                        </distributionManagement>
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>runtime</artifactId>
                            <version>1.0</version>
                          </dependency>
                        </dependencies>
                        """),
                "com.example:new-root:2.0", pom("""
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>runtime</artifactId>
                            <version>2.0</version>
                          </dependency>
                        </dependencies>
                        """),
                "com.example:runtime:2.0", pom(""));
        assertEquals(List.of("com.example:runtime:2.0"),
                DriverDependencyResolver.resolve(
                        relocated, "1.0", relocatedPoms::get));

        JdbcDriver missing = driver("com.example:missing-root:1.0");
        Map<String, String> missingPoms = Map.of(
                "com.example:missing-root:1.0", pom("""
                        <dependencies>
                          <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>missing</artifactId>
                            <version>1.0</version>
                          </dependency>
                        </dependencies>
                        """));
        try {
            DriverDependencyResolver.resolve(missing, "1.0", missingPoms::get);
            org.junit.Assert.fail("missing dependency POM should fail");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().contains("com.example:missing:1.0"));
            assertTrue(ex.getMessage().contains("com.example:missing-root:1.0"));
        }
    }

    /**
     * 获取driver
     *
     * @param maven 参数
     * @return 处理结果
     */
    private static JdbcDriver driver(String maven) {
        JdbcDriver driver = new JdbcDriver();
        driver.setMaven(maven);
        return driver;
    }

    /**
     * 获取pom
     *
     * @param body 内容
     * @return 结果字符串
     */
    private static String pom(String body) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <project xmlns="http://maven.apache.org/POM/4.0.0">
                  %s
                </project>
                """.formatted(body);
    }
}

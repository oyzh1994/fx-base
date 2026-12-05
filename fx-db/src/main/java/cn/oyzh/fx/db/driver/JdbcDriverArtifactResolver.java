package cn.oyzh.fx.db.driver;

import cn.oyzh.common.util.StringUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 解析驱动安装需要下载的附加制品。
 */
public final class JdbcDriverArtifactResolver {

    /**
     * 构造JdbcDriverArtifactResolver实例
     */
    private JdbcDriverArtifactResolver() {
    }

    /**
     * 根据依赖模式解析附加制品。
     *
     * @param preferredBase  首选仓库
     * @param driver         驱动
     * @param version        目标版本
     * @param mainCoordinate 主驱动坐标
     * @param mainFileName   主驱动文件名
     * @param mirrors        镜像
     * @return 实际需要下载的附加制品
     * @throws Exception 配置错误或 POM 解析失败
     */
    public static List<ResolvedArtifact> resolve(String preferredBase, JdbcDriver driver,
                                                 String version, String mainCoordinate,
                                                 String mainFileName,
                                                 List<JdbcDriverMirror> mirrors) throws Exception {
        String mode = StringUtil.isBlank(driver.getDependencyMode())
                ? JdbcDriver.DEPENDENCY_MODE_POM : driver.getDependencyMode().trim();
        List<ResolvedArtifact> artifacts = new ArrayList<>();
        if (JdbcDriver.DEPENDENCY_MODE_POM.equalsIgnoreCase(mode)) {
            for (String coordinate : JdbcDriverDependencyResolver.resolve(
                    preferredBase, driver, version, mirrors)) {
                String fileName = JdbcDriverCoordinate.jarFileName(coordinate);
                if (StringUtil.isBlank(fileName)) {
                    throw new IOException("invalid dependency coordinate: " + coordinate);
                }
                artifacts.add(new ResolvedArtifact(coordinate, true));
            }
        } else if (JdbcDriver.DEPENDENCY_MODE_DECLARED.equalsIgnoreCase(mode)) {
            for (JdbcDriverArtifact artifact : driver.getArtifacts()) {
                if (artifact == null) {
                    continue;
                }
                if (!artifact.isJar()) {
                    throw new IllegalArgumentException(
                            "unsupported driver artifact type: " + artifact.getType());
                }
                String coordinate = artifact.coordinate(version);
                String fileName = JdbcDriverCoordinate.jarFileName(coordinate);
                if (StringUtil.isBlank(coordinate) || StringUtil.isBlank(fileName)) {
                    throw new IllegalArgumentException(
                            "invalid declared driver artifact: " + artifact.getMaven());
                }
                artifacts.add(new ResolvedArtifact(coordinate, artifact.isRequired()));
            }
        } else {
            throw new IllegalArgumentException("unsupported dependency mode: "
                    + driver.getDependencyMode());
        }

        Set<String> coordinates = new LinkedHashSet<>();
        Set<String> fileNames = new LinkedHashSet<>();
        fileNames.add(mainFileName);
        coordinates.add(mainCoordinate);
        List<ResolvedArtifact> resolved = new ArrayList<>();
        for (ResolvedArtifact artifact : artifacts) {
            if (!coordinates.add(artifact.coordinate())) {
                continue;
            }
            String fileName = JdbcDriverCoordinate.jarFileName(artifact.coordinate());
            if (!fileNames.add(fileName)) {
                throw new IllegalArgumentException(
                        "duplicate driver artifact file name: " + fileName);
            }
            resolved.add(artifact);
        }
        return resolved;
    }

    /**
     * 已解析的附加制品。
     *
     * @param coordinate 最终 Maven 坐标
     * @param required   失败时是否终止安装
     */
    public record ResolvedArtifact(String coordinate, boolean required) {
    }
}

package cn.oyzh.fx.db.driver;

import cn.oyzh.common.util.StringUtil;

/**
 * 驱动清单中显式声明的附加 Maven 制品。
 */
public class JdbcDriverArtifact {

    /**
     * Maven 坐标，版本可用 {@code {version}} 占位。
     */
    private String maven;

    /**
     * 可选 classifier。
     */
    private String classifier;

    /**
     * 制品类型，当前仅支持 jar。
     */
    private String type = "jar";

    /**
     * 下载失败是否导致安装失败。
     */
    private boolean required = true;

    /**
     * 获取Maven
     *
     * @return 获取到的Maven
     */
    public String getMaven() {
        return maven;
    }

    /**
     * 设置Maven
     *
     * @param maven 参数
     */
    public void setMaven(String maven) {
        this.maven = maven;
    }

    /**
     * 获取Classifier
     *
     * @return 获取到的Classifier
     */
    public String getClassifier() {
        return classifier;
    }

    /**
     * 设置Classifier
     *
     * @param classifier 参数
     */
    public void setClassifier(String classifier) {
        this.classifier = classifier;
    }

    /**
     * 获取类型
     *
     * @return 获取到的类型
     */
    public String getType() {
        return type;
    }

    /**
     * 设置类型
     *
     * @param type 类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 判断是否为Required
     *
     * @return 是否满足条件
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * 设置Required
     *
     * @param required 参数
     */
    public void setRequired(boolean required) {
        this.required = required;
    }

    /**
     * 将制品坐标中的版本占位替换为目标版本。
     *
     * @param version 目标驱动版本
     * @return 最终坐标，非法时返回 null
     */
    public String coordinate(String version) {
        if (StringUtil.isBlank(this.maven)) {
            return null;
        }
        String value = this.maven.trim().replace("{version}",
                version == null ? "" : version.trim());
        JdbcDriverCoordinate.Parsed parsed = JdbcDriverCoordinate.parse(value);
        if (parsed == null) {
            return null;
        }
        String classifier = StringUtil.isBlank(this.classifier)
                ? parsed.classifier() : this.classifier.trim();
        String coordinate = parsed.groupId() + ":" + parsed.artifactId() + ":" + parsed.version();
        if (StringUtil.isNotBlank(classifier)) {
            coordinate += "@" + classifier;
        }
        return coordinate;
    }

    /**
     * 制品下载文件名。
     *
     * @param version 目标驱动版本
     * @return 文件名，非法时返回 null
     */
    public String fileName(String version) {
        return JdbcDriverCoordinate.jarFileName(this.coordinate(version));
    }

    /**
     * 当前是否支持下载该制品类型。
     *
     * @return 仅 jar 类型返回 true
     */
    public boolean isJar() {
        return StringUtil.isBlank(this.type) || "jar".equalsIgnoreCase(this.type.trim());
    }
}

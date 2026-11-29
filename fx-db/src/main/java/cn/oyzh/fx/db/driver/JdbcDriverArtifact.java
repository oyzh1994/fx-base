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

    public String getMaven() {
        return maven;
    }

    public void setMaven(String maven) {
        this.maven = maven;
    }

    public String getClassifier() {
        return classifier;
    }

    public void setClassifier(String classifier) {
        this.classifier = classifier;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRequired() {
        return required;
    }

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

package cn.oyzh.fx.db.driver;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 根据驱动目标版本的 Maven POM 解析真实运行时依赖。
 */
public final class JdbcDriverDependencyResolver {

    /**
     * 构造JdbcDriverDependencyResolver实例
     */
    private JdbcDriverDependencyResolver() {
    }

    /**
     * 解析驱动目标版本的 compile/runtime 非可选依赖。
     *
     * @param preferredBase 首选仓库
     * @param driver        驱动
     * @param version       目标版本
     * @param mirrors       镜像
     * @return 依赖坐标，不含主驱动
     * @throws Exception POM 解析失败
     */
    public static List<String> resolve(String preferredBase, JdbcDriver driver, String version,
                                       List<JdbcDriverMirror> mirrors) throws Exception {
        return resolve(driver, version, coordinate ->
                JdbcDriverDownloader.pom(preferredBase, coordinate, mirrors));
    }

    /**
     * 使用指定 POM 来源解析，供测试和自定义仓库适配使用。
     *
     * @param driver   驱动
     * @param version  目标版本
     * @param provider POM 来源
     * @return 依赖坐标
     * @throws Exception 解析失败
     */
    static List<String> resolve(JdbcDriver driver, String version,
                                PomProvider provider) throws Exception {
        if (driver == null || StringUtil.isBlank(driver.getMaven())) {
            return List.of();
        }
        JdbcDriverCoordinate.Parsed parsed = JdbcDriverCoordinate.parse(driver.getMaven());
        if (parsed == null) {
            throw new IllegalArgumentException("invalid maven coordinate: " + driver.getMaven());
        }
        Resolver resolver = new Resolver(provider);
        String dependencyPom = driver.getDependencyPom();
        Coordinate root;
        if (StringUtil.isBlank(dependencyPom)) {
            root = new Coordinate(parsed.groupId(), parsed.artifactId(), version);
        } else {
            String coordinate = dependencyPom.replace("{version}", version);
            JdbcDriverCoordinate.Parsed dependencyParsed = JdbcDriverCoordinate.parse(coordinate);
            if (dependencyParsed == null) {
                throw new IllegalArgumentException("invalid dependency POM: " + coordinate);
            }
            root = new Coordinate(dependencyParsed.groupId(),
                    dependencyParsed.artifactId(), dependencyParsed.version());
        }
        return resolver.resolve(root);
    }

    private static final class Resolver {

        private final PomProvider provider;

        private final Map<String, Pom> poms = new HashMap<>();

        private final String rootGroup;

        private final String rootArtifact;

        /**
         * 构造Resolver实例
         *
         * @param provider 参数
         */
        private Resolver(PomProvider provider) {
            this.provider = provider;
            this.rootGroup = null;
            this.rootArtifact = null;
        }

        /**
         * 构造Resolver实例
         *
         * @param provider 参数
         * @param rootGroup 根组
         * @param rootArtifact 根Artifact
         */
        private Resolver(PomProvider provider, String rootGroup, String rootArtifact) {
            this.provider = provider;
            this.rootGroup = rootGroup;
            this.rootArtifact = rootArtifact;
        }

        /**
         * 解析
         *
         * @param root 根
         * @return 结果字符串
         * @throws Exception 异常
         */
        private List<String> resolve(Coordinate root) throws Exception {
            Coordinate effectiveRoot = this.effectiveCoordinate(root, List.of(root));
            Resolver resolver = new Resolver(this.provider,
                    effectiveRoot.groupId(), effectiveRoot.artifactId());
            resolver.poms.putAll(this.poms);
            return resolver.collectBreadthFirst(effectiveRoot);
        }

        /**
         * 收集BreadthFirst
         *
         * @param root 根
         * @return 结果字符串
         * @throws Exception 异常
         */
        private List<String> collectBreadthFirst(Coordinate root) throws Exception {
            Map<DependencyKey, Artifact> selected = new LinkedHashMap<>();
            Deque<Node> queue = new ArrayDeque<>();
            queue.add(new Node(root, 0, Set.of(), List.of(root)));
            while (!queue.isEmpty()) {
                Node node = queue.removeFirst();
                Pom pom = this.load(node.coordinate, node.path);
                Map<String, String> properties = pom.properties();
                for (Dependency dependency : pom.dependencies()) {
                    if (dependency.optional() || dependency.importScope()
                            || dependency.testOrProvided() || dependency.pomType()
                            || dependency.testJarType()) {
                        continue;
                    }
                    if (isExcluded(dependency, node.exclusions)) {
                        continue;
                    }
                    String groupId = expression(dependency.groupId(), properties);
                    String artifactId = expression(dependency.artifactId(), properties);
                    if (StringUtil.isBlank(groupId) || StringUtil.isBlank(artifactId)) {
                        continue;
                    }
                    String version = expression(dependency.version(), properties);
                    if (StringUtil.isBlank(version)) {
                        version = this.managedVersion(
                                groupId, artifactId, pom, properties, new HashSet<>());
                    }
                    if (StringUtil.isBlank(version) || version.contains("${")) {
                        throw new IllegalArgumentException("unresolved dependency version for "
                                + groupId + ":" + artifactId + " while resolving "
                                + formatPath(node.path));
                    }
                    String type = expression(dependency.type(), properties);
                    if (!supportedJarType(type)) {
                        throw new IllegalArgumentException("unsupported dependency type "
                                + type + " for " + groupId + ":" + artifactId + ":" + version
                                + " while resolving " + formatPath(node.path));
                    }
                    String classifier = expression(dependency.classifier(), properties);
                    Coordinate declared = new Coordinate(groupId, artifactId, version);
                    DependencyKey declaredKey =
                            new DependencyKey(groupId, artifactId, classifier);
                    if (this.isRoot(declared) || node.contains(declaredKey)) {
                        continue;
                    }
                    Artifact winner = selected.get(declaredKey);
                    if (winner != null) {
                        if (!version.equals(winner.coordinate().version())) {
                            JulLog.debug("driver dependency conflict for {}:{}: selected {}, ignored {}",
                                    groupId, artifactId, winner.coordinate(), version);
                        }
                        continue;
                    }
                    List<Coordinate> dependencyPath = append(node.path, declared);
                    Coordinate effective = this.effectiveCoordinate(declared, dependencyPath);
                    DependencyKey key = new DependencyKey(
                            effective.groupId(), effective.artifactId(), classifier);
                    if (this.isRoot(effective) || node.contains(key)) {
                        continue;
                    }
                    if (selected.containsKey(key)) {
                        continue;
                    }
                    Artifact artifact = new Artifact(effective, classifier);
                    selected.put(key, artifact);
                    Set<String> exclusions = new LinkedHashSet<>(node.exclusions);
                    exclusions.addAll(dependency.exclusions());
                    queue.add(new Node(effective, node.depth + 1,
                            Set.copyOf(exclusions), dependencyPath));
                }
            }
            return selected.values().stream().map(Artifact::maven).toList();
        }

        /**
         * 判断是否为根
         *
         * @param coordinate 参数
         * @return 是否满足条件
         */
        private boolean isRoot(Coordinate coordinate) {
            return coordinate.groupId().equals(this.rootGroup)
                    && coordinate.artifactId().equals(this.rootArtifact);
        }

        /**
         * 获取effectiveCoordinate
         *
         * @param coordinate 参数
         * @param path 路径
         * @return 处理结果
         * @throws Exception 异常
         */
        private Coordinate effectiveCoordinate(Coordinate coordinate, List<Coordinate> path)
                throws Exception {
            Set<String> visited = new HashSet<>();
            Coordinate current = coordinate;
            for (int i = 0; i < 20; i++) {
                if (!visited.add(current.toString())) {
                    throw new IllegalArgumentException("dependency relocation cycle: "
                            + formatPath(path));
                }
                Pom pom = this.load(current, path);
                if (pom.relocation() == null) {
                    return current;
                }
                current = pom.relocation();
            }
            throw new IllegalArgumentException("dependency relocation exceeds limit: "
                    + formatPath(path));
        }

        /**
         * 加载
         *
         * @param coordinate 参数
         * @param path 路径
         * @return 处理结果
         * @throws Exception 异常
         */
        private Pom load(Coordinate coordinate, List<Coordinate> path) throws Exception {
            Pom pom;
            try {
                pom = this.pom(coordinate);
            } catch (Exception ex) {
                throw new IllegalArgumentException("failed to resolve POM for " + coordinate
                        + " while resolving " + formatPath(path) + ": " + ex.getMessage(), ex);
            }
            if (pom == null) {
                throw new IllegalArgumentException("missing POM for " + coordinate
                        + " while resolving " + formatPath(path));
            }
            return pom;
        }

        /**
         * 获取managed版本
         *
         * @param groupId 组标识
         * @param artifactId artifact标识
         * @param pom 参数
         * @param properties 参数
         * @param visited 参数
         * @return 结果字符串
         * @throws Exception 异常
         */
        private String managedVersion(String groupId, String artifactId, Pom pom,
                                      Map<String, String> properties, Set<String> visited)
                throws Exception {
            String key = pom.coordinate() + "|" + groupId + ":" + artifactId;
            if (!visited.add(key)) {
                return null;
            }
            for (Dependency managed : pom.managedDependencies()) {
                if (groupId.equals(expression(managed.groupId(), properties))
                        && artifactId.equals(expression(managed.artifactId(), properties))) {
                    String version = expression(managed.version(), properties);
                    if (StringUtil.isNotBlank(version)) {
                        return version;
                    }
                }
            }
            for (Dependency managed : pom.managedDependencies()) {
                if (!managed.importScope() || !managed.pomType()) {
                    continue;
                }
                String importGroup = expression(managed.groupId(), properties);
                String importArtifact = expression(managed.artifactId(), properties);
                String importVersion = expression(managed.version(), properties);
                if (StringUtil.isBlank(importVersion)) {
                    continue;
                }
                Pom bom = this.pom(new Coordinate(importGroup, importArtifact, importVersion));
                if (bom == null) {
                    continue;
                }
                String version = this.managedVersion(
                        groupId, artifactId, bom, bom.properties(), visited);
                if (StringUtil.isNotBlank(version)) {
                    return version;
                }
            }
            Pom parentPom = this.parent(pom);
            return parentPom == null ? null : this.managedVersion(
                    groupId, artifactId, parentPom, parentPom.properties(), visited);
        }

        /**
         * 获取pom
         *
         * @param coordinate 参数
         * @return 处理结果
         * @throws Exception 异常
         */
        private Pom pom(Coordinate coordinate) throws Exception {
            String key = coordinate.toString();
            if (this.poms.containsKey(key)) {
                return this.poms.get(key);
            }
            String xml;
            try {
                xml = this.provider.load(coordinate.toString());
            } catch (Exception ex) {
                throw new IllegalArgumentException(
                        "failed to load POM for " + coordinate, ex);
            }
            if (StringUtil.isBlank(xml)) {
                this.poms.put(key, null);
                return null;
            }
            Pom pom = parse(coordinate, xml);
            this.poms.put(key, pom);
            return pom;
        }

        /**
         * 获取父级
         *
         * @param pom 参数
         * @return 处理结果
         * @throws Exception 异常
         */
        private Pom parent(Pom pom) throws Exception {
            if (pom.parent() == null) {
                return null;
            }
            return this.pom(pom.parent());
        }

        /**
         * 追加
         *
         * @param path 路径
         * @param coordinate 参数
         * @return 结果集合
         */
        private static List<Coordinate> append(List<Coordinate> path, Coordinate coordinate) {
            List<Coordinate> result = new ArrayList<>(path);
            result.add(coordinate);
            return result;
        }

        /**
         * 格式化路径
         *
         * @param path 路径
         * @return 结果字符串
         */
        private static String formatPath(List<Coordinate> path) {
            return path.stream().map(Coordinate::toString)
                    .reduce((left, right) -> left + " > " + right).orElse("<root>");
        }

        /**
         * 判断是否supportedJar类型
         *
         * @param type 类型
         * @return 是否满足条件
         */
        private static boolean supportedJarType(String type) {
            return StringUtil.isBlank(type)
                    || "jar".equalsIgnoreCase(type)
                    || "bundle".equalsIgnoreCase(type)
                    || "maven-plugin".equalsIgnoreCase(type);
        }

        private record Artifact(Coordinate coordinate, String classifier) {
            /**
             * 获取maven
             *
             * @return 结果字符串
             */
            private String maven() {
                return StringUtil.isBlank(this.classifier)
                        ? this.coordinate.toString()
                        : this.coordinate + "@" + this.classifier;
            }
        }

        private record DependencyKey(String groupId, String artifactId, String classifier) {
        }

        private record Node(Coordinate coordinate, int depth, Set<String> exclusions,
                            List<Coordinate> path) {
            /**
             * 判断是否操作
             *
             * @param key 键
             * @return 是否满足条件
             */
            private boolean contains(DependencyKey key) {
                return this.path.stream().anyMatch(coordinate ->
                        coordinate.groupId().equals(key.groupId())
                                && coordinate.artifactId().equals(key.artifactId()));
            }
        }

        /**
         * 判断是否为Excluded
         *
         * @param dependency 参数
         * @param exclusions 参数
         * @return 是否满足条件
         */
        private static boolean isExcluded(Dependency dependency, Set<String> exclusions) {
            String target = dependency.groupId() + ":" + dependency.artifactId();
            for (String exclusion : exclusions) {
                String[] parts = exclusion.split(":", 2);
                if (parts.length == 2
                        && ("*".equals(parts[0]) || parts[0].equals(dependency.groupId()))
                        && ("*".equals(parts[1]) || parts[1].equals(dependency.artifactId()))) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * 解析
     *
     * @param coordinate 参数
     * @param xml XML
     * @return 处理结果
     * @throws Exception 异常
     */
    private static Pom parse(Coordinate coordinate, String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        setFeature(factory, "http://apache.org/xml/features/disallow-doctype-decl", true);
        setFeature(factory, "http://xml.org/sax/features/external-general-entities", false);
        setFeature(factory, "http://xml.org/sax/features/external-parameter-entities", false);
        factory.setExpandEntityReferences(false);
        factory.setXIncludeAware(false);
        Document document = factory.newDocumentBuilder().parse(
                new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        Element project = document.getDocumentElement();
        Coordinate parent = null;
        Element parentElement = child(project, "parent");
        if (parentElement != null) {
            parent = new Coordinate(text(parentElement, "groupId"),
                    text(parentElement, "artifactId"), text(parentElement, "version"));
        }
        Coordinate relocation = relocation(project, coordinate);
        Map<String, String> properties = new LinkedHashMap<>();
        mergeProperties(properties, project);
        properties.put("project.groupId", text(project, "groupId"));
        properties.put("project.artifactId", text(project, "artifactId"));
        properties.put("project.version", text(project, "version"));
        properties.put("pom.groupId", text(project, "groupId"));
        properties.put("pom.artifactId", text(project, "artifactId"));
        properties.put("pom.version", text(project, "version"));
        if (parent != null) {
            properties.put("project.parent.groupId", parent.groupId());
            properties.put("project.parent.artifactId", parent.artifactId());
            properties.put("project.parent.version", parent.version());
            properties.put("parent.groupId", parent.groupId());
            properties.put("parent.artifactId", parent.artifactId());
            properties.put("parent.version", parent.version());
        }
        List<Dependency> dependencies = new ArrayList<>(dependencies(project, "dependencies"));
        List<Dependency> managed = new ArrayList<>(
                dependencies(project, "dependencyManagement"));
        Element profiles = child(project, "profiles");
        for (Element profile : children(profiles, "profile")) {
            Element activation = child(profile, "activation");
            if (Boolean.parseBoolean(text(activation, "activeByDefault"))) {
                mergeProperties(properties, profile);
                dependencies.addAll(dependencies(profile, "dependencies"));
                managed.addAll(dependencies(profile, "dependencyManagement"));
            }
        }
        return new Pom(coordinate, parent, properties, dependencies, managed, relocation);
    }

    /**
     * 合并Properties
     *
     * @param properties 参数
     * @param parent 父级
     */
    private static void mergeProperties(Map<String, String> properties, Element parent) {
        Element propertyElement = child(parent, "properties");
        if (propertyElement == null) {
            return;
        }
        NodeList children = propertyElement.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node instanceof Element element) {
                properties.put(element.getTagName(), element.getTextContent().trim());
            }
        }
    }

    /**
     * 获取relocation
     *
     * @param project 参数
     * @param coordinate 参数
     * @return 处理结果
     */
    private static Coordinate relocation(Element project, Coordinate coordinate) {
        Element distribution = child(project, "distributionManagement");
        Element relocation = child(distribution, "relocation");
        if (relocation == null) {
            return null;
        }
        String groupId = StringUtil.blankToDefault(
                text(relocation, "groupId"), coordinate.groupId());
        String artifactId = StringUtil.blankToDefault(
                text(relocation, "artifactId"), coordinate.artifactId());
        String version = StringUtil.blankToDefault(
                text(relocation, "version"), coordinate.version());
        Coordinate relocated = new Coordinate(groupId, artifactId, version);
        return relocated.equals(coordinate) ? null : relocated;
    }

    /**
     * 设置Feature
     *
     * @param factory 工厂
     * @param name 名称
     * @param value 值
     */
    private static void setFeature(DocumentBuilderFactory factory, String name, boolean value) {
        try {
            factory.setFeature(name, value);
        } catch (Exception ignored) {
            // 不同 JDK XML 实现支持的特性集合不同
        }
    }

    /**
     * 获取dependencies
     *
     * @param project 参数
     * @param sectionName section名称
     * @return 结果集合
     */
    private static List<Dependency> dependencies(Element project, String sectionName) {
        Element section = child(project, sectionName);
        if (section == null) {
            return List.of();
        }
        if ("dependencyManagement".equals(sectionName)) {
            section = child(section, "dependencies");
        }
        if (section == null) {
            return List.of();
        }
        List<Dependency> dependencies = new ArrayList<>();
        for (Element element : children(section, "dependency")) {
            Set<String> exclusions = new HashSet<>();
            Element exclusionsElement = child(element, "exclusions");
            if (exclusionsElement != null) {
                for (Element exclusion : children(exclusionsElement, "exclusion")) {
                    exclusions.add(text(exclusion, "groupId") + ":"
                            + text(exclusion, "artifactId"));
                }
            }
            dependencies.add(new Dependency(
                    text(element, "groupId"),
                    text(element, "artifactId"),
                    text(element, "version"),
                    text(element, "type"),
                    text(element, "classifier"),
                    text(element, "scope"),
                    Boolean.parseBoolean(text(element, "optional")),
                    Set.copyOf(exclusions)));
        }
        return dependencies;
    }

    /**
     * 获取expression
     *
     * @param value 值
     * @param properties 参数
     * @return 结果字符串
     */
    private static String expression(String value, Map<String, String> properties) {
        if (value == null) {
            return null;
        }
        String result = value.trim();
        for (int i = 0; i < 12 && result.contains("${"); i++) {
            String next = result;
            for (Map.Entry<String, String> entry : properties.entrySet()) {
                next = next.replace("${" + entry.getKey() + "}", entry.getValue());
            }
            if (next.equals(result)) {
                break;
            }
            result = next;
        }
        return result;
    }

    /**
     * 获取子级
     *
     * @param parent 父级
     * @param name 名称
     * @return 处理结果
     */
    private static Element child(Element parent, String name) {
        for (Element element : children(parent, name)) {
            return element;
        }
        return null;
    }

    /**
     * 获取子级
     *
     * @param parent 父级
     * @param name 名称
     * @return 结果集合
     */
    private static List<Element> children(Element parent, String name) {
        List<Element> result = new ArrayList<>();
        if (parent == null) {
            return result;
        }
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node instanceof Element element && name.equals(element.getTagName())) {
                result.add(element);
            }
        }
        return result;
    }

    /**
     * 获取文本
     *
     * @param parent 父级
     * @param name 名称
     * @return 结果字符串
     */
    private static String text(Element parent, String name) {
        Element element = child(parent, name);
        return element == null ? null : element.getTextContent().trim();
    }

    private record Coordinate(String groupId, String artifactId, String version) {
        @Override
        public String toString() {
            return this.groupId + ":" + this.artifactId + ":" + this.version;
        }
    }

    private record Dependency(String groupId, String artifactId, String version,
                              String type, String classifier, String scope, boolean optional,
                              Set<String> exclusions) {
        /**
         * 测试OrProvided
         *
         * @return 是否满足条件
         */
        private boolean testOrProvided() {
            return "test".equals(this.scope) || "provided".equals(this.scope)
                    || "system".equals(this.scope);
        }

        /**
         * 判断是否pom类型
         *
         * @return 是否满足条件
         */
        private boolean pomType() {
            return "pom".equals(this.type);
        }

        /**
         * 判断是否import作用域
         *
         * @return 是否满足条件
         */
        private boolean importScope() {
            return "import".equals(this.scope);
        }

        /**
         * 测试Jar类型
         *
         * @return 是否满足条件
         */
        private boolean testJarType() {
            return "test-jar".equals(this.type);
        }
    }

    private record Pom(Coordinate coordinate, Coordinate parent,
                       Map<String, String> properties,
                       List<Dependency> dependencies,
                       List<Dependency> managedDependencies,
                       Coordinate relocation) {
    }

    @FunctionalInterface
    interface PomProvider {
        /**
         * 加载
         *
         * @param coordinate 参数
         * @return 结果字符串
         * @throws Exception 异常
         */
        String load(String coordinate) throws Exception;
    }
}

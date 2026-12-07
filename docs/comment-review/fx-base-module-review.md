# fx-base 整体审查：对齐 base-common 工具能力

- 日期：2026-12-07
- 范围：`fx-base` 全部 9 个子模块（1766 个主源码 Java 文件），并对照 `base` 仓库的 `base-common` 模块（1595 个主源码 Java 文件）。
- 目标：纠正明显错误；把 fx-base 中手写的字符串、集合、数组等判断收敛到 `base-common` 已有工具；对不能确定或有意保留的差异记录依据。
- 结论：已修正 2 类逻辑表达问题，替换约 78 行手写判断为工具类调用，新增 39 个工具类导入，涉及 53 个源码文件。未改动 vendored/第三方包名下的源码。
- 补充轮次（2026-12-07 晚）：按 4.2 / 4.3 在 `base-common` 补齐 primitive 数组、字节流与 `CharSequence` 空判断能力，并回扫 fx-base 26 个源码文件；`base` 仓库本轮仅改动 `base-common` 的工具类与其单测。

---

## 1. 判定依据：base-common 已提供的能力

| 场景 | 推荐入口 | 本次使用的语义 |
|---|---|---|
| 字符串空/非空 | `StringUtil.isEmpty` / `isNotEmpty` | 与原 `x == null || x.isEmpty()` / `x != null && !x.isEmpty()` 完全一致，**不**擅自改成 `isBlank` |
| 字符串空白 | `StringUtil.isBlank` / `isNotBlank` / `emptyToNull` | 仅在原逻辑已经使用空白语义或明确想把空串转 `null` 时使用 |
| 字符串比较 | `StringUtil.equals` / `equalsIgnoreCase` / `equalsAny` | 替代可能为空的 `String.equals` / `equalsIgnoreCase` |
| 集合/Map 空判断 | `CollectionUtil.isEmpty` / `isNotEmpty` | 兼容 `null` 与空集合，包含 `List`、`ObservableList`、`JSONArray` 等 `Collection` 实现 |
| 数组空判断 | `ArrayUtil.isEmpty` / `isNotEmpty` | 对象数组 `T[]` 与 8 种 primitive 数组（`byte/short/int/long/char/float/double/boolean[]`）均有重载 |
| 字节输出流空判断 | `IOUtil.isEmpty` / `isNotEmpty` | 兼容 `ByteArrayOutputStream` 为 `null` 或尚未写入数据的场景 |
| `StringBuilder` / `StringBuffer` | `StringUtil.isEmpty(CharSequence)` / `isNotEmpty(CharSequence)` | 用 `length() == 0` 判断，不分配新字符串 |
| 通用对象空值兜底 | `ObjectUtil.nullOrElse` | 已存在，本次没有发现必须替换的调用点 |
| 文件大小格式化 | `NumberUtil.formatSize` | 已评估，但与 UI 现有输出格式不同，见「存疑/保留」 |
| 日期格式化 | `DateHelper` / `DateUtil` | 已评估，UI 需要任意 `DateTimeFormatter` 模式，现有格式器保留 |

替换原则：只做语义等价或明确修复，不做大范围风格性重写；`isBlank` 与 `isEmpty` 语义不同，不可互换。

---

## 2. 已修正：明显错误

### 2.1 `FXTextField.validate()` 校验开关被短路

文件：`fx-plus/src/main/java/cn/oyzh/fx/plus/controls/text/field/FXTextField.java`

原表达式：

```java
if (this.notEmpty && this.isEmpty() || StringUtil.isBlank(this.getText())) {
```

`&&` 优先级高于 `||`，等价于：

```java
(this.notEmpty && this.isEmpty()) || StringUtil.isBlank(this.getText())
```

导致 `notEmpty == false` 时，任意空白文本仍会被判为校验失败，`notEmpty` 开关对空白分支失效。已改为：

```java
if (this.notEmpty && (this.isEmpty() || StringUtil.isBlank(this.getText()))) {
```

影响：默认 Optional 输入框不再因为空白内容失败；只有显式开启 `notEmpty` 才拒绝空白。仓库内未发现 `setNotEmpty(true)` 的业务调用，属于修复开关语义而非配合现有调用。

### 2.2 `WebSocketListener` 恒真表达式

文件：`fx-xserver/src/main/java/cn/oyzh/fx/xserver/net/WebSocketListener.java`

```java
return payload.length > 0 || true;   // even an empty message is a message
```

改为：

```java
return true;   // even an empty message is a message
```

注释已经说明空消息也应返回 `true`，因此是冗余表达式，不是逻辑分支缺失。

---

## 3. 已修正：手工判断收敛到 base-common

替换总量：约 78 行代码调用改为工具类调用，涉及 53 个源码文件；新增 39 行 `cn.oyzh.common.util.*` 导入。

| 模块 | 典型文件 | 处理内容 |
|---|---|---|
| fx-db | `JdbcDriver`、`JdbcDriverCoordinate`、`JdbcDriverDownloader`、`JdbcDriverRegistry`、`DBColumn`、`DBIndex`、`DBSqlQueryTokenAnalyzer`、`DBTerminalPane`、`DBUtil`、`DBView`、`DBDataCsvTypeFileReader` | 字符串 → `StringUtil.isEmpty/isNotEmpty/equalsIgnoreCase`；集合/JSONArray → `CollectionUtil.isEmpty/isNotEmpty` |
| fx-editor | `LLMStyleProvider` | `List<String>` 空判断 → `CollectionUtil.isEmpty` |
| fx-plus | `FileChooserUtil`、`FileExtensionFilter`、`FXChooser`、`FXFileChooser`、`FXFilePicker`、`ControlUtil`、`FXComboBox`、`SearchHistoryPopup`、`FXToggleSwitch`、`FXTextArea`、`FXTextField`、`TreeViewUtil`、`TrayMenu`、`ValidatorUtil`、`StageAdapter`、`NodeAdapter` 等 | 字符串 → `StringUtil`；集合/ObservableList → `CollectionUtil`；对象数组 → `ArrayUtil` |
| fx-terminal | `TerminalPane`、`TerminalCommand`、`TerminalUtil` | 字符串 → `StringUtil`；`String[]` → `ArrayUtil.isEmpty` |
| fx-tty | `TtyTerminalUtil`、`TerminalSession`、`TerminalView` | 字符串 → `StringUtil.isEmpty/isNotEmpty/emptyToNull` |
| fx-xserver | `HostWindowStore`、`ClipboardBridge`、`JavaFxBackend`、`SwingBackend`、`VncBackend`、`DamageExtension`、`RecordExtension`、`XkbExtension`、`FontPath`、`XWindow` | 字符串 → `StringUtil`；Map/List → `CollectionUtil` |

典型替换：

```java
// 原
if (name == null || name.isEmpty()) { ... }
if (items != null && !items.isEmpty()) { ... }
if (types == null || types.length == 0) { ... }

// 现
if (StringUtil.isEmpty(name)) { ... }
if (CollectionUtil.isNotEmpty(items)) { ... }
if (ArrayUtil.isEmpty(types)) { ... }
```

注意：编译期发现两处类型误判并已回退，见「存疑/保留」第 2 条。

---

## 4. 存疑/保留项（未改，附原因）

本节 4.2、4.3 已在后续“补充能力”中解决，见对应小节；4.1、4.4、4.6、4.8 按约定忽略，保持原样。

### 4.1 vendored / 第三方包名下的源码不做工具化

涉及包：`javafx.fxml`、`com.sun.javafx`、`com.sun.jfx.incubator`、`jfx.incubator`、`com.tangluobo.rdp4j`、`com.glavsoft.rfb`、`zmodem` 等。

代表文件：

- `fx-plus/src/main/java/javafx/fxml/FXMLLoader.java`
- `fx-editor/src/main/java/jfx/incubator/scene/control/richtext/skin/RichTextAreaSkin.java`
- `fx-rdp/src/main/java/com/tangluobo/rdp4j/layers/Rdp.java`
- `fx-vnc/src/main/java/com/glavsoft/utils/Strings.java`

原因：这些代码来自上游或按上游结构维护，直接换成项目自有工具会增加升级冲突成本；其手写判断也不是业务层自定义规则。若后续要统一，建议作为独立升级/同步任务处理。

### 4.2 primitive 数组与字节流空判断（已补充能力并回扫）

原问题：`ArrayUtil` 只有 `<T> isEmpty(T[])`，无法接收 primitive 数组；`ByteArrayOutputStream` 判断也没有统一入口。

已补充（`base` 仓库 `base-common`）：

- `ArrayUtil` 补齐 `short[]`、`float[]`、`double[]`、`boolean[]` 的 `isEmpty/isNotEmpty`；原有 `byte[]`、`int[]`、`char[]`、`long[]` 保持不变。
- `IOUtil` 新增 `isEmpty(ByteArrayOutputStream)` / `isNotEmpty(ByteArrayOutputStream)`，兼容 `null` 与零字节。

已回扫 fx-base（26 个源码文件）：

- `DBObjectList`、`DBDataUtil`、`TerminalManager`、`TerminalSession`、`TerminalView`、`HexView`、`WindowIdentity`、`XServer`、`ClipboardBridge`、`DropBridge`、`XkbExtension`、`InputHandlers`、`ResourceHandlers`、`Keymap`、`Picture` 等改用 `ArrayUtil.isEmpty/isNotEmpty`。
- `XkbMap`、`WebSocketListener` 的 `ByteArrayOutputStream.size() == 0` 改用 `IOUtil.isEmpty`。
- 未按“未使用变量”删除 primitive 数组本身；`byte[]` 等 primitive 数组现在有对应工具入口。

### 4.3 `StringBuilder` / `StringBuffer` 空判断（已补充能力并回扫）

原问题：`StringUtil.isEmpty(String)` 不适用于字符序列构建器；为了套工具调用 `toString()` 会产生额外分配。

已补充（`base` 仓库 `base-common`）：

- `StringUtil.isEmpty(CharSequence)` / `isNotEmpty(CharSequence)`，内部用 `length() == 0`，与既有 `String` 重载语义一致。

已回扫 fx-base：

- `DBSqlGenerator`（2 处）、`JdbcDriverUtil`（2 处）、`DBUtil`、`DBDataCsvTypeFileReader`、`Editor`、`FileChooserUtil`（2 处）、`SVGLoader`、`TerminalCommandHandler`、`ClientConnection`（2 处）改用 `StringUtil.isEmpty/isNotEmpty`。
- `String` 实参仍绑定到原有 `isEmpty(String)` 重载，行为不变。

### 4.4 领域对象的 `isEmpty()` 不属于集合判断

代表：`Rectangle.isEmpty()`（`DamageExtension`、`RfbSession`）、`Region.isEmpty()`、`XkbMap` 的协议位判断等。这些是领域语义，不是字符串/集合空判断，保留原写法。

### 4.5 `FileChooserUtil.formatSize(long)` 与 `NumberUtil.formatSize(long)` 输出不同

文件：`fx-plus/src/main/java/cn/oyzh/fx/plus/chooser/FileChooserUtil.java`

| 输入 | `FileChooserUtil.formatSize` | `NumberUtil.formatSize` |
|---|---|---|
| 1536 | `1.5 KB` | `1.5KB` |
| 10 MB 边界 | 小于 10 用 1 位小数，否则整数 | 直接 `double` 字符串 |
| 超大值 | 支持到 EB | 到 TB 为止 |

这是 UI 文案格式差异，直接替换会改变可见文本；需要产品/使用方确认统一目标后再改。

### 4.6 UI 日期格式器保留自建 `SimpleDateFormat` / `DateTimeFormatter`

文件：`DateTextField`、`DateTimeTextField`、`TimeTextField` 及其 Skin。

`base-common` 的 `DateHelper` 提供“当前时间格式化/解析”的便捷方法，但这些控件需要按用户指定的任意 pattern 构造 `DateTimeFormatter`/`SimpleDateFormat`，没有等价工具入口。保留自建格式器。

### 4.7 `DBClient` 旧重载的弃用警告

编译输出 10 条 `未使用 @Deprecated 对已过时的项目进行批注`（`DBClient.java` 的 1172、1579、1975、2182、2346、2854、3426、3478、4487、4673 行附近）。这是上轮对象化改造中按项目约定“旧代码整段注释保留、待清理”留下的形态，属于已知架构过渡状态，不在本次工具对齐范围内。

### 4.8 其他轻量候选

- `VFlow.java` 局部变量 `r`、`Rdp.java` 局部变量 `len`：位于第三方包名下，且 `getLittleEndian16()` 有推进读取位置的副作用，不能按“未使用变量”简单删除。
- 全模块约 122 处 `printStackTrace()`：既有日志风格不统一，但涉及异常处理策略和大量文件，未在本轮统一；如要整改建议单独制定“日志/异常上报”规范。
- `Objects.equals` 在多个模块用于通用对象比较：`base-common` 的 `StringUtil.equals` 仅针对字符串，不能等价替换，保留 JDK 写法。
- 中文异常信息扫描：本轮对 `cn.oyzh.fx.*` 主源码执行 `throw new XxxException("中文")` 扫描，结果 0 条；上轮已完成英文化。

---

## 5. 验证结果

| 验证 | 结果 |
|---|---|
| `mvn -o test-compile`（fx-base 全 10 个模块） | **BUILD SUCCESS**，全部模块编译与测试编译通过 |
| `mvn -o -pl fx-db test` | 53 个测试，51 通过，2 失败；失败均为既有 `DataHandlerProcessedTest` 的 `List12` vs `ArrayList` 断言，与本轮改动无关 |
| `mvn -o -pl fx-plus -Dtest=FileChooserLogicTest,DigitalFormatBigIntegerTest,ThemeUtilTest test` | 41 个测试全部通过 |
| `mvn -o -pl base-common -Dtest=ArrayUtilTest,IOUtilTest,StringUtilTest test` | 13 个测试全部通过（新增 `ArrayUtilTest` 3 项、`IOUtilTest` 2 项，扩展 `StringUtilTest` 2 项） |
| `mvn -o -pl base-common install -DskipTests` | **BUILD SUCCESS**，新工具已安装到本地仓库供 fx-base 编译 |
| `git diff --check`（两仓库） | 无空白错误 |

说明：工作区文件行尾为 LF，Git 配置会在下次落盘时转换为 CRLF；diff 显示的是逐行改动，未发生整文件换行重写。

---

## 6. 后续建议

1. primitive 数组与字节流判断已在 4.2 处理完毕；`base-common` 的 `ArrayUtil`/`IOUtil` 均可直接使用。
2. `FileChooserUtil.formatSize` 与 `NumberUtil.formatSize` 的 UI 展示差异需要确认目标格式；确认后可删除本地实现。
3. 待旧 API 清理阶段统一处理 `DBClient` 注释残留与 `@Deprecated` 警告。
4. vendored 包不建议逐行对齐 base-common；升级上游版本时一并同步更合适。

package cn.oyzh.fx.plus.chooser.demo;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.plus.FXStyle;
import cn.oyzh.fx.plus.chooser.FileChooserMode;
import cn.oyzh.fx.plus.chooser.FileChooserOption;
import cn.oyzh.fx.plus.chooser.FileChooserView;
import cn.oyzh.fx.plus.chooser.FileExtensionFilter;
import cn.oyzh.fx.plus.chooser.FilePicker;
import cn.oyzh.fx.plus.font.FontManager;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.ThemeStyle;
import cn.oyzh.fx.plus.theme.Themes;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.i18n.I18nManager;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 文件选择器测试台
 * <p>
 * 直接运行本类（或 {@link FilePickerDemoLauncher}）即可打开测试窗口：
 * 顶部可切换主题与字号，验证选择器对主题/字体的自适应；中间为预设场景与自定义参数的入口；
 * 底部显示每次选择的结果。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FilePickerDemo extends Application {

    /**
     * 结果输出
     */
    private TextArea output;

    /**
     * 状态栏
     */
    private Label status;

    /**
     * 模式选择
     */
    private ComboBox<FileChooserMode> modeBox;

    /**
     * 多选
     */
    private CheckBox multipleBox;

    /**
     * 排斥
     */
    private CheckBox exclusiveBox;

    /**
     * 显示隐藏
     */
    private CheckBox hiddenBox;

    /**
     * 过滤器
     */
    private ComboBox<String> filterBox;

    /**
     * 初始目录
     */
    private TextField dirField;

    /**
     * 过滤器预设
     */
    private final Map<String, List<FileExtensionFilter>> filterPresets = new LinkedHashMap<>();

    /**
     * 说明文本
     */
    private Label descLabel;

    /**
     * 提示文本
     */
    private Label tipsLabel;

    @Override
    public void start(Stage stage) {
        // 应用区域、字体、主题，与正式应用一致
        I18nManager.apply(Locale.SIMPLIFIED_CHINESE);
        FontManager.apply(Font.font(FontManager.defaultFontFamily, 13));
        ThemeManager.apply(Themes.PRIMER_LIGHT);
        FXUtil.disableCSSLogger();

        this.initFilterPresets();

        VBox root = new VBox(12);
        root.setPadding(new Insets(16));
        root.getStylesheets().add(FXStyle.FX_BASE);

        root.getChildren().addAll(
                this.buildHeader(),
                this.buildAppearanceBar(),
                new Separator(),
                this.buildPresetArea(stage),
                this.buildCustomArea(stage),
                new Separator(),
                this.buildOutputArea()
        );
        VBox.setVgrow(root.getChildren().get(root.getChildren().size() - 1), Priority.ALWAYS);

        Scene scene = new Scene(root, 880, 860);
        // 文本宽度随窗口变化，保证自动换行而不是被截断
        this.descLabel.prefWidthProperty().bind(scene.widthProperty().subtract(56));
        this.descLabel.maxWidthProperty().bind(scene.widthProperty().subtract(56));
        this.tipsLabel.prefWidthProperty().bind(scene.widthProperty().subtract(56));
        this.tipsLabel.maxWidthProperty().bind(scene.widthProperty().subtract(56));
        stage.setMinWidth(820);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.setTitle("FX 文件选择器 · 测试台");
        stage.show();
        this.status.setText("就绪：选择任一预设，或调整参数后点击“打开选择器”");
    }

    /**
     * 初始化过滤器预设
     */
    private void initFilterPresets() {
        this.filterPresets.put("所有文件 (*.*)", List.of(new FileExtensionFilter("所有文件 (*.*)", "*.*")));
        this.filterPresets.put("文本 (*.txt, *.md, *.log)",
                List.of(new FileExtensionFilter("文本", "*.txt", "*.md", "*.log")));
        this.filterPresets.put("图片 (*.png, *.jpg, *.jpeg, *.gif, *.webp)",
                List.of(new FileExtensionFilter("图片", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")));
        this.filterPresets.put("压缩包 (*.zip, *.rar, *.7z, *.tar, *.gz)",
                List.of(new FileExtensionFilter("压缩包", "*.zip", "*.rar", "*.7z", "*.tar", "*.gz")));
        this.filterPresets.put("SQL (*.sql)", List.of(new FileExtensionFilter("SQL 脚本", "*.sql")));
        this.filterPresets.put("多过滤器（文本 + 图片）", List.of(
                new FileExtensionFilter("文本", "*.txt", "*.md"),
                new FileExtensionFilter("图片", "*.png", "*.jpg")));
    }

    /**
     * 构建头部
     *
     * @return 头部
     */
    private VBox buildHeader() {
        Label title = new Label("跨平台文件选择器 · 测试台");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label desc = new Label("纯 JavaFX 实现：文件 / 目录 / 混合三种模式，多选为独立参数，混合模式可开启排斥；界面自动适配应用主题与字体。");
        desc.setWrapText(true);
        desc.setMinWidth(0);
        desc.setMaxWidth(Double.MAX_VALUE);
        // 不允许被父容器压缩，避免换行后的文字被裁掉
        desc.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        Label tips = new Label("交互：单击选中，双击目录进入、双击文件直接确定；多选模式下按住左键拖动可框选（Ctrl 追加）；"
                + "Enter 确定，Esc 取消，Backspace 上级，F5 刷新，Ctrl+A 全选，Ctrl+L 编辑路径；"
                + "右键可选定、重命名、删除、新建；工具栏可新建文件/文件夹。"
                + "“保存 · 文件”为保存模式：输入文件名后确定，返回目标路径，已存在时先确认覆盖。");
        tips.setWrapText(true);
        tips.setMinWidth(0);
        tips.setMaxWidth(Double.MAX_VALUE);
        tips.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        tips.setStyle("-fx-opacity: 0.7;");
        this.descLabel = desc;
        this.tipsLabel = tips;
        VBox box = new VBox(4, title, desc, tips);
        box.setFillWidth(true);
        return box;
    }

    /**
     * 构建外观工具栏
     *
     * @return 工具栏
     */
    private HBox buildAppearanceBar() {
        ComboBox<ThemeStyle> themeBox = new ComboBox<>();
        themeBox.getItems().addAll(Themes.allThemes());
        themeBox.setPrefWidth(240);
        themeBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ThemeStyle theme) {
                if (theme == null) {
                    return "";
                }
                return theme.getName() + (theme.isDarkMode() ? "（暗色）" : "（亮色）");
            }

            @Override
            public ThemeStyle fromString(String string) {
                return null;
            }
        });
        themeBox.getSelectionModel().select(Themes.PRIMER_LIGHT);
        themeBox.setOnAction(event -> {
            ThemeStyle theme = themeBox.getSelectionModel().getSelectedItem();
            if (theme != null) {
                ThemeManager.apply(theme);
                this.status.setText("已切换主题：" + theme.getName());
            }
        });

        ComboBox<Double> fontBox = new ComboBox<>();
        fontBox.getItems().addAll(11.0, 12.0, 13.0, 14.0, 15.0, 16.0, 18.0, 20.0);
        fontBox.getSelectionModel().select(Double.valueOf(13));
        fontBox.setPrefWidth(90);
        fontBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Double value) {
                return value == null ? "" : String.valueOf(value.intValue());
            }

            @Override
            public Double fromString(String string) {
                return null;
            }
        });
        fontBox.setOnAction(event -> {
            Double size = fontBox.getSelectionModel().getSelectedItem();
            if (size != null) {
                FontManager.apply(Font.font(FontManager.defaultFontFamily, size));
                this.status.setText("已切换字号：" + size.intValue() + "px（选择器会同步字号）");
            }
        });

        HBox bar = new HBox(8, new Label("主题"), themeBox, new Label("字号"), fontBox);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    /**
     * 构建预设区域
     *
     * @param owner 父窗口
     * @return 区域
     */
    private VBox buildPresetArea(Stage owner) {
        Label label = new Label("预设场景（点击即打开选择器）");
        label.setStyle("-fx-font-weight: bold;");

        Button fileSingle = new Button("文件 · 单选");
        fileSingle.setOnAction(event -> this.run("文件·单选", new FileChooserOption(FileChooserMode.FILE), owner));

        Button fileMultiple = new Button("文件 · 多选");
        fileMultiple.setOnAction(event -> this.run("文件·多选",
                new FileChooserOption(FileChooserMode.FILE).setMultiple(true), owner));

        Button fileFilter = new Button("文件 · 仅文本");
        fileFilter.setOnAction(event -> this.run("文件·仅文本",
                new FileChooserOption(FileChooserMode.FILE).setMultiple(true)
                        .addFilter("文本", "*.txt", "*.md", "*.log"), owner));

        Button dirSingle = new Button("目录 · 单选");
        dirSingle.setOnAction(event -> this.run("目录·单选",
                new FileChooserOption(FileChooserMode.DIRECTORY), owner));

        Button dirMultiple = new Button("目录 · 多选");
        dirMultiple.setOnAction(event -> this.run("目录·多选",
                new FileChooserOption(FileChooserMode.DIRECTORY).setMultiple(true), owner));

        Button mixed = new Button("混合 · 多选");
        mixed.setOnAction(event -> this.run("混合·多选",
                new FileChooserOption(FileChooserMode.MIXED).setMultiple(true), owner));

        Button mixedExclusive = new Button("混合 · 多选 · 排斥");
        mixedExclusive.setOnAction(event -> this.run("混合·多选·排斥",
                new FileChooserOption(FileChooserMode.MIXED).setMultiple(true).setExclusive(true), owner));

        Button gridView = new Button("网格 · 多选");
        gridView.setOnAction(event -> this.run("网格·多选",
                new FileChooserOption(FileChooserMode.MIXED).setMultiple(true)
                        .setView(FileChooserView.GRID), owner));

        Button save = new Button("保存 · 文件");
        save.setOnAction(event -> this.runSave(owner));

        HBox first = new HBox(8, fileSingle, fileMultiple, fileFilter, dirSingle);
        HBox second = new HBox(8, dirMultiple, mixed, mixedExclusive);
        HBox third = new HBox(8, gridView, save);
        first.setAlignment(Pos.CENTER_LEFT);
        second.setAlignment(Pos.CENTER_LEFT);
        third.setAlignment(Pos.CENTER_LEFT);
        return new VBox(8, label, first, second, third);
    }

    /**
     * 构建自定义参数区域
     *
     * @param owner 父窗口
     * @return 区域
     */
    private VBox buildCustomArea(Stage owner) {
        Label label = new Label("自定义参数");
        label.setStyle("-fx-font-weight: bold;");

        this.modeBox = new ComboBox<>();
        this.modeBox.getItems().addAll(FileChooserMode.values());
        this.modeBox.getSelectionModel().select(FileChooserMode.MIXED);
        this.modeBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(FileChooserMode mode) {
                if (mode == null) {
                    return "";
                }
                return switch (mode) {
                    case FILE -> "文件模式";
                    case DIRECTORY -> "目录模式";
                    case MIXED -> "混合模式";
                };
            }

            @Override
            public FileChooserMode fromString(String string) {
                return null;
            }
        });

        this.multipleBox = new CheckBox("多选");
        this.exclusiveBox = new CheckBox("排斥（仅混合模式生效）");
        this.hiddenBox = new CheckBox("显示隐藏项");

        this.filterBox = new ComboBox<>();
        this.filterBox.getItems().addAll(this.filterPresets.keySet());
        this.filterBox.getSelectionModel().selectFirst();
        this.filterBox.setPrefWidth(280);

        this.dirField = new TextField();
        this.dirField.setPromptText("初始目录（留空则使用上次访问目录或桌面）");
        this.dirField.setMaxWidth(Double.MAX_VALUE);
        Button pickDir = new Button("选择…");
        pickDir.setOnAction(event -> {
            File dir = FilePicker.chooseDirectory(owner, "选择初始目录", this.dirField.getText());
            if (dir != null) {
                this.dirField.setText(dir.getAbsolutePath());
            }
        });

        // 模式切换时同步排斥复选框可用状态
        this.modeBox.setOnAction(event -> this.syncExclusive());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(new Label("模式"), 0, 0);
        grid.add(this.modeBox, 1, 0);
        grid.add(this.multipleBox, 2, 0);
        grid.add(this.exclusiveBox, 3, 0);
        grid.add(new Label("过滤器"), 0, 1);
        grid.add(this.filterBox, 1, 1, 2, 1);
        grid.add(this.hiddenBox, 3, 1);
        grid.add(new Label("初始目录"), 0, 2);
        grid.add(this.dirField, 1, 2, 2, 1);
        grid.add(pickDir, 3, 2);
        grid.setMaxWidth(Double.MAX_VALUE);
        javafx.scene.layout.ColumnConstraints nameColumn = new javafx.scene.layout.ColumnConstraints();
        nameColumn.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        javafx.scene.layout.ColumnConstraints valueColumn = new javafx.scene.layout.ColumnConstraints();
        valueColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(new javafx.scene.layout.ColumnConstraints(), nameColumn, valueColumn, new javafx.scene.layout.ColumnConstraints());

        Button open = new Button("打开选择器");
        open.setDefaultButton(true);
        open.setOnAction(event -> this.runCustom(owner));

        HBox footer = new HBox(8, open);
        footer.setAlignment(Pos.CENTER_LEFT);
        return new VBox(8, label, grid, footer);
    }

    /**
     * 构建输出区域
     *
     * @return 区域
     */
    private VBox buildOutputArea() {
        Label label = new Label("选择结果");
        label.setStyle("-fx-font-weight: bold;");
        this.output = new TextArea();
        this.output.setEditable(false);
        this.output.setWrapText(false);
        this.output.setPromptText("这里显示每次选择的结果");
        VBox.setVgrow(this.output, Priority.ALWAYS);

        Button clear = new Button("清空");
        clear.setOnAction(event -> this.output.clear());

        this.status = new Label("就绪");
        this.status.setStyle("-fx-opacity: 0.75;");

        HBox bar = new HBox(8, this.status, new Label(), clear);
        HBox.setHgrow(bar.getChildren().get(1), Priority.ALWAYS);
        bar.setAlignment(Pos.CENTER_LEFT);
        return new VBox(6, label, this.output, bar);
    }

    /**
     * 同步排斥复选框状态
     */
    private void syncExclusive() {
        boolean mixed = this.modeBox.getSelectionModel().getSelectedItem() == FileChooserMode.MIXED;
        this.exclusiveBox.setDisable(!mixed);
        if (!mixed) {
            this.exclusiveBox.setSelected(false);
        }
    }

    /**
     * 以自定义参数打开选择器
     *
     * @param owner 父窗口
     */
    private void runCustom(Stage owner) {
        FileChooserMode mode = this.modeBox.getSelectionModel().getSelectedItem();
        FileChooserOption option = new FileChooserOption(mode)
                .setMultiple(this.multipleBox.isSelected())
                .setExclusive(this.exclusiveBox.isSelected())
                .setShowHidden(this.hiddenBox.isSelected())
                .setConfirmText("使用选中项");
        List<FileExtensionFilter> filters = this.filterPresets.get(this.filterBox.getSelectionModel().getSelectedItem());
        option.setFilters(filters);
        String dir = this.dirField.getText();
        if (dir != null && !dir.isBlank()) {
            option.setInitialDirectory(dir);
        }
        String title = switch (mode) {
            case FILE -> "自定义 · 选择文件";
            case DIRECTORY -> "自定义 · 选择目录";
            case MIXED -> "自定义 · 选择文件或目录";
        };
        option.setTitle(title);
        this.run("自定义(" + mode + ", 多选=" + option.isMultiple()
                + ", 排斥=" + option.isExclusive() + ")", option, owner);
    }

    /**
     * 以保存模式打开选择器，并把演示内容写入目标文件
     *
     * @param owner 父窗口
     */
    private void runSave(Stage owner) {
        FileChooserOption option = new FileChooserOption(FileChooserMode.FILE)
                .setSave(true)
                .setTitle("保存文件")
                .setInitialFileName("demo-save.txt")
                .setConfirmText("保存")
                .addFilter("文本 (*.txt)", "*.txt")
                .addFilter("所有文件 (*.*)", "*.*");
        long start = System.currentTimeMillis();
        File file = FilePicker.save(option, owner);
        long cost = System.currentTimeMillis() - start;

        StringBuilder builder = new StringBuilder();
        builder.append("=== 保存·文件 ===\n");
        builder.append("模式：FILE，保存模式：true，耗时：").append(cost).append("ms\n");
        if (file == null) {
            builder.append("结果：已取消（null）\n\n");
            this.status.setText("已取消：保存·文件");
        } else {
            builder.append("目标路径：").append(file.getAbsolutePath()).append("\n");
            String content = "FX 文件选择器 · 保存测试（演示内容）\n时间："
                    + java.time.LocalDateTime.now().withNano(0) + "\n";
            try {
                Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
                builder.append("写入：成功，").append(Files.size(file.toPath())).append(" 字节\n");
                this.status.setText("已保存：" + file.getName() + "，耗时 " + cost + "ms");
            } catch (Exception ex) {
                builder.append("写入：失败（").append(ex.getMessage()).append("）\n");
                this.status.setText("写入失败：" + file.getName());
            }
            builder.append("\n");
        }
        this.output.appendText(builder.toString());
        System.out.print(builder);
    }

    /**
     * 打开选择器并输出结果
     *
     * @param scene 场景名称
     * @param option 配置
     * @param owner  父窗口
     */
    private void run(String scene, FileChooserOption option, Stage owner) {
        long start = System.currentTimeMillis();
        List<File> files = FilePicker.show(option, owner);
        long cost = System.currentTimeMillis() - start;
        this.append(scene, option, files, cost);
    }

    /**
     * 追加输出
     *
     * @param scene  场景名称
     * @param option 配置
     * @param files  结果
     * @param cost   耗时
     */
    private void append(String scene, FileChooserOption option, List<File> files, long cost) {
        StringBuilder builder = new StringBuilder();
        builder.append("=== ").append(scene).append(" ===\n");
        builder.append("模式：").append(option.getMode())
                .append("，多选：").append(option.isMultiple())
                .append("，排斥：").append(option.isExclusive())
                .append("，耗时：").append(cost).append("ms\n");
        if (CollectionUtil.isEmpty(files)) {
            builder.append("结果：已取消（null）\n\n");
            this.status.setText("已取消：" + scene);
        } else {
            builder.append("结果：共 ").append(files.size()).append(" 项\n");
            for (File file : files) {
                builder.append("  ").append(file.isDirectory() ? "[目录] " : "[文件] ")
                        .append(file.getAbsolutePath());
                if (file.isFile()) {
                    builder.append("  (").append(file.length()).append(" 字节)");
                }
                builder.append("\n");
            }
            builder.append("\n");
            this.status.setText("完成：" + scene + "，共 " + files.size() + " 项，耗时 " + cost + "ms");
        }
        this.output.appendText(builder.toString());
        System.out.print(builder);
    }

    /**
     * 启动入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(args);
    }
}

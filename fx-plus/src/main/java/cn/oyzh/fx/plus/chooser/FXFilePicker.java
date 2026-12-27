package cn.oyzh.fx.plus.chooser;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.gui.svg.glyph.ICloudSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.PickedSVGGlyph;
import cn.oyzh.fx.plus.gui.text.field.ClearableTextField;
import cn.oyzh.fx.plus.FXConst;
import cn.oyzh.fx.plus.FXStyle;
import cn.oyzh.fx.plus.controls.FXHeaderBar;
import cn.oyzh.fx.plus.controls.svg.SVGGlyph;
import cn.oyzh.fx.plus.font.FontAdapter;
import cn.oyzh.fx.plus.font.FontManager;
import cn.oyzh.fx.plus.information.MessageBox;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.ThemeStyle;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.fx.plus.util.IconUtil;
import cn.oyzh.fx.plus.window.FXStageStyle;
import cn.oyzh.fx.plus.window.StageAdapter;
import cn.oyzh.fx.plus.window.StageManager;
import cn.oyzh.i18n.I18nHelper;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.awt.Desktop;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * 跨平台文件选择器（JavaFX 实现，不依赖任何系统原生对话框）
 * <p>
 * 支持文件、目录、混合三种选择模式；多选为独立参数；混合模式下可开启排斥模式（文件与目录互斥选择）。
 * 界面完全由 JavaFX 绘制，自适应应用的主题（AtlantaFX 颜色变量）与字体设置，因此在 Windows、Linux、macOS
 * 上表现一致，且支持暗色/亮色以及自定义主题。
 * <p>
 * 交互约定：
 * <ul>
 *     <li>单击选中条目，双击目录进入目录，双击文件直接确定；</li>
 *     <li>文件模式下目录仅用于导航，选中目录时确定按钮不可用；</li>
 *     <li>目录模式下文件不可选，未选中任何条目时返回当前目录；</li>
 *     <li>混合模式下文件与目录都可以选中，排斥模式开启时二者不能同时选中；</li>
 *     <li>多选模式下，按住鼠标左键拖动可框选条目（按住 Ctrl 追加到已有选中）；</li>
 *     <li>快捷键：Enter 确定、Esc 取消、Backspace 返回上级、F5 刷新、Ctrl+A 全选、Ctrl+L 编辑路径。</li>
 * </ul>
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FXFilePicker extends Stage implements StageAdapter {

    /**
     * 样式文件
     */
    private static final String CSS = "/fx-plus/css/fx-file-picker.css";

    /**
     * 默认宽度
     */
    private static final double DEFAULT_WIDTH = 1000;

    /**
     * 默认高度
     */
    private static final double DEFAULT_HEIGHT = 680;

    /**
     * 图标尺寸
     */
    private static final double ICON_SIZE = 16;

    /**
     * 菜单图标尺寸
     */
    private static final double MENU_ICON_SIZE = 14;

    /**
     * 框选的起始判定距离（像素），小于该距离视为点击
     */
    private static final double DRAG_THRESHOLD = 3;

    /**
     * 路径栏高度（像素）。面包屑与编辑态输入框必须同高，切换时路径栏高度保持不变，
     * 避免下方列表上下跳动。
     */
    private static final double PATH_BAR_HEIGHT = 36;

    /**
     * 配置
     */
    private final FileChooserOption option;

    /**
     * 选择模式
     */
    private final FileChooserMode mode;

    /**
     * 是否多选
     */
    private final boolean multiple;

    /**
     * 是否排斥（混合模式下的文件/目录互斥）
     */
    private final boolean exclusive;

    /**
     * 结果
     */
    private List<File> result;

    /**
     * 根节点
     */
    private PickerRoot root;

    /**
     * 表格（列表视图）
     */
    private TableView<FileChooserEntry> table;

    /**
     * 列表空白处右键菜单
     */
    private ContextMenu blankContextMenu;

    /**
     * 网格视图容器（FlowPane 承载网格单元格）
     */
    private javafx.scene.layout.FlowPane gridPane;

    /**
     * 网格视图滚动容器
     */
    private ScrollPane gridScroll;

    /**
     * 当前内容视图
     */
    private FileChooserView view = FileChooserView.LIST;

    /**
     * 框选矩形（浮于表格之上，随拖动实时变化）
     */
    private Rectangle marquee;

    /**
     * 是否正在框选
     */
    private boolean marqueeActive;

    /**
     * 框选起点 X（表格本地坐标）
     */
    private double marqueeStartX;

    /**
     * 框选起点 Y（表格本地坐标）
     */
    private double marqueeStartY;

    /**
     * 框选可用区域的顶部（表头下沿，表格本地坐标）
     */
    private double marqueeTop;

    /**
     * 框选开始时已选中的条目（按住 Ctrl 拖动时保留）
     */
    private List<FileChooserEntry> marqueeBase;

    /**
     * 位置列表
     */
    private ListView<PlaceItem> placesView;

    /**
     * 搜索框
     */
    private ClearableTextField searchField;

    /**
     * 路径输入框（与面包屑切换显示）
     */
    private ClearableTextField pathField;

    /**
     * 编辑路径按钮
     */
    private Button editPathButton;

    /**
     * 标题栏
     */
    private FXHeaderBar headerBar;

    /**
     * 内联命名条（新建/重命名共用）
     */
    private HBox renameBar;

    /**
     * 内联命名的输入框
     */
    private TextField renameField;

    /**
     * 内联命名的提示标签
     */
    private Label renameLabel;

    /**
     * 重命名目标，为空表示新建
     */
    private File renameTarget;

    /**
     * 正在新建的是否为目录
     */
    private boolean renameCreateDirectory;

    /**
     * 右键菜单
     */
    private ContextMenu contextMenu;

    /**
     * 是否处于路径编辑状态
     */
    private boolean editingPath;

    /**
     * 网格视图中上次点击的条目索引（用于 Shift 范围选择）
     */
    private int gridAnchorIndex = -1;

    /**
     * 内容视图切换下拉框
     */
    private ComboBox<FileChooserView> viewBox;

    /**
     * 分组方式下拉框
     */
    private ComboBox<FileChooserUtil.FileGroupMode> groupBox;

    /**
     * 当前分组方式
     */
    private FileChooserUtil.FileGroupMode groupMode = FileChooserUtil.FileGroupMode.NONE;

    /**
     * 分组标题与条目的分组序号，用于排序时保持分组结构
     */
    private final Map<FileChooserEntry, Integer> entryGroupIndex = new IdentityHashMap<>();

    /**
     * 是否正在同步视图下拉框，避免选中事件递归
     */
    private boolean updatingView;

    /**
     * 名称输入框
     */
    private TextField nameField;

    /**
     * 过滤器下拉框
     */
    private ComboBox<FileExtensionFilter> filterBox;

    /**
     * 隐藏项复选框
     */
    private CheckBox hiddenBox;

    /**
     * 面包屑容器
     */
    private HBox crumbBox;

    /**
     * 面包屑滚动容器
     */
    private ScrollPane crumbPane;

    /**
     * 上一级
     */
    private Button upButton;

    /**
     * 后退
     */
    private Button backButton;

    /**
     * 前进
     */
    private Button forwardButton;

    /**
     * 刷新
     */
    private Button refreshButton;

    /**
     * 确定
     */
    private Button okButton;

    /**
     * 取消
     */
    private Button cancelButton;

    /**
     * 选中信息
     */
    private Label statusLabel;

    /**
     * 数量信息
     */
    private Label countLabel;

    /**
     * 提示信息
     */
    private Label hintLabel;

    /**
     * 当前展示的条目
     */
    private final ObservableList<FileChooserEntry> items = FXCollections.observableArrayList();

    /**
     * 全部条目（未经搜索过滤）
     */
    private final List<FileChooserEntry> allItems = new ArrayList<>();

    /**
     * 当前选中项（顺序即返回顺序）
     */
    private final ObservableList<FileChooserEntry> selection = FXCollections.observableArrayList();

    /**
     * 后退栈
     */
    private final Deque<File> backStack = new ArrayDeque<>();

    /**
     * 前进栈
     */
    private final Deque<File> forwardStack = new ArrayDeque<>();

    /**
     * 当前目录
     */
    private File currentDirectory;

    /**
     * 是否正在调整选中（避免选中逻辑递归）
     */
    private boolean adjustingSelection;

    /**
     * 是否正在同步位置列表（避免循环导航）
     */
    private boolean adjustingPlaces;

    /**
     * 是否正在更新名称输入框（避免用户输入被覆盖）
     */
    private boolean updatingName;

    /**
     * 最近交互的条目，用于排斥模式下确定保留哪种类型
     */
    private FileChooserEntry lastInteracted;

    /**
     * 初始选中的文件（当初始目录指向一个文件时）
     */
    private File initialSelectionFile;

    /**
     * 是否正在修正排斥模式下的选中项
     */
    private boolean fixingSelection;

    /**
     * 排斥模式下需要保留的类型（true 保留目录，false 保留文件）
     */
    private Boolean exclusiveKeep;

    /**
     * 是否为保存模式
     */
    private boolean save;

    /**
     * 构造文件选择器
     *
     * @param option 配置
     * @param owner  父窗口
     */
    public FXFilePicker(FileChooserOption option, Window owner) {
        this.option = option == null ? new FileChooserOption() : option;
        this.save = this.option.isSave();
        // 保存模式只支持单文件
        this.mode = this.save ? FileChooserMode.FILE : this.option.getMode();
        this.multiple = !this.save && this.option.isMultiple();
        this.exclusive = !this.save && this.option.isExclusive();
        this.view = this.option.getView() == null ? FileChooserView.LIST : this.option.getView();
        // 使用扩展标题栏，标题栏与内容融为一体
        this.initStyle(FXStageStyle.EXTENDED.toStageStyle());
        this.buildUi();
        this.initStage(owner);
        this.navigate(this.resolveStartDirectory(), false);
        this.autoSelectInitialFile();
        this.initSaveName();
    }

    /**
     * 初始化舞台
     *
     * @param owner 父窗口
     */
    private void initStage(Window owner) {
        // 注册舞台引用，保证主题、字体变更时能实时刷新本窗口
        this.setProp(StageManager.REF_ATTR, this);
        this.setTitle(this.resolveTitle());
        if (owner != null) {
            this.initOwner(owner);
            this.initModality(Modality.WINDOW_MODAL);
        } else {
            this.initModality(Modality.APPLICATION_MODAL);
        }
        this.setResizable(true);
        this.setWidth(DEFAULT_WIDTH);
        this.setHeight(DEFAULT_HEIGHT);
        this.setMinWidth(760);
        this.setMinHeight(480);
        Image appIcon = this.resolveAppIcon();
        if (appIcon != null) {
            this.getIcons().setAll(appIcon);
        }
        // 居中于父窗口
        this.setOnShown(event -> {
            double width = this.getWidth();
            double height = this.getHeight();
            if (owner != null && owner.isShowing()) {
                this.setX(owner.getX() + (owner.getWidth() - width) / 2);
                this.setY(owner.getY() + (owner.getHeight() - height) / 2);
            } else {
                this.centerOnScreen();
            }
            // 保存模式聚焦文件名，其余情况由表格接收焦点，便于键盘操作
            if (this.save && this.nameField != null) {
                this.nameField.requestFocus();
                this.nameField.selectAll();
            } else {
                this.viewRequestFocus();
            }
        });
        // 重新获得焦点时刷新常用位置，覆盖使用中插入 SD 卡 / 挂载镜像的场景
        this.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                this.refreshPlaces();
            }
        });
    }

    /**
     * 应用标题栏图标
     */
    private void applyHeaderIcon() {
        Image icon = this.resolveAppIcon();
        if (icon == null || this.headerBar == null) {
            return;
        }
        ImageView view = new ImageView(icon);
        view.setFitHeight(ICON_SIZE);
        view.setPreserveRatio(true);
        this.headerBar.setIcon(view);
    }

    /**
     * 解析应用图标，优先取应用图标，未设置时沿用主窗口的图标
     *
     * @return 图标，无可用图标时返回 null
     */
    private Image resolveAppIcon() {
        if (StringUtil.isNotBlank(FXConst.appIcon())) {
            try {
                Image icon = IconUtil.getIcon(FXConst.appIcon());
                if (icon != null) {
                    return icon;
                }
            } catch (Exception ignored) {
                // 图标加载失败按无图标处理
            }
        }
        Stage primary = StageManager.getPrimaryStage();
        if (primary != null && !primary.getIcons().isEmpty()) {
            return primary.getIcons().get(0);
        }
        return null;
    }

    /**
     * 获取标题
     *
     * @return 标题
     */
    private String resolveTitle() {
        if (StringUtil.isNotBlank(this.option.getTitle())) {
            return this.option.getTitle();
        }
        if (this.save) {
            return I18nHelper.saveFile();
        }
        if (this.mode == FileChooserMode.DIRECTORY) {
            return FilePickerI18n.chooseDirectory();
        }
        if (this.mode == FileChooserMode.MIXED) {
            return FilePickerI18n.chooseMixed();
        }
        return I18nHelper.chooseFile();
    }

    /**
     * 构建界面
     */
    private void buildUi() {
        PickerRoot root = new PickerRoot();
        root.getStyleClass().add("fx-file-picker");
        root.setSpacing(0);

        // 扩展标题栏，与应用内其它窗口保持一致的一体化外观
        this.headerBar = new FXHeaderBar();
        this.headerBar.getStyleClass().add("fc-header");
        this.headerBar.setTitle(this.resolveTitle());
        // 标题栏图标：优先使用应用图标，未设置时继承主窗口图标
        this.applyHeaderIcon();

        root.getChildren().addAll(
                this.headerBar,
                this.buildToolbar(),
                this.buildPathBar(),
                this.buildBody(),
                this.buildFooter()
        );
        Scene scene = new Scene(root);
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE && !this.hasShowingPopup()) {
                if (this.editingPath) {
                    // 先退出路径编辑，不关闭窗口
                    this.endPathEdit();
                } else if (this.isRenaming()) {
                    // 先退出内联命名，不关闭窗口
                    this.cancelInlineEdit();
                } else {
                    this.cancel();
                }
                event.consume();
            }
        });
        // Ctrl+L 打开路径输入
        root.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (new KeyCodeCombination(KeyCode.L, KeyCombination.CONTROL_DOWN).match(event)
                    && !this.isTyping()) {
                this.beginPathEdit();
                event.consume();
            }
        });
        // 松开鼠标（含在窗口外松开）都要结束框选，避免框选框残留
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> this.endMarquee());
        root.getStylesheets().add(FXStyle.FX_BASE);
        root.getStylesheets().add(CSS);
        this.setScene(scene);
        this.root = root;
        // 应用主题
        StageAdapter.super.applyTheme();
        // 应用字体
        root.changeFont(FontManager.currentFont());
    }

    /**
     * 焦点是否在文本输入组件中
     *
     * @return 结果
     */
    private boolean isTyping() {
        Node focus = this.getScene() == null ? null : this.getScene().getFocusOwner();
        return focus instanceof javafx.scene.control.TextInputControl;
    }

    /**
     * 构建工具栏
     *
     * @return 工具栏
     */
    private Node buildToolbar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("fc-toolbar");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setSpacing(4);

        this.upButton = this.iconButton("/fx-svg/parent-dir.svg", FilePickerI18n.parent(), event -> this.goUp());
        this.backButton = this.iconButton("/fx-svg/arrow-left-line.svg", FilePickerI18n.back(), event -> this.goBack());
        this.forwardButton = this.iconButton("/fx-svg/arrow-right-line.svg", FilePickerI18n.forward(), event -> this.goForward());
        this.refreshButton = this.iconButton("/fx-svg/reload.svg", I18nHelper.refresh(), event -> this.reload());

        // 新建操作
        Button newFolderButton = this.iconButton("/fx-svg/file/folder-add.svg",
                FilePickerI18n.newFolder(), event -> this.beginCreate(true));
        newFolderButton.setId("fc-new-folder");
        Button newFileButton = this.iconButton("/fx-svg/file/file-add.svg",
                FilePickerI18n.newFile(), event -> this.beginCreate(false));
        newFileButton.setId("fc-new-file");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // 可清除的搜索框
        this.searchField = new ClearableTextField();
        this.searchField.getStyleClass().add("fc-search");
        this.searchField.setPromptText(I18nHelper.search());
        this.searchField.setPrefWidth(190);
        this.searchField.textProperty().addListener((observable, oldValue, newValue) -> this.applySearch(newValue));

        this.hiddenBox = new CheckBox(FilePickerI18n.showHidden());
        this.hiddenBox.getStyleClass().add("fc-hidden-check");
        this.hiddenBox.setSelected(this.option.isShowHidden());
        this.hiddenBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            this.option.setShowHidden(newValue);
            this.reload();
        });

        // 内容视图切换：下拉框（列表 / 网格），默认列表
        this.viewBox = new ComboBox<>(FXCollections.observableArrayList(FileChooserView.values()));
        this.viewBox.getStyleClass().add("fc-view-box");
        this.viewBox.setId("fc-view-box");
        // 固定宽度，避免选中不同视图（或多语言文案）时下拉框及工具栏被撑大
        this.viewBox.setPrefWidth(100);
        this.viewBox.setMinWidth(Region.USE_PREF_SIZE);
        this.viewBox.setMaxWidth(Region.USE_PREF_SIZE);
        this.viewBox.setFocusTraversable(false);
        this.viewBox.setTooltip(new Tooltip(I18nHelper.view()));
        this.viewBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(FileChooserView view) {
                if (view == FileChooserView.GRID) {
                    return I18nHelper.grid();
                }
                return I18nHelper.list();
            }

            @Override
            public FileChooserView fromString(String string) {
                return null;
            }
        });
        this.viewBox.getSelectionModel().select(this.view);
        this.viewBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!this.updatingView && newValue != null) {
                this.switchView(newValue);
            }
        });

        // 分组方式：不分组 / 类别 / 类型
        this.groupBox = new ComboBox<>(FXCollections.observableArrayList(FileChooserUtil.FileGroupMode.values()));
        this.groupBox.getStyleClass().add("fc-group-box");
        this.groupBox.setId("fc-group-box");
        this.groupBox.setPrefWidth(90);
        this.groupBox.setMinWidth(Region.USE_PREF_SIZE);
        this.groupBox.setMaxWidth(Region.USE_PREF_SIZE);
        this.groupBox.setFocusTraversable(false);
        this.groupBox.setTooltip(new Tooltip(I18nHelper.category()));
        this.groupBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(FileChooserUtil.FileGroupMode mode) {
                return FilePickerI18n.groupModeLabel(mode);
            }

            @Override
            public FileChooserUtil.FileGroupMode fromString(String string) {
                return null;
            }
        });
        this.groupBox.getSelectionModel().select(this.groupMode);
        this.groupBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                this.groupMode = newValue;
                this.applySearch(this.searchField == null ? null : this.searchField.getText());
            }
        });

        bar.getChildren().addAll(
                this.upButton,
                this.backButton,
                this.forwardButton,
                this.refreshButton,
                this.separator(),
                newFolderButton,
                newFileButton,
                spacer,
                this.searchField,
                this.separator(),
                this.groupBox,
                this.viewBox,
                this.hiddenBox
        );
        return bar;
    }

    /**
     * 构建路径栏
     *
     * @return 路径栏
     */
    private Node buildPathBar() {
        this.crumbBox = new HBox();
        this.crumbBox.setSpacing(2);
        this.crumbBox.setAlignment(Pos.CENTER_LEFT);
        this.crumbBox.setPadding(new Insets(0, 4, 0, 4));
        // 双击路径栏空白处进入路径编辑
        this.crumbBox.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2
                    && event.getTarget() == this.crumbBox) {
                this.beginPathEdit();
            }
        });

        this.crumbPane = new ScrollPane(this.crumbBox);
        this.crumbPane.getStyleClass().add("fc-crumb-scroll");
        this.crumbPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        this.crumbPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        this.crumbPane.setFitToHeight(true);
        this.crumbPane.setPannable(true);
        this.crumbPane.setPrefHeight(PATH_BAR_HEIGHT);
        this.crumbPane.setMinHeight(PATH_BAR_HEIGHT);
        this.crumbPane.setMaxHeight(PATH_BAR_HEIGHT);
        HBox.setHgrow(this.crumbPane, Priority.ALWAYS);

        // 路径输入框：与面包屑互斥显示，可直接输入绝对路径或相对路径跳转
        this.pathField = new ClearableTextField();
        this.pathField.getStyleClass().add("fc-path-field");
        // 与面包屑同高，切换编辑态时路径栏高度不变，避免下方列表跳动
        this.pathField.setPrefHeight(PATH_BAR_HEIGHT);
        this.pathField.setMinHeight(PATH_BAR_HEIGHT);
        this.pathField.setMaxHeight(PATH_BAR_HEIGHT);
        this.pathField.setPromptText(FilePickerI18n.pathPrompt());
        this.pathField.setVisible(false);
        this.pathField.setManaged(false);
        this.pathField.setOnAction(event -> this.commitPathEdit());
        this.pathField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                this.endPathEdit();
                event.consume();
            }
        });
        HBox.setHgrow(this.pathField, Priority.ALWAYS);

        this.editPathButton = this.iconButton("/fx-svg/edit.svg", FilePickerI18n.editPath(), event -> {
            if (this.editingPath) {
                this.commitPathEdit();
            } else {
                this.beginPathEdit();
            }
        });
        this.editPathButton.getStyleClass().add("fc-edit-path");

        HBox bar = new HBox(this.crumbPane, this.pathField, this.editPathButton);
        bar.getStyleClass().add("fc-pathbar");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setSpacing(4);
        return bar;
    }

    /**
     * 进入路径编辑状态
     */
    private void beginPathEdit() {
        if (this.editingPath || this.pathField == null || this.crumbPane == null) {
            return;
        }
        this.editingPath = true;
        this.pathField.setText(this.currentDirectory == null ? "" : this.currentDirectory.getAbsolutePath());
        this.pathField.setVisible(true);
        this.pathField.setManaged(true);
        this.crumbPane.setVisible(false);
        this.crumbPane.setManaged(false);
        this.pathField.requestFocus();
        this.pathField.selectAll();
    }

    /**
     * 提交路径编辑
     */
    private void commitPathEdit() {
        if (!this.editingPath) {
            return;
        }
        String text = this.pathField.getText();
        File file = FileChooserUtil.resolve(text, this.currentDirectory);
        if (file == null) {
            this.setHint(FilePickerI18n.cannotAccess());
            this.pathField.requestFocus();
            return;
        }
        this.endPathEdit();
        if (file.isDirectory()) {
            this.navigate(file);
        } else {
            this.navigate(file.getParentFile());
            this.selectFile(file);
        }
    }

    /**
     * 退出路径编辑状态
     */
    private void endPathEdit() {
        this.editingPath = false;
        if (this.pathField != null) {
            this.pathField.setVisible(false);
            this.pathField.setManaged(false);
        }
        if (this.crumbPane != null) {
            this.crumbPane.setVisible(true);
            this.crumbPane.setManaged(true);
        }
        this.viewRequestFocus();
    }

    /**
     * 构建主体区域
     *
     * @return 主体区域
     */
    private Node buildBody() {
        SplitPane split = new SplitPane();
        split.getStyleClass().add("fc-body");
        split.getItems().addAll(this.buildPlaces(), this.buildTableArea());
        split.setDividerPositions(0.15);
        VBox.setVgrow(split, Priority.ALWAYS);
        return split;
    }

    /**
     * 构建位置列表
     *
     * @return 位置列表
     */
    private Node buildPlaces() {
        this.placesView = new ListView<>();
        this.placesView.getStyleClass().add("fc-places");
        this.placesView.setPrefWidth(160);
        this.placesView.setMinWidth(120);
        this.placesView.setCellFactory(view -> new PlaceCell());
        this.placesView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!this.adjustingPlaces && newValue != null && newValue.getDirectory() != null) {
                this.navigate(newValue.getDirectory());
            }
        });
        this.placesView.getItems().setAll(this.buildPlaceItems());
        return this.placesView;
    }

    /**
     * 构建位置条目
     *
     * @return 位置条目列表
     */
    private List<PlaceItem> buildPlaceItems() {
        List<PlaceItem> places = new ArrayList<>();
        for (FileChooserUtil.Place place : FileChooserUtil.placeItems()) {
            places.add(new PlaceItem(this.placeLabel(place), place.getDirectory(),
                    place.getIconPath(), place.getType()));
        }
        return places;
    }

    /**
     * 刷新位置列表
     * <p>
     * 窗口重新获得焦点时重新枚举驱动器与挂载卷（如使用中插入 SD 卡），位置没有变化时不重建列表，
     * 避免打断当前选中项。
     */
    private void refreshPlaces() {
        if (this.placesView == null) {
            return;
        }
        List<PlaceItem> places = this.buildPlaceItems();
        List<PlaceItem> current = this.placesView.getItems();
        if (places.size() == current.size()) {
            boolean same = true;
            for (int i = 0; i < places.size(); i++) {
                PlaceItem item = places.get(i);
                PlaceItem old = current.get(i);
                if (!Objects.equals(item.getLabel(), old.getLabel())
                        || item.getType() != old.getType()
                        || !FileChooserUtil.isSameFile(item.getDirectory(), old.getDirectory())) {
                    same = false;
                    break;
                }
            }
            if (same) {
                return;
            }
        }
        this.adjustingPlaces = true;
        try {
            this.placesView.getItems().setAll(places);
        } finally {
            this.adjustingPlaces = false;
        }
        this.syncPlaces();
    }

    /**
     * 位置名称
     * <p>
     * 由界面层按类型翻译，驱动器、已挂载卷与网络位置使用系统提供的显示名。
     *
     * @param place 位置
     * @return 名称
     */
    private String placeLabel(FileChooserUtil.Place place) {
        return switch (place.getType()) {
            case HOME -> FilePickerI18n.home();
            case DESKTOP -> FilePickerI18n.desktop();
            case DOCUMENT -> FilePickerI18n.document();
            case DOWNLOAD -> FilePickerI18n.download();
            case MUSIC -> FilePickerI18n.music();
            case VIDEO -> FilePickerI18n.video();
            case PICTURE -> FilePickerI18n.picture();
            case CLOUD -> FilePickerI18n.iCloudDrive();
            case DRIVE, VOLUME, NETWORK -> place.getLabel();
        };
    }

    /**
     * 构建表格区域
     *
     * @return 表格区域
     */
    private Node buildTableArea() {
        this.table = new TableView<>(this.items);
        this.table.setId("fc-table");
        this.table.getStyleClass().add("fc-table");
        this.table.setEditable(false);
        this.table.setFixedCellSize(30);
        this.table.getSelectionModel().setSelectionMode(this.multiple
                ? javafx.scene.control.SelectionMode.MULTIPLE
                : javafx.scene.control.SelectionMode.SINGLE);
        this.table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        this.table.setPlaceholder(new Label(FilePickerI18n.emptyDirectory()));

        // 名称列
        TableColumn<FileChooserEntry, FileChooserEntry> nameColumn = new TableColumn<>(I18nHelper.name());
        nameColumn.setId("fc-col-name");
        nameColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        nameColumn.setCellFactory(column -> new NameCell());
        nameColumn.setMinWidth(220);
        nameColumn.setPrefWidth(360);
        nameColumn.setSortable(true);
        nameColumn.setComparator(this.entryComparator(FileChooserUtil.comparator()));

        // 大小列
        TableColumn<FileChooserEntry, FileChooserEntry> sizeColumn = new TableColumn<>(I18nHelper.size());
        sizeColumn.setId("fc-col-size");
        sizeColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        sizeColumn.setCellFactory(column -> new TextCell(Pos.CENTER_RIGHT, FileChooserEntry::getSizeText));
        sizeColumn.setPrefWidth(100);
        sizeColumn.setMinWidth(70);
        sizeColumn.setMaxWidth(150);
        sizeColumn.setSortable(true);
        sizeColumn.setComparator(this.entryComparator(Comparator.comparingLong(FileChooserEntry::getSize)));
        sizeColumn.getStyleClass().add("fc-align-right");

        // 类型列
        TableColumn<FileChooserEntry, FileChooserEntry> typeColumn = new TableColumn<>(I18nHelper.type());
        typeColumn.setId("fc-col-type");
        typeColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        typeColumn.setCellFactory(column -> new TextCell(Pos.CENTER_LEFT, FileChooserEntry::getTypeText));
        typeColumn.setPrefWidth(130);
        typeColumn.setMinWidth(90);
        typeColumn.setMaxWidth(200);
        typeColumn.setSortable(true);
        typeColumn.setComparator(this.entryComparator(
                Comparator.comparing(FileChooserEntry::getTypeText, String.CASE_INSENSITIVE_ORDER)));

        // 修改时间列
        TableColumn<FileChooserEntry, FileChooserEntry> modifiedColumn = new TableColumn<>(I18nHelper.updateTime());
        modifiedColumn.setId("fc-col-modified");
        modifiedColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        modifiedColumn.setCellFactory(column -> new TextCell(Pos.CENTER_LEFT, FileChooserEntry::getLastModifiedText));
        modifiedColumn.setPrefWidth(150);
        modifiedColumn.setMinWidth(120);
        modifiedColumn.setMaxWidth(200);
        modifiedColumn.setSortable(true);
        modifiedColumn.setComparator(this.entryComparator(Comparator.comparingLong(FileChooserEntry::getLastModified)));

        this.table.getColumns().addAll(nameColumn, sizeColumn, typeColumn, modifiedColumn);
        this.table.setRowFactory(view -> this.createRow());
        this.table.setContextMenu(this.buildContextMenu());
        this.blankContextMenu = this.buildBlankContextMenu();
        // 空白处按住左键拖动可框选条目
        this.table.addEventFilter(MouseEvent.MOUSE_PRESSED, this::onTablePressed);
        this.table.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::onTableDragged);
        this.table.getSelectionModel().getSelectedItems().addListener((ListChangeListener<FileChooserEntry>) change -> {
            if (!this.adjustingSelection) {
                this.syncSelection();
            }
        });
        this.table.setOnKeyPressed(this::handleViewKey);

        // 列表、网格与框选层叠放，框选层只负责绘制矩形，不参与鼠标事件
        StackPane content = new StackPane(this.table, this.buildGridView(), this.buildMarqueeLayer());
        content.getStyleClass().add("fc-table-content");
        VBox box = new VBox(content, this.buildRenameBar(), this.buildStatusBar());
        box.getStyleClass().add("fc-table-area");
        VBox.setVgrow(content, Priority.ALWAYS);
        this.applyViewVisibility();
        return box;
    }

    /**
     * 内容视图通用键盘处理（列表与网格共用）
     *
     * @param event 键盘事件
     */
    private void handleViewKey(javafx.scene.input.KeyEvent event) {
        KeyCode code = event.getCode();
        if (code == KeyCode.ENTER) {
            this.confirm();
            event.consume();
        } else if (code == KeyCode.BACK_SPACE) {
            if (!(event.getTarget() instanceof javafx.scene.control.TextInputControl)) {
                this.goUp();
                event.consume();
            }
        } else if (code == KeyCode.F5) {
            this.reload();
            event.consume();
        } else if (new KeyCodeCombination(KeyCode.A, KeyCombination.CONTROL_DOWN).match(event)) {
            // 右键菜单不再提供全选，快捷键保留该能力
            this.selectAll();
            event.consume();
        } else if (code == KeyCode.ESCAPE) {
            this.cancel();
            event.consume();
        }
    }

    /**
     * 构建网格视图
     *
     * @return 网格视图滚动容器
     */
    private Node buildGridView() {
        this.gridPane = new javafx.scene.layout.FlowPane(10, 10);
        this.gridPane.getStyleClass().add("fc-grid-pane");
        this.gridPane.setPadding(new Insets(12));
        this.gridScroll = new ScrollPane(this.gridPane);
        this.gridScroll.setId("fc-grid-scroll");
        this.gridScroll.getStyleClass().add("fc-grid-scroll");
        this.gridScroll.setFitToWidth(true);
        this.gridScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        this.gridScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        this.gridScroll.setContextMenu(this.buildContextMenu());
        // 网格条目随 items 变化重建
        this.items.addListener((ListChangeListener<FileChooserEntry>) change -> this.rebuildGridCells());
        this.gridScroll.setOnKeyPressed(this::handleViewKey);
        return this.gridScroll;
    }

    /**
     * 应用当前视图的可见性
     */
    private void applyViewVisibility() {
        boolean grid = this.view == FileChooserView.GRID;
        if (this.table != null) {
            this.table.setVisible(!grid);
            this.table.setManaged(!grid);
        }
        if (this.gridScroll != null) {
            this.gridScroll.setVisible(grid);
            this.gridScroll.setManaged(grid);
        }
        if (grid) {
            this.rebuildGridCells();
        }
    }

    /**
     * 切换到指定内容视图
     *
     * @param view 内容视图
     */
    private void switchView(FileChooserView view) {
        if (view == null || view == this.view) {
            return;
        }
        this.view = view;
        if (this.viewBox != null && this.viewBox.getSelectionModel().getSelectedItem() != view) {
            this.updatingView = true;
            try {
                this.viewBox.getSelectionModel().select(view);
            } finally {
                this.updatingView = false;
            }
        }
        this.applyViewVisibility();
        this.updateBlockedStyles();
        if (view == FileChooserView.GRID) {
            this.gridScroll.requestFocus();
        } else {
            this.table.requestFocus();
        }
    }

    /**
     * 构建框选层
     *
     * @return 框选层
     */
    private Node buildMarqueeLayer() {
        this.marquee = new Rectangle();
        this.marquee.getStyleClass().add("fc-marquee");
        this.marquee.setManaged(false);
        this.marquee.setVisible(false);
        this.marquee.setMouseTransparent(true);
        Pane layer = new Pane(this.marquee);
        layer.setMouseTransparent(true);
        layer.setPickOnBounds(false);
        // 与表格同尺寸叠放，保证矩形坐标与表格本地坐标一致
        layer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        return layer;
    }

    /**
     * 表格按下：判断是否开始框选
     *
     * @param event 鼠标事件
     */
    private void onTablePressed(MouseEvent event) {
        // 单选框选没有意义，且会与单击选中的行为冲突
        if (!this.multiple || this.marquee == null || event.getButton() != MouseButton.PRIMARY
                || event.isShiftDown() || event.isAltDown() || event.isMetaDown()) {
            return;
        }
        // 表头、滚动条等区域保持各自的原有交互
        if (this.isNonContentArea(event.getTarget())) {
            return;
        }
        Point2D point = this.table.sceneToLocal(event.getSceneX(), event.getSceneY());
        this.marqueeTop = this.tableContentTop();
        if (point.getY() < this.marqueeTop) {
            return;
        }
        this.marqueeActive = true;
        this.marqueeStartX = point.getX();
        this.marqueeStartY = point.getY();
        // 按住 Ctrl 拖动时在已有选中项上追加
        this.marqueeBase = event.isControlDown() ? this.selectedEntries() : List.of();
        // 这里只记录起点，选中变化留给拖动事件处理，单击的默认行为保持不变
    }

    /**
     * 表格拖动：更新框选矩形与选中项
     *
     * @param event 鼠标事件
     */
    private void onTableDragged(MouseEvent event) {
        if (!this.marqueeActive || this.marquee == null) {
            return;
        }
        Point2D point = this.table.sceneToLocal(event.getSceneX(), event.getSceneY());
        this.updateMarquee(point.getX(), point.getY());
        event.consume();
    }

    /**
     * 结束框选
     */
    private void endMarquee() {
        if (!this.marqueeActive) {
            return;
        }
        this.marqueeActive = false;
        this.marqueeBase = null;
        if (this.marquee != null) {
            this.marquee.setVisible(false);
        }
        // 拖动过程只更新选中模型，松开后统一同步界面状态，避免频繁刷新表格
        this.syncSelection();
    }

    /**
     * 更新框选矩形，并同步框选范围内的选中项
     *
     * @param x 当前鼠标位置 X（表格本地坐标）
     * @param y 当前鼠标位置 Y（表格本地坐标）
     */
    private void updateMarquee(double x, double y) {
        double left = Math.max(0, Math.min(this.marqueeStartX, x));
        double right = Math.min(this.table.getWidth(), Math.max(this.marqueeStartX, x));
        double top = Math.max(this.marqueeTop, Math.min(this.marqueeStartY, y));
        double bottom = Math.min(this.table.getHeight(), Math.max(this.marqueeStartY, y));
        double width = right - left;
        double height = bottom - top;
        if (width < DRAG_THRESHOLD && height < DRAG_THRESHOLD) {
            // 位移太小，仍按单击处理，不动选中项
            this.marquee.setVisible(false);
            return;
        }
        this.marquee.setX(left);
        this.marquee.setY(top);
        this.marquee.setWidth(Math.max(width, 1));
        this.marquee.setHeight(Math.max(height, 1));
        this.marquee.setVisible(true);
        this.selectRows(this.rowsInRect(left, top, Math.max(right, left + 1),
                Math.max(bottom, top + 1)), this.marqueeBase);
    }

    /**
     * 框选矩形覆盖到的行序号
     *
     * @param left   左边界
     * @param top    上边界
     * @param right  右边界
     * @param bottom 下边界
     * @return 行序号（升序）
     */
    private List<Integer> rowsInRect(double left, double top, double right, double bottom) {
        List<Integer> indices = new ArrayList<>();
        for (Node node : this.table.lookupAll(".table-row-cell")) {
            if (!(node instanceof TableRow<?> rawRow) || rawRow.isEmpty() || rawRow.getItem() == null) {
                continue;
            }
            // 目录模式下文件不可选、过滤器不匹配的条目不可选，框选时直接跳过
            FileChooserEntry entry = (FileChooserEntry) rawRow.getItem();
            if ((!this.mode.isFileSelectable() && !entry.isDirectory()) || this.isUnmatched(entry)) {
                continue;
            }
            Bounds bounds = this.table.sceneToLocal(rawRow.localToScene(rawRow.getBoundsInLocal()));
            if (bounds.getMaxY() <= top || bounds.getMinY() >= bottom) {
                continue;
            }
            if (bounds.getMaxX() <= left || bounds.getMinX() >= right) {
                continue;
            }
            indices.add(rawRow.getIndex());
        }
        Collections.sort(indices);
        return indices;
    }

    /**
     * 按行序号设置选中项
     *
     * @param indices 行序号
     * @param base    需要保留的已有选中项
     */
    private void selectRows(List<Integer> indices, List<FileChooserEntry> base) {
        this.adjustingSelection = true;
        try {
            this.table.getSelectionModel().clearSelection();
            if (base != null) {
                for (FileChooserEntry entry : base) {
                    if (entry.isGroupHeader()) {
                        continue;
                    }
                    int index = this.items.indexOf(entry);
                    if (index >= 0) {
                        this.table.getSelectionModel().select(index);
                    }
                }
            }
            for (Integer index : indices) {
                FileChooserEntry entry = index >= 0 && index < this.items.size() ? this.items.get(index) : null;
                if (entry != null && !entry.isGroupHeader()) {
                    this.table.getSelectionModel().select(index);
                }
            }
        } finally {
            this.adjustingSelection = false;
        }
    }

    /**
     * 命中区域是否为表格的非内容部分（表头、滚动条等）
     *
     * @param target 事件目标
     * @return 结果
     */
    private boolean isNonContentArea(Object target) {
        Node node = target instanceof Node ? (Node) target : null;
        while (node != null && node != this.table) {
            for (String style : node.getStyleClass()) {
                if ("column-header".equals(style) || "scroll-bar".equals(style)
                        || "filler".equals(style) || "show-hide-columns-button".equals(style)) {
                    return true;
                }
            }
            node = node.getParent();
        }
        return false;
    }

    /**
     * 表格内容区顶部（表头下沿）
     *
     * @return Y 坐标
     */
    private double tableContentTop() {
        Node header = this.table.lookup(".column-header-background");
        if (header == null) {
            return 0;
        }
        Bounds bounds = this.table.sceneToLocal(header.localToScene(header.getBoundsInLocal()));
        return bounds.getMaxY();
    }

    /**
     * 构建内联命名条（新建、重命名共用）
     *
     * @return 命名条
     */
    private Node buildRenameBar() {
        this.renameLabel = new Label();
        this.renameLabel.getStyleClass().add("fc-rename-label");

        this.renameField = new TextField();
        this.renameField.getStyleClass().add("fc-rename-field");
        HBox.setHgrow(this.renameField, Priority.ALWAYS);
        this.renameField.setOnAction(event -> this.commitInlineEdit());
        this.renameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                this.cancelInlineEdit();
                event.consume();
            }
        });

        Button ok = new Button(I18nHelper.ok());
        ok.getStyleClass().addAll("fc-inline-button", "fc-inline-ok");
        ok.setOnAction(event -> this.commitInlineEdit());

        Button cancel = new Button(I18nHelper.cancel());
        cancel.getStyleClass().add("fc-inline-button");
        cancel.setOnAction(event -> this.cancelInlineEdit());

        this.renameBar = new HBox(8, this.renameLabel, this.renameField, ok, cancel);
        this.renameBar.getStyleClass().add("fc-rename-bar");
        this.renameBar.setAlignment(Pos.CENTER_LEFT);
        this.renameBar.setVisible(false);
        this.renameBar.setManaged(false);
        return this.renameBar;
    }

    /**
     * 构建右键菜单
     *
     * @return 菜单
     */
    private ContextMenu buildContextMenu() {
        // 选定是选择器的主操作，放在最上面
        MenuItem select = this.menuItem(FilePickerI18n.select(), new PickedSVGGlyph(String.valueOf(MENU_ICON_SIZE)),
                event -> this.confirmCurrentSelection());
        MenuItem open = this.menuItem(FilePickerI18n.open(), "/fx-svg/folder.svg", event -> this.openSelection());
        MenuItem rename = this.menuItem(FilePickerI18n.rename(), "/fx-svg/edit.svg",
                event -> this.beginRename(this.renameCandidate()));
        MenuItem delete = this.menuItem(FilePickerI18n.delete(), "/fx-svg/delete.svg",
                event -> this.deleteSelection());
        // 常用文件操作
        MenuItem copyFile = this.menuItem(FilePickerI18n.copyFile(), "/fx-svg/copy.svg",
                event -> this.copySelectedFiles());
        MenuItem copyPath = this.menuItem(FilePickerI18n.copyPath(), "/fx-svg/link.svg",
                event -> this.copySelectedPaths());
        MenuItem reveal = this.menuItem(FilePickerI18n.reveal(), "/fx-svg/folder.svg",
                event -> this.revealSelection());
        MenuItem openWith = this.menuItem(FilePickerI18n.openWith(), "/fx-svg/open.svg",
                event -> this.openSelectionWithDefaultApp());
        MenuItem newFolder = this.menuItem(FilePickerI18n.newFolder(), "/fx-svg/file/folder-add.svg",
                event -> this.beginCreate(true));
        MenuItem newFile = this.menuItem(FilePickerI18n.newFile(), "/fx-svg/file/file-add.svg",
                event -> this.beginCreate(false));
        MenuItem refresh = this.menuItem(I18nHelper.refresh(), "/fx-svg/reload.svg", event -> this.reload());

        ContextMenu menu = new ContextMenu(
                select,
                open,
                new SeparatorMenuItem(),
                rename,
                delete,
                new SeparatorMenuItem(),
                copyFile,
                copyPath,
                reveal,
                openWith,
                new SeparatorMenuItem(),
                newFolder,
                newFile,
                new SeparatorMenuItem(),
                refresh
        );
        menu.getStyleClass().add("fc-context-menu");
        menu.setOnShowing(event -> {
            int count = this.selectedEntries().size();
            boolean hasSelection = count > 0;
            boolean single = count == 1;
            boolean singleFile = single && !this.selectedEntries().get(0).isDirectory();
            select.setDisable(!hasSelection || !this.canConfirm());
            open.setDisable(!single);
            rename.setDisable(!single);
            delete.setDisable(!hasSelection);
            copyFile.setDisable(!hasSelection);
            copyPath.setDisable(!hasSelection);
            reveal.setDisable(!single);
            openWith.setDisable(!singleFile);
        });
        this.contextMenu = menu;
        return menu;
    }

    /**
     * 创建菜单项
     *
     * @param text   文本
     * @param icon   图标
     * @param action 动作
     * @return 菜单项
     */
    private MenuItem menuItem(String text, String icon, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        return this.menuItem(text, new SVGGlyph(icon, MENU_ICON_SIZE), action);
    }

    /**
     * 创建菜单项
     *
     * @param text    文本
     * @param graphic 图标组件
     * @param action  动作
     * @return 菜单项
     */
    private MenuItem menuItem(String text, Node graphic, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        MenuItem item = new MenuItem(text);
        item.setGraphic(graphic);
        item.setOnAction(action);
        return item;
    }

    /**
     * 把选中项复制到系统剪贴板（可在系统文件管理器中粘贴）
     */
    private void copySelectedFiles() {
        List<FileChooserEntry> selected = this.selectedEntries();
        if (selected.isEmpty()) {
            return;
        }
        List<File> files = new ArrayList<>(selected.size());
        for (FileChooserEntry entry : selected) {
            files.add(entry.getFile());
        }
        try {
            ClipboardContent content = new ClipboardContent();
            content.putFiles(files);
            Clipboard.getSystemClipboard().setContent(content);
        } catch (Exception | Error ex) {
            this.setHint(FilePickerI18n.actionFailed());
        }
    }

    /**
     * 把选中项的绝对路径复制到系统剪贴板
     */
    private void copySelectedPaths() {
        List<FileChooserEntry> selected = this.selectedEntries();
        if (selected.isEmpty()) {
            return;
        }
        List<File> files = new ArrayList<>(selected.size());
        for (FileChooserEntry entry : selected) {
            files.add(entry.getFile());
        }
        try {
            ClipboardContent content = new ClipboardContent();
            content.putString(FileChooserUtil.pathsText(files));
            Clipboard.getSystemClipboard().setContent(content);
        } catch (Exception | Error ex) {
            this.setHint(FilePickerI18n.actionFailed());
        }
    }

    /**
     * 在系统文件管理器中定位选中项
     */
    private void revealSelection() {
        FileChooserEntry entry = this.renameCandidate();
        if (entry == null) {
            return;
        }
        File file = entry.getFile();
        try {
            if (OSUtil.isWindows()) {
                // explorer 的 /select 参数要求路径与参数在同一项中
                new ProcessBuilder("explorer.exe", "/select," + file.getAbsolutePath()).start();
                return;
            }
            if (OSUtil.isMacOS()) {
                new ProcessBuilder("open", "-R", file.getAbsolutePath()).start();
                return;
            }
            // 其它平台直接打开所在目录
            File directory = file.isDirectory() ? file : file.getParentFile();
            if (directory == null || !Desktop.isDesktopSupported()) {
                this.setHint(FilePickerI18n.actionFailed());
                return;
            }
            Desktop.getDesktop().open(directory);
        } catch (Exception | Error ex) {
            this.setHint(FilePickerI18n.actionFailed());
        }
    }

    /**
     * 用系统默认程序打开选中的文件
     */
    private void openSelectionWithDefaultApp() {
        FileChooserEntry entry = this.renameCandidate();
        if (entry == null || entry.isDirectory()) {
            return;
        }
        try {
            if (!Desktop.isDesktopSupported()) {
                this.setHint(FilePickerI18n.actionFailed());
                return;
            }
            Desktop desktop = Desktop.getDesktop();
            if (!desktop.isSupported(Desktop.Action.OPEN)) {
                this.setHint(FilePickerI18n.actionFailed());
                return;
            }
            desktop.open(entry.getFile());
        } catch (Exception | Error ex) {
            this.setHint(FilePickerI18n.actionFailed());
        }
    }

    /**
     * 打开当前选中项（目录进入，文件直接确定）
     */
    private void openSelection() {
        List<FileChooserEntry> selected = this.selectedEntries();
        if (selected.size() != 1) {
            return;
        }
        FileChooserEntry entry = selected.get(0);
        if (entry.isDirectory()) {
            this.navigate(entry.getFile());
        } else if (this.mode.isFileSelectable()) {
            this.confirm();
        }
    }

    /**
     * 以当前选中项确定
     */
    private void confirmCurrentSelection() {
        if (this.selection.isEmpty()) {
            return;
        }
        this.confirm();
    }

    /**
     * 当前选中的条目
     *
     * @return 条目列表
     */
    private List<FileChooserEntry> selectedEntries() {
        if (this.view == FileChooserView.GRID) {
            return new ArrayList<>(this.selection);
        }
        if (this.table == null) {
            return List.of();
        }
        return new ArrayList<>(this.table.getSelectionModel().getSelectedItems());
    }

    /**
     * 可重命名的条目（单选时有效）
     *
     * @return 条目，不符合条件时返回 null
     */
    private FileChooserEntry renameCandidate() {
        List<FileChooserEntry> selected = this.selectedEntries();
        return selected.size() == 1 ? selected.get(0) : null;
    }

    /**
     * 开始重命名
     *
     * @param entry 条目
     */
    private void beginRename(FileChooserEntry entry) {
        if (entry == null || this.renameBar == null) {
            return;
        }
        this.renameTarget = entry.getFile();
        this.renameLabel.setText(FilePickerI18n.rename());
        this.renameField.setText(entry.getName());
        this.showInlineEdit();
    }

    /**
     * 开始新建
     *
     * @param directory 是否新建目录
     */
    private void beginCreate(boolean directory) {
        if (this.renameBar == null) {
            return;
        }
        if (this.currentDirectory == null || !this.currentDirectory.canWrite()) {
            this.setHint(FilePickerI18n.cannotWrite());
            return;
        }
        this.renameTarget = null;
        this.renameCreateDirectory = directory;
        this.renameLabel.setText(directory ? FilePickerI18n.newFolder() : FilePickerI18n.newFile());
        this.renameField.setText(directory ? FilePickerI18n.defaultFolderName() : FilePickerI18n.defaultFileName());
        this.showInlineEdit();
    }

    /**
     * 显示内联命名条
     */
    private void showInlineEdit() {
        this.renameBar.setVisible(true);
        this.renameBar.setManaged(true);
        this.renameField.requestFocus();
        this.renameField.selectAll();
    }

    /**
     * 是否处于内联编辑状态
     *
     * @return 结果
     */
    private boolean isRenaming() {
        return this.renameBar != null && this.renameBar.isVisible();
    }

    /**
     * 取消内联编辑
     */
    private void cancelInlineEdit() {
        this.renameTarget = null;
        if (this.renameBar != null) {
            this.renameBar.setVisible(false);
            this.renameBar.setManaged(false);
        }
        this.viewRequestFocus();
    }

    /**
     * 提交内联编辑（新建或重命名）
     */
    private void commitInlineEdit() {
        String name = this.renameField.getText();
        if (!FileChooserUtil.isValidName(name)) {
            this.setHint(FilePickerI18n.invalidName());
            return;
        }
        this.resetHint();
        File target;
        if (this.renameTarget == null) {
            target = this.renameCreateDirectory
                    ? FileChooserUtil.createDirectory(this.currentDirectory, name)
                    : FileChooserUtil.createFile(this.currentDirectory, name);
            if (target == null) {
                this.setHint(FilePickerI18n.createFailed());
                return;
            }
        } else {
            File source = this.renameTarget;
            if (!FileChooserUtil.rename(source, name)) {
                this.setHint(FilePickerI18n.renameFailed());
                return;
            }
            target = new File(source.getParentFile(), name.trim());
        }
        this.cancelInlineEdit();
        // 清空搜索条件，保证结果可见
        if (this.searchField != null && StringUtil.isNotBlank(this.searchField.getText())) {
            this.searchField.setText("");
        }
        this.reload();
        this.selectFile(target);
    }

    /**
     * 删除选中项（删除前确认，优先移入回收站）
     */
    private void deleteSelection() {
        List<FileChooserEntry> selected = this.selectedEntries();
        if (selected.isEmpty()) {
            return;
        }
        String content = selected.size() == 1
                ? FilePickerI18n.deleteConfirm(selected.get(0).getName())
                : FilePickerI18n.deleteConfirmMultiple(selected.size());
        if (!MessageBox.confirm(FilePickerI18n.delete(), content, this)) {
            return;
        }
        int failed = 0;
        for (FileChooserEntry entry : selected) {
            if (!FileChooserUtil.delete(entry.getFile())) {
                failed++;
            }
        }
        // 先刷新再提示，避免提示被刷新流程清空
        this.loadEntries();
        if (failed > 0) {
            this.setHint(FilePickerI18n.deleteFailed(failed));
        }
    }

    /**
     * 构建状态栏
     *
     * @return 状态栏
     */
    private Node buildStatusBar() {
        this.statusLabel = new Label();
        this.statusLabel.getStyleClass().add("fc-status-label");

        this.countLabel = new Label();
        this.countLabel.getStyleClass().add("fc-status-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(this.statusLabel, spacer, this.countLabel);
        bar.getStyleClass().add("fc-status");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setSpacing(8);
        return bar;
    }

    /**
     * 构建底部区域
     *
     * @return 底部区域
     */
    private Node buildFooter() {
        VBox footer = new VBox(8);
        footer.getStyleClass().add("fc-footer");

        // 第一行：名称 + 过滤器
        Label nameLabel = new Label(this.nameLabel());
        nameLabel.getStyleClass().add("fc-footer-label");

        this.nameField = new TextField();
        this.nameField.getStyleClass().add("fc-name-field");
        HBox.setHgrow(this.nameField, Priority.ALWAYS);
        this.nameField.setOnAction(event -> this.onNameFieldCommit());
        // 保存模式下文件名即结果，输入变化时同步确定按钮状态
        this.nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!this.updatingName) {
                this.updateConfirmState();
            }
        });

        Label filterLabel = new Label(FilePickerI18n.filters());
        filterLabel.getStyleClass().add("fc-footer-label");

        this.filterBox = new ComboBox<>();
        this.filterBox.getStyleClass().add("fc-filter");
        this.filterBox.setPrefWidth(210);
        this.filterBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(FileExtensionFilter filter) {
                return filter == null ? "" : filter.getDisplayName();
            }

            @Override
            public FileExtensionFilter fromString(String string) {
                return null;
            }
        });
        this.initFilters();
        this.filterBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> this.reload());
        this.filterBox.setDisable(!this.mode.isFileSelectable() || CollectionUtil.isEmpty(this.option.getFilters()));

        boolean showFilter = this.mode.isFileSelectable();
        filterLabel.setVisible(showFilter);
        filterLabel.setManaged(showFilter);
        this.filterBox.setVisible(showFilter);
        this.filterBox.setManaged(showFilter);
        HBox row1 = new HBox(8, nameLabel, this.nameField, filterLabel, this.filterBox);
        row1.setAlignment(Pos.CENTER_LEFT);

        // 第二行：提示 + 按钮
        this.hintLabel = new Label();
        this.hintLabel.getStyleClass().add("fc-hint");
        this.hintLabel.setWrapText(false);
        this.hintLabel.setMinWidth(0);
        this.hintLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(this.hintLabel, Priority.ALWAYS);

        this.cancelButton = new Button(I18nHelper.cancel());
        this.cancelButton.getStyleClass().add("fc-cancel");
        this.cancelButton.setOnAction(event -> this.cancel());

        this.okButton = new Button(StringUtil.isNotBlank(this.option.getConfirmText())
                ? this.option.getConfirmText() : (this.save ? I18nHelper.save() : I18nHelper.ok()));
        this.okButton.getStyleClass().add("fc-confirm");
        this.okButton.setDefaultButton(false);
        this.okButton.setOnAction(event -> this.confirm());

        HBox row2 = new HBox(8, this.hintLabel, this.cancelButton, this.okButton);
        row2.setAlignment(Pos.CENTER_LEFT);

        footer.getChildren().addAll(row1, row2);
        return footer;
    }

    /**
     * 初始化过滤器
     */
    private void initFilters() {
        this.filterBox.getItems().clear();
        List<FileExtensionFilter> filters = this.option.getFilters();
        if (CollectionUtil.isEmpty(filters)) {
            this.filterBox.getItems().add(FXChooserHelper.allExtensionFilter());
        } else {
            this.filterBox.getItems().addAll(filters);
        }
        this.filterBox.getSelectionModel().selectFirst();
    }

    /**
     * 名称标签文本
     *
     * @return 文本
     */
    private String nameLabel() {
        if (this.mode == FileChooserMode.DIRECTORY) {
            return I18nHelper.folder();
        }
        if (this.mode == FileChooserMode.MIXED) {
            return I18nHelper.name();
        }
        return I18nHelper.fileName();
    }

    /**
     * 创建表格行
     *
     * @return 表格行
     */
    private TableRow<FileChooserEntry> createRow() {
        TableRow<FileChooserEntry> row = new TableRow<>() {
            @Override
            protected void updateItem(FileChooserEntry item, boolean empty) {
                super.updateItem(item, empty);
                this.getStyleClass().remove("fc-blocked");
                this.getStyleClass().remove("fc-group-row");
                if (empty || item == null) {
                    return;
                }
                if (item.isGroupHeader()) {
                    this.getStyleClass().add("fc-group-row");
                } else if (isBlocked(item)) {
                    this.getStyleClass().add("fc-blocked");
                }
            }
        };
        row.setOnMousePressed(event -> {
            if (row.isEmpty() || row.getItem() == null || row.getItem().isGroupHeader()) {
                event.consume();
                return;
            }
            FileChooserEntry item = row.getItem();
            // 过滤器不匹配的条目置灰且不可选中
            if (this.isUnmatched(item)) {
                event.consume();
                return;
            }
            this.lastInteracted = item;
            if (event.getButton() == MouseButton.PRIMARY) {
                // 目录模式下文件不可选，忽略单击
                if (!this.mode.isFileSelectable() && !item.isDirectory()) {
                    event.consume();
                }
            }
        });
        row.setOnMouseClicked(event -> {
            if (row.isEmpty() || row.getItem() == null || row.getItem().isGroupHeader()) {
                event.consume();
                return;
            }
            if (event.getButton() != MouseButton.PRIMARY || event.getClickCount() != 2) {
                return;
            }
            FileChooserEntry item = row.getItem();
            if (this.isUnmatched(item)) {
                event.consume();
                return;
            }
            if (item.isDirectory()) {
                this.navigate(item.getFile());
            } else if (this.mode.isFileSelectable()) {
                this.table.getSelectionModel().clearSelection();
                this.table.getSelectionModel().select(item);
                this.confirm();
            }
        });
        // 右键时先选中该行，保证菜单作用于正确的条目
        row.setOnContextMenuRequested(event -> {
            if (row.isEmpty() || row.getItem() == null || row.getItem().isGroupHeader()) {
                if (this.blankContextMenu != null) {
                    this.blankContextMenu.show(row, event.getScreenX(), event.getScreenY());
                }
                event.consume();
                return;
            }
            // 过滤器不匹配的条目不可选中，右键菜单也没有可用动作
            if (this.isUnmatched(row.getItem())) {
                event.consume();
                return;
            }
            if (!row.isSelected()) {
                if (!this.multiple) {
                    this.table.getSelectionModel().clearSelection();
                }
                this.lastInteracted = row.getItem();
                this.table.getSelectionModel().select(row.getItem());
            }
        });
        return row;
    }

    /**
     * 条目是否被禁用（不可选择）
     *
     * @param item 条目
     * @return 结果
     */
    private boolean isBlocked(FileChooserEntry item) {
        if (item == null) {
            return false;
        }
        if (item.isGroupHeader()) {
            return true;
        }
        if (!this.mode.isFileSelectable() && !item.isDirectory()) {
            return true;
        }
        if (this.isUnmatched(item)) {
            return true;
        }
        if (this.exclusive && this.selection.size() > 0) {
            boolean selectedDirectory = this.selection.get(0).isDirectory();
            return selectedDirectory != item.isDirectory();
        }
        return false;
    }

    /**
     * 条目扩展名是否与当前过滤器不符（保留不匹配项时，这类条目置灰且不可选中）
     *
     * @param item 条目
     * @return 结果
     */
    private boolean isUnmatched(FileChooserEntry item) {
        if (!this.option.isListUnmatched() || item == null || item.isGroupHeader() || item.isDirectory()) {
            return false;
        }
        return !FileChooserUtil.matches(item, this.currentFilters());
    }

    /**
     * 清理选中集中的不匹配条目
     * <p>
     * 选中变更回调中不能直接修改选中模型，故异步清理，避免破坏 JavaFX 内部状态。
     */
    private void dropUnmatchedSelection() {
        if (this.table == null) {
            return;
        }
        Platform.runLater(() -> {
            this.adjustingSelection = true;
            try {
                List<FileChooserEntry> current = new ArrayList<>(this.table.getSelectionModel().getSelectedItems());
                for (FileChooserEntry item : current) {
                    if (this.isUnmatched(item)) {
                        int index = this.items.indexOf(item);
                        if (index >= 0) {
                            this.table.getSelectionModel().clearSelection(index);
                        }
                    }
                }
            } finally {
                this.adjustingSelection = false;
            }
            this.updateState();
        });
    }

    /**
     * 同步选中项
     * <p>
     * 排斥模式下，文件与目录不能同时被选中：当出现混合选中时，以最后一次交互的类型为准，
     * 异步清理另一类型的选中项（不能在选中变更回调中直接修改选中模型，否则会破坏 JavaFX 内部状态）。
     */
    private void syncSelection() {
        if (this.table == null || this.view == FileChooserView.GRID) {
            return;
        }
        List<FileChooserEntry> selected = new ArrayList<>(this.table.getSelectionModel().getSelectedItems());
        selected.removeIf(FileChooserEntry::isGroupHeader);
        // 保留不匹配项时，扩展名不符的条目不能进入选中集
        if (selected.removeIf(this::isUnmatched)) {
            this.dropUnmatchedSelection();
        }
        if (this.exclusive && selected.size() > 1) {
            boolean hasDirectory = selected.stream().anyMatch(FileChooserEntry::isDirectory);
            boolean hasFile = selected.stream().anyMatch(item -> !item.isDirectory());
            if (hasDirectory && hasFile) {
                if (this.lastInteracted != null && selected.contains(this.lastInteracted)) {
                    this.exclusiveKeep = this.lastInteracted.isDirectory();
                } else {
                    this.exclusiveKeep = selected.get(selected.size() - 1).isDirectory();
                }
                if (!this.fixingSelection) {
                    this.fixingSelection = true;
                    Platform.runLater(this::fixExclusiveSelection);
                }
                return;
            }
        }
        this.selection.setAll(selected);
        this.updateState();
    }

    /**
     * 清理排斥模式下冲突的选中项
     */
    private void fixExclusiveSelection() {
        this.fixingSelection = false;
        Boolean keepDirectory = this.exclusiveKeep;
        this.exclusiveKeep = null;
        if (this.table == null || keepDirectory == null) {
            return;
        }
        this.adjustingSelection = true;
        try {
            List<FileChooserEntry> current = new ArrayList<>(this.table.getSelectionModel().getSelectedItems());
            this.table.getSelectionModel().clearSelection();
            for (FileChooserEntry item : current) {
                if (item.isDirectory() == keepDirectory) {
                    this.table.getSelectionModel().select(item);
                }
            }
            this.selection.setAll(this.table.getSelectionModel().getSelectedItems());
        } finally {
            this.adjustingSelection = false;
        }
        this.updateState();
    }

    /**
     * 更新界面状态
     */
    private void updateState() {
        if (this.table == null) {
            return;
        }
        int count = this.selection.size();
        // 名称输入框（保存模式下文件名由用户决定，不能被选中项或目录切换覆盖）
        if (!this.updatingName && this.nameField != null && !this.save) {
            this.updatingName = true;
            try {
                if (count == 0) {
                    File directory = this.currentDirectory;
                    if (this.mode == FileChooserMode.DIRECTORY && directory != null) {
                        this.nameField.setText(directory.getAbsolutePath());
                    } else {
                        this.nameField.setText("");
                    }
                } else {
                    this.nameField.setText(this.selection.get(0).getName());
                }
            } finally {
                this.updatingName = false;
            }
        }
        // 状态信息
        if (this.statusLabel != null) {
            this.statusLabel.setText(count == 0 ? FilePickerI18n.noneSelected() : FilePickerI18n.selectedCount(count));
        }
        if (this.countLabel != null) {
            this.countLabel.setText(FilePickerI18n.totalCount(this.visibleCount()));
        }
        if (this.okButton != null) {
            this.okButton.setDisable(!this.canConfirm());
        }
        // 只更新受影响的行样式；table.refresh() 会重建全部行，选中时会造成整表闪烁
        this.updateBlockedStyles();
    }

    /**
     * 更新行禁用样式（排斥模式 / 目录模式）。
     * <p>
     * 直接改可见行的样式类，不重建单元格，避免选中时整表闪烁。
     */
    private void updateBlockedStyles() {
        if (this.table == null) {
            return;
        }
        for (Node node : this.table.lookupAll(".table-row-cell")) {
            if (!(node instanceof TableRow<?> row)) {
                continue;
            }
            FileChooserEntry item = row.getItem() instanceof FileChooserEntry entry ? entry : null;
            boolean blocked = item != null && !item.isGroupHeader() && this.isBlocked(item);
            if (blocked) {
                if (!row.getStyleClass().contains("fc-blocked")) {
                    row.getStyleClass().add("fc-blocked");
                }
            } else {
                row.getStyleClass().remove("fc-blocked");
            }
        }
        // 网格视图同步禁用样式
        if (this.gridPane != null) {
            for (Node node : this.gridPane.getChildren()) {
                if (node instanceof GridCell cell) {
                    cell.refreshState();
                }
            }
        }
    }

    /**
     * 网格单元格按下：按单击/Ctrl/Shift 维护选中项
     *
     * @param entry 条目
     * @param event 鼠标事件
     */
    private void onGridCellPressed(FileChooserEntry entry, javafx.scene.input.MouseEvent event) {
        if (!this.multiple) {
            this.gridSelectOnly(entry);
            return;
        }
        int index = this.items.indexOf(entry);
        if (event.isShiftDown() && this.gridAnchorIndex >= 0) {
            // Shift 范围选择：保留已有选中并补上区间
            int from = Math.min(this.gridAnchorIndex, index);
            int to = Math.max(this.gridAnchorIndex, index);
            for (int i = from; i <= to; i++) {
                FileChooserEntry item = this.items.get(i);
                if (!this.isBlocked(item)) {
                    this.addSelection(item);
                }
            }
        } else if (event.isControlDown()) {
            this.gridAnchorIndex = index;
            this.toggleSelection(entry);
        } else {
            this.gridAnchorIndex = index;
            this.gridSelectOnly(entry);
        }
        this.afterGridSelectionChange();
    }

    /**
     * 网格视图：仅选中指定条目
     */
    private void gridSelectOnly(FileChooserEntry entry) {
        this.gridAnchorIndex = this.items.indexOf(entry);
        this.selection.setAll(entry);
        this.afterGridSelectionChange();
    }

    /**
     * 网格视图：切换指定条目的选中状态
     */
    private void gridToggleSelect(FileChooserEntry entry) {
        this.toggleSelection(entry);
        this.afterGridSelectionChange();
    }

    /**
     * 加入选中（已存在时忽略）
     */
    private void addSelection(FileChooserEntry entry) {
        if (entry != null && !this.selection.contains(entry)) {
            this.selection.add(entry);
        }
    }

    /**
     * 切换选中状态
     */
    private void toggleSelection(FileChooserEntry entry) {
        if (entry == null) {
            return;
        }
        if (this.selection.contains(entry)) {
            this.selection.remove(entry);
        } else if (!this.isBlocked(entry)) {
            this.selection.add(entry);
        }
    }

    /**
     * 网格选中变化后的界面同步
     */
    private void afterGridSelectionChange() {
        // 排斥模式下裁剪冲突类型
        if (this.exclusive && this.selection.size() > 1) {
            this.trimExclusiveSelection();
        }
        this.updateState();
        this.updateGridCellStates();
    }

    /**
     * 排斥模式下，按最后交互的类型裁剪选中项
     */
    private void trimExclusiveSelection() {
        boolean keepDirectory = this.lastInteracted != null && this.lastInteracted.isDirectory();
        List<FileChooserEntry> keep = new ArrayList<>();
        for (FileChooserEntry entry : this.selection) {
            if (entry.isDirectory() == keepDirectory) {
                keep.add(entry);
            }
        }
        this.selection.setAll(keep);
    }

    /**
     * 刷新所有网格单元格的选中/禁用样式
     */
    private void updateGridCellStates() {
        if (this.gridPane == null) {
            return;
        }
        for (Node node : this.gridPane.getChildren()) {
            if (node instanceof GridCell cell) {
                cell.refreshState();
            }
        }
    }

    // ------------------------------------------------------------------
    // 视图无关的选择操作：屏蔽列表 / 网格的实现差异
    // ------------------------------------------------------------------

    /**
     * 清空当前视图的选中项
     */
    private void viewClearSelection() {
        this.adjustingSelection = true;
        try {
            if (this.view == FileChooserView.GRID) {
                this.selection.clear();
                this.updateGridCellStates();
            } else if (this.table != null) {
                this.table.getSelectionModel().clearSelection();
            }
        } finally {
            this.adjustingSelection = false;
        }
        this.selection.clear();
    }

    /**
     * 在当前视图中选中指定条目
     *
     * @param entry 条目
     */
    private void viewSelect(FileChooserEntry entry) {
        if (entry == null) {
            return;
        }
        if (this.view == FileChooserView.GRID) {
            this.gridSelectOnly(entry);
        } else if (this.table != null) {
            this.adjustingSelection = true;
            try {
                this.table.getSelectionModel().select(entry);
            } finally {
                this.adjustingSelection = false;
            }
            this.syncSelection();
        }
    }

    /**
     * 在当前视图中全选
     */
    private void viewSelectAll() {
        if (this.view == FileChooserView.GRID) {
            this.selection.setAll(this.items.filtered(item -> !this.isBlocked(item)));
            this.updateGridCellStates();
            this.updateState();
        } else if (this.table != null) {
            this.adjustingSelection = true;
            try {
                this.table.getSelectionModel().clearSelection();
                for (int i = 0; i < this.items.size(); i++) {
                    FileChooserEntry entry = this.items.get(i);
                    if (!entry.isGroupHeader() && !this.isBlocked(entry)) {
                        this.table.getSelectionModel().select(i);
                    }
                }
            } finally {
                this.adjustingSelection = false;
            }
            this.syncSelection();
        }
    }

    /**
     * 滚动到指定条目
     *
     * @param entry 条目
     */
    private void viewScrollTo(FileChooserEntry entry) {
        if (entry == null) {
            return;
        }
        if (this.view == FileChooserView.GRID) {
            int index = this.items.indexOf(entry);
            if (index < 0 || this.gridPane == null) {
                return;
            }
            Node cell = this.gridPane.getChildren().get(index);
            Bounds bounds = cell.getBoundsInParent();
            this.gridScroll.setVvalue(bounds.getMinY() / Math.max(1, this.gridPane.getHeight()));
        } else if (this.table != null) {
            this.table.scrollTo(entry);
        }
    }

    /**
     * 当前视图请求焦点
     */
    private void viewRequestFocus() {
        if (this.view == FileChooserView.GRID && this.gridScroll != null) {
            this.gridScroll.requestFocus();
        } else if (this.table != null) {
            this.table.requestFocus();
        }
    }

    /**
     * 设置空内容提示
     *
     * @param text 提示文本
     */
    private void viewSetPlaceholder(String text) {
        if (this.table != null) {
            this.table.setPlaceholder(new Label(text));
        }
        // 网格空态由 rebuildGridCells 按 items 与搜索词统一处理
        if (this.view == FileChooserView.GRID) {
            this.rebuildGridCells();
        }
    }

    /**
     * 更新确定按钮可用状态
     */
    private void updateConfirmState() {
        if (this.okButton != null) {
            this.okButton.setDisable(!this.canConfirm());
        }
    }

    /**
     * 是否可以确定
     *
     * @return 结果
     */
    private boolean canConfirm() {
        if (this.save) {
            // 静默解析，避免在状态刷新时弹出提示
            return this.saveTarget(true) != null;
        }
        if (!this.selection.isEmpty()) {
            return true;
        }
        if (this.mode.isDirectorySelectable() && !this.mode.isMixed() && this.currentDirectory != null) {
            return true;
        }
        List<File> typed = this.typedResult();
        return typed != null && !typed.isEmpty();
    }

    /**
     * 解析名称输入框中输入的路径
     *
     * @return 文件列表，解析失败返回 null
     */
    private List<File> typedResult() {
        if (this.nameField == null) {
            return null;
        }
        String text = this.nameField.getText();
        if (StringUtil.isBlank(text)) {
            return null;
        }
        File file = FileChooserUtil.resolve(text, this.currentDirectory);
        if (file == null) {
            return null;
        }
        if (file.isDirectory()) {
            return this.mode.isDirectorySelectable() ? List.of(file) : null;
        }
        if (!this.mode.isFileSelectable()) {
            return null;
        }
        if (!FileChooserUtil.matches(FileChooserEntry.of(file), this.currentFilters())) {
            return null;
        }
        return List.of(file);
    }

    /**
     * 名称输入框提交
     */
    private void onNameFieldCommit() {
        this.resetHint();
        String text = this.nameField.getText();
        File file = FileChooserUtil.resolve(text, this.currentDirectory);
        if (this.save) {
            if (file != null && file.isDirectory()) {
                this.navigate(file);
            } else {
                this.confirmSave();
            }
            return;
        }
        if (file == null) {
            this.setHint(FilePickerI18n.cannotAccess());
            return;
        }
        if (file.isDirectory()) {
            this.navigate(file);
            return;
        }
        List<File> typed = this.typedResult();
        if (typed == null || typed.isEmpty()) {
            this.setHint(FilePickerI18n.fileNotSelectable());
            return;
        }
        this.confirmWith(typed);
    }

    /**
     * 获取当前过滤器
     *
     * @return 过滤器集合
     */
    private List<FileExtensionFilter> currentFilters() {
        if (this.filterBox == null || !this.mode.isFileSelectable()) {
            return null;
        }
        FileExtensionFilter filter = this.filterBox.getSelectionModel().getSelectedItem();
        return filter == null ? null : List.of(filter);
    }

    /**
     * 设置提示
     *
     * @param hint 提示
     */
    private void setHint(String hint) {
        if (this.hintLabel != null) {
            this.hintLabel.setText(hint == null ? "" : hint);
        }
    }

    /**
     * 清空提示（提示仅用于错误反馈，不再常驻显示说明文案）
     */
    private void resetHint() {
        this.setHint(null);
    }

    /**
     * 确定
     */
    private void confirm() {
        this.resetHint();
        if (this.save) {
            this.confirmSave();
            return;
        }
        List<File> files = this.collectResult();
        if (files.isEmpty()) {
            this.setHint(this.selection.isEmpty() ? FilePickerI18n.noneSelected() : FilePickerI18n.fileNotSelectable());
            return;
        }
        this.confirmWith(files);
    }

    /**
     * 保存模式下的确定
     * <p>
     * 只返回目标路径，不写入内容；目标已存在时先确认覆盖。
     */
    private void confirmSave() {
        File target = this.saveTarget(false);
        if (target == null) {
            return;
        }
        File parent = target.getParentFile();
        if (parent == null || !parent.isDirectory()) {
            this.setHint(FilePickerI18n.cannotAccess());
            return;
        }
        if (!parent.canWrite()) {
            this.setHint(FilePickerI18n.cannotWrite());
            return;
        }
        if (target.exists() && !MessageBox.confirm(I18nHelper.save(),
                FilePickerI18n.overwriteConfirm(target.getName()), this)) {
            return;
        }
        this.result = new ArrayList<>(List.of(target));
        this.hide();
    }

    /**
     * 解析保存目标
     *
     * @param quiet 是否静默（不输出提示），用于按钮可用状态判断
     * @return 目标文件，解析失败返回 null
     */
    private File saveTarget(boolean quiet) {
        if (this.nameField == null) {
            return null;
        }
        String text = this.nameField.getText();
        if (StringUtil.isBlank(text)) {
            if (!quiet) {
                this.setHint(FilePickerI18n.needFileName());
            }
            return null;
        }
        // 保存目标通常尚不存在，这里只解析路径，不校验存在性
        File target = FileChooserUtil.resolvePath(text, this.currentDirectory);
        if (target == null) {
            if (!quiet) {
                this.setHint(FilePickerI18n.invalidName());
            }
            return null;
        }
        // 保存必须落到文件，目录交给输入框回车处理
        if (target.isDirectory()) {
            if (!quiet) {
                this.setHint(FilePickerI18n.needFileName());
            }
            return null;
        }
        File resolved = this.applyFilterExtension(target);
        if (!FileChooserUtil.isValidName(resolved.getName())) {
            if (!quiet) {
                this.setHint(FilePickerI18n.invalidName());
            }
            return null;
        }
        return resolved;
    }

    /**
     * 名称缺少扩展名且当前过滤器只指定了一个扩展名时，自动补齐
     *
     * @param target 目标文件
     * @return 处理后的目标文件
     */
    private File applyFilterExtension(File target) {
        String name = target.getName();
        if (name == null || name.indexOf('.') >= 0) {
            return target;
        }
        FileExtensionFilter filter = this.filterBox == null
                ? null : this.filterBox.getSelectionModel().getSelectedItem();
        if (filter == null || CollectionUtil.isEmpty(filter.getExtensions())
                || filter.getExtensions().size() > 1) {
            return target;
        }
        String extension = filter.getExtensions().get(0);
        if (extension == null) {
            return target;
        }
        extension = extension.replace("*", "").trim();
        if (extension.isEmpty()) {
            return target;
        }
        if (!extension.startsWith(".")) {
            extension = "." + extension;
        }
        return new File(target.getParentFile(), name + extension);
    }

    /**
     * 以指定文件确定
     *
     * @param files 文件列表
     */
    private void confirmWith(List<File> files) {
        if (CollectionUtil.isEmpty(files)) {
            return;
        }
        List<File> results = new ArrayList<>(files);
        if (!this.multiple && results.size() > 1) {
            results = new ArrayList<>(results.subList(0, 1));
        }
        this.result = results;
        this.hide();
    }

    /**
     * 收集选择结果
     *
     * @return 文件列表
     */
    private List<File> collectResult() {
        List<File> files = new ArrayList<>();
        for (FileChooserEntry entry : this.selection) {
            if (entry.isDirectory() ? this.mode.isDirectorySelectable() : this.mode.isFileSelectable()) {
                files.add(entry.getFile());
            }
        }
        if (files.isEmpty()) {
            if (this.mode.isDirectorySelectable() && !this.mode.isMixed() && this.currentDirectory != null) {
                // 目录模式下未选择时返回当前目录
                files.add(this.currentDirectory);
            } else {
                List<File> typed = this.typedResult();
                if (typed != null) {
                    files.addAll(typed);
                }
            }
        }
        // 排斥模式下兜底，避免返回混合类型
        if (this.exclusive && files.size() > 1) {
            boolean hasDirectory = files.stream().anyMatch(File::isDirectory);
            boolean hasFile = files.stream().anyMatch(file -> !file.isDirectory());
            if (hasDirectory && hasFile) {
                return new ArrayList<>(files.subList(0, 1));
            }
        }
        if (!this.multiple && files.size() > 1) {
            return new ArrayList<>(files.subList(0, 1));
        }
        return files;
    }

    /**
     * 取消
     */
    private void cancel() {
        this.result = null;
        this.hide();
    }

    /**
     * 返回上一级
     */
    private void goUp() {
        File parent = FileChooserUtil.parent(this.currentDirectory);
        if (parent != null) {
            this.navigate(parent);
        }
    }

    /**
     * 后退
     */
    private void goBack() {
        if (this.backStack.isEmpty()) {
            return;
        }
        File target = this.backStack.pop();
        if (this.currentDirectory != null) {
            this.forwardStack.push(this.currentDirectory);
        }
        this.navigate(target, false);
    }

    /**
     * 前进
     */
    private void goForward() {
        if (this.forwardStack.isEmpty()) {
            return;
        }
        File target = this.forwardStack.pop();
        if (this.currentDirectory != null) {
            this.backStack.push(this.currentDirectory);
        }
        this.navigate(target, false);
    }

    /**
     * 刷新
     */
    private void reload() {
        if (this.currentDirectory != null) {
            this.resetHint();
            this.loadEntries();
        }
    }

    /**
     * 导航到目录
     *
     * @param dir 目录
     */
    private void navigate(File dir) {
        this.navigate(dir, true);
    }

    /**
     * 导航到目录
     *
     * @param dir          目录
     * @param pushBackward 是否记录后退历史
     */
    private void navigate(File dir, boolean pushBackward) {
        if (dir == null) {
            return;
        }
        this.resetHint();
        File target = dir.getAbsoluteFile();
        if (!target.exists()) {
            this.setHint(FilePickerI18n.cannotAccess());
            return;
        }
        // 传入的是文件时，导航到其父目录并选中该文件
        if (target.isFile()) {
            this.navigate(target.getParentFile(), pushBackward);
            this.selectFile(target);
            return;
        }
        if (!target.isDirectory()) {
            return;
        }
        if (!target.canRead()) {
            this.setHint(FilePickerI18n.cannotAccess());
            return;
        }
        if (pushBackward && this.currentDirectory != null
                && !FileChooserUtil.isSameFile(this.currentDirectory, target)) {
            this.backStack.push(this.currentDirectory);
            this.forwardStack.clear();
        }
        // 其它方式触发的导航应结束路径编辑，避免输入框残留旧路径
        if (this.editingPath) {
            this.endPathEdit();
        }
        this.currentDirectory = target;
        FileChooserUtil.rememberDirectory(this.mode, target);
        this.updateLocation();
        this.loadEntries();
    }

    /**
     * 更新位置信息（面包屑、位置列表、标题）
     */
    private void updateLocation() {
        if (this.crumbBox == null) {
            return;
        }
        // 同步路径输入框，编辑中不覆盖用户输入
        if (this.pathField != null && !this.editingPath) {
            this.pathField.setText(this.currentDirectory == null ? "" : this.currentDirectory.getAbsolutePath());
        }
        this.crumbBox.getChildren().clear();
        List<File> paths = FileChooserUtil.breadcrumb(this.currentDirectory);
        for (int i = 0; i < paths.size(); i++) {
            File path = paths.get(i);
            boolean last = i == paths.size() - 1;
            Button crumb = new Button(FileChooserUtil.breadcrumbName(path, i == 0));
            crumb.getStyleClass().add("fc-crumb");
            if (last) {
                crumb.getStyleClass().add("fc-crumb-current");
            }
            crumb.setFocusTraversable(false);
            crumb.setOnAction(event -> this.navigate(path));
            if (i == 0) {
                crumb.setGraphic(new SVGGlyph(FileChooserUtil.ICON_DRIVE, 12));
            }
            this.crumbBox.getChildren().add(crumb);
            if (!last) {
                Label separator = new Label("›");
                separator.getStyleClass().add("fc-crumb-separator");
                this.crumbBox.getChildren().add(separator);
            }
        }
        // 滚动到末尾，保证当前目录可见
        ScrollPane pane = this.crumbPane;
        if (pane != null) {
            FXUtil.runLater(() -> pane.setHvalue(1.0));
        }
        // 同步位置列表选中
        this.syncPlaces();
    }

    /**
     * 同步位置列表选中项
     */
    private void syncPlaces() {
        if (this.placesView == null) {
            return;
        }
        this.adjustingPlaces = true;
        try {
            this.placesView.getSelectionModel().clearSelection();
            if (this.currentDirectory == null) {
                return;
            }
            for (PlaceItem item : this.placesView.getItems()) {
                if (item.getDirectory() != null
                        && FileChooserUtil.isSameFile(item.getDirectory(), this.currentDirectory)) {
                    this.placesView.getSelectionModel().select(item);
                    break;
                }
            }
        } finally {
            this.adjustingPlaces = false;
        }
    }

    /**
     * 加载目录条目
     */
    private void loadEntries() {
        if (this.table == null && this.gridPane == null) {
            return;
        }
        List<FileChooserEntry> list = FileChooserUtil.list(this.currentDirectory,
                this.option.isShowHidden(), this.currentFilters(), this.option.isListUnmatched());
        this.allItems.clear();
        this.allItems.addAll(list);
        String keyword = this.searchField == null ? null : this.searchField.getText();
        this.applySearch(keyword);
        this.viewClearSelection();
        this.updateHistory();
        this.updateState();
    }

    /**
     * 应用搜索过滤
     *
     * @param keyword 关键字
     */
    private void applySearch(String keyword) {
        if (this.table == null && this.gridPane == null) {
            return;
        }
        List<FileChooserEntry> visible = new ArrayList<>();
        if (StringUtil.isBlank(keyword)) {
            visible.addAll(this.allItems);
        } else {
            String lower = keyword.trim().toLowerCase(java.util.Locale.ROOT);
            for (FileChooserEntry entry : this.allItems) {
                String name = entry.getName();
                if (name != null && name.toLowerCase(java.util.Locale.ROOT).contains(lower)) {
                    visible.add(entry);
                }
            }
        }
        this.items.setAll(this.groupEntries(visible));
        if (this.countLabel != null) {
            this.countLabel.setText(FilePickerI18n.totalCount(this.visibleCount()));
        }
        // 无结果时给出对应提示
        this.viewSetPlaceholder(this.items.isEmpty() && StringUtil.isNotBlank(keyword)
                ? FilePickerI18n.noMatched() : FilePickerI18n.emptyDirectory());
    }

    /**
     * 构造保留分组结构的条目比较器：先按分组聚拢，再按指定字段排序
     *
     * @param delegate 字段比较器
     * @return 条目比较器
     */
    private Comparator<FileChooserEntry> entryComparator(Comparator<FileChooserEntry> delegate) {
        return (left, right) -> {
            if (left == null) {
                return right == null ? 0 : -1;
            }
            if (right == null) {
                return 1;
            }
            int group = Integer.compare(this.groupIndexOf(left), this.groupIndexOf(right));
            if (group != 0) {
                return group;
            }
            int rank = Integer.compare(this.groupRank(left), this.groupRank(right));
            if (rank != 0) {
                return rank;
            }
            if (left.isGroupHeader() || right.isGroupHeader()) {
                return 0;
            }
            return delegate.compare(left, right);
        };
    }

    /**
     * 条目的分组序号
     *
     * @param entry 条目
     * @return 分组序号
     */
    private int groupIndexOf(FileChooserEntry entry) {
        if (this.groupMode == FileChooserUtil.FileGroupMode.NONE) {
            return 0;
        }
        Integer index = this.entryGroupIndex.get(entry);
        return index == null ? Integer.MAX_VALUE : index;
    }

    /**
     * 分组标题须排在同组条目前面
     *
     * @param entry 条目
     * @return 排序权重
     */
    private int groupRank(FileChooserEntry entry) {
        return entry != null && entry.isGroupHeader() ? 0 : 1;
    }

    /**
     * 构建列表空白处右键菜单
     *
     * @return 菜单
     */
    private ContextMenu buildBlankContextMenu() {
        MenuItem newFolder = this.menuItem(FilePickerI18n.newFolder(), "/fx-svg/file/folder-add.svg",
                event -> this.beginCreate(true));
        newFolder.setId("fc-blank-new-folder");
        MenuItem newFile = this.menuItem(FilePickerI18n.newFile(), "/fx-svg/file/file-add.svg",
                event -> this.beginCreate(false));
        newFile.setId("fc-blank-new-file");
        MenuItem refresh = this.menuItem(I18nHelper.refresh(), "/fx-svg/reload.svg", event -> this.reload());
        refresh.setId("fc-blank-refresh");
        ContextMenu menu = new ContextMenu(newFolder, newFile, new SeparatorMenuItem(), refresh);
        menu.setId("fc-blank-context-menu");
        menu.getStyleClass().add("fc-context-menu");
        return menu;
    }

    /**
     * 按当前分组方式插入分组标题
     *
     * @param source 过滤后的条目
     * @return 可直接设置到列表的条目（含分组标题）
     */
    private List<FileChooserEntry> groupEntries(List<FileChooserEntry> source) {
        this.entryGroupIndex.clear();
        if (this.groupMode == FileChooserUtil.FileGroupMode.NONE) {
            for (FileChooserEntry entry : source) {
                this.entryGroupIndex.put(entry, 0);
            }
            return new ArrayList<>(source);
        }
        Map<String, List<FileChooserEntry>> buckets = new LinkedHashMap<>();
        for (String key : FileChooserUtil.groupKeys(this.groupMode)) {
            buckets.put(key, new ArrayList<>());
        }
        for (FileChooserEntry entry : source) {
            String key = FileChooserUtil.groupKey(entry, this.groupMode);
            if (key != null) {
                buckets.computeIfAbsent(key, value -> new ArrayList<>()).add(entry);
            }
        }
        List<FileChooserEntry> result = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, List<FileChooserEntry>> bucket : buckets.entrySet()) {
            if (bucket.getValue().isEmpty()) {
                continue;
            }
            FileChooserEntry header = FileChooserEntry.group(FilePickerI18n.groupKeyLabel(this.groupMode, bucket.getKey()));
            result.add(header);
            this.entryGroupIndex.put(header, index);
            for (FileChooserEntry entry : bucket.getValue()) {
                result.add(entry);
                this.entryGroupIndex.put(entry, index);
            }
            index++;
        }
        return result;
    }

    /**
     * 当前列表中的实际文件条目数（不含分组标题）
     *
     * @return 条目数
     */
    private int visibleCount() {
        int count = 0;
        for (FileChooserEntry entry : this.items) {
            if (!entry.isGroupHeader()) {
                count++;
            }
        }
        return count;
    }

    /**
     * 更新历史按钮状态
     */
    private void updateHistory() {
        if (this.backButton != null) {
            this.backButton.setDisable(this.backStack.isEmpty());
        }
        if (this.forwardButton != null) {
            this.forwardButton.setDisable(this.forwardStack.isEmpty());
        }
        if (this.upButton != null) {
            this.upButton.setDisable(FileChooserUtil.parent(this.currentDirectory) == null);
        }
    }

    /**
     * 选中指定文件
     * <p>
     * 可用于程序化预选中（例如记忆上次选择），文件不在当前列表中时不做处理。
     *
     * @param file 文件
     */
    public void selectFile(File file) {
        if (file == null || (this.table == null && this.gridPane == null)) {
            return;
        }
        for (FileChooserEntry entry : this.items) {
            if (FileChooserUtil.isSameFile(entry.getFile(), file)) {
                this.lastInteracted = entry;
                this.viewSelect(entry);
                this.viewScrollTo(entry);
                return;
            }
        }
    }

    /**
     * 选中当前列表中的全部条目
     */
    public void selectAll() {
        if ((this.table != null || this.gridPane != null) && this.multiple) {
            this.viewSelectAll();
        }
    }

    /**
     * 自动选中初始文件
     */
    private void autoSelectInitialFile() {
        if (this.initialSelectionFile != null) {
            this.selectFile(this.initialSelectionFile);
            return;
        }
        String name = this.option.getInitialFileName();
        if (StringUtil.isBlank(name) || this.currentDirectory == null) {
            return;
        }
        File file = FileChooserUtil.resolve(name, this.currentDirectory);
        if (file != null) {
            this.selectFile(file);
        }
    }

    /**
     * 初始化保存模式下的文件名
     * <p>
     * 保存模式下文件名是主要输入项，填好后直接聚焦并全选，便于覆盖输入。
     */
    private void initSaveName() {
        if (!this.save || this.nameField == null) {
            return;
        }
        String name = this.option.getInitialFileName();
        if (StringUtil.isNotBlank(name)) {
            this.nameField.setText(name);
        }
        this.nameField.selectAll();
    }

    /**
     * 解析起始目录
     *
     * @return 起始目录
     */
    private File resolveStartDirectory() {
        File dir = this.option.getInitialDirectory();
        // 初始目录指向文件时，导航到其父目录并预选中该文件
        if (dir != null && dir.isFile()) {
            this.initialSelectionFile = dir;
            dir = dir.getParentFile();
        }
        if (dir == null && this.option.isRememberDirectory()) {
            dir = FileChooserUtil.rememberedDirectory(this.mode);
        }
        if (dir == null) {
            dir = new File(FXChooserHelper.getDesktopDirectory());
        }
        if (!dir.exists() || !dir.isDirectory()) {
            dir = FXChooserHelper.HOME_DIR;
        }
        return dir;
    }

    /**
     * 是否存在正在显示的弹出层（如下拉框的候选列表），此时 ESC 应交给弹出层处理
     *
     * @return 结果
     */
    private boolean hasShowingPopup() {
        for (Window window : Window.getWindows()) {
            if (window instanceof javafx.stage.PopupWindow popup && popup.isShowing()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 创建图标按钮
     *
     * @param iconUrl 图标地址
     * @param tip     提示
     * @param action  动作
     * @return 按钮
     */
    private Button iconButton(String iconUrl, String tip, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button();
        button.setGraphic(new SVGGlyph(iconUrl, ICON_SIZE));
        button.getStyleClass().add("fc-icon-button");
        button.setFocusTraversable(false);
        if (StringUtil.isNotBlank(tip)) {
            button.setTooltip(new Tooltip(tip));
        }
        if (action != null) {
            button.setOnAction(action);
        }
        return button;
    }

    /**
     * 创建分隔线
     *
     * @return 分隔线
     */
    private Node separator() {
        Region region = new Region();
        region.getStyleClass().add("fc-toolbar-separator");
        return region;
    }

    /**
     * 显示并等待结果
     *
     * @return 选中的文件列表，取消时返回 null
     */
    public List<File> showDialog() {
        try {
            this.showAndWait();
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        List<File> files = this.result;
        this.dispose();
        return files;
    }

    /**
     * 获取结果
     *
     * @return 结果
     */
    public List<File> getResult() {
        return this.result;
    }

    /**
     * 获取当前选中项
     *
     * @return 选中文件列表（副本）
     */
    public List<File> getSelectedFiles() {
        List<File> files = new ArrayList<>();
        for (FileChooserEntry entry : this.selection) {
            files.add(entry.getFile());
        }
        return files;
    }

    /**
     * 获取当前目录
     *
     * @return 当前目录
     */
    public File getCurrentDirectory() {
        return this.currentDirectory;
    }

    /**
     * 获取配置
     *
     * @return 配置
     */
    public FileChooserOption getOption() {
        return this.option;
    }

    @Override
    public void changeTheme(ThemeStyle style) {
        StageAdapter.super.changeTheme(style);
        // 保证自定义样式文件始终位于最后，避免被基础样式覆盖
        if (this.root != null) {
            this.root.getStylesheets().remove(CSS);
            this.root.getStylesheets().add(CSS);
        }
    }

    /**
     * 释放资源
     */
    private void dispose() {
        try {
            this.items.clear();
            this.allItems.clear();
            this.selection.clear();
            this.backStack.clear();
            this.forwardStack.clear();
            this.table = null;
            this.gridPane = null;
            this.gridScroll = null;
            this.viewBox = null;
            this.marquee = null;
            this.marqueeActive = false;
            this.marqueeBase = null;
            this.placesView = null;
            this.nameField = null;
            this.searchField = null;
            this.pathField = null;
            this.editPathButton = null;
            this.headerBar = null;
            this.renameBar = null;
            this.renameField = null;
            this.renameLabel = null;
            this.renameTarget = null;
            this.contextMenu = null;
            this.crumbBox = null;
            this.crumbPane = null;
            this.statusLabel = null;
            this.countLabel = null;
            this.hintLabel = null;
            this.root = null;
            this.setScene(null);
        } catch (Exception ignored) {
            // 释放失败不影响结果
        }
    }

    @Override
    public Stage stage() {
        return this;
    }

    /**
     * 根节点，继承 {@link VBox} 并实现 {@link FontAdapter}，从而随应用的字体设置自动变化
     */
    private static class PickerRoot extends VBox implements FontAdapter {

        PickerRoot() {
            if (!this.getStyleClass().contains("root")) {
                this.getStyleClass().add("root");
            }
        }
    }

    /**
     * 位置条目
     */
    private static class PlaceItem {

        private final String label;

        private final File directory;

        private final String iconPath;

        private final FileChooserUtil.PlaceType type;

        PlaceItem(String label, File directory, String iconPath, FileChooserUtil.PlaceType type) {
            this.label = label;
            this.directory = directory;
            this.iconPath = iconPath;
            this.type = type;
        }

        /**
         * 获取标签。
         *
         * @return 处理结果。
         */
        public String getLabel() {
            return label;
        }

        /**
         * 获取目录。
         *
         * @return 处理结果。
         */
        public File getDirectory() {
            return directory;
        }

        /**
         * 获取图标路径。
         *
         * @return 处理结果。
         */
        public String getIconPath() {
            return iconPath;
        }

        /**
         * 获取类型。
         *
         * @return 处理结果。
         */
        public FileChooserUtil.PlaceType getType() {
            return type;
        }

        /**
         * 创建图标控件
         * <p>
         * 云盘使用专用的 ICloudSVGGlyph，其余位置按图标路径创建通用控件。
         *
         * @return 图标控件
         */
        SVGGlyph createGlyph() {
            if (this.type == FileChooserUtil.PlaceType.CLOUD) {
                return new ICloudSVGGlyph(String.valueOf(ICON_SIZE));
            }
            return new SVGGlyph(this.iconPath, ICON_SIZE);
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * 位置单元格
     */
    private static class PlaceCell extends ListCell<PlaceItem> {

        private SVGGlyph icon = new SVGGlyph("/fx-svg/folder.svg", ICON_SIZE);

        private final Label label = new Label();

        private final HBox box = new HBox(8, icon, label);

        private PlaceItem currentItem;

        PlaceCell() {
            box.setAlignment(Pos.CENTER_LEFT);
            label.getStyleClass().add("fc-place-label");
        }

        @Override
        protected void updateItem(PlaceItem item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                this.setText(null);
                this.setGraphic(null);
                return;
            }
            if (item != this.currentItem) {
                this.icon = item.createGlyph();
                this.box.getChildren().set(0, this.icon);
                this.currentItem = item;
            }
            this.label.setText(item.getLabel());
            this.setGraphic(this.box);
        }
    }

    /**
     * 名称单元格（图标 + 名称）
     */
    private class NameCell extends TableCell<FileChooserEntry, FileChooserEntry> {

        private final SVGGlyph icon = new SVGGlyph(FileChooserUtil.ICON_FILE, ICON_SIZE);

        private final Label label = new Label();

        /**
         * 分组标题专用标签，避免复用名称标签导致其脱离 box
         */
        private final Label groupLabel = new Label();

        private final HBox box = new HBox(8, icon, label);

        private String currentIcon;

        NameCell() {
            this.box.setAlignment(Pos.CENTER_LEFT);
            this.label.getStyleClass().add("fc-name-label");
            this.label.setMaxWidth(Double.MAX_VALUE);
            this.groupLabel.getStyleClass().add("fc-group-label");
            this.groupLabel.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(this.label, Priority.ALWAYS);
            this.setGraphic(this.box);
        }

        @Override
        protected void updateItem(FileChooserEntry item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                this.setText(null);
                this.setGraphic(null);
                return;
            }
            if (item.isGroupHeader()) {
                this.groupLabel.setText(item.getGroupLabel());
                this.setGraphic(this.groupLabel);
                this.setText(null);
                return;
            }
            String iconPath = item.getIconPath();
            if (!iconPath.equals(this.currentIcon)) {
                this.icon.setUrl(iconPath);
                this.currentIcon = iconPath;
            }
            // 目录使用强调色，普通文件使用前景色，随主题自动变化
            Paint color = item.isDirectory() ? ThemeManager.currentAccentColor()
                    : ThemeManager.currentForegroundColor();
            this.icon.setColor(color);
            this.label.setText(item.getName());
            this.setGraphic(this.box);
            this.setText(null);
        }
    }

    /**
     * 网格单元格（大图标 + 名称）
     */
    private class GridCell extends VBox {

        private final FileChooserEntry entry;

        private final SVGGlyph icon;

        private final Label label = new Label();

        GridCell(FileChooserEntry entry) {
            this.entry = entry;
            this.getStyleClass().add("fc-grid-cell");
            this.setAlignment(Pos.CENTER);
            this.setSpacing(6);
            this.setPrefWidth(96);
            this.setMaxWidth(96);
            this.setMinWidth(96);

            String path = entry.getIconPath();
            this.icon = new SVGGlyph(path, 40);
            Paint color = entry.isDirectory() ? ThemeManager.currentAccentColor()
                    : ThemeManager.currentForegroundColor();
            this.icon.setColor(color);
            this.label.setText(entry.getName());
            this.label.getStyleClass().add("fc-grid-label");
            this.label.setMaxWidth(Double.MAX_VALUE);
            this.label.setAlignment(Pos.CENTER);
            this.label.setWrapText(true);
            this.getChildren().addAll(this.icon, this.label);
            this.refreshState();

            this.setOnMousePressed(event -> {
                if (event.getButton() != MouseButton.PRIMARY) {
                    return;
                }
                // 目录模式下文件不可选、过滤器不匹配的条目不可选
                if ((!FXFilePicker.this.mode.isFileSelectable() && !entry.isDirectory())
                        || FXFilePicker.this.isUnmatched(entry)) {
                    event.consume();
                    return;
                }
                FXFilePicker.this.lastInteracted = entry;
                FXFilePicker.this.onGridCellPressed(entry, event);
            });
            this.setOnMouseClicked(event -> {
                if (event.getButton() != MouseButton.PRIMARY || event.getClickCount() != 2) {
                    return;
                }
                if (FXFilePicker.this.isUnmatched(entry)) {
                    event.consume();
                    return;
                }
                if (entry.isDirectory()) {
                    FXFilePicker.this.navigate(entry.getFile());
                } else if (FXFilePicker.this.mode.isFileSelectable()) {
                    FXFilePicker.this.gridSelectOnly(entry);
                    FXFilePicker.this.confirm();
                }
            });
            this.setOnContextMenuRequested(event -> {
                if (FXFilePicker.this.isUnmatched(entry)) {
                    event.consume();
                    return;
                }
                if (!FXFilePicker.this.selection.contains(entry)) {
                    FXFilePicker.this.lastInteracted = entry;
                    if (!FXFilePicker.this.multiple) {
                        FXFilePicker.this.gridSelectOnly(entry);
                    } else {
                        FXFilePicker.this.gridToggleSelect(entry);
                    }
                }
            });
        }

        /**
         * 刷新单元格的选中与禁用样式
         */
        void refreshState() {
            this.getStyleClass().removeAll("fc-grid-cell-selected", "fc-blocked");
            if (FXFilePicker.this.selection.contains(this.entry)) {
                this.getStyleClass().add("fc-grid-cell-selected");
            }
            if (FXFilePicker.this.isBlocked(this.entry)) {
                this.getStyleClass().add("fc-blocked");
            }
        }
    }

    /**
     * 重建网格单元格
     */
    private void rebuildGridCells() {
        if (this.gridPane == null) {
            return;
        }
        this.gridPane.getChildren().clear();
        if (this.items.isEmpty()) {
            String keyword = this.searchField == null ? null : this.searchField.getText();
            Label empty = new Label(StringUtil.isNotBlank(keyword)
                    ? FilePickerI18n.noMatched() : FilePickerI18n.emptyDirectory());
            empty.getStyleClass().add("fc-grid-empty");
            this.gridPane.getChildren().add(empty);
            return;
        }
        for (FileChooserEntry entry : this.items) {
            if (entry.isGroupHeader()) {
                Label header = new Label(entry.getGroupLabel());
                header.getStyleClass().add("fc-grid-group");
                header.prefWidthProperty().bind(this.gridPane.widthProperty().subtract(24));
                this.gridPane.getChildren().add(header);
            } else {
                this.gridPane.getChildren().add(new GridCell(entry));
            }
        }
    }

    /**
     * 文本单元格
     */
    private static class TextCell extends TableCell<FileChooserEntry, FileChooserEntry> {

        private final Pos alignment;

        private final Function<FileChooserEntry, String> textProvider;

        private final Label label = new Label();

        TextCell(Pos alignment, Function<FileChooserEntry, String> textProvider) {
            this.alignment = alignment;
            this.textProvider = textProvider;
            this.label.setMaxWidth(Double.MAX_VALUE);
            this.label.setAlignment(alignment);
            this.setText(null);
            this.setGraphic(this.label);
        }

        @Override
        protected void updateItem(FileChooserEntry item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                this.label.setText("");
                return;
            }
            this.label.setText(this.textProvider.apply(item));
            this.label.setAlignment(this.alignment);
        }
    }

    /**
     * 供外部以任意线程安全的方式打开选择器
     *
     * @param picker 选择器
     * @return 结果
     */
    static List<File> show(FXFilePicker picker) {
        if (Platform.isFxApplicationThread()) {
            return picker.showDialog();
        }
        java.util.concurrent.atomic.AtomicReference<List<File>> reference = new java.util.concurrent.atomic.AtomicReference<>();
        FXUtil.runWait(() -> reference.set(picker.showDialog()));
        return reference.get();
    }
}

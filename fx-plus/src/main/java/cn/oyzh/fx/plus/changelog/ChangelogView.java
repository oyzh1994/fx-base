package cn.oyzh.fx.plus.changelog;

import cn.oyzh.common.object.Destroyable;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.gui.text.field.ClearableTextField;
import cn.oyzh.fx.plus.controls.box.FXVBox;
import cn.oyzh.fx.plus.controls.label.FXLabel;
import cn.oyzh.fx.plus.controls.list.FXListView;
import cn.oyzh.fx.plus.controls.pane.FXScrollPane;
import cn.oyzh.fx.plus.controls.pane.FXSplitPane;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import cn.oyzh.i18n.I18nHelper;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.ListCell;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * 更新日志主从视图：左侧版本号列表（越新的越前，附带更新时间），右侧显示选中版本的详细内容。
 *
 * <p>与旧的 {@link ChangelogListView} 把所有版本一次性平铺相比，本组件一次只渲染一个版本，
 * 避免内容过多；左侧列表按传入顺序展示，由调用方保证最新版本排在最前。顶部搜索框可按版本号或
 * 更新时间即时过滤，右侧始终只显示当前选中版本的详情。</p>
 *
 * @author oyzh
 * @since 2026-12-21
 */
public class ChangelogView extends FXSplitPane implements Destroyable {

    /**
     * 全部更新日志（未过滤）
     */
    private List<Changelog> allChangelogs = List.of();

    /**
     * 左侧容器：搜索框 + 版本号列表
     */
    private final FXVBox leftBox = new FXVBox();

    /**
     * 版本搜索框
     */
    private final ClearableTextField searchField = new ClearableTextField();

    /**
     * 左侧版本号列表
     */
    private final FXListView<Changelog> versionListView = new FXListView<>();

    /**
     * 右侧内容滚动面板
     */
    private final FXScrollPane detailScrollPane = new FXScrollPane();

    /**
     * 右侧内容容器
     */
    private final FXVBox detailBox = new FXVBox(6);

    /**
     * 构造更新日志视图
     */
    public ChangelogView() {
        // 搜索框：输入即时过滤版本号/更新时间
        this.searchField.setPromptText(I18nHelper.search());
        VBox.setMargin(this.searchField, new Insets(8, 8, 4, 8));
        this.searchField.textProperty().addListener(
                (observableValue, oldValue, newValue) -> this.applyFilter(newValue));

        // 左侧：版本号 + 更新时间，按传入顺序展示（最新在前）
        this.versionListView.setCursor(Cursor.DEFAULT);
        this.versionListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Changelog item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    this.setText(null);
                } else {
                    String text = item.getVersion();
                    if (StringUtil.isNotBlank(item.getDate())) {
                        text = text + "(" + item.getDate() + ")";
                    }
                    this.setText(text);
                }
            }
        });
        this.versionListView.selectedItemChanged((observableValue, oldValue, item) -> this.renderDetail(item));
        this.versionListView.setPadding(new Insets(0, 0, 8, 0));
        VBox.setVgrow(this.versionListView, Priority.ALWAYS);
        this.leftBox.getChildren().addAll(this.searchField, this.versionListView);

        // 右侧：单个版本的详细内容，超出高度时可滚动
        this.detailScrollPane.setContent(this.detailBox);
        this.detailScrollPane.setFitToWidth(true);
        this.detailBox.setPadding(new Insets(10, 16, 24, 16));

        this.getItems().addAll(this.leftBox, this.detailScrollPane);
        // FXSplitPane 默认把新增子项设为不随父容器伸缩，这里覆盖为两侧等比缩放，避免窗口变大后一侧留白
        SplitPane.setResizableWithParent(this.leftBox, true);
        SplitPane.setResizableWithParent(this.detailScrollPane, true);
        this.setDividerPositions(0.26);
    }

    /**
     * 初始化更新日志。
     *
     * @param list 更新日志，顺序即展示顺序（最新在前）
     */
    public void init(List<Changelog> list) {
        this.allChangelogs = list == null ? List.of() : new ArrayList<>(list);
        this.applyFilter(this.searchField.getText());
    }

    /**
     * 按关键字过滤版本列表，并同步右侧详情。关键字匹配版本号或更新时间，忽略大小写。
     *
     * @param keyword 搜索关键字
     */
    private void applyFilter(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Changelog> filtered;
        if (key.isEmpty()) {
            filtered = this.allChangelogs;
        } else {
            filtered = this.allChangelogs.stream()
                    .filter(changelog -> this.matches(changelog, key))
                    .toList();
        }
        Changelog selected = this.versionListView.getSelectionModel().getSelectedItem();
        this.versionListView.getItems().setAll(filtered);
        if (filtered.isEmpty()) {
            this.renderDetail(null);
        } else if (filtered.contains(selected)) {
            // 当前选中版本仍在结果中时保持选中，避免搜索时详情跳动
            this.versionListView.getSelectionModel().select(selected);
            this.renderDetail(selected);
        } else {
            this.versionListView.selectIndex(0);
            this.renderDetail(filtered.get(0));
        }
    }

    /**
     * 判断版本是否命中搜索关键字。
     *
     * @param changelog 更新日志
     * @param key       小写关键字
     * @return 是否命中
     */
    private boolean matches(Changelog changelog, String key) {
        return (StringUtil.isNotBlank(changelog.getVersion())
                && changelog.getVersion().toLowerCase().contains(key))
                || (StringUtil.isNotBlank(changelog.getDate())
                && changelog.getDate().toLowerCase().contains(key));
    }

    /**
     * 获取版本搜索框。
     *
     * @return 搜索框
     */
    public ClearableTextField searchField() {
        return this.searchField;
    }

    /**
     * 获取左侧版本号列表。
     *
     * @return 版本号列表
     */
    public FXListView<Changelog> versionListView() {
        return this.versionListView;
    }

    /**
     * 获取右侧内容容器。
     *
     * @return 内容容器
     */
    public FXVBox detailBox() {
        return this.detailBox;
    }

    /**
     * 渲染选中版本的详细内容；右侧始终是单个版本，不再一次性平铺全部版本。
     *
     * @param changelog 选中的更新日志，为空时清空右侧
     */
    private void renderDetail(Changelog changelog) {
        this.detailBox.getChildren().clear();
        if (changelog == null) {
            return;
        }
        // 标题
        FXLabel title = this.initTitle(changelog.getVersion() + "(" + changelog.getDate() + ")");
        title.addClass("default");
        this.detailBox.getChildren().add(title);
        // 新功能
        if (CollectionUtil.isNotEmpty(changelog.getFeatures())) {
            FXLabel label = this.initItem(I18nHelper.features());
            label.addClass("success");
            this.detailBox.getChildren().add(label);
            for (String feature : changelog.getFeatures()) {
                FXLabel item = this.initItem(feature);
                item.addClass("success");
                this.detailBox.getChildren().add(item);
            }
        }
        // 优化
        if (CollectionUtil.isNotEmpty(changelog.getOptimize())) {
            FXLabel label = this.initItem(I18nHelper.optimize());
            label.addClass("accent");
            this.detailBox.getChildren().add(label);
            for (String optimize : changelog.getOptimize()) {
                FXLabel item = this.initItem(optimize);
                item.addClass("accent");
                this.detailBox.getChildren().add(item);
            }
        }
        // 问题处理
        if (CollectionUtil.isNotEmpty(changelog.getBugfix())) {
            FXLabel label = this.initItem(I18nHelper.bugfixes());
            label.addClass("danger");
            this.detailBox.getChildren().add(label);
            for (String bugfix : changelog.getBugfix()) {
                FXLabel item = this.initItem(bugfix);
                item.addClass("danger");
                this.detailBox.getChildren().add(item);
            }
        }
    }

    /**
     * 初始化标题。
     *
     * @param text 文本内容
     * @return 组件
     */
    private FXLabel initTitle(String text) {
        FXLabel label = new FXLabel(text);
        label.setFontSize(25);
        label.setEnableFont(false);
        label.setCursor(Cursor.DEFAULT);
        label.setPadding(new Insets(10, 5, 5, 5));
        label.setWrapText(true);
        return label;
    }

    /**
     * 初始化内容。
     *
     * @param text 文本内容
     * @return 组件
     */
    private FXLabel initItem(String text) {
        FXLabel label = new FXLabel(text);
        label.setFontSize(12);
        label.setEnableFont(false);
        label.setCursor(Cursor.DEFAULT);
        label.setPadding(new Insets(3, 5, 0, 10));
        label.setWrapText(true);
        return label;
    }

    @Override
    public void destroy() {
        this.allChangelogs = List.of();
        this.detailBox.getChildren().clear();
        this.versionListView.getItems().clear();
        NodeDestroyUtil.destroyObject(this);
    }
}

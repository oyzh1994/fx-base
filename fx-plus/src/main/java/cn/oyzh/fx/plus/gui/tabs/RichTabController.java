package cn.oyzh.fx.plus.gui.tabs;

import cn.oyzh.common.object.Destroyable;
import cn.oyzh.event.EventListener;
import cn.oyzh.event.EventUtil;
import cn.oyzh.fx.plus.controls.tab.FXTab;
import cn.oyzh.fx.plus.i18n.I18nAdapter;
import cn.oyzh.fx.plus.node.NodeDestroyUtil;
import javafx.event.Event;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Window;

import java.lang.ref.WeakReference;
import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * 动态标签页控制器
 *
 * @author oyzh
 * @since 2023-11-03
 */
public abstract class RichTabController implements EventListener, I18nAdapter, Initializable, Destroyable {

    /**
     * 标签页弱引用
     */
    private WeakReference<FXTab> tabRef;

    /**
     * 设置tab
     *
     * @param tab tab
     */
    public void setTab(FXTab tab) {
        this.tabRef = new WeakReference<>(tab);
//        // 初始化一次样式
//        tab.changeTheme(ThemeManager.currentTheme());
    }

    /**
     * 获取tab
     *
     * @return RichTab
     */
    public FXTab getTab() {
        return this.tabRef != null ? this.tabRef.get() : null;
    }

    /**
     * 获取TabPane
     *
     * @return TabPane
     */
    public TabPane getTabPane() {
        FXTab tab = this.getTab();
        if (tab == null) {
            return null;
        }
        return tab.getTabPane();
    }

    /**
     * 获取窗口
     *
     * @return Window
     */
    public Window getWindow() {
        TabPane tabPane = this.getTabPane();
        if (tabPane == null) {
            return null;
        }
        Scene scene = tabPane.getScene();
        return scene == null ? null : scene.getWindow();
    }

    /**
     * 关闭标签页
     */
    public void closeTab() {
        FXTab tab = this.getTab();
        if (tab != null) {
            tab.closeTab();
        }
    }

    /**
     * 禁用标签页
     */
    public void disableTab() {
        FXTab tab = this.getTab();
        if (tab != null) {
            tab.disable();
        }
    }

    /**
     * 启用标签页
     */
    public void enableTab() {
        FXTab tab = this.getTab();
        if (tab != null) {
            tab.enable();
        }
    }

    /**
     * 刷新标签页
     */
    public void flushTab() {
        FXTab tab = this.getTab();
        if (tab != null) {
            tab.flush();
        }
    }

    /**
     * 刷新标签页图标
     */
    public void flushTabGraphic() {
        FXTab tab = this.getTab();
        if (tab != null) {
            tab.flushGraphic();
        }
    }

    /**
     * 刷新标签页图标颜色
     */
    public void flushTabGraphicColor() {
        FXTab tab = this.getTab();
        if (tab != null) {
            tab.flushGraphicColor();
        }
    }

    /**
     * 绑定监听器
     */
    protected void bindListeners() {

    }

    /**
     * tab初始化事件
     *
     * @param tab tab
     */
    public void onTabInit(FXTab tab) {
        this.setTab(tab);
        this.bindListeners();
        EventListener.super.register();
    }

    /**
     * tab关闭事件
     *
     * @param event 事件
     */
    public void onTabClosed(Event event) {
        EventListener.super.unregister();
        FXTab tab = this.getTab();
        if (tab != null && !tab.hasProp("tab:close:flag")) {
            tab.setProp("tab:close:flag", true);
            EventUtil.post(new TabClosedEvent(tab));
        }
    }

    /**
     * tab请求关闭事件
     *
     * @param event 事件
     */
    public void onTabCloseRequest(Event event) {
    }

    @Override
    public void changeLocale(Locale locale) {

    }

    @Override
    public void initialize(URL location, ResourceBundle resourceBundle) {

    }

    /**
     * 获取tab内容
     *
     * @return 结果
     */
    public Node getTabContent() {
        if (this.getTab() != null) {
            return this.getTab().getContent();
        }
        return null;
    }

    /**
     * 获取tab图标
     *
     * @return 结果
     */
    public Node getTabGraphic() {
        if (this.getTab() != null) {
            return this.getTab().getGraphic();
        }
        return null;
    }

    @Override
    public void destroy() {
        this.tabRef.clear();
        NodeDestroyUtil.destroyObject(this.getTab());
        NodeDestroyUtil.destroyObject(this);
    }
}

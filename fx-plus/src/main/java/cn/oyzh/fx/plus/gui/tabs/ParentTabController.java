package cn.oyzh.fx.plus.gui.tabs;

import cn.oyzh.fx.plus.controls.tab.FXTab;
import javafx.event.Event;

import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;

/**
 * 父标签页控制器，负责管理子控制器
 *
 * @author oyzh
 * @since 2024-09-18
 */
public class ParentTabController extends RichTabController {

    @Override
    public void setTab(FXTab tab) {
        super.setTab(tab);
        for (RichTabController controller : this.getSubControllers()) {
            if (controller == null) {
                continue;
            }
            if (controller instanceof SubTabController subTabController) {
                subTabController.parent(this);
            }
            controller.setTab(tab);
        }
    }

    @Override
    public void onTabInit(FXTab tab) {
        super.onTabInit(tab);
        for (RichTabController controller : this.getSubControllers()) {
            if (controller == null) {
                continue;
            }
            controller.onTabInit(tab);
        }
    }

    @Override
    public void onTabClosed(Event event) {
        super.onTabClosed(event);
        for (RichTabController controller : this.getSubControllers()) {
            if (controller == null) {
                continue;
            }
            controller.onTabClosed(event);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resourceBundle) {
        super.initialize(location, resourceBundle);
        // for (RichTabController controller : this.getSubControllers()) {
        //     if (controller == null) {
        //         continue;
        //     }
        //     controller.initialize(location, resourceBundle);
        // }
    }
    //
    // @Override
    // protected void bindListeners() {
    //     super.bindListeners();
    //     for (RichTabController controller : this.getSubControllers()) {
    //         if (controller == null) {
    //             continue;
    //         }
    //         controller.bindListeners();
    //     }
    // }

    /**
     * 获取子控制器列表
     *
     * @return 子控制器列表
     */
    public List<? extends RichTabController> getSubControllers() {
        return Collections.emptyList();
    }
}

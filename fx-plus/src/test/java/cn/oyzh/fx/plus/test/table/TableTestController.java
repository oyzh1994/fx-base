package cn.oyzh.fx.plus.test.table;

import cn.oyzh.common.object.ObjectWatcher;
import cn.oyzh.common.object.ObjectWatcherManager;
import cn.oyzh.fx.plus.controller.StageController;
import cn.oyzh.fx.plus.controls.tab.FXTab;
import cn.oyzh.fx.plus.controls.table.FXTableColumn;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import cn.oyzh.fx.plus.window.StageAdapter;
import cn.oyzh.fx.plus.window.StageAttribute;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Pagination;
import javafx.stage.Modality;

/**
 * 表格测试界面控制器，演示列显隐与主题切换
 *
 * @author oyzh
 * @since 2023-11-22
 */
@StageAttribute(
        title = "table测试",
        modality = Modality.WINDOW_MODAL,
        value = "/table/test.fxml"
)
/**
 * TableTestController 测试类。
 *
 * @author oyzh
 * @since 2023-11-22
 */
public class TableTestController extends StageController {

    /**
     * 名称列
     */
    @FXML
    private FXTableColumn<String, String> value;

    @FXML
    private FXTab tab1;

    /**
     * 分数列
     */
    @FXML
    private FXTableColumn<String, Double> score;

    /**
     * 经度列
     */
    @FXML
    private FXTableColumn<String, Double> longitude;

    /**
     * 纬度列
     */
    @FXML
    private FXTableColumn<String, Double> latitude;

    /**
     * 执行test1处理
     *
     * @param actionEvent action事件
     */
    public void test1(ActionEvent actionEvent) {
        value.setText("成员名称");
        value.setFlexWidth("50%");
        score.setVisible(true);
        latitude.setVisible(false);
        longitude.setVisible(false);
    }

    /**
     * 执行test2处理
     *
     * @param actionEvent action事件
     */
    public void test2(ActionEvent actionEvent) {
        value.setText("坐标名称");
        value.setFlexWidth("30%");
        score.setVisible(false);
        latitude.setVisible(true);
        longitude.setVisible(true);
    }

    /**
     * 执行theme1处理
     *
     * @param actionEvent action事件
     */
    public void theme1(ActionEvent actionEvent) {
        // this.stage.switchPrimerLightTheme();
        ThemeManager.apply(Themes.PRIMER_LIGHT);
    }

    /**
     * 执行theme2处理
     *
     * @param actionEvent action事件
     */
    public void theme2(ActionEvent actionEvent) {
        // this.stage.switchPrimerDarkTheme();
        ThemeManager.apply(Themes.PRIMER_DARK);
    }

    /**
     * 执行theme3处理
     *
     * @param actionEvent action事件
     */
    public void theme3(ActionEvent actionEvent) {
        // this.stage.switchNordLightTheme();
        ThemeManager.apply(Themes.NORD_LIGHT);
    }

    /**
     * 执行theme4处理
     *
     * @param actionEvent action事件
     */
    public void theme4(ActionEvent actionEvent) {
        // this.stage.switchNordDarkTheme();
        ThemeManager.apply(Themes.NORD_DARK);
    }

    /**
     * 执行theme5处理
     *
     * @param actionEvent action事件
     */
    public void theme5(ActionEvent actionEvent) {
        // this.stage.switchCupertinoLightTheme();
        ThemeManager.apply(Themes.CUPERTINO_LIGHT);
    }

    /**
     * 执行theme6处理
     *
     * @param actionEvent action事件
     */
    public void theme6(ActionEvent actionEvent) {
        // this.stage.switchCupertinoDarkTheme();
        ThemeManager.apply(Themes.CUPERTINO_DARK);
    }

    /**
     * 执行theme7处理
     *
     * @param actionEvent action事件
     */
    public void theme7(ActionEvent actionEvent) {
        // this.stage.switchDraculaTheme();
        ThemeManager.apply(Themes.DRACULA);
    }

    /**
     * 测试
     */
    public void test() {
        Pagination pagination;
    }

    @Override
    public void onStageInitialize(StageAdapter stage) {
        super.onStageInitialize(stage);
        ObjectWatcherManager.watch(tab1);

        tab1.setOnClosed(event -> {
            this.tab1 = null;
        });
    }
}

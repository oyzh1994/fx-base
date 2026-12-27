package cn.oyzh.fx.plus.test.headerbar;

import cn.oyzh.fx.plus.controller.StageController;
import cn.oyzh.fx.plus.controls.tree.view.FXTreeView;
import cn.oyzh.fx.plus.window.FXStageStyle;
import cn.oyzh.fx.plus.window.StageAttribute;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TreeItem;
import javafx.scene.layout.HeaderBar;
import javafx.stage.Modality;

/**
 * HeaderBar 测试界面控制器
 *
 * @author oyzh
 * @since 2025-08-19
 */
@StageAttribute(
        title = "HeaderBar测试",
        modality = Modality.WINDOW_MODAL,
        stageStyle = FXStageStyle.EXTENDED,
        value = "/headerBar/test.fxml"
)
/**
 * HeaderBarTestController 测试类。
 *
 * @author oyzh
 * @since 2025-08-19
 */
public class HeaderBarTestController extends StageController {

    @FXML
    private HeaderBar headerBar;

}

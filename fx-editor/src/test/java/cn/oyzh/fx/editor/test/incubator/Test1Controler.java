package cn.oyzh.fx.editor.test.incubator;

import cn.oyzh.fx.plus.FXConst;
import cn.oyzh.fx.plus.controller.StageController;
import cn.oyzh.fx.plus.window.FXStageStyle;
import cn.oyzh.fx.plus.window.StageAdapter;
import cn.oyzh.fx.plus.window.StageAttribute;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import jfx.incubator.scene.control.richtext.RichTextArea;

/**
 * 编辑器测试窗口控制器，承载 RichTextArea 内容并处理保存、运行等交互。
 *
 * @author oyzh
 * @since 2026-05-15
 */
@StageAttribute(
        stageStyle = FXStageStyle.EXTENDED,
        modality = Modality.APPLICATION_MODAL,
        value = FXConst.FXML_PATH + "test1.fxml"
)
/**
 * Test1Controler 测试类。
 *
 * @author oyzh
 * @since 2026-05-15
 */
public class Test1Controler extends StageController {

    @FXML
    private RichTextArea content;

    /**
     * 保存
     *
     * @param mouseEvent 鼠标事件
     */
    public void save(MouseEvent mouseEvent) {
    }

    /**
     * 执行运行逻辑
     *
     * @param mouseEvent 鼠标事件
     */
    public void run(MouseEvent mouseEvent) {
    }

    @Override
    public void onStageInitialize(StageAdapter stage) {
        super.onStageInitialize(stage);
    }

    @Override
    public void destroy() {
        if (content != null) {
            content.getSkin().dispose();
        }
        super.destroy();
    }
}

package cn.oyzh.fx.plus.test.table;

import cn.oyzh.fx.plus.controls.tab.FXTab;
import cn.oyzh.fx.plus.controls.tab.FXTabPane;
import cn.oyzh.fx.plus.controls.table.FXTableColumn;
import cn.oyzh.fx.plus.controls.table.FXTableView;
import cn.oyzh.fx.plus.ext.FXApplication;
import cn.oyzh.fx.plus.test.memory.PopupExt1Test;
import cn.oyzh.fx.plus.theme.ThemeManager;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

/**
 * 表格与标签页测试应用，演示嵌套标签页及表格列
 *
 * @author oyzh
 * @since 2026-05-29
 */
public class TableTestApp2 extends FXApplication {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(TableTestApp2.class, args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        super.start(primaryStage);

        ThemeManager.apply(ThemeManager.defaultTheme);

        FXTabPane tabPane1 = new FXTabPane();
        FXTab tab1 = new FXTab("测试");

        tabPane1.getTabs().add(tab1);

        FXTabPane tabPane2 = new FXTabPane();
        tab1.setContent(tabPane2);

        FXTableView<String> tableView = new FXTableView<>();

        tableView.getColumns().add(new FXTableColumn<>("列1"));
        tableView.getColumns().add(new FXTableColumn<>("列2"));
        tableView.getColumns().add(new FXTableColumn<>("列3"));
        tableView.getColumns().add(new FXTableColumn<>("列4"));
        tableView.getColumns().add(new FXTableColumn<>("列5"));
        tableView.getColumns().add(new FXTableColumn<>("列6"));

        tabPane2.getTabs().add(new FXTab("内容1"));
        tabPane2.getTabs().add(new FXTab("内容", tableView));


        primaryStage.setScene(new Scene(tabPane1));
        primaryStage.show();

    }

    @Override
    protected void initSystemTray() {

    }

    public static class TableTestApp2Starter {

        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            TableTestApp2.main(args);
        }

    }


}

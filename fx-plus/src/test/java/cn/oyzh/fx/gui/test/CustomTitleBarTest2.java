package cn.oyzh.fx.gui.test;

import cn.oyzh.fx.plus.gui.toggle.EnableToggleSwitch;
import cn.oyzh.fx.plus.gui.tree.view.RichTreeCell;
import cn.oyzh.fx.plus.gui.tree.view.RichTreeItem;
import cn.oyzh.fx.plus.gui.tree.view.RichTreeItemValue;
import cn.oyzh.fx.plus.gui.tree.view.RichTreeView;
import cn.oyzh.fx.plus.controls.label.FXLabel;
import cn.oyzh.fx.plus.controls.pane.FXPane;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;

import java.util.Set;

/**
 * 自定义标题栏测试，演示 HeaderBar 与富树控件的组合使用
 *
 * @author oyzh
 * @since 2025-08-29
 */
public class CustomTitleBarTest2 extends Application {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        System.setProperty("javafx.enablePreview", "true");
        System.setProperty("javafx.suppressPreviewWarning", "true");
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        // ThemeManager.apply(Themes.PRIMER_LIGHT);
        // ThemeManager.apply(Themes.PRIMER_DARK);
        // Application.setUserAgentStylesheet(ThemeManager.currentUserAgentStylesheet());
        test1(stage);
        // test2(stage);
    }

    /**
     * 执行test1处理
     *
     * @param stage 阶段
     */
    private void test1(Stage stage) {
        HeaderBar headerBar = new HeaderBar();
        Button button1 = new Button("test1");
        Button button2 = new Button("test2");
        Button button3 = new Button("test3");
        Button button4 = new Button("test4");
        Button button5 = new Button("test5");
        Button button6 = new Button("test6");
        Button button7 = new Button("test7");
        Button button8 = new Button("test8");
        Button button9 = new Button("test9");
        FXPane hBox = new FXPane();
        hBox.addChild(button1);
        // hBox.addChild(button2);
        // hBox.addChild(button3);
        // hBox.addChild(button4);
        // hBox.addChild(button5);
        // hBox.addChild(button6);
        // hBox.addChild(button7);
        // hBox.addChild(button8);
        // hBox.addChild(button9);
        headerBar.setLeft(hBox);
        // HeaderBar.setDragType(headerBar, HeaderDragType.DRAGGABLE);
        // headerBar.setTitle("测试标题");
        headerBar.setStyle("-fx-background-color: red;-fx-text-fill: red;-fx-fill: red");

        System.out.println(headerBar.getStyle());
        Set<Node> nodes = headerBar.lookupAll("*");
        for (Node node : nodes) {
            System.out.println(node);
        }
        VBox root = new VBox();
        root.getChildren().add(headerBar);
        root.getChildren().add(new FXLabel("1111"));
        RichTreeView treeView = new RichTreeView() {
            @Override
            protected void initTreeView() {
                this.dragContent = "test_connect_tree_drag";
                this.setCellFactory((Callback<TreeView<?>, TreeCell<?>>) param -> new RichTreeCell<>());
                super.initTreeView();
            }
        };

        RichTreeItem rootItem = new RichTreeItem(treeView) {

        };
        RichTreeItemValue rootValue = new RichTreeItemValue() {
            /**
             * 获取名称
             *
             * @return 结果字符串
             */
            public String name() {
                return "根节点";
            }
        };
        rootItem.setValue(rootValue);

        int index = 1;
        for (int i = 0; i < 3; i++) {
            int finalI = i;
            ParentTreeItem pItem1 = new ParentTreeItem(treeView);
            RichTreeItemValue pValue1 = new RichTreeItemValue() {
                /**
                 * 获取名称
                 *
                 * @return 结果字符串
                 */
                public String name() {
                    return "父节点" + finalI;
                }
            };
            pItem1.setValue(pValue1);
            rootItem.addChild(pItem1);
            for (int j = 0; j < 10; j++) {
                SubTreeItem sItem1 = new SubTreeItem(treeView);
                int finalIndex = index;
                RichTreeItemValue sValue1 = new RichTreeItemValue() {
                    /**
                     * 获取名称
                     *
                     * @return 结果字符串
                     */
                    public String name() {
                        return "子节点" + finalIndex;
                    }
                };
                sItem1.setValue(sValue1);
                pItem1.addChild(sItem1);
                index++;
            }
        }

        treeView.setRoot(rootItem);

        treeView.setPrefHeight(500);
        root.getChildren().add(treeView);

        EnableToggleSwitch toggleSwitch = new EnableToggleSwitch();
        root.getChildren().add(toggleSwitch);

        Scene scene = new Scene(root, (double) 800.0F, (double) 600.0F);
        scene.setFill(Color.TRANSPARENT);
        stage.initStyle(StageStyle.EXTENDED);
        stage.setScene(scene);
        stage.show();

        stage.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            System.out.println(event.getTarget());
        });
    }

    /**
     * 执行test2处理
     *
     * @param stage 阶段
     */
    private void test2(Stage stage) {
        HeaderBar headerBar = new HeaderBar();
        Button button1 = new Button("test1");
        headerBar.setLeft(button1);
        headerBar.setStyle("-fx-background-color: red;-fx-text-fill: red;-fx-fill: red");

        System.out.println(headerBar.getStyle());
        Set<Node> nodes = headerBar.lookupAll("*");
        for (Node node : nodes) {
            System.out.println(node);
        }
        VBox root = new VBox();
        root.getChildren().add(headerBar);
        root.getChildren().add(new Label("1111"));
        TreeView treeView = new TreeView<>() {
        };
        treeView.setCellFactory((Callback<TreeView<?>, TreeCell<?>>) param -> new TestTreeCell<>());


        TreeItem rootItem = new TreeItem<>("根节点");

        int index = 1;
        for (int i = 0; i < 3; i++) {
            ParentTreeItem1 pItem1 = new ParentTreeItem1("父节点" + i);
            rootItem.getChildren().add(pItem1);
            for (int j = 0; j < 10; j++) {
                int finalIndex = index;
                SubTreeItem1 sItem1 = new SubTreeItem1("子节点" + finalIndex);
                pItem1.getChildren().add(sItem1);
                index++;
            }
        }

        treeView.setRoot(rootItem);
        treeView.setPrefHeight(500);
        root.getChildren().add(treeView);

        Scene scene = new Scene(root, (double) 800.0F, (double) 600.0F);
        scene.setFill(Color.TRANSPARENT);
        // stage.initStyle(StageStyle.EXTENDED);
        stage.setScene(scene);
        stage.show();

        stage.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            System.out.println(event.getTarget());
        });
    }

    public static class CustomTitleBar2Starter {
        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            CustomTitleBarTest2.main(args);
        }
    }
}

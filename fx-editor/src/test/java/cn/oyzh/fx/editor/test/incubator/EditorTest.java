package cn.oyzh.fx.editor.test.incubator;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.ResourceUtil;
import cn.oyzh.fx.editor.incubator.Editor;
import cn.oyzh.fx.editor.incubator.EditorFormatType;
import cn.oyzh.fx.editor.incubator.EditorFormatTypeComboBox;
import cn.oyzh.fx.editor.incubator.EditorUtil;
import cn.oyzh.fx.plus.gui.svg.glyph.NextSVGGlyph;
import cn.oyzh.fx.plus.gui.text.field.HighlightTextField;
import cn.oyzh.fx.plus.controls.box.FXHBox;
import cn.oyzh.fx.plus.controls.box.FXVBox;
import cn.oyzh.fx.plus.controls.button.FXButton;
import cn.oyzh.fx.plus.controls.label.FXLabel;
import cn.oyzh.fx.plus.controls.text.field.FXTextField;
import cn.oyzh.fx.plus.font.FontFamilyComboBox;
import cn.oyzh.fx.plus.font.FontSizeComboBox;
import cn.oyzh.fx.plus.font.FontWeightComboBox;
import cn.oyzh.fx.plus.information.MessageBox;
import cn.oyzh.fx.plus.theme.ThemeComboBox;
import cn.oyzh.fx.plus.theme.ThemeManager;
import cn.oyzh.fx.plus.theme.Themes;
import cn.oyzh.fx.plus.util.FXUtil;
import com.sun.jfx.incubator.scene.control.richtext.RichTextAreaHelper;
import com.sun.jfx.incubator.scene.control.richtext.VFlow;
import javafx.application.Application;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Popup;
import javafx.stage.Stage;
import jfx.incubator.scene.control.richtext.CodeArea;
import jfx.incubator.scene.control.richtext.RichTextArea;
import jfx.incubator.scene.control.richtext.SelectionSegment;
import jfx.incubator.scene.control.richtext.TextPos;
import jfx.incubator.scene.control.richtext.model.StyleAttributeMap;
import jfx.incubator.scene.control.richtext.model.StyledTextModel;

import java.io.InputStream;
import java.util.Optional;
import java.util.Set;

/**
 * incubator 模块编辑器综合测试，演示 Editor 的文本编辑、样式设置、字体调整与主题切换等操作。
 *
 * @author oyzh
 * @since 2025-08-14
 */
public class EditorTest extends Application {

    /**
     * 程序入口
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        launch(EditorTest.class, args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        //ThemeManager.apply(Themes.BLACK_ON_WHITE);
        //         ThemeManager.apply(Themes.PRIMER_DARK);
        ThemeManager.apply(Themes.PRIMER_LIGHT);
        //        System.setProperty("com.sun.javafx.highContrastTheme", "YELLOWONBLACK");
        //        System.setProperty("com.sun.javafx.highContrastTheme", "BLACKONWHITE");
        //        System.setProperty("com.sun.javafx.highContrastTheme", "WHITEONBLACK");
        //        Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);
        test1(stage);
        stage.getScene().getStylesheets().add("/fx-plus/css/fx-base.css");
        // test2(stage);
        // test3(stage);
        //        test4(stage);
        stage.setTitle("编辑器测试");
    }

    /**
     * 执行test1处理
     *
     * @param stage 阶段
     */
    private void test1(Stage stage) {
        FXVBox vBox = new FXVBox();
        vBox.setFlexWidth("100%");
        vBox.setFlexHeight("100%");

        Editor editor = new Editor();

        editor.setFlexWidth("100%");
        editor.setFlexHeight("100% - 120");
        editor.showLineNum();
        //        editor.setLineNumPolicy(EditorLineNumPolicy.ALWAYS);

        FXHBox hBox = new FXHBox();

        // 高亮
        HighlightTextField text_31 = new HighlightTextField();
        text_31.setPromptText("查找内容");
        //        text_31.textProperty().addListener((observable, oldValue, newValue) -> {
        //            EditorUtil.clearHighlightSearchIndex(editor);
        //        });
        EditorUtil.bindHighlight(editor, text_31);
        hBox.addChild(text_31);

        NextSVGGlyph next = new NextSVGGlyph();
        next.setOnMousePrimaryClicked(event -> {
            EditorUtil.searchNextHighlight(editor, text_31);
        });

        hBox.addChild(next);

        EditorFormatTypeComboBox comboBox = new EditorFormatTypeComboBox();

        comboBox.selectedItemChanged((observableValue, s, t1) -> {
            if (t1 != null) {
                try {
                    String name = "/tm4javafx/example/" + t1.getSyntaxesName() + ".example." + t1.getFirstExtension();
                    InputStream stream = ResourceUtil.getResourceAsStream(name);
                    String data = IOUtil.readDefaultString(stream);
                    editor.showData(data, t1);
                } catch (Exception ex) {
                    JulLog.error("Exception caught", ex);
                }
            }
        });

        hBox.addChild(new FXLabel("数据"));
        hBox.addChild(comboBox);

        // 提示词
        FXTextField text_32 = new FXTextField();
        text_32.setPromptText("提示词");
        text_32.addTextChangeListener((observableValue, s, t1) -> {
            // if (t1.contains(",")) {
            //     editor.setPrompts(Set.of(t1.split(",")));
            // } else if (StringUtil.isBlank(t1)) {
            //     editor.setPrompts(Collections.emptySet());
            // } else {
            //     editor.setPrompts(Set.of(t1));
            // }

            Set<Node> nodes = editor.lookupAll("*");

            for (Node node : nodes) {
                if (node instanceof Text text) {
                    System.out.println(text.getText());
                } else if (node instanceof VFlow vFlow) {

                } else if (node instanceof TextFlow textFlow) {

                }
            }
        });
        hBox.addChild(text_32);
        // 格式
        EditorFormatTypeComboBox formatTypeComboBox = new EditorFormatTypeComboBox();
        formatTypeComboBox.selectedItemChanged((observableValue, formatType, t1) -> {
            editor.setFormatType(t1);
        });
        editor.formatTypeProperty().addListener((observableValue, formatType, t1) -> {
            formatTypeComboBox.setValue(t1);
        });
        hBox.addChild(new FXLabel("内容格式"));
        hBox.addChild(formatTypeComboBox);

        FXHBox hBox2 = new FXHBox();
        ThemeComboBox themeComboBox = new ThemeComboBox();
        themeComboBox.selectedItemChanged((observableValue, themeStyle, t1) -> {
            ThemeManager.apply(t1);
        });
        hBox2.addChild(new FXLabel("主题"));
        hBox2.addChild(themeComboBox);
        // 字体大小
        FontSizeComboBox fontSizeComboBox = new FontSizeComboBox();
        fontSizeComboBox.selectedItemChanged((observableValue, formatType, t1) -> {
            editor.setFontSize(t1);
        });
        hBox2.addChild(new FXLabel("字体大小"));
        hBox2.addChild(fontSizeComboBox);
        // 字体名称
        FontFamilyComboBox fontFamilyComboBox = new FontFamilyComboBox();
        fontFamilyComboBox.selectedItemChanged((observableValue, formatType, t1) -> {
            editor.setFontFamily(t1);
        });
        hBox2.addChild(new FXLabel("字体名称"));
        hBox2.addChild(fontFamilyComboBox);
        // 字体字重
        FontWeightComboBox fontWeightComboBox = new FontWeightComboBox();
        fontWeightComboBox.selectedItemChanged((observableValue, formatType, t1) -> {
            editor.setFontWeight(t1);
        });
        hBox2.addChild(new FXLabel("字体字重"));
        hBox2.addChild(fontWeightComboBox);

        FXHBox hBox3 = new FXHBox();
        // 替换
        Button btn_31 = new Button("替换");
        btn_31.setOnAction(event -> {
            editor.replaceText(5, 9, "test");
        });
        hBox3.addChild(btn_31);
        // 追加
        Button btn_32 = new Button("追加");
        btn_32.setOnAction(event -> {
            editor.appendText("test1");
        });
        hBox3.addChild(btn_32);
        // 追加
        Button btn_33 = new Button("追加行");
        btn_33.setOnAction(event -> {
            editor.appendLine("""
                    12	13	json1
                    14	15	1
                    2 	3 	4
                    5 	6 	7
                    8 	9
                    阿里云-redis@12.0.0.1:6379(已连接)>\s
                    """);
        });
        hBox3.addChild(btn_33);
        // 清除
        Button btn_34 = new Button("清除");
        btn_34.setOnAction(event -> {
            editor.clear();
        });
        hBox3.addChild(btn_34);
        Button btn_35 = new Button("复制");
        btn_35.setOnAction(event -> {
            editor.copy();
        });
        hBox3.addChild(btn_35);
        Button btn_36 = new Button("粘贴");
        btn_36.setOnAction(event -> {
            editor.paste();
        });
        hBox3.addChild(btn_36);
        Button btn_37 = new Button("重做");
        btn_37.setOnAction(event -> {
            editor.redo();
        });
        hBox3.addChild(btn_37);
        Button btn_38 = new Button("撤销");
        btn_38.setOnAction(event -> {
            editor.undo();
        });
        hBox3.addChild(btn_38);
        Button btn_39 = new Button("光标到末尾");
        btn_39.setOnAction(event -> {
            editor.moveCaretEnd();
        });
        hBox3.addChild(btn_39);
        Button btn_310 = new Button("光标到开始");
        btn_310.setOnAction(event -> {
            editor.moveCaretStart();
        });
        hBox3.addChild(btn_310);
        Button btn_311 = new Button("光标到中间");
        btn_311.setOnAction(event -> {
            editor.positionCaret(editor.getLength() / 2);
        });
        hBox3.addChild(btn_311);
        //         Button btn_312 = new Button("设置颜色");
        //         btn_312.setOnAction(event -> {
        //             editor.setStyle(0, 10, Color.RED);
        //         });
        //         hBox3.addChild(btn_312);

        FXHBox hBox4 = new FXHBox();
        Button btn_41 = new Button("获取光标位置");
        btn_41.setOnAction(event -> {
            MessageBox.info(editor.caretPosition() + "", stage);
        });
        hBox4.addChild(btn_41);
        Button btn_42 = new Button("获取光标边界");
        btn_42.setOnAction(event -> {
            MessageBox.info(editor.getCaretBounds() + "", stage);
        });
        hBox4.addChild(btn_42);
        Button btn_43 = new Button("在光标处弹窗");
        btn_43.setOnAction(event -> {
            Popup popup = new Popup();
            popup.setHeight(100);
            popup.setWidth(200);
            popup.getContent().setAll(new FXButton("test1"));
            Optional<Bounds> bounds = editor.getCaretBounds();
            double x = bounds.get().getCenterX();
            double y = bounds.get().getCenterY();
            popup.show(editor, x, y);
            FXUtil.runLater(popup::hide, 1500);
        });
        hBox4.addChild(btn_43);
        Button btn_44 = new Button("只读/可写");
        btn_44.setOnAction(event -> {
            editor.setEditable(!editor.isEditable());
        });
        hBox4.addChild(btn_44);
        Button btn_45 = new Button("字体加大");
        btn_45.setOnAction(event -> {
            // Font font = editor.getFont();
            // Font font1 = FontUtil.newFontBySize(font, font.getSize() + 1);
            // editor.setFont(font1);
            editor.fontSizeIncr();
        });
        hBox4.addChild(btn_45);

        Button btn_46 = new Button("获取选中文本");
        btn_46.setOnAction(event -> {
            MessageBox.info(editor.getSelectedText(), stage);
        });
        hBox4.addChild(btn_46);

        Button btn_47 = new Button("设置文字背景");
        btn_47.setOnAction(event -> {
            TextPos start = TextPos.ofLeading(0, 0);
            TextPos end = TextPos.ofLeading(0, 10);
            //             StyleAttributeMap attributeMap = StyleAttributeMap.of(StyleAttributeMap.TEXT_COLOR, Color.ORANGE);
            StyleAttributeMap attributeMap = StyleAttributeMap.of(StyleAttributeMap.BACKGROUND, Color.ORANGE);
            //            StyleAttributeMap attributeMap = StyleAttributeMap.of(StyleAttributeMap.BOLD, true);
            //            StyleAttributeMap attributeMap = StyleAttributeMap.of(StyleAttributeMap.ITALIC,true);
            //            StyledTextModel model = editor.getModel();
            //            model.applyStyle(start, end, attributeMap, false);
            editor.setStyle(start, end, attributeMap);
        });
        hBox4.addChild(btn_47);

        FXHBox hBox5 = new FXHBox();
        Button btn_51 = new Button("获取选区位置");
        btn_51.setOnAction(event -> {
            MessageBox.info(editor.getSelectionRange().toString(), stage);
        });
        hBox5.addChild(btn_51);

        Button btn_52 = new Button("选中位置1");
        btn_52.setOnAction(event -> {
            editor.selectRange(2, 2);
        });
        hBox5.addChild(btn_52);

        Button btn_53 = new Button("选中位置2");
        btn_53.setOnAction(event -> {
            editor.selectRange(0, 2);
        });
        hBox5.addChild(btn_53);

        Button btn_54 = new Button("选中位置3");
        btn_54.setOnAction(event -> {
            editor.selectRange(10, 15);
        });
        hBox5.addChild(btn_54);

        vBox.addChild(hBox);
        vBox.addChild(hBox2);
        vBox.addChild(hBox3);
        vBox.addChild(hBox4);
        vBox.addChild(hBox5);
        vBox.addChild(editor);
        // vBox.addChild(editor1);

        Scene scene = new Scene(vBox);

        stage.setWidth(800);
        stage.setHeight(600);

        stage.setScene(scene);
        stage.show();

        comboBox.setFormat(EditorFormatType.CSS);

    }

    /**
     * 执行test2处理
     *
     * @param stage 阶段
     */
    private void test2(Stage stage) {
        VBox vBox = new VBox();

        TextField textField = new TextField();

        Editor editor = new Editor();
        // CodeArea editor = new CodeArea();

        // EditorUtil.setupMacosIMESupport(editor);

        HBox hBox1 = new HBox();
        Label label1 = new Label("TextField");
        label1.setPrefWidth(100);
        hBox1.getChildren().addAll(label1, textField);

        HBox hBox2 = new HBox();
        Label label2 = new Label("RichTextArea");
        label2.setPrefWidth(100);
        hBox2.getChildren().addAll(label2, editor);

        vBox.getChildren().add(hBox1);
        vBox.getChildren().add(hBox2);

        Scene scene = new Scene(vBox);

        stage.setWidth(800);
        stage.setHeight(600);

        stage.setScene(scene);
        stage.show();
    }

    /**
     * 执行test3处理
     *
     * @param stage 阶段
     */
    private void test3(Stage stage) {
        FXVBox vBox = new FXVBox();
        vBox.setFlexWidth("100%");
        vBox.setFlexHeight("100%");

        RichTextArea editor = new RichTextArea();

        FXHBox hBox = new FXHBox();

        Button btn_47 = new Button("设置文字背景");
        btn_47.setOnAction(event -> {
            TextPos start = TextPos.ofLeading(0, 0);
            TextPos end = TextPos.ofLeading(0, 5);
            StyleAttributeMap attributeMap = StyleAttributeMap.of(StyleAttributeMap.TEXT_COLOR, Color.ORANGE);
            // StyleAttributeMap attributeMap = StyleAttributeMap.of(StyleAttributeMap.BOLD, true);
            StyledTextModel model = editor.getModel();
            model.applyStyle(start, end, attributeMap, false);
        });
        hBox.addChild(btn_47);

        vBox.addChild(hBox);
        vBox.addChild(editor);

        Scene scene = new Scene(vBox);

        stage.setWidth(800);
        stage.setHeight(600);

        stage.setScene(scene);
        stage.show();
    }

    /**
     * 执行test4处理
     *
     * @param stage 阶段
     */
    private void test4(Stage stage) {
        CodeArea editor = new CodeArea();
        FXVBox vBox = new FXVBox();
        vBox.addChild(editor);
        Scene scene = new Scene(vBox);

        stage.setWidth(800);
        stage.setHeight(600);

        stage.setScene(scene);
        stage.show();

        editor.setText("""
                Hello, Javafx1
                Hello, Javafx2
                """);

        editor.selectAll();
        SelectionSegment sel = editor.getSelection();
        StringBuilder sb = new StringBuilder();
        RichTextAreaHelper.getText(editor, sel.getMin(), sel.getMax(), sb, Integer.MAX_VALUE);

        System.out.println(sb);
    }

    public static class EditorTestStarter {

        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            EditorTest.main(args);
        }

    }

}

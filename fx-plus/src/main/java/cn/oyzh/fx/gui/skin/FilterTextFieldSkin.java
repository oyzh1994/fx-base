package cn.oyzh.fx.gui.skin;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.gui.svg.glyph.CloseSVGGlyph;
import cn.oyzh.fx.gui.svg.glyph.MatchCaseSVGGlyph;
import cn.oyzh.fx.gui.svg.glyph.WholeWordSVGGlyph;
import cn.oyzh.fx.plus.controls.box.FXHBox;
import cn.oyzh.fx.plus.node.NodeUtil;
import cn.oyzh.fx.plus.skin.FXTextFieldSkin;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

/**
 * 过滤文本输入框皮肤
 *
 * @author oyzh
 * @since 2026-05-14
 */
public class FilterTextFieldSkin extends FXTextFieldSkin {

    /**
     * 构造过滤文本字段皮肤对象。
     *
     * @param textField 文本框
     */
    public FilterTextFieldSkin(TextField textField) {
        super(textField);
    }

    /**
     * 清除按钮
     */
    private CloseSVGGlyph clear;

    /**
     * 全词匹配按钮
     */
    private WholeWordSVGGlyph wholeWord;

    /**
     * 匹配大小写按钮
     */
    private MatchCaseSVGGlyph matchCase;

    /**
     * 全词匹配属性
     */
    private final BooleanProperty wholeWordProperty = new SimpleBooleanProperty();

    /**
     * 是否全词匹配
     *
     * @return 是否全词匹配
     */
    public boolean isWholeWord() {
        return this.wholeWordProperty.get();
    }

    /**
     * 设置是否全词匹配
     *
     * @param wholeWord 是否全词匹配
     */
    public void setWholeWord(boolean wholeWord) {
        this.wholeWordProperty.set(wholeWord);
    }

    /**
     * 全词匹配只读属性包装
     */
    private ReadOnlyBooleanWrapper wholeWordPropertyWrapper;

    /**
     * 获取全词匹配只读属性
     *
     * @return 全词匹配只读属性
     */
    public ReadOnlyBooleanProperty wholeWordPropery() {
        if (this.wholeWordPropertyWrapper == null) {
            this.wholeWordPropertyWrapper = new ReadOnlyBooleanWrapper();
            this.wholeWordPropertyWrapper.bind(this.wholeWordProperty);
        }
        return this.wholeWordPropertyWrapper;
    }

    /**
     * 匹配大小写属性
     */
    private final BooleanProperty matchCaseProperty = new SimpleBooleanProperty();

    /**
     * 是否匹配大小写
     *
     * @return 是否匹配大小写
     */
    public boolean isMatchCase() {
        return this.matchCaseProperty.get();
    }

    /**
     * 设置是否匹配大小写
     *
     * @param matchCase 是否匹配大小写
     */
    public void setMatchCase(boolean matchCase) {
        this.matchCaseProperty.set(matchCase);
    }

    /**
     * 匹配大小写只读属性包装
     */
    private ReadOnlyBooleanWrapper matchCasePropertyWrapper;

    /**
     * 获取匹配大小写只读属性
     *
     * @return 匹配大小写只读属性
     */
    public ReadOnlyBooleanProperty matchCasePropery() {
        if (this.matchCasePropertyWrapper == null) {
            this.matchCasePropertyWrapper = new ReadOnlyBooleanWrapper();
            this.matchCasePropertyWrapper.bind(this.matchCaseProperty);
        }
        return this.matchCasePropertyWrapper;
    }

    /**
     * 全词匹配按钮鼠标离开处理器
     */
    private EventHandler<? super MouseEvent> wholeWordMouseExitHandler;

    /**
     * 全词匹配按钮鼠标进入处理器
     */
    private EventHandler<? super MouseEvent> wholeWordMouseEnterHandler;

    /**
     * 全词匹配按钮鼠标点击处理器
     */
    private EventHandler<? super MouseEvent> wholeWordMouseClickHandler;

    /**
     * 匹配大小写按钮鼠标离开处理器
     */
    private EventHandler<? super MouseEvent> matchCaseMouseExitHandler;

    /**
     * 匹配大小写按钮鼠标进入处理器
     */
    private EventHandler<? super MouseEvent> matchCaseMouseEnterHandler;

    /**
     * 匹配大小写按钮鼠标点击处理器
     */
    private EventHandler<? super MouseEvent> matchCaseMouseClickHandler;

    /**
     * 控件高度变化监听器，用于调整按钮边距
     */
    private ChangeListener<? super Number> heightListener;

    /**
     * 更新清除按钮的显示状态
     */
    private void updateClearStatus() {
        if (this.getSkinnable().isFocused() && StringUtil.isNotEmpty(this.getText())) {
            this.clear.display();
        } else {
            this.clear.disappear();
        }
    }

    /**
     * 初始化监听器与按钮事件处理器
     */
    private void doInit() {
        this.getSkinnable().textProperty().addListener((observable, oldValue, newValue) -> {
            this.updateClearStatus();
        });
        this.getSkinnable().focusedProperty().addListener((observable, oldValue, newValue) -> {
            this.updateClearStatus();
        });
        this.wholeWordMouseExitHandler = event -> {
            if (!this.isWholeWord()) {
                this.wholeWord.setBackground(null);
            }
        };
        this.wholeWordMouseEnterHandler = event -> {
            if (!this.isWholeWord()) {
                this.wholeWord.setBackground(this.focusBackground());
            }
        };
        this.wholeWordMouseClickHandler = event -> {
            this.setWholeWord(!this.isWholeWord());
            if (this.isWholeWord()) {
                this.wholeWord.setBackground(this.activeBackground());
            } else {
                this.wholeWord.setBackground(this.focusBackground());
            }
        };
        this.matchCaseMouseExitHandler = event -> {
            if (!this.isMatchCase()) {
                this.matchCase.setBackground(null);
            }
        };
        this.matchCaseMouseEnterHandler = event -> {
            if (!this.isMatchCase()) {
                this.matchCase.setBackground(this.focusBackground());
            }
        };
        this.matchCaseMouseClickHandler = event -> {
            this.setMatchCase(!this.isMatchCase());
            if (this.isMatchCase()) {
                this.matchCase.setBackground(this.activeBackground());
            } else {
                this.matchCase.setBackground(this.focusBackground());
            }
        };
        this.heightListener = (observable, oldValue, newValue) -> {
            // 旧屏障：按图标高度动态计算上边距，把不对称图标“垫”到垂直居中位置。
            // 已撤销：SVGGlyph 统一按路径包围盒长边等比适配，图标不再溢出容器；
            // 现由图标区的 HBox 对齐 + 间距完成居中，不再逐图标加边距。
//            double val = newValue.doubleValue();
//            Insets insets = this.getSkinnable().getPadding();
//            if (insets != null) {
//                val -= insets.getTop();
//                val -= insets.getBottom();
//            }
//            double nHeight = NodeUtil.getHeight(this.wholeWord);
//            val -= (nHeight / 2);
//            val /= 2;
//            Insets insets1 = new Insets(val, 0, 0, 0);
//            HBox.setMargin(this.clear, insets1);
//            Insets insets2 = new Insets(val, 0, 0, 8);
//            HBox.setMargin(this.matchCase, insets2);
//            HBox.setMargin(this.wholeWord, insets2);
        };
    }

    @Override
    public ObjectProperty<Node> rightProperty() {
        if (super.rightProperty == null) {
            this.doInit();
            this.clear = new CloseSVGGlyph();
            this.clear.setOnMousePrimaryClicked(event -> {
                this.getSkinnable().clear();
            });
            this.clear.disappear();
            this.wholeWord = new WholeWordSVGGlyph();
            this.wholeWord.addEventFilter(MouseEvent.MOUSE_EXITED, this.wholeWordMouseExitHandler);
            this.wholeWord.addEventFilter(MouseEvent.MOUSE_ENTERED, this.wholeWordMouseEnterHandler);
            this.wholeWord.addEventFilter(MouseEvent.MOUSE_CLICKED, this.wholeWordMouseClickHandler);
            this.matchCase = new MatchCaseSVGGlyph();
            this.matchCase.addEventFilter(MouseEvent.MOUSE_EXITED, this.matchCaseMouseExitHandler);
            this.matchCase.addEventFilter(MouseEvent.MOUSE_ENTERED, this.matchCaseMouseEnterHandler);
            this.matchCase.addEventFilter(MouseEvent.MOUSE_CLICKED, this.matchCaseMouseClickHandler);

            FXHBox hBox = new FXHBox();
            // 取代旧的逐图标上边距屏障：统一垂直居中，图标之间保留固定间距
            hBox.setAlignment(Pos.CENTER_LEFT);
            hBox.setSpacing(8);
            hBox.addChild(this.clear);
            hBox.addChild(this.matchCase);
            hBox.addChild(this.wholeWord);
            hBox.setPadding(Insets.EMPTY);

            this.getSkinnable().heightProperty().addListener(this.heightListener);
            super.rightProperty().set(hBox);
        }
        return super.rightProperty();
    }

    /**
     * 激活态背景
     */
    private Background activeBackground;

    /**
     * 获取激活态背景
     *
     * @return 激活态背景
     */
    private Background activeBackground() {
        if (this.activeBackground == null) {
            Insets insets = new Insets(-3, -3, -4.5, -3);
            CornerRadii radii = new CornerRadii(3);
            BackgroundFill fill = new BackgroundFill(Color.valueOf("#E1EAF8"), radii, insets);
            this.activeBackground = new Background(fill);
        }
        return this.activeBackground;
    }

    /**
     * 悬停态背景
     */
    private Background focusBackground;

    /**
     * 获取悬停态背景
     *
     * @return 悬停态背景
     */
    private Background focusBackground() {
        if (this.focusBackground == null) {
            Insets insets = new Insets(-3, -3, -4.5, -3);
            CornerRadii radii = new CornerRadii(3);
            BackgroundFill fill = new BackgroundFill(Color.valueOf("#EDFCCC"), radii, insets);
            this.focusBackground = new Background(fill);
        }
        return this.focusBackground;
    }

    @Override
    public void dispose() {
        this.wholeWord.removeEventFilter(MouseEvent.MOUSE_EXITED, this.wholeWordMouseExitHandler);
        this.wholeWord.removeEventFilter(MouseEvent.MOUSE_CLICKED, this.wholeWordMouseClickHandler);
        this.wholeWord.removeEventFilter(MouseEvent.MOUSE_ENTERED, this.wholeWordMouseEnterHandler);
        this.matchCase.removeEventFilter(MouseEvent.MOUSE_EXITED, this.matchCaseMouseExitHandler);
        this.matchCase.removeEventFilter(MouseEvent.MOUSE_CLICKED, this.matchCaseMouseClickHandler);
        this.matchCase.removeEventFilter(MouseEvent.MOUSE_ENTERED, this.matchCaseMouseEnterHandler);
        this.wholeWordProperty.unbind();
        this.matchCaseProperty.unbind();
        super.dispose();
    }
}

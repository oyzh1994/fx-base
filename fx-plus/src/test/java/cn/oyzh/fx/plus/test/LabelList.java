package cn.oyzh.fx.plus.test;

import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * 带最大条数限制的标签列表控件，超出上限时自动移除旧标签
 *
 * @author oyzh
 * @since 2023-12-06
 */
public class LabelList
{
    private ScrollPane scrollPane;
    private VBox listPane;
    private int maxLabelCount;
    private boolean addToBottom;

    /**
     * 构造LabelList实例
     *
     * @param maxLabelCount 最大值Label数量
     * @param addToBottom 添加ToBottom
     */
    public LabelList(int maxLabelCount, boolean addToBottom)
    {
        listPane = new VBox ();

        scrollPane = new ScrollPane ();
        scrollPane.setContent (listPane);
        scrollPane.setFitToWidth ( true ); // 不显示横向滚动条

        this.maxLabelCount = maxLabelCount;

        this.addToBottom = addToBottom;
    }

    /**
     * 获取控件
     *
     * @return 获取到的控件
     */
    public Control getControl()
    {
        return scrollPane;
    }

    /**
     * 添加Label
     *
     * @param labelText label文本
     * @return 处理结果
     */
    public Label addLabel(String labelText)
    {
        if (listPane.getChildren ().size () >= maxLabelCount)
        {
            if (addToBottom)
            {
                listPane.getChildren ().remove ( 0 );
            }
            else
            {
                listPane.getChildren ().remove (listPane.getChildren ().size () - 1 );
            }
        }

        if (addToBottom)
        {
            scrollPane.setVvalue ( 1.0 ); // 自动下拉到底部
        }

        Label label = new Label (labelText);
        label.setPrefWidth (scrollPane.getWidth () * 0.99 );

        label.setOnMouseEntered ( (e) -> {
            label.setStyle ( "-fx-background-color: #F0F8FF;" );
        });
        label.setOnMouseExited ( (e) -> {
            label.setStyle ( "-fx-background-color: transparent;" );
        });

        if (addToBottom)
        {
            listPane.getChildren ().add (label);
        }
        else
        {
            listPane.getChildren ().add ( 0, label);
        }

        return label;
    }
}

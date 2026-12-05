package cn.oyzh.fx.plus.tableview;

import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.fx.plus.controls.table.FXTableCell;
import cn.oyzh.fx.plus.controls.table.FXTableView;
import cn.oyzh.fx.plus.keyboard.KeyboardUtil;
import cn.oyzh.fx.plus.mouse.MouseUtil;
import cn.oyzh.fx.plus.util.ClipboardUtil;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.skin.NestedTableColumnHeader;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 表格工具类，提供行移动、单元格数据获取、表头获取等常用操作
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class TableViewUtil {
    /**
     * 私有构造，禁止实例化
     */
    private TableViewUtil() {
    }

    /**
     * 创建单元格
     *
     * @param lineHeight 行高
     * @param <S> 泛型类型
     * @param <T> 泛型类型
     * @return 单元格
     */
    public <S, T> FXTableCell<S, T> newCell(double lineHeight) {
        FXTableCell<S, T> cell = new FXTableCell<>();
        cell.setLineHeight(lineHeight);
        return cell;
    }

    /**
     * 创建带对齐方式的单元格
     *
     * @param lineHeight 行高
     * @param pos        对齐方式
     * @param <S> 泛型类型
     * @param <T> 泛型类型
     * @return 单元格
     */
    public <S, T> FXTableCell<S, T> newCell(double lineHeight, Pos pos) {
        FXTableCell<S, T> cell = new FXTableCell<>();
        cell.setAlignment(pos);
        cell.setLineHeight(lineHeight);
        return cell;
    }

    /**
     * 上移行
     *
     * @param tableView 组件
     */
    public static void moveUp(TableView<?> tableView) {
        int index = tableView.getSelectionModel().getSelectedIndex();
        if (index == -1) {
            return;
        }
        ObservableList<?> list = tableView.getItems();
        Object object = CollectionUtil.get(list, index - 1);
        if (object != null) {
            Collections.swap(list, index, index - 1);
            tableView.getSelectionModel().select(index - 1);
        }
    }

    /**
     * 下移行
     *
     * @param tableView 组件
     */
    public static void moveDown(TableView<?> tableView) {
        if (tableView == null) {
            return;
        }
        int index = tableView.getSelectionModel().getSelectedIndex();
        if (index == -1) {
            return;
        }
        ObservableList<?> list = tableView.getItems();
        Object object = CollectionUtil.get(list, index + 1);
        if (object != null) {
            Collections.swap(list, index, index + 1);
            tableView.getSelectionModel().select(index + 1);
        }
    }

    /**
     * 双击时，复制列数据到粘贴板
     *
     * @param tableView 表格组件
     * @return 事件处理器
     */
    public static EventHandler<MouseEvent> copyCellDataOnDoubleClicked(TableView<?> tableView) {
        EventHandler<MouseEvent> handler = event -> {
            if (MouseUtil.isDubboClick(event) && MouseUtil.isPrimaryButton(event)) {
                Object object = getSelectCellData(tableView);
                if (object instanceof String || object instanceof Number) {
                    ClipboardUtil.setStringAndTip(object.toString());
                }
            }
        };
        // 双击时，复制数据到粘贴板
        tableView.addEventFilter(MouseEvent.MOUSE_CLICKED, handler);
        return handler;
    }

    /**
     * 获取当前选中列的数据
     *
     * @param tableView 表格组件
     * @return 列数据
     */
    public static Object getSelectCellData(TableView<?> tableView) {
        ObservableList<TablePosition> positions = tableView.getSelectionModel().getSelectedCells();
        if (CollectionUtil.isNotEmpty(positions)) {
            TablePosition<?, ?> position = positions.getFirst();
            TableColumn<?, ?> column = position.getTableColumn();
            if (column != null) {
                return column.getCellData(position.getRow());
            }
        }
        return null;
    }

    /**
     * 从节点向上查找所属的表格行
     *
     * @param node 节点
     * @return 表格行，未找到返回 null
     */
    public static TableRow<?> findTableRow(Node node) {
        if (node != null) {
            if (node instanceof TableRow<?>) {
                return (TableRow<?>) node;
            }
            while (true) {
                Parent parent = node.getParent();
                if (parent == null) {
                    return null;
                }
                if (parent instanceof TableRow<?> tableRow) {
                    return tableRow;
                }
                node = parent;
            }
        }
        return null;
    }

    /**
     * 鼠标点击时，选中表单行
     *
     * @param node 组件
     */
    public static void selectRowOnMouseClicked(Node node) {
        if (node != null) {
            node.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                TableRow<?> tableRow = findTableRow((Node) event.getSource());
                if (tableRow != null && tableRow.getTableView() != null) {
                    TableView<?> tableView = tableRow.getTableView();
                    TableView.TableViewSelectionModel<?> selectionModel = tableView.getSelectionModel();
                    // TODO: 选中索引一样，忽略
                    if (selectionModel.getSelectedIndex() == tableRow.getIndex()) {
                        return;
                    }
                    selectionModel.clearSelection();
                    selectionModel.select(tableRow.getIndex());
                }
//                event.consume();
            });
        }
    }

    /**
     * ctrl+s事件
     *
     * @param node 组件
     */
    public static void rowOnCtrlS(Node node) {
        if (node != null) {
            //node.setOnKeyPressed(event -> {
            //    if (KeyboardUtil.isCtrlS(event)) {
            //        TableRow<?> tableRow = findTableRow(node);
            //        if (tableRow != null && tableRow.getTableView() instanceof FXTableView<?> tableView) {
            //            tableView.onCtrl_S();
            //        }
            //    }
            //});
            node.addEventFilter(KeyEvent.KEY_PRESSED, TableViewUtil::_rowOnCtrlS);
        }
    }

    /**
     * ctrl+s 按键处理
     *
     * @param event 键盘事件
     */
    private static void _rowOnCtrlS(KeyEvent event) {
        if (KeyboardUtil.isCtrlS(event)) {
            TableRow<?> tableRow = findTableRow((Node) event.getSource());
            if (tableRow != null && tableRow.getTableView() instanceof FXTableView<?> tableView) {
                tableView.onCtrl_S();
            }
        }
    }

    /**
     * 获取行高
     *
     * @param tableView 表格
     * @return 行高，无法获取时返回 -1
     */
    public static double getRowHeight(TableView<?> tableView) {
        Set<Node> rows = tableView.lookupAll(".table-row-cell");
        for (Node row : rows) {
            if (row instanceof TableRow<?> tableRow) {
                double rowHeight = tableRow.getHeight();
                if (!Double.isNaN(rowHeight) && rowHeight > 0) {
                    return rowHeight;
                }
            }
        }
        return -1;
    }

    /**
     * 获取行列表
     *
     * @param tableView 表格
     * @return 行列表
     */
    public static List<TableRow<?>> getRows(TableView<?> tableView) {
        Set<Node> rows = tableView.lookupAll(".table-row-cell");
        List<TableRow<?>> rowList = new ArrayList<>();
        for (Node row : rows) {
            if (row instanceof TableRow<?> tableRow) {
                rowList.add(tableRow);
            }
        }
        return rowList;
    }

    /**
     * 获取表头
     *
     * @param tableView 组件
     * @return 表头组件
     */
    public static Pane getHeader(TableView<?> tableView) {
        // 获取 TableHeaderRow
        return (Pane) tableView.lookup(".column-header-background");
    }

    /**
     * 获取表头列
     *
     * @param tableView 组件
     * @return 表头列组件
     */
    public static NestedTableColumnHeader getHeaderColumn(TableView<?> tableView) {
        Pane header = getHeader(tableView);
        if (header != null) {
            return (NestedTableColumnHeader) header.lookup(".nested-column-header");
        }
        return null;
    }

    /**
     * 获取表头标签集合
     *
     * @param tableView 组件
     * @return 表头标签集合
     */
    public static Set<Label> getHeaderLabel(TableView<?> tableView) {
        NestedTableColumnHeader header = getHeaderColumn(tableView);
        if (header != null) {
            Set set = header.lookupAll(".label");
            return (Set<Label>) set;
        }
        return Collections.emptySet();
    }

    /**
     * 获取表头高度
     *
     * @param tableView 组件
     * @return 表头高度
     */
    public static double getHeaderRowHeight(TableView<?> tableView) {
        // 获取 TableHeaderRow
        Pane header = getHeader(tableView);
        if (header != null) {
            return header.getHeight();
        }
        return 0;
    }

    /**
     * 获取行间距
     *
     * @param tableView 表格
     * @return 行间距
     */
    public static double getRowSpacing(TableView<?> tableView) {
        Set<Node> rows = tableView.lookupAll(".table-row-cell");
        // 获取前两行的 TableRow
        Optional<Node> firstRowNode = rows.stream().findFirst();
        Optional<Node> secondRowNode = rows.stream().skip(1).findFirst();
        if (firstRowNode.isPresent() && secondRowNode.isPresent()) {
            TableRow<?> firstRow = (TableRow<?>) firstRowNode.get();
            TableRow<?> secondRow = (TableRow<?>) secondRowNode.get();
            // 计算行间距
            double rowSpacing = secondRow.getLayoutY() - (firstRow.getLayoutY() + firstRow.getHeight());
            if (rowSpacing > 0) {
                return rowSpacing;
            }
        }
        return 0;
    }

}

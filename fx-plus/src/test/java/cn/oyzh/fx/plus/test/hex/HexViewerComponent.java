package cn.oyzh.fx.plus.test.hex;

import javafx.geometry.Orientation;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Locale;

/**
 * Hex 查看器核心组件 — 三列布局（偏移 | 十六进制 | 原始文本）
 * Canvas 渲染 + 垂直滚动条 + 大文件窗口缓存 + 拖动区域选择。
 *
 * @author oyzh
 * @since 2026-07-12
 */
public class HexViewerComponent extends VBox {

    public enum Theme { DARK, LIGHT }
    private Theme theme = Theme.DARK;

    // ====== 暗色主题 ======
    private static final Color D_BG        = Color.web("#1e1e1e");
    private static final Color D_OFFSET    = Color.web("#808080");
    private static final Color D_HEX       = Color.web("#d4d4d4");
    private static final Color D_HEX_HOVER = Color.web("#4fc1ff");
    private static final Color D_TEXT      = Color.web("#d4d4d4");
    private static final Color D_TEXT_DOT  = Color.web("#555555");
    private static final Color D_SEL       = Color.web("#264f78");
    private static final Color D_SEL_EDGE  = Color.web("#3a7fca");
    private static final Color D_LINE_BG   = Color.web("#2a2d2e");
    private static final Color D_DIV       = Color.web("#4a4a4a");
    private static final Color D_FOCUS     = Color.web("#4fc1ff");
    // ====== 亮色主题 ======
    private static final Color L_BG        = Color.web("#ffffff");
    private static final Color L_OFFSET    = Color.web("#888888");
    private static final Color L_HEX       = Color.web("#333333");
    private static final Color L_HEX_HOVER = Color.web("#0066cc");
    private static final Color L_TEXT      = Color.web("#333333");
    private static final Color L_TEXT_DOT  = Color.web("#cccccc");
    private static final Color L_SEL       = Color.web("#b4d5ff");
    private static final Color L_SEL_EDGE  = Color.web("#3388ee");
    private static final Color L_LINE_BG   = Color.web("#f0f0f0");
    private static final Color L_DIV       = Color.web("#cccccc");
    private static final Color L_FOCUS     = Color.web("#0066cc");

    private int bytesPerRow = 16; // 可切换: 8 / 16 / 32
    private static final int[] bytesPerRow_OPTIONS = {8, 16, 32};
    private static final int PAD_LEFT = 10, PAD_TOP = 4;
    private static final int CACHE_SIZE = 65536;

    private final Font font;
    private final double charW, lineH;
    private double hexX, hexGapX, divX, textX;
    private static final double OFFSET_X = PAD_LEFT;

    // ====== 多区域选择 ======
    private final java.util.List<long[]> selections = new java.util.ArrayList<>(); // 每个区域 {lo, hi}
    private long dragAnchor = -1;           // 拖动起始字节
    private long dragCurrent = -1;          // 拖动当前字节（-1=无拖拽）
    private long focusByte = -1;            // 键盘焦点
    private long hoverByte = -1;
    private int hoverRegion = -1;           // 0=offset, 1=hex, 2=text
    private long clickTime;                 // 上次单击时间（双击检测用）
    private long clickOff = -1;             // 上次单击的字节
    private boolean dragFinished;           // 拖动刚结束，跳过 onClicked 处理

    private byte[] dataBytes;        // 内存数据源（优先于文件）
    private FileChannel fileChannel;
    private RandomAccessFile raf;
    private long fileSize;
    private ByteBuffer cacheBuf;
    private long cacheStart = -1;

    private final Canvas canvas;
    private final ScrollBar scrollBar;
    private int rowsPerPage, scrollPos;

    /**
     * 构造HexViewerComponent实例
     */
    public HexViewerComponent() {
        font = Font.font("Consolas", 14);
        Text measure = new Text("0123456789ABCDEF");
        measure.setFont(font);
        measure.applyCss();
        charW = measure.getLayoutBounds().getWidth() / 16.0;
        lineH = Math.ceil(charW * 1.6);

        recalcLayout();

        canvas = new Canvas(900, 600);
        canvas.setFocusTraversable(true);
        canvas.setOnMouseMoved(this::onMouseMoved);
        canvas.setOnMousePressed(this::onMousePressed);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnMouseReleased(this::onMouseReleased);
        canvas.setOnMouseClicked(this::onMouseClicked);
        canvas.setOnMouseExited(e -> { hoverByte = -1; hoverRegion = -1; repaint(); });
        canvas.setOnScroll(this::onScrollWheel);
        canvas.setOnKeyPressed(this::onKeyPressed);

        scrollBar = new ScrollBar();
        scrollBar.setOrientation(Orientation.VERTICAL);
        scrollBar.setMin(0); scrollBar.setMax(0); scrollBar.setVisibleAmount(0);
        scrollBar.setVisible(true);
        // 始终显示滚动条轨道
        scrollBar.setOpacity(1.0);
        scrollBar.valueProperty().addListener((o, ov, n) -> {
            if (n.intValue() != scrollPos) { scrollPos = n.intValue(); repaint(); }
        });

        HBox row = new HBox(canvas, scrollBar);
        HBox.setHgrow(canvas, Priority.ALWAYS);
        VBox.setVgrow(row, Priority.ALWAYS);
        getChildren().add(row);

        canvas.widthProperty().bind(row.widthProperty().subtract(scrollBar.widthProperty()).subtract(2));
        canvas.heightProperty().bind(row.heightProperty().subtract(2));
        canvas.widthProperty().addListener((o, ov, nv) -> { computeRows(); repaint(); });
        canvas.heightProperty().addListener((o, ov, nv) -> { computeRows(); repaint(); });
        applyThemeColors();
    }

    /**
     * 执行recalcLayout处理
     */
    private void recalcLayout() {
        hexX    = OFFSET_X + 8 * charW + 12;
        hexGapX = charW * 1.5;
        double hexBlockW = bytesPerRow * 3 * charW + ((bytesPerRow - 1) / 8) * hexGapX;
        textX   = hexX + hexBlockW + 12;   // hex 尾到 text 首固定 12px
        divX    = hexX + hexBlockW + 5;    // 分隔线靠近 hex 侧
    }

    // ====== 状态信息 API ======
    public int getBytesPerRow() { return bytesPerRow; }
    /**
     * 获取文件大小
     *
     * @return 获取到的文件大小
     */
    public long getFileSize() { return fileSize; }
    /**
     * 获取Focus字节
     *
     * @return 获取到的Focus字节
     */
    public long getFocusByte() { return focusByte; }
    /**
     * 获取Selection大小
     *
     * @return 获取到的Selection大小
     */
    public long getSelectionSize() {
        long total = 0;
        for (long[] s : selections) total += (s[1] - s[0] + 1);
        if (dragAnchor >= 0 && dragCurrent >= 0 && dragAnchor != dragCurrent)
            total += Math.abs(dragCurrent - dragAnchor) + 1;
        return total;
    }
    /**
     * 获取SelectionHex
     *
     * @return 获取到的SelectionHex
     */
    public String getSelectionHex() {
        StringBuilder sb = new StringBuilder();
        for (long[] s : selections) {
            for (long i = s[0]; i <= s[1]; i++) {
                sb.append(String.format(Locale.ROOT, "%02X ", readByte(i)));
            }
        }
        return sb.toString().trim();
    }
    /**
     * 获取Selection文本
     *
     * @return 获取到的Selection文本
     */
    public String getSelectionText() {
        StringBuilder sb = new StringBuilder();
        for (long[] s : selections) {
            for (long i = s[0]; i <= s[1]; i++) {
                int b = readByte(i) & 0xFF;
                sb.append((b >= 32 && b < 127) ? (char) b : '.');
            }
        }
        return sb.toString();
    }
    /**
     * 读取字节
     *
     * @param off 参数
     * @return 处理结果
     */
    private byte readByte(long off) {
        byte[] d = readBytes(off, 1);
        return d.length > 0 ? d[0] : 0;
    }

    // ====== 功能 API ======

    /**
     * 跳转到指定偏移
     *
     * @param off 参数
     */
    public void gotoOffset(long off) {
        if (fileSize == 0) return;
        off = Math.max(0, Math.min(off, fileSize - 1));
        focusByte = off;
        long line = off / bytesPerRow;
        if (line < scrollPos || line >= scrollPos + rowsPerPage) {
            scrollPos = (int) Math.max(0, line - rowsPerPage / 2);
            updateScrollBar();
        }
        repaint();
    }

    /**
     * 切换每行字节数
     */
    public void toggleBytesPerRow() {
        int idx = java.util.Arrays.binarySearch(bytesPerRow_OPTIONS, bytesPerRow);
        idx = (idx + 1) % bytesPerRow_OPTIONS.length;
        bytesPerRow = bytesPerRow_OPTIONS[idx];
        recalcLayout();
        updateScrollBar();
        repaint();
    }

    /**
     * 搜索字节序列，返回第一个匹配的偏移，-1 表示未找到
     *
     * @param pattern 模式
     * @param startOff startOff
     */
    public long search(byte[] pattern, long startOff) {
        if (fileSize == 0 || pattern.length == 0) return -1;
        for (long i = startOff; i <= fileSize - pattern.length; i++) {
            boolean match = true;
            for (int j = 0; j < pattern.length; j++) {
                if (readByte(i + j) != pattern[j]) { match = false; break; }
            }
            if (match) return i;
        }
        return -1;
    }

    /**
     * 搜索文本，返回第一个匹配的偏移
     *
     * @param text 文本
     * @param startOff startOff
     */
    public long search(String text, long startOff) {
        return search(text.getBytes(java.nio.charset.StandardCharsets.UTF_8), startOff);
    }

    /**
     * 搜索十六进制字符串 (如 "FF 00 AB")
     *
     * @param hex 参数
     * @param startOff startOff
     */
    public long searchHex(String hex, long startOff) {
        String[] parts = hex.trim().split("\\s+");
        byte[] pattern = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty()) continue;
            pattern[i] = (byte) Integer.parseInt(parts[i], 16);
        }
        return search(pattern, startOff);
    }

    // ====== 主题 ======
    public void setTheme(Theme t) { this.theme = t; applyThemeColors(); repaint(); }
    /**
     * 获取Theme
     *
     * @return 获取到的Theme
     */
    public Theme getTheme() { return theme; }
    /**
     * 执行toggleTheme处理
     */
    public void toggleTheme() { setTheme(theme == Theme.DARK ? Theme.LIGHT : Theme.DARK); }
    /**
     * 获取状态Bg
     *
     * @return 获取到的状态Bg
     */
    public Color getStatusBg() { return theme == Theme.DARK ? Color.web("#252525") : Color.web("#e0e0e0"); }
    /**
     * 获取状态Fg
     *
     * @return 获取到的状态Fg
     */
    public Color getStatusFg() { return theme == Theme.DARK ? Color.web("#808080") : Color.web("#555555"); }
    /**
     * 应用ThemeColors
     */
    private void applyThemeColors() {
        Color bg = theme == Theme.DARK ? D_BG : L_BG;
        setStyle("-fx-background-color: " + toWeb(bg) + ";");
    }

    // ====== 颜色快捷方法 ======
    private Color bg()     { return theme == Theme.DARK ? D_BG : L_BG; }
    /**
     * 获取offC
     *
     * @return 处理结果
     */
    private Color offC()   { return theme == Theme.DARK ? D_OFFSET : L_OFFSET; }
    /**
     * 获取hexC
     *
     * @return 处理结果
     */
    private Color hexC()   { return theme == Theme.DARK ? D_HEX : L_HEX; }
    /**
     * 获取hexHC
     *
     * @return 处理结果
     */
    private Color hexHC()  { return theme == Theme.DARK ? D_HEX_HOVER : L_HEX_HOVER; }
    /**
     * 获取txtC
     *
     * @return 处理结果
     */
    private Color txtC()   { return theme == Theme.DARK ? D_TEXT : L_TEXT; }
    /**
     * 获取dotC
     *
     * @return 处理结果
     */
    private Color dotC()   { return theme == Theme.DARK ? D_TEXT_DOT : L_TEXT_DOT; }
    /**
     * 获取selBg
     *
     * @return 处理结果
     */
    private Color selBg()  { return theme == Theme.DARK ? D_SEL : L_SEL; }
    /**
     * 获取selEdge
     *
     * @return 处理结果
     */
    private Color selEdge(){ return theme == Theme.DARK ? D_SEL_EDGE : L_SEL_EDGE; }
    /**
     * 获取lnBg
     *
     * @return 处理结果
     */
    private Color lnBg()   { return theme == Theme.DARK ? D_LINE_BG : L_LINE_BG; }
    /**
     * 获取divC
     *
     * @return 处理结果
     */
    private Color divC()   { return theme == Theme.DARK ? D_DIV : L_DIV; }
    /**
     * 获取focC
     *
     * @return 处理结果
     */
    private Color focC()   { return theme == Theme.DARK ? D_FOCUS : L_FOCUS; }
    /**
     * 转换为Web
     *
     * @param c 参数
     * @return 结果字符串
     */
    private static String toWeb(Color c) {
        return String.format(Locale.ROOT, "#%02X%02X%02X", (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255));
    }

    /**
     * 判断 offset 是否在任意选中区域内（包括当前拖动中的区域）
     *
     * @param off 参数
     */
    private boolean inSel(long off) {
        // 检查当前拖动
        if (dragAnchor >= 0 && dragCurrent >= 0) {
            long lo = Math.min(dragAnchor, dragCurrent), hi = Math.max(dragAnchor, dragCurrent);
            if (off >= lo && off <= hi) return true;
        }
        for (long[] s : selections) {
            if (off >= s[0] && off <= s[1]) return true;
        }
        return false;
    }

    /**
     * 查找 offset 所属的已固定选中区域索引，没有则返回 -1
     *
     * @param off 参数
     */
    private int findSelection(long off) {
        for (int i = 0; i < selections.size(); i++) {
            long[] s = selections.get(i);
            if (off >= s[0] && off <= s[1]) return i;
        }
        return -1;
    }

    /**
     * 添加一个选区并合并重叠
     *
     * @param lo 参数
     * @param hi 参数
     */
    private void addSelection(long lo, long hi) {
        if (lo > hi) { long t = lo; lo = hi; hi = t; }
        // 先移除与新区间重叠的区域
        long finalLo = lo;
        long finalHi = hi;
        selections.removeIf(s -> s[1] >= finalLo && s[0] <= finalHi);
        selections.add(new long[]{lo, hi});
    }

    // ====== 数据源 API ======

    /**
     * 查看 byte[] 数组
     *
     * @param bytes 字节数组
     */
    public void openBytes(byte[] bytes) {
        close();
        this.dataBytes = bytes;
        this.fileSize = bytes.length;
        selections.clear(); dragAnchor = dragCurrent = -1;
        focusByte = 0; hoverByte = -1;
        computeRows(); updateScrollBar(); repaint();
    }

    /**
     * 查看 ByteBuffer（复制内部数据）
     *
     * @param buf 参数
     */
    public void openBytes(ByteBuffer buf) {
        byte[] bytes = new byte[buf.remaining()];
        buf.duplicate().get(bytes);
        openBytes(bytes);
    }

    /**
     * 查看 InputStream（读取全部字节）
     *
     * @param in 参数
     */
    public void openStream(java.io.InputStream in) throws IOException {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        openBytes(bos.toByteArray());
    }

    /**
     * 查看文件
     *
     * @param file 文件
     */
    public void openFile(File file) throws IOException {
        close();
        raf = new RandomAccessFile(file, "r");
        fileChannel = raf.getChannel();
        fileSize = fileChannel.size();
        cacheBuf = ByteBuffer.allocate(CACHE_SIZE);
        selections.clear(); dragAnchor = dragCurrent = -1;
        focusByte = 0; hoverByte = -1;
        computeRows(); updateScrollBar(); repaint();
    }

    /**
     * 关闭
     */
    public void close() {
        try {
            if (fileChannel != null) { fileChannel.close(); }
            if (raf != null) { raf.close(); }
        } catch (IOException ignored) {}
        fileChannel = null; raf = null;
        cacheBuf = null; cacheStart = -1;
        dataBytes = null; fileSize = 0; focusByte = -1;
        selections.clear(); dragAnchor = dragCurrent = -1;
        repaint();
    }

    /**
     * 读取字节数组
     *
     * @param offset 偏移量
     * @param len 参数
     * @return 结果集合
     */
    private byte[] readBytes(long offset, int len) {
        // 内存数据源
        if (dataBytes != null) {
            int clamped = (int) Math.min(len, fileSize - offset);
            if (clamped <= 0) return new byte[len];
            byte[] data = new byte[len];
            System.arraycopy(dataBytes, (int) offset, data, 0, clamped);
            return data;
        }
        // 文件数据源
        if (fileChannel == null || len <= 0) return new byte[len];
        int clamped = (int) Math.min(len, fileSize - offset);
        if (clamped <= 0) return new byte[len];
        try {
            if (cacheStart >= 0 && offset >= cacheStart && offset + clamped <= cacheStart + CACHE_SIZE) {
                int off = (int)(offset - cacheStart);
                byte[] data = new byte[len];
                System.arraycopy(cacheBuf.array(), off, data, 0, clamped);
                return data;
            }
            cacheStart = offset; cacheBuf.clear();
            fileChannel.position(offset); fileChannel.read(cacheBuf); cacheBuf.flip();
            byte[] data = new byte[len];
            System.arraycopy(cacheBuf.array(), 0, data, 0, clamped);
            return data;
        } catch (Exception e) { return new byte[len]; }
    }

    /**
     * 计算Rows
     */
    private void computeRows() {
        rowsPerPage = Math.max(1, (int)((canvas.getHeight() - PAD_TOP * 2) / lineH));
    }
    /**
     * 更新ScrollBar
     */
    private void updateScrollBar() {
        if (fileSize == 0) { scrollBar.setMax(0); scrollBar.setVisibleAmount(0); scrollBar.setValue(0); return; }
        int totalRows = (int)((fileSize + bytesPerRow - 1) / bytesPerRow);
        double max = Math.max(0, totalRows - rowsPerPage);
        scrollBar.setMax(max); scrollBar.setVisibleAmount(rowsPerPage);
        scrollBar.setValue(Math.min(scrollPos, max));
        scrollPos = (int)scrollBar.getValue();
    }

    /**
     * 根据鼠标坐标解析字节偏移
     *
     * @param mx 参数
     * @param my 参数
     */
    private long resolveByteAt(double mx, double my) {
        int row = (int)((my - PAD_TOP) / lineH);
        long lineOff = (scrollPos + row) * (long)bytesPerRow;
        if (lineOff < 0 || lineOff >= fileSize) return -1;
        int n = (int)Math.min(bytesPerRow, fileSize - lineOff);
        long off;
        if (mx >= OFFSET_X && mx < hexX - 5) {
            off = lineOff;
        } else if (mx >= hexX && mx < divX) {
            double cw = charW * 2.5;
            double hx = mx - hexX;
            int gi = (int)(hx / cw);
            int gaps = gi / 8;
            gi = (int)((hx - gaps * hexGapX) / cw);
            gi = Math.max(0, Math.min(gi, n - 1));
            off = lineOff + gi;
        } else if (mx >= textX) {
            int ti = (int)((mx - textX) / charW);
            ti = Math.min(ti, n - 1);
            off = lineOff + ti;
        } else {
            off = -1;
        }
        return off < fileSize ? off : fileSize - 1;
    }

    // ====== 绘制 ======
    private void repaint() {
        if (canvas.getWidth() <= 0 || canvas.getHeight() <= 0) return;
        GraphicsContext g = canvas.getGraphicsContext2D();
        double w = canvas.getWidth(), h = canvas.getHeight();
        g.setFont(font); g.setTextBaseline(VPos.TOP);
        g.setFill(bg()); g.fillRect(0, 0, w, h);

        if (fileSize == 0) {
            g.setFill(offC()); g.fillText("<Ctrl+O 打开文件>", PAD_LEFT, 30);
            return;
        }
        computeRows();
        long totalRows = (fileSize + bytesPerRow - 1) / bytesPerRow;
        if (scrollPos > totalRows - rowsPerPage) {
            scrollPos = Math.max(0, (int)(totalRows - rowsPerPage));
            scrollBar.setValue(scrollPos);
        }
        for (int row = 0; row < rowsPerPage; row++) {
            long lineOff = (scrollPos + row) * (long)bytesPerRow;
            if (lineOff >= fileSize) break;
            int n = (int)Math.min(bytesPerRow, fileSize - lineOff);
            byte[] data = readBytes(lineOff, n);
            double y = PAD_TOP + row * lineH;

            // 整行选中的背景
            boolean rowHasFocus = (focusByte >= lineOff && focusByte < lineOff + n);
            if (rowHasFocus) { g.setFill(lnBg()); g.fillRect(0, y - 1, w, lineH); }

            drawOffset(g, lineOff, y);
            drawHex(g, data, lineOff, y);
            g.setStroke(divC()); g.setLineWidth(1);
            g.strokeLine(divX, y - 1, divX, y + lineH - 1);
            drawText(g, data, lineOff, y);
        }
        // 选择区域边缘线（仅当有选择时绘制）
        drawSelectionEdges(g);
        // 焦点虚线框
        if (focusByte >= 0 && canvas.isFocused()) {
            long focusLine = focusByte / bytesPerRow;
            int focusRow = (int)(focusLine - scrollPos);
            if (focusRow >= 0 && focusRow < rowsPerPage) {
                g.setStroke(focC()); g.setLineWidth(1); g.setLineDashes(4);
                g.strokeRect(0.5, PAD_TOP + focusRow * lineH - 1, w - 1, lineH);
                g.setLineDashes(null);
            }
        }
    }

    /**
     * 绘制所有选中区域的边界线
     *
     * @param g 参数
     */
    private void drawSelectionEdges(GraphicsContext g) {
        // 绘制当前拖动
        if (dragAnchor >= 0 && dragCurrent >= 0 && dragAnchor != dragCurrent) {
            drawSingleEdge(g, Math.min(dragAnchor, dragCurrent), Math.max(dragAnchor, dragCurrent));
        }
        // 绘制已固定选区
        for (long[] s : selections) {
            if (s[0] != s[1]) {
                drawSingleEdge(g, s[0], s[1]);
            }
        }
    }

    /**
     * 执行drawSingleEdge处理
     *
     * @param g 参数
     * @param lo 参数
     * @param hi 参数
     */
    private void drawSingleEdge(GraphicsContext g, long lo, long hi) {
        double cw = charW * 2.5;
        // 起始边界
        long loLine = lo / bytesPerRow;
        int loRow = (int)(loLine - scrollPos);
        if (loRow >= 0 && loRow < rowsPerPage) {
            int loCol = (int)(lo % bytesPerRow);
            g.setStroke(selEdge()); g.setLineWidth(1.5);
            double x1 = hexX + loCol * cw + (loCol / 8) * hexGapX;
            g.strokeLine(x1 - 1, PAD_TOP + loRow * lineH - 2, x1 - 1, PAD_TOP + loRow * lineH + lineH);
        }
        // 结束边界
        long hiLine = hi / bytesPerRow;
        int hiRow = (int)(hiLine - scrollPos);
        if (hiRow >= 0 && hiRow < rowsPerPage) {
            int hiCol = (int)(hi % bytesPerRow);
            g.setStroke(selEdge()); g.setLineWidth(1.5);
            double x2 = hexX + (hiCol + 1) * cw + ((hiCol + 1) / 8) * hexGapX;
            g.strokeLine(x2 + 0.5, PAD_TOP + hiRow * lineH - 2, x2 + 0.5, PAD_TOP + hiRow * lineH + lineH);
        }
    }

    /**
     * 执行draw偏移量处理
     *
     * @param g 参数
     * @param off 参数
     * @param y 参数
     */
    private void drawOffset(GraphicsContext g, long off, double y) {
        // 任意列悬停到该行任意字节时，偏移列同步高亮
        boolean rowHovered = (hoverByte >= off && hoverByte < off + bytesPerRow);
        long lineStart = off, lineEnd = off + bytesPerRow - 1;
        boolean lineSelected = false;
        for (long i = lineStart; i <= lineEnd && i < fileSize; i++) {
            if (inSel(i)) { lineSelected = true; break; }
        }
        if (lineSelected) {
            g.setFill(selBg());
            g.fillRect(OFFSET_X - 2, y, 8 * charW + 6, lineH);
        }
        g.setFill(rowHovered ? hexHC() : offC());
        g.fillText(String.format(Locale.ROOT, "%08X", off), OFFSET_X, y);
    }

    /**
     * 执行drawHex处理
     *
     * @param g 参数
     * @param data 数据
     * @param lineOff 行Off
     * @param y 参数
     */
    private void drawHex(GraphicsContext g, byte[] data, long lineOff, double y) {
        double cx = hexX;
        for (int i = 0; i < data.length; i++) {
            long off = lineOff + i;
            double cw = charW * 2.5;
            boolean sel = inSel(off);
            boolean hov = (hoverByte == off);
            if (sel) { g.setFill(selBg()); g.fillRect(cx - 0.5, y, cw, lineH); }
            g.setFill(hov ? hexHC() : hexC());
            g.fillText(String.format(Locale.ROOT, "%02X", data[i] & 0xFF), cx, y);
            cx += cw;
            if ((i + 1) % 8 == 0 && i < data.length - 1) cx += hexGapX;
        }
    }

    /**
     * 执行draw文本处理
     *
     * @param g 参数
     * @param data 数据
     * @param lineOff 行Off
     * @param y 参数
     */
    private void drawText(GraphicsContext g, byte[] data, long lineOff, double y) {
        double cx = textX;
        for (int i = 0; i < bytesPerRow; i++) {
            long off = lineOff + i;
            boolean sel = inSel(off);
            boolean hov = (hoverByte == off);
            boolean printable = i < data.length && (data[i] & 0xFF) >= 32 && (data[i] & 0xFF) < 127;
            String ch = i < data.length ? (printable ? String.valueOf((char)(data[i] & 0xFF)) : ".") : " ";
            if (sel) { g.setFill(selBg()); g.fillRect(cx, y, charW, lineH); }
            g.setFill(hov ? hexHC() : (printable ? txtC() : dotC()));
            g.fillText(ch, cx, y);
            cx += charW;
        }
    }

    // ====== 鼠标 ======
    private void onMouseMoved(MouseEvent e) {
        if (fileSize == 0) return;
        hoverByte = resolveByteAt(e.getX(), e.getY());
        repaint();
    }

    /**
     * 执行on鼠标Pressed处理
     *
     * @param e 参数
     */
    private void onMousePressed(MouseEvent e) {
        canvas.requestFocus();
        if (e.getButton() != MouseButton.PRIMARY) return;
        long off = resolveByteAt(e.getX(), e.getY());
        if (off < 0) return;
        focusByte = off;
        dragAnchor = (e.isShiftDown() && clickOff >= 0) ? clickOff : off;
        dragCurrent = off;
        repaint();
    }

    /**
     * 执行on鼠标Dragged处理
     *
     * @param e 参数
     */
    private void onMouseDragged(MouseEvent e) {
        if (dragAnchor < 0 || e.getButton() != MouseButton.PRIMARY) return;
        long off = resolveByteAt(e.getX(), e.getY());
        if (off < 0) return;
        dragCurrent = off;
        focusByte = off;
        repaint();
    }

    /**
     * 执行on鼠标Released处理
     *
     * @param e 参数
     */
    private void onMouseReleased(MouseEvent e) {
        if (dragAnchor < 0) { return; }
        long lo = Math.min(dragAnchor, dragCurrent);
        long hi = Math.max(dragAnchor, dragCurrent);
        if (lo != hi) {
            // 拖动选区：如果覆盖已有选区则移除之，否则加入
            boolean removed = selections.removeIf(s -> s[1] >= lo && s[0] <= hi);
            if (!removed) {
                selections.add(new long[]{lo, hi});
            }
            clickOff = hi;
            dragFinished = true; // 标记刚完成拖动，阻止 onMouseClicked 误删
        } else {
            dragFinished = false;
            clickOff = hi;
        }
        dragAnchor = dragCurrent = -1;
        repaint();
    }

    /**
     * 执行on鼠标Clicked处理
     *
     * @param e 参数
     */
    private void onMouseClicked(MouseEvent e) {
        if (e.getButton() != MouseButton.PRIMARY || hoverByte < 0) return;
        // 拖动刚完成 → 跳过单击处理，避免误删刚创建的选区
        if (dragFinished) {
            dragFinished = false;
            clickOff = hoverByte;
            return;
        }
        long now = System.currentTimeMillis();
        if (now - clickTime < 400 && hoverByte == clickOff) {
            // 双击：如果不在选区内 → 选当前行
            int idx = findSelection(hoverByte);
            if (idx < 0) {
                long lineStart = (hoverByte / bytesPerRow) * bytesPerRow;
                long lineEnd = Math.min(lineStart + bytesPerRow - 1, fileSize - 1);
                selections.add(new long[]{lineStart, lineEnd});
            }
            clickTime = 0;
        } else {
            // 单击：点在已选区内 → 取消该选区；否则只设焦点
            int idx = findSelection(hoverByte);
            if (idx >= 0) {
                selections.remove(idx);
            }
            focusByte = hoverByte;
            clickTime = now;
        }
        clickOff = hoverByte;
        repaint();
    }

    /**
     * 执行onScrollWheel处理
     *
     * @param e 参数
     */
    private void onScrollWheel(ScrollEvent e) {
        double units = e.getDeltaY() / (lineH * 2);
        scrollPos = (int)Math.max(0, Math.min(scrollBar.getMax(), scrollPos - units));
        scrollBar.setValue(scrollPos); repaint();
    }

    // ====== 回调 ======
    private Runnable onGotoRequest, onSearchRequest, onCopyRequest;
    /**
     * 设置OnGoto请求
     *
     * @param r 参数
     */
    public void setOnGotoRequest(Runnable r) { onGotoRequest = r; }
    /**
     * 设置OnSearch请求
     *
     * @param r 参数
     */
    public void setOnSearchRequest(Runnable r) { onSearchRequest = r; }
    /**
     * 设置On复制请求
     *
     * @param r 参数
     */
    public void setOnCopyRequest(Runnable r) { onCopyRequest = r; }

    // ====== 键盘 ======
    private void onKeyPressed(KeyEvent e) {
        if (fileSize == 0) return;
        long total = fileSize;
        // 全局快捷键（即使有数据也要处理）
        if (e.isControlDown()) {
            switch (e.getCode()) {
                case G -> { if (onGotoRequest != null) onGotoRequest.run(); e.consume(); return; }
                case F -> { if (onSearchRequest != null) onSearchRequest.run(); e.consume(); return; }
                case C -> { if (onCopyRequest != null) onCopyRequest.run(); e.consume(); return; }
                case A -> {
                    selections.clear(); selections.add(new long[]{0, total - 1});
                    e.consume(); repaint(); return;
                }
            }
        }
        if (e.getCode() == KeyCode.F2) { toggleBytesPerRow(); e.consume(); return; }
        if (e.getCode() == KeyCode.ESCAPE) {
            selections.clear(); dragAnchor = dragCurrent = -1; e.consume(); repaint(); return;
        }
        switch (e.getCode()) {
            case DOWN  -> focusByte = Math.min(total - 1, focusByte + bytesPerRow);
            case UP    -> focusByte = Math.max(0, focusByte - bytesPerRow);
            case RIGHT -> focusByte = Math.min(total - 1, focusByte + 1);
            case LEFT  -> focusByte = Math.max(0, focusByte - 1);
            case PAGE_DOWN -> {
                focusByte = Math.min(total - 1, focusByte + rowsPerPage * bytesPerRow);
                scrollPos = (int)Math.min(scrollBar.getMax(), scrollPos + rowsPerPage); scrollBar.setValue(scrollPos);
            }
            case PAGE_UP -> {
                focusByte = Math.max(0, focusByte - rowsPerPage * bytesPerRow);
                scrollPos = Math.max(0, scrollPos - rowsPerPage); scrollBar.setValue(scrollPos);
            }
            case HOME -> { focusByte = 0; scrollPos = 0; scrollBar.setValue(0); }
            case END  -> { focusByte = total - 1; scrollPos = (int)scrollBar.getMax(); scrollBar.setValue(scrollPos); }
            default -> { return; }
        }
        if (e.isShiftDown()) {
            // Shift+方向键：扩展选区
            dragAnchor = (clickOff >= 0) ? clickOff : focusByte;
            dragCurrent = focusByte;
        } else {
            dragAnchor = dragCurrent = -1;
        }
        long focusLine = focusByte / bytesPerRow;
        if (focusLine < scrollPos) { scrollPos = (int)focusLine; scrollBar.setValue(scrollPos); }
        if (focusLine >= scrollPos + rowsPerPage) { scrollPos = (int)(focusLine - rowsPerPage + 1); scrollBar.setValue(scrollPos); }
        e.consume(); repaint();
    }
}

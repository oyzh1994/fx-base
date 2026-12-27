package cn.oyzh.fx.xserver.resource;

import cn.oyzh.fx.xserver.client.ClientConnection;
import cn.oyzh.fx.xserver.display.Screen;
import cn.oyzh.fx.xserver.display.VisualInfo;
import cn.oyzh.fx.xserver.resource.XFont;
import cn.oyzh.fx.xserver.resource.XResource;

import java.util.ArrayList;
import java.util.List;

/**
 * Graphics context: the drawing state a client sets up once and reuses for many requests.
 *
 * <p>Fields are plain mutable values because the X protocol mutates them in place with
 * {@code ChangeGC}.
 *
 * @author oyzh
 * @since 2026-10-16
 */
public final class XGC extends XResource {

    public static final int GX_CLEAR = 0x0;
    public static final int GX_AND = 0x1;
    public static final int GX_AND_REVERSE = 0x2;
    public static final int GX_COPY = 0x3;
    public static final int GX_AND_INVERTED = 0x4;
    public static final int GX_NOOP = 0x5;
    public static final int GX_XOR = 0x6;
    public static final int GX_OR = 0x7;
    public static final int GX_NOR = 0x8;
    public static final int GX_EQUIV = 0x9;
    public static final int GX_INVERT = 0xA;
    public static final int GX_OR_REVERSE = 0xB;
    public static final int GX_COPY_INVERTED = 0xC;
    public static final int GX_OR_INVERTED = 0xD;
    public static final int GX_NAND = 0xE;
    public static final int GX_SET = 0xF;

    public static final int LINE_SOLID = 0;
    public static final int LINE_ON_OFF_DASH = 1;
    public static final int LINE_DOUBLE_DASH = 2;

    public static final int CAP_NOT_LAST = 0;
    public static final int CAP_BUTT = 1;
    public static final int CAP_ROUND = 2;
    public static final int CAP_PROJECTING = 3;

    public static final int JOIN_MITER = 0;
    public static final int JOIN_ROUND = 1;
    public static final int JOIN_BEVEL = 2;

    public static final int FILL_SOLID = 0;
    public static final int FILL_TILED = 1;
    public static final int FILL_STIPPLED = 2;
    public static final int FILL_OPAQUE_STIPPLED = 3;

    public static final int FILL_EVEN_ODD = 0;
    public static final int FILL_WINDING = 1;

    public static final int SUBWINDOW_CLIP_BY_CHILDREN = 0;
    public static final int SUBWINDOW_INCLUDE_INFERIORS = 1;

    private final Screen screen;

    private int function = GX_COPY;
    private int planeMask = 0xFFFFFFFF;
    /**
     * X11's default foreground is black and its default background is white. Black has to be
     * written as opaque 0xFF000000: a plain 0 is transparent, which a client that relies on the
     * default foreground would draw with and then see nothing - correct in {@code GetImage}, where
     * only the colour is read, but invisible on any display that honours alpha.
     */
    private int foreground = 0xFF000000;
    private int background = 0xFFFFFFFF;
    private int lineWidth = 0;
    private int lineStyle = LINE_SOLID;
    private int capStyle = CAP_BUTT;
    private int joinStyle = JOIN_MITER;
    private int fillStyle = FILL_SOLID;
    private int fillRule = FILL_EVEN_ODD;
    private int arcMode = 0;
    private int tileStippleOriginX;
    private int tileStippleOriginY;
    private int stippleOriginX;
    private int stippleOriginY;
    private int clipOriginX;
    private int clipOriginY;
    private int dashOffset;
    private byte[] dashes = new byte[0];
    private int subwindowMode = SUBWINDOW_CLIP_BY_CHILDREN;
    private boolean graphicsExposures = true;

    private XFont font;
    private XResource tile;
    private XResource stipple;
    private XResource clipMask;

    /** Freely set clip rectangles, used by {@code SetClipRectangles}. */
    private List<Rectangle2> clipRectangles = new ArrayList<>();
    private int clipOrdering = 0;

    private boolean clipByRectangles;

    /**
     * The visual the GC's pixel values are read and written in: the visual of the drawable it was
     * created on.
     *
     * <p>A client that creates a GC on a window with an alpha channel sets its foreground in *that*
     * visual, so a half transparent colour keeps its alpha - and that is the only way a core drawing
     * request can ask for translucency at all (B5). Converting through the screen's default visual
     * instead - which is what this did - forces every colour opaque, and a client's translucent fill
     * arrives as a solid rectangle.
     */
    private VisualInfo visual;

    /**
     * 构造XGC实例
     *
     * @param id 标识
     * @param owner 参数
     * @param screen 参数
     */
    public XGC(int id, ClientConnection owner, Screen screen) {
        this(id, owner, screen, screen == null ? null : screen.rootVisual());
    }

    /**
     * 构造XGC实例
     *
     * @param id 标识
     * @param owner 参数
     * @param screen 参数
     * @param visual 参数
     */
    public XGC(int id, ClientConnection owner, Screen screen, VisualInfo visual) {
        super(id, CLASS_GC, owner);
        this.screen = screen;
        this.visual = visual != null ? visual : screen == null ? null : screen.rootVisual();
    }

    /**
     * The visual this context's pixel values are converted in.
     */
    public VisualInfo visual() {
        return visual;
    }

    /**
     * 获取screen
     *
     * @return 处理结果
     */
    public Screen screen() {
        return screen;
    }

    /**
     * 获取function
     *
     * @return 处理结果
     */
    public int function() {
        return function;
    }

    /**
     * 设置Function
     *
     * @param function 参数
     */
    public void setFunction(int function) {
        this.function = function;
    }

    /**
     * 获取planeMask
     *
     * @return 处理结果
     */
    public int planeMask() {
        return planeMask;
    }

    /**
     * 设置PlaneMask
     *
     * @param planeMask planeMask
     */
    public void setPlaneMask(int planeMask) {
        this.planeMask = planeMask;
    }

    /**
     * 获取foreground
     *
     * @return 处理结果
     */
    public int foreground() {
        return foreground;
    }

    /**
     * Takes a pixel value in the visual the GC will be used with. A GC is not bound to a visual,
     * so the screen's default visual does the conversion; that is exact for the TrueColor visuals
     * every modern client uses.
     *
     * @param foreground 参数
     */
    public void setForeground(int foreground) {
        this.foreground = convert(foreground);
    }

    /**
     * 设置ForegroundArgb
     *
     * @param argb 参数
     */
    public void setForegroundArgb(int argb) {
        this.foreground = argb;
    }

    /**
     * 获取background
     *
     * @return 处理结果
     */
    public int background() {
        return background;
    }

    /**
     * 设置Background
     *
     * @param background 参数
     */
    public void setBackground(int background) {
        this.background = convert(background);
    }

    /**
     * 设置BackgroundArgb
     *
     * @param argb 参数
     */
    public void setBackgroundArgb(int argb) {
        this.background = argb;
    }

    /**
     * 转换
     *
     * @param pixel 参数
     * @return 处理结果
     */
    private int convert(int pixel) {
        return visual == null ? 0xFF000000 | pixel : visual.toArgb(pixel);
    }

    /**
     * 获取行宽度
     *
     * @return 处理结果
     */
    public int lineWidth() {
        return lineWidth;
    }

    /**
     * 设置行宽度
     *
     * @param lineWidth 行宽度
     */
    public void setLineWidth(int lineWidth) {
        this.lineWidth = Math.max(0, lineWidth);
    }

    /**
     * 获取行Style
     *
     * @return 处理结果
     */
    public int lineStyle() {
        return lineStyle;
    }

    /**
     * 设置行Style
     *
     * @param lineStyle 行Style
     */
    public void setLineStyle(int lineStyle) {
        this.lineStyle = lineStyle;
    }

    /**
     * 获取capStyle
     *
     * @return 处理结果
     */
    public int capStyle() {
        return capStyle;
    }

    /**
     * 设置CapStyle
     *
     * @param capStyle capStyle
     */
    public void setCapStyle(int capStyle) {
        this.capStyle = capStyle;
    }

    /**
     * 拼接Style
     *
     * @return 处理结果
     */
    public int joinStyle() {
        return joinStyle;
    }

    /**
     * 设置JoinStyle
     *
     * @param joinStyle joinStyle
     */
    public void setJoinStyle(int joinStyle) {
        this.joinStyle = joinStyle;
    }

    /**
     * 获取fillStyle
     *
     * @return 处理结果
     */
    public int fillStyle() {
        return fillStyle;
    }

    /**
     * 设置FillStyle
     *
     * @param fillStyle fillStyle
     */
    public void setFillStyle(int fillStyle) {
        this.fillStyle = fillStyle;
    }

    /**
     * 获取fill规则
     *
     * @return 处理结果
     */
    public int fillRule() {
        return fillRule;
    }

    /**
     * 设置Fill规则
     *
     * @param fillRule fill规则
     */
    public void setFillRule(int fillRule) {
        this.fillRule = fillRule;
    }

    /**
     * 获取arc模式
     *
     * @return 处理结果
     */
    public int arcMode() {
        return arcMode;
    }

    /**
     * 设置Arc模式
     *
     * @param arcMode arc模式
     */
    public void setArcMode(int arcMode) {
        this.arcMode = arcMode;
    }

    /**
     * 获取tileStipple原始值X
     *
     * @return 处理结果
     */
    public int tileStippleOriginX() {
        return tileStippleOriginX;
    }

    /**
     * 设置TileStipple原始值X
     *
     * @param value 值
     */
    public void setTileStippleOriginX(int value) {
        this.tileStippleOriginX = value;
    }

    /**
     * 获取tileStipple原始值Y
     *
     * @return 处理结果
     */
    public int tileStippleOriginY() {
        return tileStippleOriginY;
    }

    /**
     * 设置TileStipple原始值Y
     *
     * @param value 值
     */
    public void setTileStippleOriginY(int value) {
        this.tileStippleOriginY = value;
    }

    /**
     * 获取stipple原始值X
     *
     * @return 处理结果
     */
    public int stippleOriginX() {
        return stippleOriginX;
    }

    /**
     * 设置Stipple原始值X
     *
     * @param value 值
     */
    public void setStippleOriginX(int value) {
        this.stippleOriginX = value;
    }

    /**
     * 获取stipple原始值Y
     *
     * @return 处理结果
     */
    public int stippleOriginY() {
        return stippleOriginY;
    }

    /**
     * 设置Stipple原始值Y
     *
     * @param value 值
     */
    public void setStippleOriginY(int value) {
        this.stippleOriginY = value;
    }

    /**
     * 获取clip原始值X
     *
     * @return 处理结果
     */
    public int clipOriginX() {
        return clipOriginX;
    }

    /**
     * 设置Clip原始值X
     *
     * @param value 值
     */
    public void setClipOriginX(int value) {
        this.clipOriginX = value;
    }

    /**
     * 获取clip原始值Y
     *
     * @return 处理结果
     */
    public int clipOriginY() {
        return clipOriginY;
    }

    /**
     * 设置Clip原始值Y
     *
     * @param value 值
     */
    public void setClipOriginY(int value) {
        this.clipOriginY = value;
    }

    /**
     * 获取dash偏移量
     *
     * @return 处理结果
     */
    public int dashOffset() {
        return dashOffset;
    }

    /**
     * 设置Dash偏移量
     *
     * @param dashOffset dash偏移量
     */
    public void setDashOffset(int dashOffset) {
        this.dashOffset = dashOffset;
    }

    /**
     * 获取dashes
     *
     * @return 结果集合
     */
    public byte[] dashes() {
        return dashes;
    }

    /**
     * 设置Dashes
     *
     * @param dashes 参数
     */
    public void setDashes(byte[] dashes) {
        this.dashes = dashes;
    }

    /**
     * 获取subwindow模式
     *
     * @return 处理结果
     */
    public int subwindowMode() {
        return subwindowMode;
    }

    /**
     * 设置Subwindow模式
     *
     * @param subwindowMode subwindow模式
     */
    public void setSubwindowMode(int subwindowMode) {
        this.subwindowMode = subwindowMode;
    }

    /**
     * 判断是否graphicsExposures
     *
     * @return 是否满足条件
     */
    public boolean graphicsExposures() {
        return graphicsExposures;
    }

    /**
     * 设置GraphicsExposures
     *
     * @param graphicsExposures graphicsExposures
     */
    public void setGraphicsExposures(boolean graphicsExposures) {
        this.graphicsExposures = graphicsExposures;
    }

    /**
     * 获取字体
     *
     * @return 处理结果
     */
    public XFont font() {
        return font;
    }

    /**
     * 设置字体
     *
     * @param font 字体
     */
    public void setFont(XFont font) {
        this.font = font;
    }

    /**
     * 获取tile
     *
     * @return 处理结果
     */
    public XResource tile() {
        return tile;
    }

    /**
     * 设置Tile
     *
     * @param tile 参数
     */
    public void setTile(XResource tile) {
        this.tile = tile;
    }

    /**
     * 获取stipple
     *
     * @return 处理结果
     */
    public XResource stipple() {
        return stipple;
    }

    /**
     * 设置Stipple
     *
     * @param stipple 参数
     */
    public void setStipple(XResource stipple) {
        this.stipple = stipple;
    }

    /**
     * 获取clipMask
     *
     * @return 处理结果
     */
    public XResource clipMask() {
        return clipMask;
    }

    /**
     * 设置ClipMask
     *
     * @param clipMask clipMask
     */
    public void setClipMask(XResource clipMask) {
        this.clipMask = clipMask;
        this.clipByRectangles = false;
        this.clipRectangles = new ArrayList<>();
    }

    /**
     * 获取clipRectangles
     *
     * @return 结果集合
     */
    public List<Rectangle2> clipRectangles() {
        return clipRectangles;
    }

    /**
     * 设置ClipRectangles
     *
     * @param rectangles 参数
     * @param ordering 参数
     */
    public void setClipRectangles(List<Rectangle2> rectangles, int ordering) {
        this.clipRectangles = rectangles;
        this.clipOrdering = ordering;
        this.clipByRectangles = true;
        this.clipMask = null;
    }

    /**
     * 判断是否为ClipByRectangles
     *
     * @return 是否满足条件
     */
    public boolean isClipByRectangles() {
        return clipByRectangles;
    }

    /**
     * 获取clipOrdering
     *
     * @return 处理结果
     */
    public int clipOrdering() {
        return clipOrdering;
    }

    /** Rectangle used only by the GC clip list, kept simple to avoid depending on java.awt here. */
    public record Rectangle2(int x, int y, int width, int height) {
    }

    @Override
    public String typeName() {
        return "gcontext";
    }
}

package cn.oyzh.fx.plus.controls.svg;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.ResourceUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.xml.XmlDocument;
import cn.oyzh.common.xml.XmlElement;
import cn.oyzh.common.xml.XmlReader;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * svg加载器
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class SVGLoader {

    /**
     * 单例实例
     */
    public final static SVGLoader INSTANCE = new SVGLoader();

    ///**
    // * 缓存
    // */
    //private final TimedCache<String, String> cache = CacheUtil.newTimedCache(60 * 1000L);

    /**
     * 加载svg路径
     *
     * @param url 路径
     * @return 结果
     */
    public FXSVGPath load(String url) {
        if (url == null) {
            return null;
        }
        // 获取路径
        URL u = ResourceUtil.getResource(url);
        if (u == null) {
            JulLog.warn("svg file: {} is not found.", url);
            return null;
        }
        String svgPath = null;
        String svgFill = null;
        String svgStroke = null;
        String svgOpacity = null;
        String svgStrokeWidth = null;
        //        String svgWidth = null;
        //        String svgHeight = null;
        try {
            // 解析内容
            // XmlDocument document = reader.read(u.openStream());
            // XmlElement root = document.getRootElement();
            //            svgWidth = root.attributeValue("width");
            //            svgHeight = root.attributeValue("height");
            // Iterator<XmlElement> iterator = root.elementIterator("path");
            // if (iterator == null || !iterator.hasNext()) {
            //     XmlElement element = root.element("g");
            //     if (element != null) {
            //         iterator = element.elementIterator("path");
            //     }
            // }
            // 统一由 parsePathElements 解析路径，兼容直接路径与 g 分组路径
            List<XmlElement> elements = this.parsePathElements(u);
            StringBuilder content = new StringBuilder();
            boolean first = true;
            for (XmlElement element : elements) {
                String d = element.attributeValue("d");
                if (StringUtil.isNotBlank(d)) {
                    if (first) {
                        first = false;
                        content.append(d);
                    } else {
                        content.append(" ").append(d);
                    }
                }
                String fill = element.attributeValue("fill");
                if (StringUtil.isNotBlank(fill)) {
                    svgFill = fill;
                }
                String stroke = element.attributeValue("stroke");
                if (StringUtil.isNotBlank(stroke)) {
                    svgStroke = stroke;
                }
                String opacity = element.attributeValue("opacity");
                if (StringUtil.isNotBlank(opacity)) {
                    svgOpacity = opacity;
                }
                String strokeWidth = element.attributeValue("stroke-width");
                if (StringUtil.isNotBlank(strokeWidth)) {
                    svgStrokeWidth = strokeWidth;
                }
            }
            if (StringUtil.isEmpty(content)) {
                return null;
            }
            svgPath = content.toString();
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        if (svgPath == null) {
            return null;
        }
        FXSVGPath path = new FXSVGPath(svgPath);
        if (svgFill != null) {
            if (svgFill.startsWith("#")) {
                path.setFill(Paint.valueOf(svgFill));
            } else {
                int[] arr = parseRgb(svgFill);
                if (arr != null) {
                    if (svgOpacity != null) {
                        path.setFill(Color.rgb(arr[0], arr[1], arr[2], Integer.parseInt(svgOpacity)));
                    } else {
                        path.setFill(Color.rgb(arr[0], arr[1], arr[2]));
                    }
                }
            }
        }
        if (svgStroke != null) {
            if (svgStroke.startsWith("#")) {
                path.setStroke(Paint.valueOf(svgStroke));
            } else {
                int[] arr = parseRgb(svgStroke);
                if (arr != null) {
                    if (svgOpacity != null) {
                        path.setStroke(Color.rgb(arr[0], arr[1], arr[2], Integer.parseInt(svgOpacity)));
                    } else {
                        path.setStroke(Color.rgb(arr[0], arr[1], arr[2]));
                    }
                }
            }
        }
        if (svgStrokeWidth != null) {
            path.setStrokeWidth(Double.parseDouble(svgStrokeWidth));
        }
        //        if (svgWidth != null && svgHeight != null) {
        //            path.setProp("width", Double.parseDouble(svgWidth));
        //            path.setProp("height", Double.parseDouble(svgHeight));
        //        }
        return path;
    }

    /**
     * 加载svg路径列表
     * 与 load 不同，此方法保留svg中每条path为独立的FXSVGPath，以便分别着色渲染
     *
     * @param url 路径
     * @return 结果
     */
    public List<FXSVGPath> loadPaths(String url) {
        if (url == null) {
            return null;
        }
        // 获取路径
        URL u = ResourceUtil.getResource(url);
        if (u == null) {
            JulLog.warn("svg file: {} is not found.", url);
            return null;
        }
        List<FXSVGPath> paths = new ArrayList<>();
        try {
            List<XmlElement> elements = this.parsePathElements(u);
            for (XmlElement element : elements) {
                String d = element.attributeValue("d");
                if (StringUtil.isBlank(d)) {
                    continue;
                }
                FXSVGPath path = new FXSVGPath(d);
                // 逐条应用原始样式，保留svg自带的填充、描边、透明度与线宽
                this.applyStyle(path, element);
                paths.add(path);
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return paths.isEmpty() ? null : paths;
    }

    /**
     * 解析svg中的所有path元素
     * 优先读取根节点下的path，没有时再读取g分组下的path
     *
     * @param u svg地址
     * @return path元素列表
     * @throws Exception 异常
     */
    private List<XmlElement> parsePathElements(URL u) throws Exception {
        List<XmlElement> elements = new ArrayList<>();
        try (XmlReader reader = new XmlReader()) {
            XmlDocument document = reader.read(u.openStream());
            XmlElement root = document.getRootElement();
            if (root == null) {
                return elements;
            }
            Iterator<XmlElement> iterator = root.elementIterator("path");
            if (iterator != null) {
                while (iterator.hasNext()) {
                    elements.add(iterator.next());
                }
            }
            if (elements.isEmpty()) {
                Iterator<XmlElement> groups = root.elementIterator("g");
                if (groups != null) {
                    while (groups.hasNext()) {
                        XmlElement group = groups.next();
                        Iterator<XmlElement> it = group.elementIterator("path");
                        if (it != null) {
                            while (it.hasNext()) {
                                elements.add(it.next());
                            }
                        }
                    }
                }
            }
        }
        return elements;
    }

    /**
     * 为路径应用svg元素上的样式
     *
     * @param path    路径
     * @param element svg元素
     */
    private void applyStyle(FXSVGPath path, XmlElement element) {
        double alpha = 1.0;
        String opacity = element.attributeValue("opacity");
        if (StringUtil.isNotBlank(opacity)) {
            try {
                alpha = Double.parseDouble(opacity.trim());
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
        Paint fill = this.parsePaint(element.attributeValue("fill"), alpha);
        if (fill != null) {
            path.setFill(fill);
        }
        Paint stroke = this.parsePaint(element.attributeValue("stroke"), alpha);
        if (stroke != null) {
            path.setStroke(stroke);
        }
        String strokeWidth = element.attributeValue("stroke-width");
        if (StringUtil.isNotBlank(strokeWidth)) {
            try {
                path.setStrokeWidth(Double.parseDouble(strokeWidth.trim()));
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
    }

    /**
     * 解析颜色值
     * 支持 #hex 与 rgb(...) 两种写法
     *
     * @param value 颜色值
     * @param alpha 透明度
     * @return 颜色，解析失败时返回 null
     */
    private Paint parsePaint(String value, double alpha) {
        if (StringUtil.isBlank(value)) {
            return null;
        }
        value = value.trim();
        if (value.startsWith("#")) {
            try {
                return Paint.valueOf(value);
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
                return null;
            }
        }
        int[] arr = parseRgb(value);
        if (arr != null) {
            return Color.rgb(arr[0], arr[1], arr[2], alpha);
        }
        return null;
    }

    /**
     * 解析rgb颜色字符串
     *
     * @param rgb rgb颜色字符串，如 rgb(255,255,255)
     * @return rgb颜色数组，解析失败时返回 null
     */
    private int[] parseRgb(String rgb) {
        if (rgb.contains("(") && rgb.contains(")")) {
            try {
                String[] arr = rgb.substring(rgb.indexOf("(") + 1, rgb.indexOf(")")).split(",");
                int r = Integer.parseInt(arr[0]);
                int g = Integer.parseInt(arr[1]);
                int b = Integer.parseInt(arr[2]);
                return new int[]{r, g, b};
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
        return null;
    }

    ///**
    // * 加载svg内容
    // *
    // * @param url 路径
    // * @return 结果
    // */
    //public String loadContent(String url) {
    //    if (url == null) {
    //        return null;
    //    }
    //    // 返回常量池地址
    //    url = url.trim();
    //    // url = url.trim().intern();
    //    // 缓存
    //    if (this.cache.containsKey(url)) {
    //        return this.cache.get(url);
    //    }
    //    // 获取路径
    //    URL u = ResourceUtil.getResource(url);
    //    if (u == null) {
    //        JulLog.warn("svg file: {} is not found.", url);
    //        return null;
    //    }
    //    String svgPath = null;
    //    try (XmlReader reader = new XmlReader()) {
    //        // 解析内容
    //        XmlDocument document = reader.read(u.openStream());
    //        XmlElement root = document.getRootElement();
    //        Iterator<XmlElement> iterator = root.elementIterator("path");
    //        if (iterator == null || !iterator.hasNext()) {
    //            XmlElement element = root.element("g");
    //            if (element != null) {
    //                iterator = element.elementIterator("path");
    //            }
    //        }
    //        StringBuilder content = new StringBuilder();
    //        if (iterator != null) {
    //            boolean first = true;
    //            while (iterator.hasNext()) {
    //                XmlElement element = iterator.next();
    //                String d = element.attributeValue("d");
    //                if (StringUtil.isNotBlank(d)) {
    //                    if (first) {
    //                        first = false;
    //                        content.append(d);
    //                    } else {
    //                        content.append(" ").append(d);
    //                    }
    //                }
    //            }
    //        }
    //        if (content.isEmpty()) {
    //            return null;
    //        }
    //        svgPath = content.toString();
    //        // 添加到缓存
    //        this.cache.put(url, svgPath);
    //    } catch (Exception e) {
    //        e.printStackTrace();
    //    }
    //    return svgPath;
    //}
}

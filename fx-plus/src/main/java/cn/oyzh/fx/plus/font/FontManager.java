package cn.oyzh.fx.plus.font;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.window.StageAdapter;
import cn.oyzh.fx.plus.window.StageManager;
import javafx.event.EventTarget;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 字体管理器
 *
 * @author oyzh
 * @since 2024-04-06
 */

public class FontManager {

    /**
     * 默认字体
     */
    public static Font defaultFont = getDefaultFont();

    /**
     * 默认字体名称
     */
    public static String defaultFontFamily = defaultFont.getFamily();

    /**
     * 字体缓存
     */
    private static final FontCache CACHE = new FontCache();

    /**
     * 当前字体
     */
    private static Font currentFont;

    /**
     * 获取默认字体
     *
     * @return 结果
     */
    private static Font getDefaultFont() {
        try {
            if (OSUtil.isLinux()) {
                List<String> fontCandidates = List.of("Ubuntu", "Noto Sans CJK SC", "WenQuanYi Micro Hei", "DejaVu Sans");
                List<String> families = Font.getFamilies();
                for (String family : fontCandidates) {
                    if (families.contains(family)) {
                        return Font.font(family);
                    }
                }
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return Font.getDefault();
    }

    /**
     * 获取当前字体
     *
     * @return 当前字体
     */
    public static Font currentFont() {
        if (currentFont == null) {
            return defaultFont;
        }
        return currentFont;
    }

    /**
     * 获取当前字体大小
     *
     * @return 当前字体大小
     */
    public static double currentFontSize() {
        return currentFont().getSize();
    }

    /**
     * 应用字体
     *
     * @param config 字体配置
     */
    public static void apply(FontConfig config) {
        if (config != null && StringUtil.isNotEmpty(config.getFamily()) && config.getWeight() != null && config.getSize() != null) {
            try {
                apply(toFont(config));
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
    }

    /**
     * 应用字体
     *
     * @param font 字体
     */
    public static void apply(Font font) {
        if (font == null) {
            return;
        }
        try {
            // 缓存字体
            font = cacheFont(font);
            // 变更颜色
            List<StageAdapter> adapters = StageManager.allStages();
            for (StageAdapter adapter : adapters) {
                applyCycle(adapter.root(), font);
            }
            // 设置当前字体
            currentFont = font;
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }

    /**
     * 应用字体，循环处理
     *
     * @param root 根节点
     * @param font 字体
     */
    private static void applyCycle(EventTarget root, Font font) {
        if (root instanceof FontAdapter adapter) {
            adapter.changeFont(font);
        }
        if (root instanceof Parent parent) {
            for (Node node : new CopyOnWriteArrayList<>(parent.getChildrenUnmodifiable())) {
                applyCycle(node, font);
            }
        } else if (root instanceof Popup popup) {
            for (Node node : new CopyOnWriteArrayList<>(popup.getContent())) {
                applyCycle(node, font);
            }
        } else if (root instanceof Stage stage) {
            applyCycle(stage.getScene(), font);
        } else if (root instanceof Window window) {
            applyCycle(window.getScene(), font);
        } else if (root instanceof Scene scene) {
            applyCycle(scene.getRoot(), font);
        }
    }

    /**
     * 缓存字体
     *
     * @param font 字体
     * @return 缓存后的字体
     */
    public static Font cacheFont(Font font) {
        if (font != null) {
            // 从缓存中获取
            if (!CACHE.contains(font)) {
                CACHE.add(font);
            } else {
                font = CACHE.get(font);
                if (JulLog.isDebugEnabled()) {
                    JulLog.debug("get font from cache, font:{}", font);
                }
            }
        }
        return font;
    }

    /**
     * font配置转font
     *
     * @param config 配置
     * @return font
     */
    public static Font toFont(FontConfig config) {
        if (config == null) {
            return Font.getDefault();
        }
        Font font = Font.font(config.getFamily(), FontWeight.findByWeight(config.getWeight()), config.getSize());
        return cacheFont(font);
    }
}

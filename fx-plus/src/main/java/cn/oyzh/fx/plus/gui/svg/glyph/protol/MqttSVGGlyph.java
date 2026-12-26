package cn.oyzh.fx.plus.gui.svg.glyph.protol;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * MQTT 协议 SVG 图标控件
 *
 * @author oyzh
 * @since 2026-12-26
 */
public class MqttSVGGlyph extends SVGGlyph {

    /**
     * 构造 MQTT 协议 SVG 图标控件
     */
    public MqttSVGGlyph() {
        super("/fx-svg/protol/MQTT.svg");
    }

    /**
     * 构造指定尺寸的 MQTT 协议 SVG 图标控件
     *
     * @param size 尺寸
     */
    public MqttSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}
package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * InfluxDB 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class InfluxDBSVGGlyph extends SVGGlyph {

    /**
     * 构造 InfluxDB 数据库 SVG 图标控件
     */
    public InfluxDBSVGGlyph() {
        super("/fx-svg/database/influxdb.svg");
    }

    /**
     * 构造指定尺寸的 InfluxDB 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public InfluxDBSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

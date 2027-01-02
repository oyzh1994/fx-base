package cn.oyzh.fx.plus.gui.svg.glyph.database;

import cn.oyzh.fx.plus.controls.svg.SVGGlyph;

/**
 * Apache Cassandra 数据库 SVG 图标控件
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class CassandraSVGGlyph extends SVGGlyph {

    /**
     * 构造Apache Cassandra 数据库 SVG 图标控件
     */
    public CassandraSVGGlyph() {
        super("/fx-svg/database/cassandra.svg");
    }

    /**
     * 构造指定尺寸的Apache Cassandra 数据库 SVG 图标控件
     *
     * @param size 尺寸
     */
    public CassandraSVGGlyph(String size) {
        this();
        this.setSizeStr(size);
    }
}

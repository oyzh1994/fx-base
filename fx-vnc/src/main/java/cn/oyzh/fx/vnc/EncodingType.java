package cn.oyzh.fx.vnc;

import cn.oyzh.common.util.StringUtil;

import java.util.LinkedHashSet;

/**
 * VNC 编码类型（设置项枚举）。
 *
 * <p>取代原 com.glavsoft.rfb.encoding.EncodingType：旧 TightVNC 实现已停用并整段注释，
 * 但连接配置页的编码下拉框仍需枚举值。这里重新定义轻量枚举，只保留设置项所需的
 * name 与常用编码集合，去掉对已停用 Decoder 类的依赖。name 与原枚举完全一致，
 * 保证已保存连接里 encoding 配置字符串通用、回显正常。</p>
 *
 * @author oyzh
 * @since 2026-12-22
 */
public enum EncodingType {
    RAW_ENCODING(0, "Raw"),
    COPY_RECT(1, "CopyRect"),
    RRE(2, "RRE"),
    HEXTILE(5, "Hextile"),
    ZLIB(6, "ZLib"),
    TIGHT(7, "Tight"),
    ZRLE(16, "ZRLE");

    private final int id;
    private final String name;

    EncodingType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * 获取标识。
     *
     * @return 处理结果。
     */
    public int getId() {
        return this.id;
    }

    /**
     * 获取名称。
     *
     * @return 处理结果。
     */
    public String getName() {
        return this.name;
    }

    /**
     * 设置页可选的常用编码，顺序与原枚举一致。
     */
    public static final LinkedHashSet<EncodingType> ordinaryEncodings = new LinkedHashSet<>();

    static {
        ordinaryEncodings.add(ZRLE);
        ordinaryEncodings.add(TIGHT);
        ordinaryEncodings.add(ZLIB);
        ordinaryEncodings.add(HEXTILE);
        ordinaryEncodings.add(RRE);
        ordinaryEncodings.add(COPY_RECT);
        ordinaryEncodings.add(RAW_ENCODING);
    }

    /**
     * 根据参数创建标识。
     *
     * @param id 标识。
     * @return 处理结果。
     */
    public static EncodingType ofId(int id) {
        for (EncodingType type : values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        return RAW_ENCODING;
    }

    /**
     * 根据参数创建名称。
     *
     * @param name 名称。
     * @return 处理结果。
     */
    public static EncodingType ofName(String name) {
        for (EncodingType type : values()) {
            if (StringUtil.endsWithIgnoreCase(name, type.name)) {
                return type;
            }
        }
        return RAW_ENCODING;
    }
}

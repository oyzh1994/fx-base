package cn.oyzh.fx.xserver.resource;

/**
 * A window property: a named, typed blob of data that clients publish and read.
 *
 * <p>Window managers live on these - {@code WM_NAME}, {@code WM_NORMAL_HINTS},
 * {@code _NET_WM_STATE} - and toolkits use them to pass clipboard contents around, so they are
 * stored verbatim.
 *
 * <p>Values are held in big-endian order regardless of which client wrote them, and converted to
 * the reading client's byte order on the way out. A property written by a little-endian client and
 * read by a big-endian one would otherwise come back byte swapped, which breaks the 16 and 32 bit
 * formats that toolkits rely on.
 *
 * @author oyzh
 * @since 2026-10-16
 */
public final class XProperty {

    public static final int FORMAT_8 = 8;
    public static final int FORMAT_16 = 16;
    public static final int FORMAT_32 = 32;

    private final int nameAtom;
    private int typeAtom;
    private int format;
    private byte[] data;

    /**
     * 构造XProperty实例
     *
     * @param nameAtom 名称Atom
     * @param typeAtom 类型Atom
     * @param format 格式
     * @param data 数据
     */
    public XProperty(int nameAtom, int typeAtom, int format, byte[] data) {
        this.nameAtom = nameAtom;
        this.typeAtom = typeAtom;
        this.format = format;
        this.data = data;
    }

    /**
     * 获取名称Atom
     *
     * @return 处理结果
     */
    public int nameAtom() {
        return nameAtom;
    }

    /**
     * 获取类型Atom
     *
     * @return 处理结果
     */
    public int typeAtom() {
        return typeAtom;
    }

    /**
     * 设置类型Atom
     *
     * @param typeAtom 类型Atom
     */
    public void setTypeAtom(int typeAtom) {
        this.typeAtom = typeAtom;
    }

    /**
     * 格式化
     *
     * @return 处理结果
     */
    public int format() {
        return format;
    }

    /**
     * 设置格式
     *
     * @param format 格式
     */
    public void setFormat(int format) {
        this.format = format;
    }

    /**
     * Raw value in big-endian order.
     */
    public byte[] data() {
        return data;
    }

    /**
     * 设置数据
     *
     * @param data 数据
     */
    public void setData(byte[] data) {
        this.data = data;
    }

    /**
     * Number of items, where an item is 1, 2 or 4 bytes depending on the format.
     */
    public int itemCount() {
        int unit = format / 8;
        return unit == 0 ? 0 : data.length / unit;
    }

    /**
     * Size in bytes of {@code count} items of this property's format.
     *
     * @param count 数量
     */
    public int byteLength(int count) {
        return count * (format / 8);
    }
}

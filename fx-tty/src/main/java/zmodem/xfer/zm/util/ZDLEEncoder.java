package zmodem.xfer.zm.util;


import zmodem.xfer.zm.packet.Format;
import zmodem.xfer.zm.proto.Escape;

public class ZDLEEncoder {

    private byte[] raw;
    private byte[] zdle;
    private int zdleLen;
    private Format format;


    /**
     * 构造ZDLEEncoder实例
     *
     * @param data 数据
     */
    public ZDLEEncoder(byte[] data) {
        this(data, Format.BIN);
    }

    /**
     * 构造ZDLEEncoder实例
     *
     * @param data 数据
     * @param fmt 参数
     */
    public ZDLEEncoder(byte[] data, Format fmt) {
        raw = data;
        format = fmt;
        zdle = new byte[raw.length * 2];
        encode();
    }

    /**
     * 放入Zdle
     *
     * @param b 参数
     */
    private void putZdle(byte b) {
        zdle[zdleLen] = b;
        zdleLen++;
    }

    /**
     * 编码
     */
    private void encode() {
        byte previous = 0;
        for (byte b : raw) {

            if ((!format.hex()) && Escape.mustEscape(b, previous, false)) {
                putZdle(ZModemCharacter.ZDLE.value());
                b = Escape.escapeIt(b);
            }

            putZdle(b);
            previous = b;
        }
    }

    /**
     * 获取raw
     *
     * @return 结果集合
     */
    public byte[] raw() {
        return raw;
    }

    /**
     * 获取zdleLen
     *
     * @return 处理结果
     */
    public int zdleLen() {
        return zdleLen;
    }

    /**
     * 获取zdle
     *
     * @return 结果集合
     */
    public byte[] zdle() {
        return zdle;

    }

}

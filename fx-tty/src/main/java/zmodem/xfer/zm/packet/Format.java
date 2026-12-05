package zmodem.xfer.zm.packet;


import zmodem.xfer.util.CRC;
import zmodem.xfer.zm.util.ZModemCharacter;

public enum Format {

    BIN32(1, CRC.Type.CRC32, ZModemCharacter.ZBIN32),
    BIN(1, CRC.Type.CRC16, ZModemCharacter.ZBIN),
    HEX(2, CRC.Type.CRC16, ZModemCharacter.ZHEX);


    /**
     * 从字节
     *
     * @param b 参数
     * @return 处理结果
     */
    public static Format fromByte(byte b) {
        for (Format ft : values()) {
            if (ft.character() == b)
                return ft;
        }
        return null;
    }

    private int width;
    private CRC.Type crc;
    private ZModemCharacter character;

    /**
     * 构造Format实例
     *
     * @param bw 参数
     * @param crct 参数
     * @param fmt 参数
     */
    private Format(int bw, CRC.Type crct, ZModemCharacter fmt) {
        width = bw;
        crc = crct;
        character = fmt;
    }

    /**
     * 获取crc
     *
     * @return 处理结果
     */
    public CRC.Type crc() {
        return crc;
    }

    /**
     * 获取character
     *
     * @return 处理结果
     */
    public byte character() {
        return character.value();
    }

    /**
     * 获取宽度
     *
     * @return 处理结果
     */
    public int width() {
        return width;
    }

    /**
     * 判断是否hex
     *
     * @return 是否满足条件
     */
    public boolean hex() {
        return (this == HEX);
    }

}
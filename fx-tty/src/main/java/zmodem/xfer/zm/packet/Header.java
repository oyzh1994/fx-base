package zmodem.xfer.zm.packet;


import zmodem.xfer.util.Arrays;
import zmodem.xfer.util.Buffer;
import zmodem.xfer.util.ByteBuffer;
import zmodem.xfer.util.CRC;
import zmodem.xfer.util.HexBuffer;
import zmodem.xfer.util.InvalidChecksumException;
import zmodem.xfer.zm.util.ZDLEEncoder;
import zmodem.xfer.zm.util.ZMPacket;
import zmodem.xfer.zm.util.ZModemCharacter;

public class Header extends ZMPacket {

    /**
     * 获取unmarshall
     *
     * @param buff 参数
     * @return 处理结果
     */
    public static Header unmarshall(Buffer buff) {

        Format fmt = null;

        while (fmt == null)
            fmt = Format.fromByte(buff.get());

        if (fmt.hex())
            buff = buff.asHexBuffer();

        CRC crc = new CRC(fmt.crc());
        byte b;

        b = buff.get();
        crc.update(b);
        ZModemCharacter type = ZModemCharacter.forbyte(b);
        if (type == null) {
            throw new InvalidChecksumException();
        }

        byte[] data = new byte[4];
        for (int i = 0; i < data.length; i++) {
            b = buff.get();
            crc.update(b);
            data[i] = b;
        }
        crc.finalized();

        byte[] netCrc = new byte[crc.size()];
        buff.get(netCrc);

        if (!Arrays.equals(netCrc, crc.getBytes()))
            throw new InvalidChecksumException();

        return new Header(fmt, type, data);
    }


    private Format format;
    private ZModemCharacter type;
    private byte[] data = {0, 0, 0, 0};

    /**
     * 构造Header实例
     *
     * @param fFmt fFmt
     */
    private Header(Format fFmt) {
        format = fFmt;
    }

    /**
     * 构造Header实例
     *
     * @param fFmt fFmt
     * @param fType f类型
     */
    public Header(Format fFmt, ZModemCharacter fType) {
        this(fFmt);
        type = fType;
    }

    /**
     * 构造Header实例
     *
     * @param fFmt fFmt
     * @param fType f类型
     * @param flags 参数
     */
    public Header(Format fFmt, ZModemCharacter fType, byte[] flags) {
        this(fFmt, fType);
        setFlags(flags);
    }

    /**
     * 构造Header实例
     *
     * @param fFmt fFmt
     * @param fType f类型
     * @param pos 参数
     */
    public Header(Format fFmt, ZModemCharacter fType, int pos) {
        this(fFmt, fType);
        setPos(pos);
    }


    /**
     * 获取类型
     *
     * @return 处理结果
     */
    public ZModemCharacter type() {
        return type;
    }

    /**
     * 格式化
     *
     * @return 处理结果
     */
    public Format format() {
        return format;
    }

    /**
     * 设置Flags
     *
     * @param flags 参数
     */
    public void setFlags(byte[] flags) {
        data = Arrays.copyOf(flags, flags.length);
    }

    /**
     * 获取Flags
     *
     * @return 获取到的Flags
     */
    public byte[] getFlags() {
        return data;
    }

    /**
     * 设置Pos
     *
     * @param num 数值
     */
    public void setPos(int num) {
        data = Arrays.fromInt(num, Arrays.Endianness.Little);
    }

    /**
     * 获取Pos
     *
     * @return 获取到的Pos
     */
    public int getPos() {
        return Arrays.toInt(data, Arrays.Endianness.Little);
    }

    @Override
    public Buffer marshall() {
        ZDLEEncoder encoder;

        Buffer buff;
        if (format.hex())
            buff = HexBuffer.allocate(16);
        else
            buff = ByteBuffer.allocate(32);

        CRC crc = new CRC(format.crc());

        crc.update(type.value());
        buff.put(type.value());

        crc.update(data);
        encoder = new ZDLEEncoder(data, format);
        buff.put(encoder.zdle(), 0, encoder.zdleLen());


        crc.finalized();

        encoder = new ZDLEEncoder(crc.getBytes(), format);
        buff.put(encoder.zdle(), 0, encoder.zdleLen());

        buff.flip();

        return buff.asByteBuffer();

    }

    @Override
    public String toString() {
        return type + ", " + format + ", " + "{" + data[0] + "," + data[1] + "," + data[2] + "," + data[3] + "}";
    }

}

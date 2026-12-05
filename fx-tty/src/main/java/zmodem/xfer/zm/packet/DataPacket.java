package zmodem.xfer.zm.packet;


import zmodem.xfer.util.Arrays;
import zmodem.xfer.util.Buffer;
import zmodem.xfer.util.ByteBuffer;
import zmodem.xfer.util.CRC;
import zmodem.xfer.util.InvalidChecksumException;
import zmodem.xfer.zm.util.ZDLEEncoder;
import zmodem.xfer.zm.util.ZMPacket;
import zmodem.xfer.zm.util.ZModemCharacter;

public class DataPacket extends ZMPacket {

    /**
     * 获取unmarshall
     *
     * @param buff 参数
     * @param crc 参数
     * @return 处理结果
     */
    public static DataPacket unmarshall(Buffer buff, CRC crc) {
        byte[] data = new byte[buff.remaining() - crc.size() - 1];

        buff.get(data);

        ZModemCharacter type;
        type = ZModemCharacter.forbyte(buff.get());
        if (type == null) {
            throw new InvalidChecksumException();
        }


        byte[] netCrc = new byte[crc.size()];
        buff.get(netCrc);

        if (!Arrays.equals(netCrc, crc.getBytes()))
            throw new InvalidChecksumException();

        return new DataPacket(type, data);
    }


    private final ZModemCharacter type;
    private byte[] data = new byte[0];

    /**
     * 构造DataPacket实例
     *
     * @param fe 参数
     */
    public DataPacket(ZModemCharacter fe) {
        type = fe;
    }

    /**
     * 构造DataPacket实例
     *
     * @param fr 参数
     * @param d 参数
     */
    public DataPacket(ZModemCharacter fr, byte[] d) {
        this(fr);
        data = d;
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
     * 获取数据
     *
     * @return 结果集合
     */
    public byte[] data() {
        return data;
    }

    /**
     * 设置数据
     *
     * @param d 参数
     */
    public void setData(byte[] d) {
        data = d;
    }

    /**
     * 复制数据
     *
     * @param d 参数
     */
    public void copyData(byte[] d) {
        data = Arrays.copyOf(d, d.length);
    }

    @Override
    public Buffer marshall() {
        ZDLEEncoder encoder;
        ByteBuffer buff = ByteBuffer.allocate(data.length * 2 + 64);

        CRC crc = new CRC(CRC.Type.CRC16);

        encoder = new ZDLEEncoder(data);

        crc.update(data);
        buff.put(encoder.zdle(), 0, encoder.zdleLen());

        buff.put(ZModemCharacter.ZDLE.value());

        crc.update(type.value());
        buff.put(type.value());

        crc.finalized();

        encoder = new ZDLEEncoder(crc.getBytes());
        buff.put(encoder.zdle(), 0, encoder.zdleLen());

        buff.flip();

        return buff;
    }


    @Override
    public String toString() {
        return type + ":" + data.length + " bytes";
    }
}

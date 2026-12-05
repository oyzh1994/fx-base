package zmodem.xfer.util;

/**
 * Created by Muzeffer on 2016/6/30.
 */
public interface XCRC {
    /**
     * 获取CRC长度
     *
     * @return 获取到的CRC长度
     */
    int getCRCLength();

    /**
     * 获取calcCRC
     *
     * @param block 参数
     * @return 处理结果
     */
    long calcCRC(byte[] block);
}

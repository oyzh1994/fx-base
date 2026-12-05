package zmodem.xfer.zm.util;


import zmodem.xfer.util.Buffer;

public abstract class ZMPacket {
    /**
     * 获取marshall
     *
     * @return 处理结果
     */
    public abstract Buffer marshall();

}

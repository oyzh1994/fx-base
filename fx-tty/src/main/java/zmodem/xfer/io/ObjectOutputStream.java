package zmodem.xfer.io;

import java.io.IOException;

public abstract class ObjectOutputStream<T> {
    /**
     * 写入
     *
     * @param o 参数
     * @throws IOException 异常
     */
    public abstract void write(T o) throws IOException;
}

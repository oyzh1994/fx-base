package zmodem.xfer.io;

import java.io.IOException;

public abstract class ObjectInputStream<T> {
    /**
     * 读取
     *
     * @return 处理结果
     * @throws IOException 异常
     */
    public abstract T read() throws IOException;
}

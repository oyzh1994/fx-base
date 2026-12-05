package zmodem;

import zmodem.xfer.zm.util.Modem;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;

public class XModem {
    private Modem modem;

    /**
     * 构造XModem实例
     *
     * @param inputStream 输入流
     * @param outputStream 输出流
     */
    public XModem(InputStream inputStream, OutputStream outputStream) {
        this.modem = new Modem(inputStream, outputStream);
    }

    /**
     * 发送
     *
     * @param file 文件
     * @param useBlock1K useBlock1K
     * @throws IOException 异常
     * @throws InterruptedException 异常
     */
    public void send(Path file, boolean useBlock1K) throws IOException, InterruptedException {
        modem.send(file, useBlock1K);
    }

    /**
     * 接收
     *
     * @param file 文件
     * @throws IOException 异常
     */
    public void receive(Path file) throws IOException {
        modem.receive(file, false);
    }
}

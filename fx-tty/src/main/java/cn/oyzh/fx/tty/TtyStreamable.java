package cn.oyzh.fx.tty;

import com.jediterm.terminal.TtyConnector;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Consumer;

/**
 * 可流式访问的终端连接器接口，在 {@link TtyConnector} 基础上暴露底层的输入流与输出流。
 *
 * @author oyzh
 * @since 2026-10-03
 */
public interface TtyStreamable extends TtyConnector {

    /**
     * 获取真实的输入流
     *
     * @return 输入流
     */
    InputStream input();

    /**
     * 获取真实的输出流
     *
     * @return 输出流
     */
    OutputStream output();

    /**
     * 写入行
     *
     * @param str 内容
     * @throws IOException 异常
     */
    default void writeLine(String str) throws IOException {
        this.write(str + "\r");
    }

    /**
     * 读取字符后的处理回调。
     *
     * @param buffer 数据缓冲区
     * @param offset 偏移
     * @param length 长度
     * @throws IOException IO异常
     */
    default void onRead(char[] buffer, int offset, int length) throws IOException {
    }

    /**
     * 设置终端输出监听器，读取到输出数据时回调。
     *
     * @param listener 输出监听器，可为 null
     */
    default void setOutputListener(Consumer<String> listener) {
    }
}

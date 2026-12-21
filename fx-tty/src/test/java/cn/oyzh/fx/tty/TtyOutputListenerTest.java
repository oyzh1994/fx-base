package cn.oyzh.fx.tty;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * 终端连接器输出监听测试：验证读取到的输出按偏移和长度通知监听器。
 *
 * @author oyzh
 * @since 2026-12-21
 */
public class TtyOutputListenerTest {

    /**
     * 读取到的输出按偏移和长度通知监听器
     *
     * @throws Exception 异常
     */
    @Test
    public void readNotifiesOutputListener() throws Exception {
        TestStreamConnector connector = new TestStreamConnector();
        List<String> outputs = new ArrayList<>();
        connector.setOutputListener(outputs::add);
        connector.reader = new StringReader("hello world");
        char[] buf = new char[5];
        assertEquals(5, connector.read(buf, 0, 5));
        connector.reader = new StringReader("world");
        char[] buf2 = new char[8];
        assertEquals(5, connector.read(buf2, 1, 5));
        assertEquals(List.of("hello", "world"), outputs);
    }

    /**
     * 无监听器或监听器异常不影响读取
     *
     * @throws Exception 异常
     */
    @Test
    public void listenerFailureDoesNotBreakRead() throws Exception {
        TestStreamConnector connector = new TestStreamConnector();
        connector.reader = new StringReader("abc");
        char[] buf = new char[3];
        assertEquals(3, connector.read(buf, 0, 3));
        connector.setOutputListener(text -> {
            throw new IllegalStateException("boom");
        });
        connector.reader = new StringReader("def");
        assertEquals(3, connector.read(buf, 0, 3));
    }

    /**
     * 简单流连接器
     */
    private static final class TestStreamConnector extends TtyStreamConnector {

        private volatile boolean closed;

        private TestStreamConnector() {
            super(StandardCharsets.UTF_8);
        }

        @Override
        public InputStream input() {
            return new ByteArrayInputStream(new byte[0]);
        }

        @Override
        public OutputStream output() {
            return new ByteArrayOutputStream();
        }

        @Override
        public boolean isConnected() {
            return !this.closed;
        }

        @Override
        public void close() {
            this.closed = true;
        }

        @Override
        public String getName() {
            return "output-listener-test";
        }

    }
}

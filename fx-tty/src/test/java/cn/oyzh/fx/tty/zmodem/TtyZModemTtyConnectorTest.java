package cn.oyzh.fx.tty.zmodem;

import cn.oyzh.fx.tty.TtyStreamConnector;
import com.jediterm.terminal.Terminal;
import org.junit.Test;
import zmodem.xfer.zm.util.ZModemCharacter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * ZModem帧检测测试。
 *
 * @author oyzh
 * @since 2026-10-21
 */
public class TtyZModemTtyConnectorTest {

    /**
     * 执行detects前缀SplitAcrossReads处理
     *
     * @throws Exception 异常
     */
    @Test(timeout = 5000)
    public void detectsPrefixSplitAcrossReads() throws Exception {
        byte[] frame = {'*', '*', (byte) ZModemCharacter.ZDLE.value(), 'B', '0', '1'};
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] data = new byte[input.length + frame.length];
        System.arraycopy(input, 0, data, 0, input.length);
        System.arraycopy(frame, 0, data, input.length, frame.length);
        AtomicReference<byte[]> detectedFrame = new AtomicReference<>();

        TtyStreamConnector source = new TtyStreamConnector(StandardCharsets.UTF_8) {
            @Override
            public InputStream input() {
                return new ByteArrayInputStream(data);
            }

            @Override
            public OutputStream output() {
                return new ByteArrayOutputStream();
            }

            @Override
            public boolean isConnected() {
                return true;
            }

            @Override
            public String getName() {
                return "split-prefix";
            }
        };

        TtyZModemTtyConnector connector = new TtyZModemTtyConnector(terminalStub(), source) {
            @Override
            protected TtyZModemProcessor createProcessor(byte[] frame, InputStream input,
                                                          OutputStream output, TtyZModemTerminal terminal) {
                detectedFrame.set(frame);
                return new TtyZModemProcessor(frame, input, output, terminal) {
                    @Override
                    public void process() {
                    }
                };
            }
        };

        StringBuilder received = new StringBuilder();
        char[] buffer = new char[32];
        for (int i = 0; i < 20 && detectedFrame.get() == null; i++) {
            int length = connector.read(buffer, 0, buffer.length);
            if (length > 0) {
                received.append(buffer, 0, length);
            }
        }

        assertEquals("hello", received.toString());
        assertArrayEquals(frame, detectedFrame.get());
    }

    /**
     * 执行detects帧头信息DelayedAfter前缀处理
     *
     * @throws Exception 异常
     */
    @Test(timeout = 5000)
    public void detectsFrameHeaderDelayedAfterPrefix() throws Exception {
        byte[] frame = {'*', '*', (byte) ZModemCharacter.ZDLE.value(), 'B', '0', '0'};
        AtomicReference<byte[]> detectedFrame = new AtomicReference<>();
        InputStream input = new InputStream() {
            private int index;

            @Override
            public int read() throws IOException {
                if (this.index >= frame.length) {
                    return -1;
                }
                if (this.index == 3) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new IOException(e);
                    }
                }
                return frame[this.index++] & 0xFF;
            }

            @Override
            public int available() {
                return this.index < 3 ? frame.length - this.index : 0;
            }
        };
        TtyZModemDetectingInputStream stream = new TtyZModemDetectingInputStream(input, detectedFrame::set);

        while (stream.read() >= 0) {
        }

        assertArrayEquals(frame, detectedFrame.get());
    }

    /**
     * 执行ignores终端输入DuringTransfer处理
     *
     * @throws Exception 异常
     */
    @Test(timeout = 5000)
    public void ignoresTerminalInputDuringTransfer() throws Exception {
        byte[] frame = {'*', '*', (byte) ZModemCharacter.ZDLE.value(), 'B', '0', '1'};
        AtomicBoolean cancelled = new AtomicBoolean(false);
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicReference<Throwable> readError = new AtomicReference<>();
        ByteArrayOutputStream protocolOutput = new ByteArrayOutputStream();

        TtyStreamConnector source = new TtyStreamConnector(StandardCharsets.UTF_8) {
            @Override
            public InputStream input() {
                return new ByteArrayInputStream(frame);
            }

            @Override
            public OutputStream output() {
                return protocolOutput;
            }

            @Override
            public boolean isConnected() {
                return true;
            }

            @Override
            public String getName() {
                return "input-guard";
            }
        };

        TtyZModemTtyConnector connector = new TtyZModemTtyConnector(terminalStub(), source) {
            @Override
            protected TtyZModemProcessor createProcessor(byte[] frame, InputStream input,
                                                          OutputStream output, TtyZModemTerminal terminal) {
                return new TtyZModemProcessor(frame, input, output, terminal) {
                    @Override
                    public void process() {
                        entered.countDown();
                        try {
                            release.await(5, TimeUnit.SECONDS);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }

                    @Override
                    public void cancel() {
                        cancelled.set(true);
                    }
                };
            }
        };

        Thread reader = new Thread(() -> {
            try {
                char[] buffer = new char[32];
                while (connector.read(buffer, 0, buffer.length) >= 0) {
                    // 读取到流结束
                }
            } catch (Throwable e) {
                readError.set(e);
            }
        });
        reader.start();

        assertTrue("processor was not entered", entered.await(5, TimeUnit.SECONDS));
        connector.write("echo SHOULD_NOT_LEAK\n");
        connector.write(new byte[]{0x03});

        assertEquals(0, protocolOutput.size());
        assertTrue(cancelled.get());

        release.countDown();
        reader.join(5000);
        assertEquals(null, readError.get());
    }

    /**
     * 关闭DelegatesToUnderlyingConnector
     */
    @Test
    public void closeDelegatesToUnderlyingConnector() {
        AtomicBoolean closed = new AtomicBoolean(false);
        TtyStreamConnector source = new TtyStreamConnector(StandardCharsets.UTF_8) {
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
                return true;
            }

            @Override
            public String getName() {
                return "close-delegate";
            }

            @Override
            public void close() {
                closed.set(true);
            }
        };

        new TtyZModemTtyConnector(terminalStub(), source).close();
        assertTrue(closed.get());
    }

    /**
     * 执行rejectsNonInitZModemCandidateWithoutConsuming输出处理
     *
     * @throws Exception 异常
     */
    @Test(timeout = 5000)
    public void rejectsNonInitZModemCandidateWithoutConsumingOutput() throws Exception {
        byte[] candidate = {'*', '*', (byte) ZModemCharacter.ZDLE.value(), 'B', '0', '4'};
        byte[] prefix = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] data = new byte[prefix.length + candidate.length];
        System.arraycopy(prefix, 0, data, 0, prefix.length);
        System.arraycopy(candidate, 0, data, prefix.length, candidate.length);
        AtomicBoolean detected = new AtomicBoolean(false);

        TtyZModemTtyConnector connector = connector(data, detected);

        StringBuilder received = new StringBuilder();
        char[] buffer = new char[64];
        int length;
        while ((length = connector.read(buffer, 0, buffer.length)) >= 0) {
            received.append(buffer, 0, length);
        }

        assertEquals("hello**" + (char) ZModemCharacter.ZDLE.value() + "B04", received.toString());
        assertEquals(false, detected.get());
    }

    /**
     * 执行detectsOverlapping前缀AfterRejectedCandidate处理
     *
     * @throws Exception 异常
     */
    @Test(timeout = 5000)
    public void detectsOverlappingPrefixAfterRejectedCandidate() throws Exception {
        byte[] data = {'*', '*', (byte) ZModemCharacter.ZDLE.value(), 'X',
                '*', '*', (byte) ZModemCharacter.ZDLE.value(), 'B', '0', '1'};
        AtomicBoolean detected = new AtomicBoolean(false);
        AtomicReference<byte[]> detectedFrame = new AtomicReference<>();

        TtyZModemTtyConnector connector = connector(data, detectedFrame, detected);

        StringBuilder received = new StringBuilder();
        char[] buffer = new char[64];
        int length;
        while ((length = connector.read(buffer, 0, buffer.length)) >= 0) {
            received.append(buffer, 0, length);
        }

        assertTrue(detected.get());
        assertArrayEquals(new byte[]{'*', '*', (byte) ZModemCharacter.ZDLE.value(), 'B', '0', '1'},
                detectedFrame.get());
        assertEquals("**" + (char) ZModemCharacter.ZDLE.value() + "X", received.toString());
    }

    /**
     * 执行emitsSingleAsteriskWithoutWaitingForAnother键处理
     *
     * @throws Exception 异常
     */
    @Test(timeout = 2000)
    public void emitsSingleAsteriskWithoutWaitingForAnotherKey() throws Exception {
        PipedInputStream input = new PipedInputStream(64);
        PipedOutputStream output = new PipedOutputStream(input);
        TtyZModemTtyConnector connector = connector(input);
        AtomicReference<String> received = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);

        Thread reader = new Thread(() -> {
            try {
                char[] buffer = new char[8];
                int length = connector.read(buffer, 0, buffer.length);
                received.set(new String(buffer, 0, length));
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            } finally {
                done.countDown();
            }
        });
        reader.setDaemon(true);
        reader.start();
        try {
            output.write('*');
            output.flush();

            assertTrue("single asterisk was held by ZModem detection", done.await(500, TimeUnit.MILLISECONDS));
            assertEquals("*", received.get());
        } finally {
            output.close();
        }
    }

    /**
     * 执行emitsAsteriskRunWithoutWaitingForZModem头信息处理
     *
     * @throws Exception 异常
     */
    @Test(timeout = 2000)
    public void emitsAsteriskRunWithoutWaitingForZModemHeader() throws Exception {
        PipedInputStream input = new PipedInputStream(64);
        PipedOutputStream output = new PipedOutputStream(input);
        TtyZModemTtyConnector connector = connector(input);
        AtomicReference<String> received = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);

        Thread reader = new Thread(() -> {
            try {
                char[] buffer = new char[8];
                int length = connector.read(buffer, 0, buffer.length);
                received.set(new String(buffer, 0, length));
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            } finally {
                done.countDown();
            }
        });
        reader.setDaemon(true);
        reader.start();
        try {
            output.write("****".getBytes(StandardCharsets.UTF_8));
            output.flush();

            assertTrue("asterisk run was held by ZModem detection", done.await(500, TimeUnit.MILLISECONDS));
            assertEquals("****", received.get());
        } finally {
            output.close();
        }
    }

    /**
     * 获取connector
     *
     * @param data 数据
     * @param detected 参数
     * @return 处理结果
     */
    private static TtyZModemTtyConnector connector(byte[] data, AtomicBoolean detected) {
        return connector(data, new AtomicReference<>(), detected);
    }

    /**
     * 获取connector
     *
     * @param data 数据
     * @param detectedFrame detected帧
     * @param detected 参数
     * @return 处理结果
     */
    private static TtyZModemTtyConnector connector(byte[] data, AtomicReference<byte[]> detectedFrame,
                                                   AtomicBoolean detected) {
        TtyStreamConnector source = new TtyStreamConnector(StandardCharsets.UTF_8) {
            @Override
            public InputStream input() {
                return new ByteArrayInputStream(data);
            }

            @Override
            public OutputStream output() {
                return new ByteArrayOutputStream();
            }

            @Override
            public boolean isConnected() {
                return true;
            }

            @Override
            public String getName() {
                return "detection-guard";
            }
        };
        return new TtyZModemTtyConnector(terminalStub(), source) {
            @Override
            protected TtyZModemProcessor createProcessor(byte[] frame, InputStream input,
                                                          OutputStream output, TtyZModemTerminal terminal) {
                detected.set(true);
                detectedFrame.set(frame);
                return new TtyZModemProcessor(frame, input, output, terminal) {
                    @Override
                    public void process() {
                    }
                };
            }
        };
    }

    /**
     * 获取connector
     *
     * @param input 输入
     * @return 处理结果
     */
    private static TtyZModemTtyConnector connector(InputStream input) {
        TtyStreamConnector source = new TtyStreamConnector(StandardCharsets.UTF_8) {
            @Override
            public InputStream input() {
                return input;
            }

            @Override
            public OutputStream output() {
                return new ByteArrayOutputStream();
            }

            @Override
            public boolean isConnected() {
                return true;
            }

            @Override
            public String getName() {
                return "piped-input";
            }
        };
        return new TtyZModemTtyConnector(terminalStub(), source) {
            @Override
            protected TtyZModemProcessor createProcessor(byte[] frame, InputStream input,
                                                          OutputStream output, TtyZModemTerminal terminal) {
                throw new AssertionError("ordinary asterisks must not start ZModem");
            }
        };
    }

    /**
     * 获取终端Stub
     *
     * @return 处理结果
     */
    private static Terminal terminalStub() {
        return (Terminal) Proxy.newProxyInstance(Terminal.class.getClassLoader(), new Class[]{Terminal.class},
                (proxy, method, args) -> {
                    Class<?> returnType = method.getReturnType();
                    if (returnType == boolean.class) {
                        return false;
                    }
                    if (returnType == int.class) {
                        return 0;
                    }
                    if (returnType == long.class) {
                        return 0L;
                    }
                    if (returnType == char.class) {
                        return '\0';
                    }
                    return null;
                });
    }
}

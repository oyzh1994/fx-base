package cn.oyzh.fx.xserver.client;

import cn.oyzh.common.log.JulFormatter;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.fx.xserver.ServerOptions;
import cn.oyzh.fx.xserver.XServer;
import cn.oyzh.fx.xserver.test.RawXClient;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The server's own "this request was refused" line has to name the request that was refused.
 *
 * <p>It is the only thing a person has to go on when a client's request is rejected: the client
 * sees an error code and a sequence number, and the log is where the request is named. Measured
 * against a live server on 2026-09-26, this is what it said for a request a real client (JavaFX)
 * makes as it starts:
 *
 * <pre>
 * client[2 /192.168.22.152:49496]: InternAtom rejected the request (error 17): not implemented:
 *     RANDR GetOutputProperty: this server's screen is the host window
 * </pre>
 *
 * <p>The name was the last <em>core</em> request the client had sent, because only core requests
 * set it - so the line named a request that had succeeded, and the one it was about could only be
 * worked out from the message. Both halves are asserted here: the request that is refused, and the
 * request before it, which must not be the one named.
 *
 * @author oyzh
 * @since 2026-10-16
 */
class RequestLogTest {

    private static final JulFormatter FORMATTER = new JulFormatter() {
        @Override
        public String format(LogRecord record) {
            return formatMessage(record);
        }

        @Override
        public String formatThrow(String message, Throwable throwable, String sourceClassName,
                                  String sourceMethodName, int lineNumber) {
            return message + System.lineSeparator() + throwable;
        }
    };

    /** A display number nothing else in the suite uses; the server listens on TCP 6000 + it. */
    private static final int DISPLAY = 72;

    private static XServer server;
    private static Handler logLines;
    private static final List<String> logMessages = new CopyOnWriteArrayList<>();

    /**
     * 启动服务端
     *
     * @throws IOException 异常
     */
    @BeforeAll
    static void startServer() throws IOException {
        server = new XServer(ServerOptions.parse(new String[]{"--display", ":" + DISPLAY,
                "--backend", "headless", "--no-unix", "--single-window"}));
        server.start();
        logLines = new Handler() {
            @Override
            public void publish(LogRecord record) {
                if (isLoggable(record)) {
                    logMessages.add(FORMATTER.format(record).trim());
                }
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        JulLog.getLogger().addHandler(logLines);
    }

    /**
     * 停止服务端
     */
    @AfterAll
    static void stopServer() {
        JulLog.getLogger().removeHandler(logLines);
        if (server != null) {
            server.stop();
        }
    }

    /**
     * A refused extension request is named as itself, and the core request before it is not named
     * in its place.
     *
     * <p>{@code GetProviderInfo} is the request to use because it is refused on purpose (this server
     * has no providers) and because it is an extension request, which is the half that went wrong.
     */
    @Test
    void aRefusedRequestIsNamedAsItself() throws Exception {
        try (RawXClient client = RawXClient.connect(DISPLAY)) {
            int randr = client.queryExtension("RANDR");
            assertTrue(randr != 0, "the extension this test is about");

            // A core request that succeeds, immediately before: it is the one the old code named.
            client.internAtom("EDID");

            logMessages.clear();
            client.sendRequest(getProviderInfo(randr));
            client.flush();
            client.readEvent();                     // the error, which is what makes it "refused"

            List<String> refused = lines("rejected the request");
            assertTrue(refused.stream().anyMatch(line -> line.contains("GetProviderInfo")),
                    "the refused request has to be named; the log said " + refused);
            assertTrue(refused.stream().noneMatch(line -> line.contains("InternAtom")),
                    "and the request before it must not be named in its place; the log said "
                            + refused);
        }
    }

    /**
     * The log lines that contain a marker, so a failure prints what was written.
     *
     * @param marker 参数
     */
    private static List<String> lines(String marker) {
        return logMessages.stream()
                .filter(message -> message.contains(marker))
                .toList();
    }

    /**
     * {@code GetProviderInfo} for provider 0, which this server does not have.
     *
     * @param randr 参数
     */
    private static byte[] getProviderInfo(int randr) {
        byte[] request = new byte[12];
        request[0] = (byte) randr;
        request[1] = 33;                            // GetProviderInfo
        RawXClient.writeShortAt(request, 2, 3);
        RawXClient.writeIntAt(request, 8, 0);       // config timestamp
        return request;
    }
}

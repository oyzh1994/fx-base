package cn.oyzh.fx.db.data.handler;

import cn.oyzh.fx.db.DBDialect;
import javafx.application.Platform;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 数据处理进度异步刷新测试。
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class DataHandlerProcessedTest {

    /**
     * 初始化测试环境
     *
     * @throws Exception 异常
     */
    @BeforeClass
    public static void setUp() throws Exception {
        CountDownLatch startup = new CountDownLatch(1);
        try {
            Platform.startup(startup::countDown);
        } catch (IllegalStateException ex) {
            startup.countDown();
        }
        assertTrue(startup.await(20, TimeUnit.SECONDS));
    }

    /**
     * 执行processedCallbacksAreAsyncCoalesced状态OnlyZeroIsForwarded处理
     *
     * @throws Exception 异常
     */
    @Test
    public void processedCallbacksAreAsyncCoalescedAndStatusOnlyZeroIsForwarded() throws Exception {
        List<Long> values = new ArrayList<>();
        DataHandler handler = new TestDataHandler();
        handler.setProcessedHandler(count -> {
            assertTrue(Platform.isFxApplicationThread());
            values.add(count);
        });

        CountDownLatch fxBusy = new CountDownLatch(1);
        Platform.runLater(() -> {
            fxBusy.countDown();
            try {
                Thread.sleep(350);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
        assertTrue(fxBusy.await(20, TimeUnit.SECONDS));

        long start = System.nanoTime();
        for (int index = 0; index < 1_000; index++) {
            handler.processed(1);
        }
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertTrue("processed callback blocked for " + elapsedMs + " ms", elapsedMs < 200);

        AtomicReference<List<Long>> snapshot = new AtomicReference<>();
        CountDownLatch flushed = new CountDownLatch(1);
        Platform.runLater(() -> {
            snapshot.set(new ArrayList<>(values));
            flushed.countDown();
        });
        assertTrue(flushed.await(20, TimeUnit.SECONDS));
        assertEquals(List.of(1_000), snapshot.get());

        handler.processed(0);
        CountDownLatch statusFlushed = new CountDownLatch(1);
        Platform.runLater(() -> {
            snapshot.set(new ArrayList<>(values));
            statusFlushed.countDown();
        });
        assertTrue(statusFlushed.await(20, TimeUnit.SECONDS));
        assertEquals(List.of(1_000, 0), snapshot.get());
    }

    /**
     * 执行状态TimerSendsZeroStopsAfterFinished处理
     *
     * @throws Exception 异常
     */
    @Test
    public void statusTimerSendsZeroAndStopsAfterFinished() throws Exception {
        TestDataHandler handler = new TestDataHandler();
        CountDownLatch statusReceived = new CountDownLatch(1);
        AtomicReference<List<Long>> snapshot = new AtomicReference<>(new ArrayList<>());
        handler.setProcessedHandler(count -> {
            snapshot.get().add(count);
            if (count == 0) {
                statusReceived.countDown();
            }
        });
        handler.checkDelayMillis = 1_200;

        handler.doAction();
        assertTrue(statusReceived.await(10, TimeUnit.SECONDS));

        CountDownLatch cleared = new CountDownLatch(1);
        Platform.runLater(() -> {
            snapshot.get().clear();
            cleared.countDown();
        });
        assertTrue(cleared.await(20, TimeUnit.SECONDS));
        Thread.sleep(1_300);

        CountDownLatch checked = new CountDownLatch(1);
        AtomicReference<List<Long>> afterFinish = new AtomicReference<>();
        Platform.runLater(() -> {
            afterFinish.set(new ArrayList<>(snapshot.get()));
            checked.countDown();
        });
        assertTrue(checked.await(20, TimeUnit.SECONDS));
        assertEquals(List.of(), afterFinish.get());
    }

    /**
     * 执行failuresAreCountedInContinueStopModes处理
     *
     * @throws Exception 异常
     */
    @Test
    public void failuresAreCountedInContinueAndStopModes() throws Exception {
        TestDataHandler handler = new TestDataHandler();
        List<Long> values = new ArrayList<>();
        handler.setProcessedHandler(values::add);

        Exception failure = new Exception("continue");
        handler.fail(failure, true);
        try {
            handler.fail(failure, false);
            org.junit.Assert.fail("failure should propagate");
        } catch (Exception ignored) {
        }

        CountDownLatch flushed = new CountDownLatch(1);
        Platform.runLater(flushed::countDown);
        assertTrue(flushed.await(20, TimeUnit.SECONDS));
        assertEquals(List.of(-1), values);
    }

    private static class TestDataHandler extends DataHandler {

        private long checkDelayMillis;

        /**
         * 构造TestDataHandler实例
         */
        private TestDataHandler() {
            super(DBDialect.MYSQL);
        }

        @Override
        protected void doActionInternal() throws Exception {
            if (this.checkDelayMillis > 0) {
                Thread.sleep(this.checkDelayMillis);
            }
        }

        /**
         * 执行fail处理
         *
         * @param ex 异常
         * @param continueWithErrors continue错误
         * @throws Exception 异常
         */
        private void fail(Exception ex, boolean continueWithErrors) throws Exception {
            this.handleFailure(ex, continueWithErrors);
        }
    }
}

package cn.oyzh.fx.plus.window;

import cn.oyzh.fx.plus.util.PropertiesUtil;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 遮罩状态已存在时，回调不能落到 FX 线程执行。
 *
 * @author oyzh
 * @since 2026-12-15
 */
public class StageManagerMaskTest {

    /**
     * 初始化 JavaFX
     *
     * @throws Exception 异常
     */
    @BeforeClass
    public static void startJavaFx() throws Exception {
        CountDownLatch startup = new CountDownLatch(1);
        try {
            Platform.startup(startup::countDown);
        } catch (IllegalStateException ex) {
            startup.countDown();
        }
        assertTrue(startup.await(20, TimeUnit.SECONDS));
    }

    /**
     * 已有遮罩时回调在后台线程执行，避免 SQL 等耗时操作卡住界面。
     *
     * @throws Exception 异常
     */
    @Test
    public void existingMaskCallbackRunsOffFxThread() throws Exception {
        CountDownLatch done = new CountDownLatch(1);
        AtomicBoolean fxThread = new AtomicBoolean(true);
        runOnFx(() -> {
            Stage stage = new Stage();
            PropertiesUtil.set(stage, StageManager.MASK_SHOWING_KEY, true);
            StageManager.showMask(stage, () -> {
                try {
                    fxThread.set(Platform.isFxApplicationThread());
                } finally {
                    PropertiesUtil.remove(stage, StageManager.MASK_SHOWING_KEY);
                    done.countDown();
                }
            });
        });
        assertTrue(done.await(10, TimeUnit.SECONDS));
        assertFalse(fxThread.get());
    }

    /**
     * 在 JavaFX 线程执行断言
     *
     * @param runnable 执行体
     * @throws Exception 异常
     */
    private static void runOnFx(Runnable runnable) throws Exception {
        CountDownLatch done = new CountDownLatch(1);
        Throwable[] error = new Throwable[1];
        Platform.runLater(() -> {
            try {
                runnable.run();
            } catch (Throwable ex) {
                error[0] = ex;
            } finally {
                done.countDown();
            }
        });
        assertTrue(done.await(20, TimeUnit.SECONDS));
        if (error[0] != null) {
            throw new AssertionError(error[0]);
        }
    }
}

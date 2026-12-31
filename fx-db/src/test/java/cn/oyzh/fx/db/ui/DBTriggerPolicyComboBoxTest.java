package cn.oyzh.fx.db.ui;

import cn.oyzh.fx.db.DBDialect;
import javafx.application.Platform;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 触发器策略下拉框方言选项测试。
 *
 * @author oyzh
 * @since 2026-12-31
 */
public class DBTriggerPolicyComboBoxTest {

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
     * HSQLDB 不提供只读限制的 BEFORE 策略，仅保留 AFTER 策略
     *
     * @throws Exception 异常
     */
    @Test
    public void hsqldbOnlyProvidesAfterPolicies() throws Exception {
        runOnFx(() -> {
            DBTriggerPolicyComboBox hsqldb = new DBTriggerPolicyComboBox(DBDialect.HSQLDB);
            assertEquals(List.of("AFTER INSERT", "AFTER UPDATE", "AFTER DELETE"),
                    new ArrayList<>(hsqldb.getItems()));
            DBTriggerPolicyComboBox mysql = new DBTriggerPolicyComboBox(DBDialect.MYSQL);
            assertTrue(mysql.getItems().contains("BEFORE INSERT"));
        });
    }

    /**
     * 在 JavaFX 线程执行断言
     *
     * @param runnable 执行体
     * @throws Exception 异常
     */
    private static void runOnFx(ThrowingRunnable runnable) throws Exception {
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

    /**
     * 可抛异常执行体
     */
    private interface ThrowingRunnable {
        void run() throws Throwable;
    }
}

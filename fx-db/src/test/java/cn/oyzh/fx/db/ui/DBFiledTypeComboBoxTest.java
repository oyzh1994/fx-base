package cn.oyzh.fx.db.ui;

import cn.oyzh.fx.db.DBDialect;
import javafx.application.Platform;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 字段类型选择器：大小写差异不算文本变化。
 *
 * @author oyzh
 * @since 2026-12-09
 */
public class DBFiledTypeComboBoxTest {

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
     * 回填保留服务端原始大小写，界面仍显示大写
     *
     * @throws Exception 异常
     */
    @Test
    public void selectPreservesOriginalTextAndDisplaysUpperCase() throws Exception {
        runOnFx(() -> {
            DBFiledTypeComboBox combo = new DBFiledTypeComboBox();
            combo.setDialect(DBDialect.MYSQL);
            AtomicInteger changes = new AtomicInteger();
            combo.selectedItemChanged((observable, oldValue, newValue) -> changes.incrementAndGet());
            combo.select("char");
            assertEquals("char", combo.getSelectedItem());
            assertEquals("CHAR", combo.getConverter().toString("char"));
            assertEquals(1, changes.get());
        });
    }

    /**
     * 仅大小写不同不触发变更事件
     *
     * @throws Exception 异常
     */
    @Test
    public void caseOnlyChangeIsIgnored() throws Exception {
        runOnFx(() -> {
            DBFiledTypeComboBox combo = new DBFiledTypeComboBox();
            combo.setDialect(DBDialect.MYSQL);
            AtomicInteger changes = new AtomicInteger();
            combo.selectedItemChanged((observable, oldValue, newValue) -> changes.incrementAndGet());
            combo.select("CHAR");
            assertEquals(1, changes.get());
            combo.getItems().add("char");
            combo.select("char");
            assertEquals("char", combo.getSelectedItem());
            assertEquals(1, changes.get());
        });
    }

    /**
     * 真实文本变化仍触发变更事件
     *
     * @throws Exception 异常
     */
    @Test
    public void realChangeStillNotifies() throws Exception {
        runOnFx(() -> {
            DBFiledTypeComboBox combo = new DBFiledTypeComboBox();
            combo.setDialect(DBDialect.MYSQL);
            AtomicInteger changes = new AtomicInteger();
            combo.selectedItemChanged((observable, oldValue, newValue) -> changes.incrementAndGet());
            combo.select("char");
            combo.select("VARCHAR");
            assertEquals("VARCHAR", combo.getSelectedItem());
            assertEquals(2, changes.get());
        });
    }

    /**
     * 输入关键字时候选项按大小写不敏感过滤
     *
     * @throws Exception 异常
     */
    @Test
    public void typingFiltersCandidateTypes() throws Exception {
        runOnFx(() -> {
            DBFiledTypeComboBox combo = new DBFiledTypeComboBox();
            combo.setItem(java.util.List.of(
                    "INTEGER", "BIGINT", "SMALLINT", "VARCHAR", "DECIMAL", "CHAR", "DATE"));
            combo.setText("int");
            waitForFilter();
            assertEquals(java.util.List.of("INTEGER", "BIGINT", "SMALLINT"), combo.getItems());
            combo.setText("varchar");
            waitForFilter();
            assertEquals(combo.getAllItems(), combo.getItems());
            combo.setText("nope");
            waitForFilter();
            assertTrue(combo.getItems().isEmpty());
        });
    }

    /**
     * 等待输入过滤的延迟任务执行
     */
    private static void waitForFilter() {
        try {
            Thread.sleep(120);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 用户直接输入自定义类型时作为当前值并通知变更
     */
    @Test
    public void typedCustomTypeBecomesValue() throws Exception {
        runOnFx(() -> {
            DBFiledTypeComboBox combo = new DBFiledTypeComboBox();
            combo.setDialect(DBDialect.POSTGRESQL);
            AtomicInteger changes = new AtomicInteger();
            combo.selectedItemChanged((observable, oldValue, newValue) -> changes.incrementAndGet());
            combo.setText("DEMO.MY_STATUS");
            assertEquals("DEMO.MY_STATUS", combo.getSelectedItem());
            assertEquals("DEMO.MY_STATUS", combo.getValue());
            assertEquals(1, changes.get());
        });
    }

    /**
     * 在 JavaFX 线程执行断言
     *
     * @param runnable 执行体
     * @throws Exception 异常
     */
    private static void runOnFx(FxRunnable runnable) throws Exception {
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
     * JavaFX 执行体
     */
    @FunctionalInterface
    private interface FxRunnable {
        void run();
    }
}

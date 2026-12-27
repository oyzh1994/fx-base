package cn.oyzh.fx.gui.text.field;

import cn.oyzh.fx.plus.gui.text.field.TimeTextField;
import javafx.application.Platform;
import org.junit.BeforeClass;
import org.junit.Test;

import java.sql.Time;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * TimeTextField 值格式化契约。
 *
 * @author oyzh
 * @since 2026-12-16
 */
public class TimeTextFieldTest {

    /**
     * 启动JavaFx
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
        assertTrue("JavaFX toolkit startup timed out", startup.await(20, TimeUnit.SECONDS));
    }

    /**
     * 带时区的时间字符串（如 PostgreSQL timetz 回读值）必须能回显到输入框文本
     *
     * @throws Throwable 异常
     */
    @Test
    public void stringValueWithTimeZoneIsDisplayed() throws Throwable {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                TimeTextField field = new TimeTextField();
                field.setValue("09:30:15+08");
                assertEquals("09:30:15+08", field.getText());

                field.setValue("09:30:15+08:00");
                assertEquals("09:30:15+08:00", field.getText());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                done.countDown();
            }
        });
        assertTrue("TimeTextField test timed out", done.await(20, TimeUnit.SECONDS));
        if (error.get() != null) {
            throw new AssertionError("TimeTextField test failed", error.get());
        }
    }

    /**
     * 日期类型时间值继续按 HH:mm:ss 格式化
     *
     * @throws Throwable 异常
     */
    @Test
    public void dateValueStillUsesTimeFormat() throws Throwable {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                TimeTextField field = new TimeTextField();
                field.setValue(Time.valueOf("09:30:15"));
                assertEquals("09:30:15", field.getText());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                done.countDown();
            }
        });
        assertTrue("TimeTextField test timed out", done.await(20, TimeUnit.SECONDS));
        if (error.get() != null) {
            throw new AssertionError("TimeTextField test failed", error.get());
        }
    }
}

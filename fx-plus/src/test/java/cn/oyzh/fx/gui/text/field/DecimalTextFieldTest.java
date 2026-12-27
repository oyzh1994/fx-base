package cn.oyzh.fx.gui.text.field;

import cn.oyzh.fx.plus.gui.text.field.DecimalTextField;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import org.junit.BeforeClass;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * DecimalTextFieldTest 测试类。
 *
 * @author oyzh
 * @since 2026-11-30
 */
public class DecimalTextFieldTest {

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
        assertTrue("JavaFX toolkit startup timed out",
                startup.await(20, TimeUnit.SECONDS));
    }

    /**
     * 执行acceptsDecimal点DuringEditing处理
     *
     * @throws Throwable 异常
     */
    @Test
    public void acceptsDecimalPointDuringEditing() throws Throwable {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                DecimalTextField field = new DecimalTextField(18L, null, null, 4);
                field.replaceText(0, 0, "33");
                field.replaceText(2, 2, ".");
                assertEquals("33.", field.getText());
                field.replaceText(3, 3, "5");
                assertEquals("33.5", field.getText());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                done.countDown();
            }
        });
        assertTrue("DecimalTextField test timed out", done.await(20, TimeUnit.SECONDS));
        if (error.get() != null) {
            throw new AssertionError("Decimal point entry failed", error.get());
        }
    }

    /**
     * 执行acceptsDecimal点FromKeyboard事件处理
     *
     * @throws Throwable 异常
     */
    @Test
    public void acceptsDecimalPointFromKeyboardEvent() throws Throwable {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                DecimalTextField field = new DecimalTextField(18L, null, null, 4);
                new Scene(new StackPane(field));
                field.setValue(new BigDecimal("33.0000"));
                assertEquals("33", field.getText());
                field.positionCaret(field.getLength());
                field.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED,
                        "", "", KeyCode.PERIOD, false, false, false, false));
                field.fireEvent(new KeyEvent(KeyEvent.KEY_TYPED,
                        ".", "", KeyCode.PERIOD, false, false, false, false));
                assertEquals("33.", field.getText());
                field.fireEvent(new KeyEvent(KeyEvent.KEY_TYPED,
                        "5", "", KeyCode.UNDEFINED, false, false, false, false));
                assertEquals("33.5", field.getText());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                done.countDown();
            }
        });
        assertTrue("DecimalTextField key test timed out",
                done.await(20, TimeUnit.SECONDS));
        if (error.get() != null) {
            throw new AssertionError("Decimal point key entry failed", error.get());
        }
    }

    /**
     * 执行countsPrecisionWithoutSignDecimal点处理
     *
     * @throws Throwable 异常
     */
    @Test
    public void countsPrecisionWithoutSignAndDecimalPoint() throws Throwable {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                DecimalTextField decimal = new DecimalTextField(18L, null, null, 4);
                new Scene(new StackPane(decimal));
                decimal.replaceText(0, 0, "12345678901234.5678");
                assertEquals("12345678901234.5678", decimal.getText());
                decimal.replaceText(0, decimal.getLength(), "123456789012345.5678");
                assertEquals("12345678901234.5678", decimal.getText());

                DecimalTextField decfloat = new DecimalTextField(16L, null, null, null);
                new Scene(new StackPane(decfloat));
                decfloat.replaceText(0, 0, "1234567890.123456");
                assertEquals("1234567890.123456", decfloat.getText());
                decfloat.replaceText(0, decfloat.getLength(), "12345678901.123456");
                assertEquals("1234567890.123456", decfloat.getText());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                done.countDown();
            }
        });
        assertTrue("DecimalTextField precision test timed out",
                done.await(20, TimeUnit.SECONDS));
        if (error.get() != null) {
            throw new AssertionError("Decimal precision validation failed", error.get());
        }
    }
}

package cn.oyzh.fx.gui.tree.view;

import cn.oyzh.fx.plus.gui.tree.view.RichTreeItem;
import cn.oyzh.fx.plus.gui.tree.view.RichTreeItemValue;
import javafx.application.Platform;
import org.junit.BeforeClass;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * RichTreeItemExtraCountTest 测试类。
 *
 * @author oyzh
 * @since 2026-11-22
 */
public class RichTreeItemExtraCountTest {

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

//    @Test
//    public void cachedAndLoadedChildCountsAreFormatted() throws Throwable {
//        AtomicReference<Throwable> error = new AtomicReference<>();
//        CountDownLatch done = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            try {
//                TestItem item = new TestItem();
//                assertNull(item.extraCount(null));
//                assertEquals(" (3)", item.extraCount(3));
//
//                item.addChild(new TestItem());
//                assertEquals(" (1)", item.extraCount(null));
//
//                item.clearChild();
//                item.setLoaded(true);
//                assertEquals(" (0)", item.extraCount(null));
//            } catch (Throwable ex) {
//                error.set(ex);
//            } finally {
//                done.countDown();
//            }
//        });
//        assertTrue("Tree count test timed out", done.await(20, TimeUnit.SECONDS));
//        if (error.get() != null) {
//            throw new AssertionError("Tree count test failed", error.get());
//        }
//    }

    private static class TestItem extends RichTreeItem<RichTreeItemValue> {

        /**
         * 构造TestItem实例
         */
        private TestItem() {
            super(null);
            this.setValue(new RichTreeItemValue(this));
        }
    }
}

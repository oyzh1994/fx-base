package cn.oyzh.fx.gui.tree.view;

import cn.oyzh.fx.plus.gui.tree.view.RichTreeItem;
import cn.oyzh.fx.plus.gui.tree.view.RichTreeItemValue;
import javafx.application.Platform;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * {@link RichTreeItem#reloadChild()} 通用状态回归测试。
 *
 * @author oyzh
 * @since 2026-12-25
 */
public class RichTreeItemReloadTest {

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

    @Test
    public void reloadEmptyLoadedGroupTriggersLoadAgain() throws Throwable {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                ReloadTestItem item = new ReloadTestItem();
                item.setLoaded(true);

                item.reloadChild();

                assertEquals("空分组刷新后应重新执行 loadChild", 1, item.loadCount);
                assertTrue(item.isLoaded());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                done.countDown();
            }
        });
        assertTrue("Tree reload test timed out", done.await(20, TimeUnit.SECONDS));
        if (error.get() != null) {
            throw new AssertionError("Tree reload test failed", error.get());
        }
    }

    private static class ReloadTestItem extends RichTreeItem<RichTreeItemValue> {

        private int loadCount;

        private ReloadTestItem() {
            super(null);
            this.setValue(new RichTreeItemValue(this));
        }

        @Override
        public void loadChild() {
            if (this.isLoading() || this.isLoaded()) {
                return;
            }
            this.loadCount++;
            this.setLoaded(true);
        }
    }
}

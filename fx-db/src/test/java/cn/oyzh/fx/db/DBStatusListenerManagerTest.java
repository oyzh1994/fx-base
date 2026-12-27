package cn.oyzh.fx.db;

import cn.oyzh.fx.db.listener.DBStatusListener;
import cn.oyzh.fx.db.listener.DBStatusListenerManager;
import javafx.beans.value.ObservableValue;
import org.junit.Assert;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 状态监听器管理器：同一键值多个监听器。
 *
 * <p>同一张表的记录页和设计页可能同时打开，两者用同一个键值注册监听器。
 * 早期实现按键值只保留一个监听器，后注册的顶掉先注册的，
 * 先打开的页面收不到变更通知（保存按钮一直禁用）。</p>
 *
 * @author oyzh
 * @since 2026-12-09
 */
public class DBStatusListenerManagerTest {

    /**
     * 同一键值的多个监听器都要收到通知
     */
    @Test
    public void allListenersOfSameKeyAreNotified() {
        AtomicInteger first = new AtomicInteger();
        AtomicInteger second = new AtomicInteger();
        DBStatusListener listener1 = new CountingListener("demo2:complex_types", first);
        DBStatusListener listener2 = new CountingListener("demo2:complex_types", second);

        DBStatusListener listener = DBStatusListenerManager.getListener("demo2:complex_types");
        Assert.assertNotNull(listener);
        listener.changed(null, null, null);

        Assert.assertEquals(1, first.get());
        Assert.assertEquals(1, second.get());

        DBStatusListenerManager.removeListener(listener1);
        DBStatusListenerManager.removeListener(listener2);
        Assert.assertNull(DBStatusListenerManager.getListener("demo2:complex_types"));
    }

    /**
     * 移除其中一个监听器后，另一个仍能收到通知
     */
    @Test
    public void remainingListenerStillWorksAfterRemove() {
        AtomicInteger first = new AtomicInteger();
        AtomicInteger second = new AtomicInteger();
        DBStatusListener listener1 = new CountingListener("demo2:t3", first);
        DBStatusListener listener2 = new CountingListener("demo2:t3", second);

        DBStatusListenerManager.removeListener(listener1);

        DBStatusListener listener = DBStatusListenerManager.getListener("demo2:t3");
        Assert.assertNotNull(listener);
        listener.changed(null, null, null);

        Assert.assertEquals(0, first.get());
        Assert.assertEquals(1, second.get());

        DBStatusListenerManager.removeListener(listener2);
        Assert.assertNull(DBStatusListenerManager.getListener("demo2:t3"));
    }

    /**
     * 没有任何监听器时返回 null
     */
    @Test
    public void getListenerReturnsNullWhenAbsent() {
        Assert.assertNull(DBStatusListenerManager.getListener("demo2:not_exists"));
    }

    /**
     * 计数监听器
     */
    private static class CountingListener extends DBStatusListener {

        private final AtomicInteger counter;

        CountingListener(String key, AtomicInteger counter) {
            super(key);
            this.counter = counter;
        }

        @Override
        public void changed(ObservableValue<?> observable, Object oldValue, Object newValue) {
            this.counter.incrementAndGet();
        }
    }
}

// [ARCHIVED] 基于 jfxvnc 2.0.0-rc2 源码的本地 hook 覆盖类，已整段注释并移出 src/main/java，不参与编译。
// 取代说明：jfxvnc 2.0.0-rc10 上游已内置本类修复（registerZoomLevel 注册时立即同步当前 zoom 值，修复光标缩放偏移），
// 本地不再需要同名同包覆盖类，避免遮蔽上游 jar 类；ShellVNCConnection 直接调用上游 API。
//
//package org.jfxvnc.ui;

//import javafx.beans.property.BooleanProperty;
//import javafx.beans.property.DoubleProperty;
//import javafx.beans.property.ReadOnlyIntegerProperty;
//import javafx.beans.property.ReadOnlyIntegerWrapper;
//import javafx.beans.property.SimpleBooleanProperty;
//import javafx.event.EventHandler;
//import javafx.scene.Node;
//import javafx.scene.input.MouseEvent;
//import javafx.scene.input.ScrollEvent;
//import org.jfxvnc.net.rfb.codec.encoder.InputEventListener;
//import org.jfxvnc.net.rfb.codec.encoder.KeyButtonMap;
//import org.jfxvnc.net.rfb.codec.encoder.PointerEvent;

///**
// * 基于 jfxvnc 2.0.0-rc2 源码定制：registerZoomLevel 注册时立即同步当前缩放值。
// * 上游实现只挂监听器、不读取当前值，导致连接时已算好的 zoom 无法传入，
// * 鼠标坐标按默认值 1.0 换算而偏移；窗口尺寸变化触发 zoom 变化后才对齐。
// *
// * @author oyzh
// * @since 2026-12-22
// */
//public class PointerEventHandler implements KeyButtonMap {

//  private double zoomLevel = 1.0;
//  private InputEventListener listener;

//  private final BooleanProperty enabled = new SimpleBooleanProperty(false);
//  private final EventHandler<MouseEvent> mouseEventHandler;
//  private final EventHandler<ScrollEvent> scrollEventHandler;

//  private final ReadOnlyIntegerWrapper xPosProperty = new ReadOnlyIntegerWrapper(0);
//  private final ReadOnlyIntegerWrapper yPosProperty = new ReadOnlyIntegerWrapper(0);

//  public PointerEventHandler() {
//    mouseEventHandler =
//        e -> {
//          if (enabled.get()) {
//            sendMouseEvents(e);
//            e.consume();
//          }
//        };
//    scrollEventHandler =
//        e -> {
//          if (enabled.get()) {
//            sendScrollEvents(e);
//            e.consume();
//          }
//        };
//  }

//  public void setInputEventListener(InputEventListener listener) {
//    this.listener = listener;
//  }

//  public BooleanProperty enabledProperty() {
//    return enabled;
//  }

//  public void registerZoomLevel(DoubleProperty zoom) {
//    zoomLevel = zoom.get();
//    zoom.addListener(l -> zoomLevel = zoom.get());
//  }

//  public void register(Node node) {

//    node.addEventFilter(ScrollEvent.SCROLL, scrollEventHandler);

//    node.addEventFilter(MouseEvent.MOUSE_PRESSED, mouseEventHandler);
//    node.addEventFilter(MouseEvent.MOUSE_MOVED, mouseEventHandler);
//    node.addEventFilter(MouseEvent.MOUSE_DRAGGED, mouseEventHandler);
//    node.addEventFilter(MouseEvent.MOUSE_RELEASED, mouseEventHandler);
//  }

//  public void unregister(Node node) {

//    node.removeEventFilter(ScrollEvent.SCROLL, scrollEventHandler);

//    node.removeEventFilter(MouseEvent.MOUSE_PRESSED, mouseEventHandler);
//    node.removeEventFilter(MouseEvent.MOUSE_MOVED, mouseEventHandler);
//    node.removeEventFilter(MouseEvent.MOUSE_DRAGGED, mouseEventHandler);
//    node.removeEventFilter(MouseEvent.MOUSE_RELEASED, mouseEventHandler);
//  }

//  private void sendMouseEvents(MouseEvent event) {

//    xPosProperty.set((int) Math.floor(event.getX() / zoomLevel));
//    yPosProperty.set((int) Math.floor(event.getY() / zoomLevel));

//    byte buttonMask = 0;
//    if (event.getEventType() == MouseEvent.MOUSE_PRESSED
//        || event.getEventType() == MouseEvent.MOUSE_DRAGGED) {
//      if (event.isMiddleButtonDown()) {
//        buttonMask = 2;
//      } else if (event.isSecondaryButtonDown()) {
//        buttonMask = 4;
//      } else {
//        buttonMask = 1;
//      }
//      fire(new PointerEvent(buttonMask, xPosProperty.get(), yPosProperty.get()));
//    } else if (event.getEventType() == MouseEvent.MOUSE_RELEASED
//        || event.getEventType() == MouseEvent.MOUSE_MOVED) {
//      buttonMask = 0;
//    }

//    fire(new PointerEvent(buttonMask, xPosProperty.get(), yPosProperty.get()));
//  }

//  private void sendScrollEvents(ScrollEvent event) {
//    fire(
//        new PointerEvent(
//            event.getDeltaY() > 0 ? (byte) 8 : (byte) 16,
//            (int) Math.floor(event.getX() / zoomLevel),
//            (int) Math.floor(event.getY() / zoomLevel)));
//  }

//  private synchronized void fire(PointerEvent msg) {
//    if (listener != null) {
//      listener.sendInputEvent(msg);
//    }
//  }

//  public ReadOnlyIntegerProperty xPosProperty() {
//    return xPosProperty.getReadOnlyProperty();
//  }

//  public ReadOnlyIntegerProperty yPosProperty() {
//    return yPosProperty.getReadOnlyProperty();
//  }
//}

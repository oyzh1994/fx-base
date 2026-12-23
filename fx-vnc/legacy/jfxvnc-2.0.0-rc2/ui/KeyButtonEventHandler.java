// [ARCHIVED] 基于 jfxvnc 2.0.0-rc2 源码的本地 hook 覆盖类，已整段注释并移出 src/main/java，不参与编译。
// 取代说明：jfxvnc 2.0.0-rc10 上游已内置本类修复（事件过滤绑定到视图、空字符检查、NUMPAD0-9 去重与 F13-F24 支持），
// 本地不再需要同名同包覆盖类，避免遮蔽上游 jar 类；ShellVNCConnection 直接调用上游 API。
//
//package org.jfxvnc.ui;

//import javafx.beans.property.BooleanProperty;
//import javafx.beans.property.SimpleBooleanProperty;
//import javafx.event.EventHandler;
//import javafx.scene.input.KeyCode;
//import javafx.scene.input.KeyEvent;
//import org.jfxvnc.net.rfb.codec.encoder.InputEventListener;
//import org.jfxvnc.net.rfb.codec.encoder.KeyButtonEvent;
//import org.jfxvnc.net.rfb.codec.encoder.KeyButtonMap;
//import org.jfxvnc.ui.control.VncImageView;

///**
// * 基于 jfxvnc 2.0.0-rc2 源码定制：事件过滤器绑定到视图而非整个 Scene（避免拦截宿主输入）、
// * 补齐空字符检查（避免输入法空串崩溃）、注释 NUMPAD0-9（避免小键盘重复输入）、补齐 F13-F24。
// *
// * @author oyzh
// */
//public class KeyButtonEventHandler implements KeyButtonMap {

//  private InputEventListener listener;

//  private final BooleanProperty enabled = new SimpleBooleanProperty(false);
//  private final EventHandler<KeyEvent> keyEventHandler;

//  private boolean lastCodePointRelease;
//  private int lastCodePoint;

//  public KeyButtonEventHandler() {
//    keyEventHandler =
//        e -> {
//          if (enabled.get()) {
//            sendKeyEvents(e);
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

//  /**
//   * 注册到视图（取代 2.0 的 register(Scene)，避免拦截宿主界面输入）。
//   *
//   * @param view vnc 视图
//   */
//  public void register(VncImageView view) {
//    view.addEventFilter(KeyEvent.KEY_TYPED, keyEventHandler);
//    view.addEventFilter(KeyEvent.KEY_PRESSED, keyEventHandler);
//    view.addEventFilter(KeyEvent.KEY_RELEASED, keyEventHandler);
//  }

//  /**
//   * 从视图注销事件过滤器。
//   *
//   * @param view vnc 视图
//   */
//  public void unregister(VncImageView view) {
//    view.removeEventFilter(KeyEvent.KEY_TYPED, keyEventHandler);
//    view.removeEventFilter(KeyEvent.KEY_PRESSED, keyEventHandler);
//    view.removeEventFilter(KeyEvent.KEY_RELEASED, keyEventHandler);
//  }

//  private static boolean isModifierPressed(KeyEvent event) {
//    return event.isAltDown()
//        || event.isControlDown()
//        || event.isMetaDown()
//        || event.isShortcutDown();
//  }

//  public void sendKeyEvents(KeyEvent event) {
//    if (event.isConsumed()) {
//      return;
//    }

//    if (event.getEventType() == KeyEvent.KEY_TYPED) {
//      if (!isModifierPressed(event) && event.getCode() == KeyCode.UNDEFINED) {
//        String character = event.getCharacter();
//        if (character == null || character.isEmpty()) {
//          return;
//        }
//        int codePoint = character.codePointAt(0);
//        // space was triggered twice
//        if (!Character.isWhitespace(codePoint) && !Character.isISOControl(codePoint)) {
//          lastCodePoint = codePoint;
//          lastCodePointRelease = true;
//          fire(new KeyButtonEvent(true, codePoint));
//        }
//      }
//      return;
//    }

//    if (event.getCode().isFunctionKey()) {
//      sendFunctionKeyEvents(event, event.getEventType() == KeyEvent.KEY_PRESSED);
//      return;
//    }
//    if (event.getCode().isModifierKey()) {
//      sendModifierKeyEvents(event, event.getEventType() == KeyEvent.KEY_PRESSED);
//      return;
//    }
//    if (event.getCode().isNavigationKey()) {
//      sendNavigationKeyEvents(event, event.getEventType() == KeyEvent.KEY_PRESSED);
//      return;
//    }

//    if (sendSpecialKeyEvents(event, event.getEventType() == KeyEvent.KEY_PRESSED)) {
//      return;
//    }

//    if (event.isShortcutDown() || event.isControlDown()) {
//      String text = event.getText();
//      if (text == null || text.isEmpty()) {
//        return;
//      }
//      int codePoint = text.codePointAt(0);
//      fire(new KeyButtonEvent(event.getEventType() == KeyEvent.KEY_PRESSED, codePoint));
//      return;
//    }

//    if (event.getEventType() == KeyEvent.KEY_RELEASED) {
//      if (lastCodePointRelease) {
//        lastCodePointRelease = false;
//        fire(new KeyButtonEvent(false, lastCodePoint));
//      } else {
//        String text = event.getText();
//        if (text != null && !text.isEmpty()) {
//          int codePoint = text.codePointAt(0);
//          fire(new KeyButtonEvent(false, codePoint));
//        }
//      }
//      return;
//    }
//  }

//  private boolean sendSpecialKeyEvents(KeyEvent event, boolean isDown) {
//    switch (event.getCode()) {
//      case PRINTSCREEN:
//        fire(new KeyButtonEvent(isDown, RFB_Print));
//        return true;
//      case INSERT:
//        fire(new KeyButtonEvent(isDown, RFB_Insert));
//        return true;
//      case UNDO:
//        fire(new KeyButtonEvent(isDown, RFB_Undo));
//        return true;
//      case AGAIN:
//        fire(new KeyButtonEvent(isDown, RFB_Redo));
//        return true;
//      case FIND:
//        fire(new KeyButtonEvent(isDown, RFB_Find));
//        return true;
//      case CANCEL:
//        fire(new KeyButtonEvent(isDown, RFB_Cancel));
//        return true;
//      case HELP:
//        fire(new KeyButtonEvent(isDown, RFB_Help));
//        return true;
//      case STOP:
//        fire(new KeyButtonEvent(isDown, RFB_Break));
//        return true;
//      case MODECHANGE:
//        fire(new KeyButtonEvent(isDown, RFB_Mode_switch));
//        return true;
//      case NUM_LOCK:
//        fire(new KeyButtonEvent(isDown, RFB_Num_Lock));
//        return true;
//      case BACK_SPACE:
//        fire(new KeyButtonEvent(isDown, RFB_BackSpace));
//        return true;
//      case TAB:
//        fire(new KeyButtonEvent(isDown, RFB_Tab));
//        return true;
//      case CLEAR:
//        fire(new KeyButtonEvent(isDown, RFB_Clear));
//        return true;
//      case ENTER:
//        fire(new KeyButtonEvent(isDown, RFB_Return));
//        return true;
//      case PAUSE:
//        fire(new KeyButtonEvent(isDown, RFB_Pause));
//        return true;
//      case SCROLL_LOCK:
//        fire(new KeyButtonEvent(isDown, RFB_Scroll_Lock));
//        return true;
//      case ESCAPE:
//        fire(new KeyButtonEvent(isDown, RFB_Escape));
//        return true;
//      case DELETE:
//        fire(new KeyButtonEvent(isDown, RFB_Delete));
//        return true;
//      case SPACE:
//        fire(new KeyButtonEvent(isDown, RFB_space));
//        return true;
//      case CAPS:
//        fire(new KeyButtonEvent(isDown, RFB_Caps_Lock));
//        return true;
//      case CHANNEL_DOWN:
//        fire(new KeyButtonEvent(isDown, RFB_N));
//        return true;
//      // 小键盘数字键由 KEY_TYPED 重复发送，注释掉避免远端收到两次输入
//      // case NUMPAD0:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_0));
//      //   return true;
//      // case NUMPAD1:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_1));
//      //   return true;
//      // case NUMPAD2:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_2));
//      //   return true;
//      // case NUMPAD3:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_3));
//      //   return true;
//      // case NUMPAD4:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_4));
//      //   return true;
//      // case NUMPAD5:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_5));
//      //   return true;
//      // case NUMPAD6:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_6));
//      //   return true;
//      // case NUMPAD7:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_7));
//      //   return true;
//      // case NUMPAD8:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_8));
//      //   return true;
//      // case NUMPAD9:
//      //   fire(new KeyButtonEvent(isDown, RFB_KP_9));
//      //   return true;
//      default:
//        return false;
//    }
//  }

//  private void sendNavigationKeyEvents(KeyEvent event, boolean isDown) {
//    switch (event.getCode()) {
//      case HOME:
//        fire(new KeyButtonEvent(isDown, RFB_Home));
//        break;
//      case KP_UP:
//        fire(new KeyButtonEvent(isDown, RFB_KP_Up));
//        break;
//      case KP_RIGHT:
//        fire(new KeyButtonEvent(isDown, RFB_KP_Right));
//        break;
//      case KP_DOWN:
//        fire(new KeyButtonEvent(isDown, RFB_KP_Down));
//        break;
//      case KP_LEFT:
//        fire(new KeyButtonEvent(isDown, RFB_KP_Left));
//        break;
//      case UP:
//        fire(new KeyButtonEvent(isDown, RFB_Up));
//        break;
//      case RIGHT:
//        fire(new KeyButtonEvent(isDown, RFB_Right));
//        break;
//      case DOWN:
//        fire(new KeyButtonEvent(isDown, RFB_Down));
//        break;
//      case LEFT:
//        fire(new KeyButtonEvent(isDown, RFB_Left));
//        break;
//      case TRACK_PREV:
//        fire(new KeyButtonEvent(isDown, RFB_PreviousCandidate));
//        break;
//      case PAGE_UP:
//        fire(new KeyButtonEvent(isDown, RFB_Page_Up));
//        break;
//      case TRACK_NEXT:
//        fire(new KeyButtonEvent(isDown, RFB_Next));
//        break;
//      case PAGE_DOWN:
//        fire(new KeyButtonEvent(isDown, RFB_Page_Down));
//        break;
//      case END:
//        fire(new KeyButtonEvent(isDown, RFB_End));
//        break;
//      case BEGIN:
//        fire(new KeyButtonEvent(isDown, RFB_Begin));
//        break;
//      default:
//        break;
//    }
//  }

//  private void sendFunctionKeyEvents(KeyEvent event, boolean isDown) {
//    switch (event.getCode()) {
//      case F1:
//        fire(new KeyButtonEvent(isDown, RFB_F1));
//        break;
//      case F2:
//        fire(new KeyButtonEvent(isDown, RFB_F2));
//        break;
//      case F3:
//        fire(new KeyButtonEvent(isDown, RFB_F3));
//        break;
//      case F4:
//        fire(new KeyButtonEvent(isDown, RFB_F4));
//        break;
//      case F5:
//        fire(new KeyButtonEvent(isDown, RFB_F5));
//        break;
//      case F6:
//        fire(new KeyButtonEvent(isDown, RFB_F6));
//        break;
//      case F7:
//        fire(new KeyButtonEvent(isDown, RFB_F7));
//        break;
//      case F8:
//        fire(new KeyButtonEvent(isDown, RFB_F8));
//        break;
//      case F9:
//        fire(new KeyButtonEvent(isDown, RFB_F9));
//        break;
//      case F10:
//        fire(new KeyButtonEvent(isDown, RFB_F10));
//        break;
//      case F11:
//        fire(new KeyButtonEvent(isDown, RFB_F11));
//        break;
//      case F12:
//        fire(new KeyButtonEvent(isDown, RFB_F12));
//        break;
//      case F13:
//        fire(new KeyButtonEvent(isDown, RFB_F13));
//        break;
//      case F14:
//        fire(new KeyButtonEvent(isDown, RFB_F14));
//        break;
//      case F15:
//        fire(new KeyButtonEvent(isDown, RFB_F15));
//        break;
//      case F16:
//        fire(new KeyButtonEvent(isDown, RFB_F16));
//        break;
//      case F17:
//        fire(new KeyButtonEvent(isDown, RFB_F17));
//        break;
//      case F18:
//        fire(new KeyButtonEvent(isDown, RFB_F18));
//        break;
//      case F19:
//        fire(new KeyButtonEvent(isDown, RFB_F19));
//        break;
//      case F20:
//        fire(new KeyButtonEvent(isDown, RFB_F20));
//        break;
//      case F21:
//        fire(new KeyButtonEvent(isDown, RFB_F21));
//        break;
//      case F22:
//        fire(new KeyButtonEvent(isDown, RFB_F22));
//        break;
//      case F23:
//        fire(new KeyButtonEvent(isDown, RFB_F23));
//        break;
//      case F24:
//        fire(new KeyButtonEvent(isDown, RFB_F24));
//        break;
//      default:
//        break;
//    }
//  }

//  private void sendModifierKeyEvents(KeyEvent event, boolean isDown) {
//    switch (event.getCode()) {
//      case SHIFT:
//        fire(new KeyButtonEvent(isDown, RFB_Shift_L));
//        break;
//      case CONTROL:
//        fire(new KeyButtonEvent(isDown, RFB_Control_L));
//        break;
//      case META:
//        fire(new KeyButtonEvent(isDown, RFB_Meta_L));
//        break;
//      case ALT:
//        fire(new KeyButtonEvent(isDown, RFB_Alt_L));
//        break;
//      case ALT_GRAPH:
//        fire(new KeyButtonEvent(isDown, RFB_Alt_R));
//        break;
//      default:
//        break;
//    }
//  }

//  private synchronized void fire(KeyButtonEvent msg) {
//    if (listener != null) {
//      listener.sendInputEvent(msg);
//    }
//  }
//}

//// 旧版 1.2.0 内嵌定制源码已移出 src/main/java，存档于 fx-vnc/legacy/jfxvnc-1.2.0/，不参与编译。 本类基于 2.0.0-rc2 源码重写并保留修复点。

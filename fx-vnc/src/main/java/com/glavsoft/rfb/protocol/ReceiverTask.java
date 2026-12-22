// [DISABLED] 旧 TightVNC 实现已停用，整段注释保留供后续观察与回退。
// 取代说明：协议改用 org.jfxvnc (jfxvnc 2.x)；设置项枚举改用本包 cn.oyzh.fx.vnc.EncodingType / LocalMouseCursorShape。
// // Copyright (C) 2010 - 2014 GlavSoft LLC.
// // All rights reserved.
// //
// // -----------------------------------------------------------------------
// // This file is part of the TightVNC software.  Please visit our Web site:
// //
// //                       http://www.tightvnc.com/
// //
// // This program is free software; you can redistribute it and/or modify
// // it under the terms of the GNU General Public License as published by
// // the Free Software Foundation; either version 2 of the License, or
// // (at your option) any later version.
// //
// // This program is distributed in the hope that it will be useful,
// // but WITHOUT ANY WARRANTY; without even the implied warranty of
// // MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// // GNU General Public License for more details.
// //
// // You should have received a copy of the GNU General Public License along
// // with this program; if not, write to the Free Software Foundation, Inc.,
// // 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
// // -----------------------------------------------------------------------
// //
// package com.glavsoft.rfb.protocol;
//
// import cn.oyzh.common.log.JulLog;
// import com.glavsoft.drawing.Renderer;
// import com.glavsoft.exceptions.CommonException;
// import com.glavsoft.exceptions.ProtocolException;
// import com.glavsoft.exceptions.TransportException;
// import com.glavsoft.rfb.ClipboardController;
// import com.glavsoft.rfb.IRepaintController;
// import com.glavsoft.rfb.client.FramebufferUpdateRequestMessage;
// import com.glavsoft.rfb.client.SetPixelFormatMessage;
// import com.glavsoft.rfb.encoding.EncodingType;
// import com.glavsoft.rfb.encoding.PixelFormat;
// import com.glavsoft.rfb.encoding.decoder.Decoder;
// import com.glavsoft.rfb.encoding.decoder.FramebufferUpdateRectangle;
// import com.glavsoft.transport.BaudrateMeter;
// import com.glavsoft.transport.Transport;
//
// import java.io.IOException;
// import java.io.PrintWriter;
// import java.io.StringWriter;
//
// public class ReceiverTask implements Runnable {
//     private static final byte FRAMEBUFFER_UPDATE = 0;
//     private static final byte SET_COLOR_MAP_ENTRIES = 1;
//     private static final byte BELL = 2;
//     private static final byte SERVER_CUT_TEXT = 3;
//
//
//     //private static Logger logger = Logger.getLogger("com.glavsoft.rfb.protocol.ReceiverTask");
//     private final Transport transport;
//     private Renderer renderer;
//     private final IRepaintController repaintController;
//     private final ClipboardController clipboardController;
//     protected FramebufferUpdateRequestMessage fullscreenFbUpdateIncrementalRequest;
//     private final Protocol protocol;
//     private BaudrateMeter baudrateMeter;
//     private PixelFormat pixelFormat;
//     private volatile boolean needSendPixelFormat;
//
//     /**
//      * 构造ReceiverTask实例
//      *
//      * @param transport 参数
//      * @param repaintController repaintController
//      * @param clipboardController clipboardController
//      * @param protocol 参数
//      * @param baudrateMeter baudrateMeter
//      */
//     public ReceiverTask(Transport transport,
//                         IRepaintController repaintController, ClipboardController clipboardController,
//                         Protocol protocol, BaudrateMeter baudrateMeter) {
//         this.transport = transport;
//         this.repaintController = repaintController;
//         this.clipboardController = clipboardController;
//         this.protocol = protocol;
//         this.baudrateMeter = baudrateMeter;
//         renderer = repaintController.createRenderer(transport, protocol.getFbWidth(), protocol.getFbHeight(),
//                 protocol.getPixelFormat());
//         fullscreenFbUpdateIncrementalRequest =
//                 new FramebufferUpdateRequestMessage(0, 0, protocol.getFbWidth(), protocol.getFbHeight(), true);
//     }
//
//     @Override
//     public void run() {
//         try {
//             while (!Thread.currentThread().isInterrupted()) {
//                 byte messageId = transport.readByte();
//                 switch (messageId) {
//                     case FRAMEBUFFER_UPDATE:
// //					JulLog.debug("Server message: FramebufferUpdate (0)");
//                         framebufferUpdateMessage();
//                         break;
//                     case SET_COLOR_MAP_ENTRIES:
//                         JulLog.error("Server message SetColorMapEntries is not implemented. Skip.");
//                         setColorMapEntries();
//                         break;
//                     case BELL:
//                         JulLog.debug("Server message: Bell");
//                         System.out.print("\0007");
//                         System.out.flush();
//                         break;
//                     case SERVER_CUT_TEXT:
//                         JulLog.debug("Server message: CutText (3)");
//                         serverCutText();
//                         break;
//                     default:
//                         JulLog.error("Unsupported server message. Id = " + messageId);
//                 }
//             }
//         } catch (TransportException e) {
//             JulLog.error("Close session: " + e.getMessage());
//             protocol.cleanUpSession("Connection closed.");
//         } catch (ProtocolException e) {
//             JulLog.error(e.getMessage());
//             protocol.cleanUpSession(e.getMessage() + "\nConnection closed.");
//         } catch (CommonException e) {
//             JulLog.error(e.getMessage());
//             protocol.cleanUpSession("Connection closed..");
//         } catch (Throwable te) {
//             StringWriter sw = new StringWriter();
//             PrintWriter pw = new PrintWriter(sw);
//             te.printStackTrace(pw);
//             protocol.cleanUpSession(te.getMessage() + "\n" + sw.toString());
//         }
//         JulLog.debug("Receiver task stopped");
//     }
//
//     /**
//      * 设置颜色映射Entries
//      *
//      * @throws TransportException 异常
//      */
//     private void setColorMapEntries() throws TransportException {
//         transport.readByte();  // padding
//         transport.readUInt16(); // first color index
//         int length = transport.readUInt16();
//         while (length-- > 0) {
//             transport.readUInt16(); // R
//             transport.readUInt16(); // G
//             transport.readUInt16(); // B
//         }
//     }
//
//     /**
//      * 执行服务端Cut文本处理
//      *
//      * @throws TransportException 异常
//      * @throws IOException 异常
//      */
//     private void serverCutText() throws TransportException, IOException {
//         transport.readByte();  // padding
//         transport.readInt16(); // padding
//         long length = transport.readInt32();
//         if (0 == length) return;
//         if (length > Integer.MAX_VALUE) {
//             clipboardController.updateSystemClipboard(transport.readBytes(Integer.MAX_VALUE));
//             clipboardController.updateSystemClipboard(transport.readBytes((int) (length - Integer.MAX_VALUE)));
//         } else {
//             clipboardController.updateSystemClipboard(transport.readBytes((int) length));
//         }
//     }
//
//     /**
//      * 执行framebuffer更新消息处理
//      *
//      * @throws CommonException 异常
//      */
//     public void framebufferUpdateMessage() throws CommonException {
//         transport.skip(1); // padding
//         int numberOfRectangles = transport.readUInt16();
//         while (numberOfRectangles-- > 0) {
//             FramebufferUpdateRectangle rect = new FramebufferUpdateRectangle();
//             rect.fill(transport);
//
//             Decoder decoder = protocol.getDecoderByType(rect.getEncodingType());
// //			JulLog.debug(rect.toString() + (0 == numberOfRectangles ? "\n---" : ""));
//             if (decoder != null) {
//                 try {
//                     if (baudrateMeter != null) baudrateMeter.startMeasuringCycle();
//                     decoder.decode(transport, renderer, rect);
//                 } catch (TransportException e) {
//                     // Zlib/ZRLE 解压偶尔失败，重置解码器状态并发送全量刷新请求，
//                     // 不要断开整个连接
//                     if (e.getMessage() != null && e.getMessage().contains("inflate")) {
//                         JulLog.warn("Zlib inflate error, resetting decoder: " + e.getMessage());
//                         decoder.reset();
//                         protocol.sendRefreshMessage();
//                         continue;
//                     }
//                     throw e;
//                 } finally {
//                     if (baudrateMeter != null) baudrateMeter.stopMeasuringCycle();
//                 }
//                 if (EncodingType.RICH_CURSOR == rect.getEncodingType() ||
//                         EncodingType.CURSOR_POS == rect.getEncodingType()) {
//                     repaintController.repaintCursor();
//                 } else if (rect.getEncodingType() == EncodingType.DESKTOP_SIZE) {
//                     synchronized (this) {
//                         fullscreenFbUpdateIncrementalRequest =
//                                 new FramebufferUpdateRequestMessage(0, 0, rect.width, rect.height, true);
//                     }
//                     renderer = repaintController.createRenderer(transport, rect.width, rect.height,
//                             protocol.getPixelFormat());
//                     protocol.sendMessage(new FramebufferUpdateRequestMessage(0, 0, rect.width, rect.height, false));
//                     return;
//                 } else {
//                     repaintController.repaintBitmap(rect);
//                 }
//             } else {
//                 throw new CommonException("Unprocessed encoding: " + rect.toString());
//             }
//         }
//         if (needSendPixelFormat) {
//             synchronized (this) {
//                 if (needSendPixelFormat) {
//                     needSendPixelFormat = false;
//                     protocol.setPixelFormat(pixelFormat);
//                     protocol.sendMessage(new SetPixelFormatMessage(pixelFormat));
//                     JulLog.debug("sent: " + pixelFormat);
//                     protocol.sendRefreshMessage();
//                     JulLog.debug("sent: nonincremental fb update");
//                 }
//             }
//         } else {
//             protocol.sendMessage(fullscreenFbUpdateIncrementalRequest);
//         }
//     }
//
//     /**
//      * 执行队列更新Pixel格式处理
//      *
//      * @param pf 参数
//      */
//     public synchronized void queueUpdatePixelFormat(PixelFormat pf) {
//         pixelFormat = pf;
//         needSendPixelFormat = true;
// //		protocol.sendMessage(new FramebufferUpdateRequestMessage(0, 0, 1, 1, false));
//     }
//
// }
//
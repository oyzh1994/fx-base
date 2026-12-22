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
// import cn.oyzh.common.object.Destroyable;
// import com.glavsoft.core.SettingsChangedEvent;
// import com.glavsoft.exceptions.AuthenticationFailedException;
// import com.glavsoft.exceptions.FatalException;
// import com.glavsoft.exceptions.TransportException;
// import com.glavsoft.exceptions.UnsupportedProtocolVersionException;
// import com.glavsoft.exceptions.UnsupportedSecurityTypeException;
// import com.glavsoft.rfb.ClipboardController;
// import com.glavsoft.rfb.IChangeSettingsListener;
// import com.glavsoft.rfb.IRepaintController;
// import com.glavsoft.rfb.IRequestString;
// import com.glavsoft.rfb.IRfbSessionListener;
// import com.glavsoft.rfb.RfbCapabilityInfo;
// import com.glavsoft.rfb.client.ClientMessageType;
// import com.glavsoft.rfb.client.ClientToServerMessage;
// import com.glavsoft.rfb.client.FramebufferUpdateRequestMessage;
// import com.glavsoft.rfb.client.SetEncodingsMessage;
// import com.glavsoft.rfb.client.SetPixelFormatMessage;
// import com.glavsoft.rfb.encoding.EncodingType;
// import com.glavsoft.rfb.encoding.PixelFormat;
// import com.glavsoft.rfb.encoding.decoder.ByteBuffer;
// import com.glavsoft.rfb.encoding.decoder.CopyRectDecoder;
// import com.glavsoft.rfb.encoding.decoder.CursorPosDecoder;
// import com.glavsoft.rfb.encoding.decoder.Decoder;
// import com.glavsoft.rfb.encoding.decoder.DesctopSizeDecoder;
// import com.glavsoft.rfb.encoding.decoder.HextileDecoder;
// import com.glavsoft.rfb.encoding.decoder.RREDecoder;
// import com.glavsoft.rfb.encoding.decoder.RawDecoder;
// import com.glavsoft.rfb.encoding.decoder.RichCursorDecoder;
// import com.glavsoft.rfb.encoding.decoder.TightDecoder;
// import com.glavsoft.rfb.encoding.decoder.ZRLEDecoder;
// import com.glavsoft.rfb.encoding.decoder.ZlibDecoder;
// import com.glavsoft.rfb.protocol.handlers.Handshaker;
// import com.glavsoft.rfb.protocol.tunnel.TunnelType;
// import com.glavsoft.transport.BaudrateMeter;
// import com.glavsoft.transport.Transport;
//
// import java.util.HashSet;
// import java.util.LinkedHashMap;
// import java.util.LinkedHashSet;
// import java.util.Map;
// import java.util.Set;
//
// public class Protocol implements IChangeSettingsListener, Destroyable {
//     private final ProtocolContext context;
//     //private final Logger logger;
//     private final IRequestString passwordRetriever;
//     private MessageQueue messageQueue;
//     private SenderTask senderTask;
//     private ReceiverTask receiverTask;
//     private IRfbSessionListener rfbSessionListener;
//     private IRepaintController repaintController;
//     private Thread senderThread;
//     private Thread receiverThread;
//     private PixelFormat serverPixelFormat;
//
//     private final Map<EncodingType, Decoder> decoders = new LinkedHashMap<EncodingType, Decoder>();
//     private final Set<ClientMessageType> clientMessageTypes = new HashSet<ClientMessageType>();
//     private boolean inCleanUp = false;
//     private boolean isMac;
//     private BaudrateMeter baudrateMeter;
//     private IRequestString connectionIdRetriever;
//
//     /**
//      * 构造Protocol实例
//      *
//      * @param transport 参数
//      * @param passwordRetriever 密码Retriever
//      * @param settings 参数
//      */
//     public Protocol(Transport transport, IRequestString passwordRetriever, ProtocolSettings settings) {
//         context = new ProtocolContext();
//         context.transport = transport;
//         this.passwordRetriever = passwordRetriever;
//         //logger = Logger.getLogger(getClass().getName());
//         context.settings = settings;
//         decoders.put(EncodingType.RAW_ENCODING, RawDecoder.getInstance());
//     }
//
//     /**
//      * 执行handshake处理
//      *
//      * @throws UnsupportedProtocolVersionException 异常
//      * @throws UnsupportedSecurityTypeException 异常
//      * @throws AuthenticationFailedException 异常
//      * @throws TransportException 异常
//      * @throws FatalException 异常
//      */
//     public void handshake() throws UnsupportedProtocolVersionException, UnsupportedSecurityTypeException,
//             AuthenticationFailedException, TransportException, FatalException {
//         context.transport = new Handshaker(this).handshake(getTransport());
//         messageQueue = new MessageQueue(); // TODO Why here?
//     }
//
//     /**
//      * 获取密码Retriever
//      *
//      * @return 获取到的密码Retriever
//      */
//     public IRequestString getPasswordRetriever() {
//         return passwordRetriever;
//     }
//
//     /**
//      * Following the server initialisation message it's up to the client to send
//      * whichever protocol messages it wants.  Typically it will send a
//      * SetPixelFormat message and a SetEncodings message, followed by a
//      * FramebufferUpdateRequest.  From then on the server will send
//      * FramebufferUpdate messages in response to the client's
//      * FramebufferUpdateRequest messages.  The client should send
//      * FramebufferUpdateRequest messages with incremental set to true when it has
//      * finished processing one FramebufferUpdate and is ready to process another.
//      * With a fast client, the rate at which FramebufferUpdateRequests are sent
//      * should be regulated to avoid hogging the network.
//      *
//      * @param rfbSessionListener rfb会话监听器
//      * @param repaintController repaintController
//      * @param clipboardController clipboardController
//      */
//     public void startNormalHandling(IRfbSessionListener rfbSessionListener,
//                                     IRepaintController repaintController, ClipboardController clipboardController) {
//         this.rfbSessionListener = rfbSessionListener;
//         this.repaintController = repaintController;
// //		if (settings.getColorDepth() == 0) {
// //			settings.setColorDepth(pixelFormat.depth); // the same the server sent when not initialized yet
// //		}
//         correctServerPixelFormat();
//         context.setPixelFormat(createPixelFormat(context.settings));
//         sendMessage(new SetPixelFormatMessage(context.pixelFormat));
//         JulLog.debug("sent: " + context.pixelFormat);
//
//         sendSupportedEncodingsMessage(context.settings);
//         context.settings.addListener(Protocol.this); // to support pixel format (color depth), and encodings changes
//         context.settings.addListener(repaintController);
//
//         sendRefreshMessage();
//         senderTask = new SenderTask(messageQueue, context.transport, Protocol.this);
//         senderThread = new Thread(senderTask, "RfbSenderTask");
//         senderThread.start();
//         resetDecoders();
//         receiverTask = new ReceiverTask(
//                 context.transport, repaintController,
//                 clipboardController,
//                 Protocol.this, baudrateMeter);
//         receiverThread = new Thread(receiverTask, "RfbReceiverTask");
//         receiverThread.start();
//     }
//
//     /**
//      * 执行correct服务端Pixel格式处理
//      */
//     private void correctServerPixelFormat() {
//         // correct true color flag
//         if (0 == serverPixelFormat.trueColourFlag) {
//             //we don't support color maps, so always set true color flag up
//             //and select closest convenient value for bpp/depth
//             int depth = serverPixelFormat.depth;
//             if (0 == depth) {
//                 depth = serverPixelFormat.bitsPerPixel;
//             }
//             if (0 == depth) {
//                 depth = 24;
//             }
//             if (depth <= 3) {
//                 serverPixelFormat = PixelFormat.create3bitColorDepthPixelFormat(serverPixelFormat.bigEndianFlag);
//             } else if (depth <= 6) {
//                 serverPixelFormat = PixelFormat.create6bitColorDepthPixelFormat(serverPixelFormat.bigEndianFlag);
//             } else if (depth <= 8) {
//                 serverPixelFormat = PixelFormat.create8bitColorDepthBGRPixelFormat(serverPixelFormat.bigEndianFlag);
//             } else if (depth <= 16) {
//                 serverPixelFormat = PixelFormat.create16bitColorDepthPixelFormat(serverPixelFormat.bigEndianFlag);
//             } else {
//                 serverPixelFormat = PixelFormat.create24bitColorDepthPixelFormat(serverPixelFormat.bigEndianFlag);
//             }
//         }
//         // correct .depth to use actual depth 24 instead of incorrect 32, used by ex. UltraVNC server, that cause
//         // protocol incompatibility in ZRLE encoding
//         final long significant = serverPixelFormat.redMax << serverPixelFormat.redShift |
//                 serverPixelFormat.greenMax << serverPixelFormat.greenShift |
//                 serverPixelFormat.blueMax << serverPixelFormat.blueShift;
//         if (32 == serverPixelFormat.bitsPerPixel &&
//                 ((significant & 0x00ff000000L) == 0 || (significant & 0x000000ffL) == 0) &&
//                 32 == serverPixelFormat.depth) {
//             serverPixelFormat.depth = 24;
//         }
//     }
//
//     /**
//      * 发送消息
//      *
//      * @param message 消息
//      */
//     public void sendMessage(ClientToServerMessage message) {
//         messageQueue.put(message);
//     }
//
//     /**
//      * 发送SupportedEncodings消息
//      *
//      * @param settings 参数
//      */
//     public void sendSupportedEncodingsMessage(ProtocolSettings settings) {
//         final LinkedHashSet<EncodingType> encodings = new LinkedHashSet<EncodingType>();
//         final EncodingType preferredEncoding = settings.getPreferredEncoding();
//         if (preferredEncoding != EncodingType.RAW_ENCODING) {
//             encodings.add(preferredEncoding); // preferred first
//         }
//         for (final EncodingType e : decoders.keySet()) {
//             if (e == preferredEncoding) {
//                 continue;
//             }
//             switch (e) {
//                 case RAW_ENCODING:
//                     break;
//                 case COMPRESS_LEVEL_0:
//                     final int compressionLevel = settings.getCompressionLevel();
//                     if (compressionLevel > 0 && compressionLevel < 10) {
//                         encodings.add(EncodingType.ofId(EncodingType.COMPRESS_LEVEL_0.getId() + compressionLevel));
//                     }
//                     break;
//                 case JPEG_QUALITY_LEVEL_0:
//                     final int jpegQuality = settings.getJpegQuality();
//                     final int colorDepth = settings.getColorDepth();
//                     if (jpegQuality > 0 && jpegQuality < 10 &&
//                             (colorDepth == ProtocolSettings.COLOR_DEPTH_24 ||
//                                     colorDepth == ProtocolSettings.COLOR_DEPTH_SERVER_SETTINGS)) {
//                         encodings.add(EncodingType.ofId(EncodingType.JPEG_QUALITY_LEVEL_0.getId() + jpegQuality));
//                     }
//                     break;
//                 case COPY_RECT:
//                     if (settings.isAllowCopyRect()) {
//                         encodings.add(EncodingType.COPY_RECT);
//                     }
//                     break;
//                 case RICH_CURSOR:
//                     if (settings.getMouseCursorTrack() == LocalPointer.HIDE ||
//                             settings.getMouseCursorTrack() == LocalPointer.ON) {
//                         encodings.add(EncodingType.RICH_CURSOR);
//                     }
//                     break;
//                 case CURSOR_POS:
//                     if (settings.getMouseCursorTrack() == LocalPointer.HIDE ||
//                             settings.getMouseCursorTrack() == LocalPointer.ON) {
//                         encodings.add(EncodingType.CURSOR_POS);
//                     }
//                     break;
//                 default:
//                     encodings.add(e);
//             }
//         }
//         SetEncodingsMessage encodingsMessage = new SetEncodingsMessage(encodings);
//         sendMessage(encodingsMessage);
//         JulLog.debug("sent: " + encodingsMessage.toString());
//     }
//
//     /**
//      * create pixel format by bpp
//      *
//      * @param settings 参数
//      */
//     private PixelFormat createPixelFormat(ProtocolSettings settings) {
//         int serverBigEndianFlag = serverPixelFormat.bigEndianFlag;
//         switch (settings.getColorDepth()) {
//             case ProtocolSettings.COLOR_DEPTH_24:
//                 return PixelFormat.create24bitColorDepthPixelFormat(serverBigEndianFlag);
//             case ProtocolSettings.COLOR_DEPTH_16:
//                 return PixelFormat.create16bitColorDepthPixelFormat(serverBigEndianFlag);
//             case ProtocolSettings.COLOR_DEPTH_8:
//                 return hackForMacOsXScreenSharingServer(PixelFormat.create8bitColorDepthBGRPixelFormat(serverBigEndianFlag));
//             case ProtocolSettings.COLOR_DEPTH_6:
//                 return hackForMacOsXScreenSharingServer(PixelFormat.create6bitColorDepthPixelFormat(serverBigEndianFlag));
//             case ProtocolSettings.COLOR_DEPTH_3:
//                 return hackForMacOsXScreenSharingServer(PixelFormat.create3bitColorDepthPixelFormat(serverBigEndianFlag));
//             case ProtocolSettings.COLOR_DEPTH_SERVER_SETTINGS:
//                 return serverPixelFormat;
//             default:
//                 // unsupported bpp, use default
//                 return PixelFormat.create24bitColorDepthPixelFormat(serverBigEndianFlag);
//         }
//     }
//
//     /**
//      * 获取hackForMacOsXScreenSharing服务端
//      *
//      * @param pixelFormat pixel格式
//      * @return 处理结果
//      */
//     private PixelFormat hackForMacOsXScreenSharingServer(PixelFormat pixelFormat) {
//         if (isMac) {
//             pixelFormat.bitsPerPixel = pixelFormat.depth = 16;
//         }
//         return pixelFormat;
//     }
//
//     @Override
//     public void settingsChanged(SettingsChangedEvent e) {
//         ProtocolSettings settings = (ProtocolSettings) e.getSource();
//         if (settings.isChangedEncodings()) {
//             sendSupportedEncodingsMessage(settings);
//         }
//         if (settings.isChangedColorDepth() && receiverTask != null) {
//             receiverTask.queueUpdatePixelFormat(createPixelFormat(settings));
//         }
//     }
//
//     /**
//      * 发送Refresh消息
//      */
//     public void sendRefreshMessage() {
//         sendMessage(new FramebufferUpdateRequestMessage(0, 0, context.fbWidth, context.fbHeight, false));
//         JulLog.debug("sent: full FB Refresh");
//     }
//
//     /**
//      * 发送Fb更新消息
//      */
//     public void sendFbUpdateMessage() {
//         sendMessage(receiverTask.fullscreenFbUpdateIncrementalRequest);
//     }
//
//     /**
//      * 执行cleanUp会话处理
//      *
//      * @param message 消息
//      */
//     public void cleanUpSession(String message) {
//         cleanUpSession();
//         rfbSessionListener.rfbSessionStopped(message);
//     }
//
//     /**
//      * 执行cleanUp会话处理
//      */
//     public void cleanUpSession() {
//         synchronized (this) {
//             if (inCleanUp) {
//                 return;
//             }
//             inCleanUp = true;
//         }
//         if (senderTask != null && senderThread.isAlive()) {
//             senderThread.interrupt();
//         }
//         if (receiverTask != null && receiverThread.isAlive()) {
//             receiverThread.interrupt();
//         }
//         if (senderTask != null) {
//             try {
//                 senderThread.join(1000);
//             } catch (InterruptedException e) {
//                 // nop
//             }
//             senderTask = null;
//         }
//         if (receiverTask != null) {
//             try {
//                 receiverThread.join(1000);
//             } catch (InterruptedException e) {
//                 // nop
//             }
//             receiverTask = null;
//         }
//         synchronized (this) {
//             inCleanUp = false;
//         }
//         ByteBuffer.removeInstance();
//     }
//
//     /**
//      * 设置服务端Pixel格式
//      *
//      * @param serverPixelFormat 服务端Pixel格式
//      */
//     public void setServerPixelFormat(PixelFormat serverPixelFormat) {
//         this.serverPixelFormat = serverPixelFormat;
//     }
//
//     /**
//      * 获取Settings
//      *
//      * @return 获取到的Settings
//      */
//     public ProtocolSettings getSettings() {
//         return context.getSettings();
//     }
//
//     /**
//      * 获取Transport
//      *
//      * @return 获取到的Transport
//      */
//     public Transport getTransport() {
//         return context.getTransport();
//     }
//
//     /**
//      * 获取Fb宽度
//      *
//      * @return 获取到的Fb宽度
//      */
//     public int getFbWidth() {
//         return context.getFbWidth();
//     }
//
//     /**
//      * 设置Fb宽度
//      *
//      * @param frameBufferWidth 帧缓冲区宽度
//      */
//     public void setFbWidth(int frameBufferWidth) {
//         context.setFbWidth(frameBufferWidth);
//     }
//
//     /**
//      * 获取Fb高度
//      *
//      * @return 获取到的Fb高度
//      */
//     public int getFbHeight() {
//         return context.getFbHeight();
//     }
//
//     /**
//      * 设置Fb高度
//      *
//      * @param frameBufferHeight 帧缓冲区高度
//      */
//     public void setFbHeight(int frameBufferHeight) {
//         context.setFbHeight(frameBufferHeight);
//     }
//
//     /**
//      * 获取Pixel格式
//      *
//      * @return 获取到的Pixel格式
//      */
//     public PixelFormat getPixelFormat() {
//         return context.getPixelFormat();
//     }
//
//     /**
//      * 设置Pixel格式
//      *
//      * @param pixelFormat pixel格式
//      */
//     public void setPixelFormat(PixelFormat pixelFormat) {
//         context.setPixelFormat(pixelFormat);
//         if (repaintController != null) {
//             repaintController.setPixelFormat(pixelFormat);
//         }
//     }
//
//     /**
//      * 设置RemoteDesktop名称
//      *
//      * @param name 名称
//      */
//     public void setRemoteDesktopName(String name) {
//         context.setRemoteDesktopName(name);
//     }
//
//     /**
//      * 获取RemoteDesktop名称
//      *
//      * @return 获取到的RemoteDesktop名称
//      */
//     public String getRemoteDesktopName() {
//         return context.getRemoteDesktopName();
//     }
//
//     /**
//      * 设置Tight
//      *
//      * @param isTight isTight
//      */
//     public void setTight(boolean isTight) {
//         context.setTight(isTight);
//     }
//
//     /**
//      * 判断是否为Tight
//      *
//      * @return 是否满足条件
//      */
//     public boolean isTight() {
//         return context.isTight();
//     }
//
//     /**
//      * 设置Protocol版本
//      *
//      * @param protocolVersion protocol版本
//      */
//     public void setProtocolVersion(Handshaker.ProtocolVersion protocolVersion) {
//         context.setProtocolVersion(protocolVersion);
//     }
//
//     /**
//      * 获取Protocol版本
//      *
//      * @return 获取到的Protocol版本
//      */
//     public Handshaker.ProtocolVersion getProtocolVersion() {
//         return context.getProtocolVersion();
//     }
//
//     /**
//      * 注册RfbEncodings
//      */
//     public void registerRfbEncodings() {
//         decoders.put(EncodingType.TIGHT, new TightDecoder());
//         decoders.put(EncodingType.HEXTILE, new HextileDecoder());
//         decoders.put(EncodingType.ZRLE, new ZRLEDecoder());
//         decoders.put(EncodingType.ZLIB, new ZlibDecoder());
//         decoders.put(EncodingType.RRE, new RREDecoder());
//         decoders.put(EncodingType.COPY_RECT, new CopyRectDecoder());
//
//         decoders.put(EncodingType.RICH_CURSOR, new RichCursorDecoder());
//         decoders.put(EncodingType.DESKTOP_SIZE, new DesctopSizeDecoder());
//         decoders.put(EncodingType.CURSOR_POS, new CursorPosDecoder());
//     }
//
//     /**
//      * 重置Decoders
//      */
//     public void resetDecoders() {
//         for (Decoder decoder : decoders.values()) {
//             if (decoder != null) {
//                 decoder.reset();
//             }
//         }
//     }
//
//     /**
//      * 获取DecoderBy类型
//      *
//      * @param type 类型
//      * @return 获取到的DecoderBy类型
//      */
//     public Decoder getDecoderByType(EncodingType type) {
//         return decoders.get(type);
//     }
//
//     /**
//      * 注册编码
//      *
//      * @param capInfo cap信息
//      */
//     public void registerEncoding(RfbCapabilityInfo capInfo) {
//         try {
//             final EncodingType encodingType = EncodingType.ofId(capInfo.getCode());
//             if (!decoders.containsKey(encodingType)) {
//                 final Decoder decoder = encodingType.klass.newInstance();
//                 if (decoder != null) {
//                     decoders.put(encodingType, decoder);
//                     JulLog.debug("Register encoding: " + encodingType);
//                 }
//             }
//         } catch (IllegalArgumentException e) {
//             JulLog.debug(e.getMessage());
//         } catch (InstantiationException e) {
//             JulLog.warn(e.getMessage());
//         } catch (IllegalAccessException e) {
//             JulLog.warn(e.getMessage());
//         }
//     }
//
//     /**
//      * 注册客户端消息类型
//      *
//      * @param capInfo cap信息
//      */
//     public void registerClientMessageType(RfbCapabilityInfo capInfo) {
//         try {
//             final ClientMessageType clientMessageType = ClientMessageType.byId(capInfo.getCode());
//             clientMessageTypes.add(clientMessageType);
//             JulLog.debug("Register client message type: " + clientMessageType);
//         } catch (IllegalArgumentException e) {
//             JulLog.debug(e.getMessage());
//         }
//     }
//
//     /**
//      * Check whether server is supported for given client-to-server message
//      *
//      * @param type client-to-server message type to check for
//      * @return true when supported
//      */
//     public boolean isSupported(ClientMessageType type) {
//         return clientMessageTypes.contains(type) || ClientMessageType.isStandardType(type);
//     }
//
//     /**
//      * 设置Tunnel类型
//      *
//      * @param tunnelType tunnel类型
//      */
//     public void setTunnelType(TunnelType tunnelType) {
//         context.setTunnelType(tunnelType);
//     }
//
//     /**
//      * 获取Tunnel类型
//      *
//      * @return 获取到的Tunnel类型
//      */
//     public TunnelType getTunnelType() {
//         return context.getTunnelType();
//     }
//
//     /**
//      * 设置Mac
//      *
//      * @param isMac isMac
//      */
//     public void setMac(boolean isMac) {
//         this.isMac = isMac;
//     }
//
//     /**
//      * 设置BaudrateMeter
//      *
//      * @param baudrateMeter baudrateMeter
//      */
//     public void setBaudrateMeter(BaudrateMeter baudrateMeter) {
//         this.baudrateMeter = baudrateMeter;
//     }
//
//     /**
//      * 获取kBPS
//      *
//      * @return 处理结果
//      */
//     public int kBPS() {
//         return baudrateMeter == null ? -1 : baudrateMeter.kBPS();
//     }
//
//     /**
//      * 判断是否为Mac
//      *
//      * @return 是否满足条件
//      */
//     public boolean isMac() {
//         return isMac;
//     }
//
//     /**
//      * 设置连接标识Retriever
//      *
//      * @param connectionIdRetriever 连接标识Retriever
//      */
//     public void setConnectionIdRetriever(IRequestString connectionIdRetriever) {
//         this.connectionIdRetriever = connectionIdRetriever;
//     }
//
//     /**
//      * 获取连接标识Retriever
//      *
//      * @return 获取到的连接标识Retriever
//      */
//     public IRequestString getConnectionIdRetriever() {
//         return connectionIdRetriever;
//     }
//
//     @Override
//     public void destroy() {
//         this.cleanUpSession();
//     }
// }
//
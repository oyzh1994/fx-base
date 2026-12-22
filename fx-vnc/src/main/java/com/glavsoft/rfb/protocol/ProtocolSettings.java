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
// import com.glavsoft.core.SettingsChangedEvent;
// import com.glavsoft.rfb.IChangeSettingsListener;
// import com.glavsoft.rfb.encoding.EncodingType;
// import com.glavsoft.rfb.protocol.tunnel.TunnelType;
//
// import java.io.Serializable;
// import java.util.List;
// import java.util.concurrent.CopyOnWriteArrayList;
//
// /**
//  * Protocol Settings class
//  */
// public class ProtocolSettings implements Serializable {
//
//     private static final EncodingType DEFAULT_PREFERRED_ENCODING = EncodingType.TIGHT;
//     public static final int DEFAULT_JPEG_QUALITY = 6;
//     private static final int DEFAULT_COMPRESSION_LEVEL = -6;
//
//     // color depth constants
//     public static final int COLOR_DEPTH_32 = 32;
//     public static final int COLOR_DEPTH_24 = 24;
//     public static final int COLOR_DEPTH_16 = 16;
//     public static final int COLOR_DEPTH_8 = 8;
//     public static final int COLOR_DEPTH_6 = 6;
//     public static final int COLOR_DEPTH_3 = 3;
//
//     public static final int COLOR_DEPTH_SERVER_SETTINGS = 0;
//
//     private static final int DEFAULT_COLOR_DEPTH = COLOR_DEPTH_24;
//
//     public static final int CHANGED_VIEW_ONLY = 1; // 1 << 0;
//     public static final int CHANGED_ENCODINGS = 1 << 1;
//     public static final int CHANGED_ALLOW_COPY_RECT = 1 << 2;
//     public static final int CHANGED_SHOW_REMOTE_CURSOR = 1 << 3;
//     public static final int CHANGED_MOUSE_CURSOR_TRACK = 1 << 4;
//     public static final int CHANGED_COMPRESSION_LEVEL = 1 << 5;
//     public static final int CHANGED_JPEG_QUALITY = 1 << 6;
//     public static final int CHANGED_ALLOW_CLIPBOARD_TRANSFER = 1 << 7;
//     public static final int CHANGED_CONVERT_TO_ASCII = 1 << 8;
//     public static final int CHANGED_COLOR_DEPTH = 1 << 9;
//     public static final int CHANGED_SHARED = 1 << 10;
//
//     private static final int MIN_COMPRESSION_LEVEL = 1;
//     private static final int MAX_COMPRESSION_LEVEL = 9;
//     private static final int MIN_JPEG_QUALITY = 1;
//     private static final int MAX_JPEG_QUALITY = 9;
//
//     private transient int changedSettingsMask;
//
//     private boolean sharedFlag;
//     private boolean viewOnly;
//     private EncodingType preferredEncoding;
//     private boolean allowCopyRect;
//     private boolean showRemoteCursor;
//     private LocalPointer mouseCursorTrack;
//     private int compressionLevel;
//     private int jpegQuality;
//     private boolean allowClipboardTransfer;
//     private boolean convertToAscii;
//     private int colorDepth;
//
//     private transient final List<IChangeSettingsListener> listeners;
//     private transient String remoteCharsetName;
//     private TunnelType tunnelType;
//
//     /**
//      * 获取默认值Settings
//      *
//      * @return 获取到的默认值Settings
//      */
//     public static ProtocolSettings getDefaultSettings() {
//         return new ProtocolSettings();
//     }
//
//     /**
//      * 构造ProtocolSettings实例
//      */
//     private ProtocolSettings() {
//         sharedFlag = true;
//         viewOnly = false;
//         showRemoteCursor = true;
//         mouseCursorTrack = LocalPointer.ON;
//         preferredEncoding = DEFAULT_PREFERRED_ENCODING;
//         allowCopyRect = true;
//         compressionLevel = DEFAULT_COMPRESSION_LEVEL;
//         jpegQuality = DEFAULT_JPEG_QUALITY;
//         convertToAscii = false;
//         allowClipboardTransfer = true;
//         colorDepth = COLOR_DEPTH_SERVER_SETTINGS;
//
//         listeners = new CopyOnWriteArrayList<>();
//         changedSettingsMask = 0;
//     }
//
//     /**
//      * 构造ProtocolSettings实例
//      *
//      * @param s 参数
//      */
//     public ProtocolSettings(ProtocolSettings s) {
//         this();
//         copyDataFrom(s);
//         changedSettingsMask = s.changedSettingsMask;
//     }
//
//     /**
//      * 复制数据From
//      *
//      * @param s 参数
//      */
//     public void copyDataFrom(ProtocolSettings s) {
//         copyDataFrom(s, 0);
//     }
//
//     /**
//      * 复制数据From
//      *
//      * @param s 参数
//      * @param mask 参数
//      */
//     public void copyDataFrom(ProtocolSettings s, int mask) {
//         if (null == s) return;
//         if ((mask & CHANGED_SHARED) == 0) setSharedFlag(s.sharedFlag);
//         if ((mask & CHANGED_VIEW_ONLY) == 0) setViewOnly(s.viewOnly);
//         if ((mask & CHANGED_ALLOW_COPY_RECT) == 0) setAllowCopyRect(s.allowCopyRect);
//         if ((mask & CHANGED_SHOW_REMOTE_CURSOR) == 0) setShowRemoteCursor(s.showRemoteCursor);
//         if ((mask & CHANGED_ALLOW_CLIPBOARD_TRANSFER) == 0) setAllowClipboardTransfer(s.allowClipboardTransfer);
//
//         if ((mask & CHANGED_MOUSE_CURSOR_TRACK) == 0) setMouseCursorTrack(s.mouseCursorTrack);
//         if ((mask & CHANGED_COMPRESSION_LEVEL) == 0) setCompressionLevel(s.compressionLevel);
//         if ((mask & CHANGED_JPEG_QUALITY) == 0) setJpegQuality(s.jpegQuality);
//         if ((mask & CHANGED_CONVERT_TO_ASCII) == 0) setConvertToAscii(s.convertToAscii);
//         if ((mask & CHANGED_COLOR_DEPTH) == 0) setColorDepth(s.colorDepth);
//         if ((mask & CHANGED_ENCODINGS) == 0) setPreferredEncoding(s.preferredEncoding);
//     }
//
//     /**
//      * 添加监听器
//      *
//      * @param listener 监听器
//      */
//     public void addListener(IChangeSettingsListener listener) {
//         listeners.add(listener);
//     }
//
//     /**
//      * 清空监听器
//      */
//     public void clearListener() {
//         listeners.clear();
//     }
//
//     /**
//      * 获取Shared标志
//      *
//      * @return 获取到的Shared标志
//      */
//     public byte getSharedFlag() {
//         return (byte) (sharedFlag ? 1 : 0);
//     }
//
//     /**
//      * 判断是否为Shared
//      *
//      * @return 是否满足条件
//      */
//     public boolean isShared() {
//         return sharedFlag;
//     }
//
//     /**
//      * 设置Shared标志
//      *
//      * @param sharedFlag shared标志
//      */
//     public void setSharedFlag(boolean sharedFlag) {
//         if (this.sharedFlag != sharedFlag) {
//             this.sharedFlag = sharedFlag;
//             changedSettingsMask |= CHANGED_SHARED;
//         }
//     }
//
//     /**
//      * 判断是否为视图Only
//      *
//      * @return 是否满足条件
//      */
//     public boolean isViewOnly() {
//         return viewOnly;
//     }
//
//     /**
//      * 设置视图Only
//      *
//      * @param viewOnly 视图Only
//      */
//     public void setViewOnly(boolean viewOnly) {
//         if (this.viewOnly != viewOnly) {
//             this.viewOnly = viewOnly;
//             changedSettingsMask |= CHANGED_VIEW_ONLY;
//         }
//     }
//
//     /**
//      * 获取颜色Depth
//      *
//      * @return 获取到的颜色Depth
//      */
//     public int getColorDepth() {
//         return colorDepth;
//     }
//
//     /**
//      * Set depth only in 3, 6, 8, 16, 32. When depth is wrong, it resets to {@link #DEFAULT_COLOR_DEPTH}
//      *
//      * @param depth 参数
//      */
//     public void setColorDepth(int depth) {
//         if (colorDepth != depth) {
//             changedSettingsMask |= CHANGED_COLOR_DEPTH | CHANGED_ENCODINGS;
//             switch (depth) {
//                 case COLOR_DEPTH_32:
//                     colorDepth = COLOR_DEPTH_24;
//                     break;
//                 case COLOR_DEPTH_24:
//                 case COLOR_DEPTH_16:
//                 case COLOR_DEPTH_8:
//                 case COLOR_DEPTH_6:
//                 case COLOR_DEPTH_3:
//                 case COLOR_DEPTH_SERVER_SETTINGS:
//                     colorDepth = depth;
//                     break;
//                 default:
//                     colorDepth = DEFAULT_COLOR_DEPTH;
//             }
//         }
//     }
//
//     /**
//      * 执行fireListeners处理
//      */
//     public void fireListeners() {
//         if (null == listeners){
//             return;
//         }
//         final SettingsChangedEvent event = new SettingsChangedEvent(new ProtocolSettings(this));
//         changedSettingsMask = 0;
//         for (IChangeSettingsListener listener : listeners) {
//             listener.settingsChanged(event);
//         }
//     }
//
//     /**
//      * 判断是否为RfbSettingsChangedFired
//      *
//      * @param event 事件
//      * @return 是否满足条件
//      */
//     public static boolean isRfbSettingsChangedFired(SettingsChangedEvent event) {
//         return event.getSource() instanceof ProtocolSettings;
//     }
//
//     /**
//      * 设置Preferred编码
//      *
//      * @param preferredEncoding preferred编码
//      */
//     public void setPreferredEncoding(EncodingType preferredEncoding) {
//         if (this.preferredEncoding != preferredEncoding) {
//             this.preferredEncoding = preferredEncoding;
//             changedSettingsMask |= CHANGED_ENCODINGS;
//         }
//     }
//
//     /**
//      * 获取Preferred编码
//      *
//      * @return 获取到的Preferred编码
//      */
//     public EncodingType getPreferredEncoding() {
//         return preferredEncoding;
//     }
//
//     /**
//      * 设置Allow复制Rect
//      *
//      * @param allowCopyRect allow复制Rect
//      */
//     public void setAllowCopyRect(boolean allowCopyRect) {
//         if (this.allowCopyRect != allowCopyRect) {
//             this.allowCopyRect = allowCopyRect;
//             changedSettingsMask |= CHANGED_ALLOW_COPY_RECT | CHANGED_ENCODINGS;
//         }
//     }
//
//     /**
//      * 判断是否为Allow复制Rect
//      *
//      * @return 是否满足条件
//      */
//     public boolean isAllowCopyRect() {
//         return allowCopyRect;
//     }
//
//     /**
//      * 设置ShowRemoteCursor
//      *
//      * @param showRemoteCursor showRemoteCursor
//      */
//     private void setShowRemoteCursor(boolean showRemoteCursor) {
//         if (this.showRemoteCursor != showRemoteCursor) {
//             this.showRemoteCursor = showRemoteCursor;
//             changedSettingsMask |= CHANGED_SHOW_REMOTE_CURSOR | CHANGED_ENCODINGS;
//         }
//     }
//
//     /**
//      * 判断是否为ShowRemoteCursor
//      *
//      * @return 是否满足条件
//      */
//     public boolean isShowRemoteCursor() {
//         return showRemoteCursor;
//     }
//
//     /**
//      * 设置鼠标CursorTrack
//      *
//      * @param mouseCursorTrack 鼠标CursorTrack
//      */
//     public void setMouseCursorTrack(LocalPointer mouseCursorTrack) {
//         if (this.mouseCursorTrack != mouseCursorTrack) {
//             this.mouseCursorTrack = mouseCursorTrack;
//             changedSettingsMask |= CHANGED_MOUSE_CURSOR_TRACK | CHANGED_ENCODINGS;
//             setShowRemoteCursor(LocalPointer.ON == mouseCursorTrack);
//         }
//     }
//
//     /**
//      * 获取鼠标CursorTrack
//      *
//      * @return 获取到的鼠标CursorTrack
//      */
//     public LocalPointer getMouseCursorTrack() {
//         return mouseCursorTrack;
//     }
//
//     /**
//      * 设置Compression级别
//      *
//      * @param compressionLevel compression级别
//      * @return 处理结果
//      */
//     public int setCompressionLevel(int compressionLevel) {
//         if (compressionLevel >= MIN_COMPRESSION_LEVEL && compressionLevel <= MAX_COMPRESSION_LEVEL &&
//                 this.compressionLevel != compressionLevel) {
//             this.compressionLevel = compressionLevel;
//             changedSettingsMask |= CHANGED_COMPRESSION_LEVEL | CHANGED_ENCODINGS;
//         }
//         return this.compressionLevel;
//     }
//
//     /**
//      * 获取Compression级别
//      *
//      * @return 获取到的Compression级别
//      */
//     public int getCompressionLevel() {
//         return compressionLevel;
//     }
//
//     /**
//      * 设置JpegQuality
//      *
//      * @param jpegQuality jpegQuality
//      * @return 处理结果
//      */
//     public int setJpegQuality(int jpegQuality) {
//         if (jpegQuality >= MIN_JPEG_QUALITY && jpegQuality <= MAX_JPEG_QUALITY &&
//                 this.jpegQuality != jpegQuality) {
//             this.jpegQuality = jpegQuality;
//             changedSettingsMask |= CHANGED_JPEG_QUALITY | CHANGED_ENCODINGS;
//         }
//         return this.jpegQuality;
//     }
//
//     /**
//      * 获取JpegQuality
//      *
//      * @return 获取到的JpegQuality
//      */
//     public int getJpegQuality() {
//         return jpegQuality;
//     }
//
//     /**
//      * 设置AllowClipboardTransfer
//      *
//      * @param enable 参数
//      */
//     public void setAllowClipboardTransfer(boolean enable) {
//         if (this.allowClipboardTransfer != enable) {
//             this.allowClipboardTransfer = enable;
//             changedSettingsMask |= CHANGED_ALLOW_CLIPBOARD_TRANSFER;
//         }
//     }
//
//     /**
//      * 判断是否为AllowClipboardTransfer
//      *
//      * @return 是否满足条件
//      */
//     public boolean isAllowClipboardTransfer() {
//         return allowClipboardTransfer;
//     }
//
//     /**
//      * 判断是否为ConvertToAscii
//      *
//      * @return 是否满足条件
//      */
//     public boolean isConvertToAscii() {
//         return convertToAscii;
//     }
//
//     /**
//      * 设置ConvertToAscii
//      *
//      * @param convertToAscii convertToAscii
//      */
//     public void setConvertToAscii(boolean convertToAscii) {
//         if (this.convertToAscii != convertToAscii) {
//             this.convertToAscii = convertToAscii;
//             changedSettingsMask |= CHANGED_CONVERT_TO_ASCII;
//         }
//     }
//
//     /**
//      * 判断是否为ChangedEncodings
//      *
//      * @return 是否满足条件
//      */
//     public boolean isChangedEncodings() {
//         return (changedSettingsMask & CHANGED_ENCODINGS) == CHANGED_ENCODINGS;
//     }
//
//     /**
//      * 判断是否为Changed颜色Depth
//      *
//      * @return 是否满足条件
//      */
//     public boolean isChangedColorDepth() {
//         return (changedSettingsMask & CHANGED_COLOR_DEPTH) == CHANGED_COLOR_DEPTH;
//     }
//
//     /**
//      * 设置Remote字符集名称
//      *
//      * @param remoteCharsetName remote字符集名称
//      */
//     public void setRemoteCharsetName(String remoteCharsetName) {
//         this.remoteCharsetName = remoteCharsetName;
//     }
//
//     /**
//      * 获取Remote字符集名称
//      *
//      * @return 获取到的Remote字符集名称
//      */
//     public String getRemoteCharsetName() {
//         return remoteCharsetName;
//     }
//
//     @Override
//     public String toString() {
//         return "ProtocolSettings{" +
//                 "sharedFlag=" + sharedFlag +
//                 ", viewOnly=" + viewOnly +
//                 ", preferredEncoding=" + preferredEncoding +
//                 ", allowCopyRect=" + allowCopyRect +
//                 ", showRemoteCursor=" + showRemoteCursor +
//                 ", mouseCursorTrack=" + mouseCursorTrack +
//                 ", compressionLevel=" + compressionLevel +
//                 ", jpegQuality=" + jpegQuality +
//                 ", allowClipboardTransfer=" + allowClipboardTransfer +
//                 ", convertToAscii=" + convertToAscii +
//                 ", colorDepth=" + colorDepth +
//                 '}';
//     }
//
//     /**
//      * 获取Tunnel类型
//      *
//      * @return 获取到的Tunnel类型
//      */
//     public TunnelType getTunnelType() {
//         return tunnelType;
//     }
//
//     /**
//      * 设置Tunnel类型
//      *
//      * @param tunnelType tunnel类型
//      */
//     public void setTunnelType(TunnelType tunnelType) {
//         this.tunnelType = tunnelType;
//     }
// }
//
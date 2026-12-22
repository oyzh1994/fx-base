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
// import com.glavsoft.rfb.encoding.PixelFormat;
// import com.glavsoft.rfb.protocol.handlers.Handshaker;
// import com.glavsoft.rfb.protocol.tunnel.TunnelType;
// import com.glavsoft.transport.Transport;
//
// public class ProtocolContext {
//     int fbWidth;
//     int fbHeight;
//     PixelFormat pixelFormat;
//     Transport transport;
//     String remoteDesktopName;
//     boolean isTight;
//     Handshaker.ProtocolVersion protocolVersion;
//     ProtocolSettings settings;
//     private TunnelType tunnelType;
//
//     /**
//      * 获取Pixel格式
//      *
//      * @return 获取到的Pixel格式
//      */
//     public PixelFormat getPixelFormat() {
//         return pixelFormat;
//     }
//
//     /**
//      * 设置Pixel格式
//      *
//      * @param pixelFormat pixel格式
//      */
//     public void setPixelFormat(PixelFormat pixelFormat) {
//         this.pixelFormat = pixelFormat;
//     }
//
//     /**
//      * 获取RemoteDesktop名称
//      *
//      * @return 获取到的RemoteDesktop名称
//      */
//     public String getRemoteDesktopName() {
//         return remoteDesktopName;
//     }
//
//     /**
//      * 设置RemoteDesktop名称
//      *
//      * @param name 名称
//      */
//     public void setRemoteDesktopName(String name) {
//         remoteDesktopName = name;
//     }
//
//     /**
//      * 获取Fb宽度
//      *
//      * @return 获取到的Fb宽度
//      */
//     public int getFbWidth() {
//         return fbWidth;
//     }
//
//     /**
//      * 设置Fb宽度
//      *
//      * @param fbWidth fb宽度
//      */
//     public void setFbWidth(int fbWidth) {
//         this.fbWidth = fbWidth;
//     }
//
//     /**
//      * 获取Fb高度
//      *
//      * @return 获取到的Fb高度
//      */
//     public int getFbHeight() {
//         return fbHeight;
//     }
//
//     /**
//      * 设置Fb高度
//      *
//      * @param fbHeight fb高度
//      */
//     public void setFbHeight(int fbHeight) {
//         this.fbHeight = fbHeight;
//     }
//
//     /**
//      * 获取Settings
//      *
//      * @return 获取到的Settings
//      */
//     public ProtocolSettings getSettings() {
//         return settings;
//     }
//
//     /**
//      * 获取Transport
//      *
//      * @return 获取到的Transport
//      */
//     public Transport getTransport() {
//         return transport;
//     }
//
//     /**
//      * 设置Tight
//      *
//      * @param isTight isTight
//      */
//     public void setTight(boolean isTight) {
//         this.isTight = isTight;
//     }
//
//     /**
//      * 判断是否为Tight
//      *
//      * @return 是否满足条件
//      */
//     public boolean isTight() {
//         return isTight;
//     }
//
//     /**
//      * 设置Protocol版本
//      *
//      * @param protocolVersion protocol版本
//      */
//     public void setProtocolVersion(Handshaker.ProtocolVersion protocolVersion) {
//         this.protocolVersion = protocolVersion;
//     }
//
//     /**
//      * 获取Protocol版本
//      *
//      * @return 获取到的Protocol版本
//      */
//     public Handshaker.ProtocolVersion getProtocolVersion() {
//         return protocolVersion;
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
//
//     /**
//      * 获取Tunnel类型
//      *
//      * @return 获取到的Tunnel类型
//      */
//     public TunnelType getTunnelType() {
//         return tunnelType;
//     }
// }
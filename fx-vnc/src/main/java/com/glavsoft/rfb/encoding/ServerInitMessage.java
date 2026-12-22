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
// package com.glavsoft.rfb.encoding;
//
// import com.glavsoft.exceptions.TransportException;
// import com.glavsoft.transport.Transport;
//
// /**
//  * Struct filled from the ServerInit message
//  * 2  - U16         - framebuffer-width
//  * 2  - U16         - framebuffer-height
//  * 16 - PixelFormat - server-pixel-format
//  * 4  - U32         - name-length
//  * name-length - U8 array - name-string
//  */
// public class ServerInitMessage {
//     protected String name;
// 	protected int framebufferWidth;
//     protected int framebufferHeight;
//     protected PixelFormat pixelFormat;
//
// 	/**
// 	 * 读取From
// 	 *
// 	 * @param transport 参数
// 	 * @return 处理结果
// 	 * @throws TransportException 异常
// 	 */
// 	public ServerInitMessage readFrom(Transport transport) throws TransportException {
// 		framebufferWidth = transport.readUInt16();
// 		framebufferHeight = transport.readUInt16();
// 		pixelFormat = new PixelFormat();
// 		pixelFormat.fill(transport);
// 		name = transport.readString();
//         return this;
// 	}
//
// 	/**
// 	 * 获取Framebuffer宽度
// 	 *
// 	 * @return 获取到的Framebuffer宽度
// 	 */
// 	public int getFramebufferWidth() {
// 		return framebufferWidth;
// 	}
//
// 	/**
// 	 * 获取Framebuffer高度
// 	 *
// 	 * @return 获取到的Framebuffer高度
// 	 */
// 	public int getFramebufferHeight() {
// 		return framebufferHeight;
// 	}
//
// 	/**
// 	 * 获取Pixel格式
// 	 *
// 	 * @return 获取到的Pixel格式
// 	 */
// 	public PixelFormat getPixelFormat() {
// 		return pixelFormat;
// 	}
//
// 	/**
// 	 * 获取名称
// 	 *
// 	 * @return 获取到的名称
// 	 */
// 	public String getName() {
// 		return name;
// 	}
//
//     @Override
//     public String toString() {
//         return "ServerInitMessage{" +
//                 "name='" + name + '\'' +
//                 ", framebufferWidth=" + framebufferWidth +
//                 ", framebufferHeight=" + framebufferHeight +
//                 ", pixelFormat=" + pixelFormat +
//                 '}';
//     }
// }
//
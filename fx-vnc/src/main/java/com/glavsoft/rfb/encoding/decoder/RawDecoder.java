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
// package com.glavsoft.rfb.encoding.decoder;
//
// import com.glavsoft.drawing.Renderer;
// import com.glavsoft.exceptions.TransportException;
// import com.glavsoft.transport.Transport;
//
// public class RawDecoder extends Decoder {
// 	private static RawDecoder instance = new RawDecoder();
// 	/**
// 	 * 获取实例
// 	 *
// 	 * @return 获取到的实例
// 	 */
// 	public static RawDecoder getInstance() {
// 		return instance;
// 	}
// 	/**
// 	 * 构造RawDecoder实例
// 	 */
// 	private RawDecoder() { /*empty*/ }
//
// 	@Override
// 	public void decode(Transport transport,
// 			Renderer renderer, FramebufferUpdateRectangle rect) throws TransportException {
// 		decode(transport, renderer, rect.x, rect.y, rect.width, rect.height);
// 	}
//
// 	/**
// 	 * 解码
// 	 *
// 	 * @param transport 参数
// 	 * @param renderer 渲染器
// 	 * @param x 参数
// 	 * @param y 参数
// 	 * @param width 宽度
// 	 * @param height 高度
// 	 * @throws TransportException 异常
// 	 */
// 	public void decode(Transport transport, Renderer renderer, int x, int y,
// 			int width, int height) throws TransportException {
// 		int length = width * height * renderer.getBytesPerPixel();
// 		byte [] bytes = ByteBuffer.getInstance().getBuffer(length);
// 		transport.readBytes(bytes, 0, length);
// 		renderer.drawBytes(bytes, x, y, width, height);
// 	}
//
// }
//
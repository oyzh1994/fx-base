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
// package com.glavsoft.rfb;
//
// import com.glavsoft.drawing.Renderer;
// import com.glavsoft.rfb.encoding.PixelFormat;
// import com.glavsoft.rfb.encoding.decoder.FramebufferUpdateRectangle;
// import com.glavsoft.transport.Transport;
//
// /**
//  * Interface for sending repaint event from worker thread to GUI thread
//  */
// public interface IRepaintController extends IChangeSettingsListener {
// 	/**
// 	 * 执行repaintBitmap处理
// 	 *
// 	 * @param rect 参数
// 	 */
// 	void repaintBitmap(FramebufferUpdateRectangle rect);
// 	/**
// 	 * 执行repaintBitmap处理
// 	 *
// 	 * @param x 参数
// 	 * @param y 参数
// 	 * @param width 宽度
// 	 * @param height 高度
// 	 */
// 	void repaintBitmap(int x, int y, int width, int height);
// 	/**
// 	 * 执行repaintCursor处理
// 	 */
// 	void repaintCursor();
// 	/**
// 	 * 更新Cursor位置
// 	 *
// 	 * @param x 参数
// 	 * @param y 参数
// 	 */
// 	void updateCursorPosition(short x, short y);
// 	/**
// 	 * 创建渲染器
// 	 *
// 	 * @param transport 参数
// 	 * @param width 宽度
// 	 * @param height 高度
// 	 * @param pixelFormat pixel格式
// 	 * @return 处理结果
// 	 */
// 	Renderer createRenderer(Transport transport, int width, int height, PixelFormat pixelFormat);
// 	/**
// 	 * 设置Pixel格式
// 	 *
// 	 * @param pixelFormat pixel格式
// 	 */
// 	void setPixelFormat(PixelFormat pixelFormat);
// }
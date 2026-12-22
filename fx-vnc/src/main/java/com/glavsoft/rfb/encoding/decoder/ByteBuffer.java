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
// /**
//  * Resizeable to needed length byte buffer
//  * Singleton for share among decoders.
//  */
// public class ByteBuffer {
// 	private static ThreadLocal<ByteBuffer> threadLocal = new ThreadLocal<ByteBuffer>() {
//         @Override
//         protected ByteBuffer initialValue() {
//             return new ByteBuffer();
//         }
//     };
// 	private byte [] buffer = new byte[0];
//
// 	/**
// 	 * 构造ByteBuffer实例
// 	 */
// 	private ByteBuffer() { /*empty*/ }
//
// 	/**
// 	 * 获取实例
// 	 *
// 	 * @return 获取到的实例
// 	 */
// 	public static ByteBuffer getInstance() {
// 		return threadLocal.get();
// 	}
//
//     /**
//      * 删除实例
//      */
//     public static void removeInstance() {
//         threadLocal.remove();
//     }
//
// 	/**
// 	 * Checks for buffer capacity is enougth ( &lt; length) and enlarge it if not
// 	 *
// 	 * @param length 长度
// 	 */
// 	public void correctBufferCapacity(int length) {
// 		// procondition: buffer != null
// 		assert (buffer != null);
// 		if (buffer.length < length) {
// 			buffer = new byte[length];
// 		}
// 	}
//
// 	/**
// 	 * 获取缓冲区
// 	 *
// 	 * @param length 长度
// 	 * @return 获取到的缓冲区
// 	 */
// 	public byte[] getBuffer(int length) {
// 		correctBufferCapacity(length);
// 		return buffer;
// 	}
//
// }
//
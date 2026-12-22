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
// package com.glavsoft.utils;
//
// import java.io.UnsupportedEncodingException;
// import java.nio.charset.Charset;
//
// public class Strings {
// 	/**
// 	 * 转换为字符串
// 	 *
// 	 * @param byteArray 字节数组
// 	 * @return 结果字符串
// 	 */
// 	public static String toString(byte[] byteArray) {
// 		StringBuilder sb = new StringBuilder("[");
// 		boolean notFirst = false;
// 		for (byte b : byteArray) {
// 			if (notFirst) {
// 				sb.append(", ");
// 			} else {
// 				notFirst = true;
// 			}
// 			sb.append(b);
// 		}
// 		return sb.append("]").toString();
// 	}
//
// 	/**
// 	 * 判断是否为TrimmedEmpty
// 	 *
// 	 * @param s 参数
// 	 * @return 是否满足条件
// 	 */
// 	public static boolean isTrimmedEmpty(String s) {
// 		return null == s || (s.trim().length() == 0);
// 	}
//
//   /**
//    * 获取字节数组字符集
//    *
//    * @param string 字符串
//    * @param charset 字符集
//    * @return 获取到的字节数组字符集
//    */
//   public static byte[] getBytesWithCharset(String string, Charset charset) {
//     byte[] result;
//     try {
//       result = string.getBytes(charset);
//     } catch (NoSuchMethodError error) {
//       try {
//         result = string.getBytes(charset.name());
//       } catch (UnsupportedEncodingException e) {
//         result = null;
//       }
//     }
//     return result;
//   }
//
// }
//
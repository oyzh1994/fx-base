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
// package com.glavsoft.drawing;
//
// import com.glavsoft.exceptions.TransportException;
// import com.glavsoft.rfb.encoding.PixelFormat;
// import com.glavsoft.transport.Transport;
//
// public class ColorDecoder {
//     protected byte redShift;
// 	protected byte greenShift;
// 	protected byte blueShift;
// 	public short redMax;
// 	public short greenMax;
// 	public short blueMax;
// 	public final int bytesPerPixel;
// 	public final int bytesPerCPixel;
//     public final int bytesPerPixelTight;
// 	private final byte[] buff;
//
// 	private int startShift;
// 	private int startShiftCompact;
// 	private int addShiftItem;
// 	private final boolean isTightSpecific;
//
//     /**
//      * 构造ColorDecoder实例
//      *
//      * @param pf 参数
//      */
//     public ColorDecoder(PixelFormat pf) {
// 		redShift = pf.redShift;
// 		greenShift = pf.greenShift;
// 		blueShift = pf.blueShift;
// 		redMax = pf.redMax;
// 		greenMax = pf.greenMax;
// 		blueMax = pf.blueMax;
// 		bytesPerPixel = pf.bitsPerPixel / 8;
//         final long significant = redMax << redShift | greenMax << greenShift | blueMax << blueShift;
//         bytesPerCPixel = pf.depth <= 24 // as in RFB
// //                          || 32 == pf.depth) // UltraVNC use this... :(
//                     && 32 == pf.bitsPerPixel
//                     && ((significant & 0x00ff000000L) == 0 || (significant & 0x000000ffL) == 0)
//                 ? 3
//                 : bytesPerPixel;
//         bytesPerPixelTight = 24 == pf.depth && 32 == pf.bitsPerPixel ? 3 : bytesPerPixel;
// 		buff = new byte[bytesPerPixel];
// 		if (0 == pf.bigEndianFlag) {
// 			startShift = 0;
// 			startShiftCompact = 0;
// 			addShiftItem = 8;
// 		} else {
// 			startShift = pf.bitsPerPixel - 8;
// 			startShiftCompact = Math.max(0, pf.depth - 8);
// 			addShiftItem = -8;
// 		}
// 		isTightSpecific = 4==bytesPerPixel && 3==bytesPerPixelTight &&
// 				255 == redMax && 255 == greenMax && 255 == blueMax;
// 	}
//
// 	/**
// 	 * 读取颜色
// 	 *
// 	 * @param transport 参数
// 	 * @return 处理结果
// 	 * @throws TransportException 异常
// 	 */
// 	protected int readColor(Transport transport) throws TransportException {
// 		return getColor(transport.readBytes(buff, 0, bytesPerPixel), 0);
// 	}
//
// 	/**
// 	 * 读取Compact颜色
// 	 *
// 	 * @param transport 参数
// 	 * @return 处理结果
// 	 * @throws TransportException 异常
// 	 */
// 	protected int readCompactColor(Transport transport) throws TransportException {
// 		return getCompactColor(transport.readBytes(buff, 0, bytesPerCPixel), 0);
// 	}
//
// 	/**
// 	 * 读取Tight颜色
// 	 *
// 	 * @param transport 参数
// 	 * @return 处理结果
// 	 * @throws TransportException 异常
// 	 */
// 	protected int readTightColor(Transport transport) throws TransportException {
// 		return getTightColor(transport.readBytes(buff, 0, bytesPerPixelTight), 0);
// 	}
//
//     /**
//      * Convert rfb encoded pixel color into 0x00rrggbb int value.
//      *
//      * @param rawColor - bytes are ordered in right sequence (little/big endian transformations already done
//      * @return 0x00rrggbb
//      */
// 	protected int convertColor(int rawColor) {
// 		return  0xFF000000 |
// 				255 * (rawColor >> redShift & redMax) / redMax << 16 |
// 				255 * (rawColor >> greenShift & greenMax) / greenMax << 8 |
// 				255 * (rawColor >> blueShift & blueMax) / blueMax;
// 	}
//
// 	/**
// 	 * 执行fillRawComponents处理
// 	 *
// 	 * @param comp 参数
// 	 * @param bytes 字节数组
// 	 * @param offset 偏移量
// 	 */
// 	public void fillRawComponents(byte[] comp, byte[] bytes, int offset) {
// 		int rawColor = getRawTightColor(bytes, offset);
// 		comp[0] = (byte) (rawColor >> redShift & redMax);
// 		comp[1] = (byte) (rawColor >> greenShift & greenMax);
// 		comp[2] = (byte) (rawColor >> blueShift & blueMax);
// 	}
//
// 	/**
// 	 * 获取Tight颜色
// 	 *
// 	 * @param bytes 字节数组
// 	 * @param offset 偏移量
// 	 * @return 获取到的Tight颜色
// 	 */
// 	public int getTightColor(byte[] bytes, int offset) {
// 		return convertColor(getRawTightColor(bytes, offset));
// 	}
//
// 	/**
// 	 * 获取RawTight颜色
// 	 *
// 	 * @param bytes 字节数组
// 	 * @param offset 偏移量
// 	 * @return 获取到的RawTight颜色
// 	 */
// 	private int getRawTightColor(byte[] bytes, int offset) {
// 		if (isTightSpecific)
// 			return (bytes[offset++] & 0xff)<<16 |
// 					(bytes[offset++] & 0xff)<<8 |
// 					bytes[offset] & 0xff;
// 		else
// 			return getRawColor(bytes, offset);
// 	}
//
// 	/**
// 	 * 获取颜色
// 	 *
// 	 * @param bytes 字节数组
// 	 * @param offset 偏移量
// 	 * @return 获取到的颜色
// 	 */
// 	protected int getColor(byte[] bytes, int offset) {
// 		return convertColor(getRawColor(bytes, offset));
// 	}
//
// 	/**
// 	 * 获取Raw颜色
// 	 *
// 	 * @param bytes 字节数组
// 	 * @param offset 偏移量
// 	 * @return 获取到的Raw颜色
// 	 */
// 	private int getRawColor(byte[] bytes, int offset) {
// 		int shift = startShift;
// 		int item = addShiftItem;
// 		int rawColor = (bytes[offset++] & 0xff)<<shift;
// 		for (int i=1; i<bytesPerPixel; ++i) {
// 			rawColor |= (bytes[offset++] & 0xff)<<(shift+=item);
// 		}
// 		return rawColor;
// 	}
//
// 	/**
// 	 * 获取Compact颜色
// 	 *
// 	 * @param bytes 字节数组
// 	 * @param offset 偏移量
// 	 * @return 获取到的Compact颜色
// 	 */
// 	protected int getCompactColor(byte[] bytes, int offset) {
// 		int shift = startShiftCompact;
// 		int item = addShiftItem;
// 		int rawColor = (bytes[offset++] & 0xff)<<shift;
// 		for (int i=1; i< bytesPerCPixel; ++i) {
// 			rawColor |= (bytes[offset++] & 0xff)<<(shift+=item);
// 		}
// 		return convertColor(rawColor);
// 	}
//
// }
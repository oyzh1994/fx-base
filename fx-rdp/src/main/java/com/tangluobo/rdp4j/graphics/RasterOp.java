/*
 * RasterOp.java Component: ProperJavaRDP Revision: $Revision: 1.1 $ Author:
 * $Author: brett $ Date: $Date: 2011/11/28 14:13:42 $ Copyright (c) 2005
 * Propero Limited Purpose: Set of operations used in displaying raster graphics
 */
// Created on 01-Jul-2003
package com.tangluobo.rdp4j.graphics;

import cn.oyzh.common.log.JulLog;
import com.tangluobo.rdp4j.State;

public class RasterOp {
	private State state;

	/**
	 * 构造RasterOp实例
	 *
	 * @param state 状态
	 */
	public RasterOp(State state) {
		this.state = state;
	}

	/**
	 * Perform an operation on a rectangular area of a Display, using an
	 * integer array of colour values as source if necessary
	 * 
	 * @param opcode Code defining operation to perform
	 * @param biDst Destination image for operation
	 * @param dstwidth Width of destination image
	 * @param x X-offset of destination area within destination image
	 * @param y Y-offset of destination area within destination image
	 * @param cx Width of destination area
	 * @param cy Height of destination area
	 * @param src Source data, represented as an array of integer pixel values
	 * @param srcwidth Width of source data
	 * @param srcx X-offset of source area within source data
	 * @param srcy Y-offset of source area within source data
	 */
	public void do_array(int opcode, com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx,
                         int srcy) {
		int Bpp = state.getBytesPerPixel();
		// int[] dst = null;
		// System.out.println("do_array: opcode = 0x" +
		// Integer.toHexString(opcode) );
		switch (opcode) {
		case 0x0:
			ropClear(biDst, dstwidth, x, y, cx, cy, Bpp);
			break;
		case 0x1:
			ropNor(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0x2:
			ropAndInverted(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0x3: // CopyInverted
			ropInvert(biDst, src, srcwidth, srcx, srcy, cx, cy, Bpp);
			ropCopy(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0x4: // AndReverse
			ropInvert(biDst, null, dstwidth, x, y, cx, cy, Bpp);
			ropAnd(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0x5:
			ropInvert(biDst, null, dstwidth, x, y, cx, cy, Bpp);
			break;
		case 0x6:
			ropXor(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0x7:
			ropNand(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0x8:
			ropAnd(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0x9:
			ropEquiv(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0xa: // Noop
			break;
		case 0xb:
			ropOrInverted(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0xc:
			ropCopy(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0xd: // OrReverse
			ropInvert(biDst, null, dstwidth, x, y, cx, cy, Bpp);
			ropOr(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0xe:
			ropOr(biDst, dstwidth, x, y, cx, cy, src, srcwidth, srcx, srcy, Bpp);
			break;
		case 0xf:
			ropSet(biDst, dstwidth, x, y, cx, cy, Bpp);
			break;
		default:
			JulLog.warn("do_array unsupported opcode: " + opcode);
			// rop_array(opcode,dst,dstwidth,x,y,cx,cy,src,srcwidth,srcx,srcy);
		}
	}

	/**
	 * Perform an operation on a single pixel in a Display
	 * 
	 * @param opcode Opcode defining operation to perform
	 * @param dst Image on which to perform the operation
	 * @param x X-coordinate of pixel to modify
	 * @param y Y-coordinate of pixel to modify
	 * @param color Colour to use in operation (unused for some operations)
	 */
	public void do_pixel(int opcode, com.tangluobo.rdp4j.graphics.Display dst, int x, int y, int color) {
		int mask = state.getByteMask();
		if (dst == null)
			return;
		int c = dst.getRGB(x, y);
		switch (opcode) {
		case 0x0:
			dst.setRGB(x, y, 0);
			break;
		case 0x1:
			dst.setRGB(x, y, (~(c | color)) & mask);
			break;
		case 0x2:
			dst.setRGB(x, y, c & ((~color) & mask));
			break;
		case 0x3:
			dst.setRGB(x, y, (~color) & mask);
			break;
		case 0x4:
			dst.setRGB(x, y, (~c & color) * mask);
			break;
		case 0x5:
			dst.setRGB(x, y, (~c) & mask);
			break;
		case 0x6:
			dst.setRGB(x, y, c ^ ((color) & mask));
			break;
		case 0x7:
			dst.setRGB(x, y, (~c & color) & mask);
			break;
		case 0x8:
			dst.setRGB(x, y, c & (color & mask));
			break;
		case 0x9:
			dst.setRGB(x, y, c ^ (~color & mask));
			break;
		case 0xa: /* Noop */
			break;
		case 0xb:
			dst.setRGB(x, y, c | (~color & mask));
			break;
		case 0xc:
			dst.setRGB(x, y, color);
			break;
		case 0xd:
			dst.setRGB(x, y, (~c | color) & mask);
			break;
		case 0xe:
			dst.setRGB(x, y, c | (color & mask));
			break;
		case 0xf:
			dst.setRGB(x, y, mask);
			break;
		default:
			JulLog.warn("do_byte unsupported opcode: " + opcode);
		}
	}

	/**
	 * 执行rop处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropAnd(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx, int srcy,
                        int Bpp) {
		// opcode 0x8
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				int c = biDst.getRGB(x + col, y + row);
				biDst.setRGB(x + col, y + row, c & ((src[psrc]) & mask));
				psrc++;
			}
			psrc += (srcwidth - cx);
		}
	}

	/**
	 * 执行ropInverted处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropAndInverted(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx,
                                int srcy, int Bpp) {
		// opcode 0x2
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				int c = biDst.getRGB(x + cx, y + cy);
				biDst.setRGB(x + cx, y + cy, c & ((~src[psrc]) & mask));
				psrc++;
			}
			psrc += (srcwidth - cx);
		}
	}

	/**
	 * 执行rop清空处理
	 *
	 * @param biDst biDst
	 * @param width 宽度
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param Bpp bpp
	 */
	private void ropClear(com.tangluobo.rdp4j.graphics.Display biDst, int width, int x, int y, int cx, int cy, int Bpp) {
		for (int i = x; i < x + cx; i++) {
			for (int j = y; j < y + cy; j++)
				biDst.setRGB(i, j, 0);
		}
	}

	/**
	 * 执行rop复制处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropCopy(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx, int srcy,
                         int Bpp) {
		if (src == null) { // special case - copy to self
			if (cx <= 0 || cy <= 0 || (x == srcx && y == srcy)) {
				return;
			}
			// Snapshot the source region before writing anything, so that
			// overlapping source and destination behave like the Graphics.copyArea
			// this replaces. This is a raw pixel blit of already-stored values, so
			// it must use setRGBNoConversion: setRGB would reinterpret the values
			// as palette indices and re-map them.
			int[] region = biDst.getRGB(srcx, srcy, cx, cy, null, 0, cx);
			biDst.setRGBNoConversion(x, y, cx, cy, region, 0, cx);
		} else {
			int offset = srcy * srcwidth + srcx;
			biDst.setRGB(x, y, cx, cy, src, offset, srcwidth);
		}
	}

	/**
	 * 执行ropEquiv处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropEquiv(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx, int srcy,
                          int Bpp) {
		// opcode 0x9
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				int c = biDst.getRGB(x + col, y + row);
				biDst.setRGB(x + col, y + row, c ^ ((~src[psrc]) & mask));
				psrc++;
			}
			psrc += (srcwidth - cx);
		}
	}

	/**
	 * 执行ropInvert处理
	 *
	 * @param biDst biDst
	 * @param dest 参数
	 * @param width 宽度
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param Bpp bpp
	 */
	private void ropInvert(com.tangluobo.rdp4j.graphics.Display biDst, int[] dest, int width, int x, int y, int cx, int cy, int Bpp) {
		int mask = state.getByteMask();
		int pdest = (y * width + x);
		for (int i = 0; i < cy; i++) {
			for (int j = 0; j < cx; j++) {
				if (biDst != null) {
					int c = biDst.getRGB(x + j, y + i);
					biDst.setRGB(x + j, y + i, ~c & mask);
				} else
					dest[pdest] = (~dest[pdest]) & mask;
				pdest++;
			}
			pdest += (width - cx);
		}
	}

	/**
	 * 执行ropNand处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropNand(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx, int srcy,
                         int Bpp) {
		// opcode 0x7
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				int c = biDst.getRGB(x + col, y + row);
				biDst.setRGB(x + col, y + row, (~(c & src[psrc])) & mask);
				psrc++;
			}
			psrc += (srcwidth - cx);
		}
	}

	/**
	 * 执行ropNor处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropNor(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx, int srcy,
                        int Bpp) {
		// opcode 0x1
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				biDst.setRGB(x + cx, y + cy, (~(biDst.getRGB(x + cx, y + cy) | src[psrc])) & mask);
			}
			psrc += (srcwidth - cx);
		}
	}

	/**
	 * 执行ropOr处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropOr(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx, int srcy,
                       int Bpp) {
		// opcode 0xe
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				int c = biDst.getRGB(x + col, y + row);
				biDst.setRGB(x + col, y + row, c | (src[psrc] & mask));
				psrc++;
			}
			psrc += (srcwidth - cx);
		}
	}

	/**
	 * 执行ropOrInverted处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropOrInverted(com.tangluobo.rdp4j.graphics.Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx,
                               int srcy, int Bpp) {
		// opcode 0xb
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				int c = biDst.getRGB(x + col, y + row);
				biDst.setRGB(x + col, y + row, c | ((~src[psrc]) & mask));
				psrc++;
			}
			psrc += (srcwidth - cx);
		}
	}

	/**
	 * 执行ropSet处理
	 *
	 * @param biDst biDst
	 * @param width 宽度
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param Bpp bpp
	 */
	private void ropSet(com.tangluobo.rdp4j.graphics.Display biDst, int width, int x, int y, int cx, int cy, int Bpp) {
		int mask = state.getByteMask();
		for (int i = x; i < x + cx; i++) {
			for (int j = y; j < y + cy; j++)
				biDst.setRGB(i, j, mask);
		}
	}

	/**
	 * 执行ropXor处理
	 *
	 * @param biDst biDst
	 * @param dstwidth 参数
	 * @param x 参数
	 * @param y 参数
	 * @param cx 参数
	 * @param cy 参数
	 * @param src 参数
	 * @param srcwidth 参数
	 * @param srcx 参数
	 * @param srcy 参数
	 * @param Bpp bpp
	 */
	private void ropXor(Display biDst, int dstwidth, int x, int y, int cx, int cy, int[] src, int srcwidth, int srcx, int srcy,
                        int Bpp) {
		// opcode 0x6
		int mask = state.getByteMask();
		int psrc = (srcy * srcwidth + srcx);
		for (int row = 0; row < cy; row++) {
			for (int col = 0; col < cx; col++) {
				int c = biDst.getRGB(x + col, y + row);
				biDst.setRGB(x + col, y + row, c ^ ((src[psrc]) & mask));
				psrc++;
			}
			psrc += (srcwidth - cx);
		}
	}
}

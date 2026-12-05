/* Bitmap.java
 * Component: ProperJavaRDP
 * 
 * Revision: $Revision: 1.1 $
 * Author: $Author: brett $
 * Date: $Date: 2011/11/28 14:13:42 $
 *
 * Copyright (c) 2005 Propero Limited
 *
 * Purpose: Provide a class for storage of Bitmap images, along with
 *          static methods for decompression and conversion of bitmaps.
 */
package com.tangluobo.rdp4j.graphics;

import com.tangluobo.rdp4j.Packet;
import com.tangluobo.rdp4j.RdesktopException;
import com.tangluobo.rdp4j.State;


public class Bitmap {
	/** Maximum decoded pixels accepted from one server bitmap update (covers 8K). */
	private static final long MAX_DECOMPRESSED_PIXELS = 40L * 1024 * 1024;
	
	public int usage;
	private int height = 0;
	private int[] highdata = null;
	private int width = 0;
	private int x = 0;

	private int y = 0;

	/**
	 * Constructor for Bitmap based on integer pixel values
	 * 
	 * @param data Array of pixel data, one integer per pixel. Should have a
	 *            length of width*height.
	 * @param width Width of bitmap represented by data
	 * @param height Height of bitmap represented by data
	 * @param x Desired x-coordinate of bitmap
	 * @param y Desired y-coordinate of bitmap
	 */
	public Bitmap(int[] data, int width, int height, int x, int y) {
		this.highdata = data;
		this.width = width;
		this.height = height;
		this.x = x;
		this.y = y;
	}

	/**
	 * Constructor for Bitmap based on
	 * 
	 * @param state state
	 * @param data Array of pixel data, each pixel represented by Bpp bytes.
	 *            Should have a length of width*height*Bpp.
	 * @param width Width of bitmap represented by data
	 * @param height Height of bitmap represented by data
	 * @param x Desired x-coordinate of bitmap
	 * @param y Desired y-coordinate of bitmap
	 * @param Bpp Number of bytes per pixel in image represented by data
	 */
	public Bitmap(State state, byte[] data, int width, int height, int x, int y, int Bpp) {
		this.highdata = Bitmap.convertImage(state, data, Bpp);
		this.width = width;
		this.height = height;
		this.x = x;
		this.y = y;
	}

	/**
	 * Retrieve data representing this Bitmap, as an array of integer pixel
	 * values
	 * 
	 * @return Bitmap pixel data
	 */
	public int[] getBitmapData() {
		return this.highdata;
	}

	/**
	 * Retrieve height of the bitmap represented by this object
	 * 
	 * @return Bitmap height
	 */
	public int getHeight() {
		return this.height;
	}

	/**
	 * Retrieve width of the bitmap represented by this object
	 * 
	 * @return Bitmap width
	 */
	public int getWidth() {
		return this.width;
	}

	/**
	 * Retrieve desired x-coordinate of the bitmap represented by this object
	 * 
	 * @return x-coordinate of this bitmap
	 */
	public int getX() {
		return this.x;
	}

	/**
	 * Retrieve desired y-coordinate of the bitmap represented by this object
	 * 
	 * @return y-coordinate of this bitmap
	 */
	public int getY() {
		return this.y;
	}

	/**
	 * 获取convert15to24
	 *
	 * @param colour16 参数
	 * @return 处理结果
	 */
	public static int convert15to24(int colour16) {
		int r24 = (colour16 >> 7) & 0xF8;
		int g24 = (colour16 >> 2) & 0xF8;
		int b24 = (colour16 << 3) & 0xFF;
		r24 |= r24 >> 5;
		g24 |= g24 >> 5;
		b24 |= b24 >> 5;
		return (r24 << 16) | (g24 << 8) | b24;
	}

	/**
	 * 获取convert16to24
	 *
	 * @param colour16 参数
	 * @return 处理结果
	 */
	public static int convert16to24(int colour16) {
		int r24 = (colour16 >> 8) & 0xF8;
		int g24 = (colour16 >> 3) & 0xFC;
		int b24 = (colour16 << 3) & 0xFF;
		r24 |= r24 >> 5;
		g24 |= g24 >> 6;
		b24 |= b24 >> 5;
		return (r24 << 16) | (g24 << 8) | b24;
	}

	/**
	 * 转换To24
	 *
	 * @param state 状态
	 * @param colour 参数
	 * @return 处理结果
	 */
	public static int convertTo24(State state, int colour) {
		if (state.getServerBpp() == 15)
			return convert15to24(colour);
		if (state.getServerBpp() == 16)
			return convert16to24(colour);
		return colour;
	}

	/**
	 * Decompress bitmap data from packet and store in array of bytes
	 * 
	 * @param width Width of bitmap
	 * @param height Height of bitmap
	 * @param size Size of compressed data in bytes
	 * @param data Packet containing bitmap data
	 * @param Bpp Bytes per-pixel for bitmap
	 * @return Byte array of pixels containing decompressed bitmap data
	 * @throws RdesktopException on error
	 */
	public static byte[] decompress(int width, int height, int size, Packet data, int Bpp) throws RdesktopException {
		validateDecompression(width, height, size, data, Bpp);
		byte[] compressed_pixel = new byte[size];
		data.copyToByteArray(compressed_pixel, 0, data.getPosition(), size);
		data.incrementPosition(size);
		int previous = 0, line = 0;
		int input = 0, output = 0, end = size;
		int opcode = 0, count = 0, offset = 0, x = width;
		int lastopcode = -1, fom_mask = 0;
		int code = 0, color1 = 0, color2 = 0;
		byte mixmask = 0;
		int mask = 0;
		int mix = 0xffffffff;
		boolean insertmix = false, bicolor = false, isfillormix = false;
		byte[] pixel = new byte[width * height];
		while (input < end) {
			fom_mask = 0;
			code = (compressed_pixel[input++] & 0x000000ff);
			opcode = code >> 4;
			/* Handle different opcode forms */
			switch (opcode) {
			case 0xc:
			case 0xd:
			case 0xe:
				opcode -= 6;
				count = code & 0xf;
				offset = 16;
				break;
			case 0xf:
				opcode = code & 0xf;
				if (opcode < 9) {
					count = (compressed_pixel[input++] & 0xff);
					count |= ((compressed_pixel[input++] & 0xff) << 8);
				} else {
					count = (opcode < 0xb) ? 8 : 1;
				}
				offset = 0;
				break;
			default:
				opcode >>= 1;
				count = code & 0x1f;
				offset = 32;
				break;
			}
			/* Handle strange cases for counts */
			if (offset != 0) {
				isfillormix = ((opcode == 2) || (opcode == 7));
				if (count == 0) {
					if (isfillormix)
						count = (compressed_pixel[input++] & 0x000000ff) + 1;
					else
						count = (compressed_pixel[input++] & 0x000000ff) + offset;
				} else if (isfillormix) {
					count <<= 3;
				}
			}
			switch (opcode) {
			case 0: /* Fill */
				if ((lastopcode == opcode) && !((x == width) && (previous == 0)))
					insertmix = true;
				break;
			case 8: /* Bicolor */
				// color1 = cvalx(compressed_pixel, input, Bpp); //
				// (compressed_pixel[input++]&0x000000ff);
				color1 = (compressed_pixel[input++] & 0x000000ff);
				// input += Bpp;
			case 3: /* Color */
				// color2 = cvalx(compressed_pixel, input, Bpp);
				color2 = (compressed_pixel[input++] & 0x000000ff);
				// input += Bpp;
				break;
			case 6: /* SetMix/Mix */
			case 7: /* SetMix/FillOrMix */
				mix = compressed_pixel[input++];
				// mix = cvalx(compressed_pixel, input, Bpp);
				// input += Bpp;
				opcode -= 5;
				break;
			case 9: /* FillOrMix_1 */
				mask = 0x03;
				opcode = 0x02;
				fom_mask = 3;
				break;
			case 0x0a: /* FillOrMix_2 */
				mask = 0x05;
				opcode = 0x02;
				fom_mask = 5;
				break;
			}
			lastopcode = opcode;
			mixmask = 0;
			/* Output body */
			while (count > 0) {
				if (x >= width) {
					if (height <= 0)
						throw new RdesktopException("Decompressing bitmap failed! Height = " + height);
					x = 0;
					height--;
					previous = line;
					line = output + height * width;
				}
				switch (opcode) {
				case 0: /* Fill */
					if (insertmix) {
						if (previous == 0) {
							pixel[line + x] = (byte) mix;
						} else {
							// setli(pixel, line, x, getli(pixel, previous, x,
							// Bpp) ^ mix, Bpp);
							pixel[line + x] = (byte) (pixel[previous + x] ^ (byte) mix);
						}
						insertmix = false;
						count--;
						x++;
					}
					if (previous == 0) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// setli(pixel, line, x, 0, Bpp);
								pixel[line + x] = 0;
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// setli(pixel, line, x, 0, Bpp);
							pixel[line + x] = 0;
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// setli(pixel, line, x, getli(pixel, previous,
								// x, Bpp), Bpp);
								pixel[line + x] = pixel[previous + x];
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// setli(pixel, line, x, getli(pixel, previous, x,
							// Bpp), Bpp);
							pixel[line + x] = pixel[previous + x];
							count--;
							x++;
						}
					}
					break;
				case 1: /* Mix */
					if (previous == 0) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// setli(pixel, line, x, mix, Bpp);
								pixel[line + x] = (byte) mix;
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// setli(pixel, line, x, mix, Bpp);
							pixel[line + x] = (byte) mix;
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								setli(pixel, line, x, getli(pixel, previous, x, 1) ^ mix, 1);
								// setli(pixel, line, x, 0, Bpp);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							setli(pixel, line, x, getli(pixel, previous, x, 1) ^ mix, 1);
							// setli(pixel, line, x, 0, Bpp);
							count--;
							x++;
						}
					}
					break;
				case 2: /* Fill or Mix */
					if (previous == 0) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0)
									// setli(pixel, line, x, mix, Bpp);
									pixel[line + x] = (byte) mix;
								else
									// setli(pixel, line, x, 0, Bpp);
									pixel[line + x] = 0;
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0)
								// setli(pixel, line, x, mix, Bpp);
								pixel[line + x] = (byte) mix;
							else
								// setli(pixel, line, x, 0, Bpp);
								pixel[line + x] = 0;
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0)
									// setli(pixel, line, x, getli(pixel,
									// previous, x, Bpp)
									// ^ mix, Bpp);
									pixel[line + x] = (byte) (pixel[previous + x] ^ (byte) mix);
								else
									// setli(pixel, line, x, getli(pixel,
									// previous, x, Bpp), Bpp);
									pixel[line + x] = pixel[previous + x];
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0)
								// setli(pixel, line, x, getli(pixel, previous,
								// x,
								// Bpp)
								// ^ mix, Bpp);
								pixel[line + x] = (byte) (pixel[previous + x] ^ (byte) mix);
							else
								// setli(pixel, line, x, getli(pixel, previous,
								// x,
								// Bpp), Bpp);
								pixel[line + x] = pixel[previous + x];
							count--;
							x++;
						}
					}
					break;
				case 3: /* Color */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, color2, Bpp);
							pixel[line + x] = (byte) color2;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, color2, Bpp);
						pixel[line + x] = (byte) color2;
						count--;
						x++;
					}
					break;
				case 4: /* Copy */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, cvalx(compressed_pixel,
							// input, Bpp), Bpp);
							pixel[line + x] = compressed_pixel[input++];
							// input += Bpp;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, cvalx(compressed_pixel, input,
						// Bpp), Bpp);
						// input += Bpp;
						pixel[line + x] = compressed_pixel[input++];
						count--;
						x++;
					}
					break;
				case 8: /* Bicolor */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							if (bicolor) {
								// setli(pixel, line, x, color2, Bpp);
								pixel[line + x] = (byte) color2;
								bicolor = false;
							} else {
								// setli(pixel, line, x, color1, Bpp);
								pixel[line + x] = (byte) color1;
								bicolor = true;
								count++;
							}
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						if (bicolor) {
							// setli(pixel, line, x, color2, Bpp);
							pixel[line + x] = (byte) color2;
							bicolor = false;
						} else {
							// setli(pixel, line, x, color1, Bpp);
							pixel[line + x] = (byte) color1;
							bicolor = true;
							count++;
						}
						count--;
						x++;
					}
					break;
				case 0xd: /* White */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, 0xffffffff, Bpp);
							pixel[line + x] = (byte) 0xff;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, 0xffffffff, Bpp);
						pixel[line + x] = (byte) 0xff;
						count--;
						x++;
					}
					break;
				case 0xe: /* Black */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, 0, Bpp);
							pixel[line + x] = (byte) 0x00;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, 0, Bpp);
						pixel[line + x] = (byte) 0x00;
						count--;
						x++;
					}
					break;
				default:
					throw new RdesktopException("Unimplemented decompress opcode " + opcode);// ;
				}
			}
		}
		return pixel;
	}

	/**
	 * Decompress bitmap data from packet and output as an Image
	 * 
	 * @param state state
	 * @param width Width of bitmap
	 * @param height Height of bitmap
	 * @param size Size of compressed data in bytes
	 * @param data Packet containing bitmap data
	 * @param Bpp Bytes per-pixel for bitmap
	 * @param cm Palette for bitmap (if using indexed colour)
	 * @return Decompressed bitmap as an offscreen display
	 * @throws RdesktopException on error
	 */
	public static IntArrayDisplay decompressImg(State state, int width, int height, int size, Packet data, int Bpp, RdpPalette cm)
			throws RdesktopException {
		validateDecompression(width, height, size, data, Bpp);
		com.tangluobo.rdp4j.graphics.Display w = null;
		byte[] compressed_pixel = new byte[size];
		data.copyToByteArray(compressed_pixel, 0, data.getPosition(), size);
		data.incrementPosition(size);
		int previous = -1, line = 0, prevY = 0;
		int input = 0, end = size;
		int opcode = 0, count = 0, offset = 0, x = width;
		int lastopcode = -1, fom_mask = 0;
		int code = 0, color1 = 0, color2 = 0;
		byte mixmask = 0;
		int mask = 0;
		int mix = 0xffffffff;
		boolean insertmix = false, bicolor = false, isfillormix = false;
		IntArrayDisplay scratch = new IntArrayDisplay(width, height);
		if (cm != null)
			scratch.setPalette(cm);
		w = scratch;
		while (input < end) {
			fom_mask = 0;
			code = (compressed_pixel[input++] & 0x000000ff);
			opcode = code >> 4;
			/* Handle different opcode forms */
			switch (opcode) {
			case 0xc:
			case 0xd:
			case 0xe:
				opcode -= 6;
				count = code & 0xf;
				offset = 16;
				break;
			case 0xf:
				opcode = code & 0xf;
				if (opcode < 9) {
					count = (compressed_pixel[input++] & 0xff);
					count |= ((compressed_pixel[input++] & 0xff) << 8);
				} else {
					count = (opcode < 0xb) ? 8 : 1;
				}
				offset = 0;
				break;
			default:
				opcode >>= 1;
				count = code & 0x1f;
				offset = 32;
				break;
			}
			/* Handle strange cases for counts */
			if (offset != 0) {
				isfillormix = ((opcode == 2) || (opcode == 7));
				if (count == 0) {
					if (isfillormix)
						count = (compressed_pixel[input++] & 0x000000ff) + 1;
					else
						count = (compressed_pixel[input++] & 0x000000ff) + offset;
				} else if (isfillormix) {
					count <<= 3;
				}
			}
			switch (opcode) {
			case 0: /* Fill */
				if ((lastopcode == opcode) && !((x == width) && (previous == -1)))
					insertmix = true;
				break;
			case 8: /* Bicolor */
				color1 = cvalx(state, compressed_pixel, input, Bpp);
				// (compressed_pixel[input++]&0x000000ff);
				input += Bpp;
			case 3: /* Color */
				color2 = cvalx(state, compressed_pixel, input, Bpp);
				// color2 = (compressed_pixel[input++]&0x000000ff);
				input += Bpp;
				break;
			case 6: /* SetMix/Mix */
			case 7: /* SetMix/FillOrMix */
				// mix = compressed_pixel[input++];
				mix = cvalx(state, compressed_pixel, input, Bpp);
				input += Bpp;
				opcode -= 5;
				break;
			case 9: /* FillOrMix_1 */
				mask = 0x03;
				opcode = 0x02;
				fom_mask = 3;
				break;
			case 0x0a: /* FillOrMix_2 */
				mask = 0x05;
				opcode = 0x02;
				fom_mask = 5;
				break;
			}
			lastopcode = opcode;
			mixmask = 0;
			/* Output body */
			while (count > 0) {
				if (x >= width) {
					if (height <= 0)
						throw new RdesktopException("Decompressing bitmap failed! Height = " + height);
					x = 0;
					height--;
					previous = line;
					prevY = previous / width;
					line = height * width;
				}
				switch (opcode) {
				case 0: /* Fill */
					if (insertmix) {
						if (previous == -1) {
							// pixel[line+x] = mix;
							w.setRGB(x, height, mix);
						} else {
							w.setRGB(x, height, w.getRGB(x, prevY) ^ mix);
							// pixel[line+x] = (pixel[previous+x] ^ mix);
						}
						insertmix = false;
						count--;
						x++;
					}
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line+x] = 0;
								w.setRGB(x, height, 0);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line+x] = 0;
							w.setRGB(x, height, 0);
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line + x] = pixel[previous + x];
								w.setRGB(x, height, w.getRGB(x, prevY));
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line + x] = pixel[previous + x];
							w.setRGB(x, height, w.getRGB(x, prevY));
							count--;
							x++;
						}
					}
					break;
				case 1: /* Mix */
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line + x] = mix;
								w.setRGB(x, height, mix);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line + x] = mix;
							w.setRGB(x, height, mix);
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line + x] = pixel[previous + x] ^ mix;
								w.setRGB(x, height, w.getRGB(x, prevY) ^ mix);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line + x] = pixel[previous + x] ^ mix;
							w.setRGB(x, height, w.getRGB(x, prevY) ^ mix);
							count--;
							x++;
						}
					}
					break;
				case 2: /* Fill or Mix */
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0) {
									// pixel[line + x] = (byte) mix;
									w.setRGB(x, height, (byte) mix);
								} else {
									// pixel[line + x] = 0;
									w.setRGB(x, height, 0);
								}
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0) {
								// pixel[line + x] = mix;
								w.setRGB(x, height, mix);
							} else {
								// pixel[line + x] = 0;
								w.setRGB(x, height, 0);
							}
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0) {
									// pixel[line + x] = (pixel[previous + x] ^
									// mix);
									w.setRGB(x, height, w.getRGB(x, prevY) ^ mix);
								} else {
									// pixel[line + x] = pixel[previous + x];
									w.setRGB(x, height, w.getRGB(x, prevY));
								}
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0) {
								// pixel[line + x] = (pixel[previous + x] ^
								// mix);
								w.setRGB(x, height, w.getRGB(x, prevY) ^ mix);
							} else {
								// pixel[line + x] = pixel[previous + x];
								w.setRGB(x, height, w.getRGB(x, prevY));
							}
							count--;
							x++;
						}
					}
					break;
				case 3: /* Color */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = color2;
							w.setRGB(x, height, color2);
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = color2;
						w.setRGB(x, height, color2);
						count--;
						x++;
					}
					break;
				case 4: /* Copy */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = cvalx(compressed_pixel, input,
							// Bpp);
							w.setRGB(x, height, cvalx(state, compressed_pixel, input, Bpp));
							input += Bpp;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = cvalx(compressed_pixel, input,
						// Bpp);
						w.setRGB(x, height, cvalx(state, compressed_pixel, input, Bpp));
						input += Bpp;
						// pixel[line+x] = compressed_pixel[input++];
						count--;
						x++;
					}
					break;
				case 8: /* Bicolor */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							if (bicolor) {
								// pixel[line + x] = color2;
								w.setRGB(x, height, color2);
								bicolor = false;
							} else {
								// pixel[line + x] = color1;
								w.setRGB(x, height, color1);
								bicolor = true;
								count++;
							}
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						if (bicolor) {
							// pixel[line + x] = color2;
							w.setRGB(x, height, color2);
							bicolor = false;
						} else {
							// pixel[line + x] = color1;
							w.setRGB(x, height, color1);
							bicolor = true;
							count++;
						}
						count--;
						x++;
					}
					break;
				case 0xd: /* White */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = 0xffffff;
							w.setRGB(x, height, 0xffffff);
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = 0xffffff;
						w.setRGB(x, height, 0xffffff);
						count--;
						x++;
					}
					break;
				case 0xe: /* Black */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = 0x00;
							w.setRGB(x, height, 0x00);
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = 0x00;
						w.setRGB(x, height, 0x00);
						count--;
						x++;
					}
					break;
				default:
					throw new RdesktopException("Unimplemented decompress opcode " + opcode);// ;
				}
			}
		}
		/*
		 * if(Options.server_bpp == 16){ for(int i = 0; i < pixel.length; i++)
		 * pixel[i] = Bitmap.convert16to24(pixel[i]); }
		 */
		return scratch;
	}

	/**
	 * Decompress bitmap data from packet and output directly to supplied image
	 * object
	 * 
	 * @param state state
	 * @param width Width of bitmap to decompress
	 * @param height Height of bitmap to decompress
	 * @param size Size of compressed data in bytes
	 * @param data Packet containing bitmap data
	 * @param Bpp Bytes per-pixel for bitmap
	 * @param cm Colour model of bitmap
	 * @param left X offset for drawing bitmap
	 * @param top Y offset for drawing bitmap
	 * @param w Image to draw bitmap to
	 * @return Original image object, with decompressed bitmap drawn at
	 *         specified coordinates
	 * @throws RdesktopException on error
	 */
	public static com.tangluobo.rdp4j.graphics.Display decompressImgDirect(State state, int width, int height, int size, Packet data, int Bpp,
                                                                           RdpPalette cm, int left, int top, Display w) throws RdesktopException {
		byte[] compressed_pixel = new byte[size];
		data.copyToByteArray(compressed_pixel, 0, data.getPosition(), size);
		data.incrementPosition(size);
		int previous = -1, line = 0, prevY = 0;
		int input = 0, end = size;
		int opcode = 0, count = 0, offset = 0, x = width;
		int lastopcode = -1, fom_mask = 0;
		int code = 0, color1 = 0, color2 = 0;
		byte mixmask = 0;
		int mask = 0;
		int mix = 0xffffffff;
		boolean insertmix = false, bicolor = false, isfillormix = false;
		while (input < end) {
			fom_mask = 0;
			code = (compressed_pixel[input++] & 0x000000ff);
			opcode = code >> 4;
			/* Handle different opcode forms */
			switch (opcode) {
			case 0xc:
			case 0xd:
			case 0xe:
				opcode -= 6;
				count = code & 0xf;
				offset = 16;
				break;
			case 0xf:
				opcode = code & 0xf;
				if (opcode < 9) {
					count = (compressed_pixel[input++] & 0xff);
					count |= ((compressed_pixel[input++] & 0xff) << 8);
				} else {
					count = (opcode < 0xb) ? 8 : 1;
				}
				offset = 0;
				break;
			default:
				opcode >>= 1;
				count = code & 0x1f;
				offset = 32;
				break;
			}
			/* Handle strange cases for counts */
			if (offset != 0) {
				isfillormix = ((opcode == 2) || (opcode == 7));
				if (count == 0) {
					if (isfillormix)
						count = (compressed_pixel[input++] & 0x000000ff) + 1;
					else
						count = (compressed_pixel[input++] & 0x000000ff) + offset;
				} else if (isfillormix) {
					count <<= 3;
				}
			}
			switch (opcode) {
			case 0: /* Fill */
				if ((lastopcode == opcode) && !((x == width) && (previous == -1)))
					insertmix = true;
				break;
			case 8: /* Bicolor */
				color1 = cvalx(state, compressed_pixel, input, Bpp);
				// (compressed_pixel[input++]&0x000000ff);
				input += Bpp;
			case 3: /* Color */
				color2 = cvalx(state, compressed_pixel, input, Bpp);
				// color2 = (compressed_pixel[input++]&0x000000ff);
				input += Bpp;
				break;
			case 6: /* SetMix/Mix */
			case 7: /* SetMix/FillOrMix */
				// mix = compressed_pixel[input++];
				mix = cvalx(state, compressed_pixel, input, Bpp);
				input += Bpp;
				opcode -= 5;
				break;
			case 9: /* FillOrMix_1 */
				mask = 0x03;
				opcode = 0x02;
				fom_mask = 3;
				break;
			case 0x0a: /* FillOrMix_2 */
				mask = 0x05;
				opcode = 0x02;
				fom_mask = 5;
				break;
			}
			lastopcode = opcode;
			mixmask = 0;
			/* Output body */
			while (count > 0) {
				if (x >= width) {
					if (height <= 0)
						throw new RdesktopException("Decompressing bitmap failed! Height = " + height);
					x = 0;
					height--;
					previous = line;
					prevY = previous / width;
					line = height * width;
				}
				switch (opcode) {
				case 0: /* Fill */
					if (insertmix) {
						if (previous == -1) {
							// pixel[line+x] = mix;
							w.setRGB(left + x, top + height, mix);
						} else {
							w.setRGB(left + x, top + height, w.getRGB(left + x, top + prevY) ^ mix);
							// pixel[line+x] = (pixel[previous+x] ^ mix);
						}
						insertmix = false;
						count--;
						x++;
					}
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line+x] = 0;
								w.setRGB(left + x, top + height, 0);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line+x] = 0;
							w.setRGB(left + x, top + height, 0);
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line + x] = pixel[previous + x];
								w.setRGB(left + x, top + height, w.getRGB(left + x, top + prevY));
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line + x] = pixel[previous + x];
							w.setRGB(left + x, top + height, w.getRGB(left + x, top + prevY));
							count--;
							x++;
						}
					}
					break;
				case 1: /* Mix */
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line + x] = mix;
								w.setRGB(left + x, top + height, mix);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line + x] = mix;
							w.setRGB(left + x, top + height, mix);
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// pixel[line + x] = pixel[previous + x] ^ mix;
								w.setRGB(left + x, top + height, w.getRGB(left + x, top + prevY) ^ mix);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// pixel[line + x] = pixel[previous + x] ^ mix;
							w.setRGB(left + x, top + height, w.getRGB(left + x, top + prevY) ^ mix);
							count--;
							x++;
						}
					}
					break;
				case 2: /* Fill or Mix */
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0) {
									// pixel[line + x] = (byte) mix;
									w.setRGB(left + x, top + height, (byte) mix);
								} else {
									// pixel[line + x] = 0;
									w.setRGB(left + x, top + height, 0);
								}
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0) {
								// pixel[line + x] = mix;
								w.setRGB(left + x, top + height, mix);
							} else {
								// pixel[line + x] = 0;
								w.setRGB(left + x, top + height, 0);
							}
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0) {
									// pixel[line + x] = (pixel[previous + x] ^
									// mix);
									w.setRGB(left + x, top + height, w.getRGB(left + x, prevY + top) ^ mix);
								} else {
									// pixel[line + x] = pixel[previous + x];
									w.setRGB(left + x, top + height, w.getRGB(left + x, prevY + top));
								}
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0) {
								// pixel[line + x] = (pixel[previous + x] ^
								// mix);
								w.setRGB(left + x, top + height, w.getRGB(left + x, prevY + top) ^ mix);
							} else {
								// pixel[line + x] = pixel[previous + x];
								w.setRGB(left + x, top + height, w.getRGB(left + x, prevY + top));
							}
							count--;
							x++;
						}
					}
					break;
				case 3: /* Color */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = color2;
							w.setRGB(left + x, top + height, color2);
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = color2;
						w.setRGB(left + x, top + height, color2);
						count--;
						x++;
					}
					break;
				case 4: /* Copy */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = cvalx(compressed_pixel, input,
							// Bpp);
							w.setRGB(left + x, top + height, cvalx(state, compressed_pixel, input, Bpp));
							input += Bpp;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = cvalx(compressed_pixel, input,
						// Bpp);
						w.setRGB(left + x, top + height, cvalx(state, compressed_pixel, input, Bpp));
						input += Bpp;
						count--;
						x++;
					}
					break;
				case 8: /* Bicolor */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							if (bicolor) {
								// pixel[line + x] = color2;
								w.setRGB(left + x, top + height, color2);
								bicolor = false;
							} else {
								// pixel[line + x] = color1;
								w.setRGB(left + x, top + height, color1);
								bicolor = true;
								count++;
							}
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						if (bicolor) {
							// pixel[line + x] = color2;
							w.setRGB(left + x, top + height, color2);
							bicolor = false;
						} else {
							// pixel[line + x] = color1;
							w.setRGB(left + x, top + height, color1);
							bicolor = true;
							count++;
						}
						count--;
						x++;
					}
					break;
				case 0xd: /* White */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = 0xffffff;
							w.setRGB(left + x, top + height, 0xffffff);
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = 0xffffff;
						w.setRGB(left + x, top + height, 0xffffff);
						count--;
						x++;
					}
					break;
				case 0xe: /* Black */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// pixel[line + x] = 0x00;
							w.setRGB(left + x, top + height, 0x00);
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// pixel[line + x] = 0x00;
						w.setRGB(left + x, top + height, 0x00);
						count--;
						x++;
					}
					break;
				default:
					throw new RdesktopException("Unimplemented decompress opcode " + opcode);// ;
				}
			}
		}
		/*
		 * if(Options.server_bpp == 16){ for(int i = 0; i < pixel.length; i++)
		 * pixel[i] = Bitmap.convert16to24(pixel[i]); }
		 */
		return w;
	}

	/**
	 * Decompress bitmap data from packet and store in array of integers
	 * 
	 * @param state state
	 * @param width Width of bitmap
	 * @param height Height of bitmap
	 * @param size Size of compressed data in bytes
	 * @param data Packet containing bitmap data
	 * @param Bpp Bytes per-pixel for bitmap
	 * @return Integer array of pixels containing decompressed bitmap data
	 * @throws RdesktopException on error
	 */
	public static int[] decompressInt(State state, int width, int height, int size, Packet data, int Bpp)
			throws RdesktopException {
		validateDecompression(width, height, size, data, Bpp);
		byte[] compressed_pixel = new byte[size];
		data.copyToByteArray(compressed_pixel, 0, data.getPosition(), size);
		data.incrementPosition(size);
		if (Bpp == 4)
			return decompress32(compressed_pixel, width, height, size);
		int previous = -1, line = 0;
		int input = 0, output = 0, end = size;
		int opcode = 0, count = 0, offset = 0, x = width;
		int lastopcode = -1, fom_mask = 0;
		int code = 0, color1 = 0, color2 = 0;
		byte mixmask = 0;
		int mask = 0;
		int mix = 0xffffffff;
		boolean insertmix = false, bicolor = false, isfillormix = false;
		int[] pixel = new int[width * height];
		while (input < end) {
			fom_mask = 0;
			code = (compressed_pixel[input++] & 0x000000ff);
			opcode = code >> 4;
			/* Handle different opcode forms */
			switch (opcode) {
			case 0xc:
			case 0xd:
			case 0xe:
				opcode -= 6;
				count = code & 0xf;
				offset = 16;
				break;
			case 0xf:
				opcode = code & 0xf;
				if (opcode < 9) {
					count = (compressed_pixel[input++] & 0xff);
					count |= ((compressed_pixel[input++] & 0xff) << 8);
				} else {
					count = (opcode < 0xb) ? 8 : 1;
				}
				offset = 0;
				break;
			default:
				opcode >>= 1;
				count = code & 0x1f;
				offset = 32;
				break;
			}
			/* Handle strange cases for counts */
			if (offset != 0) {
				isfillormix = ((opcode == 2) || (opcode == 7));
				if (count == 0) {
					if (isfillormix)
						count = (compressed_pixel[input++] & 0x000000ff) + 1;
					else
						count = (compressed_pixel[input++] & 0x000000ff) + offset;
				} else if (isfillormix) {
					count <<= 3;
				}
			}
			switch (opcode) {
			case 0: /* Fill */
				if ((lastopcode == opcode) && !((x == width) && (previous == -1)))
					insertmix = true;
				break;
			case 8: /* Bicolor */
				color1 = cvalx(state, compressed_pixel, input, Bpp);
				// (compressed_pixel[input++]&0x000000ff);
				input += Bpp;
			case 3: /* Color */
				color2 = cvalx(state, compressed_pixel, input, Bpp);
				// color2 = (compressed_pixel[input++]&0x000000ff);
				input += Bpp;
				break;
			case 6: /* SetMix/Mix */
			case 7: /* SetMix/FillOrMix */
				// mix = compressed_pixel[input++];
				mix = cvalx(state, compressed_pixel, input, Bpp);
				input += Bpp;
				opcode -= 5;
				break;
			case 9: /* FillOrMix_1 */
				mask = 0x03;
				opcode = 0x02;
				fom_mask = 3;
				break;
			case 0x0a: /* FillOrMix_2 */
				mask = 0x05;
				opcode = 0x02;
				fom_mask = 5;
				break;
			}
			lastopcode = opcode;
			mixmask = 0;
			/* Output body */
			while (count > 0) {
				if (x >= width) {
					if (height <= 0)
						throw new RdesktopException("Decompressing bitmap failed! Height = " + height);
					x = 0;
					height--;
					previous = line;
					line = output + height * width;
				}
				switch (opcode) {
				case 0: /* Fill */
					if (insertmix) {
						if (previous == -1) {
							pixel[line + x] = mix;
						} else {
							pixel[line + x] = (pixel[previous + x] ^ mix);
						}
						insertmix = false;
						count--;
						x++;
					}
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// setli(pixel, line, x, 0);
								pixel[line + x] = 0;
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// setli(pixel, line, x, 0);
							pixel[line + x] = 0;
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// setli(pixel, line, x, pixel[previous + x]);
								pixel[line + x] = pixel[previous + x];
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// setli(pixel, line, x, pixel[previous + x]);
							pixel[line + x] = pixel[previous + x];
							count--;
							x++;
						}
					}
					break;
				case 1: /* Mix */
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// setli(pixel, line, x, mix, Bpp);
								pixel[line + x] = mix;
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// setli(pixel, line, x, mix, Bpp);
							pixel[line + x] = mix;
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								// setli(pixel, line, x, pixel[previous + x] ^
								// mix);
								pixel[line + x] = pixel[previous + x] ^ mix;
								// setli(pixel, line, x, 0, Bpp);
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							// setli(pixel, line, x, pixel[previous + x] ^ mix);
							pixel[line + x] = pixel[previous + x] ^ mix;
							// setli(pixel, line, x, 0, Bpp);
							count--;
							x++;
						}
					}
					break;
				case 2: /* Fill or Mix */
					if (previous == -1) {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0)
									// setli(pixel, line, x, mix, Bpp);
									pixel[line + x] = (byte) mix;
								else
									// setli(pixel, line, x, 0, Bpp);
									pixel[line + x] = 0;
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0)
								// setli(pixel, line, x, mix, Bpp);
								pixel[line + x] = mix;
							else
								// setli(pixel, line, x, 0, Bpp);
								pixel[line + x] = 0;
							count--;
							x++;
						}
					} else {
						while (((count & ~0x7) != 0) && ((x + 8) < width)) {
							for (int i = 0; i < 8; i++) {
								mixmask <<= 1;
								if (mixmask == 0) {
									mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
									mixmask = 1;
								}
								if ((mask & mixmask) != 0)
									// setli(pixel, line, x,
									// getli(pixel,previous, x, Bpp) ^ mix,
									// Bpp);
									pixel[line + x] = (pixel[previous + x] ^ mix);
								else
									// setli(pixel, line, x, getli(pixel,
									// previous, x, Bpp), Bpp);
									pixel[line + x] = pixel[previous + x];
								count--;
								x++;
							}
						}
						while ((count > 0) && (x < width)) {
							mixmask <<= 1;
							if (mixmask == 0) {
								mask = (fom_mask != 0) ? (byte) fom_mask : compressed_pixel[input++];
								mixmask = 1;
							}
							if ((mask & mixmask) != 0)
								// setli(pixel, line, x, getli(pixel, previous,
								// x, Bpp) ^ mix, Bpp);
								pixel[line + x] = (pixel[previous + x] ^ mix);
							else
								// setli(pixel, line, x, getli(pixel, previous,
								// x, Bpp), Bpp);
								pixel[line + x] = pixel[previous + x];
							count--;
							x++;
						}
					}
					break;
				case 3: /* Color */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, color2, Bpp);
							pixel[line + x] = color2;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, color2, Bpp);
						pixel[line + x] = color2;
						count--;
						x++;
					}
					break;
				case 4: /* Copy */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, cvalx(compressed_pixel,
							// input, Bpp), Bpp);
							// pixel[line+x] = compressed_pixel[input++];
							pixel[line + x] = cvalx(state, compressed_pixel, input, Bpp);
							input += Bpp;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, cvalx(compressed_pixel,
						// input,Bpp), Bpp);
						pixel[line + x] = cvalx(state, compressed_pixel, input, Bpp);
						input += Bpp;
						// pixel[line+x] = compressed_pixel[input++];
						count--;
						x++;
					}
					break;
				case 8: /* Bicolor */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							if (bicolor) {
								// setli(pixel, line, x, color2, Bpp);
								pixel[line + x] = color2;
								bicolor = false;
							} else {
								// setli(pixel, line, x, color1, Bpp);
								pixel[line + x] = color1;
								bicolor = true;
								count++;
							}
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						if (bicolor) {
							// setli(pixel, line, x, color2, Bpp);
							pixel[line + x] = color2;
							bicolor = false;
						} else {
							// setli(pixel, line, x, color1, Bpp);
							pixel[line + x] = color1;
							bicolor = true;
							count++;
						}
						count--;
						x++;
					}
					break;
				case 0xd: /* White */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, 0xffffff, Bpp);
							pixel[line + x] = 0xffffff;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, 0xffffff, Bpp);
						pixel[line + x] = 0xffffff;
						count--;
						x++;
					}
					break;
				case 0xe: /* Black */
					while (((count & ~0x7) != 0) && ((x + 8) < width)) {
						for (int i = 0; i < 8; i++) {
							// setli(pixel, line, x, 0x00, Bpp);
							pixel[line + x] = 0x00;
							count--;
							x++;
						}
					}
					while ((count > 0) && (x < width)) {
						// setli(pixel, line, x, 0x00, Bpp);
						pixel[line + x] = 0x00;
						count--;
						x++;
					}
					break;
				default:
					throw new RdesktopException("Unimplemented decompress opcode " + opcode);// ;
				}
			}
		}
		/*
		 * if(Options.server_bpp == 16){ for(int i = 0; i < pixel.length; i++)
		 * pixel[i] = Bitmap.convert16to24(pixel[i]); }
		 */
		return pixel;
	}

	/**
	 * Decode the 32-bit bitmap-cache stream. Unlike 8/16/24-bit cache data,
	 * the 32-bit form starts with a 0x10 marker and then stores four
	 * independently RLE-compressed colour planes. This is the layout used by
	 * legacy Windows servers for Bitmap Cache orders (see rdesktop's
	 * bitmap_decompress4 / process_plane).
	 *
	 * @param compressed 参数
	 * @param width 宽度
	 * @param height 高度
	 * @param size 大小
	 */
	private static int[] decompress32(byte[] compressed, int width, int height, int size)
			throws RdesktopException {
		if (size < 1 || (compressed[0] & 0xff) != 0x10) {
			throw new RdesktopException("Invalid 32-bit compressed bitmap header");
		}
		byte[] bgra = new byte[width * height * 4];
		int input = 1;
		for (int channel = 3; channel >= 0; channel--) {
			int consumed = processPlane(compressed, input, size - input, width, height, bgra, channel);
			if (consumed < 0) {
				throw new RdesktopException("Truncated 32-bit compressed bitmap plane");
			}
			input += consumed;
		}
		if (input != size) {
			throw new RdesktopException("32-bit compressed bitmap has " + (size - input)
					+ " trailing bytes");
		}
		int[] pixel = new int[width * height];
		for (int i = 0; i < pixel.length; i++) {
			int offset = i * 4;
			pixel[i] = ((bgra[offset + 3] & 0xff) << 24)
					| ((bgra[offset + 2] & 0xff) << 16)
					| ((bgra[offset + 1] & 0xff) << 8)
					| (bgra[offset] & 0xff);
		}
		return pixel;
	}

	/**
	 * Decode one colour plane of a 32-bit bitmap cache stream.
	 *
	 * @param input 输入
	 * @param start 参数
	 * @param available 参数
	 * @param width 宽度
	 * @param height 高度
	 * @param output 输出
	 * @param channel 通道
	 * @return number of compressed bytes consumed, or -1 when truncated
	 */
	private static int processPlane(byte[] input, int start, int available, int width, int height,
			byte[] output, int channel) {
		int limit = start + available;
		int inputPos = start;
		int lastLine = -1;
		int rowStride = width * 4;
		for (int y = 0; y < height; y++) {
			int line = (height - y - 1) * rowStride;
			int color = 0;
			int x = 0;
			while (x < width) {
				if (inputPos >= limit)
					return -1;
				int code = input[inputPos++] & 0xff;
				int replen = code & 0x0f;
				int collen = (code >> 4) & 0x0f;
				int revcode = (replen << 4) | collen;
				if (revcode >= 16 && revcode <= 47) {
					replen = revcode;
					collen = 0;
				}
				while (x < width && collen > 0) {
					if (inputPos >= limit)
						return -1;
					int value = input[inputPos++] & 0xff;
					if (lastLine >= 0) {
						int delta = (value & 1) != 0 ? -((value >> 1) + 1) : (value >> 1);
						color = delta;
						int pixel = ((output[lastLine + x * 4 + channel] & 0xff) + color) & 0xff;
						output[line + x * 4 + channel] = (byte) pixel;
					} else {
						color = value;
						output[line + x * 4 + channel] = (byte) color;
					}
					x++;
					collen--;
				}
				while (x < width && replen > 0) {
					int pixel = lastLine >= 0
							? ((output[lastLine + x * 4 + channel] & 0xff) + color) & 0xff
							: color;
					output[line + x * 4 + channel] = (byte) pixel;
					x++;
					replen--;
				}
			}
			lastLine = line;
		}
		return inputPos - start;
	}

	/**
	 * Convert byte array representing a bitmap into integer array of pixels
	 * 
	 * @param state state
	 * @param bitmap Byte array of bitmap data
	 * @param Bpp Bytes-per-pixel for bitmap
	 * @return Integer array of pixel data representing input image data
	 */
	public static int[] convertImage(State state, byte[] bitmap, int Bpp) {
		int[] out = new int[bitmap.length / Bpp];
		for (int i = 0; i < out.length; i++) {
			if (Bpp == 1)
				out[i] = bitmap[i] & 0xFF;
			else if (Bpp == 2)
				out[i] = ((bitmap[i * Bpp + 1] & 0xFF) << 8) | (bitmap[i * Bpp] & 0xFF);
			else if (Bpp == 3)
				out[i] = ((bitmap[i * Bpp + 2] & 0xFF) << 16) | ((bitmap[i * Bpp + 1] & 0xFF) << 8) | (bitmap[i * Bpp] & 0xFF);
			else if (Bpp == 4)
				out[i] = ((bitmap[i * Bpp + 3] & 0xFF) << 24) | ((bitmap[i * Bpp + 2] & 0xFF) << 16)
						| ((bitmap[i * Bpp + 1] & 0xFF) << 8) | (bitmap[i * Bpp] & 0xFF);
			out[i] = Bitmap.convertTo24(state, out[i]);
		}
		return out;
	}

	/**
	 * Read integer of a specified byte-length from byte array
	 * 
	 * @param data Array to read from
	 * @param offset Offset in array to read from
	 * @param Bpp Number of bytes to read
	 * @param options 参数
	 * @return
	 */
	static int cvalx(State options, byte[] data, int offset, int Bpp) {
		int rv = 0;
		if (options.getServerBpp() == 15) {
			int lower = data[offset] & 0xFF;
			int full = (data[offset + 1] & 0xFF) << 8 | lower;
			int r24 = (full >> 7) & 0xF8;
			r24 |= r24 >> 5;
			int g24 = (full >> 2) & 0xF8;
			g24 |= g24 >> 5;
			int b24 = (lower << 3) & 0xFF;
			b24 |= b24 >> 5;
			return (r24 << 16) | (g24 << 8) | b24;
		} else if (options.getServerBpp() == 16) {
			int lower = data[offset] & 0xFF;
			int full = (data[offset + 1] & 0xFF) << 8 | lower;
			int r24 = (full >> 8) & 0xF8;
			r24 |= r24 >> 5;
			int g24 = (full >> 3) & 0xFC;
			g24 |= g24 >> 6;
			int b24 = (lower << 3) & 0xFF;
			b24 |= b24 >> 5;
			return (r24 << 16) | (g24 << 8) | b24;
		} else {
			for (int i = (Bpp - 1); i >= 0; i--) {
				rv = rv << 8;
				rv |= data[offset + i] & 0xFF;
			}
		}
		return rv;
	}

	/**
	 * 
	 * @param input 输入
	 * @param startOffset start偏移量
	 * @param offset 偏移量
	 * @param Bpp bpp
	 * @return
	 */
	static int getli(byte[] input, int startOffset, int offset, int Bpp) {
		int rv = 0;
		int rOffset = startOffset + (offset * Bpp);
		for (int i = 0; i < Bpp; i++) {
			rv = rv << 8;
			rv |= (input[rOffset + (Bpp - i - 1)]) & 0xFF;
		}
		return rv;
	}

	/**
	 * 
	 * @param input 输入
	 * @param startlocation 参数
	 * @param offset 偏移量
	 * @param value 值
	 * @param Bpp bpp
	 */
	static void setli(byte[] input, int startlocation, int offset, int value, int Bpp) {
		int location = startlocation + offset * Bpp;
		input[location] = (byte) (value & 0xFF);
		if (Bpp > 1)
			input[location + 1] = (byte) ((value & 0xFF00) >> 8);
		if (Bpp > 2)
			input[location + 2] = (byte) ((value & 0xFF0000) >> 16);
	}

	/**
	 * Validate dimensions and the compressed byte range before allocating an
	 * output image. These values all come from the remote server, so checking
	 * only at the call site is not sufficient.
	 *
	 * @param width 宽度
	 * @param height 高度
	 * @param size 大小
	 * @param data 数据
	 * @param Bpp bpp
	 */
	private static void validateDecompression(int width, int height, int size, Packet data, int Bpp)
			throws RdesktopException {
		if (width <= 0 || height <= 0) {
			throw new RdesktopException("Invalid bitmap dimensions: " + width + "x" + height);
		}
		long pixels = (long) width * height;
		if (pixels > MAX_DECOMPRESSED_PIXELS) {
			throw new RdesktopException("Bitmap dimensions exceed safety limit: " + width + "x" + height);
		}
		if (Bpp < 1 || Bpp > 4) {
			throw new RdesktopException("Invalid bitmap bytes-per-pixel: " + Bpp);
		}
		int remaining = data.getEnd() - data.getPosition();
		if (size < 0 || size > remaining) {
			throw new RdesktopException("Compressed bitmap length is invalid: size=" + size
					+ ", remaining=" + remaining);
		}
	}
}

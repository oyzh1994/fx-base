/* Orders.java
 * Component: ProperJavaRDP
 * 
 * Revision: $Revision: 1.1 $
 * Author: $Author: brett $
 * Date: $Date: 2011/11/28 14:13:42 $
 *
 * Copyright (c) 2005 Propero Limited
 *
 * Purpose: Encapsulates an RDP order
 */
package com.tangluobo.rdp4j;

import cn.oyzh.common.log.JulLog;
import com.tangluobo.rdp4j.graphics.Bitmap;
import com.tangluobo.rdp4j.graphics.Glyph;
import com.tangluobo.rdp4j.orders.BoundsOrder;
import com.tangluobo.rdp4j.orders.Brush;
import com.tangluobo.rdp4j.orders.DeskSaveOrder;
import com.tangluobo.rdp4j.orders.DestBltOrder;
import com.tangluobo.rdp4j.orders.LineOrder;
import com.tangluobo.rdp4j.orders.MemBltOrder;
import com.tangluobo.rdp4j.orders.PatBltOrder;
import com.tangluobo.rdp4j.orders.Pen;
import com.tangluobo.rdp4j.orders.PolyLineOrder;
import com.tangluobo.rdp4j.orders.RectangleOrder;
import com.tangluobo.rdp4j.orders.ScreenBltOrder;
import com.tangluobo.rdp4j.orders.Text2Order;
import com.tangluobo.rdp4j.orders.TriBltOrder;

import java.io.IOException;

public class Orders {
	private static final int BUFSIZE_MASK = 0x3FFF; /* or 0x1FFF? */
	private static final int MAX_GLYPH_BYTES = 16 * 1024 * 1024;
	private static final int FLAG_51_UNKNOWN = 0x0800;
	/* RDP_BMPCACHE2_ORDER */
	private static final int ID_MASK = 0x0007;
	private static final int LONG_FORMAT = 0x80;
	private static final int MIX_OPAQUE = 1;
	private static final int MIX_TRANSPARENT = 0;
	private static final int MODE_MASK = 0x0038;
	private static final int MODE_SHIFT = 3;
	private static final int NO_BITMAP_COMPRESSION_HDR = 0x0400;
	private static final int PERSIST = 0x0100;
	private static final int RDP_ORDER_BMPCACHE = 2;
	private static final int RDP_ORDER_BMPCACHE2 = 5;
	private static final int RDP_ORDER_BRUSHCACHE = 7;
	private static final int RDP_ORDER_BOUNDS = 0x04;
	private static final int RDP_ORDER_CHANGE = 0x08;
	private static final int RDP_ORDER_COLCACHE = 1;
	private static final int RDP_ORDER_DELTA = 0x10;
	private static final int RDP_ORDER_DESKSAVE = 11;
	/* standard order types */
	private static final int RDP_ORDER_DESTBLT = 0;
	private static final int RDP_ORDER_FONTCACHE = 3;
	private static final int RDP_ORDER_LASTBOUNDS = 0x20;
	private static final int RDP_ORDER_LINE = 9;
	private static final int RDP_ORDER_MEMBLT = 13;
	private static final int RDP_ORDER_PATBLT = 1;
	private static final int RDP_ORDER_POLYLINE = 22;
	/* secondary order types */
	private static final int RDP_ORDER_RAW_BMPCACHE = 0;
	private static final int RDP_ORDER_RAW_BMPCACHE2 = 4;
	private static final int RDP_ORDER_RECT = 10;
	private static final int RDP_ORDER_SCREENBLT = 2;
	private static final int RDP_ORDER_SECONDARY = 0x02;
	private static final int RDP_ORDER_SMALL = 0x40;
	private static final int RDP_ORDER_STANDARD = 0x01;
	private static final int RDP_ORDER_TEXT2 = 27;
	private static final int RDP_ORDER_TINY = 0x80;
	private static final int RDP_ORDER_TRIBLT = 14;
	private static final int SQUARE = 0x0080;
	private static final int TEXT2_IMPLICIT_X = 0x20;
	private static final int TEXT2_VERTICAL = 0x04;
	private com.tangluobo.rdp4j.OrderState os = null;
	private int rect_colour;
	private com.tangluobo.rdp4j.State state;

	/**
	 * 构造Orders实例
	 *
	 * @param state 状态
	 */
	public Orders(State state) {
		this.state = state;
		os = new com.tangluobo.rdp4j.OrderState();
	}

	/**
	 * Process a set of orders sent by the server
	 * 
	 * @param data Packet packet containing orders
	 * @param next_packet Offset of end of this packet (start of next)
	 * @param n_orders Number of orders sent in this packet
	 * @throws com.tangluobo.rdp4j.OrderException on error
	 * @throws com.tangluobo.rdp4j.RdesktopException on error
	 */
	public void processOrders(com.tangluobo.rdp4j.Packet data, int next_packet, int n_orders) throws com.tangluobo.rdp4j.OrderException, com.tangluobo.rdp4j.RdesktopException {
		int present = 0;
		// int n_orders = 0;
		int order_flags = 0, order_type = 0;
		int size = 0, processed = 0;
		boolean delta;
		if (n_orders < 0) {
			n_orders &= 0xffff;
		}
		if (next_packet < data.getPosition() || next_packet > data.getEnd()) {
			throw new com.tangluobo.rdp4j.OrderException("Order packet length is invalid: " + next_packet);
		}
		while (processed < n_orders) {
			if (data.getPosition() >= next_packet) {
				throw new com.tangluobo.rdp4j.OrderException("Order count exceeds packet data");
			}
			order_flags = data.get8();
			if ((order_flags & RDP_ORDER_STANDARD) == 0) {
				throw new com.tangluobo.rdp4j.OrderException("Order parsing failed!");
			}
			if ((order_flags & RDP_ORDER_SECONDARY) != 0) {
				this.processSecondaryOrders(data);
			} else {
				if ((order_flags & RDP_ORDER_CHANGE) != 0) {
					os.setOrderType(data.get8());
				}
				switch (os.getOrderType()) {
				case RDP_ORDER_TRIBLT:
				case RDP_ORDER_TEXT2:
					size = 3;
					break;
				case RDP_ORDER_PATBLT:
				case RDP_ORDER_MEMBLT:
				case RDP_ORDER_LINE:
					size = 2;
					break;
				default:
					size = 1;
				}
				present = this.inPresent(data, order_flags, size);
				if ((order_flags & RDP_ORDER_BOUNDS) != 0) {
					if ((order_flags & RDP_ORDER_LASTBOUNDS) == 0) {
						this.parseBounds(data, os.getBounds());
					}
					state.getCanvas().setClip(os.getBounds());
				}
				delta = ((order_flags & RDP_ORDER_DELTA) != 0);
				switch (os.getOrderType()) {
				case RDP_ORDER_DESTBLT:
					if (JulLog.isDebugEnabled())
						JulLog.debug("DestBlt Order");
					this.processDestBlt(data, os.getDestBlt(), present, delta);
					break;
				case RDP_ORDER_PATBLT:
					if (JulLog.isDebugEnabled())
						JulLog.debug("PatBlt Order");
					this.processPatBlt(data, os.getPatBlt(), present, delta);
					break;
				case RDP_ORDER_SCREENBLT:
					if (JulLog.isDebugEnabled())
						JulLog.debug("ScreenBlt Order");
					this.processScreenBlt(data, os.getScreenBlt(), present, delta);
					break;
				case RDP_ORDER_LINE:
					if (JulLog.isDebugEnabled())
						JulLog.debug("Line Order");
					this.processLine(data, os.getLine(), present, delta);
					break;
				case RDP_ORDER_RECT:
					if (JulLog.isDebugEnabled())
						JulLog.debug("Rectangle Order");
					this.processRectangle(data, os.getRectangle(), present, delta);
					break;
				case RDP_ORDER_DESKSAVE:
					if (JulLog.isDebugEnabled())
						JulLog.debug("Desksave!");
					this.processDeskSave(data, os.getDeskSave(), present, delta);
					break;
				case RDP_ORDER_MEMBLT:
					if (JulLog.isDebugEnabled())
						JulLog.debug("MemBlt Order");
					this.processMemBlt(data, os.getMemBlt(), present, delta);
					break;
				case RDP_ORDER_TRIBLT:
					if (JulLog.isDebugEnabled())
						JulLog.debug("TriBlt Order");
					this.processTriBlt(data, os.getTriBlt(), present, delta);
					break;
				case RDP_ORDER_POLYLINE:
					if (JulLog.isDebugEnabled())
						JulLog.debug("Polyline Order");
					this.processPolyLine(data, os.getPolyLine(), present, delta);
					break;
				case RDP_ORDER_TEXT2:
					if (JulLog.isDebugEnabled())
						JulLog.debug("Text2 Order");
					this.processText2(data, os.getText2(), present, delta);
					break;
				default:
					JulLog.warn("Unimplemented Order type " + order_type);
					return;
				}
				if ((order_flags & RDP_ORDER_BOUNDS) != 0) {
					state.getCanvas().resetClip();
					if (JulLog.isDebugEnabled())
						JulLog.debug("Reset clip");
				}
			}
			processed++;
		}
		if (data.getPosition() != next_packet) {
			throw new com.tangluobo.rdp4j.OrderException("End not reached!");
		}
	}

	/**
	 * 重置Order状态
	 */
	public void resetOrderState() {
		this.os.reset();
		os.setOrderType(RDP_ORDER_PATBLT);
		return;
	}

	/**
	 * Draw a text2 order to the drawing surface
	 * 
	 * @param text2 Text2Order describing text to be drawn
	 * @param clipcx Width of clipping area
	 * @param clipcy Height of clipping area
	 * @param boxcx Width of bounding box (to draw if > 1)
	 * @param boxcy Height of bounding box (to draw if boxcx > 1)
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void drawText(Text2Order text2, int clipcx, int clipcy, int boxcx, int boxcy) throws com.tangluobo.rdp4j.RdesktopException {
		byte[] text = text2.getText();
		com.tangluobo.rdp4j.DataBlob entry = null;
		Glyph glyph = null;
		int offset = 0;
		int ptext = 0;
		int length = text2.getLength();
		int x = text2.getX();
		int y = text2.getY();
		if (boxcx > 1) {
			state.getCanvas().fillRectangle(text2.getBoxLeft(), text2.getBoxTop(), boxcx, boxcy, text2.getBackgroundColor());
		} else if (text2.getMixmode() == MIX_OPAQUE) {
			state.getCanvas().fillRectangle(text2.getClipLeft(), text2.getClipTop(), clipcx, clipcy, text2.getBackgroundColor());
		}
		/*
		 * JulLog.debug("X: " + text2.getX() + " Y: " + text2.getY() +
		 * " Left Clip: " + text2.getClipLeft() + " Top Clip: " +
		 * text2.getClipTop() + " Right Clip: " + text2.getClipRight() +
		 * " Bottom Clip: " + text2.getClipBottom() + " Left Box:
		 * " + text2.getBoxLeft() + " Top Box: " + text2.getBoxTop() + " Right
		 * Box: " + text2.getBoxRight() + " Bottom Box:
		 * " + text2.getBoxBottom() + " Foreground Color:
		 * " + text2.getForegroundColor() + " Background Color: " +
		 * text2.getBackgroundColor() + " Font: " + text2.getFont() + " Flags: "
		 * + text2.getFlags() + " Mixmode: " + text2.getMixmode() + " Unknown: "
		 * + text2.getUnknown() + " Length: " + text2.getLength());
		 */
		for (int i = 0; i < length;) {
			switch (text[ptext + i] & 0x000000ff) {
			case (0xff):
				if (i + 2 < length) {
					byte[] data = new byte[text[ptext + i + 2] & 0x000000ff];
					System.arraycopy(text, ptext, data, 0, text[ptext + i + 2] & 0x000000ff);
					com.tangluobo.rdp4j.DataBlob db = new DataBlob(text[ptext + i + 2] & 0x000000ff, data);
					state.getCache().putText(text[ptext + i + 1] & 0x000000ff, db);
				} else {
					throw new com.tangluobo.rdp4j.RdesktopException();
				}
				length -= i + 3;
				ptext = i + 3;
				i = 0;
				break;
			case (0xfe):
				entry = state.getCache().getText(text[ptext + i + 1] & 0x000000ff);
				if (entry != null) {
					if ((entry.getData()[1] == 0) && ((text2.getFlags() & TEXT2_IMPLICIT_X) == 0)) {
						if ((text2.getFlags() & 0x04) != 0) {
							y += text[ptext + i + 2] & 0x000000ff;
						} else {
							x += text[ptext + i + 2] & 0x000000ff;
						}
					}
				}
				if (i + 2 < length) {
					i += 3;
				} else {
					i += 2;
				}
				length -= i;
				ptext = i;
				i = 0;
				// break;
				byte[] data = entry.getData();
				for (int j = 0; j < entry.getSize(); j++) {
					glyph = state.getCache().getFont(text2.getFont(), data[j] & 0x000000ff);
					if ((text2.getFlags() & TEXT2_IMPLICIT_X) == 0) {
						offset = data[++j] & 0x000000ff;
						if ((offset & 0x80) != 0) {
							if ((text2.getFlags() & TEXT2_VERTICAL) != 0) {
								int var = this.twosComplement16((data[j + 1] & 0xff) | ((data[j + 2] & 0xff) << 8));
								y += var;
								j += 2;
							} else {
								int var = this.twosComplement16((data[j + 1] & 0xff) | ((data[j + 2] & 0xff) << 8));
								x += var;
								j += 2;
							}
						} else {
							if ((text2.getFlags() & TEXT2_VERTICAL) != 0) {
								y += offset;
							} else {
								x += offset;
							}
						}
					}
					if (glyph != null) {
						// if((text2.getFlags() & TEXT2_VERTICAL) != 0)
						// JulLog.info("Drawing glyph: (" + (x +
						// (short)glyph.getOffset()) + ", " + (y +
						// (short)glyph.getBaseLine()) + ")" );
						state.getCanvas().drawGlyph(text2.getMixmode(), x + (short) glyph.getOffset(), y + (short) glyph.getBaseLine(),
								glyph.getWidth(), glyph.getHeight(), glyph.getFontData(), text2.getBackgroundColor(),
								text2.getForegroundColor());
						if ((text2.getFlags() & TEXT2_IMPLICIT_X) != 0) {
							x += glyph.getWidth();
						}
					}
				}
				break;
			default:
				glyph = state.getCache().getFont(text2.getFont(), text[ptext + i] & 0x000000ff);
				if ((text2.getFlags() & TEXT2_IMPLICIT_X) == 0) {
					offset = text[ptext + (++i)] & 0x000000ff;
					if ((offset & 0x80) != 0) {
						if ((text2.getFlags() & TEXT2_VERTICAL) != 0) {
							// JulLog.info("y +=" + (text[ptext +
							// (i+1)]&0x000000ff) + " | " + ((text[ptext +
							// (i+2)]&0x000000ff) << 8));
							int var = this.twosComplement16(
									(text[ptext + i + 1] & 0x000000ff) | ((text[ptext + i + 2] & 0x000000ff) << 8));
							y += var;
							i += 2;
						} else {
							int var = this.twosComplement16(
									(text[ptext + i + 1] & 0x000000ff) | ((text[ptext + i + 2] & 0x000000ff) << 8));
							x += var;
							i += 2;
						}
					} else {
						if ((text2.getFlags() & TEXT2_VERTICAL) != 0) {
							y += offset;
						} else {
							x += offset;
						}
					}
				}
				if (glyph != null) {
					state.getCanvas().drawGlyph(text2.getMixmode(), x + (short) glyph.getOffset(), y + (short) glyph.getBaseLine(),
							glyph.getWidth(), glyph.getHeight(), glyph.getFontData(), text2.getBackgroundColor(),
							text2.getForegroundColor());
					if ((text2.getFlags() & TEXT2_IMPLICIT_X) != 0)
						x += glyph.getWidth();
				}
				i++;
				break;
			}
		}
	}

	/**
	 * 获取inPresent
	 *
	 * @param data 数据
	 * @param flags 参数
	 * @param size 大小
	 * @return 处理结果
	 */
	private int inPresent(com.tangluobo.rdp4j.Packet data, int flags, int size) {
		int present = 0;
		int bits = 0;
		int i = 0;
		if ((flags & RDP_ORDER_SMALL) != 0) {
			size--;
		}
		if ((flags & RDP_ORDER_TINY) != 0) {
			if (size < 2) {
				size = 0;
			} else {
				size -= 2;
			}
		}
		for (i = 0; i < size; i++) {
			bits = data.get8();
			present |= (bits << (i * 8));
		}
		return present;
	}

	/**
	 * Parse a description for a bounding box
	 * 
	 * @param data Packet containing order defining bounding box
	 * @param bounds BoundsOrder object in which to store description of bounds
	 * @throws com.tangluobo.rdp4j.OrderException
	 */
	private void parseBounds(com.tangluobo.rdp4j.Packet data, BoundsOrder bounds) throws com.tangluobo.rdp4j.OrderException {
		int present = 0;
		present = data.get8();
		if ((present & 1) != 0) {
			bounds.setLeft(setCoordinate(data, bounds.getLeft(), false));
		} else if ((present & 16) != 0) {
			bounds.setLeft(setCoordinate(data, bounds.getLeft(), true));
		}
		if ((present & 2) != 0) {
			bounds.setTop(setCoordinate(data, bounds.getTop(), false));
		} else if ((present & 32) != 0) {
			bounds.setTop(setCoordinate(data, bounds.getTop(), true));
		}
		if ((present & 4) != 0) {
			bounds.setRight(setCoordinate(data, bounds.getRight(), false));
		} else if ((present & 64) != 0) {
			bounds.setRight(setCoordinate(data, bounds.getRight(), true));
		}
		if ((present & 8) != 0) {
			bounds.setBottom(setCoordinate(data, bounds.getBottom(), false));
		} else if ((present & 128) != 0) {
			bounds.setBottom(setCoordinate(data, bounds.getBottom(), true));
		}
		if (data.getPosition() > data.getEnd()) {
			throw new com.tangluobo.rdp4j.OrderException("Too far!");
		}
	}

	/**
	 * Parse data defining a brush and store brush information
	 * 
	 * @param data Packet containing brush data
	 * @param brush Brush object in which to store the brush description
	 * @param present Flags defining the information available within the packet
	 */
	private void parseBrush(com.tangluobo.rdp4j.Packet data, Brush brush, int present) {
		if ((present & 0x01) != 0)
			brush.setXOrigin(data.get8());
		if ((present & 0x02) != 0)
			brush.setXOrigin(data.get8());
		if ((present & 0x04) != 0)
			brush.setStyle(data.get8());
		byte[] pat = brush.getPattern();
		if ((present & 0x08) != 0)
			pat[0] = (byte) data.get8();
		if ((present & 0x10) != 0)
			for (int i = 1; i < 8; i++)
				pat[i] = (byte) data.get8();
		brush.setPattern(pat);
	}

	/* Process a bitmap cache v2 order */
	/**
	 * Process a bitmap cache v2 order, storing a bitmap in the main cache, and
	 * the persistant cache if so required
	 * 
	 * @param data Packet containing order and bitmap data
	 * @param flags Set of flags defining mode of order
	 * @param compressed True if bitmap data is compressed
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 * @throws IOException
	 */
	private void process_bmpcache2(com.tangluobo.rdp4j.Packet data, int flags, boolean compressed) throws com.tangluobo.rdp4j.RdesktopException, IOException {
		Bitmap bitmap;
		int y;
		int cache_id, cache_idx_low, width, height, Bpp;
		int cache_idx, bufsize;
		byte[] bmpdata, bitmap_id;
		bitmap_id = new byte[8]; /* prevent compiler warning */
		cache_id = flags & ID_MASK;
		Bpp = ((flags & MODE_MASK) >> MODE_SHIFT) - 2;
		Bpp = state.getBytesPerPixel();
		if ((flags & PERSIST) != 0) {
			if (data.getEnd() - data.getPosition() < 8) {
				throw new com.tangluobo.rdp4j.RdesktopException("Bitmap cache2 persistence ID is truncated");
			}
			bitmap_id = new byte[8];
			data.copyToByteArray(bitmap_id, 0, data.getPosition(), 8);
			data.incrementPosition(8);
		}
		if ((flags & SQUARE) != 0) {
			width = data.get8(); // in_uint8(s, width);
			height = width;
		} else {
			width = data.get8(); // in_uint8(s, width);
			height = data.get8(); // in_uint8(s, height);
		}
		if (width <= 0 || height <= 0 || Bpp < 1 || Bpp > 4) {
			throw new com.tangluobo.rdp4j.RdesktopException("Invalid bitmap cache2 geometry: "
					+ width + "x" + height + ", Bpp=" + Bpp);
		}
		bufsize = data.getBigEndian16(); // in_uint16_be(s, bufsize);
		bufsize &= BUFSIZE_MASK;
		cache_idx = data.get8(); // in_uint8(s, cache_idx);
		if ((cache_idx & LONG_FORMAT) != 0) {
			cache_idx_low = data.get8(); // in_uint8(s, cache_idx_low);
			cache_idx = ((cache_idx ^ LONG_FORMAT) << 8) + cache_idx_low;
		}
		// in_uint8p(s, data, bufsize);
		if (JulLog.isDebugEnabled())
			JulLog.debug("BMPCACHE2(compr=" + compressed + ",flags=" + flags + ",cx=" + width + ",cy=" + height + ",id=" + cache_id
					+ ",idx=" + cache_idx + ",Bpp=" + Bpp + ",bs=" + bufsize + ")");
		bmpdata = new byte[width * height * Bpp];
		int[] bmpdataInt = new int[width * height];
		if (compressed) {
			if (Bpp == 1)
				bmpdataInt = Bitmap.convertImage(state, Bitmap.decompress(width, height, bufsize, data, Bpp), Bpp);
			else
				bmpdataInt = Bitmap.decompressInt(state, width, height, bufsize, data, Bpp);
			if (bmpdataInt == null) {
				if (JulLog.isDebugEnabled())
					JulLog.debug("Failed to decompress bitmap data");
				// xfree(bmpdata);
				return;
			}
			bitmap = new Bitmap(bmpdataInt, width, height, 0, 0);
		} else {
			int rowBytes = width * Bpp;
			long required = (long) rowBytes * height;
			if (required > data.getEnd() - data.getPosition()) {
				throw new com.tangluobo.rdp4j.RdesktopException("Raw bitmap cache2 data is truncated");
			}
			// 原实现把 (height-y-1)*rowBytes 当作 Packet 的绝对源偏移，
			// 实际会从订单头/其他字段读取像素。这里按行顺序读取，并翻转
			// 到RDP位图使用的自底向上布局。
			for (y = 0; y < height; y++) {
				data.copyToByteArray(bmpdata, (height - y - 1) * rowBytes, data.getPosition(), rowBytes);
				data.incrementPosition(rowBytes);
			}
			bitmap = new Bitmap(Bitmap.convertImage(state, bmpdata, Bpp), width, height, 0, 0);
		}
		// bitmap = ui_create_bitmap(width, height, bmpdata);
		if (bitmap != null) {
			state.getCache().putBitmap(cache_id, cache_idx, bitmap, 0);
			// cache_put_bitmap(cache_id, cache_idx, bitmap, 0);
			if ((flags & PERSIST) != 0)
				if (state.getOptions().getPersistentCacheBackend() == null)
					JulLog.warn("Wanted to persist bitmap but no cache backend set.");
				else
					state.getOptions().getPersistentCacheBackend().pstcache_put_bitmap(state, cache_id, cache_idx, bitmap_id, width,
							height, width * height * Bpp, bmpdata);
		} else {
			JulLog.error("process_bmpcache2: ui_create_bitmap failed");
		}
		// xfree(bmpdata);
	}

	/**
	 * Process a compressed bitmap and store in the bitmap cache
	 * 
	 * @param data Packet containing compressed bitmap
	 * @param flags 参数
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void processBitmapCache(com.tangluobo.rdp4j.Packet data, int flags) throws com.tangluobo.rdp4j.RdesktopException {
		int bufsize, pad2, row_size, final_size, size;
		int pad1;
		bufsize = pad2 = row_size = final_size = size = 0;
		int cache_id = data.get8();
		pad1 = data.get8(); // pad
		int width = data.get8();
		int height = data.get8();
		int bpp = data.get8();
		int Bpp = (bpp + 7) / 8;
		bufsize = data.getLittleEndian16(); // bufsize
		int cache_idx = data.getLittleEndian16();
		/*
		 * data.incrementPosition(2); // pad int size =
		 * data.getLittleEndian16(); data.incrementPosition(4); // row_size,
		 * final_size
		 */
		if ((flags & NO_BITMAP_COMPRESSION_HDR) != 0) {
			// The server explicitly says that the 8-byte bitmapComprHdr is
			// absent. Some old Windows 7 RDP servers use this form even
			// though the session negotiated RDP 5. Reading the header here
			// consumes the first 8 bytes of the compressed bitmap and makes
			// bitmap_decompress walk past the output buffer.
			size = bufsize;
		} else {
			if (bufsize < 8) {
				throw new com.tangluobo.rdp4j.RdesktopException(
						"Bitmap cache length is smaller than its compression header: " + bufsize);
			}
			/* Begin compressedBitmapData */
			pad2 = data.getLittleEndian16(); // in_uint16_le(s, pad2); /* pad
			// */
			data.getLittleEndian16(); // in_uint16_le(s, size); must equal bitmapLength - 8
			row_size = data.getLittleEndian16(); // in_uint16_le(s,
			// row_size);
			final_size = data.getLittleEndian16(); // in_uint16_le(s,
			// final_size);
			// bitmapLength includes bitmapComprHdr (MS-RDPEGDI 2.2.2.2.1.2.1.2).
			// Strip the header before handing the stream to bitmap_decompress.
			size = bufsize - 8;
		}
		int remaining = data.getEnd() - data.getPosition();
		if (width <= 0 || height <= 0 || Bpp < 1 || Bpp > 4
				|| size <= 0 || size > remaining) {
			throw new com.tangluobo.rdp4j.RdesktopException("Invalid bitmap cache data: "
					+ width + "x" + height + ", Bpp=" + Bpp + ", flags=0x"
					+ Integer.toHexString(flags) + ", size=" + size
					+ ", bufsize=" + bufsize + ", remaining=" + remaining);
		}
		if (JulLog.isDebugEnabled())
			JulLog.debug("BMPCACHE(cx=" + width + ",cy=" + height + ",id=" +
					cache_id + ",idx=" + cache_idx + ",bpp=" + bpp + ",size=" + size +
					",pad1=" + pad1 + ",bufsize=" + bufsize + ",pad2=" + pad2 + ",rs=" +
					row_size + ",fs=" + final_size + ",flags=0x" + Integer.toHexString(flags) + ")");
		if (Bpp == 1) {
			byte[] pixel = Bitmap.decompress(width, height, size, data, Bpp);
			if (pixel != null)
				state.getCache().putBitmap(cache_id, cache_idx,
						new Bitmap(Bitmap.convertImage(state, pixel, Bpp), width, height, 0, 0), 0);
			else
				JulLog.warn("Failed to decompress bitmap");
		} else {
			int[] pixel = Bitmap.decompressInt(state, width, height, size, data, Bpp);
			if (pixel != null)
				state.getCache().putBitmap(cache_id, cache_idx, new Bitmap(pixel, width, height, 0, 0), 0);
			else
				JulLog.warn("Failed to decompress bitmap");
		}
	}

	/**
	 * Process and store details of a colour cache
	 * 
	 * @param data Packet containing cache information
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void processColorCache(com.tangluobo.rdp4j.Packet data) throws com.tangluobo.rdp4j.RdesktopException {
		data.get8(); // cache_id
		int n_colors = data.getLittleEndian16() & 0xffff; // Number of Colors in Palette
		if (n_colors > 256 || (long) n_colors * 4 > data.getEnd() - data.getPosition()) {
			throw new com.tangluobo.rdp4j.RdesktopException("Invalid colour cache size: " + n_colors);
		}
		// The colour cache is never read back: indexed bitmaps get their palette
		// from the RDP_DATA_PDU_POINTER/processPalette path instead. Keep consuming
		// the payload so the packet position stays correct for later orders.
		byte[] palette = new byte[n_colors * 4];
		data.copyToByteArray(palette, 0, data.getPosition(), palette.length);
		data.incrementPosition(palette.length);
	}

	/**
	 * Cache an 8x8 monochrome brush sent by a Cache Brush secondary order.
	 * The brush data is stored bottom row first; the BrushHatch field of a
	 * later PatBlt order contains the cache index.
	 *
	 * @param data 数据
	 */
	private void processBrushCache(com.tangluobo.rdp4j.Packet data) throws com.tangluobo.rdp4j.RdesktopException {
		if (data.getEnd() - data.getPosition() < 6) {
			throw new com.tangluobo.rdp4j.RdesktopException("Brush cache header is truncated");
		}
		int cacheEntry = data.get8();
		int format = data.get8();
		int width = data.get8();
		int height = data.get8();
		data.get8(); // Style is reserved by MS-RDPEGDI 2.2.2.2.1.2.7.
		int length = data.get8();
		if (cacheEntry >= 64 || width <= 0 || height <= 0
				|| length > data.getEnd() - data.getPosition()) {
			throw new com.tangluobo.rdp4j.RdesktopException("Invalid brush cache entry: entry="
					+ cacheEntry + ", format=" + format + ", size=" + width + "x" + height
					+ ", bytes=" + length);
		}
		byte[] brushData = new byte[length];
		data.copyToByteArray(brushData, 0, data.getPosition(), length);
		data.incrementPosition(length);
		state.getCanvas().cacheBrush(cacheEntry, format, width, height, brushData);
	}

	/**
	 * Parse data describing a desktop save order, either saving the desktop to
	 * cache, or drawing a section to screen
	 * 
	 * @param data Packet containing desktop save order
	 * @param desksave DeskSaveOrder object in which to store order description
	 * @param present Flags defining information available within the packet
	 * @param delta True if destination coordinates are described as relative to
	 *            the source
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void processDeskSave(com.tangluobo.rdp4j.Packet data, DeskSaveOrder desksave, int present, boolean delta) throws com.tangluobo.rdp4j.RdesktopException {
		int width = 0, height = 0;
		if ((present & 0x01) != 0) {
			desksave.setOffset(data.getLittleEndian32());
		}
		if ((present & 0x02) != 0) {
			desksave.setLeft(setCoordinate(data, desksave.getLeft(), delta));
		}
		if ((present & 0x04) != 0) {
			desksave.setTop(setCoordinate(data, desksave.getTop(), delta));
		}
		if ((present & 0x08) != 0) {
			desksave.setRight(setCoordinate(data, desksave.getRight(), delta));
		}
		if ((present & 0x10) != 0) {
			desksave.setBottom(setCoordinate(data, desksave.getBottom(), delta));
		}
		if ((present & 0x20) != 0) {
			desksave.setAction(data.get8());
		}
		width = desksave.getRight() - desksave.getLeft() + 1;
		height = desksave.getBottom() - desksave.getTop() + 1;
		if (desksave.getAction() == 0) {
			int[] pixel = state.getCanvas().getImage(desksave.getLeft(), desksave.getTop(), width, height);
			state.getCache().putDesktop(desksave.getOffset(), width, height, pixel);
		} else {
			int[] pixel = state.getCache().getDesktopInt(desksave.getOffset(), width, height);
			state.getCanvas().putImage(desksave.getLeft(), desksave.getTop(), width, height, pixel);
		}
	}

	/**
	 * Process a dest blit order, and perform blit on drawing surface
	 * 
	 * @param data Packet containing description of the order
	 * @param destblt DestBltOrder object in which to store the blit description
	 * @param present Flags defining the information available in the packet
	 * @param delta True if the coordinates of the blit destination are
	 *            described as relative to the source
	 */
	private void processDestBlt(com.tangluobo.rdp4j.Packet data, DestBltOrder destblt, int present, boolean delta) {
		if ((present & 0x01) != 0)
			destblt.setX(setCoordinate(data, destblt.getX(), delta));
		if ((present & 0x02) != 0)
			destblt.setY(setCoordinate(data, destblt.getY(), delta));
		if ((present & 0x04) != 0)
			destblt.setCX(setCoordinate(data, destblt.getCX(), delta));
		if ((present & 0x08) != 0)
			destblt.setCY(setCoordinate(data, destblt.getCY(), delta));
		if ((present & 0x10) != 0)
			destblt.setOpcode(ROP2_S(data.get8()));
		// if(logger.isInfoEnabled())
		// JulLog.info("opcode="+destblt.getOpcode());
		state.getCanvas().drawDestBltOrder(destblt);
	}

	/**
	 * Process a font caching order, and store font in the cache
	 * 
	 * @param data Packet containing font cache order, with data for a series of
	 *            glyphs representing a font
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void processFontCache(com.tangluobo.rdp4j.Packet data) throws com.tangluobo.rdp4j.RdesktopException {
		Glyph glyph = null;
		int font = 0, nglyphs = 0;
		int character = 0, offset = 0, baseline = 0, width = 0, height = 0;
		int datasize = 0;
		byte[] fontdata = null;
		if (data.getEnd() - data.getPosition() < 2) {
			throw new com.tangluobo.rdp4j.RdesktopException("Font cache header is truncated");
		}
		font = data.get8();
		nglyphs = data.get8();
		for (int i = 0; i < nglyphs; i++) {
			if (data.getEnd() - data.getPosition() < 10) {
				throw new com.tangluobo.rdp4j.RdesktopException("Font glyph header is truncated");
			}
			character = data.getLittleEndian16();
			offset = data.getLittleEndian16();
			baseline = data.getLittleEndian16();
			width = data.getLittleEndian16() & 0xffff;
			height = data.getLittleEndian16() & 0xffff;
			if (width <= 0 || height <= 0) {
				throw new com.tangluobo.rdp4j.RdesktopException("Invalid glyph dimensions: " + width + "x" + height);
			}
			long calculatedSize = ((long) height * ((width + 7L) / 8) + 3) & ~3L;
			if (calculatedSize > MAX_GLYPH_BYTES || calculatedSize > data.getEnd() - data.getPosition()) {
				throw new com.tangluobo.rdp4j.RdesktopException("Glyph data is invalid: " + calculatedSize + " bytes");
			}
			datasize = (int) calculatedSize;
			fontdata = new byte[datasize];
			data.copyToByteArray(fontdata, 0, data.getPosition(), datasize);
			data.incrementPosition(datasize);
			glyph = new Glyph(font, character, offset, baseline, width, height, fontdata);
			state.getCache().putFont(glyph);
		}
	}

	/**
	 * Parse data describing a line order, and draw line on drawing surface
	 * 
	 * @param data Packet containing line order data
	 * @param line LineOrder object describing the line drawing operation
	 * @param present Flags defining the information available within the packet
	 * @param delta True if the coordinates of the end of the line are defined
	 *            as relative to the start
	 */
	private void processLine(com.tangluobo.rdp4j.Packet data, LineOrder line, int present, boolean delta) {
		if ((present & 0x01) != 0)
			line.setMixmode(data.getLittleEndian16());
		if ((present & 0x02) != 0)
			line.setStartX(setCoordinate(data, line.getStartX(), delta));
		if ((present & 0x04) != 0)
			line.setStartY(setCoordinate(data, line.getStartY(), delta));
		if ((present & 0x08) != 0)
			line.setEndX(setCoordinate(data, line.getEndX(), delta));
		if ((present & 0x10) != 0)
			line.setEndY(setCoordinate(data, line.getEndY(), delta));
		if ((present & 0x20) != 0)
			line.setBackgroundColor(setColor(data));
		if ((present & 0x40) != 0)
			line.setOpcode(data.get8());
		parsePen(data, line.getPen(), present >> 7);
		// if(logger.isInfoEnabled()) JulLog.info("Line from
		// ("+line.getStartX()+","+line.getStartY()+") to
		// ("+line.getEndX()+","+line.getEndY()+")");
		if (line.getOpcode() < 0x01 || line.getOpcode() > 0x10) {
			JulLog.warn("bad ROP2 0x" + line.getOpcode());
			return;
		}
		// now draw the line
		state.getCanvas().drawLineOrder(line);
	}

	/**
	 * Process data describing a memory blit, and perform blit on drawing
	 * surface
	 * 
	 * @param data Packet containing mem blit order
	 * @param memblt MemBltOrder object in which to store description of blit
	 * @param present Flags defining information available in packet
	 * @param delta True if destination coordinates are described as relative to
	 *            the source
	 */
	private void processMemBlt(com.tangluobo.rdp4j.Packet data, MemBltOrder memblt, int present, boolean delta) {
		if ((present & 0x01) != 0) {
			memblt.setCacheID(data.get8());
			memblt.setColorTable(data.get8());
		}
		if ((present & 0x02) != 0)
			memblt.setX(setCoordinate(data, memblt.getX(), delta));
		if ((present & 0x04) != 0)
			memblt.setY(setCoordinate(data, memblt.getY(), delta));
		if ((present & 0x08) != 0)
			memblt.setCX(setCoordinate(data, memblt.getCX(), delta));
		if ((present & 0x10) != 0)
			memblt.setCY(setCoordinate(data, memblt.getCY(), delta));
		if ((present & 0x20) != 0)
			memblt.setOpcode(ROP2_S(data.get8()));
		if ((present & 0x40) != 0)
			memblt.setSrcX(setCoordinate(data, memblt.getSrcX(), delta));
		if ((present & 0x80) != 0)
			memblt.setSrcY(setCoordinate(data, memblt.getSrcY(), delta));
		if ((present & 0x0100) != 0)
			memblt.setCacheIDX(data.getLittleEndian16());
		// if(logger.isInfoEnabled()) JulLog.info("Memblt
		// opcode="+memblt.getOpcode());
		state.getCanvas().drawMemBltOrder(memblt);
	}

	/**
	 * Parse data describing a pattern blit, and perform blit on drawing surface
	 * 
	 * @param data Packet containing blit data
	 * @param patblt PatBltOrder object in which to store the blit description
	 * @param present Flags defining the information available within the packet
	 * @param delta True if the coordinates of the blit destination are
	 *            described as relative to the source
	 */
	private void processPatBlt(com.tangluobo.rdp4j.Packet data, PatBltOrder patblt, int present, boolean delta) {
		if ((present & 0x01) != 0)
			patblt.setX(setCoordinate(data, patblt.getX(), delta));
		if ((present & 0x02) != 0)
			patblt.setY(setCoordinate(data, patblt.getY(), delta));
		if ((present & 0x04) != 0)
			patblt.setCX(setCoordinate(data, patblt.getCX(), delta));
		if ((present & 0x08) != 0)
			patblt.setCY(setCoordinate(data, patblt.getCY(), delta));
		if ((present & 0x10) != 0)
			patblt.setOpcode(ROP2_P(data.get8()));
		if ((present & 0x20) != 0)
			patblt.setBackgroundColor(setColor(data));
		if ((present & 0x40) != 0)
			patblt.setForegroundColor(setColor(data));
		parseBrush(data, patblt.getBrush(), present >> 7);
		// if(logger.isInfoEnabled()) JulLog.info("opcode="+patblt.getOpcode());
		state.getCanvas().drawPatBltOrder(patblt);
	}

	/**
	 * Parse data describing a multi-line order, and draw to registered surface
	 * 
	 * @param data Packet containing polyline order
	 * @param polyline PolyLineOrder object in which to store order description
	 * @param present Flags defining information available in packet
	 * @param delta True if each set of coordinates is described relative to
	 *            previous set
	 */
	private void processPolyLine(com.tangluobo.rdp4j.Packet data, PolyLineOrder polyline, int present, boolean delta) {
		if ((present & 0x01) != 0)
			polyline.setX(setCoordinate(data, polyline.getX(), delta));
		if ((present & 0x02) != 0)
			polyline.setY(setCoordinate(data, polyline.getY(), delta));
		if ((present & 0x04) != 0)
			polyline.setOpcode(data.get8());
		if ((present & 0x10) != 0)
			polyline.setForegroundColor(setColor(data));
		if ((present & 0x20) != 0)
			polyline.setLines(data.get8());
		if ((present & 0x40) != 0) {
			int datasize = data.get8();
			polyline.setDataSize(datasize);
			byte[] databytes = new byte[datasize];
			for (int i = 0; i < datasize; i++)
				databytes[i] = (byte) data.get8();
			polyline.setData(databytes);
		}
		// JulLog.info("polyline delta="+delta);
		// if(logger.isInfoEnabled()) JulLog.info("Line from
		// ("+line.getStartX()+","+line.getStartY()+") to
		// ("+line.getEndX()+","+line.getEndY()+")");
		// now draw the line
		state.getCanvas().drawPolyLineOrder(polyline);
	}

	/**
	 * Process a raw bitmap and store it in the bitmap cache
	 * 
	 * @param data Packet containing raw bitmap data
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void processRawBitmapCache(com.tangluobo.rdp4j.Packet data) throws com.tangluobo.rdp4j.RdesktopException {
		int cache_id = data.get8();
		data.incrementPosition(1); // pad
		int width = data.get8();
		int height = data.get8();
		int bpp = data.get8();
		int Bpp = (bpp + 7) / 8;
		int bufsize = data.getLittleEndian16();
		int cache_idx = data.getLittleEndian16();
		int pdata = data.getPosition();
		data.incrementPosition(bufsize);
		byte[] inverted = new byte[width * height * Bpp];
		int pinverted = (height - 1) * (width * Bpp);
		for (int y = 0; y < height; y++) {
			data.copyToByteArray(inverted, pinverted, pdata, width * Bpp);
			// data.copyToByteArray(inverted, (height - y - 1) * (width * Bpp),
			// y * (width * Bpp), width*Bpp);
			pinverted -= width * Bpp;
			pdata += width * Bpp;
		}
		state.getCache().putBitmap(cache_id, cache_idx, new Bitmap(Bitmap.convertImage(state, inverted, Bpp), width, height, 0, 0),
				0);
	}

	/**
	 * Parse data describing a rectangle order, and draw the rectangle to the
	 * drawing surface
	 * 
	 * @param data Packet containing rectangle order
	 * @param rect RectangleOrder object in which to store order description
	 * @param present Flags defining information available in packet
	 * @param delta True if the rectangle is described as (x,y,width,height), as
	 *            opposed to (x1,y1,x2,y2)
	 */
	private void processRectangle(com.tangluobo.rdp4j.Packet data, RectangleOrder rect, int present, boolean delta) {
		if ((present & 0x01) != 0)
			rect.setX(setCoordinate(data, rect.getX(), delta));
		if ((present & 0x02) != 0)
			rect.setY(setCoordinate(data, rect.getY(), delta));
		if ((present & 0x04) != 0)
			rect.setCX(setCoordinate(data, rect.getCX(), delta));
		if ((present & 0x08) != 0)
			rect.setCY(setCoordinate(data, rect.getCY(), delta));
		if ((present & 0x10) != 0)
			this.rect_colour = (this.rect_colour & 0xffffff00) | data.get8(); // rect.setColor(setColor(data));
		if ((present & 0x20) != 0)
			this.rect_colour = (this.rect_colour & 0xffff00ff) | (data.get8() << 8); // rect.setColor(setColor(data));
		if ((present & 0x40) != 0)
			this.rect_colour = (this.rect_colour & 0xff00ffff) | (data.get8() << 16);
		rect.setColor(this.rect_colour);
		state.getCanvas().drawRectangleOrder(rect);
	}

	/**
	 * Parse data describing a screen blit, and perform blit on drawing surface
	 * 
	 * @param data Packet containing blit data
	 * @param screenblt ScreenBltOrder object in which to store blit description
	 * @param present Flags defining the information available within the packet
	 * @param delta True if the coordinates of the blit destination are
	 *            described as relative to the source
	 */
	private void processScreenBlt(com.tangluobo.rdp4j.Packet data, ScreenBltOrder screenblt, int present, boolean delta) {
		if ((present & 0x01) != 0)
			screenblt.setX(setCoordinate(data, screenblt.getX(), delta));
		if ((present & 0x02) != 0)
			screenblt.setY(setCoordinate(data, screenblt.getY(), delta));
		if ((present & 0x04) != 0)
			screenblt.setCX(setCoordinate(data, screenblt.getCX(), delta));
		if ((present & 0x08) != 0)
			screenblt.setCY(setCoordinate(data, screenblt.getCY(), delta));
		if ((present & 0x10) != 0)
			screenblt.setOpcode(ROP2_S(data.get8()));
		if ((present & 0x20) != 0)
			screenblt.setSrcX(setCoordinate(data, screenblt.getSrcX(), delta));
		if ((present & 0x40) != 0)
			screenblt.setSrcY(setCoordinate(data, screenblt.getSrcY(), delta));
		// if(logger.isInfoEnabled())
		// JulLog.info("opcode="+screenblt.getOpcode());
		state.getCanvas().drawScreenBltOrder(screenblt);
	}

	/**
	 * Handle secondary, or caching, orders
	 * 
	 * @param data Packet containing secondary order
	 * @throws com.tangluobo.rdp4j.OrderException
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void processSecondaryOrders(com.tangluobo.rdp4j.Packet data) throws OrderException, com.tangluobo.rdp4j.RdesktopException {
		int length = 0;
		int type = 0;
		int flags = 0;
		int next_order = 0;
		if (data.getEnd() - data.getPosition() < 5) {
			throw new OrderException("Secondary order header is truncated");
		}
		length = data.getLittleEndian16() & 0xffff;
		flags = data.getLittleEndian16();
		type = data.get8();
		long calculatedNext = (long) data.getPosition() + length + 7;
		if (calculatedNext > data.getEnd()) {
			throw new OrderException("Secondary order length exceeds packet: " + length);
		}
		next_order = (int) calculatedNext;
		switch (type) {
		case RDP_ORDER_RAW_BMPCACHE:
			if (JulLog.isDebugEnabled())
				JulLog.debug("Raw BitmapCache Order");
			this.processRawBitmapCache(data);
			break;
		case RDP_ORDER_COLCACHE:
			if (JulLog.isDebugEnabled())
				JulLog.debug("Colorcache Order");
			this.processColorCache(data);
			break;
		case RDP_ORDER_BMPCACHE:
			if (JulLog.isDebugEnabled())
				JulLog.debug("Bitmapcache Order");
			this.processBitmapCache(data, flags);
			break;
		case RDP_ORDER_FONTCACHE:
			if (JulLog.isDebugEnabled())
				JulLog.debug("Fontcache Order");
			this.processFontCache(data);
			break;
		case RDP_ORDER_RAW_BMPCACHE2:
			try {
				this.process_bmpcache2(data, flags, false);
			} catch (IOException e) {
				throw new com.tangluobo.rdp4j.RdesktopException(e.getMessage());
			} /* uncompressed */
			break;
		case RDP_ORDER_BMPCACHE2:
			try {
				this.process_bmpcache2(data, flags, true);
			} catch (IOException e) {
				throw new com.tangluobo.rdp4j.RdesktopException(e.getMessage());
			} /* compressed */
			break;
		case RDP_ORDER_BRUSHCACHE:
			this.processBrushCache(data);
			break;
		default:
			JulLog.warn("Unimplemented 2ry Order type " + type);
		}
		data.setPosition(next_order);
	}

	/**
	 * Process a text2 order and output to drawing surface
	 * 
	 * @param data Packet containing text2 order
	 * @param text2 Text2Order object in which to store order description
	 * @param present Flags defining information available in packet
	 * @param delta Unused
	 * @throws com.tangluobo.rdp4j.RdesktopException
	 */
	private void processText2(com.tangluobo.rdp4j.Packet data, Text2Order text2, int present, boolean delta) throws RdesktopException {
		if ((present & 0x000001) != 0) {
			text2.setFont(data.get8());
		}
		if ((present & 0x000002) != 0) {
			text2.setFlags(data.get8());
		}
		if ((present & 0x000004) != 0) {
			text2.setOpcode(data.get8()); // setUnknown(data.get8());
		}
		if ((present & 0x000008) != 0) {
			text2.setMixmode(data.get8());
		}
		if ((present & 0x000010) != 0) {
			text2.setForegroundColor(setColor(data));
		}
		if ((present & 0x000020) != 0) {
			text2.setBackgroundColor(setColor(data));
		}
		if ((present & 0x000040) != 0) {
			text2.setClipLeft(data.getLittleEndian16());
		}
		if ((present & 0x000080) != 0) {
			text2.setClipTop(data.getLittleEndian16());
		}
		if ((present & 0x000100) != 0) {
			text2.setClipRight(data.getLittleEndian16());
		}
		if ((present & 0x000200) != 0) {
			text2.setClipBottom(data.getLittleEndian16());
		}
		if ((present & 0x000400) != 0) {
			text2.setBoxLeft(data.getLittleEndian16());
		}
		if ((present & 0x000800) != 0) {
			text2.setBoxTop(data.getLittleEndian16());
		}
		if ((present & 0x001000) != 0) {
			text2.setBoxRight(data.getLittleEndian16());
		}
		if ((present & 0x002000) != 0) {
			text2.setBoxBottom(data.getLittleEndian16());
		}
		/*
		 * Unknown members, seen when connecting to a session that was
		 * disconnected with mstsc and with wintach's spreadsheet test.
		 */
		if ((present & 0x004000) != 0)
			data.incrementPosition(1);
		if ((present & 0x008000) != 0)
			data.incrementPosition(1);
		if ((present & 0x010000) != 0) {
			data.incrementPosition(1); /* guessing the length here */
			JulLog.warn("Unknown order state member (0x010000) in text2 order.\n");
		}
		if ((present & 0x020000) != 0)
			data.incrementPosition(4);
		if ((present & 0x040000) != 0)
			data.incrementPosition(4);
		if ((present & 0x080000) != 0) {
			text2.setX(data.getLittleEndian16());
		}
		if ((present & 0x100000) != 0) {
			text2.setY(data.getLittleEndian16());
		}
		if ((present & 0x200000) != 0) {
			text2.setLength(data.get8());
			byte[] text = new byte[text2.getLength()];
			data.copyToByteArray(text, 0, data.getPosition(), text.length);
			data.incrementPosition(text.length);
			text2.setText(text);
			/*
			 * if(logger.isInfoEnabled()) JulLog.info("X: " + text2.getX() + "
			 * Y: " + text2.getY() + " Left Clip: " + text2.getClipLeft() + "
			 * Top Clip: " + text2.getClipTop() + " Right Clip: " +
			 * text2.getClipRight() + " Bottom Clip: " + text2.getClipBottom() +
			 * " Left Box: " + text2.getBoxLeft() + " Top Box: " +
			 * text2.getBoxTop() + " Right Box: " + text2.getBoxRight() + "
			 * Bottom Box: " + text2.getBoxBottom() + " Foreground Color: " +
			 * text2.getForegroundColor() + " Background Color: " +
			 * text2.getBackgroundColor() + " Font: " + text2.getFont() + "
			 * Flags: " + text2.getFlags() + " Mixmode:
			 * " + text2.getMixmode() + " Unknown: " + text2.getUnknown() + "
			 * Length: " + text2.getLength());
			 */
		}
		this.drawText(text2, text2.getClipRight() - text2.getClipLeft(), text2.getClipBottom() - text2.getClipTop(),
				text2.getBoxRight() - text2.getBoxLeft(), text2.getBoxBottom() - text2.getBoxTop());
	}

	/**
	 * Parse data describing a tri blit order, and perform blit on drawing
	 * surface
	 * 
	 * @param data Packet containing tri blit order
	 * @param triblt TriBltOrder object in which to store blit description
	 * @param present Flags defining information available in packet
	 * @param delta True if destination coordinates are described as relative to
	 *            the source
	 */
	private void processTriBlt(com.tangluobo.rdp4j.Packet data, TriBltOrder triblt, int present, boolean delta) {
		if ((present & 0x01) != 0) {
			triblt.setCacheID(data.get8());
			triblt.setColorTable(data.get8());
		}
		if ((present & 0x02) != 0)
			triblt.setX(setCoordinate(data, triblt.getX(), delta));
		if ((present & 0x04) != 0)
			triblt.setY(setCoordinate(data, triblt.getY(), delta));
		if ((present & 0x08) != 0)
			triblt.setCX(setCoordinate(data, triblt.getCX(), delta));
		if ((present & 0x10) != 0)
			triblt.setCY(setCoordinate(data, triblt.getCY(), delta));
		if ((present & 0x20) != 0)
			triblt.setOpcode(ROP2_S(data.get8()));
		if ((present & 0x40) != 0)
			triblt.setSrcX(setCoordinate(data, triblt.getSrcX(), delta));
		if ((present & 0x80) != 0)
			triblt.setSrcY(setCoordinate(data, triblt.getSrcY(), delta));
		if ((present & 0x0100) != 0)
			triblt.setBackgroundColor(setColor(data));
		if ((present & 0x0200) != 0)
			triblt.setForegroundColor(setColor(data));
		parseBrush(data, triblt.getBrush(), present >> 10);
		if ((present & 0x8000) != 0)
			triblt.setCacheIDX(data.getLittleEndian16());
		if ((present & 0x10000) != 0)
			triblt.setUnknown(data.getLittleEndian16());
		state.getCanvas().drawTriBltOrder(triblt);
	}

	/**
	 * 获取ROP2P
	 *
	 * @param rop3 参数
	 * @return 处理结果
	 */
	private int ROP2_P(int rop3) {
		return ((rop3 & 0x3) | ((rop3 & 0x30) >> 2));
	}

	/**
	 * 获取ROP2S
	 *
	 * @param rop3 参数
	 * @return 处理结果
	 */
	private int ROP2_S(int rop3) {
		return (rop3 & 0x0f);
	}

	/**
	 * Interpret an integer as a 16-bit two's complement number, based on its
	 * binary representation
	 * 
	 * @param val Integer interpretation of binary number
	 * @return 16-bit two's complement value of input
	 */
	private int twosComplement16(int val) {
		return ((val & 0x8000) != 0) ? -((~val & 0xFFFF) + 1) : val;
	}

	/**
	 * Parse a pen definition
	 * 
	 * @param data Packet containing pen description at current read position
	 * @param pen Pen object in which to store pen description
	 * @param present Flags defining information available within packet
	 * @return True if successful
	 */
	private static boolean parsePen(com.tangluobo.rdp4j.Packet data, Pen pen, int present) {
		if ((present & 0x01) != 0)
			pen.setStyle(data.get8());
		if ((present & 0x02) != 0)
			pen.setWidth(data.get8());
		if ((present & 0x04) != 0)
			pen.setColor(setColor(data));
		return true; // return s_check(s);
	}

	/**
	 * Read a colour value from a packet
	 * 
	 * @param data Packet containing colour value at current read position
	 * @return Integer colour value read from packet
	 */
	private static int setColor(com.tangluobo.rdp4j.Packet data) {
		int color = 0;
		int i = 0;
		i = data.get8(); // in_uint8(s, i);
		color = i; // *colour = i;
		i = data.get8(); // in_uint8(s, i);
		color |= i << 8; // *colour |= i << 8;
		i = data.get8(); // in_uint8(s, i);
		color |= i << 16; // *colour |= i << 16;
		// color = data.get8();
		// data.incrementPosition(2);
		return color;
	}

	/**
	 * Retrieve a coordinate from a packet and return as an absolute integer
	 * coordinate
	 * 
	 * @param data Packet containing coordinate at current read position
	 * @param coordinate Offset coordinate
	 * @param delta True if coordinate being read should be taken as relative to
	 *            offset coordinate, false if absolute
	 * @return Integer value of coordinate stored in packet, in absolute form
	 */
	private static int setCoordinate(Packet data, int coordinate, boolean delta) {
		byte change = 0;
		if (delta) {
			change = (byte) data.get8();
			coordinate += change;
			return coordinate;
		} else {
			coordinate = data.getLittleEndian16();
			return coordinate;
		}
	}
}

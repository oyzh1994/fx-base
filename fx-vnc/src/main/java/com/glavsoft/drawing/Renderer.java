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
// import com.glavsoft.rfb.encoding.decoder.FramebufferUpdateRectangle;
// import com.glavsoft.transport.Transport;
//
// import java.util.Arrays;
// import java.util.concurrent.locks.ReentrantLock;
//
// /**
//  * Render bitmap data
//  *
//  * @author dime @ tightvnc.com
//  */
// public abstract class Renderer {
//     protected final ReentrantLock lock = new ReentrantLock();
//
//     /**
//      * 执行drawJpeg图片处理
//      *
//      * @param bytes 字节数组
//      * @param offset 偏移量
//      * @param jpegBufferLength jpeg缓冲区长度
//      * @param rect 参数
//      */
//     public abstract void drawJpegImage(byte[] bytes, int offset,
//                                        int jpegBufferLength, FramebufferUpdateRectangle rect);
//
//     protected int width;
//     protected int height;
//     protected int[] pixels;
//     protected SoftCursor cursor;
//     protected ColorDecoder colorDecoder;
//
//     /**
//      * 初始化
//      *
//      * @param width 宽度
//      * @param height 高度
//      * @param pixelFormat pixel格式
//      */
//     protected void init(int width, int height, PixelFormat pixelFormat) {
//         this.width = width;
//         this.height = height;
//         initColorDecoder(pixelFormat);
//         pixels = new int[width * height];
//         Arrays.fill(pixels, 0);
//     }
//
//     /**
//      * 初始化颜色Decoder
//      *
//      * @param pixelFormat pixel格式
//      */
//     public void initColorDecoder(PixelFormat pixelFormat) {
//         lock.lock();
//         colorDecoder = new ColorDecoder(pixelFormat);
//         lock.unlock();
//     }
//
//     /**
//      * Draw byte array bitmap data
//      *
//      * @param bytes  bitmap data
//      * @param x      bitmap x position
//      * @param y      bitmap y position
//      * @param width  bitmap width
//      * @param height bitmap height
//      */
//     public void drawBytes(byte[] bytes, int x, int y, int width, int height) {
//         int i = 0;
//         lock.lock();
//         for (int ly = y; ly < y + height; ++ly) {
//             int end = ly * this.width + x + width;
//             for (int pixelsOffset = ly * this.width + x; pixelsOffset < end; ++pixelsOffset) {
//                 pixels[pixelsOffset] = getPixelColor(bytes, i);
//                 i += colorDecoder.bytesPerPixel;
//             }
//         }
//         lock.unlock();
//     }
//
//     /**
//      * Draw byte array bitmap data (for ZRLE)
//      *
//      * @param bytes 字节数组
//      * @param offset 偏移量
//      * @param x 参数
//      * @param y 参数
//      * @param width 宽度
//      * @param height 高度
//      */
//     public int drawCompactBytes(byte[] bytes, int offset, int x, int y, int width, int height) {
//         int i = offset;
//         lock.lock();
//         for (int ly = y; ly < y + height; ++ly) {
//             int end = ly * this.width + x + width;
//             for (int pixelsOffset = ly * this.width + x; pixelsOffset < end; ++pixelsOffset) {
//                 pixels[pixelsOffset] = getCompactPixelColor(bytes, i);
//                 i += colorDecoder.bytesPerCPixel;
//             }
//         }
//         lock.unlock();
//         return i - offset;
//     }
//
//     /**
//      * Draw int (colors) array bitmap data (for ZRLE)
//      *
//      * @param colors 参数
//      * @param x 参数
//      * @param y 参数
//      * @param width 宽度
//      * @param height 高度
//      */
//     public void drawColoredBitmap(int[] colors, int x, int y, int width, int height) {
//         int i = 0;
//         lock.lock();
//         for (int ly = y; ly < y + height; ++ly) {
//             int end = ly * this.width + x + width;
//             for (int pixelsOffset = ly * this.width + x; pixelsOffset < end; ++pixelsOffset) {
//                 pixels[pixelsOffset] = colors[i++];
//             }
//         }
//         lock.unlock();
//     }
//
//     /**
//      * Draw byte array bitmap data (for Tight)
//      *
//      * @param bytes 字节数组
//      * @param offset 偏移量
//      * @param x 参数
//      * @param y 参数
//      * @param width 宽度
//      * @param height 高度
//      */
//     public int drawTightBytes(byte[] bytes, int offset, int x, int y, int width, int height) {
//         int i = offset;
//         lock.lock();
//         for (int ly = y; ly < y + height; ++ly) {
//             int end = ly * this.width + x + width;
//             for (int pixelsOffset = ly * this.width + x; pixelsOffset < end; ++pixelsOffset) {
//                 pixels[pixelsOffset] = colorDecoder.getTightColor(bytes, i);
//                 i += colorDecoder.bytesPerPixelTight;
//             }
//         }
//         lock.unlock();
//         return i - offset;
//     }
//
//     /**
//      * Draw byte array bitmap data (from array with plain RGB color components. Assumed: rrrrrrrr gggggggg bbbbbbbb)
//      *
//      * @param bytes 字节数组
//      * @param x 参数
//      * @param y 参数
//      * @param width 宽度
//      */
//     public void drawUncaliberedRGBLine(byte[] bytes, int x, int y, int width) {
//         int end = y * this.width + x + width;
//         lock.lock();
//         for (int i = 3, pixelsOffset = y * this.width + x; pixelsOffset < end; ++pixelsOffset) {
//             pixels[pixelsOffset] = 0xFF000000 |
//                     (0xff & 255 * (colorDecoder.redMax & bytes[i++]) / colorDecoder.redMax) << 16 |
//                             (0xff & 255 * (colorDecoder.greenMax & bytes[i++]) / colorDecoder.greenMax) << 8 |
//                             0xff & 255 * (colorDecoder.blueMax & bytes[i++]) / colorDecoder.blueMax;
//         }
//         lock.unlock();
//     }
//
//     /**
//      * Draw paletted byte array bitmap data
//      *
//      * @param buffer  bitmap data
//      * @param rect    bitmap location and dimensions
//      * @param palette colour palette
//      * @param paletteSize number of colors in palette
//      */
//     public void drawBytesWithPalette(byte[] buffer, FramebufferUpdateRectangle rect, int[] palette, int paletteSize) {
//         lock.lock();
//         // 2 colors
//         if (2 == paletteSize) {
//             int dx, dy, n;
//             int i = rect.y * this.width + rect.x;
//             int rowBytes = (rect.width + 7) / 8;
//             byte b;
//
//             for (dy = 0; dy < rect.height; dy++) {
//                 for (dx = 0; dx < rect.width / 8; dx++) {
//                     b = buffer[dy * rowBytes + dx];
//                     for (n = 7; n >= 0; n--) {
//                         pixels[i++] = palette[b >> n & 1];
//                     }
//                 }
//                 for (n = 7; n >= 8 - rect.width % 8; n--) {
//                     pixels[i++] = palette[buffer[dy * rowBytes + dx] >> n & 1];
//                 }
//                 i += this.width - rect.width;
//             }
//         } else {
//             // 3..255 colors (assuming bytesPixel == 4).
//             int i = 0;
//             for (int ly = rect.y; ly < rect.y + rect.height; ++ly) {
//                 for (int lx = rect.x; lx < rect.x + rect.width; ++lx) {
//                     int pixelsOffset = ly * this.width + lx;
//                     pixels[pixelsOffset] = palette[buffer[i++] & 0xFF];
//                 }
//             }
//         }
//         lock.unlock();
//     }
//
//     /**
//      * Copy rectangle region from one position to another. Regions may be overlapped.
//      *
//      * @param srcX    source rectangle x position
//      * @param srcY    source rectangle y position
//      * @param dstRect destination rectangle
//      */
//     public void copyRect(int srcX, int srcY, FramebufferUpdateRectangle dstRect) {
//         int startSrcY, endSrcY, dstY, deltaY;
//         if (srcY > dstRect.y) {
//             startSrcY = srcY;
//             endSrcY = srcY + dstRect.height;
//             dstY = dstRect.y;
//             deltaY = +1;
//         } else {
//             startSrcY = srcY + dstRect.height - 1;
//             endSrcY = srcY - 1;
//             dstY = dstRect.y + dstRect.height - 1;
//             deltaY = -1;
//         }
//         lock.lock();
//         for (int y = startSrcY; y != endSrcY; y += deltaY) {
//             System.arraycopy(pixels, y * width + srcX,
//                     pixels, dstY * width + dstRect.x, dstRect.width);
//             dstY += deltaY;
//         }
//         lock.unlock();
//     }
//
//     /**
//      * Fill rectangle region with specified colour
//      *
//      * @param color colour to fill with
//      * @param rect  rectangle region positions and dimensions
//      */
//     public void fillRect(int color, FramebufferUpdateRectangle rect) {
//         fillRect(color, rect.x, rect.y, rect.width, rect.height);
//     }
//
//     /**
//      * Fill rectangle region with specified colour
//      *
//      * @param color  colour to fill with
//      * @param x      rectangle x position
//      * @param y      rectangle y position
//      * @param width  rectangle width
//      * @param height rectangle height
//      */
//     public void fillRect(int color, int x, int y, int width, int height) {
//         lock.lock();
//         int sy = y * this.width + x;
//         int ey = sy + height * this.width;
//         for (int i = sy; i < ey; i += this.width) {
//             Arrays.fill(pixels, i, i + width, color);
//         }
//         lock.unlock();
//     }
//
//     /**
//      * Reads color bytes (PIXEL) from transport, returns int combined RGB
//      * value consisting of the red component in bits 16-23, the green component
//      * in bits 8-15, and the blue component in bits 0-7. May be used directly for
//      * creation awt.Color object
//      *
//      * @param transport 参数
//      */
//     public int readPixelColor(Transport transport) throws TransportException {
//         return colorDecoder.readColor(transport);
//     }
//
//     /**
//      * 读取TightPixel颜色
//      *
//      * @param transport 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public int readTightPixelColor(Transport transport) throws TransportException {
//         return colorDecoder.readTightColor(transport);
//     }
//
//     /**
//      * 获取颜色Decoder
//      *
//      * @return 获取到的颜色Decoder
//      */
//     public ColorDecoder getColorDecoder() {
//         return colorDecoder;
//     }
//
//     /**
//      * 获取CompactPixel颜色
//      *
//      * @param bytes 字节数组
//      * @param offset 偏移量
//      * @return 获取到的CompactPixel颜色
//      */
//     public int getCompactPixelColor(byte[] bytes, int offset) {
//         return colorDecoder.getCompactColor(bytes, offset);
//     }
//
//     /**
//      * 获取Pixel颜色
//      *
//      * @param bytes 字节数组
//      * @param offset 偏移量
//      * @return 获取到的Pixel颜色
//      */
//     public int getPixelColor(byte[] bytes, int offset) {
//         return colorDecoder.getColor(bytes, offset);
//     }
//
//     /**
//      * 获取字节数组PerPixel
//      *
//      * @return 获取到的字节数组PerPixel
//      */
//     public int getBytesPerPixel() {
//         return colorDecoder.bytesPerPixel;
//     }
//
//     /**
//      * 获取字节数组PerCPixel
//      *
//      * @return 获取到的字节数组PerCPixel
//      */
//     public int getBytesPerCPixel() {
//         return colorDecoder.bytesPerCPixel;
//     }
//
//     /**
//      * 获取字节数组PerPixelTight
//      *
//      * @return 获取到的字节数组PerPixelTight
//      */
//     public int getBytesPerPixelTight() {
//         return colorDecoder.bytesPerPixelTight;
//     }
//
//     /**
//      * 执行fill颜色Bitmap颜色处理
//      *
//      * @param bitmapData bitmap数据
//      * @param decodedOffset decoded偏移量
//      * @param rlength 参数
//      * @param color 颜色
//      */
//     public void fillColorBitmapWithColor(int[] bitmapData, int decodedOffset, int rlength, int color) {
//         while (rlength-- > 0) {
//             bitmapData[decodedOffset++] = color;
//         }
//     }
//
//     /**
//      * Width of rendered image
//      *
//      * @return width
//      */
//     public int getWidth() {
//         return width;
//     }
//
//     /**
//      * Height of rendered image
//      *
//      * @return height
//      */
//     public int getHeight() {
//         return height;
//     }
//
//     /**
//      * Read and decode cursor image
//      *
//      * @param rect new cursor hot point position and cursor dimensions
//      * @param cursorPixels cursorPixels
//      * @throws TransportException
//      */
//     public void createCursor(int[] cursorPixels, FramebufferUpdateRectangle rect)
//             throws TransportException {
//         synchronized (cursor.getLock()) {
//             cursor.createCursor(cursorPixels, rect.x, rect.y, rect.width, rect.height);
//         }
//     }
//
//     /**
//      * Read and decode new cursor position
//      *
//      * @param rect cursor position
//      */
//     public void decodeCursorPosition(FramebufferUpdateRectangle rect) {
//         synchronized (cursor.getLock()) {
//             cursor.updatePosition(rect.x, rect.y);
//         }
//     }
//
// }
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
// package cn.oyzh.fx.vnc;
//
// import cn.oyzh.common.object.Destroyable;
// import cn.oyzh.fx.plus.node.NodeDestroyUtil;
// import cn.oyzh.fx.plus.util.FXUtil;
// import com.glavsoft.drawing.Renderer;
// import com.glavsoft.rfb.encoding.PixelFormat;
// import com.glavsoft.rfb.encoding.decoder.FramebufferUpdateRectangle;
// import com.glavsoft.transport.Transport;
// import javafx.scene.image.PixelBuffer;
// import javafx.scene.image.WritableImage;
//
// import java.io.ByteArrayInputStream;
// import java.nio.IntBuffer;
//
// /**
//  * 渲染器的 JavaFX 实现。
//  * 使用包装同一 int[] 像素数组的 PixelBuffer&lt;IntBuffer&gt;，
//  * 以零拷贝方式渲染到 JavaFX 的 WritableImage。
//  *
//  * @author oyzh
//  * @since 2026-07-18
//  */
// public class VncRendererImpl extends Renderer implements Destroyable {
//
//     /** 离屏帧缓冲图像 */
//     private final WritableImage offscreenImage;
//
//     /** 像素缓冲，用于将像素变化同步到图像 */
//     private final PixelBuffer<IntBuffer> pixelBuffer;
//
//     /**
//      * 构造渲染器并初始化像素缓冲与离屏图像。
//      *
//      * @param transport   传输通道
//      * @param width       帧缓冲宽度
//      * @param height      帧缓冲高度
//      * @param pixelFormat 像素格式
//      */
//     public VncRendererImpl(Transport transport, int width, int height, PixelFormat pixelFormat) {
//         if (0 == width) width = 1;
//         if (0 == height) height = 1;
//         init(width, height, pixelFormat);
//
//         IntBuffer intBuffer = IntBuffer.wrap(pixels);
//         pixelBuffer = new PixelBuffer<>(width, height, intBuffer,
//                 javafx.scene.image.PixelFormat.getIntArgbPreInstance());
//         offscreenImage = new WritableImage(pixelBuffer);
//
//         cursor = new VncSoftCursorImpl(0, 0, 0, 0);
//     }
//
//     /**
//      * 获取支撑本渲染器的可写图像。
//      * 当 pixels[] 发生变化时，图像会通过 PixelBuffer 就地更新。
//      *
//      * @return 离屏帧缓冲图像
//      */
//     public WritableImage getOffscreenImage() {
//         return offscreenImage;
//     }
//
//     /**
//      * 将像素缓冲的指定区域标记为脏，以触发 JavaFX 重绘。
//      *
//      * @param rect 需要更新的区域
//      */
//     public void updateBuffer(FramebufferUpdateRectangle rect) {
//         FXUtil.runLater(() -> pixelBuffer.updateBuffer(b -> null));
//     }
//
//     /**
//      * 将整个像素缓冲标记为脏，以触发 JavaFX 重绘。
//      */
//     public void updateBuffer() {
//         FXUtil.runLater(() -> pixelBuffer.updateBuffer(b -> null));
//     }
//
//     @Override
//     public void drawJpegImage(byte[] bytes, int offset, int jpegBufferLength,
//                               FramebufferUpdateRectangle rect) {
//         // JavaFX Image 解码失败不会抛异常，而是设置 isError 标志
//         javafx.scene.image.Image jpegImage = new javafx.scene.image.Image(
//                 new ByteArrayInputStream(bytes, offset, jpegBufferLength));
//         if (jpegImage.isError() || jpegImage.getWidth() <= 0 || jpegImage.getHeight() <= 0) {
//             return;
//         }
//
//         int imgWidth = (int) jpegImage.getWidth();
//         int imgHeight = (int) jpegImage.getHeight();
//
//         // 以与 pixels 缓冲一致的预乘 ARGB 格式读取像素
//         int[] rgbArray = new int[imgWidth * imgHeight];
//         jpegImage.getPixelReader().getPixels(0, 0, imgWidth, imgHeight,
//                 javafx.scene.image.PixelFormat.getIntArgbPreInstance(),
//                 rgbArray, 0, imgWidth);
//
//         // Copy into the framebuffer pixels at the specified rectangle
//         lock.lock();
//         try {
//             // Determine actual copy dimensions (min of JPEG size and rect size)
//             int copyWidth = Math.min(imgWidth, rect.width);
//             int copyHeight = Math.min(imgHeight, rect.height);
//
//             for (int row = 0; row < copyHeight; row++) {
//                 int srcPos = row * imgWidth;
//                 int dstPos = (rect.y + row) * width + rect.x;
//                 System.arraycopy(rgbArray, srcPos, pixels, dstPos, copyWidth);
//             }
//         } finally {
//             lock.unlock();
//         }
//     }
//
//     ///**
//     // * Draw JPEG image data into the framebuffer.
//     // * Uses ImageIO for synchronous JPEG decoding (does not require AWT event thread).
//     // */
//     //@Override
//     //public void drawJpegImage(byte[] bytes, int offset, int jpegBufferLength,
//     //                          FramebufferUpdateRectangle rect) {
//     //    try {
//     //        BufferedImage jpegImage = ImageIO.read(
//     //                new ByteArrayInputStream(bytes, offset, jpegBufferLength));
//     //        if (jpegImage == null) return;
//     //
//     //        int imgWidth = jpegImage.getWidth();
//     //        int imgHeight = jpegImage.getHeight();
//     //
//     //        // Read ARGB pixels from the decoded JPEG
//     //        int[] rgbArray = new int[imgWidth * imgHeight];
//     //        jpegImage.getRGB(0, 0, imgWidth, imgHeight, rgbArray, 0, imgWidth);
//     //
//     //        // Copy into the framebuffer pixels at the specified rectangle
//     //        lock.lock();
//     //        try {
//     //            // Determine actual copy dimensions (min of JPEG size and rect size)
//     //            int copyWidth = Math.min(imgWidth, rect.width);
//     //            int copyHeight = Math.min(imgHeight, rect.height);
//     //
//     //            for (int row = 0; row < copyHeight; row++) {
//     //                int srcPos = row * imgWidth;
//     //                int dstPos = (rect.y + row) * width + rect.x;
//     //                System.arraycopy(rgbArray, srcPos, pixels, dstPos, copyWidth);
//     //            }
//     //        } finally {
//     //            lock.unlock();
//     //        }
//     //    } catch (IOException e) {
//     //        // JPEG decode failed — the data may be corrupted
//     //        // Ignore and let the next framebuffer update overwrite
//     //    }
//     //}
//
//     /**
//      * 获取远端光标。
//      *
//      * @return 远端光标
//      */
//     public VncSoftCursorImpl getCursor() {
//         return (VncSoftCursorImpl) cursor;
//     }
//
//     @Override
//     public void destroy() {
//         this.pixelBuffer.getBuffer().clear();
//         NodeDestroyUtil.destroyNode(this.offscreenImage);
//         NodeDestroyUtil.destroyObject(this);
//     }
// }
//
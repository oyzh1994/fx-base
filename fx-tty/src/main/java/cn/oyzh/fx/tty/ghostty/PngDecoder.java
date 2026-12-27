package cn.oyzh.fx.tty.ghostty;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Arrays;

import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

import cn.oyzh.fx.tty.ghostty.bindings.GhosttySysImage;
import cn.oyzh.fx.tty.ghostty.bindings.ghostty_vt_h;

/**
 * PngDecoder 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class PngDecoder {
    private static final byte[] SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int MAX_DIMENSION = 10_000;
    private static final int MAX_DECODED_BYTES = 64 * 1024 * 1024;

    /**
     * 构造PngDecoder实例
     */
    private PngDecoder() {}

    /**
     * 解码
     *
     * @param userdata 参数
     * @param allocator 参数
     * @param data 数据
     * @param dataLength 数据长度
     * @param outAddress out地址
     * @return 是否满足条件
     */
    static boolean decode(
            MemorySegment userdata,
            MemorySegment allocator,
            MemorySegment data,
            long dataLength,
            MemorySegment outAddress) {
        MemorySegment pixels = MemorySegment.NULL;
        long pixelLength = 0L;
        try {
            if (dataLength < SIGNATURE.length || dataLength > Integer.MAX_VALUE || data.equals(MemorySegment.NULL)) {
                return false;
            }

            byte[] encoded = data.reinterpret(dataLength).toArray(ValueLayout.JAVA_BYTE);
            if (!Arrays.equals(SIGNATURE, 0, SIGNATURE.length, encoded, 0, SIGNATURE.length)) {
                return false;
            }

            Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("PNG");
            if (!readers.hasNext()) {
                return false;
            }

            ImageReader reader = readers.next();
            int width;
            int height;
            byte[] rgba;
            try (MemoryCacheImageInputStream input = new MemoryCacheImageInputStream(new ByteArrayInputStream(encoded))) {
                reader.setInput(input, true, true);
                width = reader.getWidth(0);
                height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > MAX_DIMENSION || height > MAX_DIMENSION) {
                    return false;
                }

                pixelLength = Math.multiplyExact(Math.multiplyExact((long) width, height), 4L);
                if (pixelLength > MAX_DECODED_BYTES) {
                    return false;
                }

                BufferedImage image = reader.read(0, reader.getDefaultReadParam());
                if (image.getWidth() != width || image.getHeight() != height) {
                    return false;
                }
                int[] argb = image.getRGB(0, 0, width, height, null, 0, width);
                rgba = new byte[Math.toIntExact(pixelLength)];
                for (int i = 0; i < argb.length; i++) {
                    int value = argb[i];
                    int offset = i * 4;
                    rgba[offset] = (byte) (value >>> 16);
                    rgba[offset + 1] = (byte) (value >>> 8);
                    rgba[offset + 2] = (byte) value;
                    rgba[offset + 3] = (byte) (value >>> 24);
                }
            } finally {
                reader.dispose();
            }

            pixels = ghostty_vt_h.ghostty_alloc(allocator, pixelLength);
            if (pixels.equals(MemorySegment.NULL)) {
                return false;
            }
            MemorySegment.copy(rgba, 0, pixels.reinterpret(pixelLength), ValueLayout.JAVA_BYTE, 0, rgba.length);

            try (Arena arena = Arena.ofConfined()) {
                MemorySegment decoded = GhosttySysImage.allocate(arena);
                GhosttySysImage.width(decoded, width);
                GhosttySysImage.height(decoded, height);
                GhosttySysImage.data(decoded, pixels);
                GhosttySysImage.data_len(decoded, pixelLength);
                MemorySegment.copy(decoded, 0, outAddress.reinterpret(GhosttySysImage.sizeof()), 0, GhosttySysImage.sizeof());
            }
            return true;
        } catch (Throwable _) {
            if (!pixels.equals(MemorySegment.NULL)) {
                try {
                    ghostty_vt_h.ghostty_free(allocator, pixels, pixelLength);
                } catch (Throwable _) {
                    // An exception escaping an FFM upcall terminates the JVM.
                }
            }
            return false;
        }
    }
}

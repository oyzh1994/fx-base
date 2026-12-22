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
// package com.glavsoft.transport;
//
// import com.glavsoft.exceptions.ClosedConnectionException;
// import com.glavsoft.exceptions.TransportException;
//
// import java.io.BufferedInputStream;
// import java.io.BufferedOutputStream;
// import java.io.DataInputStream;
// import java.io.DataOutputStream;
// import java.io.EOFException;
// import java.io.IOException;
// import java.io.InputStream;
// import java.io.OutputStream;
// import java.io.UnsupportedEncodingException;
// import java.net.Socket;
// import java.nio.charset.Charset;
// import java.nio.charset.StandardCharsets;
//
// /**
//  * @author dime
//  */
// public class Transport {
//     public final static Charset ISO_8859_1 = StandardCharsets.ISO_8859_1;
//     public final static Charset UTF8 = StandardCharsets.UTF_8;
//     DataInputStream is;
//     DataOutputStream os;
//     InputStream origIs;
//     OutputStream origOs;
//     private BaudrateMeter baudrateMeter;
//
//     /**
//      * 构造Transport实例
//      *
//      * @param socket 参数
//      * @throws IOException 异常
//      */
//     public Transport(Socket socket) throws IOException {
//         this(new BufferedInputStream(socket.getInputStream()), new BufferedOutputStream(socket.getOutputStream()));
//     }
//
//     /**
//      * 构造Transport实例
//      *
//      * @param is 参数
//      */
//     public Transport(InputStream is) {
//         this(is, null);
//     }
//
//     /**
//      * 构造Transport实例
//      *
//      * @param os 参数
//      */
//     public Transport(OutputStream os) {
//         this(null, os);
//     }
//
//     /**
//      * 构造Transport实例
//      *
//      * @param is 参数
//      * @param os 参数
//      */
//     public Transport(InputStream is, OutputStream os) {
//         init(is, os);
//     }
//
//     /**
//      * 初始化
//      *
//      * @param is 参数
//      * @param os 参数
//      */
//     void init(InputStream is, OutputStream os) {
//         origIs = is;
//         this.is = is != null ? new DataInputStream(is) : null;
//         origOs = os;
//         this.os = os != null ? new DataOutputStream(os) : null;
//     }
//
//     /**
//      * 构造Transport实例
//      */
//     public Transport() {
//         this(null, null);
//     }
//
//     /**
//      * 释放
//      */
//     void release() {
//         origIs = is = null;
//         origOs = os = null;
//     }
//
//     /**
//      * 读取字节
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public byte readByte() throws TransportException {
//         try {
//             if (baudrateMeter != null) baudrateMeter.count(1);
//             return is.readByte();
//         } catch (EOFException e) {
//             throw new ClosedConnectionException(e);
//         } catch (IOException e) {
//             throw new TransportException("Cannot read byte", e);
//         }
//
//     }
//
//     /**
//      * 设置BaudrateMeter
//      *
//      * @param baudrateMeter baudrateMeter
//      */
//     public void setBaudrateMeter(BaudrateMeter baudrateMeter) {
//         this.baudrateMeter = baudrateMeter;
//     }
//
//     /**
//      * 读取UInt8
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public int readUInt8() throws TransportException {
//         return readByte() & 0x0ff;
//     }
//
//     /**
//      * 读取UInt16
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public int readUInt16() throws TransportException {
//         return readInt16() & 0x0ffff;
//     }
//
//     /**
//      * 读取Int16
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public short readInt16() throws TransportException {
//         try {
//             if (baudrateMeter != null) baudrateMeter.count(2);
//             return is.readShort();
//         } catch (EOFException e) {
//             throw new ClosedConnectionException(e);
//         } catch (IOException e) {
//             throw new TransportException("Cannot read int16", e);
//         }
//     }
//
//     /**
//      * 读取UInt32
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public long readUInt32() throws TransportException {
//         return readInt32() & 0xffffffffL;
//     }
//
//     /**
//      * 读取Int32
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public int readInt32() throws TransportException {
//         try {
//             if (baudrateMeter != null) baudrateMeter.count(4);
//             return is.readInt();
//         } catch (EOFException e) {
//             throw new ClosedConnectionException(e);
//         } catch (IOException e) {
//             throw new TransportException("Cannot read int32", e);
//         }
//     }
//
//     /**
//      * 读取Int64
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public long readInt64() throws TransportException {
//         try {
//             if (baudrateMeter != null) baudrateMeter.count(8);
//             return is.readLong();
//         } catch (EOFException e) {
//             throw new ClosedConnectionException(e);
//         } catch (IOException e) {
//             throw new TransportException("Cannot read int32", e);
//         }
//     }
//
//     /**
//      * Read string by it length.
//      * Use this method only when sure no character accept ASCII will be read.
//      * Use readBytes and character encoding conversion instead.
//      *
//      * @param length 长度
//      * @return String read
//      */
//     public String readString(int length) throws TransportException {
// //        return new String(readBytes(length), ISO_8859_1);
//         return stringWithBytesAndCharset(readBytes(length));
//     }
//
//     /**
//      * Read 32-bit string length and then string themself by it length
//      * Use this method only when sure no character accept ASCII will be read.
//      * Use readBytes and character encoding conversion instead or {@link #readUtf8String} method
//      * when utf-8 encoding needed.
//      *
//      * @return String read
//      * @throws TransportException
//      */
//     public String readString() throws TransportException {
//         // unset most significant (sign) bit 'cause InputStream#readFully reads
//         // [int] length bytes from stream. Change when really need read string more
//         // than 2147483647 bytes length
//         int length = readInt32() & Integer.MAX_VALUE;
//         return readString(length);
//     }
//
//     /**
//      * Read 32-bit string length and then string themself by it length
//      * Assume UTF-8 character encoding used
//      *
//      * @return String read
//      * @throws TransportException
//      */
//     public String readUtf8String() throws TransportException {
//         // unset most significant (sign) bit 'cause InputStream#readFully  reads
//         // [int] length bytes from stream. Change when really need read string more
//         // than 2147483647 bytes length
//         int length = readInt32() & Integer.MAX_VALUE;
//         return new String(readBytes(length), UTF8);
//     }
//
//     /**
//      * Read @code{length} byte array
//      * Create byte array with length of @code{length}, read @code{length} bytes and return the array
//      *
//      * @param length 长度
//      * @return byte array which contains the data read
//      * @throws TransportException
//      */
//     public byte[] readBytes(int length) throws TransportException {
//         try {
//             return is.readNBytes(length);
//         } catch (IOException e) {
//             throw new TransportException(e.getMessage(), e);
//         }
//     }
//
//     /**
//      * 读取字节数组
//      *
//      * @param b 参数
//      * @param offset 偏移量
//      * @param length 长度
//      * @return 结果集合
//      * @throws TransportException 异常
//      */
//     public byte[] readBytes(byte[] b, int offset, int length) throws TransportException {
//         try {
//             is.readFully(b, offset, length);
//             if (baudrateMeter != null) {
//                 baudrateMeter.count(length);
//             }
//             return b;
//         } catch (EOFException e) {
//             throw new ClosedConnectionException(e);
//         } catch (IOException e) {
//             throw new TransportException("Cannot read " + length + " bytes array", e);
//         }
//     }
//
//     /**
//      * 执行skip处理
//      *
//      * @param length 长度
//      * @throws TransportException 异常
//      */
//     public void skip(int length) throws TransportException {
//         try {
//             int rest = length;
//             do {
//                 rest -= is.skipBytes(rest);
//             } while (rest > 0);
//             if (baudrateMeter != null) {
//                 baudrateMeter.count(length);
//             }
//         } catch (EOFException e) {
//             throw new ClosedConnectionException(e);
//         } catch (IOException e) {
//             throw new TransportException("Cannot skip " + length + " bytes", e);
//         }
//     }
//
//     /**
//      * 检查For输出Init
//      *
//      * @throws TransportException 异常
//      */
//     private void checkForOutputInit() throws TransportException {
//         if (null == os) throw new TransportException("Uninitialized writer");
//     }
//
//     /**
//      * 获取flush
//      *
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport flush() throws TransportException {
//         checkForOutputInit();
//         try {
//             os.flush();
//         } catch (IOException e) {
//             throw new TransportException("Cannot flush output stream", e);
//         }
//         return this;
//     }
//
//     /**
//      * 写入字节
//      *
//      * @param b 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport writeByte(int b) throws TransportException {
//         return write((byte) (b & 0xff));
//     }
//
//     /**
//      * 写入
//      *
//      * @param b 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport write(byte b) throws TransportException {
//         checkForOutputInit();
//         try {
//             os.writeByte(b);
//         } catch (IOException e) {
//             throw new TransportException("Cannot write byte", e);
//         }
//         return this;
//     }
//
//     /**
//      * 写入Int16
//      *
//      * @param sh 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport writeInt16(int sh) throws TransportException {
//         return write((short) (sh & 0xffff));
//     }
//
//     /**
//      * 写入
//      *
//      * @param sh 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport write(short sh) throws TransportException {
//         checkForOutputInit();
//         try {
//             os.writeShort(sh);
//         } catch (IOException e) {
//             throw new TransportException("Cannot write short", e);
//         }
//         return this;
//     }
//
//     /**
//      * 写入Int32
//      *
//      * @param i 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport writeInt32(int i) throws TransportException {
//         return write(i);
//     }
//
//     /**
//      * 写入UInt32
//      *
//      * @param i 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport writeUInt32(long i) throws TransportException {
//         return write((int) i & 0xffffffff);
//     }
//
//     /**
//      * 写入Int64
//      *
//      * @param i 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport writeInt64(long i) throws TransportException {
//         checkForOutputInit();
//         try {
//             os.writeLong(i);
//         } catch (IOException e) {
//             throw new TransportException("Cannot write long", e);
//         }
//         return this;
//     }
//
//     /**
//      * 写入
//      *
//      * @param i 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport write(int i) throws TransportException {
//         checkForOutputInit();
//         try {
//             os.writeInt(i);
//         } catch (IOException e) {
//             throw new TransportException("Cannot write int", e);
//         }
//         return this;
//     }
//
//     /**
//      * 写入
//      *
//      * @param b 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport write(byte[] b) throws TransportException {
//         return write(b, 0, b.length);
//     }
//
//     /**
//      * 写入
//      *
//      * @param b 参数
//      * @param length 长度
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport write(byte[] b, int length) throws TransportException {
//         return write(b, 0, length);
//     }
//
//     /**
//      * 写入
//      *
//      * @param b 参数
//      * @param offset 偏移量
//      * @param length 长度
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport write(byte[] b, int offset, int length) throws TransportException {
//         checkForOutputInit();
//         try {
//             os.write(b, offset, length <= b.length ? length : b.length);
//         } catch (IOException e) {
//             throw new TransportException("Cannot write " + length + " bytes", e);
//         }
//         return this;
//     }
//
//     /**
//      * 设置输出流To
//      *
//      * @param os 参数
//      */
//     public void setOutputStreamTo(OutputStream os) {
//         this.os = new DataOutputStream(os);
//     }
//
//     /**
//      * 获取zero
//      *
//      * @param count 数量
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     public Transport zero(int count) throws TransportException {
//         while (count-- > 0) {
//             writeByte(0);
//         }
//         return this;
//     }
//
//     /**
//      * 获取字符串字节数组字符集
//      *
//      * @param bytes 字节数组
//      * @return 结果字符串
//      */
//     private String stringWithBytesAndCharset(byte[] bytes) {
//         String result;
//         try {
//             result = new String(bytes, ISO_8859_1);
//         } catch (NoSuchMethodError error) {
//             try {
//                 result = new String(bytes, ISO_8859_1.name());
//             } catch (UnsupportedEncodingException e) {
//                 result = null;
//             }
//         }
//         return result;
//     }
// }
//
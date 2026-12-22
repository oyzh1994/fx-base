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
// package com.glavsoft.rfb.protocol.tunnel;
//
// import com.glavsoft.exceptions.TransportException;
// import com.glavsoft.transport.Transport;
//
// import javax.net.ssl.SSLContext;
// import javax.net.ssl.SSLEngine;
// import javax.net.ssl.TrustManager;
// import javax.net.ssl.X509TrustManager;
// import java.lang.reflect.Constructor;
// import java.lang.reflect.InvocationTargetException;
// import java.security.KeyManagementException;
// import java.security.NoSuchAlgorithmException;
//
// /**
//  * @author dime at glavsoft.com
//  */
// public class SslTunnel implements TunnelHandler {
//
//     /**
//      * Requested protocol (algorithm) name.
//      * May be one of the follows:
//      * SSL 	Supports some version of SSL; may support other versions
//      * SSLv2 	Supports SSL version 2 or later; may support other versions
//      * SSLv3 	Supports SSL version 3; may support other versions
//      * TLS 	Supports some version of TLS; may support other versions
//      * TLSv1 	Supports RFC 2246: TLS version 1.0 ; may support other versions
//      * TLSv1.1 	Supports RFC 4346: TLS version 1.1 ; may support other versions
//      * TLSv1.2 	Supports RFC 5246: TLS version 1.2 ; may support other versions
//      *
//      * Using TLSv1.1 because earlier versions have vulnerabilities.
//      */
//     private static final String PROTOCOL = "TLSv1.1";
//     private static final String SSL_TRANSPORT = "com.glavsoft.transport.SslTransport";
//
//     /**
//      * 构造SslTunnel实例
//      */
//     public SslTunnel() {
//     }
//
//     @Override
//     public int getId() {
//         return TunnelType.SSL.code;
//     }
//
//     @Override
//     public Transport createTunnel(Transport transport) throws TransportException {
//         try {
//             SSLContext sslContext = SSLContext.getInstance(PROTOCOL);
//             sslContext.init(null, getTrustAllCertsManager(), null);
//             SSLEngine engine = sslContext.createSSLEngine();
//             engine.setUseClientMode(true);
//             @SuppressWarnings("unchecked")
//             final Class<Transport> sslTransportClass = (Class<Transport>) Class.forName(SSL_TRANSPORT);
//             final Constructor<Transport> constructor = sslTransportClass.getConstructor(Transport.class, SSLEngine.class);
//             return constructor.newInstance(transport, engine);
//         } catch (NoSuchAlgorithmException e) {
//             throw new TransportException("Cannot create SSL/TLS tunnel", e);
//         } catch (KeyManagementException e) {
//             throw new TransportException("Cannot create SSL/TLS tunnel", e);
//         } catch (ClassNotFoundException e) {
//             throw new TransportException("Cannot create SSL/TLS tunnel, SSL transport plugin unavailable", e);
//         } catch (NoSuchMethodException e) {
//             throw new TransportException("Cannot create SSL/TLS tunnel, SSL transport plugin unavailable", e);
//         } catch (InvocationTargetException e) {
//             throw new TransportException("Cannot create SSL/TLS tunnel, SSL transport plugin unavailable", e);
//         } catch (InstantiationException e) {
//             throw new TransportException("Cannot create SSL/TLS tunnel, SSL transport plugin unavailable", e);
//         } catch (IllegalAccessException e) {
//             throw new TransportException("Cannot create SSL/TLS tunnel, SSL transport plugin unavailable", e);
//         }
//
//     }
//
//     /**
//      * 获取TrustAllCertsManager
//      *
//      * @return 获取到的TrustAllCertsManager
//      */
//     private TrustManager[] getTrustAllCertsManager() {
//         return new TrustManager[]{
//             new X509TrustManager() {
//                 /**
//                  * 获取AcceptedIssuers
//                  *
//                  * @return 获取到的AcceptedIssuers
//                  */
//                 public java.security.cert.X509Certificate[] getAcceptedIssuers() {
//                     return null;
//                 }
//                 /**
//                  * 检查客户端Trusted
//                  *
//                  * @param certs 参数
//                  * @param authType auth类型
//                  */
//                 public void checkClientTrusted(
//                     java.security.cert.X509Certificate[] certs, String authType) {
//                 }
//                 /**
//                  * 检查服务端Trusted
//                  *
//                  * @param certs 参数
//                  * @param authType auth类型
//                  */
//                 public void checkServerTrusted(
//                     java.security.cert.X509Certificate[] certs, String authType) {
//                 }
//             }
//         };
//     }
//
//
//     /**
//      * 判断是否为TransportAvailable
//      *
//      * @return 是否满足条件
//      */
//     public static boolean isTransportAvailable() {
//         try {
//             Class.forName("com.glavsoft.transport.SslTransport");
//             return true;
//         } catch (ClassNotFoundException e) {
//             return false;
//         }
//     }
// }
//
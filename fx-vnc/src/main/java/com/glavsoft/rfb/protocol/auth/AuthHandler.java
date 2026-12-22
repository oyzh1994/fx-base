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
// package com.glavsoft.rfb.protocol.auth;
//
// import cn.oyzh.common.log.JulLog;
// import com.glavsoft.exceptions.AuthenticationFailedException;
// import com.glavsoft.exceptions.ClosedConnectionException;
// import com.glavsoft.exceptions.FatalException;
// import com.glavsoft.exceptions.TransportException;
// import com.glavsoft.exceptions.UnsupportedSecurityTypeException;
// import com.glavsoft.rfb.encoding.ServerInitMessage;
// import com.glavsoft.rfb.protocol.Protocol;
// import com.glavsoft.transport.Transport;
//
// public abstract class AuthHandler {
//     private static final int AUTH_RESULT_OK = 0;
// //	private static final int AUTH_RESULT_FAILED = 1;
// //    private Logger logger;
// //
// //    /**
// //     * Not thread safe, no need to be thread safe
// //     */
// //    protected Logger logger() {
// //        if (null == logger) {
// //            logger = Logger.getLogger(getClass().getName());
// //        }
// //        return logger;
// //    }
//     /**
// 	 * Authenticate using appropriate auth scheme
//      *
//      * @param transport transport for i/o
//      * @param protocol rfb protocol object
//      * @return transport for future i/o using
// 	 */
// 	public abstract Transport authenticate(Transport transport, Protocol protocol)
// 		throws TransportException, FatalException, UnsupportedSecurityTypeException;
// 	/**
// 	 * 获取类型
// 	 *
// 	 * @return 获取到的类型
// 	 */
// 	public abstract SecurityType getType();
// 	/**
// 	 * 获取标识
// 	 *
// 	 * @return 获取到的标识
// 	 */
// 	public int getId() {
// 		return getType().getId();
// 	}
// 	/**
// 	 * 获取名称
// 	 *
// 	 * @return 获取到的名称
// 	 */
// 	public String getName() {
// 		return getType().name();
// 	}
//
//     /**
//      * Check Security Result received from server
//      * May be:
//      * * 0 - OK
//      * * 1 - Failed
//      *
//      * Do not check on NoneAuthentication
//      *
//      * @param transport 参数
//      */
//     public void checkSecurityResult(Transport transport) throws TransportException,
//             AuthenticationFailedException {
//         final int securityResult = transport.readInt32();
//         JulLog.debug("Security result: " + securityResult + (AUTH_RESULT_OK == securityResult ? " (OK)" : " (Failed)"));
//         if (securityResult != AUTH_RESULT_OK) {
//             try {
//                 String reason = transport.readString();
//                 JulLog.debug("Security result reason: " + reason);
//                 throw new AuthenticationFailedException(reason);
//             } catch (ClosedConnectionException e) {
//                 // protocol version 3.3 and 3.7 does not send reason string,
//                 // but silently closes the connection
//                 throw new AuthenticationFailedException("Authentication failed");
//             }
//         }
//     }
//
//     /**
//      * 初始化Procedure
//      *
//      * @param transport 参数
//      * @param protocol 参数
//      * @throws TransportException 异常
//      */
//     public void initProcedure(Transport transport, Protocol protocol) throws TransportException {
//         sendClientInitMessage(transport, protocol.getSettings().getSharedFlag());
//         ServerInitMessage serverInitMessage = readServerInitMessage(transport);
// 		completeContextData(serverInitMessage, protocol);
//         protocol.registerRfbEncodings();
//     }
//
//     /**
//      * 读取服务端Init消息
//      *
//      * @param transport 参数
//      * @return 处理结果
//      * @throws TransportException 异常
//      */
//     protected ServerInitMessage readServerInitMessage(Transport transport) throws TransportException {
//         final ServerInitMessage serverInitMessage = new ServerInitMessage().readFrom(transport);
//         JulLog.debug("Read: " + serverInitMessage);
//         return serverInitMessage;
// 	}
//
//     /**
//      * 发送客户端Init消息
//      *
//      * @param transport 参数
//      * @param sharedFlag shared标志
//      * @throws TransportException 异常
//      */
//     protected void sendClientInitMessage(Transport transport, byte sharedFlag) throws TransportException {
//         JulLog.debug("Sent client-init-message: " + sharedFlag);
//         transport.writeByte(sharedFlag).flush();
//     }
//
//     /**
//      * 执行complete上下文数据处理
//      *
//      * @param serverInitMessage 服务端Init消息
//      * @param protocol 参数
//      */
//     protected void completeContextData(ServerInitMessage serverInitMessage, Protocol protocol) {
// 		protocol.setServerPixelFormat(serverInitMessage.getPixelFormat());
// 		protocol.setFbWidth(serverInitMessage.getFramebufferWidth());
// 		protocol.setFbHeight(serverInitMessage.getFramebufferHeight());
// 		protocol.setRemoteDesktopName(serverInitMessage.getName());
// 	}
// }
//
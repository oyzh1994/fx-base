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
// package com.glavsoft.rfb.protocol;
//
// import cn.oyzh.common.log.JulLog;
// import com.glavsoft.rfb.client.ClientToServerMessage;
//
// import java.util.concurrent.BlockingQueue;
// import java.util.concurrent.LinkedBlockingQueue;
// import java.util.concurrent.TimeUnit;
//
// /**
//  * @author dime at tightvnc.com
//  */
// public class MessageQueue {
// 	private final BlockingQueue<ClientToServerMessage> queue;
//
// 	/**
// 	 * 构造MessageQueue实例
// 	 */
// 	public MessageQueue() {
// 		queue = new LinkedBlockingQueue<ClientToServerMessage>();
// 	}
//
// 	/**
// 	 * 放入
// 	 *
// 	 * @param message 消息
// 	 */
// 	public void put(ClientToServerMessage message) {
// 		if ( ! queue.offer(message)) {
//             JulLog.error("Cannot put message into message queue. Skip: " + message);
//         }
// 	}
//
//     /**
//      * Retrieves and removes the head of this queue, waiting if necessary until an element becomes available.
//      * Retrieves and removes the head of this queue, waiting up to the certain wait time if necessary for
//      * an element to become available.
//      *
//      * @return the head of this queue, or null if the specified waiting time elapses before an element is available
//      * @throws InterruptedException - if interrupted while waiting
//      */
// 	public ClientToServerMessage get() throws InterruptedException {
// 		return queue.poll(1, TimeUnit.SECONDS);
// 	}
//
// }
//
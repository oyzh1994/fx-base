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
// /**
//  * @author dime at tightvnc.com
//  */
// public class BaudrateMeter {
//
//     public static final int MIN_BPS = 10000;
//     private static final int n = 5;
//     private static final double ALPHA = 2. / (n + 1);
//     private double ema = 0;
//     private boolean measure = false;
//     private long start;
//     private long bytes;
//
//     /**
//      * 统计
//      *
//      * @param bytes 字节数组
//      */
//     public void count(int bytes) {
//         if (measure) this.bytes += bytes;
//     }
//
//     /**
//      * 获取kBPS
//      *
//      * @return 处理结果
//      */
//     public int kBPS() {
//         return (int) (ema / 1000);
//     }
//
//     /**
//      * 启动MeasuringCycle
//      */
//     public void startMeasuringCycle() {
//         measure = true;
//         start = System.currentTimeMillis();
//     }
//
//     /**
//      * 停止MeasuringCycle
//      */
//     public void stopMeasuringCycle() {
//         measure = false;
//         long ms = System.currentTimeMillis() - start;
//         if (0 == ms || bytes < 100) return; // skip with too small portion of data
//         double bps = bytes * 8. / (ms / 1000.);
// //        double bpms = bytes * 8. / ms;
//         if (bps < MIN_BPS) { // limit lower value
//             bps = MIN_BPS;
//         }
//         // exponential moving-average smoothing
//         ema = ALPHA * bps + (1. - ALPHA) * (0. == ema ? bps : ema);
//         bytes = 0;
//     }
// }
//
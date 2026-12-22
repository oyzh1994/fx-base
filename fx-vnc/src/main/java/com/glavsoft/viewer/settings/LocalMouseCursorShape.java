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
// package com.glavsoft.viewer.settings;
//
// import cn.oyzh.common.util.StringUtil;
//
// /**
//  * @author dime at tightvnc.com
//  */
// public enum LocalMouseCursorShape {
//     DOT("dot"),
//     SMALL_DOT("smalldot"),
//     SYSTEM_DEFAULT("default"),
//     NO_CURSOR("nocursor");
//
//     private final String cursorName;
//
//     /**
//      * 构造LocalMouseCursorShape实例
//      *
//      * @param name 名称
//      */
//     LocalMouseCursorShape(String name) {
//         this.cursorName = name;
//     }
//
//     /**
//      * 获取Cursor名称
//      *
//      * @return 获取到的Cursor名称
//      */
//     public String getCursorName() {
//         return cursorName;
//     }
//
//     /**
//      * 获取Cursor名称
//      *
//      * @param cursorName cursor名称
//      * @return 处理结果
//      */
//     public static LocalMouseCursorShape ofCursorName(String cursorName) {
//         for (LocalMouseCursorShape value : values()) {
//             if (StringUtil.endsWithIgnoreCase(value.getCursorName(), cursorName)) {
//                 return value;
//             }
//         }
//         return NO_CURSOR;
//     }
// }
//
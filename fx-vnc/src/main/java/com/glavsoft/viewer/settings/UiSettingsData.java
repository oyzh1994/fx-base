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
// import java.io.Serializable;
//
// /**
//  * @author dime at tightvnc.com
//  */
// public class UiSettingsData implements Serializable {
//     private static final long serialVersionUID = 1L;
//     private double scalePercent;
//     private LocalMouseCursorShape mouseCursorShape;
//     private boolean fullScreen;
//
//
//     /**
//      * 构造UiSettingsData实例
//      */
//     public UiSettingsData() {
//         scalePercent = 100;
//         mouseCursorShape = LocalMouseCursorShape.DOT;
//         fullScreen = false;
//     }
//
//     /**
//      * 构造UiSettingsData实例
//      *
//      * @param scalePercent scalePercent
//      * @param mouseCursorShape 鼠标CursorShape
//      * @param fullScreen fullScreen
//      */
//     public UiSettingsData(double scalePercent, LocalMouseCursorShape mouseCursorShape, boolean fullScreen) {
//         this.scalePercent = scalePercent;
//         this.mouseCursorShape = mouseCursorShape;
//         this.fullScreen = fullScreen;
//     }
//
//     /**
//      * 构造UiSettingsData实例
//      *
//      * @param other 参数
//      */
//     public UiSettingsData(UiSettingsData other) {
//         this(other.getScalePercent(), other.getMouseCursorShape(), other.isFullScreen());
//     }
//
//     /**
//      * 获取ScalePercent
//      *
//      * @return 获取到的ScalePercent
//      */
//     public double getScalePercent() {
//         return scalePercent;
//     }
//
//     /**
//      * 设置ScalePercent
//      *
//      * @param scalePercent scalePercent
//      * @return 是否满足条件
//      */
//     public boolean setScalePercent(double scalePercent) {
//         if (this.scalePercent != scalePercent) {
//             this.scalePercent = scalePercent;
//             return true;
//         }
//         return false;
//     }
//
//
//     /**
//      * 获取鼠标CursorShape
//      *
//      * @return 获取到的鼠标CursorShape
//      */
//     public LocalMouseCursorShape getMouseCursorShape() {
//         return mouseCursorShape;
//     }
//
//     /**
//      * 设置鼠标CursorShape
//      *
//      * @param mouseCursorShape 鼠标CursorShape
//      * @return 是否满足条件
//      */
//     public boolean setMouseCursorShape(LocalMouseCursorShape mouseCursorShape) {
//         if (this.mouseCursorShape != mouseCursorShape && mouseCursorShape != null) {
//             this.mouseCursorShape = mouseCursorShape;
//             return true;
//         }
//         return false;
//     }
//
//     /**
//      * 判断是否为FullScreen
//      *
//      * @return 是否满足条件
//      */
//     public boolean isFullScreen() {
//         return fullScreen;
//     }
//
//     /**
//      * 设置FullScreen
//      *
//      * @param fullScreen fullScreen
//      * @return 是否满足条件
//      */
//     public boolean setFullScreen(boolean fullScreen) {
//         if (this.fullScreen != fullScreen) {
//             this.fullScreen = fullScreen;
//             return true;
//         }
//         return false;
//     }
//
//     @Override
//     public String toString() {
//         return "UiSettingsData{" +
//                 "scalePercent=" + scalePercent +
//                 ", mouseCursorShape=" + mouseCursorShape +
//                 ", fullScreen=" + fullScreen +
//                 '}';
//     }
// }
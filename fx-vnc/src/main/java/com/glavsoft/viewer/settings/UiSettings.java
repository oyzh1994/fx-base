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
// import com.glavsoft.core.SettingsChangedEvent;
// import com.glavsoft.rfb.IChangeSettingsListener;
//
// import java.text.DecimalFormat;
// import java.text.NumberFormat;
// import java.util.List;
// import java.util.concurrent.CopyOnWriteArrayList;
//
// /**
//  * @author dime at tightvnc.com
//  */
// public class UiSettings {
//
//     public static final int MIN_SCALE_PERCENT = 10;
//     public static final int MAX_SCALE_PERCENT = 500;
//     private static final int SCALE_PERCENT_ZOOMING_STEP = 10;
//
//     @SuppressWarnings("PointlessBitwiseExpression")
//     public static final int CHANGED_SCALE_FACTOR = 1 << 0;
//     public static final int CHANGED_MOUSE_CURSOR_SHAPE = 1 << 1;
//     public static final int CHANGED_FULL_SCREEN = 1 << 2;
//
//     private final List<IChangeSettingsListener> listeners = new CopyOnWriteArrayList<IChangeSettingsListener>();
//     private int changedSettingsMask = 0;
//
//     private final UiSettingsData uiSettingsData;
//     public boolean showControls = true;
//     public boolean showConnectionDialog = false;
//
//     /**
//      * 构造UiSettings实例
//      */
//     public UiSettings() {
//         uiSettingsData = new UiSettingsData();
//         changedSettingsMask = 0;
//     }
//
//     /**
//      * 构造UiSettings实例
//      *
//      * @param uiSettings uiSettings
//      */
//     public UiSettings(UiSettings uiSettings) {
//         uiSettingsData = new UiSettingsData(
//                 uiSettings.getScalePercent(), uiSettings.getMouseCursorShape(), uiSettings.isFullScreen());
//         this.changedSettingsMask = uiSettings.changedSettingsMask;
//     }
//
//     /**
//      * 获取Scale因子
//      *
//      * @return 获取到的Scale因子
//      */
//     public double getScaleFactor() {
//         return uiSettingsData.getScalePercent() / 100.;
//     }
//
//     /**
//      * 设置ScalePercent
//      *
//      * @param scalePercent scalePercent
//      */
//     public void setScalePercent(double scalePercent) {
//         if (this.uiSettingsData.setScalePercent(scalePercent)) {
//             changedSettingsMask |= CHANGED_SCALE_FACTOR;
//         }
//     }
//
//     /**
//      * 添加监听器
//      *
//      * @param listener 监听器
//      */
//     public void addListener(IChangeSettingsListener listener) {
//         listeners.add(listener);
//     }
//
//     /**
//      * 清空监听器
//      */
//     public void clearListener() {
//         this.listeners.clear();
//     }
//
//     /**
//      * 执行fireListeners处理
//      */
//     void fireListeners() {
//         if (null == listeners) {
//             return;
//         }
//         final SettingsChangedEvent event = new SettingsChangedEvent(new UiSettings(this));
//         changedSettingsMask = 0;
//         for (IChangeSettingsListener listener : listeners) {
//             listener.settingsChanged(event);
//         }
//     }
//
//     /**
//      * 执行zoomOut处理
//      */
//     public void zoomOut() {
//         double oldScaleFactor = uiSettingsData.getScalePercent();
//         double scaleFactor = (int) (this.uiSettingsData.getScalePercent() / SCALE_PERCENT_ZOOMING_STEP) * SCALE_PERCENT_ZOOMING_STEP;
//         if (scaleFactor == oldScaleFactor) {
//             scaleFactor -= SCALE_PERCENT_ZOOMING_STEP;
//         }
//         if (scaleFactor < MIN_SCALE_PERCENT) {
//             scaleFactor = MIN_SCALE_PERCENT;
//         }
//         setScalePercent(scaleFactor);
//         fireListeners();
//     }
//
//     /**
//      * 执行zoomIn处理
//      */
//     public void zoomIn() {
//         double scaleFactor = (int) (this.uiSettingsData.getScalePercent() / SCALE_PERCENT_ZOOMING_STEP) * SCALE_PERCENT_ZOOMING_STEP + SCALE_PERCENT_ZOOMING_STEP;
//         if (scaleFactor > MAX_SCALE_PERCENT) {
//             scaleFactor = MAX_SCALE_PERCENT;
//         }
//         setScalePercent(scaleFactor);
//         fireListeners();
//     }
//
//     /**
//      * 执行zoomAsIs处理
//      */
//     public void zoomAsIs() {
//         setScalePercent(100);
//         fireListeners();
//     }
//
//     /**
//      * 缩放到合适比例
//      *
//      * @param containerWidth  容器宽
//      * @param containerHeight 容器高
//      * @param fbWidth         渲染宽
//      * @param fbHeight        渲染高
//      */
//     public void zoomToFit(int containerWidth, int containerHeight, int fbWidth, int fbHeight) {
//         if (fbWidth == 0 || fbHeight == 0) {
//             return;
//         }
//         int scalePromille = Math.min(1000 * containerWidth / fbWidth,
//                 1000 * containerHeight / fbHeight);
//         while (fbWidth * scalePromille / 1000. > containerWidth ||
//                 fbHeight * scalePromille / 1000. > containerHeight) {
//             scalePromille -= 1;
//         }
//         setScalePercent(scalePromille / 10.);
//         fireListeners();
//     }
//
//     /**
//      * 判断是否为Changed鼠标CursorShape
//      *
//      * @return 是否满足条件
//      */
//     public boolean isChangedMouseCursorShape() {
//         return (changedSettingsMask & CHANGED_MOUSE_CURSOR_SHAPE) == CHANGED_MOUSE_CURSOR_SHAPE;
//     }
//
//     /**
//      * 判断是否为UiSettingsChangedFired
//      *
//      * @param event 事件
//      * @return 是否满足条件
//      */
//     public static boolean isUiSettingsChangedFired(SettingsChangedEvent event) {
//         return event.getSource() instanceof UiSettings;
//     }
//
//     /**
//      * 获取ScalePercent
//      *
//      * @return 获取到的ScalePercent
//      */
//     public double getScalePercent() {
//         return uiSettingsData.getScalePercent();
//     }
//
//     /**
//      * 获取ScalePercentFormatted
//      *
//      * @return 获取到的ScalePercentFormatted
//      */
//     public String getScalePercentFormatted() {
//         NumberFormat numberFormat = new DecimalFormat("###.#");
//         return numberFormat.format(uiSettingsData.getScalePercent());
//     }
//
//     /**
//      * 获取鼠标CursorShape
//      *
//      * @return 获取到的鼠标CursorShape
//      */
//     public LocalMouseCursorShape getMouseCursorShape() {
//         return uiSettingsData.getMouseCursorShape();
//     }
//
//     /**
//      * 设置鼠标CursorShape
//      *
//      * @param mouseCursorShape 鼠标CursorShape
//      */
//     public void setMouseCursorShape(LocalMouseCursorShape mouseCursorShape) {
//         if (this.uiSettingsData.setMouseCursorShape(mouseCursorShape)) {
//             changedSettingsMask |= CHANGED_MOUSE_CURSOR_SHAPE;
//             fireListeners();
//         }
//     }
//
//     /**
//      * 复制数据From
//      *
//      * @param other 参数
//      */
//     public void copyDataFrom(UiSettingsData other) {
//         copyDataFrom(other, 0);
//     }
//
//     /**
//      * 复制数据From
//      *
//      * @param other 参数
//      * @param mask 参数
//      */
//     public void copyDataFrom(UiSettingsData other, int mask) {
//         if (null == other)
//             return;
//         if ((mask & CHANGED_SCALE_FACTOR) == 0) {
//             uiSettingsData.setScalePercent(other.getScalePercent());
//         }
//         if ((mask & CHANGED_MOUSE_CURSOR_SHAPE) == 0) {
//             uiSettingsData.setMouseCursorShape(other.getMouseCursorShape());
//         }
//         if ((mask & CHANGED_FULL_SCREEN) == 0) {
//             uiSettingsData.setFullScreen(other.isFullScreen());
//         }
//     }
//
//     /**
//      * 设置FullScreen
//      *
//      * @param isFullScreen isFullScreen
//      */
//     public void setFullScreen(boolean isFullScreen) {
//         if (uiSettingsData.setFullScreen(isFullScreen)) {
//             changedSettingsMask |= CHANGED_FULL_SCREEN;
//             fireListeners();
//         }
//     }
//
//     /**
//      * 判断是否为FullScreen
//      *
//      * @return 是否满足条件
//      */
//     public boolean isFullScreen() {
//         return uiSettingsData.isFullScreen();
//     }
//
//     /**
//      * 获取数据
//      *
//      * @return 获取到的数据
//      */
//     public UiSettingsData getData() {
//         return uiSettingsData;
//     }
//
//     @Override
//     public String toString() {
//         return "UiSettings{" +
//                 "scalePercent=" + uiSettingsData.getScalePercent() +
//                 ", fullScreen=" + uiSettingsData.isFullScreen() +
//                 ", mouseCursorShape=" + uiSettingsData.getMouseCursorShape() +
//                 '}';
//     }
//
// }
//
/* RectangleOrder.java
 * Component: ProperJavaRDP
 * 
 * Revision: $Revision: 1.1 $
 * Author: $Author: brett $
 * Date: $Date: 2011/11/28 14:13:40 $
 *
 * Copyright (c) 2005 Propero Limited
 *
 * Purpose: 
 */
package com.tangluobo.rdp4j.orders;

import com.tangluobo.rdp4j.orders.Order;

public class RectangleOrder implements Order {

	public int color = 0;
	private int cx = 0;
	private int cy = 0;
	private int x = 0;
	private int y = 0;

	/**
	 * 构造RectangleOrder实例
	 */
	public RectangleOrder() {
	}

	/**
	 * 获取颜色
	 *
	 * @return 获取到的颜色
	 */
	public int getColor() {
		return this.color;
	}

	/**
	 * 获取CX
	 *
	 * @return 获取到的CX
	 */
	public int getCX() {
		return this.cx;
	}

	/**
	 * 获取CY
	 *
	 * @return 获取到的CY
	 */
	public int getCY() {
		return this.cy;
	}

	/**
	 * 获取X
	 *
	 * @return 获取到的X
	 */
	public int getX() {
		return this.x;
	}

	/**
	 * 获取Y
	 *
	 * @return 获取到的Y
	 */
	public int getY() {
		return this.y;
	}

	/**
	 * 重置
	 */
	public void reset() {
		x = 0;
		y = 0;
		cx = 0;
		cy = 0;
		color = 0;
	}

	/**
	 * 设置颜色
	 *
	 * @param color 颜色
	 */
	public void setColor(int color) {
		this.color = color;
	}

	/**
	 * 设置CX
	 *
	 * @param cx 参数
	 */
	public void setCX(int cx) {
		this.cx = cx;
	}

	/**
	 * 设置CY
	 *
	 * @param cy 参数
	 */
	public void setCY(int cy) {
		this.cy = cy;
	}

	/**
	 * 设置X
	 *
	 * @param x 参数
	 */
	public void setX(int x) {
		this.x = x;
	}

	/**
	 * 设置Y
	 *
	 * @param y 参数
	 */
	public void setY(int y) {
		this.y = y;
	}
}

/* DestBltOrder.java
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

public class DestBltOrder implements Order {

	private int cx = 0;
	private int cy = 0;
	private int opcode = 0;
	private int x = 0;
	private int y = 0;

	/**
	 * 构造DestBltOrder实例
	 */
	public DestBltOrder() {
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
	 * 获取Opcode
	 *
	 * @return 获取到的Opcode
	 */
	public int getOpcode() {
		return this.opcode;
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
		opcode = 0;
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
	 * 设置Opcode
	 *
	 * @param opcode 参数
	 */
	public void setOpcode(int opcode) {
		this.opcode = opcode;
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

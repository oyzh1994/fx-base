/* BoundsOrder.java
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

public class BoundsOrder implements Order {

	private int bottom = 0;
	private int left = 0;
	private int right = 0;
	private int top = 0;

	/**
	 * 构造BoundsOrder实例
	 */
	public BoundsOrder() {
	}

	/**
	 * 获取Bottom
	 *
	 * @return 获取到的Bottom
	 */
	public int getBottom() {
		return this.bottom;
	}

	/**
	 * 获取Left
	 *
	 * @return 获取到的Left
	 */
	public int getLeft() {
		return this.left;
	}

	/**
	 * 获取Right
	 *
	 * @return 获取到的Right
	 */
	public int getRight() {
		return this.right;
	}

	/**
	 * 获取Top
	 *
	 * @return 获取到的Top
	 */
	public int getTop() {
		return this.top;
	}

	/**
	 * 重置
	 */
	public void reset() {
		left = 0;
		right = 0;
		top = 0;
		bottom = 0;
	}

	/**
	 * 设置Bottom
	 *
	 * @param bottom 参数
	 */
	public void setBottom(int bottom) {
		this.bottom = bottom;
	}

	/**
	 * 设置Left
	 *
	 * @param left 参数
	 */
	public void setLeft(int left) {
		this.left = left;
	}

	/**
	 * 设置Right
	 *
	 * @param right 参数
	 */
	public void setRight(int right) {
		this.right = right;
	}

	/**
	 * 设置Top
	 *
	 * @param top 参数
	 */
	public void setTop(int top) {
		this.top = top;
	}
}

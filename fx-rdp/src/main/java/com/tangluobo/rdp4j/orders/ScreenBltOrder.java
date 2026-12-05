/* ScreenBltOrder.java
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

import com.tangluobo.rdp4j.orders.DestBltOrder;

public class ScreenBltOrder extends DestBltOrder {

	private int srcx = 0;
	private int srcy = 0;

	/**
	 * 构造ScreenBltOrder实例
	 */
	public ScreenBltOrder() {
		super();
	}

	/**
	 * 获取SrcX
	 *
	 * @return 获取到的SrcX
	 */
	public int getSrcX() {
		return this.srcx;
	}

	/**
	 * 获取SrcY
	 *
	 * @return 获取到的SrcY
	 */
	public int getSrcY() {
		return this.srcy;
	}

	@Override
	public void reset() {
		super.reset();
		srcx = 0;
		srcy = 0;
	}

	/**
	 * 设置SrcX
	 *
	 * @param srcx 参数
	 */
	public void setSrcX(int srcx) {
		this.srcx = srcx;
	}

	/**
	 * 设置SrcY
	 *
	 * @param srcy 参数
	 */
	public void setSrcY(int srcy) {
		this.srcy = srcy;
	}
}

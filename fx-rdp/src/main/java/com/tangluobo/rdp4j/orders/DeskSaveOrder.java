/* DeskSaveOrder.java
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

import com.tangluobo.rdp4j.orders.BoundsOrder;

public class DeskSaveOrder extends BoundsOrder {

	private int action = 0;
	private int offset = 0;

	/**
	 * 构造DeskSaveOrder实例
	 */
	public DeskSaveOrder() {
		super();
	}

	/**
	 * 获取Action
	 *
	 * @return 获取到的Action
	 */
	public int getAction() {
		return this.action;
	}

	/**
	 * 获取偏移量
	 *
	 * @return 获取到的偏移量
	 */
	public int getOffset() {
		return this.offset;
	}

	@Override
	public void reset() {
		super.reset();
		offset = 0;
		action = 0;
	}

	/**
	 * 设置Action
	 *
	 * @param action 参数
	 */
	public void setAction(int action) {
		this.action = action;
	}

	/**
	 * 设置偏移量
	 *
	 * @param offset 偏移量
	 */
	public void setOffset(int offset) {
		this.offset = offset;
	}
}

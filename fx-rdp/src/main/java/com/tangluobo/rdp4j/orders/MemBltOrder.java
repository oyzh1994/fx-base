/* MemBltOrder.java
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

import com.tangluobo.rdp4j.orders.ScreenBltOrder;

public class MemBltOrder extends ScreenBltOrder {

	private int cache_id = 0;
	private int cache_idx = 0;
	private int color_table = 0;

	/**
	 * 构造MemBltOrder实例
	 */
	public MemBltOrder() {
		super();
	}

	/**
	 * 获取缓存标识
	 *
	 * @return 获取到的缓存标识
	 */
	public int getCacheID() {
		return this.cache_id;
	}

	/**
	 * 获取缓存IDX
	 *
	 * @return 获取到的缓存IDX
	 */
	public int getCacheIDX() {
		return this.cache_idx;
	}

	/**
	 * 获取颜色表
	 *
	 * @return 获取到的颜色表
	 */
	public int getColorTable() {
		return this.color_table;
	}

	@Override
	public void reset() {
		super.reset();
		color_table = 0;
		cache_id = 0;
		cache_idx = 0;
	}

	/**
	 * 设置缓存标识
	 *
	 * @param cache_id 缓存标识
	 */
	public void setCacheID(int cache_id) {
		this.cache_id = cache_id;
	}

	/**
	 * 设置缓存IDX
	 *
	 * @param cache_idx 缓存idx
	 */
	public void setCacheIDX(int cache_idx) {
		this.cache_idx = cache_idx;
	}

	/**
	 * 设置颜色表
	 *
	 * @param color_table 颜色表
	 */
	public void setColorTable(int color_table) {
		this.color_table = color_table;
	}
}

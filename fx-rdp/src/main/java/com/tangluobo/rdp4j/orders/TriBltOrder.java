/* TriBltOrder.java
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

import com.tangluobo.rdp4j.orders.PatBltOrder;

public class TriBltOrder extends PatBltOrder {

	private int cache_id = 0;
	private int cache_idx = 0;
	private int color_table = 0;
	private int srcx = 0;
	private int srcy = 0;
	private int unknown = 0;

	/**
	 * 构造TriBltOrder实例
	 */
	public TriBltOrder() {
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

	/**
	 * 获取Unknown
	 *
	 * @return 获取到的Unknown
	 */
	public int getUnknown() {
		return this.unknown;
	}

	@Override
	public void reset() {
		super.reset();
		color_table = 0;
		cache_id = 0;
		cache_idx = 0;
		srcx = 0;
		srcy = 0;
		unknown = 0;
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

	/**
	 * 设置SrcX
	 *
	 * @param srcx 参数
	 */
	public void setSrcX(int srcx) {
		this.srcx = srcx; // corrected
	}

	/**
	 * 设置SrcY
	 *
	 * @param srcy 参数
	 */
	public void setSrcY(int srcy) {
		this.srcy = srcy; // corrected
	}

	/**
	 * 设置Unknown
	 *
	 * @param unknown 参数
	 */
	public void setUnknown(int unknown) {
		this.unknown = unknown;
	}
}

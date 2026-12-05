/* PatBltOrder.java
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

import com.tangluobo.rdp4j.orders.Brush;
import com.tangluobo.rdp4j.orders.DestBltOrder;

public class PatBltOrder extends DestBltOrder {

	private int bgcolor = 0;
	private com.tangluobo.rdp4j.orders.Brush brush = null;
	private int fgcolor = 0;

	/**
	 * 构造PatBltOrder实例
	 */
	public PatBltOrder() {
		super();
		brush = new com.tangluobo.rdp4j.orders.Brush();
	}

	/**
	 * 获取Background颜色
	 *
	 * @return 获取到的Background颜色
	 */
	public int getBackgroundColor() {
		return this.bgcolor;
	}

	/**
	 * 获取Brush
	 *
	 * @return 获取到的Brush
	 */
	public Brush getBrush() {
		return this.brush;
	}

	/**
	 * 获取Foreground颜色
	 *
	 * @return 获取到的Foreground颜色
	 */
	public int getForegroundColor() {
		return this.fgcolor;
	}

	@Override
	public void reset() {
		super.reset();
		bgcolor = 0;
		fgcolor = 0;
		brush.reset();
	}

	/**
	 * 设置Background颜色
	 *
	 * @param bgcolor 参数
	 */
	public void setBackgroundColor(int bgcolor) {
		this.bgcolor = bgcolor;
	}

	/**
	 * 设置Foreground颜色
	 *
	 * @param fgcolor 参数
	 */
	public void setForegroundColor(int fgcolor) {
		this.fgcolor = fgcolor;
	}
}

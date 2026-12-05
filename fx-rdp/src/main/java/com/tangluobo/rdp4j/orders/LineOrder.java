/* LineOrder.java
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
import com.tangluobo.rdp4j.orders.Pen;

public class LineOrder implements Order {

	com.tangluobo.rdp4j.orders.Pen pen = null;
	private int bgcolor = 0;
	private int endx = 0;
	private int endy = 0;
	private int mixmode = 0;
	private int opcode = 0;
	private int startx = 0;
	private int starty = 0;

	/**
	 * 构造LineOrder实例
	 */
	public LineOrder() {
		pen = new com.tangluobo.rdp4j.orders.Pen();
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
	 * 获取EndX
	 *
	 * @return 获取到的EndX
	 */
	public int getEndX() {
		return this.endx;
	}

	/**
	 * 获取EndY
	 *
	 * @return 获取到的EndY
	 */
	public int getEndY() {
		return this.endy;
	}

	/**
	 * 获取Mixmode
	 *
	 * @return 获取到的Mixmode
	 */
	public int getMixmode() {
		return this.mixmode;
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
	 * 获取Pen
	 *
	 * @return 获取到的Pen
	 */
	public Pen getPen() {
		return this.pen;
	}

	/**
	 * 获取StartX
	 *
	 * @return 获取到的StartX
	 */
	public int getStartX() {
		return this.startx;
	}

	/**
	 * 获取StartY
	 *
	 * @return 获取到的StartY
	 */
	public int getStartY() {
		return this.starty;
	}

	/**
	 * 重置
	 */
	public void reset() {
		mixmode = 0;
		startx = 0;
		starty = 0;
		endx = 0;
		endy = 0;
		bgcolor = 0;
		opcode = 0;
		pen.reset();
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
	 * 设置EndX
	 *
	 * @param endx 参数
	 */
	public void setEndX(int endx) {
		this.endx = endx;
	}

	/**
	 * 设置EndY
	 *
	 * @param endy 参数
	 */
	public void setEndY(int endy) {
		this.endy = endy;
	}

	/**
	 * 设置Mixmode
	 *
	 * @param mixmode 参数
	 */
	public void setMixmode(int mixmode) {
		this.mixmode = mixmode;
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
	 * 设置StartX
	 *
	 * @param startx 参数
	 */
	public void setStartX(int startx) {
		this.startx = startx;
	}

	/**
	 * 设置StartY
	 *
	 * @param starty 参数
	 */
	public void setStartY(int starty) {
		this.starty = starty;
	}
}

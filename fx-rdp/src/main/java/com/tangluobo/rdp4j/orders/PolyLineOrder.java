/* PolyLineOrder.java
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

public class PolyLineOrder implements Order {

	byte[] data = new byte[256];
	private int datasize = 0;
	private int fgcolor = 0;
	private int flags = 0;
	private int lines = 0;
	private int opcode = 0;
	private int x = 0;
	private int y = 0;

	/**
	 * 构造PolyLineOrder实例
	 */
	public PolyLineOrder() {
	}

	/**
	 * 获取数据
	 *
	 * @return 获取到的数据
	 */
	public byte[] getData() {
		return this.data;
	}

	/**
	 * 获取数据大小
	 *
	 * @return 获取到的数据大小
	 */
	public int getDataSize() {
		return this.datasize;
	}

	/**
	 * 获取Flags
	 *
	 * @return 获取到的Flags
	 */
	public int getFlags() {
		return this.flags;
	}

	/**
	 * 获取Foreground颜色
	 *
	 * @return 获取到的Foreground颜色
	 */
	public int getForegroundColor() {
		return this.fgcolor;
	}

	/**
	 * 获取Lines
	 *
	 * @return 获取到的Lines
	 */
	public int getLines() {
		return this.lines;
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
		flags = 0;
		fgcolor = 0;
		lines = 0;
		datasize = 0;
		opcode = 0;
		data = new byte[256];
	}

	/**
	 * 设置数据
	 *
	 * @param data 数据
	 */
	public void setData(byte[] data) {
		this.data = data;
	}

	/**
	 * 设置数据大小
	 *
	 * @param datasize 参数
	 */
	public void setDataSize(int datasize) {
		this.datasize = datasize;
	}

	/**
	 * 设置Flags
	 *
	 * @param flags 参数
	 */
	public void setFlags(int flags) {
		this.flags = flags;
	}

	/**
	 * 设置Foreground颜色
	 *
	 * @param fgcolor 参数
	 */
	public void setForegroundColor(int fgcolor) {
		this.fgcolor = fgcolor;
	}

	/**
	 * 设置Lines
	 *
	 * @param lines 参数
	 */
	public void setLines(int lines) {
		this.lines = lines;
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

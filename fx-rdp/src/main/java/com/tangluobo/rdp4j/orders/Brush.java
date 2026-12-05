/* Brush.java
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

public class Brush {

	private byte[] pattern = new byte[8];
	private int style = 0;
	private int xorigin = 0;
	private int yorigin = 0;

	/**
	 * 构造Brush实例
	 */
	public Brush() {
	}

	/**
	 * 获取模式
	 *
	 * @return 获取到的模式
	 */
	public byte[] getPattern() {
		return this.pattern;
	}

	/**
	 * 获取Style
	 *
	 * @return 获取到的Style
	 */
	public int getStyle() {
		return this.style;
	}

	/**
	 * 获取X原始值
	 *
	 * @return 获取到的X原始值
	 */
	public int getXOrigin() {
		return this.xorigin;
	}

	/**
	 * 获取Y原始值
	 *
	 * @return 获取到的Y原始值
	 */
	public int getYOrigin() {
		return this.yorigin;
	}

	/**
	 * 重置
	 */
	public void reset() {
		xorigin = 0;
		yorigin = 0;
		style = 0;
		pattern = new byte[8];
	}

	/**
	 * 设置模式
	 *
	 * @param pattern 模式
	 */
	public void setPattern(byte[] pattern) {
		this.pattern = pattern;
	}

	/**
	 * 设置Style
	 *
	 * @param style 参数
	 */
	public void setStyle(int style) {
		this.style = style;
	}

	/**
	 * 设置X原始值
	 *
	 * @param xorigin 参数
	 */
	public void setXOrigin(int xorigin) {
		this.xorigin = xorigin;
	}

	/**
	 * 设置Y原始值
	 *
	 * @param yorigin 参数
	 */
	public void setYOrigin(int yorigin) {
		this.yorigin = yorigin;
	}
}

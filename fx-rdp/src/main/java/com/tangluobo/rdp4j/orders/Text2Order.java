/* Text2Order.java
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

public class Text2Order implements Order {

	byte[] text = new byte[256];
	private int bgcolor = 0;
	private int boxbottom = 0;
	private int boxleft = 0;
	private int boxright = 0;
	private int boxtop = 0;
	private int clipbottom = 0;

	private int clipleft = 0;
	private int clipright = 0;
	private int cliptop = 0;
	private int fgcolor = 0;
	private int flags = 0;
	private int font = 0;
	private int length = 0;
	private int mixmode = 0;
	private int opcode = 0;
	private int unknown = 0;

	private int x = 0;
	private int y = 0;

	/**
	 * 构造Text2Order实例
	 */
	public Text2Order() {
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
	 * 获取BoxBottom
	 *
	 * @return 获取到的BoxBottom
	 */
	public int getBoxBottom() {
		return this.boxbottom;
	}

	/**
	 * 获取BoxLeft
	 *
	 * @return 获取到的BoxLeft
	 */
	public int getBoxLeft() {
		return this.boxleft;
	}

	/**
	 * 获取BoxRight
	 *
	 * @return 获取到的BoxRight
	 */
	public int getBoxRight() {
		return this.boxright;
	}

	/**
	 * 获取BoxTop
	 *
	 * @return 获取到的BoxTop
	 */
	public int getBoxTop() {
		return this.boxtop;
	}

	/**
	 * 获取ClipBottom
	 *
	 * @return 获取到的ClipBottom
	 */
	public int getClipBottom() {
		return this.clipbottom;
	}

	/**
	 * 获取ClipLeft
	 *
	 * @return 获取到的ClipLeft
	 */
	public int getClipLeft() {
		return this.clipleft;
	}

	/**
	 * 获取ClipRight
	 *
	 * @return 获取到的ClipRight
	 */
	public int getClipRight() {
		return this.clipright;
	}

	/**
	 * 获取ClipTop
	 *
	 * @return 获取到的ClipTop
	 */
	public int getClipTop() {
		return this.cliptop;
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
	 * 获取字体
	 *
	 * @return 获取到的字体
	 */
	public int getFont() {
		return this.font;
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
	 * 获取长度
	 *
	 * @return 获取到的长度
	 */
	public int getLength() {
		return this.length;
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
		return opcode;
	}

	/**
	 * 获取文本
	 *
	 * @return 获取到的文本
	 */
	public byte[] getText() {
		return this.text;
	}

	/**
	 * 获取Unknown
	 *
	 * @return 获取到的Unknown
	 */
	public int getUnknown() {
		return this.unknown;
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
		font = 0;
		flags = 0;
		mixmode = 0;
		unknown = 0;
		fgcolor = 0;
		bgcolor = 0;
		clipleft = 0;
		cliptop = 0;
		clipright = 0;
		clipbottom = 0;
		boxleft = 0;
		boxtop = 0;
		boxright = 0;
		boxbottom = 0;
		x = 0;
		y = 0;
		length = 0;
		opcode = 0;
		text = new byte[256];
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
	 * 设置BoxBottom
	 *
	 * @param boxbottom 参数
	 */
	public void setBoxBottom(int boxbottom) {
		this.boxbottom = boxbottom;
	}

	/**
	 * 设置BoxLeft
	 *
	 * @param boxleft 参数
	 */
	public void setBoxLeft(int boxleft) {
		this.boxleft = boxleft;
	}

	/**
	 * 设置BoxRight
	 *
	 * @param boxright 参数
	 */
	public void setBoxRight(int boxright) {
		this.boxright = boxright;
	}

	/**
	 * 设置BoxTop
	 *
	 * @param boxtop 参数
	 */
	public void setBoxTop(int boxtop) {
		this.boxtop = boxtop;
	}

	/**
	 * 设置ClipBottom
	 *
	 * @param clipbottom 参数
	 */
	public void setClipBottom(int clipbottom) {
		this.clipbottom = clipbottom;
	}

	/**
	 * 设置ClipLeft
	 *
	 * @param clipleft 参数
	 */
	public void setClipLeft(int clipleft) {
		this.clipleft = clipleft;
	}

	/**
	 * 设置ClipRight
	 *
	 * @param clipright 参数
	 */
	public void setClipRight(int clipright) {
		this.clipright = clipright;
	}

	/**
	 * 设置ClipTop
	 *
	 * @param cliptop 参数
	 */
	public void setClipTop(int cliptop) {
		this.cliptop = cliptop;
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
	 * 设置字体
	 *
	 * @param font 字体
	 */
	public void setFont(int font) {
		this.font = font;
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
	 * 设置长度
	 *
	 * @param length 长度
	 */
	public void setLength(int length) {
		this.length = length;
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
	 * @param name 名称
	 */
	public void setOpcode(int name) {
		opcode = name;
	}

	/**
	 * 设置文本
	 *
	 * @param text 文本
	 */
	public void setText(byte[] text) {
		this.text = text;
	}

	/**
	 * 设置Unknown
	 *
	 * @param unknown 参数
	 */
	public void setUnknown(int unknown) {
		this.unknown = unknown;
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

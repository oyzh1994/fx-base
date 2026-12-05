/* TypeHandler.java
 * Component: ProperJavaRDP
 * 
 * Revision: $Revision: 1.1 $
 * Author: $Author: brett $
 * Date: $Date: 2011/11/28 14:13:42 $
 *
 * Copyright (c) 2005 Propero Limited
 *
 * Purpose: 
 */
package com.tangluobo.rdp4j.rdp5.cliprdr;

import com.tangluobo.rdp4j.Packet;
import com.tangluobo.rdp4j.RdesktopException;
import com.tangluobo.rdp4j.rdp5.cliprdr.ClipInterface;

import java.io.IOException;

public abstract class TypeHandler {

	/*
	 * Clipboard constants, "borrowed" from GCC system headers in the w32 cross
	 * compiler
	 */

	public static final int CF_BITMAP = 2;
	public static final int CF_DIB = 8;
	public static final int CF_DIF = 5;
	public static final int CF_DSPBITMAP = 130;
	public static final int CF_DSPENHMETAFILE = 142;
	public static final int CF_DSPMETAFILEPICT = 131;
	public static final int CF_DSPTEXT = 129;
	public static final int CF_ENHMETAFILE = 14;
	public static final int CF_GDIOBJFIRST = 768;
	public static final int CF_GDIOBJLAST = 1023;
	public static final int CF_HDROP = 15;
	public static final int CF_LOCALE = 16;
	public static final int CF_MAX = 17;
	public static final int CF_METAFILEPICT = 3;
	public static final int CF_OEMTEXT = 7;
	public static final int CF_OWNERDISPLAY = 128;
	public static final int CF_PALETTE = 9;
	public static final int CF_PENDATA = 10;
	public static final int CF_PRIVATEFIRST = 512;
	public static final int CF_PRIVATELAST = 767;
	public static final int CF_RIFF = 11;
	public static final int CF_SYLK = 4;
	// Format constants
	public static final int CF_TEXT = 1;
	public static final int CF_TIFF = 6;
	public static final int CF_UNICODETEXT = 13;
	public static final int CF_WAVE = 12;

	/**
	 * 格式化Valid
	 *
	 * @param format 格式
	 * @return 是否满足条件
	 */
	public abstract boolean formatValid(int format);

	/**
	 * 处理数据
	 *
	 * @param data 数据
	 * @param length 长度
	 * @param c 参数
	 */
	public abstract void handleData(Packet data, int length, ClipInterface c);

	/**
	 * 判断是否mime类型Valid
	 *
	 * @param mimeType mime类型
	 * @return 是否满足条件
	 */
	public abstract boolean mimeTypeValid(String mimeType);

	/**
	 * 获取名称
	 *
	 * @return 结果字符串
	 */
	public abstract String name();

	/**
	 * 获取preferred格式
	 *
	 * @return 处理结果
	 */
	public abstract int preferredFormat();

	/**
	 * Encode the local clipboard text for transmission to the server.
	 *
	 * @param localText current local clipboard text, never null
	 * @param c         channel to send through
	 */
	public abstract void send_data(String localText, ClipInterface c) throws RdesktopException, IOException;
}

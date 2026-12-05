/* TypeHandlerList.java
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

import java.util.ArrayList;
import java.util.Iterator;

public class TypeHandlerList {

	ArrayList handlers = new ArrayList();
	private int count;

	/**
	 * 构造TypeHandlerList实例
	 */
	public TypeHandlerList() {
		count = 0;
	}

	/**
	 * 添加
	 *
	 * @param t 参数
	 */
	public void add(TypeHandler t) {
		if (t != null) {
			handlers.add(t);
			count++;
		}
	}

	/**
	 * 统计
	 *
	 * @return 处理结果
	 */
	public int count() {
		return count;
	}

	/**
	 * 获取First
	 *
	 * @return 获取到的First
	 */
	public TypeHandler getFirst() {
		if (count > 0)
			return (TypeHandler) handlers.get(0);
		else
			return null;
	}

	/**
	 * 获取处理器For格式
	 *
	 * @param format 格式
	 * @return 获取到的处理器For格式
	 */
	public TypeHandler getHandlerForFormat(int format) {
		TypeHandler handler = null;
		for (Iterator i = handlers.iterator(); i.hasNext();) {
			handler = (TypeHandler) i.next();
			if ((handler != null) && handler.formatValid(format))
				return handler;
		}
		return null;
	}

	/**
	 * 获取iterator
	 *
	 * @return 处理结果
	 */
	public Iterator iterator() {
		return handlers.iterator();
	}
}

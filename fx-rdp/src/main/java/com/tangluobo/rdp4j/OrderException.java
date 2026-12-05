/* OrderException.java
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
package com.tangluobo.rdp4j;

import com.tangluobo.rdp4j.RdesktopException;

public class OrderException extends RdesktopException {
	private static final long serialVersionUID = 6364281713782083731L;

	/**
	 * 构造OrderException实例
	 */
	public OrderException() {
		super();
	}

	/**
	 * 构造OrderException实例
	 *
	 * @param message 消息
	 * @param cause 异常
	 */
	public OrderException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * 构造OrderException实例
	 *
	 * @param message 消息
	 */
	public OrderException(String message) {
		super(message);
	}

	/**
	 * 构造OrderException实例
	 *
	 * @param cause 异常
	 */
	public OrderException(Throwable cause) {
		super(cause);
	}
}

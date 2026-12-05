/* 
 * General RDP related exception.
 *
 * Copyright (c) 2005 Propero Limited
 * Copyright (c) 2017 SSHTools Limited
 */
package com.tangluobo.rdp4j;

public class RdesktopException extends Exception {

	private static final long serialVersionUID = 6735403404532243398L;

	/**
	 * 构造RdesktopException实例
	 */
	public RdesktopException() {
		super();
	}

	/**
	 * 构造RdesktopException实例
	 *
	 * @param message 消息
	 */
	public RdesktopException(String message) {
		super(message);
	}

	/**
	 * 构造RdesktopException实例
	 *
	 * @param message 消息
	 * @param cause 异常
	 */
	public RdesktopException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * 构造RdesktopException实例
	 *
	 * @param cause 异常
	 */
	public RdesktopException(Throwable cause) {
		super(cause);
	}

}

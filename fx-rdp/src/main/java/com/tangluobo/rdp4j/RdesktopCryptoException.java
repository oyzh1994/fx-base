package com.tangluobo.rdp4j;

import com.tangluobo.rdp4j.RdesktopException;

public class RdesktopCryptoException extends RdesktopException {
	private static final long serialVersionUID = -6250374432272784769L;

	/**
	 * 构造RdesktopCryptoException实例
	 */
	public RdesktopCryptoException() {
		super();
	}

	/**
	 * 构造RdesktopCryptoException实例
	 *
	 * @param message 消息
	 * @param cause 异常
	 */
	public RdesktopCryptoException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * 构造RdesktopCryptoException实例
	 *
	 * @param message 消息
	 */
	public RdesktopCryptoException(String message) {
		super(message);
	}

	/**
	 * 构造RdesktopCryptoException实例
	 *
	 * @param cause 异常
	 */
	public RdesktopCryptoException(Throwable cause) {
		super(cause);
	}
}

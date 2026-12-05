package com.tangluobo.rdp4j.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface IO {
	/**
	 * 关闭IO
	 *
	 * @throws IOException 异常
	 */
	void closeIO() throws IOException;

	/**
	 * Configure the transport for interactive traffic before its streams are opened.
	 * Implementations without a socket can safely ignore this hint.
	 *
	 * @param lowLatency lowLatency
	 */
	default void setLowLatency(boolean lowLatency) throws IOException {
	}

	/**
	 * 获取输入流
	 *
	 * @return 获取到的输入流
	 * @throws IOException 异常
	 */
	InputStream getInputStream() throws IOException;

	/**
	 * 获取输出流
	 *
	 * @return 获取到的输出流
	 * @throws IOException 异常
	 */
	OutputStream getOutputStream() throws IOException;

	/**
	 * 获取Public键
	 *
	 * @return 获取到的Public键
	 */
	byte[] getPublicKey();
	
	/**
	 * 获取地址
	 *
	 * @return 获取到的地址
	 */
	String getAddress();
}

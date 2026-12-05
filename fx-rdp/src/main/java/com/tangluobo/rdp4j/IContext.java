package com.tangluobo.rdp4j;

import java.io.IOException;

public interface IContext {
	
	public enum ReadyType {
		INPUT, DISPLAY
	}
	
	
	/**
	 * 执行dispose处理
	 */
	void dispose();

	/**
	 * 执行错误处理
	 *
	 * @param e 异常
	 * @param dispose 参数
	 */
	void error(Exception e, boolean dispose);

	/**
	 * 加载License
	 *
	 * @return 结果集合
	 * @throws IOException 异常
	 */
	byte[] loadLicense() throws IOException;

	/**
	 * 保存License
	 *
	 * @param license 参数
	 * @throws IOException 异常
	 */
	void saveLicense(byte[] license) throws IOException;

	/**
	 * 执行screenResized处理
	 *
	 * @param width 宽度
	 * @param height 高度
	 * @param clientInitiated 客户端Initiated
	 */
	void screenResized(int width, int height, boolean clientInitiated);

	/**
	 * 设置LoggedOn
	 */
	void setLoggedOn();

	/**
	 * 执行toggleFullScreen处理
	 */
	void toggleFullScreen();

	/**
	 * 执行ready处理
	 *
	 * @param ready 参数
	 */
	void ready(ReadyType ready);
}
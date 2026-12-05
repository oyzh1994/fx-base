package com.tangluobo.rdp4j;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;

public class DefaultGSSCallback implements CallbackHandler {
	private String username = null;
	private String password = null;

	/**
	 * 构造DefaultGSSCallback实例
	 *
	 * @param username 参数
	 */
	public DefaultGSSCallback(String username) {
		this.username = username;
	}

	/**
	 * 获取Username
	 *
	 * @return 获取到的Username
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * 获取密码
	 *
	 * @return 获取到的密码
	 */
	public String getPassword() {
		return password;
	}

	/**
	 * 设置用户
	 *
	 * @param uname 参数
	 */
	public void setUser(String uname) {
		username = uname;
	}

	/**
	 * 设置密码
	 *
	 * @param pword 参数
	 */
	public void setPassword(String pword) {
		password = pword;
	}

	@Override
	public void handle(Callback[] callbacks) {
		Callback cl = callbacks[0];
		if (cl instanceof NameCallback) {
			((NameCallback) cl).setName(username);
		}
		if (cl instanceof PasswordCallback && password != null) {
			((PasswordCallback) cl).setPassword(password.toCharArray());
		}
	}
}

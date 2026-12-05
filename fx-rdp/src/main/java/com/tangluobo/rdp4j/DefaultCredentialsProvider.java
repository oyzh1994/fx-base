package com.tangluobo.rdp4j;

import com.tangluobo.rdp4j.CredentialProvider;

import java.util.ArrayList;
import java.util.List;

public class DefaultCredentialsProvider implements CredentialProvider {
	private String domain;
	private String username;
	private char[] password;

	/**
	 * 构造DefaultCredentialsProvider实例
	 */
	public DefaultCredentialsProvider() {
	}

	/**
	 * 构造DefaultCredentialsProvider实例
	 *
	 * @param domain 参数
	 * @param username 参数
	 */
	public DefaultCredentialsProvider(String domain, String username) {
		super();
		this.domain = domain;
		this.username = username;
	}

	/**
	 * 构造DefaultCredentialsProvider实例
	 *
	 * @param domain 参数
	 * @param username 参数
	 * @param password 密码
	 */
	public DefaultCredentialsProvider(String domain, String username, char[] password) {
		super();
		this.domain = domain;
		this.username = username;
		this.password = password;
	}

	/**
	 * 获取Domain
	 *
	 * @return 获取到的Domain
	 */
	public String getDomain() {
		return domain;
	}

	/**
	 * 设置Domain
	 *
	 * @param domain 参数
	 */
	public void setDomain(String domain) {
		this.domain = domain;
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
	 * 设置Username
	 *
	 * @param username 参数
	 */
	public void setUsername(String username) {
		this.username = username;
	}

	/**
	 * 获取密码
	 *
	 * @return 获取到的密码
	 */
	public char[] getPassword() {
		return password;
	}

	/**
	 * 设置密码
	 *
	 * @param password 密码
	 */
	public void setPassword(char[] password) {
		this.password = password;
	}

	@Override
	public List<String> getCredentials(String scope, int attempts, CredentialType... types) {
		List<String> c = new ArrayList<>();
		for (CredentialType t : types) {
			switch (t) {
			case DOMAIN:
				c.add(domain);
				break;
			case USERNAME:
				c.add(username);
				break;
			case PASSWORD:
				c.add(password == null ? null : new String(password));
				break;
			}
		}
		return c;
	}
}

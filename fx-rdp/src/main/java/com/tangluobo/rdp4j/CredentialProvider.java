package com.tangluobo.rdp4j;

import java.util.List;

public interface CredentialProvider {
	public enum CredentialType {
		DOMAIN, USERNAME, PASSWORD
	}

	/**
	 * 获取Credentials
	 *
	 * @param scope 作用域
	 * @param attempts 参数
	 * @param types 参数
	 * @return 获取到的Credentials
	 */
	List<String> getCredentials(String scope, int attempts, CredentialType... types);
}

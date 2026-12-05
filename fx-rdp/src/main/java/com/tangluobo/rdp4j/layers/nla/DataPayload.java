package com.tangluobo.rdp4j.layers.nla;

import java.io.IOException;

interface DataPayload {
	/**
	 * 写入
	 *
	 * @return 结果集合
	 * @throws IOException 异常
	 */
	byte[] write() throws IOException;
}
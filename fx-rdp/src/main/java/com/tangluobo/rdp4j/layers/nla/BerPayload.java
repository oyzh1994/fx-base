package com.tangluobo.rdp4j.layers.nla;

import com.tangluobo.rdp4j.jasn1.ber.types.BerType;

import java.io.IOException;

interface BerPayload {
	/**
	 * 写入
	 *
	 * @return 处理结果
	 * @throws IOException 异常
	 */
	BerType write() throws IOException;
}
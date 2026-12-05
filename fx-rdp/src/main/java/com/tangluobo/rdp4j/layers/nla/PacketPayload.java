package com.tangluobo.rdp4j.layers.nla;

import com.tangluobo.rdp4j.Packet;

import java.io.IOException;

interface PacketPayload {
	/**
	 * 写入
	 *
	 * @return 处理结果
	 * @throws IOException 异常
	 */
	Packet write() throws IOException;
	
	/**
	 * 读取
	 *
	 * @param packet 数据包
	 * @throws IOException 异常
	 */
	void read(Packet packet) throws IOException;
}
package com.tangluobo.rdp4j.layers.nla;

import com.tangluobo.rdp4j.Packet;

public class NTLMPacket extends Packet {
	/**
	 * 构造NTLMPacket实例
	 *
	 * @param data 数据
	 */
	public NTLMPacket(byte[] data) {
		super(data);
	}

	/**
	 * 构造NTLMPacket实例
	 *
	 * @param capacity 容量
	 */
	public NTLMPacket(int capacity) {
		super(capacity);
	}

	/**
	 * 设置偏移量数组
	 *
	 * @param offset 偏移量
	 * @param data 数据
	 * @return 处理结果
	 */
	public int setOffsetArray(int offset, byte[] data) {
        int length = (data != null) ? data.length : 0;
//        if (length == 0) return;
        setLittleEndian16(length);
        setLittleEndian16(length);
        setLittleEndian32(offset);
        if(length > 0)
        	copyFromByteArray(data, 0, offset, length);
        return data.length;
    }

	/**
	 * 获取偏移量数组
	 *
	 * @return 获取到的偏移量数组
	 */
	public byte[] getOffsetArray() {
		int len = getLittleEndian16();
		getLittleEndian16(); // TODO why?
		int off = getLittleEndian32();
		byte[] b = new byte[len];
		copyToByteArray(b, 0, off, b.length);
		return b;
	}
}

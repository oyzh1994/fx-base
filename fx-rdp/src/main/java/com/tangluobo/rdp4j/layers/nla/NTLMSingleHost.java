package com.tangluobo.rdp4j.layers.nla;

import com.tangluobo.rdp4j.Packet;

import java.io.IOException;
import java.util.Arrays;

public class NTLMSingleHost implements com.tangluobo.rdp4j.layers.nla.PacketPayload {
	public static final int LENGTH = 48;
	private byte[] customData;
	private byte[] machineId;

	@Override
	public Packet write() throws IOException {
		Packet p = new Packet(LENGTH);
		p.setLittleEndian32(LENGTH);
		p.setLittleEndian32(0); // z4
		if (customData == null)
			p.incrementPosition(8);
		else
			p.copyFromByteArray(customData, 0, p.getPosition(), 8);
		if (machineId == null)
			p.incrementPosition(32);
		else
			p.copyFromByteArray(machineId, 0, p.getPosition(), 32);
		return p;
	}

	@Override
	public void read(Packet packet) throws IOException {
		int size = packet.getLittleEndian32();
		if (size < LENGTH)
			throw new IOException("Invalid SINGLE_HOST_DATA size: " + size);
		packet.getLittleEndian32(); // z4
		customData = new byte[8];
		packet.copyToByteArray(customData, 0, packet.getPosition(), 8);
		packet.incrementPosition(8);
		machineId = new byte[32];
		packet.copyToByteArray(machineId, 0, packet.getPosition(), 32);
		packet.incrementPosition(32);
	}

	/**
	 * 获取Custom数据
	 *
	 * @return 获取到的Custom数据
	 */
	public byte[] getCustomData() {
		return customData;
	}

	/**
	 * 设置Custom数据
	 *
	 * @param customData custom数据
	 */
	public void setCustomData(byte[] customData) {
		this.customData = customData;
	}

	/**
	 * 获取Machine标识
	 *
	 * @return 获取到的Machine标识
	 */
	public byte[] getMachineId() {
		return machineId;
	}

	/**
	 * 设置Machine标识
	 *
	 * @param machineId machine标识
	 */
	public void setMachineId(byte[] machineId) {
		this.machineId = machineId;
	}

	@Override
	public String toString() {
		return "NTLMSingleHost [customData=" + Arrays.toString(customData) + ", machineId=" + Arrays.toString(machineId) + "]";
	}
}

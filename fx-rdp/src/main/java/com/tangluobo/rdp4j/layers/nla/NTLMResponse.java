package com.tangluobo.rdp4j.layers.nla;

import java.util.Locale;

import cn.oyzh.common.log.JulLog;
import com.tangluobo.rdp4j.Packet;

import java.io.IOException;
import java.util.Arrays;

public class NTLMResponse implements PacketPayload {
	private com.tangluobo.rdp4j.layers.nla.NTLMState state;

	/**
	 * 构造NTLMResponse实例
	 *
	 * @param state 状态
	 */
	public NTLMResponse(NTLMState state) {
		this.state = state;
	}

	@Override
	public Packet write() throws IOException {
		throw new UnsupportedOperationException();
	}

	@Override
	public void read(Packet packet) throws IOException {
		NTLMPacket ntlmp = (NTLMPacket) packet;
		byte[] sig = new byte[NTLM.SIG.length];
		ntlmp.copyToByteArray(sig, 0, 0, sig.length);
		ntlmp.incrementPosition(NTLM.SIG.length);
		ntlmp.getLittleEndian32(); // message type
		if (!Arrays.equals(sig, NTLM.SIG))
			throw new IOException("Does not appear to be an NTLM response.");
		byte[] data = ntlmp.getOffsetArray();
		state.setFlags(ntlmp.getLittleEndian32());
		if ((state.getFlags() & NTLM.NTLMSSP_REQUEST_TARGET) == 0)
			state.setTarget(null);
		else
			state.setTarget(state.getDecodedString(data));
		byte[] challenge = new byte[8];
		ntlmp.copyToByteArray(challenge, 0, ntlmp.getPosition(), 8);
		state.setChallenge(challenge);
		ntlmp.incrementPosition(8);
		ntlmp.fill(8); // reserved
		if ((state.getFlags() & NTLM.NTLMSSP_NEGOTIATE_TARGET_INFO) != 0) {
			byte[] avBytes = ntlmp.getOffsetArray();
			state.setAvPairs(avBytes.length == 0 ? null : new NTLMAVPairs(avBytes));
			JulLog.debug(String.format(Locale.ROOT, "NTLM Target Info : %s", state.getAvPairs()));
		}
		if ((state.getFlags() & NTLM.NTLMSSP_NEGOTIATE_VERSION) != 0) {
			Packet p = new Packet(8);
			ntlmp.copyToPacket(p, ntlmp.getPosition(), 0, p.capacity());
			ntlmp.incrementPosition(8);
			// Challenge中的Version描述服务器，不能覆盖客户端自身版本。
			NTLMVersion serverVersion = new NTLMVersion();
			serverVersion.read(p);
			JulLog.debug(String.format(Locale.ROOT, "NTLM Server Version : %s", serverVersion));
		}
	}
}

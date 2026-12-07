package com.tangluobo.rdp4j.rdp5.display;

import java.util.Locale;

import com.tangluobo.rdp4j.Packet;
import com.tangluobo.rdp4j.RdesktopException;
import com.tangluobo.rdp4j.SecurityType;
import com.tangluobo.rdp4j.layers.Secure;
import com.tangluobo.rdp4j.rdp5.VChannel;
import com.tangluobo.rdp4j.rdp5.VChannels;
import com.tangluobo.rdp4j.rdp5.display.MonitorLayout;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.util.Collection;

public class DisplayControlChannel extends VChannel {
	final static int DISPLAYCONTROL_PDU_TYPE_CAPS = 0x00000005;
	final static int DISPLAYCONTROL_PDU_TYPE_CAPS_LEN = 12;
	final static int DISPLAYCONTROL_PDU_TYPE_MONITOR_LAYOUT = 0x00000002;
	final static int DISPLAYCONTROL_PDU_TYPE_MONITOR_LAYOUT_LEN = 12;
	private int maxMonitorAreaFactorA;
	private int maxMonitorAreaFactorB;
	private int maxNumMonitors;

	@Override
	public int flags() {
		// TODO no idea
		return VChannels.CHANNEL_OPTION_INITIALIZED | VChannels.CHANNEL_OPTION_ENCRYPT_RDP | VChannels.CHANNEL_OPTION_COMPRESS_RDP
				| VChannels.CHANNEL_OPTION_SHOW_PROTOCOL;
	}

	/**
	 * 获取最大值区域
	 *
	 * @return 获取到的最大值区域
	 */
	public long getMaxArea() {
		return maxNumMonitors * maxMonitorAreaFactorA * maxMonitorAreaFactorB;
	}

	/**
	 * 获取最大值Monitor区域因子
	 *
	 * @return 获取到的最大值Monitor区域因子
	 */
	public int getMaxMonitorAreaFactorA() {
		return maxMonitorAreaFactorA;
	}

	/**
	 * 获取最大值Monitor区域因子B
	 *
	 * @return 获取到的最大值Monitor区域因子B
	 */
	public int getMaxMonitorAreaFactorB() {
		return maxMonitorAreaFactorB;
	}

	/**
	 * 获取最大值数值Monitors
	 *
	 * @return 获取到的最大值数值Monitors
	 */
	public int getMaxNumMonitors() {
		return maxNumMonitors;
	}

	/**
	 * 判断是否为Initialised
	 *
	 * @return 是否满足条件
	 */
	public boolean isInitialised() {
		return maxNumMonitors > 0;
	}

	@Override
	public String name() {
		return "Microsoft::Windows::RDS::DisplayControl";
	}

	@Override
	public void process(Packet data) throws RdesktopException, IOException {
		data.getLittleEndian32();
		int type = data.getLittleEndian32();
		switch (type) {
		case DISPLAYCONTROL_PDU_TYPE_CAPS:
			maxNumMonitors = data.getLittleEndian32();
			maxMonitorAreaFactorA = data.getLittleEndian32();
			maxMonitorAreaFactorB = data.getLittleEndian32();
			break;
		default:
			throw new RdesktopException(
					"Expected DISPLAYCONTROL_PDU_TYPE_CAPS (" + DISPLAYCONTROL_PDU_TYPE_CAPS + ") but got " + type);
		}
	}

	/**
	 * 发送Display控件Caps
	 *
	 * @param layout 参数
	 * @throws RdesktopException 异常
	 * @throws IOException 异常
	 * @throws InvalidKeyException 异常
	 * @throws IllegalBlockSizeException 异常
	 * @throws BadPaddingException 异常
	 */
	public void sendDisplayControlCaps(Collection<MonitorLayout> layout)
			throws RdesktopException, IOException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
		if (maxNumMonitors == 0)
			throw new RdesktopException("Never recieved monitor layout from server.");
		long area = 0;
		for (MonitorLayout l : layout) {
			area += l.getArea();
		}
		if (area > getMaxArea()) {
			throw new RdesktopException(String.format(Locale.ROOT, "%s exceeds maximum area supported by server (%d)", area, getMaxArea()));
		}
		int totLen = DISPLAYCONTROL_PDU_TYPE_MONITOR_LAYOUT_LEN + (40 * layout.size());
		Packet p = super.init(totLen);
		p.setLittleEndian16(DISPLAYCONTROL_PDU_TYPE_MONITOR_LAYOUT_LEN);
		p.setLittleEndian32(0);
		p.setLittleEndian32(DISPLAYCONTROL_PDU_TYPE_MONITOR_LAYOUT);
		p.setLittleEndian32(40);
		p.setLittleEndian32(layout.size());
		for (MonitorLayout l : layout) {
			l.writer(p);
		}
		p.markEnd();
		secure.send_to_channel(p, state.getSecurityType() == SecurityType.STANDARD ? Secure.SEC_ENCRYPT : 0, this.mcs_id());
	}
}

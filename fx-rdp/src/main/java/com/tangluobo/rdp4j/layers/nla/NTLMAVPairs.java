package com.tangluobo.rdp4j.layers.nla;

import java.util.Locale;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import com.tangluobo.rdp4j.Packet;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Date;

public class NTLMAVPairs implements com.tangluobo.rdp4j.layers.nla.PacketPayload {
	//
	public final static int MSV_AV_EOL = 0x0000;
	public final static int MSV_AV_NB_COMPUTER_NAME = 0x0001;
	public final static int MSV_AV_NB_DOMAIN_NAME = 0x0002;
	public final static int MSV_AV_DNS_COMPUTER_NAME = 0x0003;
	public final static int MSV_AV_DNS_DOMAIN_NAME = 0x0004;
	public final static int MSV_AV_DNS_TREE_NAME = 0x0005;
	public final static int MSV_AV_FLAGS = 0x0006;
	public final static int MSV_AV_TIMESTAMP = 0x0007;
	public final static int MSV_AV_SINGLE_HOST = 0x0008;
	public final static int MSV_AV_TARGET_NAME = 0x0009;
	public final static int MSV_AV_CHANNEL_BINDINGS = 0x000A;
	//
	public final static int MSV_AV_FLAG_CONSTAINRAINED = 0x00000001;
	public final static int MSV_AV_FLAG_INTEGRITY = 0x00000002;
	public final static int MSV_AV_FLAG_SPN = 0x00000004;
	//
	private String nbComputerName;
	private String nbDomainName;
	private String dnsComputerName;
	private String dnsDomainName;
	private String dnsTreeName;
	private int flags;
	private long timestamp;
	private Long timestampFileTime;
	private com.tangluobo.rdp4j.layers.nla.NTLMSingleHost singleHost;
	private String targetName;
	private byte[] channelHash;

	/**
	 * 构造NTLMAVPairs实例
	 *
	 * @param data 数据
	 * @throws IOException 异常
	 */
	public NTLMAVPairs(byte[] data) throws IOException {
		Packet pkt = new Packet(data);
		pkt.setPosition(0);
		read(pkt);
	}

	@Override
	public Packet write() throws IOException {
		Packet packet = new Packet(1024);
		// Rebuild AuthenticateTargetInfo in the same canonical order as Windows/
		// FreeRDP. AV_PAIR order is nominally flexible, but some SSPI versions
		// validate this token more strictly than the wire description requires.
		for (int avId : new int[] { MSV_AV_NB_DOMAIN_NAME, MSV_AV_NB_COMPUTER_NAME, MSV_AV_DNS_DOMAIN_NAME,
				MSV_AV_DNS_COMPUTER_NAME, MSV_AV_DNS_TREE_NAME, MSV_AV_TIMESTAMP, MSV_AV_FLAGS, MSV_AV_SINGLE_HOST,
				MSV_AV_CHANNEL_BINDINGS, MSV_AV_TARGET_NAME, }) {
			byte[] data = null;
			switch (avId) {
			case MSV_AV_NB_COMPUTER_NAME:
				if (StringUtil.isNotBlank(nbComputerName))
					data = nbComputerName.getBytes(com.tangluobo.rdp4j.layers.nla.NTLMState.UNICODE_ENCODING);
				break;
			case MSV_AV_NB_DOMAIN_NAME:
				if (StringUtil.isNotBlank(nbDomainName))
					data = nbDomainName.getBytes(com.tangluobo.rdp4j.layers.nla.NTLMState.UNICODE_ENCODING);
				break;
			case MSV_AV_DNS_COMPUTER_NAME:
				if (StringUtil.isNotBlank(dnsComputerName))
					data = dnsComputerName.getBytes(com.tangluobo.rdp4j.layers.nla.NTLMState.UNICODE_ENCODING);
				break;
			case MSV_AV_DNS_DOMAIN_NAME:
				if (StringUtil.isNotBlank(dnsDomainName))
					data = dnsDomainName.getBytes(com.tangluobo.rdp4j.layers.nla.NTLMState.UNICODE_ENCODING);
				break;
			case MSV_AV_DNS_TREE_NAME:
				if (StringUtil.isNotBlank(dnsTreeName))
					data = dnsTreeName.getBytes(com.tangluobo.rdp4j.layers.nla.NTLMState.UNICODE_ENCODING);
				break;
			case MSV_AV_FLAGS:
				if (flags > 0) {
					packet.setLittleEndian16(MSV_AV_FLAGS);
					packet.setLittleEndian16(4);
					packet.setLittleEndian32(flags);
				}
				break;
			case MSV_AV_TIMESTAMP:
				if (timestampFileTime != null) {
					packet.setLittleEndian16(MSV_AV_TIMESTAMP);
					packet.setLittleEndian16(8);
					// Preserve every 100-nanosecond digit from the server. Converting
					// FILETIME to milliseconds and back changes the NTLMv2 proof input.
					packet.setLittleEndian64(timestampFileTime);
				}
				break;
			case MSV_AV_SINGLE_HOST:
				if (singleHost != null) {
					data = singleHost.write().getBytes();
				}
				break;
			case MSV_AV_TARGET_NAME:
				if (StringUtil.isNotBlank(targetName))
					data = targetName.getBytes(com.tangluobo.rdp4j.layers.nla.NTLMState.UNICODE_ENCODING);
				break;
			case MSV_AV_CHANNEL_BINDINGS:
				data = channelHash;
				break;
			default:
				continue;
			}
			if (data != null) {
				packet.setLittleEndian16(avId);
				packet.setLittleEndian16(data.length);
				packet.setArray(data);
			}
		}
		packet.setLittleEndian16(MSV_AV_EOL);
		packet.setLittleEndian16(0);
		packet.markEnd();
		return packet;
	}

	/**
	 * 重置
	 */
	public void reset() {
		nbComputerName = null;
		nbDomainName = null;
		dnsComputerName = null;
		dnsDomainName = null;
		dnsTreeName = null;
		flags = 0;
		timestamp = 0;
		timestampFileTime = null;
		singleHost = null;
		targetName = null;
		channelHash = null;
	}

	@Override
	public void read(Packet packet) throws IOException {
		while (true) {
			int id = packet.getLittleEndian16();
			JulLog.debug(String.format(Locale.ROOT, "Read %s (%d, %02x)", toName(id), id, id));
			switch (id) {
			case MSV_AV_EOL:
				if (packet.getLittleEndian16() != 0)
					throw new IOException("Protocol error.");
				return;
			case MSV_AV_NB_COMPUTER_NAME:
				nbComputerName = readUnicodeString(packet, packet.getLittleEndian16());
				break;
			case MSV_AV_NB_DOMAIN_NAME:
				nbDomainName = readUnicodeString(packet, packet.getLittleEndian16());
				break;
			case MSV_AV_DNS_COMPUTER_NAME:
				dnsComputerName = readUnicodeString(packet, packet.getLittleEndian16());
				break;
			case MSV_AV_DNS_DOMAIN_NAME:
				dnsDomainName = readUnicodeString(packet, packet.getLittleEndian16());
				break;
			case MSV_AV_DNS_TREE_NAME:
				dnsTreeName = readUnicodeString(packet, packet.getLittleEndian16());
				break;
			case MSV_AV_FLAGS:
				if (packet.getLittleEndian16() != 4)
					throw new IOException("Protocol error.");
				flags = packet.getLittleEndian32();
				break;
			case MSV_AV_TIMESTAMP:
				if (packet.getLittleEndian16() != 8)
					throw new IOException("Protocol error.");
				timestampFileTime = packet.getLittleEndian64();
				timestamp = (timestampFileTime / 10000L) - com.tangluobo.rdp4j.layers.nla.NTLMState.MILLISECONDS_BETWEEN_1970_AND_1601;
				break;
			case MSV_AV_SINGLE_HOST:
				int singleHostLength = packet.getLittleEndian16();
				if (singleHostLength < com.tangluobo.rdp4j.layers.nla.NTLMSingleHost.LENGTH)
					throw new IOException("Invalid MsvAvSingleHost length: " + singleHostLength);
				byte[] singleHostBytes = new byte[singleHostLength];
				packet.copyToByteArray(singleHostBytes, 0, packet.getPosition(), singleHostLength);
				packet.incrementPosition(singleHostLength);
				singleHost = new com.tangluobo.rdp4j.layers.nla.NTLMSingleHost();
				singleHost.read(new Packet(singleHostBytes).setPosition(0));
				break;
			case MSV_AV_TARGET_NAME:
				targetName = readUnicodeString(packet, packet.getLittleEndian16());
				break;
			case MSV_AV_CHANNEL_BINDINGS:
				channelHash = new byte[packet.getLittleEndian16()];
				packet.copyToByteArray(channelHash, 0, packet.getPosition(), channelHash.length);
				packet.incrementPosition(channelHash.length);
				break;
			default:
				int len = packet.getLittleEndian16();
				JulLog.warn(String.format(Locale.ROOT, "Unknown AvId %d (%02x), skipping %d bytes.", id, id, len));
				packet.incrementPosition(len);
				break;
			}
		}
	}
	
	/**
	 * 转换为名称
	 *
	 * @param id 标识
	 * @return 结果字符串
	 */
	public String toName(int id) {
		switch (id) {
		case MSV_AV_EOL:
			return "MSV_AL_EOL";
		case MSV_AV_NB_COMPUTER_NAME:
			return "MSV_AV_NB_COMPUTER_NAME";
		case MSV_AV_NB_DOMAIN_NAME:
			return "MSV_AV_NB_DOMAIN_NAME";
		case MSV_AV_DNS_COMPUTER_NAME:
			return "MSV_AV_DNS_COMPUTER_NAME";
		case MSV_AV_DNS_DOMAIN_NAME:
			return "MSV_AV_DNS_DOMAIN_NAME";
		case MSV_AV_DNS_TREE_NAME:
			return "MSV_AV_DNS_TREE_NAME";
		case MSV_AV_FLAGS:
			return "MSV_AV_FLAGS";
		case MSV_AV_TIMESTAMP:
			return "MSV_AV_TIMESTAMP";
		case MSV_AV_SINGLE_HOST:
			return "MSV_AV_SINGLE_HOST";
		case MSV_AV_TARGET_NAME:
			return "MSV_AV_TARGET_NAME";
		case MSV_AV_CHANNEL_BINDINGS:
			return "MSV_AV_CHANNEL_BINDINGS";
		default:
			return "MSV_UNKNOWN";
		}
	}

	/**
	 * 获取NbComputer名称
	 *
	 * @return 获取到的NbComputer名称
	 */
	public String getNbComputerName() {
		return nbComputerName;
	}

	/**
	 * 设置NbComputer名称
	 *
	 * @param nbComputerName nbComputer名称
	 */
	public void setNbComputerName(String nbComputerName) {
		this.nbComputerName = nbComputerName;
	}

	/**
	 * 获取NbDomain名称
	 *
	 * @return 获取到的NbDomain名称
	 */
	public String getNbDomainName() {
		return nbDomainName;
	}

	/**
	 * 设置NbDomain名称
	 *
	 * @param nbDomainName nbDomain名称
	 */
	public void setNbDomainName(String nbDomainName) {
		this.nbDomainName = nbDomainName;
	}

	/**
	 * 获取DnsComputer名称
	 *
	 * @return 获取到的DnsComputer名称
	 */
	public String getDnsComputerName() {
		return dnsComputerName;
	}

	/**
	 * 设置DnsComputer名称
	 *
	 * @param dnsComputerName dnsComputer名称
	 */
	public void setDnsComputerName(String dnsComputerName) {
		this.dnsComputerName = dnsComputerName;
	}

	/**
	 * 获取DnsDomain名称
	 *
	 * @return 获取到的DnsDomain名称
	 */
	public String getDnsDomainName() {
		return dnsDomainName;
	}

	/**
	 * 设置DnsDomain名称
	 *
	 * @param dnsDomainName dnsDomain名称
	 */
	public void setDnsDomainName(String dnsDomainName) {
		this.dnsDomainName = dnsDomainName;
	}

	/**
	 * 获取Dns树名称
	 *
	 * @return 获取到的Dns树名称
	 */
	public String getDnsTreeName() {
		return dnsTreeName;
	}

	/**
	 * 设置Dns树名称
	 *
	 * @param dnsTreeName dns树名称
	 */
	public void setDnsTreeName(String dnsTreeName) {
		this.dnsTreeName = dnsTreeName;
	}

	/**
	 * 获取Flags
	 *
	 * @return 获取到的Flags
	 */
	public int getFlags() {
		return flags;
	}

	/**
	 * 设置Flags
	 *
	 * @param flags 参数
	 */
	public void setFlags(int flags) {
		this.flags = flags;
	}

	/**
	 * 获取Timestamp
	 *
	 * @return 获取到的Timestamp
	 */
	public long getTimestamp() {
		return timestamp;
	}

	/**
	 * 判断是否包含Timestamp
	 *
	 * @return 是否满足条件
	 */
	public boolean hasTimestamp() {
		return timestampFileTime != null;
	}

	/**
	 * 获取Timestamp文件时间
	 *
	 * @return 获取到的Timestamp文件时间
	 */
	public long getTimestampFileTime() {
		if (timestampFileTime == null)
			throw new IllegalStateException("MsvAvTimestamp is not present.");
		return timestampFileTime;
	}

	/**
	 * 设置Timestamp
	 *
	 * @param timestamp 参数
	 */
	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
		this.timestampFileTime = (timestamp + com.tangluobo.rdp4j.layers.nla.NTLMState.MILLISECONDS_BETWEEN_1970_AND_1601) * 10000L;
	}

	/**
	 * 设置Timestamp文件时间
	 *
	 * @param timestampFileTime timestamp文件时间
	 */
	void setTimestampFileTime(long timestampFileTime) {
		this.timestampFileTime = timestampFileTime;
		this.timestamp = (timestampFileTime / 10000L) - com.tangluobo.rdp4j.layers.nla.NTLMState.MILLISECONDS_BETWEEN_1970_AND_1601;
	}

	/**
	 * 获取Single主机
	 *
	 * @return 获取到的Single主机
	 */
	public com.tangluobo.rdp4j.layers.nla.NTLMSingleHost getSingleHost() {
		return singleHost;
	}

	/**
	 * 设置Single主机
	 *
	 * @param singleHost single主机
	 */
	public void setSingleHost(NTLMSingleHost singleHost) {
		this.singleHost = singleHost;
	}

	/**
	 * 获取目标名称
	 *
	 * @return 获取到的目标名称
	 */
	public String getTargetName() {
		return targetName;
	}

	/**
	 * 设置目标名称
	 *
	 * @param targetName 目标名称
	 */
	public void setTargetName(String targetName) {
		this.targetName = targetName;
	}

	/**
	 * 获取通道Hash
	 *
	 * @return 获取到的通道Hash
	 */
	public byte[] getChannelHash() {
		return channelHash;
	}

	/**
	 * 设置通道Hash
	 *
	 * @param channelHash 通道Hash
	 */
	public void setChannelHash(byte[] channelHash) {
		this.channelHash = channelHash;
	}

	@Override
	public String toString() {
		return "NTLMAVPairs [nbComputerName=" + nbComputerName + ", nbDomainName=" + nbDomainName + ", dnsComputerName="
				+ dnsComputerName + ", dnsDomainName=" + dnsDomainName + ", dnsTreeName=" + dnsTreeName + ", flags=" + flags
				+ ", timestamp=" + timestamp + ", timestampTime=" + DateFormat.getDateTimeInstance().format(new Date(timestamp))
				+ ", singleHost=" + singleHost + ", targetName=" + targetName + ", channelHash=" + Arrays.toString(channelHash)
				+ "]";
	}

	/**
	 * 读取Unicode字符串
	 *
	 * @param packet 数据包
	 * @param len 参数
	 * @return 结果字符串
	 */
	private String readUnicodeString(Packet packet, int len) {
		try {
			byte[] b = new byte[len];
			packet.copyToByteArray(b, 0, packet.getPosition(), len);
			packet.incrementPosition(len);
			return new String(b, NTLMState.UNICODE_ENCODING);
		} catch (UnsupportedEncodingException uee) {
			throw new IllegalStateException("Unsupported encoding.", uee);
		}
	}
}

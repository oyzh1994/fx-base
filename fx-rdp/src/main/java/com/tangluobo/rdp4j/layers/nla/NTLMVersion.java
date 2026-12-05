package com.tangluobo.rdp4j.layers.nla;

import com.tangluobo.rdp4j.Packet;

import java.io.IOException;

public class NTLMVersion implements com.tangluobo.rdp4j.layers.nla.PacketPayload {
	public final static NTLMVersion NULL_VERSION = new NTLMVersion(0,0,0,0);
	
	public static final int NTLMSSP_REVISION_W2K3 = 0x0F;
	public static final int WINDOWS_MAJOR_VERSION_5 = 0x05;
	public static final int WINDOWS_MAJOR_VERSION_6 = 0x06;
	public static final int WINDOWS_MAJOR_VERSION_10 = 0x0A;
	public static final int WINDOWS_MINOR_VERSION_0 = 0x00;
	public static final int WINDOWS_MINOR_VERSION_1 = 0x01;
	public static final int WINDOWS_MINOR_VERSION_2 = 0x02;
	public static final int WINDOWS_MINOR_VERSION_3 = 0x03;
	
	private int major = 6;
	private int minor = 1;
	private int build = 7601;
	private int revision = 15;

	/**
	 * 构造NTLMVersion实例
	 */
	public NTLMVersion() {
	}
	
	/**
	 * 构造NTLMVersion实例
	 *
	 * @param major 参数
	 * @param minor 参数
	 * @param build 参数
	 * @param revision 参数
	 */
	public NTLMVersion(int major, int minor, int build, int revision) {
		super();
		this.major = major;
		this.minor = minor;
		this.build = build;
		this.revision = revision;
	}

	@Override
	public Packet write() throws IOException {
		Packet p = new Packet(8);
		p.set8(major);
		p.set8(minor);
		p.setLittleEndian16(build);
		p.fill(3);
		p.set8(revision);
		return p;
	}

	@Override
	public void read(Packet packet) throws IOException {
		major = packet.get8();
		minor = packet.get8();
		build = packet.getLittleEndian16();
		packet.incrementPosition(3);
		revision = packet.get8();
	}

	/**
	 * 获取Major
	 *
	 * @return 获取到的Major
	 */
	public int getMajor() {
		return major;
	}

	/**
	 * 设置Major
	 *
	 * @param major 参数
	 */
	public void setMajor(int major) {
		this.major = major;
	}

	/**
	 * 获取Minor
	 *
	 * @return 获取到的Minor
	 */
	public int getMinor() {
		return minor;
	}

	/**
	 * 设置Minor
	 *
	 * @param minor 参数
	 */
	public void setMinor(int minor) {
		this.minor = minor;
	}

	/**
	 * 获取Build
	 *
	 * @return 获取到的Build
	 */
	public int getBuild() {
		return build;
	}

	/**
	 * 设置Build
	 *
	 * @param build 参数
	 */
	public void setBuild(int build) {
		this.build = build;
	}

	/**
	 * 获取Revision
	 *
	 * @return 获取到的Revision
	 */
	public int getRevision() {
		return revision;
	}

	/**
	 * 设置Revision
	 *
	 * @param revision 参数
	 */
	public void setRevision(int revision) {
		this.revision = revision;
	}

	@Override
	public String toString() {
		return "NTLMVersion [major=" + major + ", minor=" + minor + ", build=" + build + ", revision=" + revision + "]";
	}
}
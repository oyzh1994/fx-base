package com.tangluobo.rdp4j.layers.nla;

import java.util.Locale;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import com.tangluobo.rdp4j.Packet;
import com.tangluobo.rdp4j.RdesktopCryptoException;
import com.tangluobo.rdp4j.State;
import com.tangluobo.rdp4j.Utilities;
import com.tangluobo.rdp4j.crypto.MD4;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class NTLMState implements NTLM {
	//
	public final static String STANDARD_ENCODING = "Cp850";
	public final static String UNICODE_ENCODING = "UTF-16LE";
	//
	private State state;
	private byte[] challenge;
	private SecureRandom random = new SecureRandom();
	private int flags;
	private byte[] sessionKey = NTLM.NULL_BYTES;
	private String target;
	private NTLMVersion clientVersion = new NTLMVersion();
	private NTLMAVPairs avPairs;
	private byte[] kexKey;
	private byte[] randomSessionKey;
	private byte[] exportedSessionKey;
	private byte[] encryptedRandomSessionKey;
	private byte[] sessionBaseKey = NTLM.NULL_BYTES;
	private byte[] clientSignKey;
	private byte[] clientSealKey;
	private byte[] serverSignKey;
	private byte[] serverSealKey;
	private int sendSequence;
	private int receiveSequence;
	private Cipher clientSeal;
	private Cipher serverSeal;
	private Long ntlmV2TimestampFileTimeOverride;
	private static final byte[] S8 = { (byte) 0x4b, (byte) 0x47, (byte) 0x53, (byte) 0x21, (byte) 0x40, (byte) 0x23, (byte) 0x24,
			(byte) 0x25 };
	static final long MILLISECONDS_BETWEEN_1970_AND_1601 = 11644473600000L;

	/**
	 * 构造NTLMState实例
	 *
	 * @param state 状态
	 */
	public NTLMState(State state) {
		this(state,
				NTLMSSP_NEGOTIATE_56 
				| NTLMSSP_NEGOTIATE_KEY_EXCH 
				| NTLMSSP_NEGOTIATE_128 
				| NTLMSSP_NEGOTIATE_VERSION
				| NTLMSSP_NEGOTIATE_EXTENDED_SESSIONSECURITY 
				| NTLMSSP_NEGOTIATE_ALWAYS_SIGN 
				| NTLMSSP_NEGOTIATE_NTLM
				| NTLMSSP_NEGOTIATE_SEAL 
				| NTLMSSP_NEGOTIATE_SIGN 
				| NTLMSSP_REQUEST_TARGET
				| NTLM_NEGOTIATE_OEM 
				| NTLMSSP_NEGOTIATE_UNICODE);
	}

	/**
	 * 构造NTLMState实例
	 *
	 * @param state 状态
	 * @param flags 参数
	 */
	public NTLMState(State state, int flags) {
		this.state = state;
		this.flags = flags;
	}

	/**
	 * 获取下一个Sequence
	 *
	 * @return 处理结果
	 */
	public int nextSequence() {
		return sendSequence++;
	}

	/**
	 * 获取客户端Seal
	 *
	 * @return 获取到的客户端Seal
	 */
	public Cipher getClientSeal() {
		return clientSeal;
	}

	/**
	 * 设置客户端Seal
	 *
	 * @param clientSeal 客户端Seal
	 */
	public void setClientSeal(Cipher clientSeal) {
		this.clientSeal = clientSeal;
	}

	/**
	 * 获取服务端Seal
	 *
	 * @return 获取到的服务端Seal
	 */
	public Cipher getServerSeal() {
		return serverSeal;
	}

	/**
	 * 设置服务端Seal
	 *
	 * @param serverSeal 服务端Seal
	 */
	public void setServerSeal(Cipher serverSeal) {
		this.serverSeal = serverSeal;
	}

	/**
	 * 获取服务端Sign键
	 *
	 * @return 获取到的服务端Sign键
	 */
	public byte[] getServerSignKey() {
		return serverSignKey;
	}

	/**
	 * 设置服务端Sign键
	 *
	 * @param serverSignKey 服务端Sign键
	 */
	public void setServerSignKey(byte[] serverSignKey) {
		this.serverSignKey = serverSignKey;
	}

	/**
	 * 获取服务端Seal键
	 *
	 * @return 获取到的服务端Seal键
	 */
	public byte[] getServerSealKey() {
		return serverSealKey;
	}

	/**
	 * 设置服务端Seal键
	 *
	 * @param serverSealKey 服务端Seal键
	 */
	public void setServerSealKey(byte[] serverSealKey) {
		this.serverSealKey = serverSealKey;
	}

	/**
	 * 设置客户端Seal键
	 *
	 * @param clientSealKey 客户端Seal键
	 */
	public void setClientSealKey(byte[] clientSealKey) {
		this.clientSealKey = clientSealKey;
	}

	/**
	 * 获取AvPairs
	 *
	 * @return 获取到的AvPairs
	 */
	public NTLMAVPairs getAvPairs() {
		return avPairs;
	}

	/**
	 * 设置AvPairs
	 *
	 * @param avPairs avPairs
	 */
	public void setAvPairs(NTLMAVPairs avPairs) {
		this.avPairs = avPairs;
	}

	/**
	 * 输出Flags
	 */
	public void dumpFlags() {
		List<String> f = new ArrayList<>();
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_56) != 0) {
			f.add("NTLMSSP_NEGOTIATE_56");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_KEY_EXCH) != 0) {
			f.add("NTLMSSP_NEGOTIATE_KEY_EXCH");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_128) != 0) {
			f.add("NTLMSSP_NEGOTIATE_128");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_1) != 0) {
			f.add("NTLMSSP_RESERVED_1");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_2) != 0) {
			f.add("NTLMSSP_RESERVED_2");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_3) != 0) {
			f.add("NTLMSSP_RESERVED_3");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_VERSION) != 0) {
			f.add("NTLMSSP_NEGOTIATE_VERSION");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_4) != 0) {
			f.add("NTLMSSP_RESERVED_4");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_TARGET_INFO) != 0) {
			f.add("NTLMSSP_NEGOTIATE_TARGET_INFO");
		}
		if ((flags & NTLM.NTLMSSP_REQUEST_NON_NT_SESSION_KEY) != 0) {
			f.add("NTLMSSP_REQUEST_NON_NT_SESSION_KEY");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_5) != 0) {
			f.add("NTLMSSP_RESERVED_5");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_IDENTIFY) != 0) {
			f.add("NTLMSSP_NEGOTIATE_IDENTIFY");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_EXTENDED_SESSIONSECURITY) != 0) {
			f.add("NTLMSSP_NEGOTIATE_EXTENDED_SESSIONSECURITY");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_6) != 0) {
			f.add("NTLMSSP_RESERVED_6");
		}
		if ((flags & NTLM.NTLMSSP_TARGET_TYPE_SERVER) != 0) {
			f.add("NTLMSSP_TARGET_TYPE_SERVER");
		}
		if ((flags & NTLM.NTLMSSP_TARGET_TYPE_DOMAIN) != 0) {
			f.add("NTLMSSP_TARGET_TYPE_DOMAIN");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_ALWAYS_SIGN) != 0) {
			f.add("NTLMSSP_NEGOTIATE_ALWAYS_SIGN");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_7) != 0) {
			f.add("NTLMSSP_RESERVED_7");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_OEM_WORKSTATION_SUPPLIED) != 0) {
			f.add("NTLMSSP_NEGOTIATE_OEM_WORKSTATION_SUPPLIED");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_OEM_DOMAIN_SUPPLIED) != 0) {
			f.add("NTLMSSP_NEGOTIATE_OEM_DOMAIN_SUPPLIED");
		}
		if ((flags & NTLM.NTLMSSP_ANONYMOUS) != 0) {
			f.add("NTLMSSP_ANONYMOUS");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_8) != 0) {
			f.add("NTLMSSP_RESERVED_8");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_NTLM) != 0) {
			f.add("NTLMSSP_NEGOTIATE_NTLM");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_9) != 0) {
			f.add("NTLMSSP_RESERVED_9");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_LM_KEY) != 0) {
			f.add("NTLMSSP_NEGOTIATE_LM_KEY");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_DATAGRAM) != 0) {
			f.add("NTLMSSP_NEGOTIATE_DATAGRAM");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_SEAL) != 0) {
			f.add("NTLMSSP_NEGOTIATE_SEAL");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_SIGN) != 0) {
			f.add("NTLMSSP_NEGOTIATE_SIGN");
		}
		if ((flags & NTLM.NTLMSSP_RESERVED_10) != 0) {
			f.add("NTLMSSP_RESERVED_10");
		}
		if ((flags & NTLM.NTLMSSP_REQUEST_TARGET) != 0) {
			f.add("NTLMSSP_REQUEST_TARGET");
		}
		if ((flags & NTLM.NTLM_NEGOTIATE_OEM) != 0) {
			f.add("NTLM_NEGOTIATE_OEM");
		}
		if ((flags & NTLM.NTLMSSP_NEGOTIATE_UNICODE) != 0) {
			f.add("NTLMSSP_NEGOTIATE_UNICODE");
		}
		JulLog.debug(
				String.format(Locale.ROOT, "Flags: %d (decimal) %x (hex) %s (bin) %s (flags)", flags, flags, Integer.toBinaryString(flags), f));
	}

	/**
	 * 获取Exported会话键
	 *
	 * @return 获取到的Exported会话键
	 */
	public byte[] getExportedSessionKey() {
		return exportedSessionKey;
	}

	/**
	 * 设置Exported会话键
	 *
	 * @param exportedSessionKey exported会话键
	 */
	public void setExportedSessionKey(byte[] exportedSessionKey) {
		this.exportedSessionKey = exportedSessionKey;
	}

	/**
	 * 加密消息
	 *
	 * @param key 键
	 * @param bytes 字节数组
	 * @param seal 参数
	 * @return 结果集合
	 * @throws RdesktopCryptoException 异常
	 */
	public byte[] encryptMessage(byte[] key, byte[] bytes, Cipher seal) throws RdesktopCryptoException {
		int seq = nextSequence();
		try {
			Mac mac = Mac.getInstance("HmacMD5");
			mac.init(new SecretKeySpec(key, "HmacMD5"));
			byte[] seqbytes = Utilities.intToBytes(seq);
			mac.update(seqbytes);
			mac.update(bytes);
			byte[] digest = Utilities.padBytes(mac.doFinal(), 8);
			byte[] dataEnc = seal.update(bytes);
			return Utilities.concatenateBytes(Utilities.intToBytes(1), seal.update(digest), seqbytes, dataEnc);
		} catch (NoSuchAlgorithmException nsae) {
			throw new RdesktopCryptoException("Failed to encrypt message.", nsae);
		} catch (InvalidKeyException e) {
			throw new RdesktopCryptoException("Failed to encrypt message.", e);
		}
	}

	/**
	 * 签名消息
	 *
	 * @param key 键
	 * @param bytes 字节数组
	 * @param seal 参数
	 * @return 结果集合
	 * @throws RdesktopCryptoException 异常
	 */
	public byte[] signMessage(byte[] key, byte[] bytes, Cipher seal) throws RdesktopCryptoException {
		int seq = nextSequence();
		try {
			Mac mac = Mac.getInstance("HmacMD5");
			mac.init(new SecretKeySpec(key, "HmacMD5"));
			byte[] seqbytes = Utilities.intToBytes(seq);
			mac.update(seqbytes);
			mac.update(bytes);
			byte[] digest = Utilities.padBytes(mac.doFinal(), 8);
			return Utilities.concatenateBytes(Utilities.intToBytes(1), seal.update(digest), seqbytes);
		} catch (NoSuchAlgorithmException e) {
			throw new RdesktopCryptoException("Failed to sign message.", e);
		} catch (InvalidKeyException e) {
			throw new RdesktopCryptoException("Failed to sign message.", e);
		}
	}

	/**
	 * 验证Signature
	 *
	 * @param key 键
	 * @param bytes 字节数组
	 * @param signature 参数
	 * @param seal 参数
	 * @throws RdesktopCryptoException 异常
	 */
	public void verifySignature(byte[] key, byte[] bytes, byte[] signature, Cipher seal)
			throws RdesktopCryptoException {
		if (signature == null || signature.length != 16)
			throw new RdesktopCryptoException("Invalid NTLM message signature.");
		int version = littleEndianInt(signature, 0);
		int messageSequence = littleEndianInt(signature, 12);
		int expectedSequence = receiveSequence++;
		if (version != 1 || messageSequence != expectedSequence)
			throw new RdesktopCryptoException("Invalid NTLM message signature sequence.");
		try {
			byte[] checksum = seal.update(java.util.Arrays.copyOfRange(signature, 4, 12));
			Mac mac = Mac.getInstance("HmacMD5");
			mac.init(new SecretKeySpec(key, "HmacMD5"));
			mac.update(Utilities.intToBytes(messageSequence));
			mac.update(bytes);
			byte[] expectedChecksum = Utilities.padBytes(mac.doFinal(), 8);
			if (!MessageDigest.isEqual(expectedChecksum, checksum))
				throw new RdesktopCryptoException("Invalid NTLM message signature checksum.");
		} catch (NoSuchAlgorithmException e) {
			throw new RdesktopCryptoException("Failed to verify message signature.", e);
		} catch (InvalidKeyException e) {
			throw new RdesktopCryptoException("Failed to verify message signature.", e);
		}
	}

	/**
	 * 解密消息
	 *
	 * @param key 键
	 * @param sealed 参数
	 * @param seal 参数
	 * @return 结果集合
	 * @throws RdesktopCryptoException 异常
	 */
	public byte[] decryptMessage(byte[] key, byte[] sealed, Cipher seal) throws RdesktopCryptoException {
		if (sealed == null || sealed.length < 16) {
			throw new RdesktopCryptoException("Invalid NTLM sealed message.");
		}
		int version = littleEndianInt(sealed, 0);
		int messageSequence = littleEndianInt(sealed, 12);
		int expectedSequence = receiveSequence++;
		if (version != 1 || messageSequence != expectedSequence) {
			throw new RdesktopCryptoException("Invalid NTLM message signature sequence.");
		}
		try {
			byte[] encryptedData = java.util.Arrays.copyOfRange(sealed, 16, sealed.length);
			byte[] encryptedChecksum = java.util.Arrays.copyOfRange(sealed, 4, 12);
			// NTLM with KEY_EXCH advances the RC4 stream over the message first,
			// then over the eight-byte checksum.
			byte[] plain = seal.update(encryptedData);
			byte[] checksum = seal.update(encryptedChecksum);

			Mac mac = Mac.getInstance("HmacMD5");
			mac.init(new SecretKeySpec(key, "HmacMD5"));
			mac.update(Utilities.intToBytes(messageSequence));
			mac.update(plain);
			byte[] expectedChecksum = Utilities.padBytes(mac.doFinal(), 8);
			if (!MessageDigest.isEqual(expectedChecksum, checksum)) {
				throw new RdesktopCryptoException("Invalid NTLM message signature checksum.");
			}
			return plain;
		} catch (NoSuchAlgorithmException e) {
			throw new RdesktopCryptoException("Failed to decrypt message.", e);
		} catch (InvalidKeyException e) {
			throw new RdesktopCryptoException("Failed to decrypt message.", e);
		}
	}

	/**
	 * 获取littleEndianInt
	 *
	 * @param value 值
	 * @param offset 偏移量
	 * @return 处理结果
	 */
	private int littleEndianInt(byte[] value, int offset) {
		return (value[offset] & 0xff)
				| ((value[offset + 1] & 0xff) << 8)
				| ((value[offset + 2] & 0xff) << 16)
				| ((value[offset + 3] & 0xff) << 24);
	}

	/**
	 * 初始化Seal
	 *
	 * @param key 键
	 * @return 处理结果
	 * @throws RdesktopCryptoException 异常
	 */
	public Cipher initSeal(byte[] key) throws RdesktopCryptoException {
		try {
			Cipher seal = Cipher.getInstance("RC4");
			seal.init(1, new SecretKeySpec(key, "RC4"));
			return seal;
		} catch (NoSuchPaddingException pspe) {
			throw new RdesktopCryptoException("Failed to initialise seal.", pspe);
		} catch (NoSuchAlgorithmException e) {
			throw new RdesktopCryptoException("Failed to initialise seal.", e);
		} catch (InvalidKeyException e) {
			throw new RdesktopCryptoException("Failed to initialise seal.", e);
		}
	}

	/**
	 * 初始化服务端Seal
	 *
	 * @throws RdesktopCryptoException 异常
	 */
	public void initServerSeal() throws RdesktopCryptoException {
		try {
			serverSeal = Cipher.getInstance("RC4");
			serverSeal.init(1, new SecretKeySpec(getServerSealKey(), "RC4"));
		} catch (NoSuchPaddingException pspe) {
			throw new RdesktopCryptoException("Failed to initialise seal.", pspe);
		} catch (NoSuchAlgorithmException e) {
			throw new RdesktopCryptoException("Failed to initialise seal.", e);
		} catch (InvalidKeyException e) {
			throw new RdesktopCryptoException("Failed to initialise seal.", e);
		}
	}

	/**
	 * 获取客户端Sign键
	 *
	 * @return 获取到的客户端Sign键
	 */
	public byte[] getClientSignKey() {
		return clientSignKey;
	}

	/**
	 * 设置客户端Sign键
	 *
	 * @param clientSignKey 客户端Sign键
	 */
	public void setClientSignKey(byte[] clientSignKey) {
		this.clientSignKey = clientSignKey;
	}

	/**
	 * 获取客户端Seal键
	 *
	 * @return 获取到的客户端Seal键
	 */
	public byte[] getClientSealKey() {
		return clientSealKey;
	}

	/**
	 * 获取会话Base键
	 *
	 * @return 获取到的会话Base键
	 */
	public byte[] getSessionBaseKey() {
		return sessionBaseKey;
	}

	/**
	 * 设置会话Base键
	 *
	 * @param sessionBaseKey 会话Base键
	 */
	public void setSessionBaseKey(byte[] sessionBaseKey) {
		this.sessionBaseKey = sessionBaseKey;
	}

	/**
	 * 获取客户端版本
	 *
	 * @return 获取到的客户端版本
	 */
	public NTLMVersion getClientVersion() {
		return clientVersion;
	}

	/**
	 * 设置客户端版本
	 *
	 * @param clientVersion 客户端版本
	 */
	public void setClientVersion(NTLMVersion clientVersion) {
		this.clientVersion = clientVersion;
	}

	/**
	 * 获取lmowfv1
	 *
	 * @param password 密码
	 * @param user 用户
	 * @param domain 参数
	 * @return 结果集合
	 * @throws RdesktopCryptoException 异常
	 */
	public byte[] lmowfv1(char[] password, String user, String domain) throws RdesktopCryptoException {
		try {
			byte[] passwordBytes = Utilities.padBytes(new String(password).toUpperCase(Locale.ROOT).getBytes(NTLMState.STANDARD_ENCODING), 14);
			byte[] magic = "KGS!@#$%".getBytes("US-ASCII");
			Cipher des = Cipher.getInstance("DES");
			des.init(1, new SecretKeySpec(Utilities.padBytes(Utilities.slice(passwordBytes, 0, 7), 8), "DES"));
			byte[] d1 = des.doFinal(magic);
			des.init(1, new SecretKeySpec(Utilities.padBytes(Utilities.slice(passwordBytes, 7, 14), 8), "DES"));
			byte[] d2 = des.doFinal(magic);
			return Utilities.concatenateBytes(d1, d2);
		} catch (UnsupportedEncodingException uoe) {
			throw new IllegalStateException("Unsupported encoding.", uoe);
		} catch (NoSuchAlgorithmException nsae) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", nsae);
		} catch (IllegalBlockSizeException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		} catch (BadPaddingException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		} catch (NoSuchPaddingException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		} catch (InvalidKeyException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		}
	}

	/**
	 * 获取ntowf
	 *
	 * @param password 密码
	 * @return 结果集合
	 */
	public byte[] ntowf(char[] password) {
		try {
			MD4 md4 = new MD4();
			md4.update((password == null ? "" : new String(password)).getBytes(UNICODE_ENCODING));
			return md4.digest();
		} catch (UnsupportedEncodingException e) {
			throw new IllegalStateException("Unsupported encoding.", e);
		}
	}

	/**
	 * 获取ntowfv2
	 *
	 * @param domain 参数
	 * @param user 用户
	 * @param password 密码
	 * @return 结果集合
	 */
	public byte[] ntowfv2(String domain, String user, char[] password) {
		try {
			Mac mac = Mac.getInstance("HmacMD5");
			SecretKeySpec secretKeySpec = new SecretKeySpec(ntowf(password), "HmacMD5");
			mac.init(secretKeySpec);
			mac.update((StringUtil.blankToDefault(user, "").toUpperCase(Locale.ROOT) + StringUtil.blankToDefault(domain, ""))
					.getBytes(UNICODE_ENCODING));
			return mac.doFinal();
		} catch (Exception e) {
			throw new IllegalStateException("Failed to hash NTLMv2.", e);
		}
	}

	/**
	 * 获取desl
	 *
	 * @param key 键
	 * @param data 数据
	 * @return 结果集合
	 * @throws RdesktopCryptoException 异常
	 */
	public byte[] desl(byte[] key, byte[] data) throws RdesktopCryptoException {
		try {
			Cipher des = Cipher.getInstance("DES/ECB/NoPadding");
			des.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(Utilities.padBytes(Utilities.slice(key, 0, 7), 8), "DES"));
			byte[] b1 = des.doFinal(data);
			des.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(Utilities.padBytes(Utilities.slice(key, 7, 14), 8), "DES"));
			byte[] b2 = des.doFinal(data);
			des.init(Cipher.ENCRYPT_MODE,
					new SecretKeySpec(Utilities.concatenateBytes(Utilities.slice(key, 14, 16), new byte[6]), "DES"));
			byte[] b3 = des.doFinal(data);
			return Utilities.concatenateBytes(b1, b2, b3);
		} catch (NoSuchAlgorithmException nsae) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", nsae);
		} catch (IllegalBlockSizeException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		} catch (BadPaddingException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		} catch (NoSuchPaddingException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		} catch (InvalidKeyException e1) {
			throw new RdesktopCryptoException("Failed to encrypt using DES.", e1);
		}
	}

	/**
	 * 获取会话键
	 *
	 * @return 获取到的会话键
	 */
	public byte[] getSessionKey() {
		return sessionKey;
	}

	/**
	 * 设置会话键
	 *
	 * @param sessionKey 会话键
	 */
	public void setSessionKey(byte[] sessionKey) {
		this.sessionKey = sessionKey;
	}

	/**
	 * 获取Kex键
	 *
	 * @return 获取到的Kex键
	 */
	public byte[] getKexKey() {
		return kexKey;
	}

	/**
	 * 设置Kex键
	 *
	 * @param kexKey kex键
	 */
	public void setKexKey(byte[] kexKey) {
		this.kexKey = kexKey;
	}

	/**
	 * 获取Encoded字符串字节数组
	 *
	 * @param str 字符串
	 * @return 获取到的Encoded字符串字节数组
	 */
	public byte[] getEncodedStringBytes(String str) {
		try {
			if (str == null || str.length() == 0)
				return NTLM.NULL_BYTES;
			return (flags & NTLM.NTLMSSP_NEGOTIATE_UNICODE) != 0 ? str.getBytes(NTLMState.UNICODE_ENCODING)
					: str.getBytes(NTLMState.STANDARD_ENCODING);
		} catch (UnsupportedEncodingException uee) {
			throw new IllegalStateException("Unsupported encoding.");
		}
	}

	/**
	 * 获取Random会话键
	 *
	 * @return 获取到的Random会话键
	 */
	public byte[] getRandomSessionKey() {
		if (randomSessionKey == null) {
			randomSessionKey = new byte[16];
			random.nextBytes(randomSessionKey);
		}
		return randomSessionKey;
	}

	/**
	 * 设置Random会话键
	 *
	 * @param randomSessionKey random会话键
	 */
	public void setRandomSessionKey(byte[] randomSessionKey) {
		this.randomSessionKey = randomSessionKey;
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
		if (flags != this.flags) {
			this.flags = flags;
			if (state.getOptions().isDebugHexdump()) {
				JulLog.debug("Flags changed.");
				dumpFlags();
			}
		}
	}

	/**
	 * 获取Random
	 *
	 * @return 获取到的Random
	 */
	public SecureRandom getRandom() {
		return random;
	}

	/**
	 * 设置Random
	 *
	 * @param random 参数
	 */
	public void setRandom(SecureRandom random) {
		this.random = random;
	}

	/**
	 * 获取状态
	 *
	 * @return 获取到的状态
	 */
	public State getState() {
		return state;
	}

	/**
	 * 获取Challenge
	 *
	 * @return 获取到的Challenge
	 */
	public byte[] getChallenge() {
		return challenge;
	}

	/**
	 * 设置Challenge
	 *
	 * @param challenge 参数
	 */
	public void setChallenge(byte[] challenge) {
		this.challenge = challenge;
	}

	/**
	 * 获取目标
	 *
	 * @return 获取到的目标
	 */
	public String getTarget() {
		return target;
	}

	/**
	 * 设置目标
	 *
	 * @param target 目标
	 */
	public void setTarget(String target) {
		this.target = target;
	}

	/**
	 * 获取LMv2响应
	 *
	 * @param ntlmv2Hash ntlmv2Hash
	 * @param nonce 参数
	 * @return 获取到的LMv2响应
	 */
	public byte[] getLMv2Response(byte[] ntlmv2Hash, byte[] nonce) {
		try {
			Mac mac = Mac.getInstance("HmacMD5");
			SecretKeySpec secretKeySpec = new SecretKeySpec(ntlmv2Hash, "HmacMD5");
			mac.init(secretKeySpec);
			mac.update(challenge);
			mac.update(nonce);
			return Utilities.concatenateBytes(Utilities.padBytes(mac.doFinal(), 16), Utilities.padBytes(nonce, 8));
		} catch (Exception ex) {
			throw new IllegalStateException("LMv2 response failed.", ex);
		}
	}

	/**
	 * 获取NTLMv2Blob
	 *
	 * @param nonce 参数
	 * @return 获取到的NTLMv2Blob
	 * @throws IOException 异常
	 */
	public byte[] getNTLMv2Blob(byte[] nonce) throws IOException {
		long nanos1601 = ntlmV2TimestampFileTimeOverride != null
				? ntlmV2TimestampFileTimeOverride
				: avPairs != null && avPairs.hasTimestamp()
				? avPairs.getTimestampFileTime()
				: (System.currentTimeMillis() + MILLISECONDS_BETWEEN_1970_AND_1601) * 10000L;
		Packet targetInfo = avPairs == null ? null : avPairs.write();
		byte[] targetData = targetInfo == null ? NTLM.NULL_BYTES : targetInfo.getBytes();
		// Blob
		Packet p = new Packet(targetData.length + 28 + 4);
		p.set8(0x01); // resp
		p.set8(0x01); // hi resp type
		p.setLittleEndian16(0); // reserved
		p.setLittleEndian32(0); // reserved
		p.setLittleEndian64(nanos1601); // timestamp
		p.setArray(nonce); // client nonce
		p.setLittleEndian32(0); // reserved
		p.setArray(targetData);
		if (targetData.length == 0)
			p.setLittleEndian32(0); // AV_PAIR MsvAvEOL
		return p.getBytes();
	}

	/**
	 * 设置NtlmV2Timestamp文件时间Override
	 *
	 * @param fileTime 文件时间
	 */
	void setNtlmV2TimestampFileTimeOverride(long fileTime) {
		this.ntlmV2TimestampFileTimeOverride = fileTime;
	}

	/**
	 * 获取Decoded字符串
	 *
	 * @param data 数据
	 * @return 获取到的Decoded字符串
	 */
	public String getDecodedString(byte[] data) {
		try {
			return new String(data, ((flags & NTLM.NTLMSSP_NEGOTIATE_UNICODE) != 0) ? UNICODE_ENCODING : STANDARD_ENCODING);
		} catch (UnsupportedEncodingException e) {
			throw new IllegalStateException("Could not decode string.", e);
		}
	}

	/**
	 * 获取EncryptedRandom会话键
	 *
	 * @return 获取到的EncryptedRandom会话键
	 */
	public byte[] getEncryptedRandomSessionKey() {
		return encryptedRandomSessionKey;
	}

	/**
	 * 设置EncryptedRandom会话键
	 *
	 * @param encryptedRandomSessionKey encryptedRandom会话键
	 */
	public void setEncryptedRandomSessionKey(byte[] encryptedRandomSessionKey) {
		this.encryptedRandomSessionKey = encryptedRandomSessionKey;
	}
}

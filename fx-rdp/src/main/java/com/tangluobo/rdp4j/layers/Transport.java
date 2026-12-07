package com.tangluobo.rdp4j.layers;

import java.util.Locale;

import cn.oyzh.common.log.JulLog;
import com.tangluobo.rdp4j.HexDump;
import com.tangluobo.rdp4j.Packet;
import com.tangluobo.rdp4j.RdesktopException;
import com.tangluobo.rdp4j.SecurityType;
import com.tangluobo.rdp4j.State;
import com.tangluobo.rdp4j.io.IO;
import com.tangluobo.rdp4j.io.IOSocket;
import com.tangluobo.rdp4j.io.SocketIO;
import com.tangluobo.rdp4j.layers.nla.NLA;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.X509TrustManager;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.LinkedList;

public class Transport implements Layer<com.tangluobo.rdp4j.layers.ISO> {
	/** Maximum size of one TPKT/fast-path PDU (length fields are 16-bit). */
	public static final int MAX_PACKET_SIZE = 0xffff;
	public static final String[] CIPHERS = { "SSL_RSA_WITH_RC4_128_MD5", "SSL_RSA_WITH_RC4_128_SHA",
			"TLS_DHE_RSA_WITH_AES_128_CBC_SHA", "TLS_DHE_DSS_WITH_AES_128_CBC_SHA", "SSL_RSA_WITH_3DES_EDE_CBC_SHA",
			"SSL_DHE_RSA_WITH_3DES_EDE_CBC_SHA", "SSL_DHE_DSS_WITH_3DES_EDE_CBC_SHA", "SSL_RSA_WITH_DES_CBC_SHA",
			"SSL_DHE_RSA_WITH_DES_CBC_SHA", "SSL_DHE_DSS_WITH_DES_CBC_SHA", "SSL_RSA_EXPORT_WITH_RC4_40_MD5",
			"SSL_RSA_EXPORT_WITH_DES40_CBC_SHA", "SSL_DHE_RSA_EXPORT_WITH_DES40_CBC_SHA", "SSL_DHE_DSS_EXPORT_WITH_DES40_CBC_SHA" };
	private State state;
	private DataInputStream in = null;
	private IO io;
	private DataOutputStream out = null;
	private com.tangluobo.rdp4j.layers.ISO iso;

	/**
	 * 构造Transport实例
	 *
	 * @param state 状态
	 * @param iso 参数
	 */
	public Transport(State state, com.tangluobo.rdp4j.layers.ISO iso) {
		this.state = state;
		this.iso = iso;
	}

	/**
	 * 发送数据包
	 *
	 * @param buffer 缓冲区
	 * @throws IOException 异常
	 */
	public void sendPacket(Packet buffer) throws IOException {
		byte[] packet = new byte[buffer.getEnd()];
		buffer.copyToByteArray(packet, 0, 0, packet.length);
		if (state.getOptions().isDebugHexdump())
			HexDump.encode(packet, "SEND"/* System.out */);
		out.write(packet);
		out.flush();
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
	 * 获取In
	 *
	 * @return 获取到的In
	 */
	public DataInputStream getIn() {
		return in;
	}

	/**
	 * 获取Io
	 *
	 * @return 获取到的Io
	 */
	public IO getIo() {
		return io;
	}

	/**
	 * 获取Out
	 *
	 * @return 获取到的Out
	 */
	public DataOutputStream getOut() {
		return out;
	}

	/**
	 * 连接
	 *
	 * @param io 参数
	 * @throws IOException 异常
	 */
	public void connect(IO io) throws IOException {
		this.io = io;
		io.setLowLatency(state.getOptions().isLowLatency());
		this.in = new DataInputStream(new BufferedInputStream(io.getInputStream()));
		this.out = new DataOutputStream(new BufferedOutputStream(io.getOutputStream()));
	}

	/**
	 * 启动Ssl
	 *
	 * @throws IOException 异常
	 * @throws RdesktopException 异常
	 */
	public void startSsl() throws IOException, RdesktopException {
		try {
			this.io = this.negotiateSSL(this.io);
			this.in = new DataInputStream(this.io.getInputStream());
			this.out = new DataOutputStream(this.io.getOutputStream());
			JulLog.info("SSL handshake completed.");
		} catch (Exception e) {
			throw new RdesktopException("SSL negotiation failed: " + e.getMessage(), e);
		}
		if (state.getSecurityType() == SecurityType.HYBRID) {
			/* Start CredSSP! */
			NLA nla = new NLA(state, this);
			nla.start();
		} else if (state.getSecurityType() == SecurityType.RDSTLS) {
			/* Authenticate the redirected session over the established TLS stream. */
			new RdstlsClient(state, this).start();
		}
	}

	/**
	 * Receive a specified number of bytes from the server, and store in a
	 * packet
	 * 
	 * @param p Packet to append data to, null results in a new packet being
	 *            created
	 * @param length Length of data to read
	 * @return Packet containing read data, appended to original data if
	 *         provided
	 * @throws IOException on error
	 */
	public Packet receivePacket(Packet p, int length) throws IOException {
		if (JulLog.isDebugEnabled())
			JulLog.debug("receivePacket");
		int existing = p == null ? 0 : p.getEnd();
		if (length < 0 || (long) existing + length > MAX_PACKET_SIZE) {
			throw new IOException("Invalid RDP packet length: " + length
					+ " (already buffered: " + existing + ")");
		}
		Packet buffer = null;
		byte[] packet = new byte[length];
		try {
			in.readFully(packet, 0, length);
		} catch (IOException ioe) {
			if (JulLog.isDebugEnabled()) {
				JulLog.debug(String.format(Locale.ROOT, "I/O error reading packet. Expected up to %d bytes.", length));
				HexDump.encode(packet, "Packet payload (read so far) contains");
			}
			throw ioe;
		}
		if (state.getOptions().isDebugHexdump())
			HexDump.encode(packet, "RECEIVE" /* System.out */);
		if (p == null) {
			buffer = new Packet(length);
			buffer.copyFromByteArray(packet, 0, 0, packet.length);
			buffer.markEnd(length);
			buffer.setStart(buffer.getPosition());
		} else {
			buffer = new Packet((p.getEnd() - p.getStart()) + length);
			buffer.copyFromPacket(p, p.getStart(), 0, p.getEnd());
			buffer.copyFromByteArray(packet, 0, p.getEnd(), packet.length);
			buffer.markEnd(p.size() + packet.length);
			buffer.setPosition(p.getPosition());
			buffer.setStart(0);
		}
		return buffer;
	}

	/**
	 * 获取negotiateSSL
	 *
	 * @param io 参数
	 * @return 处理结果
	 * @throws Exception 异常
	 */
	protected IO negotiateSSL(IO io) throws Exception {
		Socket socket = new IOSocket(io);
		X509TrustManager tm = state.getOptions().getTrustManager() == null ? createDefaultTrustManager()
				: state.getOptions().getTrustManager();
		SSLContext sc = SSLContext.getInstance("TLS");
		sc.init(null, new X509TrustManager[] { tm }, null);
		SSLSocketFactory socketFactory = sc.getSocketFactory();
		JulLog.info("Initialising SSL");
		SSLSocket sslSocket = (SSLSocket) socketFactory.createSocket(socket, socket.getInetAddress().getHostName(),
				socket.getPort(), true);
		sslSocket.setEnabledCipherSuites(CIPHERS);
		JulLog.info("Starting SSL handshake");
		sslSocket.startHandshake();
		JulLog.info("Completed SSL handshake");
		return new SocketIO(sslSocket);
	}

	/**
	 * 创建默认值TrustManager
	 *
	 * @return 处理结果
	 */
	private X509TrustManager createDefaultTrustManager() {
		return new X509TrustManager() {
			LinkedList<X509Certificate> listCert = new LinkedList<>();

			@Override
			public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
				throw new UnsupportedOperationException();
			}

			@Override
			public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
				X509Certificate[] arrayOfX509Certificate;
				int j = (arrayOfX509Certificate = chain).length;
				for (int i = 0; i < j; i++) {
					X509Certificate x509Certificate = arrayOfX509Certificate[i];
					this.listCert.add(x509Certificate);
				}
			}

			@Override
			public X509Certificate[] getAcceptedIssuers() {
				return this.listCert.toArray(new X509Certificate[this.listCert.size()]);
			}
		};
	}

	/**
	 * 判断是否为Connected
	 *
	 * @return 是否满足条件
	 */
	public boolean isConnected() {
		return io != null;
	}

	/**
	 * 断开连接
	 */
	public void disconnect() {
		if (io == null)
			return;
		if (in != null) {
			try {
				in.close();
			} catch (IOException ioe) {
			}
		}
		if (out != null) {
			try {
				out.close();
			} catch (IOException ioe) {
			}
		}
		if (io != null) {
			try {
				io.closeIO();
			} catch (IOException ioe) {
			} finally {
				io = null;
			}
		}
	}

	@Override
	public ISO getParent() {
		return iso;
	}
}

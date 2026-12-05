package com.tangluobo.rdp4j.io;

import cn.oyzh.common.log.JulLog;

import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.security.PublicKey;
import java.security.cert.Certificate;

public class SocketIO implements IO {
	private Socket socket;

	/**
	 * 构造SocketIO实例
	 *
	 * @param socket 参数
	 */
	public SocketIO(Socket socket) {
		this.socket = socket;
	}

	@Override
	public void closeIO() throws IOException {
		socket.close();
	}

	@Override
	public void setLowLatency(boolean lowLatency) throws IOException {
		socket.setTcpNoDelay(lowLatency);
	}

	@Override
	public InputStream getInputStream() throws IOException {
		return socket.getInputStream();
	}

	@Override
	public OutputStream getOutputStream() throws IOException {
		return socket.getOutputStream();
	}

	@Override
	public byte[] getPublicKey() {
		try {
			if ((socket instanceof SSLSocket)) {
				return getPkFromSocket((SSLSocket) socket);
			}
		} catch (SSLPeerUnverifiedException sslpue) {
			JulLog.warn("Failed to get public key.", sslpue);
		} catch (IllegalArgumentException sslpue) {
			JulLog.warn("Failed to get public key.", sslpue);
		}
		return new byte[0];
	}

	/**
	 * 从Socket获取Pk
	 *
	 * @param socket 参数
	 * @return 获取到的Pk
	 * @throws SSLPeerUnverifiedException 异常
	 */
	public static byte[] getPkFromSocket(SSLSocket socket) throws SSLPeerUnverifiedException {
		SSLSession sesh = socket.getSession();
		Certificate[] certificates = sesh.getPeerCertificates();
		int j = certificates.length;
		for (int i = 0; i < j; i++) {
			PublicKey publicKey = certificates[i].getPublicKey();
			if (publicKey != null) {
				byte[] tmp = publicKey.getEncoded();
				byte[] pk = new byte[tmp.length - 24];
				System.arraycopy(tmp, 24, pk, 0, pk.length);
				return pk;
			}
		}
		throw new IllegalArgumentException("No public keys.");
	}

	@Override
	public String getAddress() {
		return socket.getInetAddress().getHostName();
	}
}

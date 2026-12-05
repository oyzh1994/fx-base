/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */
package com.tangluobo.rdp4j.jasn1.ber.types;

import com.tangluobo.rdp4j.jasn1.ber.BerByteArrayOutputStream;
import com.tangluobo.rdp4j.jasn1.ber.BerInputStream;
import com.tangluobo.rdp4j.jasn1.ber.BerLength;
import com.tangluobo.rdp4j.jasn1.ber.BerTag;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class BerSequence implements Serializable, com.tangluobo.rdp4j.jasn1.ber.types.BerType, Iterable<com.tangluobo.rdp4j.jasn1.ber.types.BerType> {
	private static final long serialVersionUID = 1L;
	public final static BerTag tag = new BerTag(BerTag.UNIVERSAL_CLASS, BerTag.CONSTRUCTED, BerTag.SEQUENCE_TAG);
	public byte[] code = null;
	public List<com.tangluobo.rdp4j.jasn1.ber.types.BerType> value = new ArrayList<>();

	/**
	 * 构造BerSequence实例
	 */
	public BerSequence() {
	}

	/**
	 * 构造BerSequence实例
	 *
	 * @param code 代码
	 */
	public BerSequence(byte[] code) {
		this.code = code;
	}

	/**
	 * 构造BerSequence实例
	 *
	 * @param value 值
	 */
	public BerSequence(com.tangluobo.rdp4j.jasn1.ber.types.BerType... value) {
		this(new ArrayList<com.tangluobo.rdp4j.jasn1.ber.types.BerType>(Arrays.asList(value)));
	}

	/**
	 * 构造BerSequence实例
	 *
	 * @param value 值
	 */
	public BerSequence(List<com.tangluobo.rdp4j.jasn1.ber.types.BerType> value) {
		this.value = value;
	}

	/**
	 * 获取
	 *
	 * @param <T> 泛型类型
	 * @param typeClass 类型类
	 * @param tagNumber tag数值
	 * @return 获取到的结果
	 */
	@SuppressWarnings("unchecked")
	public <T extends com.tangluobo.rdp4j.jasn1.ber.types.BerType> T get(Class<T> typeClass, int tagNumber) {
		int i = 0;
		for (com.tangluobo.rdp4j.jasn1.ber.types.BerType t : value) {
			if(!(t instanceof com.tangluobo.rdp4j.jasn1.ber.types.BerContextSpecific) && i == tagNumber)
				return (T)t;
			if (t instanceof com.tangluobo.rdp4j.jasn1.ber.types.BerContextSpecific && t.getTag().tagNumber == tagNumber)
				return (T) ((BerContextSpecific) t).value;
			i++;
		}
		return null;
	}

	/**
	 * 添加
	 *
	 * @param type 类型
	 * @return 处理结果
	 */
	public BerSequence add(com.tangluobo.rdp4j.jasn1.ber.types.BerType type) {
		this.value.add(type);
		return this;
	}

	@Override
	public int encode(BerByteArrayOutputStream os) throws IOException {
		return encode(os, true);
	}

	@Override
	public int encode(BerByteArrayOutputStream os, boolean withTag) throws IOException {
		if (code != null) {
			for (int i = code.length - 1; i >= 0; i--) {
				os.write(code[i]);
			}
			if (withTag) {
				return tag.encode(os) + code.length;
			}
			return code.length;
		}
		byte[] data = getData();
		int codeLength = data.length;
		os.write(data);
		codeLength += BerLength.encodeLength(os, codeLength);
		if (withTag) {
			codeLength += tag.encode(os);
		}
		return codeLength;
	}

	/**
	 * 获取数据
	 *
	 * @return 获取到的数据
	 * @throws IOException 异常
	 */
	public byte[] getData() throws IOException {
		BerByteArrayOutputStream bb = new BerByteArrayOutputStream(1, true);
		for (int i = value.size() - 1; i >= 0; i--) {
			value.get(i).encode(bb, true);
		}
		return bb.getArray();
	}

	@Override
	public int decode(InputStream is) throws IOException {
		return decode(is, true);
	}

	@Override
	public int decode(InputStream is, boolean withTag) throws IOException {
		int codeLength = 0;
		if (withTag) {
			codeLength += tag.decodeAndCheck(is);
		}
		BerLength length = new BerLength();
		codeLength += length.decode(is);
		int len = length.val;
		codeLength += len;
		int r;
		int off = 0;
		byte[] data = new byte[len];
		while (off < len && (r = is.read(data, off, len - off)) != -1) {
			off += r;
		}
		@SuppressWarnings("resource")
		BerInputStream bin = new BerInputStream(new ByteArrayInputStream(data));
		off = 0;
		value = new ArrayList<>();
		com.tangluobo.rdp4j.jasn1.ber.types.BerType t = null;
		do {
			t = bin.next();
			if (t != null)
				value.add(t);
		} while (t != null);
		return codeLength;
	}

	/**
	 * 编码保存
	 *
	 * @param encodingSizeGuess 编码大小Guess
	 * @throws IOException 异常
	 */
	public void encodeAndSave(int encodingSizeGuess) throws IOException {
		BerByteArrayOutputStream os = new BerByteArrayOutputStream(encodingSizeGuess);
		encode(os, false);
		code = os.getArray();
	}

	@Override
	public String toString() {
		return "" + value;
	}

	@Override
	public Iterator<BerType> iterator() {
		return value.iterator();
	}

	@Override
	public BerTag getTag() {
		return tag;
	}
}

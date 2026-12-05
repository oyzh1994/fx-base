/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */
package com.tangluobo.rdp4j.jasn1.ber.types;

import com.tangluobo.rdp4j.jasn1.ber.BerByteArrayOutputStream;
import com.tangluobo.rdp4j.jasn1.ber.BerLength;
import com.tangluobo.rdp4j.jasn1.ber.BerTag;
import com.tangluobo.rdp4j.jasn1.ber.internal.Util;
import com.tangluobo.rdp4j.jasn1.ber.types.BerType;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigInteger;

public class BerInteger implements Serializable, BerType {

    private static final long serialVersionUID = 1L;

    public final static BerTag tag = new BerTag(BerTag.UNIVERSAL_CLASS, BerTag.PRIMITIVE, BerTag.INTEGER_TAG);

    public byte[] code = null;

    public BigInteger value;

    /**
     * 构造BerInteger实例
     */
    public BerInteger() {
    }

    /**
     * 构造BerInteger实例
     *
     * @param code 代码
     */
    public BerInteger(byte[] code) {
        this.code = code;
    }

    /**
     * 构造BerInteger实例
     *
     * @param val 值
     */
    public BerInteger(BigInteger val) {
        this.value = val;
    }

    /**
     * 构造BerInteger实例
     *
     * @param val 值
     */
    public BerInteger(long val) {
        this.value = BigInteger.valueOf(val);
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

        byte[] encoded = value.toByteArray();
        int codeLength = encoded.length;
        os.write(encoded);

        codeLength += BerLength.encodeLength(os, codeLength);

        if (withTag) {
            codeLength += tag.encode(os);
        }

        return codeLength;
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

        if (length.val < 1) {
            throw new IOException("Decoded length of BerInteger is not correct");
        }

        byte[] byteCode = new byte[length.val];
        Util.readFully(is, byteCode);

        codeLength += length.val;

        value = new BigInteger(byteCode);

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

    /**
     * 获取字节值
     *
     * @return 处理结果
     */
    public byte byteValue() {
        return value.byteValue();
    }

    /**
     * 获取short值
     *
     * @return 处理结果
     */
    public short shortValue() {
        return value.shortValue();
    }

    /**
     * 获取int值
     *
     * @return 处理结果
     */
    public int intValue() {
        return value.intValue();
    }

    /**
     * 获取long值
     *
     * @return 处理结果
     */
    public long longValue() {
        return value.longValue();
    }

	@Override
	public BerTag getTag() {
		return tag;
	}
}

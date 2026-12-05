/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */
package com.tangluobo.rdp4j.jasn1.ber.types.string;

import com.tangluobo.rdp4j.jasn1.ber.BerByteArrayOutputStream;
import com.tangluobo.rdp4j.jasn1.ber.BerLength;
import com.tangluobo.rdp4j.jasn1.ber.BerTag;
import com.tangluobo.rdp4j.jasn1.ber.internal.Util;
import com.tangluobo.rdp4j.jasn1.ber.types.BerType;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;

public class BerVisibleString implements Serializable, BerType {

    private static final long serialVersionUID = 1L;

    public final static BerTag tag = new BerTag(BerTag.UNIVERSAL_CLASS, BerTag.PRIMITIVE, BerTag.VISIBLE_STRING_TAG);

    public byte[] value;

    /**
     * 构造BerVisibleString实例
     */
    public BerVisibleString() {
    }

    /**
     * 构造BerVisibleString实例
     *
     * @param value 值
     */
    public BerVisibleString(byte[] value) {
        this.value = value;
    }

    /**
     * 构造BerVisibleString实例
     *
     * @param valueAsString 值As字符串
     */
    public BerVisibleString(String valueAsString) {
        value = valueAsString.getBytes();
    }

    @Override
	public int encode(BerByteArrayOutputStream os) throws IOException {
        return encode(os, true);
    }

    @Override
	public int encode(BerByteArrayOutputStream os, boolean withTag) throws IOException {

        os.write(value);
        int codeLength = value.length;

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

        value = new byte[length.val];

        if (length.val != 0) {
            Util.readFully(is, value);
            codeLength += length.val;
        }

        return codeLength;

    }

    @Override
    public String toString() {
        return new String(value);
    }

	@Override
	public BerTag getTag() {
		return tag;
	}
}

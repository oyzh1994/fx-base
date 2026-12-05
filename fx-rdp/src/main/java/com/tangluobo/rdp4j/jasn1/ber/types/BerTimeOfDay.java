/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */
package com.tangluobo.rdp4j.jasn1.ber.types;

import com.tangluobo.rdp4j.jasn1.ber.BerByteArrayOutputStream;
import com.tangluobo.rdp4j.jasn1.ber.BerTag;
import com.tangluobo.rdp4j.jasn1.ber.types.BerTime;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;

public class BerTimeOfDay extends BerTime {

    private static final long serialVersionUID = 1L;

    public final static BerTag tag = new BerTag(BerTag.UNIVERSAL_CLASS, BerTag.PRIMITIVE, BerTag.TIME_OF_DAY_TAG);

    /**
     * 构造BerTimeOfDay实例
     */
    public BerTimeOfDay() {
    }

    /**
     * 构造BerTimeOfDay实例
     *
     * @param value 值
     */
    public BerTimeOfDay(byte[] value) {
        super(value);
    }

    /**
     * 构造BerTimeOfDay实例
     *
     * @param valueAsString 值As字符串
     * @throws UnsupportedEncodingException 异常
     */
    public BerTimeOfDay(String valueAsString) throws UnsupportedEncodingException {
        super(valueAsString);
    }

    @Override
    public int encode(BerByteArrayOutputStream os, boolean withTag) throws IOException {

        int codeLength = super.encode(os, false);

        if (withTag) {
            codeLength += tag.encode(os);
        }

        return codeLength;
    }

    @Override
    public int decode(InputStream is, boolean withTag) throws IOException {

        int codeLength = 0;

        if (withTag) {
            codeLength += tag.decodeAndCheck(is);
        }

        codeLength += super.decode(is, false);

        return codeLength;
    }

}

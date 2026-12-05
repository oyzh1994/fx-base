package com.tangluobo.rdp4j.jasn1.ber.types;

import com.tangluobo.rdp4j.jasn1.ber.BerByteArrayOutputStream;
import com.tangluobo.rdp4j.jasn1.ber.BerTag;

import java.io.IOException;
import java.io.InputStream;

public interface BerType {

    /**
     * 编码
     *
     * @param os 参数
     * @return 处理结果
     * @throws IOException 异常
     */
    int encode(BerByteArrayOutputStream os) throws IOException;

    /**
     * 编码
     *
     * @param os 参数
     * @param withTag Tag
     * @return 处理结果
     * @throws IOException 异常
     */
    int encode(BerByteArrayOutputStream os, boolean withTag) throws IOException;
    
    /**
     * 解码
     *
     * @param is 参数
     * @return 处理结果
     * @throws IOException 异常
     */
    int decode(InputStream is) throws IOException;

    /**
     * 解码
     *
     * @param is 参数
     * @param withTag Tag
     * @return 处理结果
     * @throws IOException 异常
     */
    int decode(InputStream is, boolean withTag) throws IOException;
    
    /**
     * 获取Tag
     *
     * @return 获取到的Tag
     */
    BerTag getTag();
}

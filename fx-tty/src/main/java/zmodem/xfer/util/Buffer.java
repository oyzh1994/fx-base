package zmodem.xfer.util;

public interface Buffer {
    /**
     * 获取
     *
     * @return 获取到的结果
     */
    public byte get();

    /**
     * 获取
     *
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 获取到的结果
     */
    public Buffer get(byte[] dst, int offset, int len);

    /**
     * 获取
     *
     * @param dst 参数
     * @return 获取到的结果
     */
    public Buffer get(byte[] dst);

    /**
     * 放入
     *
     * @param b 参数
     * @return 处理结果
     */
    public Buffer put(byte b);

    /**
     * 放入
     *
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 处理结果
     */
    public Buffer put(byte[] dst, int offset, int len);

    /**
     * 放入
     *
     * @param dst 参数
     * @return 处理结果
     */
    public Buffer put(byte[] dst);

    /**
     * 获取
     *
     * @param index 索引
     * @return 获取到的结果
     */
    public byte get(int index);

    /**
     * 获取
     *
     * @param index 索引
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 获取到的结果
     */
    public Buffer get(int index, byte[] dst, int offset, int len);

    /**
     * 获取
     *
     * @param index 索引
     * @param dst 参数
     * @return 获取到的结果
     */
    public Buffer get(int index, byte[] dst);

    /**
     * 放入
     *
     * @param index 索引
     * @param b 参数
     * @return 处理结果
     */
    public Buffer put(int index, byte b);

    /**
     * 放入
     *
     * @param index 索引
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 处理结果
     */
    public Buffer put(int index, byte[] dst, int offset, int len);

    /**
     * 放入
     *
     * @param index 索引
     * @param dst 参数
     * @return 处理结果
     */
    public Buffer put(int index, byte[] dst);

    /**
     * 执行flip处理
     */
    public void flip();

    /**
     * 获取remaining
     *
     * @return 处理结果
     */
    public int remaining();

    /**
     * 判断是否包含Remaining
     *
     * @return 是否满足条件
     */
    public boolean hasRemaining();

    /**
     * 作为Hex缓冲区
     *
     * @return 处理结果
     */
    public HexBuffer asHexBuffer();

    /**
     * 作为字节缓冲区
     *
     * @return 处理结果
     */
    public ByteBuffer asByteBuffer();

}

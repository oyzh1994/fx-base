package zmodem.xfer.util;


public class ByteBuffer implements Buffer {

    private java.nio.ByteBuffer _wrapped;

    /**
     * 构造ByteBuffer实例
     *
     * @param b 参数
     */
    public ByteBuffer(java.nio.ByteBuffer b) {
        _wrapped = b;
    }

    /**
     * 分配
     *
     * @param capacity 容量
     * @return 处理结果
     */
    public static ByteBuffer allocate(int capacity) {
        return new ByteBuffer(java.nio.ByteBuffer.allocate(capacity));
    }

    /**
     * 分配Direct
     *
     * @param capacity 容量
     * @return 处理结果
     */
    public static ByteBuffer allocateDirect(int capacity) {
        return new ByteBuffer(java.nio.ByteBuffer.allocateDirect(capacity));
    }

    /**
     * 获取切片
     *
     * @return 处理结果
     */
    public Buffer slice() {
        return new ByteBuffer(_wrapped.slice());
    }

    /**
     * 获取duplicate
     *
     * @return 处理结果
     */
    public Buffer duplicate() {
        return new ByteBuffer(_wrapped.duplicate());
    }

    /**
     * 作为读取Only缓冲区
     *
     * @return 处理结果
     */
    public Buffer asReadOnlyBuffer() {
        return new ByteBuffer(_wrapped.asReadOnlyBuffer());
    }

    /**
     * 获取
     *
     * @return 获取到的结果
     */
    public byte get() {
        return _wrapped.get();
    }

    /**
     * 获取
     *
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 获取到的结果
     */
    public Buffer get(byte[] dst, int offset, int len) {
        for (; offset < len; offset++)
            dst[offset] = get();

        return this;
    }

    /**
     * 获取
     *
     * @param dst 参数
     * @return 获取到的结果
     */
    public Buffer get(byte[] dst) {
        return get(dst, 0, dst.length);
    }

    /**
     * 放入
     *
     * @param b 参数
     * @return 处理结果
     */
    public Buffer put(byte b) {
        _wrapped.put(b);
        return this;
    }

    /**
     * 放入
     *
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 处理结果
     */
    public Buffer put(byte[] dst, int offset, int len) {
        for (; offset < len; offset++)
            put(dst[offset]);

        return this;
    }

    /**
     * 放入
     *
     * @param dst 参数
     * @return 处理结果
     */
    public Buffer put(byte[] dst) {
        return put(dst, 0, dst.length);
    }

    /**
     * 获取
     *
     * @param index 索引
     * @return 获取到的结果
     */
    public byte get(int index) {
        return _wrapped.get(index);
    }

    /**
     * 获取
     *
     * @param index 索引
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 获取到的结果
     */
    public Buffer get(int index, byte[] dst, int offset, int len) {
        for (; offset < len; offset++)
            dst[offset] = get(index++);

        return this;
    }

    /**
     * 获取
     *
     * @param index 索引
     * @param dst 参数
     * @return 获取到的结果
     */
    public Buffer get(int index, byte[] dst) {
        return get(index, dst, 0, dst.length);
    }

    /**
     * 放入
     *
     * @param index 索引
     * @param b 参数
     * @return 处理结果
     */
    public Buffer put(int index, byte b) {
        _wrapped.put(index, b);
        return this;
    }

    /**
     * 放入
     *
     * @param index 索引
     * @param dst 参数
     * @param offset 偏移量
     * @param len 参数
     * @return 处理结果
     */
    public Buffer put(int index, byte[] dst, int offset, int len) {
        for (; offset < len; offset++)
            put(index++, dst[offset]);

        return this;
    }

    /**
     * 放入
     *
     * @param index 索引
     * @param dst 参数
     * @return 处理结果
     */
    public Buffer put(int index, byte[] dst) {
        return put(index, dst, 0, dst.length);
    }

    /**
     * 获取compact
     *
     * @return 处理结果
     */
    public Buffer compact() {
        _wrapped.compact();
        return this;
    }

    /**
     * 判断是否为Direct
     *
     * @return 是否满足条件
     */
    public boolean isDirect() {
        return _wrapped.isDirect();
    }

    /**
     * 获取字符
     *
     * @return 获取到的字符
     */
    public char getChar() {
        return (char) get();
    }

    /**
     * 放入字符
     *
     * @param value 值
     * @return 处理结果
     */
    public Buffer putChar(char value) {
        return put((byte) value);
    }

    /**
     * 获取字符
     *
     * @param index 索引
     * @return 获取到的字符
     */
    public char getChar(int index) {
        return (char) get(index);
    }

    /**
     * 放入字符
     *
     * @param index 索引
     * @param value 值
     * @return 处理结果
     */
    public Buffer putChar(int index, char value) {
        return put(index, (byte) value);
    }

    /**
     * 作为Hex缓冲区
     *
     * @return 处理结果
     */
    public HexBuffer asHexBuffer() {
        return new HexBuffer(_wrapped);
    }

    /**
     * 获取Short
     *
     * @return 获取到的Short
     */
    public short getShort() {
        return Arrays.toShort(new byte[]{get(), get()}, Arrays.Endianness.Little);
    }

    /**
     * 放入Short
     *
     * @param value 值
     * @return 处理结果
     */
    public Buffer putShort(short value) {
        return put(Arrays.fromShort(value, Arrays.Endianness.Little));
    }

    /**
     * 获取Short
     *
     * @param index 索引
     * @return 获取到的Short
     */
    public short getShort(int index) {
        return Arrays.toShort(new byte[]{get(index), get(index + 1)}, Arrays.Endianness.Little);
    }

    /**
     * 放入Short
     *
     * @param index 索引
     * @param value 值
     * @return 处理结果
     */
    public Buffer putShort(int index, short value) {
        return put(index, Arrays.fromShort(value, Arrays.Endianness.Little));
    }

    /**
     * 获取Int
     *
     * @return 获取到的Int
     */
    public int getInt() {
        return Arrays.toInt(new byte[]{get(), get(), get(), get()}, Arrays.Endianness.Little);
    }

    /**
     * 放入Int
     *
     * @param value 值
     * @return 处理结果
     */
    public Buffer putInt(int value) {
        return put(Arrays.fromInt(value, Arrays.Endianness.Little));
    }

    /**
     * 获取Int
     *
     * @param index 索引
     * @return 获取到的Int
     */
    public int getInt(int index) {
        return Arrays.toInt(new byte[]{get(index), get(index + 1), get(index + 2), get(index + 3)}, Arrays.Endianness.Little);
    }

    /**
     * 放入Int
     *
     * @param index 索引
     * @param value 值
     * @return 处理结果
     */
    public Buffer putInt(int index, int value) {
        return put(index, Arrays.fromInt(value, Arrays.Endianness.Little));
    }

    /**
     * 获取Long
     *
     * @return 获取到的Long
     */
    public long getLong() {
        return Arrays.toLong(new byte[]{get(), get(), get(), get(), get(), get(), get(), get()}, Arrays.Endianness.Little);
    }

    /**
     * 放入Long
     *
     * @param value 值
     * @return 处理结果
     */
    public Buffer putLong(long value) {
        return put(Arrays.fromLong(value, Arrays.Endianness.Little));
    }

    /**
     * 获取Long
     *
     * @param index 索引
     * @return 获取到的Long
     */
    public long getLong(int index) {
        return Arrays.toLong(new byte[]{get(index), get(index + 1), get(index + 2), get(index + 3), get(index + 4), get(index + 5), get(index + 6), get(index + 7)}, Arrays.Endianness.Little);
    }

    /**
     * 放入Long
     *
     * @param index 索引
     * @param value 值
     * @return 处理结果
     */
    public Buffer putLong(int index, long value) {
        return put(index, Arrays.fromLong(value, Arrays.Endianness.Little));
    }

    /**
     * 判断是否为读取Only
     *
     * @return 是否满足条件
     */
    public boolean isReadOnly() {
        return _wrapped.isReadOnly();
    }

    /**
     * 执行flip处理
     */
    public void flip() {
        _wrapped.flip();
    }

    /**
     * 获取remaining
     *
     * @return 处理结果
     */
    public int remaining() {
        return _wrapped.remaining();
    }

    /**
     * 判断是否包含Remaining
     *
     * @return 是否满足条件
     */
    public boolean hasRemaining() {
        return remaining() > 0;
    }

    /**
     * 作为字节缓冲区
     *
     * @return 处理结果
     */
    public ByteBuffer asByteBuffer() {
        return this;
    }

}



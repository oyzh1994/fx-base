package zmodem;

import org.apache.commons.net.io.CopyStreamEvent;

/**
 * 如果一共两个文件，并且传输第一个文件时：
 *
 * remaining = 1
 * index = 1
 */
public class FileCopyStreamEvent extends CopyStreamEvent {
    // 本次传输的文件名
    private final String filename;
    // 剩余未传输的文件数量
    private final int remaining;
    // 第几个文件
    private final int index;
    /**
     * 这个文件被跳过了
     */
    private final boolean skip;

    /**
     * 构造FileCopyStreamEvent实例
     *
     * @param source 来源
     * @param filename 文件名
     * @param remaining 参数
     * @param index 索引
     * @param totalBytesTransferred 总数字节数组Transferred
     * @param bytesTransferred 字节数组Transferred
     * @param streamSize 流大小
     * @param skip 参数
     */
    public FileCopyStreamEvent(
            Object source,
            String filename,
            int remaining,
            int index,
            long totalBytesTransferred,
            int bytesTransferred,
            long streamSize,
            boolean skip
    ) {
        super(source, totalBytesTransferred, bytesTransferred, streamSize);
        this.filename = filename;
        this.remaining = remaining;
        this.index = index;
        this.skip = skip;
    }

    // 构造函数重载，skip默认为false
    public FileCopyStreamEvent(
            Object source,
            String filename,
            int remaining,
            int index,
            long totalBytesTransferred,
            int bytesTransferred,
            long streamSize
    ) {
        this(source, filename, remaining, index, totalBytesTransferred, bytesTransferred, streamSize, false);
    }

    // Getter方法
    public String getFilename() {
        return filename;
    }

    /**
     * 获取Remaining
     *
     * @return 获取到的Remaining
     */
    public int getRemaining() {
        return remaining;
    }

    /**
     * 获取索引
     *
     * @return 获取到的索引
     */
    public int getIndex() {
        return index;
    }

    /**
     * 判断是否为Skip
     *
     * @return 是否满足条件
     */
    public boolean isSkip() {
        return skip;
    }
}